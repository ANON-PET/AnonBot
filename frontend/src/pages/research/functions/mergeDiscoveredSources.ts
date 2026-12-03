import type { DiscoveredResearchSource } from '@/apis/research/objects'

export function mergeDiscoveredSources(groups: DiscoveredResearchSource[][]): DiscoveredResearchSource[] {
  const byUrl = new Map<string, DiscoveredResearchSource>()
  for (const source of groups.flat()) {
    const existing = byUrl.get(source.source.sourceUrl)
    if (!existing || source.matchedTerms.length > existing.matchedTerms.length) {
      byUrl.set(source.source.sourceUrl, source)
    }
  }
  return [...byUrl.values()].sort((left, right) => right.matchedTerms.length - left.matchedTerms.length)
}
