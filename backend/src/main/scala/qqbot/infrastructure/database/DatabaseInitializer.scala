package qqbot.infrastructure.database

import cats.effect.IO
import qqbot.microservices.accounts.tables.UserAccountTable.UserAccountTableInitializer
import qqbot.microservices.accounts.tables.UserSessionTable.UserSessionTableInitializer
import qqbot.microservices.accounts.tables.UserModelKeyTable.UserModelKeyTableInitializer
import qqbot.microservices.bots.tables.BotProfileTable.BotProfileTableInitializer
import qqbot.microservices.conversations.tables.ChatMessageTable.ChatMessageTableInitializer
import qqbot.microservices.conversations.tables.BotMemoryTable.BotMemoryTableInitializer
import qqbot.microservices.conversations.tables.ConversationTable.ConversationTableInitializer
import qqbot.microservices.conversations.tables.MessageGenerationTable.MessageGenerationTableInitializer
import qqbot.microservices.deployments.tables.BotDeploymentTable.BotDeploymentTableInitializer
import qqbot.microservices.research.tables.ResearchItemTable.ResearchItemTableInitializer
import qqbot.microservices.research.tables.ResearchWatchTable.ResearchWatchTableInitializer
import qqbot.microservices.research.tables.ResearchCandidateTable.ResearchCandidateTableInitializer
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTableInitializer
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTableInitializer
import qqbot.microservices.publishing.tables.QzonePostTable.QzonePostTableInitializer
import qqbot.microservices.publishing.tables.QzoneAllowedAccountTable.QzoneAllowedAccountTableInitializer
import qqbot.microservices.publishing.tables.QzoneCommentTable.QzoneCommentTableInitializer
import qqbot.microservices.skills.tables.BotSkillTable.BotSkillTableInitializer
import qqbot.microservices.templates.tables.BotTemplateTable.BotTemplateTableInitializer

import java.sql.Connection

private[qqbot] object DatabaseInitializer:
  def initialize(connection: Connection): IO[Unit] =
    UserAccountTableInitializer.initialize(connection).flatMap(_ =>
      UserSessionTableInitializer.initialize(connection)
    ).flatMap(_ =>
      UserModelKeyTableInitializer.initialize(connection)
    ).flatMap(_ =>
      BotTemplateTableInitializer.initialize(connection)
    ).flatMap(_ =>
      BotProfileTableInitializer.initialize(connection)
    ).flatMap(_ =>
      BotSkillTableInitializer.initialize(connection)
    ).flatMap(_ =>
      BotDeploymentTableInitializer.initialize(connection)
    ).flatMap(_ =>
      ConversationTableInitializer.initialize(connection)
    ).flatMap(_ =>
      ChatMessageTableInitializer.initialize(connection)
    ).flatMap(_ =>
      MessageGenerationTableInitializer.initialize(connection)
    ).flatMap(_ =>
      BotMemoryTableInitializer.initialize(connection)
    ).flatMap(_ =>
      ResearchItemTableInitializer.initialize(connection)
    ).flatMap(_ =>
      ResearchWatchTableInitializer.initialize(connection)
    ).flatMap(_ =>
      ResearchCandidateTableInitializer.initialize(connection)
    ).flatMap(_ =>
      ResearchMentionProfileTableInitializer.initialize(connection)
    ).flatMap(_ =>
      ResearchMentionDraftTableInitializer.initialize(connection)
    ).flatMap(_ =>
      QzonePostTableInitializer.initialize(connection)
    ).flatMap(_ =>
      QzoneAllowedAccountTableInitializer.initialize(connection)
    ).flatMap(_ =>
      QzoneCommentTableInitializer.initialize(connection)
    )
