package qqbot.microservices.accounts.utils

import cats.effect.IO
import qqbot.microservices.accounts.objects.{PasswordHash, PasswordSalt, UserPassword}

import java.security.{MessageDigest, SecureRandom}
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHashing:
  private val Algorithm = "PBKDF2WithHmacSHA256"
  private val Iterations = 210000
  private val KeyLengthBits = 256
  private val SaltLengthBytes = 16

  private[accounts] def create(
    password: UserPassword
  ): IO[(PasswordSalt, PasswordHash)] =
    IO.blocking {
      val saltBytes = new Array[Byte](SaltLengthBytes)
      SecureRandom().nextBytes(saltBytes)
      val hashBytes = derive(password, saltBytes)
      val encoder = Base64.getEncoder
      (
        PasswordSalt(encoder.encodeToString(saltBytes)),
        PasswordHash(encoder.encodeToString(hashBytes))
      )
    }

  private[accounts] def matches(
    password: UserPassword,
    salt: PasswordSalt,
    expectedHash: PasswordHash
  ): IO[Boolean] =
    IO.blocking {
      val decoder = Base64.getDecoder
      val actualHash = derive(password, decoder.decode(salt.value))
      val storedHash = decoder.decode(expectedHash.value)
      MessageDigest.isEqual(actualHash, storedHash)
    }

  private def derive(password: UserPassword, salt: Array[Byte]): Array[Byte] =
    val specification = PBEKeySpec(
      password.value.toCharArray,
      salt,
      Iterations,
      KeyLengthBits
    )
    try SecretKeyFactory.getInstance(Algorithm).generateSecret(specification).getEncoded
    finally specification.clearPassword()
