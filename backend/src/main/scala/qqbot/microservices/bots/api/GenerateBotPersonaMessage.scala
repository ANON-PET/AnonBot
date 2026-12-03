package qqbot.microservices.bots.api

import cats.effect.IO
import io.circe.{Decoder, Encoder}
import io.circe.generic.semiauto.{deriveDecoder, deriveEncoder}
import qqbot.infrastructure.api.APIMessage
import qqbot.infrastructure.model.ModelProviderFactory
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.bots.objects.{BotId, PersonaGenerationBrief}
import qqbot.microservices.bots.objects.apiTypes.GenerateBotPersonaResponse
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTable
import qqbot.microservices.bots.utils.PersonaDraftDecoder
import qqbot.microservices.conversations.objects.MessageContent
import qqbot.microservices.conversations.objects.model.*
import qqbot.shared.model.BackendError

import java.sql.Connection

final case class GenerateBotPersonaMessage(
  trustedUserId: UserId,
  botId: BotId,
  brief: PersonaGenerationBrief
) extends APIMessage[GenerateBotPersonaResponse]:
  override def plan(connection: Connection): IO[GenerateBotPersonaResponse] =
    for
      bot <- BotProfileTable.findById(connection, botId).flatMap(
        IO.fromOption(_)(BackendError.NotFound("BotProfile", botId.value.toString))
      )
      _ <-
        if bot.ownerId == trustedUserId then IO.unit
        else IO.raiseError(BackendError.Forbidden("Only the Bot owner can generate its persona"))
      provider <- ModelProviderFactory.loadAssistant(connection, trustedUserId)
      request <- IO.fromEither(buildRequest(bot.name.value, brief))
      response <- provider.generate(request)
      persona <- IO.fromEither(
        PersonaDraftDecoder.decode(response.content.value)
          .left.map(error => BackendError.Validation(s"模型返回的人设格式无效：$error"))
      )
    yield GenerateBotPersonaResponse(persona)

  private def buildRequest(
    botName: String,
    generationBrief: PersonaGenerationBrief
  ): Either[BackendError, ModelRequest] =
    for
      prompt <- CompiledSystemPrompt.fromString(
        "你是 QQ 群数字成员的人设设计助手。只输出一个 JSON 对象，不要 Markdown。对象必须且只能包含 background、personality、speakingStyle、groupRole、systemPrompt 五个字符串字段。每个字段具体、可执行，不包含密码、token 或虚假的外部能力。"
      ).left.map(BackendError.Validation.apply)
      content <- MessageContent.fromString(
        s"Bot 名字：$botName\n创建者需求：${generationBrief.value}"
      ).left.map(BackendError.Validation.apply)
    yield ModelRequest(
      systemPrompt = prompt,
      messages = List(ModelMessage(ModelMessageRole.User, content)),
      temperature = ModelTemperature.conversational,
      maxOutputTokens = ModelMaxOutputTokens.personaDraft
    )

object GenerateBotPersonaMessage:
  given Encoder[GenerateBotPersonaMessage] = deriveEncoder[GenerateBotPersonaMessage]
  given Decoder[GenerateBotPersonaMessage] = deriveDecoder[GenerateBotPersonaMessage]
