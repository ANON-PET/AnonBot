package qqbot.microservices.research.utils

import qqbot.microservices.research.objects.{
  DiscoveredResearchSource,
  InspectedResearchSource,
  ResearchPreference,
  ResearchSearchQuery
}

private[research] object ResearchSourceMatcher:
  def select(
    sources: List[InspectedResearchSource],
    query: ResearchSearchQuery,
    preference: ResearchPreference
  ): List[DiscoveredResearchSource] =
    val queryTerms = terms(query.value)
    val preferenceTerms = terms(preference.value)
    sources.flatMap { source =>
      val searchable = List(source.title.value, source.description.map(_.value).getOrElse(""))
        .mkString(" ").toLowerCase
      val matchedQuery = queryTerms.filter(searchable.contains)
      val matchedPreference = preferenceTerms.filter(searchable.contains)
      if matchedQuery.length != queryTerms.length then None
      else Some(
        DiscoveredResearchSource(source, (matchedQuery ++ matchedPreference).distinct)
      )
    }.distinctBy(_.source.sourceUrl.value)
      .sortBy(candidate => -candidate.matchedTerms.size).take(12)

  private def terms(raw: String): List[String] =
    raw.toLowerCase.split("[\\s,，、]+", -1).toList.filter(_.nonEmpty).distinct
