package qqbot.microservices.conversations.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.model.ModelProviderFactory
import qqbot.microservices.bots.objects.BotProfile
import qqbot.microservices.conversations.model.ModelProvider
import qqbot.microservices.conversations.objects.*
import qqbot.microservices.conversations.objects.model.{
  ModelMaxOutputTokens,
  ModelProviderFailure,
  ModelRequest,
  ModelTemperature
}
import qqbot.microservices.conversations.tables.BotMemoryTable.BotMemoryTable
import qqbot.microservices.conversations.tables.ChatMessageTable.ChatMessageTable
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.microservices.conversations.tables.MessageGenerationTable.MessageGenerationTable
import qqbot.microservices.conversations.utils.{
  ConversationContextCondenser,
  ConversationMemoryMaintainer,
  ModelPromptBuilder
}
import qqbot.microservices.skills.tables.BotSkillTable.BotSkillTable
import qqbot.shared.model.BackendError

import java.sql.Connection

/** Internal message shared by the Web sandbox and trusted platform connectors. */
final case class GenerateConversationReplyMessage(
  bot: BotProfile,
  conversation: Conversation,
  clientRequestId: ClientRequestId,
  content: MessageContent
) extends APIMessage[ConversationReplyResult]:
  override def plan(connection: Connection): IO[ConversationReplyResult] =
    for
      _ <- MessageGenerationTable.acquireRequestLock(connection, clientRequestId)
      existing <- MessageGenerationTable.findByClientRequestIdForUpdate(
        connection,
        clientRequestId
      )
      result <- existing match
        case Some(generation) => resumeExisting(connection, generation)
        case None             => startNew(connection)
    yield result

  private def startNew(connection: Connection): IO[ConversationReplyResult] =
    for
      userMessage <- ChatMessageTable.insert(
        connection,
        conversation.id,
        MessageRole.User,
        content
      )
      generation <- MessageGenerationTable.insertPending(
        connection,
        conversation.id,
        userMessage.id,
        clientRequestId
      )
      _ <- ConversationTable.touch(connection, conversation.id)
      result <- generateReply(connection, userMessage, generation)
    yield result

  private def resumeExisting(
    connection: Connection,
    generation: MessageGeneration
  ): IO[ConversationReplyResult] =
    for
      _ <-
        if generation.conversationId == conversation.id then IO.unit
        else
          IO.raiseError(
            BackendError.Conflict(
              "Client request ID already belongs to another conversation"
            )
          )
      userMessage <- requiredMessage(
        connection,
        generation.userMessageId,
        "Generation user message"
      )
      _ <-
        if userMessage.content == content then IO.unit
        else
          IO.raiseError(
            BackendError.Conflict(
              "Client request ID cannot be reused with different content"
            )
          )
      result <- generation.status match
        case MessageGenerationStatus.Completed =>
          generation.assistantMessageId match
            case Some(messageId) =>
              requiredMessage(connection, messageId, "Generation assistant message")
                .map(assistantMessage =>
                  ConversationReplyResult(
                    userMessage,
                    Some(assistantMessage),
                    generation
                  )
                )
            case None =>
              IO.raiseError(
                new IllegalStateException(
                  "Completed generation has no assistant message"
                )
              )
        case MessageGenerationStatus.Failed if !generation.canRetry =>
          IO.pure(ConversationReplyResult(userMessage, None, generation))
        case _ => generateReply(connection, userMessage, generation)
    yield result

  private def generateReply(
    connection: Connection,
    userMessage: ChatMessage,
    generation: MessageGeneration
  ): IO[ConversationReplyResult] =
    for
      provider <- ModelProviderFactory.loadPrimary(connection, bot.ownerId)
      contextCondenser <- ModelProviderFactory.loadContextCondenser
      generating <- MessageGenerationTable
        .markGenerating(
          connection,
          generation.id,
          provider.providerName,
          provider.modelName
        )
        .flatMap(
          IO.fromOption(_)(
            BackendError.Conflict("This message has reached the retry limit")
          )
        )
      enabledSkills <- BotSkillTable.listByBotId(connection, bot.id)
        .map(_.filter(_.enabled))
      memories <- BotMemoryTable.listByBotId(connection, bot.id)
      systemPrompt <- IO.fromEither(
        ModelPromptBuilder
          .buildSystemPrompt(bot, enabledSkills, memories, conversation.channel)
          .left
          .map(BackendError.Validation.apply)
      )
      recentMessages <- ChatMessageTable.listRecentByConversationId(
        connection,
        conversation.id,
        limit = 20
      )
      modelMessages <- ConversationContextCondenser.condense(
        contextCondenser,
        ModelPromptBuilder.buildRecentContext(recentMessages)
      )
      request = ModelRequest(
        systemPrompt = systemPrompt,
        messages = modelMessages,
        temperature = ModelTemperature.conversational,
        maxOutputTokens = ModelMaxOutputTokens.sandboxDefault
      )
      modelAttempt <- provider.generate(request).attempt
      result <- modelAttempt match
        case Right(modelResponse) =>
          for
            assistantMessage <- ChatMessageTable.insert(
              connection,
              conversation.id,
              MessageRole.Bot,
              modelResponse.content
            )
            _ <- ConversationTable.touch(connection, conversation.id)
            completed <- MessageGenerationTable.markCompleted(
              connection,
              generating.id,
              assistantMessage.id,
              modelResponse.provider,
              modelResponse.model
            )
            summaryProvider = contextCondenser.getOrElse(provider)
            summaryAttempt <- ConversationMemoryMaintainer
              .summarizeWhenThresholdReached(
                connection,
                bot.id,
                conversation.id,
                summaryProvider
              )
              .attempt
            _ <- summaryAttempt match
              case Right(_) => IO.unit
              case Left(_) if contextCondenser.nonEmpty =>
                ConversationMemoryMaintainer
                  .summarizeWhenThresholdReached(
                    connection,
                    bot.id,
                    conversation.id,
                    provider
                  )
                  .attempt
                  .void
              case Left(_) => IO.unit
          yield ConversationReplyResult(
            userMessage,
            Some(assistantMessage),
            completed
          )
        case Left(problem) =>
          val failure = toProviderFailure(provider, problem)
          MessageGenerationTable
            .markFailed(connection, generating.id, failure)
            .map(failed => ConversationReplyResult(userMessage, None, failed))
    yield result

  private def requiredMessage(
    connection: Connection,
    messageId: MessageId,
    resourceName: String
  ): IO[ChatMessage] =
    ChatMessageTable.findById(connection, messageId).flatMap(
      IO.fromOption(_)(
        BackendError.NotFound(resourceName, messageId.value.toString)
      )
    )

  private def toProviderFailure(
    provider: ModelProvider,
    problem: Throwable
  ): ModelProviderFailure =
    problem match
      case failure: ModelProviderFailure => failure
      case _ =>
        ModelProviderFailure(
          provider = provider.providerName,
          model = provider.modelName,
          code = GenerationFailureCode.ProviderUnavailable,
          publicMessage = GenerationFailureMessage(
            "模型调用发生未知错误，可以稍后重试"
          ),
          retryable = true
        )
