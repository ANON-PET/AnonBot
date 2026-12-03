package qqbot.microservices.deployments.utils

import qqbot.microservices.deployments.objects.{ConnectorAccessToken, ConnectorTokenHash}

import java.nio.charset.StandardCharsets
import java.security.{MessageDigest, SecureRandom}
import java.util.Base64

private[deployments] object ConnectorTokenHashing:
  def generate(): ConnectorAccessToken =
    val bytes = Array.ofDim[Byte](32)
    SecureRandom().nextBytes(bytes)
    ConnectorAccessToken(
      Base64.getUrlEncoder.withoutPadding().encodeToString(bytes)
    )

  def sha256(token: ConnectorAccessToken): ConnectorTokenHash =
    val value = MessageDigest
      .getInstance("SHA-256")
      .digest(token.value.getBytes(StandardCharsets.UTF_8))
      .map(byte => f"${byte & 0xff}%02x")
      .mkString
    ConnectorTokenHash(value)
