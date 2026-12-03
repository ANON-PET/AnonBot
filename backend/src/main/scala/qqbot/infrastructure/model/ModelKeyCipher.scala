package qqbot.infrastructure.model

import cats.effect.IO
import qqbot.microservices.accounts.objects.ProtectedModelKey
import qqbot.shared.model.BackendError

import java.nio.charset.StandardCharsets
import java.nio.file.{FileAlreadyExistsException, Files, Path, StandardOpenOption}
import java.nio.file.attribute.PosixFilePermissions
import java.security.SecureRandom
import java.util.{Arrays, Base64}
import javax.crypto.Cipher
import javax.crypto.spec.{GCMParameterSpec, SecretKeySpec}

object ModelKeyCipher:
  private val random = SecureRandom()
  private val version: Byte = 1
  private val nonceLength = 12
  private val masterKeyLength = 32
  private val keyPath = Path.of(System.getProperty("user.home"), ".anonbot", "model-key-master.bin")

  def protect(apiKey: ModelApiKey): IO[ProtectedModelKey] = IO.blocking(protectAt(apiKey, keyPath))

  private[model] def protectAt(apiKey: ModelApiKey, location: Path): ProtectedModelKey =
    val master = readMasterKey(location)
    val nonce = Array.ofDim[Byte](nonceLength)
    random.nextBytes(nonce)
    val cipher = Cipher.getInstance("AES/GCM/NoPadding")
    val encrypted = try
      cipher.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(master, "AES"), new GCMParameterSpec(128, nonce))
      cipher.doFinal(apiKey.value.getBytes(StandardCharsets.UTF_8))
    finally Arrays.fill(master, 0.toByte)
    val encoded = Base64.getUrlEncoder.withoutPadding().encodeToString(Array(version) ++ nonce ++ encrypted)
    ProtectedModelKey.fromString(encoded)
      .fold(error => throw BackendError.Validation(error), identity)

  def reveal(protectedKey: ProtectedModelKey): IO[ModelApiKey] = IO.blocking(revealAt(protectedKey, keyPath))

  private[model] def revealAt(protectedKey: ProtectedModelKey, location: Path): ModelApiKey =
    try
      val bytes = Base64.getUrlDecoder.decode(protectedKey.value)
      if bytes.length <= 1 + nonceLength || bytes(0) != version then
        throw BackendError.Conflict("本机模型密钥无法读取，请重新保存 Key")
      val master = readMasterKey(location)
      val cipher = Cipher.getInstance("AES/GCM/NoPadding")
      val plain = try
        cipher.init(
          Cipher.DECRYPT_MODE,
          new SecretKeySpec(master, "AES"),
          new GCMParameterSpec(128, bytes.slice(1, 1 + nonceLength))
        )
        cipher.doFinal(bytes.drop(1 + nonceLength))
      finally Arrays.fill(master, 0.toByte)
      try ModelApiKey.fromString(new String(plain, StandardCharsets.UTF_8))
          .fold(error => throw BackendError.Conflict(error), identity)
      finally Arrays.fill(plain, 0.toByte)
    catch
      case error: BackendError => throw error
      case _: Exception => throw BackendError.Conflict("本机模型密钥无法读取，请重新保存 Key")

  private def readMasterKey(location: Path): Array[Byte] = synchronized {
    Files.createDirectories(location.getParent)
    if !Files.exists(location) then
      val generated = Array.ofDim[Byte](masterKeyLength)
      random.nextBytes(generated)
      try Files.write(location, generated, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)
      catch
        case _: FileAlreadyExistsException => ()
      Arrays.fill(generated, 0.toByte)
    if Files.getFileStore(location).supportsFileAttributeView("posix") then
      Files.setPosixFilePermissions(location, PosixFilePermissions.fromString("rw-------"))
    val stored = Files.readAllBytes(location)
    if stored.length != masterKeyLength then
      throw BackendError.Conflict("本机模型密钥文件无效，请检查 .anonbot 目录")
    stored
  }
