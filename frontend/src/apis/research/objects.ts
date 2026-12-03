export type ResearchPlatform = 'bilibili' | 'heybox' | 'douyin'

export interface ResearchItem {
  id: number
  ownerId: number
  platform: ResearchPlatform
  sourceUrl: string
  title: string
  summary: string
  createdAt: string
}

export interface InspectedResearchSource {
  sourceUrl: string
  platform: ResearchPlatform
  title: string
  description: string | null
  author: string | null
}

export interface CreateResearchDigestResponse { item: ResearchItem }
export interface InspectResearchSourceResponse { source: InspectedResearchSource }
export interface ListResearchItemsResponse { items: ResearchItem[] }
export interface DeleteResearchItemResponse { deletedItemId: number }

export interface DiscoveredResearchSource {
  source: InspectedResearchSource
  matchedTerms: string[]
}

export interface DiscoverResearchSourcesResponse {
  sources: DiscoveredResearchSource[]
}

export interface ResearchWatch {
  id: number
  ownerId: number
  platform: ResearchPlatform
  query: string
  preference: string
  lastAttemptAt: string | null
  lastCheckedAt: string | null
  lastError: string | null
  createdAt: string
}

export interface ResearchCandidate {
  id: number
  watchId: number
  source: InspectedResearchSource
  matchCount: number
  createdAt: string
}

export interface CreateResearchWatchResponse { watch: ResearchWatch }
export interface ListResearchWatchesResponse {
  watches: ResearchWatch[]
  candidates: ResearchCandidate[]
}
export interface DeleteResearchWatchResponse { deletedWatchId: number }

export type ResearchMentionStatus = 'draft' | 'approved' | 'sending' | 'published' | 'failed'
export interface ResearchMentionProfile {
  id: number; ownerId: number; platform: 'bilibili' | 'heybox'
  accountId: string; displayName: string
}
export interface ResearchMentionDraft {
  id: number; ownerId: number; platform: 'bilibili' | 'heybox'
  sourceUrl: string; title: string; accountId: string; displayName: string
  text: string; status: ResearchMentionStatus
  remoteCommentId: string | null; failureReason: string | null; createdAt: string
}
export interface ResearchMentionProfileResponse { profile: ResearchMentionProfile }
export interface DeleteResearchMentionProfileResponse { deletedPlatform: ResearchPlatform }
export interface ListResearchMentionsResponse {
  profiles: ResearchMentionProfile[]; drafts: ResearchMentionDraft[]
  bilibiliConnectorConfigured: boolean; heyboxConnectorConfigured: boolean
}
export interface ResearchMentionDraftResponse { draft: ResearchMentionDraft }
export interface DeleteResearchMentionDraftResponse { deletedDraftId: number }
