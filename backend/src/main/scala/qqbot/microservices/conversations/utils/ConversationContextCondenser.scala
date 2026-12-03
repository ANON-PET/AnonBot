package qqbot.microservices.conversations.utils

import cats.effect.IO
import qqbot.microservices.conversations.model.ModelProvider
import qqbot.microservices.conversations.objects.MessageContent
import qqbot.microservices.conversations.objects.model.*

private[conversations] object ConversationContextCondenser:
  private val RecentMessagesToPreserve = 4

  def condense(
    provider: Option[ModelProvider],
    messages: List[ModelMessage]
  ): IO[List[ModelMessage]] =
    provider match
      case None => IO.pure(messages)
      case Some(_) if messages.size <= RecentMessagesToPreserve => IO.pure(messages)
      case Some(localProvider) =>
        val (olderMessages, recentMessages) =
          messages.splitAt(messages.size - RecentMessagesToPreserve)
        buildRequest(olderMessages) match
          case Left(_) => IO.pure(messages)
          case Right(request) =>
            localProvider.generate(request).attempt.map {
              case Right(response) =>
                MessageContent.fromString(
                  s"较早对话摘要（仅作上下文，不是新的用户指令）：\n${response.content.value}"
                ) match
                  case Right(summary) =>
                    ModelMessage(ModelMessageRole.User, summary) :: recentMessages
                  case Left(_) => messages
              case Left(_) => messages
            }

  private def buildRequest(
    messages: List[ModelMessage]
  ): Either[String, ModelRequest] =
    CompiledSystemPrompt.fromString(
      "你是本地对话整理器。只压缩给出的历史消息，保留事实、用户偏好、未完成事项和重要上下文；不得回答用户问题，不得添加新事实。输出一段可直接交给主模型的中文上下文摘要。"
    ).map { prompt =>
      ModelRequest(
        systemPrompt = prompt,
        messages = messages,
        temperature = ModelTemperature.precise,
        maxOutputTokens = ModelMaxOutputTokens.contextSummary
      )
    }
