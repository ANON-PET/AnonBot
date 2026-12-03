package qqbot.microservices.templates.routes

import qqbot.infrastructure.routing.{PublicNoRequestRoute, RegisteredRoute}
import qqbot.microservices.templates.api.ListBotTemplatesMessage
import qqbot.microservices.templates.objects.apiTypes.ListBotTemplatesResponse

object TemplatesRoutes:
  val routes: List[RegisteredRoute] =
    List(
      PublicNoRequestRoute[ListBotTemplatesResponse](
        classOf[ListBotTemplatesMessage],
        () => ListBotTemplatesMessage()
      )
    )
