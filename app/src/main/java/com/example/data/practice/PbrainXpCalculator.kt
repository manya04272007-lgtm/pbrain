package com.example.data.practice

import com.example.model.PbrainActivityTelemetry

data class PbrainXpBreakdown(
  val practiceSolvedCount: Int,
  val bugHunterSolvedCount: Int,
  val outputMasterSolvedCount: Int,
  val cappedSuccessfulRuns: Int,
  val practiceXp: Int,
  val bugHunterXp: Int,
  val outputMasterXp: Int,
  val runXp: Int,
  val totalXp: Int
)

/**
 * Single source of truth for verified XP calculation on Android.
 * Matches Web Companion's PBrainXpCalculator verbatim:
 *   totalXp = (uniquePractice * 25) + (uniqueBugHunter * 20) + (uniqueOutputMaster * 15) + (min(successfulRuns, 20) * 5)
 * Legacy IDs prefixed with bug_/bh_/out_/om_ inside solvedPracticeIds are excluded from practice XP
 * and migrated into their respective buckets so no challenge is ever double-counted.
 */
object PbrainXpCalculator {
  const val XP_PER_PRACTICE_PROBLEM = 25
  const val XP_PER_BUG_HUNTER = 20
  const val XP_PER_OUTPUT_MASTER = 15
  const val XP_PER_SUCCESSFUL_RUN = 5
  const val MAX_RUN_XP_COUNT = 20

  fun normalizeId(raw: String?): String = raw?.trim()?.lowercase().orEmpty()

  private const val LEGACY_WEB_BUG_PREFIX = "prac_mcq_bugchallenges_"
  private const val LEGACY_WEB_OUTPUT_PREFIX = "prac_mcq_outputchallenges_"

  fun isBugLegacyId(normalizedId: String): Boolean =
    normalizedId.startsWith(LEGACY_WEB_BUG_PREFIX) ||
      normalizedId.startsWith("bug_") ||
      normalizedId.startsWith("bh_") ||
      (normalizedId.startsWith("bug") && normalizedId.length > 3 && normalizedId.drop(3).all { it.isDigit() })

  fun isOutputLegacyId(normalizedId: String): Boolean =
    normalizedId.startsWith(LEGACY_WEB_OUTPUT_PREFIX) ||
      normalizedId.startsWith("out_") ||
      normalizedId.startsWith("om_") ||
      (normalizedId.startsWith("out") && normalizedId.length > 3 && normalizedId.drop(3).all { it.isDigit() })

  fun canonicalBugId(raw: String?): String {
    val norm = normalizeId(raw)
    if (norm.isEmpty()) return ""
    return if (norm.startsWith(LEGACY_WEB_BUG_PREFIX)) {
      norm.removePrefix(LEGACY_WEB_BUG_PREFIX)
    } else {
      norm
    }
  }

  fun canonicalOutputId(raw: String?): String {
    val norm = normalizeId(raw)
    if (norm.isEmpty()) return ""
    return if (norm.startsWith(LEGACY_WEB_OUTPUT_PREFIX)) {
      norm.removePrefix(LEGACY_WEB_OUTPUT_PREFIX)
    } else {
      norm
    }
  }

  fun extractLegacyBugIds(solvedPracticeIds: Set<String>): Set<String> =
    solvedPracticeIds
      .map(::normalizeId)
      .filter { it.isNotEmpty() && isBugLegacyId(it) }
      .map(::canonicalBugId)
      .filter { it.isNotEmpty() }
      .toSet()

  fun extractLegacyOutputIds(solvedPracticeIds: Set<String>): Set<String> =
    solvedPracticeIds
      .map(::normalizeId)
      .filter { it.isNotEmpty() && isOutputLegacyId(it) }
      .map(::canonicalOutputId)
      .filter { it.isNotEmpty() }
      .toSet()

  fun computeBreakdown(
    solvedPracticeIds: Set<String>,
    bugHunterSolvedIds: Set<String>,
    outputMasterSolvedIds: Set<String>,
    successfulPrograms: Int
  ): PbrainXpBreakdown {
    val normPractice = solvedPracticeIds.map(::normalizeId).filter { it.isNotEmpty() }.toSet()
    val purePractice = normPractice.filterNot { isBugLegacyId(it) || isOutputLegacyId(it) }.toSet()
    val uniqueBugs = (bugHunterSolvedIds.map(::canonicalBugId).filter { it.isNotEmpty() }.toSet()) +
      normPractice.filter(::isBugLegacyId).map(::canonicalBugId).filter { it.isNotEmpty() }
    val uniqueOutputs = (outputMasterSolvedIds.map(::canonicalOutputId).filter { it.isNotEmpty() }.toSet()) +
      normPractice.filter(::isOutputLegacyId).map(::canonicalOutputId).filter { it.isNotEmpty() }
    val cappedRuns = successfulPrograms.coerceIn(0, MAX_RUN_XP_COUNT)

    val practiceXp = purePractice.size * XP_PER_PRACTICE_PROBLEM
    val bugXp = uniqueBugs.size * XP_PER_BUG_HUNTER
    val outputXp = uniqueOutputs.size * XP_PER_OUTPUT_MASTER
    val runXp = cappedRuns * XP_PER_SUCCESSFUL_RUN
    val totalXp = practiceXp + bugXp + outputXp + runXp

    return PbrainXpBreakdown(
      practiceSolvedCount = purePractice.size,
      bugHunterSolvedCount = uniqueBugs.size,
      outputMasterSolvedCount = uniqueOutputs.size,
      cappedSuccessfulRuns = cappedRuns,
      practiceXp = practiceXp,
      bugHunterXp = bugXp,
      outputMasterXp = outputXp,
      runXp = runXp,
      totalXp = totalXp
    )
  }

  fun computeBreakdown(telemetry: PbrainActivityTelemetry): PbrainXpBreakdown =
    computeBreakdown(
      solvedPracticeIds = telemetry.solvedPracticeIds,
      bugHunterSolvedIds = telemetry.bugHunterSolvedIds,
      outputMasterSolvedIds = telemetry.outputMasterSolvedIds,
      successfulPrograms = telemetry.successfulPrograms
    )
}
