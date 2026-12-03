package qqbot.microservices.accounts.objects

private[accounts] final case class StoredUserCredentials(
  user: UserAccount,
  passwordSalt: PasswordSalt,
  passwordHash: PasswordHash
)
