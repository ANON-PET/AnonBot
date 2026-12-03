package qqbot.microservices.deployments.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.conversations.api.GenerateConversationReplyMessage
import qqbot.microservices.conversations.objects.{
  ClientRequestId,
  ConversationTitle,
  ExternalChatId,
  MessageContent
}
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTable
import qqbot.microservices.deployments.objects.BotDeployment
import qqbot.microservices.deployments.objects.onebot.{
  OneBotAction,
  OneBotConversationKind,
  OneBotMessageEvent
}
import qqbot.microservices.research.api.{CreateResearchDigestMessage, DiscoverResearchSourcesMessage}
import qqbot.microservices.research.objects.{ResearchCommand, ResearchDiscoverCommand, ResearchSearchCommand}
import qqbot.shared.model.BackendError
import org.slf4j.LoggerFactory

import java.nio.charset.StandardCharsets
import java.sql.Connection
import java.util.UUID

/** Internal connector message. Group events are deliberately ignored in v1. */
final case class HandleOneBotEventMessage(
  deployment: BotDeployment,
  event: OneBotMessageEvent
) extends APIMessage[Option[OneBotAction]]:
  private val logger = LoggerFactory.getLogger(getClass)

  override def plan(connection: Connection): IO[Option[OneBotAction]] =
    event.kind match
      case OneBotConversationKind.Group =>
        IO.delay(
          logger.info(
            s"Ignored OneBot group event for private-only deployment ${deployment.id.value}; messageId=${event.messageId.value}"
          )
        ).map(_ => None)
      case OneBotConversationKind.Private => handlePrivate(connection)

  private def handlePrivate(connection: Connection): IO[Option[OneBotAction]] =
    for
      bot <- BotProfileTable.findById(connection, deployment.botId).flatMap(
        IO.fromOption(_)(
          BackendError.NotFound("BotProfile", deployment.botId.value.toString)
        )
      )
      action <- ResearchDiscoverCommand.fromMessageContent(event.content) match
        case Left(error) =>
          reply(error)
        case Right(Some(discoverCommand)) =>
          handleDiscoverCommand(connection, bot.ownerId, discoverCommand)
        case Right(None) =>
          ResearchSearchCommand.fromMessageContent(event.content) match
            case Left(error) =>
              reply(error)
            case Right(Some(searchCommand)) =>
              handleSearchCommand(searchCommand)
            case Right(None) =>
              ResearchCommand.fromMessageContent(event.content) match
                case Left(error) => reply(error)
                case Right(Some(command)) =>
                  handleResearchCommand(connection, bot.ownerId, command)
                case Right(None) => handleConversation(connection, bot)
    yield action

  private def handleDiscoverCommand(
    connection: Connection,
    ownerId: qqbot.microservices.accounts.objects.UserId,
    command: ResearchDiscoverCommand
  ): IO[Option[OneBotAction]] =
    if !isAuthorizedRequester then
      reply("这个发现命令只允许部署时绑定的操作 QQ 使用。")
    else
      DiscoverResearchSourcesMessage(
        ownerId,
        command.platform,
        command.query,
        command.preference
      ).plan(connection).flatMap { response =>
        val lines = response.sources.take(3).zipWithIndex.map { case (candidate, index) =>
          s"${index + 1}. ${candidate.source.title.value}\n${candidate.source.sourceUrl.value}"
        }
        val result = if lines.isEmpty then "这批公开内容没有匹配项，请换关键词。"
          else s"找到以下公开内容，请打开原文核对：\n\n${lines.mkString("\n\n")}"
        reply(result)
      }.handleErrorWith {
        case _: BackendError => reply("公开资料源暂时不可用，请在网页侦察站重试或打开平台搜索。")
        case _ => reply("发现内容失败，请稍后重试。")
      }

  private def handleSearchCommand(
    command: ResearchSearchCommand
  ): IO[Option[OneBotAction]] =
    if isAuthorizedRequester then reply(ResearchSearchCommand.response(command))
    else reply("这个搜索命令只允许部署时绑定的操作 QQ 使用。")

  private def handleResearchCommand(
    connection: Connection,
    ownerId: qqbot.microservices.accounts.objects.UserId,
    command: ResearchCommand
  ): IO[Option[OneBotAction]] =
    if isAuthorizedRequester then
      CreateResearchDigestMessage(
        ownerId,
        command.sourceUrl,
        command.title,
        command.sourceText
      ).plan(connection).flatMap { response =>
        val result =
          s"已保存《${response.item.title.value}》\n\n${response.item.summary.value}"
        reply(result)
      }
    else reply("这个资料命令只允许部署时绑定的操作 QQ 使用。")

  private def handleConversation(
    connection: Connection,
    bot: qqbot.microservices.bots.objects.BotProfile
  ): IO[Option[OneBotAction]] =
    for
      externalChatId <- IO.fromEither(
        ExternalChatId.fromString(event.senderId.value.toString)
          .left.map(BackendError.Validation.apply)
      )
      title <- IO.fromEither(
        ConversationTitle.fromString(s"QQ 私聊 · ${event.senderId.value}")
          .left.map(BackendError.Validation.apply)
      )
      conversation <- ConversationTable.getOrCreateQQPrivate(
        connection,
        deployment.botId,
        deployment.id,
        externalChatId,
        title
      )
      requestId = ClientRequestId.fromUUID(
        UUID.nameUUIDFromBytes(
          s"onebot-v11:${deployment.id.value}:${event.messageId.value}"
            .getBytes(StandardCharsets.UTF_8)
        )
      )
      result <- GenerateConversationReplyMessage(
        bot = bot,
        conversation = conversation,
        clientRequestId = requestId,
        content = event.content
      ).plan(connection)
    yield result.assistantMessage.map(message => action(message.content, requestId.value.toString))

  private def reply(raw: String): IO[Option[OneBotAction]] =
    IO.fromEither(
      MessageContent.fromString(raw).left.map(BackendError.Validation.apply)
    ).map(content => Some(action(content, s"research:${event.messageId.value}")))

  private def action(content: MessageContent, echo: String): OneBotAction =
    OneBotAction.sendPrivateMessage(
      recipientId = event.senderId,
      content = content,
      echo = echo
    )

  private def isAuthorizedRequester: Boolean =
    deployment.authorizedRequesterId.contains(event.senderId)
