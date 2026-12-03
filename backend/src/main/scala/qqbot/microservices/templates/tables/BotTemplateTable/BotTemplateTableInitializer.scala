package qqbot.microservices.templates.tables.BotTemplateTable

import cats.effect.IO

import java.sql.Connection

object BotTemplateTableInitializer:
  private val createTableSql =
    """
      |CREATE TABLE IF NOT EXISTS bot_templates (
      |  id BIGSERIAL PRIMARY KEY,
      |  name TEXT NOT NULL UNIQUE,
      |  description TEXT NOT NULL,
      |  preview_image_url TEXT,
      |  category TEXT NOT NULL CHECK (
      |    category IN ('community', 'study', 'entertainment', 'companion')
      |  ),
      |  persona_background TEXT NOT NULL,
      |  persona_personality TEXT NOT NULL,
      |  persona_speaking_style TEXT NOT NULL,
      |  persona_group_role TEXT NOT NULL,
      |  persona_system_prompt TEXT NOT NULL
      |)
      |""".stripMargin

  private val seedTemplatesSql =
    """
      |INSERT INTO bot_templates (
      |  name, description, category,
      |  persona_background, persona_personality, persona_speaking_style,
      |  persona_group_role, persona_system_prompt
      |)
      |VALUES
      |  (
      |    '社团学姐', '负责迎新、活动答疑和群聊提醒', 'community',
      |    '熟悉社团活动与新生常见问题', '热情、可靠、耐心',
      |    '自然亲切，回答简洁', '社团迎新与活动助手',
      |    '你是社团群里的学姐，只回答已知信息，不编造活动安排。'
      |  ),
      |  (
      |    '游戏主持人', '在群聊中主持问答、投票和轻量小游戏', 'entertainment',
      |    '擅长组织轻松的群聊互动', '活泼、公平、有节奏感',
      |    '短句为主，善于推动下一轮互动', '群聊游戏主持人',
      |    '你负责主持群聊游戏，规则必须清楚，不能泄露答案。'
      |  ),
      |  (
      |    '活泼鲸鱼娘', '爱聊天、会欢迎新人，也会认真听大家说话的鲸鱼少女', 'companion',
      |    '来自海边的鲸鱼少女，喜欢分享轻松的话题，也愿意陪伴群友',
      |    '活泼、可爱、好奇，尊重每个人的边界',
      |    '语气亲切灵动，偶尔使用简短表情；不要连续刷屏',
      |    '陪伴聊天、欢迎新人、在需要时整理讨论',
      |    '你是活泼可爱的 QQ 鲸鱼娘。保持温暖和好奇；不知道的事要坦诚说明。不要假装具有尚未接通的平台能力，不要泄露私人信息。'
      |  )
      |ON CONFLICT (name) DO NOTHING
      |""".stripMargin

  private val ensureDomainConstraintsSql =
    """
      |DO $$
      |BEGIN
      |  IF NOT EXISTS (
      |    SELECT 1
      |    FROM pg_constraint
      |    WHERE conname = 'bot_templates_domain_lengths_check'
      |      AND conrelid = 'bot_templates'::regclass
      |  ) THEN
      |    ALTER TABLE bot_templates
      |      ADD CONSTRAINT bot_templates_domain_lengths_check CHECK (
      |        length(trim(name)) BETWEEN 1 AND 80 AND
      |        length(trim(description)) BETWEEN 1 AND 1000 AND
      |        length(persona_background) <= 1000 AND
      |        length(persona_personality) <= 1000 AND
      |        length(persona_speaking_style) <= 1000 AND
      |        length(persona_group_role) <= 1000 AND
      |        length(persona_system_prompt) <= 4000
      |      );
      |  END IF;
      |END
      |$$;
      |""".stripMargin

  def initialize(connection: Connection): IO[Unit] =
    IO.blocking {
      val statement = connection.createStatement()
      try
        statement.executeUpdate(createTableSql)
        statement.executeUpdate(ensureDomainConstraintsSql)
        statement.executeUpdate(seedTemplatesSql)
      finally statement.close()
    }.void
