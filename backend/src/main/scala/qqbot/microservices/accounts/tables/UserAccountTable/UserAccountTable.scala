package qqbot.microservices.accounts.tables.UserAccountTable

import cats.effect.IO
import qqbot.microservices.accounts.objects.UserRole
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.accounts.objects.UserAccount
import qqbot.microservices.accounts.objects.{DisplayName, PasswordHash, PasswordSalt, StoredUserCredentials, Username}
import qqbot.shared.model.Timestamp

import java.sql.{Connection, ResultSet}

object UserAccountTable:
  private val insertSql =
    """
      |INSERT INTO user_accounts (
      |  username, display_name, role, password_salt, password_hash
      |)
      |VALUES (?, ?, ?, ?, ?)
      |RETURNING id, username, display_name, role, created_at
      |""".stripMargin

  def insert(
    connection: Connection,
    username: Username,
    displayName: DisplayName,
    role: UserRole,
    passwordSalt: PasswordSalt,
    passwordHash: PasswordHash
  ): IO[UserAccount] =
    IO.blocking {
      val statement = connection.prepareStatement(insertSql)
      try
        statement.setString(1, username.value)
        statement.setString(2, displayName.value)
        statement.setString(3, UserRole.toString(role))
        statement.setString(4, passwordSalt.value)
        statement.setString(5, passwordHash.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then readUser(rows)
          else throw new IllegalStateException("User insert returned no row")
        finally rows.close()
      finally statement.close()
    }

  private val findByIdSql =
    """
      |SELECT id, username, display_name, role, created_at
      |FROM user_accounts
      |WHERE id = ?
      |""".stripMargin

  def findById(
    connection: Connection,
    id: UserId
  ): IO[Option[UserAccount]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByIdSql)
      try
        statement.setLong(1, id.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readUser(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val findByUsernameSql =
    """
      |SELECT id, username, display_name, role, created_at
      |FROM user_accounts
      |WHERE username = ?
      |""".stripMargin

  def findByUsername(
    connection: Connection,
    username: Username
  ): IO[Option[UserAccount]] =
    IO.blocking {
      val statement = connection.prepareStatement(findByUsernameSql)
      try
        statement.setString(1, username.value)
        val rows = statement.executeQuery()
        try if rows.next() then Some(readUser(rows)) else None
        finally rows.close()
      finally statement.close()
    }

  private val findCredentialsByUsernameSql =
    """
      |SELECT id, username, display_name, role, created_at,
      |       password_salt, password_hash
      |FROM user_accounts
      |WHERE username = ?
      |  AND password_salt IS NOT NULL
      |  AND password_hash IS NOT NULL
      |""".stripMargin

  def findCredentialsByUsername(
    connection: Connection,
    username: Username
  ): IO[Option[StoredUserCredentials]] =
    IO.blocking {
      val statement = connection.prepareStatement(findCredentialsByUsernameSql)
      try
        statement.setString(1, username.value)
        val rows = statement.executeQuery()
        try
          if rows.next() then
            Some(
              StoredUserCredentials(
                user = readUser(rows),
                passwordSalt = PasswordSalt(rows.getString("password_salt")),
                passwordHash = PasswordHash(rows.getString("password_hash"))
              )
            )
          else None
        finally rows.close()
      finally statement.close()
    }

  private val setInitialPasswordSql =
    """
      |UPDATE user_accounts
      |SET password_salt = ?, password_hash = ?
      |WHERE username = ?
      |  AND password_salt IS NULL
      |  AND password_hash IS NULL
      |""".stripMargin

  def setInitialPassword(
    connection: Connection,
    username: Username,
    passwordSalt: PasswordSalt,
    passwordHash: PasswordHash
  ): IO[Boolean] =
    IO.blocking {
      val statement = connection.prepareStatement(setInitialPasswordSql)
      try
        statement.setString(1, passwordSalt.value)
        statement.setString(2, passwordHash.value)
        statement.setString(3, username.value)
        statement.executeUpdate() == 1
      finally statement.close()
    }

  private def readUser(rows: ResultSet): UserAccount =
    UserAccount(
      id = readStored("id", rows.getLong("id"))(UserId.fromLong),
      username = readStored("username", rows.getString("username"))(
        Username.fromString
      ),
      displayName = readStored("display_name", rows.getString("display_name"))(
        DisplayName.fromString
      ),
      role = UserRole
        .fromString(rows.getString("role"))
        .fold(error => throw new IllegalStateException(error), identity),
      createdAt = Timestamp.fromInstant(rows.getTimestamp("created_at").toInstant)
    )

  private def readStored[Value](
    columnName: String,
    rawValue: String
  )(parse: String => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )

  private def readStored[Value](
    columnName: String,
    rawValue: Long
  )(parse: Long => Either[String, Value]): Value =
    parse(rawValue).fold(
      error => throw new IllegalStateException(s"Invalid $columnName: $error"),
      identity
    )
