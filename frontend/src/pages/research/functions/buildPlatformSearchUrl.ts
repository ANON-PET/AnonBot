import type { ResearchPlatform } from '@/apis/research/objects'

export function buildPlatformSearchUrl(
  platform: ResearchPlatform,
  query: string,
): string | null {
  const normalized = query.trim()
  if (!normalized) return null
  const encoded = encodeURIComponent(normalized)
  if (platform === 'bilibili') {
    return `https://search.bilibili.com/all?keyword=${encoded}`
  }
  if (platform === 'douyin') {
    return `https://www.douyin.com/search/${encoded}?type=video`
  }
  return null
}
