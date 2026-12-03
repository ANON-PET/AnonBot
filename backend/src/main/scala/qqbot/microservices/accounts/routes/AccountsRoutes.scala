package qqbot.microservices.accounts.routes

import qqbot.microservices.accounts.api.{GetCurrentUserMessage, LoginUserMessage, RegisterUserMessage}
import qqbot.microservices.accounts.objects.apiTypes.{GetCurrentUserResponse, LoginUserResponse, RegisterUserResponse}
import qqbot.infrastructure.routing.{AuthenticatedNoRequestRoute, PublicRoute, RegisteredRoute}

object AccountsRoutes:
  val routes: List[RegisteredRoute] =
    List(
      PublicRoute[RegisterUserMessage, RegisterUserResponse](
        classOf[RegisterUserMessage],
        (message, connection) => message.plan(connection)
      ),
      PublicRoute[LoginUserMessage, LoginUserResponse](
        classOf[LoginUserMessage],
        (message, connection) => message.plan(connection)
      ),
      AuthenticatedNoRequestRoute[GetCurrentUserResponse](
        classOf[GetCurrentUserMessage],
        GetCurrentUserMessage.apply
      )
    )
