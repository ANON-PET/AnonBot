package qqbot.microservices.research.api

import cats.effect.IO
import qqbot.infrastructure.api.APIMessage
import qqbot.microservices.accounts.objects.UserId
import qqbot.microservices.research.objects.ResearchMentionDraftId
import qqbot.microservices.research.objects.apiTypes.ResearchMentionDraftResponse
import qqbot.microservices.research.tables.ResearchMentionDraftTable.ResearchMentionDraftTable
import qqbot.microservices.research.tables.ResearchMentionProfileTable.ResearchMentionProfileTable
import qqbot.shared.model.BackendError
import java.sql.Connection

final case class ApproveResearchMentionDraftMessage(trustedUserId: UserId, draftId: ResearchMentionDraftId)
    extends APIMessage[ResearchMentionDraftResponse]:
  override def plan(connection: Connection): IO[ResearchMentionDraftResponse] =
    for
      draft <- ResearchMentionDraftTable.find(connection, draftId, trustedUserId)
        .flatMap(IO.fromOption(_)(BackendError.NotFound("ResearchMentionDraft", draftId.value.toString)))
      profile <- ResearchMentionProfileTable.find(connection, trustedUserId, draft.platform)
        .flatMap(IO.fromOption(_)(BackendError.Conflict("@ 账号已移除，请重新设置")))
      _ <- IO.raiseUnless(profile.accountId == draft.accountId && profile.displayName == draft.displayName)(
        BackendError.Conflict("@ 账号已改变，请删除旧草稿并重新生成")
      )
      _ <- IO.raiseUnless(draft.text.value.contains(s"@${draft.displayName.value}"))(
        BackendError.Validation("评论正文必须包含当前 @ 用户名")
      )
      approved <- ResearchMentionDraftTable.approve(connection, draftId, trustedUserId)
        .flatMap(IO.fromOption(_)(BackendError.Conflict("草稿不是待审核状态")))
    yield ResearchMentionDraftResponse(approved)
