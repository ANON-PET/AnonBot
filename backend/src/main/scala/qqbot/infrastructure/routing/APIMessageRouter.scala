package qqbot.infrastructure.routing

import cats.effect.IO
import io.circe.Json
import qqbot.routes.ApplicationRoutes
import qqbot.shared.model.BackendError

import java.sql.Connection

object APIMessageRouter:
  private val duplicateNames: List[String] =
    ApplicationRoutes.routes
      .groupBy(_.apiName)
      .collect { case (name, routes) if routes.size > 1 => name }
      .toList

  require(
    duplicateNames.isEmpty,
    s"Duplicate API names: ${duplicateNames.sorted.mkString(", ")}"
  )

  private val routeByName: Map[String, RegisteredRoute] =
    ApplicationRoutes.routes.map(route => route.apiName -> route).toMap

  def execute(
    apiName: String,
    payload: Json,
    token: Option[String],
    connection: Connection
  ): IO[Json] =
    routeByName.get(apiName.toLowerCase) match
      case Some(route) => route.execute(payload, token, connection)
      case None        => IO.raiseError(BackendError.UnknownAPI(apiName))
