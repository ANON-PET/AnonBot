package qqbot.shared.model

sealed abstract class BackendError(message: String)
    extends RuntimeException(message)

object BackendError:
  final case class Validation(details: String)
      extends BackendError(details)

  final case class NotFound(resourceType: String, resourceId: String)
      extends BackendError(s"$resourceType not found: $resourceId")

  final case class Conflict(details: String)
      extends BackendError(details)

  final case class Unauthorized(details: String)
      extends BackendError(details)

  final case class Forbidden(details: String)
      extends BackendError(details)

  final case class UnknownAPI(apiName: String)
      extends BackendError(s"Unknown API: $apiName")
