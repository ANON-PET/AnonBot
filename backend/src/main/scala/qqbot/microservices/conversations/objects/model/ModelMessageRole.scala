package qqbot.microservices.conversations.objects.model

enum ModelMessageRole:
  case System
  case User
  case Assistant

object ModelMessageRole:
  def toString(role: ModelMessageRole): String =
    role match
      case ModelMessageRole.System    => "system"
      case ModelMessageRole.User      => "user"
      case ModelMessageRole.Assistant => "assistant"
