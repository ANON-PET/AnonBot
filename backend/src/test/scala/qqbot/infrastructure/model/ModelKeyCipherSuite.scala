package qqbot.infrastructure.model

import munit.FunSuite

import java.nio.charset.StandardCharsets
import java.nio.file.Files

final class ModelKeyCipherSuite extends FunSuite:
  test("stored key is not plaintext and can be read with the same local master key") {
    val location = Files.createTempDirectory("anonbot-key-test").resolve("master.bin")
    val original = ModelApiKey.fromString("test-key-value-123456").toOption.get
    val protectedKey = ModelKeyCipher.protectAt(original, location)
    assert(!protectedKey.value.contains(original.value))
    assert(!new String(Files.readAllBytes(location), StandardCharsets.UTF_8).contains(original.value))
    assertEquals(ModelKeyCipher.revealAt(protectedKey, location), original)
  }

  test("a different local master key cannot reveal the stored key") {
    val directory = Files.createTempDirectory("anonbot-key-isolation")
    val original = ModelApiKey.fromString("test-key-value-123456").toOption.get
    val protectedKey = ModelKeyCipher.protectAt(original, directory.resolve("first.bin"))
    intercept[qqbot.shared.model.BackendError.Conflict] {
      ModelKeyCipher.revealAt(protectedKey, directory.resolve("second.bin"))
    }
  }
