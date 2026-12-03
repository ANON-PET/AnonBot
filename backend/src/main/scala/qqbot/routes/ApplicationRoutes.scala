package qqbot.routes

import qqbot.infrastructure.routing.RegisteredRoute
import qqbot.infrastructure.system.routes.SystemRoutes
import qqbot.microservices.accounts.routes.AccountsRoutes
import qqbot.microservices.bots.routes.BotsRoutes
import qqbot.microservices.conversations.routes.ConversationsRoutes
import qqbot.microservices.deployments.routes.DeploymentsRoutes
import qqbot.microservices.research.routes.ResearchRoutes
import qqbot.microservices.publishing.routes.PublishingRoutes
import qqbot.microservices.skills.routes.SkillsRoutes
import qqbot.microservices.templates.routes.TemplatesRoutes

object ApplicationRoutes:
  val routes: List[RegisteredRoute] =
    SystemRoutes.routes ++
      AccountsRoutes.routes ++
      TemplatesRoutes.routes ++
      BotsRoutes.routes ++
      SkillsRoutes.routes ++
      DeploymentsRoutes.routes ++
      ConversationsRoutes.routes ++
      ResearchRoutes.routes ++
      PublishingRoutes.routes
