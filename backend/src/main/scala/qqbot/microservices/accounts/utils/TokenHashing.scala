package qqbot.microservices.accounts.utils

import qqbot.microservices.accounts.objects.{TokenHash, UserToken}

import java.nio.charset.StandardCharsets
import java.security.MessageDigest

object TokenHashing:
  private[accounts] def sha256(rawToken: UserToken): TokenHash =
    val value = MessageDigest
      .getInstance("SHA-256")
      .digest(rawToken.value.getBytes(StandardCharsets.UTF_8))
      .map(byte => f"${byte & 0xff}%02x")
      .mkString
    TokenHash(value)
