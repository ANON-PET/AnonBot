package qqbot.microservices.research.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.model.ModelProviderFactory
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.conversations.objects.MessageContent
import qqbot.microservices.conversations.objects.model.*
import qqbot.microservices.research.objects.{
  ResearchSourceText,
  ResearchSourceUrl,
  ResearchSummary,
  ResearchTitle
}
import qqbot.microservices.research.objects.apiTypes.CreateResearchDigestResponse
import qqbot.microservices.research.tables.ResearchItemTable.ResearchItemTable
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class CreateResearchDigestMessage(
  trustedUserId: UserId,
  sourceUrl: ResearchSourceUrl,
  title: ResearchTitle,
  sourceText: ResearchSourceText
) extends APIMessage[CreateResearchDigestResponse]:
  override def plan(connection: Connection): IO[CreateResearchDigestResponse] =
    for
      provider <- ModelProviderFactory.loadAssistant(connection, trustedUserId)
      request <- IO.fromEither(buildRequest)
      response <- provider.generate(request)
      summary <- IO.fromEither(
        ResearchSummary.fromString(response.content.value)
          .left.map(BackendError.Validation.apply)
      )
      item <- ResearchItemTable.insertOrUpdate(
        connection,
        trustedUserId,
        sourceUrl.platform,
        sourceUrl,
        title,
        summary
      )
    yield CreateResearchDigestResponse(item)

  private def buildRequest: Either[BackendError, ModelRequest] =
    for
      prompt <- CompiledSystemPrompt.fromString(
        "你是只读资料整理助手。只能依据用户提供的标题、链接和正文整理，不得声称已经打开网页、观看视频或验证外部事实。输出简洁中文摘要，包含：核心内容、关键信息、需要核实之处。总长度不超过 1500 个中文字符，不要输出 Markdown 标题。"
      ).left.map(BackendError.Validation.apply)
      content <- MessageContent.fromString(
        s"平台：${sourceUrl.platform}\n标题：${title.value}\n链接：${sourceUrl.value}\n用户提供的可见内容：\n${sourceText.value}"
      ).left.map(BackendError.Validation.apply)
    yield ModelRequest(
      systemPrompt = prompt,
      messages = List(ModelMessage(ModelMessageRole.User, content)),
      temperature = ModelTemperature.precise,
      maxOutputTokens = ModelMaxOutputTokens.contextSummary
    )

object CreateResearchDigestMessage:
  given Encoder[CreateResearchDigestMessage] = deriveEncoder[CreateResearchDigestMessage]
  given Decoder[CreateResearchDigestMessage] = deriveDecoder[CreateResearchDigestMessage]
