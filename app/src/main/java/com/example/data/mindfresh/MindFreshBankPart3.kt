package com.example.data.mindfresh

import com.example.data.mindfresh.MindFreshQuestionBuilder.buildMcq
import com.example.data.mindfresh.MindFreshQuestionBuilder.numericWrongs
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshQuestion

internal object MindFreshBankPart3 {

  fun sequencePuzzles(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val a = (i % 8) + 2
          val b = (i % 6) + 3
          val s = listOf(a, b, a + b, a + 2 * b, 2 * a + 3 * b)
          val next = s[3] + s[4]
          list.add(
            buildMcq(
              "seq_fib_$i",
              MindFreshCategory.SEQUENCE_PUZZLES,
              diff,
              "Predict next term (#${i + 1}): ${s.joinToString(", ")}, ?",
              next.toString(),
              numericWrongs(next),
              "Fibonacci-like recurrence: each term sums its two predecessors (${s[3]} + ${s[4]} = $next)."
            )
          )
        }
        1 -> {
          val start = (i % 10) + 5
          val baseGap = (i % 4) + 2
          val t1 = start
          val t2 = t1 + baseGap
          val t3 = t2 + baseGap * 2
          val t4 = t3 + baseGap * 3
          val next = t4 + baseGap * 4
          list.add(
            buildMcq(
              "seq_step_$i",
              MindFreshCategory.SEQUENCE_PUZZLES,
              diff,
              "Growing difference sequence (#${i + 1}): $t1, $t2, $t3, $t4, ?",
              next.toString(),
              numericWrongs(next),
              "Differences grow as +$baseGap, +${baseGap * 2}, +${baseGap * 3}, +${baseGap * 4} -> $t4 + ${baseGap * 4} = $next."
            )
          )
        }
        2 -> {
          val offset = (i % 7) + 1
          val terms = (1..4).map { n -> n * n * n + offset }
          val next = 5 * 5 * 5 + offset
          list.add(
            buildMcq(
              "seq_cube_$i",
              MindFreshCategory.SEQUENCE_PUZZLES,
              diff,
              "Cube-offset series (#${i + 1}): ${terms.joinToString(", ")}, ?",
              next.toString(),
              numericWrongs(next),
              "Term n = n^3 + $offset -> 5^3 + $offset = 125 + $offset = $next."
            )
          )
        }
        else -> {
          val init = (i % 5) + 3
          val ratio = 2 + (i % 2)
          val t1 = init
          val t2 = t1 * ratio
          val t3 = t2 * ratio
          val t4 = t3 * ratio
          val next = t4 * ratio
          list.add(
            buildMcq(
              "seq_geo_$i",
              MindFreshCategory.SEQUENCE_PUZZLES,
              diff,
              "Geometric progression (#${i + 1}): $t1, $t2, $t3, $t4, ?",
              next.toString(),
              numericWrongs(next, listOf(-ratio * 2, ratio * 2, 10, -10)),
              "Common ratio is x$ratio -> $t4 * $ratio = $next."
            )
          )
        }
      }
    }
    return list
  }

  fun oddOneOut(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    val primeGroups = listOf(
      Pair(listOf(11, 13, 17, 19), 15) to "15 is composite (3 * 5); all others are prime.",
      Pair(listOf(23, 29, 31, 37), 27) to "27 = 3^3 is composite; all others are prime.",
      Pair(listOf(41, 43, 47, 53), 49) to "49 = 7^2 is composite; all others are prime.",
      Pair(listOf(59, 61, 67, 71), 63) to "63 = 7 * 9 is composite; all others are prime."
    )
    val squareGroups = listOf(
      Pair(listOf(16, 25, 36, 49), 48) to "48 is not a perfect square.",
      Pair(listOf(64, 81, 100, 121), 110) to "110 is not a perfect square.",
      Pair(listOf(9, 144, 169, 196), 150) to "150 is not a perfect square.",
      Pair(listOf(4, 225, 256, 289), 240) to "240 is not a perfect square."
    )
    val techGroups = listOf(
      Pair(listOf("Stack", "Queue", "Linked List", "Binary Tree"), "Compiler") to "Compiler is a translation tool; others are data structures.",
      Pair(listOf("Python", "Kotlin", "C++", "Java"), "Linux") to "Linux is an operating system kernel; others are programming languages.",
      Pair(listOf("ggplot2", "Matplotlib", "Seaborn", "Lattice"), "Dijkstra") to "Dijkstra is a graph shortest-path algorithm; others are plotting libraries.",
      Pair(listOf("RAM", "L1 Cache", "Register", "SSD"), "HTTPS") to "HTTPS is a network protocol; others are storage/memory tiers.",
      Pair(listOf("Merge Sort", "Quick Sort", "Heap Sort", "Timsort"), "BFS") to "BFS is graph traversal; others are sorting algorithms."
    )

    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val (pair, reason) = primeGroups[i % primeGroups.size]
          val nums = pair.first.map { it + ((i / 4) * 0) }
          val items = nums.take(3) + pair.second
          list.add(
            buildMcq(
              "odd_prime_$i",
              MindFreshCategory.ODD_ONE_OUT,
              diff,
              "Odd One Out (#${i + 1}): Pick the number that breaks primality among [${items.joinToString(", ")}]:",
              pair.second.toString(),
              nums.take(3).map { it.toString() },
              reason
            )
          )
        }
        1 -> {
          val (pair, reason) = squareGroups[i % squareGroups.size]
          val items = pair.first.take(3) + pair.second
          list.add(
            buildMcq(
              "odd_sq_$i",
              MindFreshCategory.ODD_ONE_OUT,
              diff,
              "Odd One Out (#${i + 1}): Spot the non-square outlier in [${items.joinToString(", ")}]:",
              pair.second.toString(),
              pair.first.take(3).map { it.toString() },
              reason
            )
          )
        }
        2 -> {
          val (pair, reason) = techGroups[i % techGroups.size]
          val items = pair.first.take(3) + pair.second
          list.add(
            buildMcq(
              "odd_tech_$i",
              MindFreshCategory.ODD_ONE_OUT,
              diff,
              "Concept Grouping (#${i + 1}): Identify the odd item out among [${items.joinToString(", ")}]:",
              pair.second,
              pair.first.take(3),
              reason
            )
          )
        }
        else -> {
          val factor = (i % 6) + 3
          val m1 = factor * 2
          val m2 = factor * 5
          val m3 = factor * 7
          val outlier = factor * 4 + 1
          val all = listOf(m1, outlier, m2, m3)
          list.add(
            buildMcq(
              "odd_mult_$i",
              MindFreshCategory.ODD_ONE_OUT,
              diff,
              "Divisibility Outlier (#${i + 1}): All except ONE are exact multiples of $factor in [${all.joinToString(", ")}]. Which one is the outlier?",
              outlier.toString(),
              listOf(m1.toString(), m2.toString(), m3.toString()),
              "$outlier leaves remainder 1 when divided by $factor; $m1, $m2, $m3 are clean multiples."
            )
          )
        }
      }
    }
    return list
  }

  fun criticalThinking(): List<MindFreshQuestion> {
    val scenarios = listOf(
      Triple("A study notes cities with more ice-cream shops also report higher drowning rates and recommends banning ice cream.", "Ignoring a confounding variable (summer heat drives both)", "Correlation does not prove causation—warm weather elevates both swimming and ice-cream sales."),
      Triple("A product team surveys ONLY users who gave 5-star reviews to ask if any bugs exist and concludes the app has zero bugs.", "Severe selection / survivorship bias in the sample", "Surveying satisfied reviewers systematically excludes users experiencing crashes."),
      Triple("An engineer says: 'Either our database or DNS is slow. DNS pings take 2ms (fast), so the database MUST be slow.' Valid reasoning?", "Yes — Disjunctive Syllogism (A or B, not A -> B)", "Assuming the premise 'A or B' holds, ruling out B validates A."),
      Triple("Two models have 99% accuracy on a dataset where 99% of users never buy anything. What critical flaw undermines this claim?", "Accuracy paradox on severely imbalanced classes", "Predicting 'No Purchase' for everyone already reaches 99% accuracy with zero predictive value."),
      Triple("A startup boasts 'Our revenue grew 100% this month!' without mentioning last month revenue was $50.", "Missing absolute baseline hides trivial scale", "Large percentage spikes over tiny denominators can mislead non-technical readers."),
      Triple("Rule: 'Every senior engineer passed the systems exam.' Rahul passed the systems exam. Can we deduce Rahul is a senior engineer?", "No — Converse fallacy (passing is necessary, not sufficient)", "Other non-senior engineers or interns could also have passed the exam."),
      Triple("After launching feature X on Monday, server CPU spiked 40%. Did feature X definitely cause the spike?", "Only if traffic, cron jobs, and concurrent deploys stayed controlled", "Other Monday events or seasonal load spikes could account for CPU rise."),
      Triple("An ad claims '9 out of 10 users preferred Version B' based on a 10-person internal company poll.", "Tiny unrepresentative sample size + internal confirmation bias", "N=10 non-blinded colleagues lacks statistical power and external validity."),
      Triple("If an algorithm passes 5 happy-path unit tests, why is claiming 'zero bugs possible' unsafe?", "Tests prove presence of handled paths, never absence of edge-case defects", "Nulls, concurrency races, overflow, and scale bottlenecks require dedicated boundary testing.")
    )

    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val (stmt, ans, exp) = scenarios[i % scenarios.size]
      val wrongs = listOf(
        "Sample size exceeds global population",
        "All observations prove deterministic causation",
        "Conclusion adds redundant Big-O overhead"
      )
      val contextTag = if (i < scenarios.size) "" else " [Case #${i + 1}]"
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      list.add(
        buildMcq(
          "ct_case_$i",
          MindFreshCategory.CRITICAL_THINKING,
          diff,
          "$stmt$contextTag — Evaluate the argument:",
          ans,
          wrongs,
          exp
        )
      )
    }
    return list
  }

  fun mathematicalReasoning(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val red = (i % 5) + 3
          val blue = (i % 4) + 2
          val total = red + blue
          list.add(
            buildMcq(
              "mr_prob_$i",
              MindFreshCategory.MATHEMATICAL_REASONING,
              diff,
              "Pigeonhole & Bag (#${i + 1}): A pouch has $red red tokens and $blue blue tokens. Minimum draws blindfolded to GUARANTEE at least 2 tokens of the SAME color?",
              "3 draws",
              listOf("2 draws", "${red + 1} draws", "$total draws"),
              "With 2 colors, worst case of first 2 draws is 1 Red + 1 Blue; the 3rd draw guarantees a matching pair."
            )
          )
        }
        1 -> {
          val exp = (i % 7) + 4
          val modVal = (1 shl exp)
          list.add(
            buildMcq(
              "mr_log_$i",
              MindFreshCategory.MATHEMATICAL_REASONING,
              diff,
              "Logarithmic Reasoning (#${i + 1}): What is the exact value of log2($modVal)?",
              exp.toString(),
              numericWrongs(exp, listOf(-1, 1, 2)),
              "Because 2^$exp = $modVal, log2($modVal) = $exp."
            )
          )
        }
        2 -> {
          val n = (i % 6) + 5
          val choose2 = n * (n - 1) / 2
          list.add(
            buildMcq(
              "mr_comb_$i",
              MindFreshCategory.MATHEMATICAL_REASONING,
              diff,
              "Combinatorics (#${i + 1}): How many distinct 2-person coding pairs can be formed from a squad of $n students?",
              "$choose2 pairs",
              listOf("${n * n} pairs", "${n * (n - 1)} pairs", "${choose2 + n} pairs"),
              "C($n, 2) = $n * ${n - 1} / 2 = $choose2."
            )
          )
        }
        else -> {
          val pctA = 20 + (i % 5) * 10
          val base = 200 + (i % 6) * 50
          val after = base + (base * pctA / 100)
          list.add(
            buildMcq(
              "mr_pct_$i",
              MindFreshCategory.MATHEMATICAL_REASONING,
              diff,
              "Quantitative Bounds (#${i + 1}): Increasing server throughput $base req/s by $pctA% yields what new capacity?",
              "$after req/s",
              listOf("${after + 25} req/s", "${base + pctA} req/s", "${after - 20} req/s"),
              "$base * (1 + $pctA/100) = $base + ${base * pctA / 100} = $after req/s."
            )
          )
        }
      }
    }
    return list
  }

  fun visualPuzzles(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val n = (i % 5) + 3
          val corners = 8
          val edgesWith2Faces = 12 * (n - 2)
          val interior1Face = 6 * (n - 2) * (n - 2)
          val askEdges = (i % 2 == 0)
          if (askEdges) {
            list.add(
              buildMcq(
                "vis_cube2_$i",
                MindFreshCategory.VISUAL_PUZZLES,
                diff,
                "3D Cube Slicing (#${i + 1}): A solid painted cube is cut evenly into ${n}x${n}x${n} unit cubes (${n * n * n} cubes total). How many small cubes have paint on EXACTLY 2 faces?",
                edgesWith2Faces.toString(),
                numericWrongs(edgesWith2Faces, listOf(-4, 4, 8)),
                "Cubes with 2 painted faces lie along the 12 edges excluding corners: 12 * ($n - 2) = $edgesWith2Faces."
              )
            )
          } else {
            list.add(
              buildMcq(
                "vis_cube1_$i",
                MindFreshCategory.VISUAL_PUZZLES,
                diff,
                "3D Cube Slicing (#${i + 1}): A painted cube is sliced into ${n}x${n}x${n} smaller cubes. How many small cubes have paint on ONLY 1 face?",
                interior1Face.toString(),
                numericWrongs(interior1Face, listOf(-6, 6, 12)),
                "1-face cubes sit inside each of the 6 faces: 6 * ($n - 2)^2 = $interior1Face (and corners always total $corners)."
              )
            )
          }
        }
        1 -> {
          val cols = (i % 4) + 2
          val squares = (1..cols).sumOf { k -> k * k }
          list.add(
            buildMcq(
              "vis_sqgrid_$i",
              MindFreshCategory.VISUAL_PUZZLES,
              diff,
              "Visual Grid Count (#${i + 1}): Count ALL squares of ANY size (1x1, 2x2, ...) inside a symmetric ${cols}x${cols} checkerboard grid:",
              squares.toString(),
              listOf((cols * cols).toString(), (squares + cols).toString(), (squares - 1).coerceAtLeast(1).toString()),
              "Sum of k^2 for k = 1..$cols equals $squares total squares."
            )
          )
        }
        2 -> {
          val h = (i % 10) + 1
          val m = listOf(15, 20, 30, 45)[i % 4]
          val totalMins = 12 * 60 - (h * 60 + m)
          val mirH = (totalMins / 60).let { if (it == 0) 12 else it }
          val mirM = totalMins % 60
          val ans = String.format("%d:%02d", mirH, mirM)
          list.add(
            buildMcq(
              "vis_mirror_$i",
              MindFreshCategory.VISUAL_PUZZLES,
              diff,
              "Mirror Reflection (#${i + 1}): An analog clock reads $h:${String.format("%02d", m)}. What time does it show when viewed in a vertical mirror?",
              ans,
              listOf("${12 - h}:${String.format("%02d", m)}", "${h}:${String.format("%02d", 60 - m)}", "${(mirH + 1).let { if (it > 12) 1 else it }}:${String.format("%02d", mirM)}"),
              "Mirror reflection subtracts clock time from 11:60 (12:00) -> $ans."
            )
          )
        }
        else -> {
          val sides = (i % 6) + 5
          val diagonals = sides * (sides - 3) / 2
          list.add(
            buildMcq(
              "vis_poly_$i",
              MindFreshCategory.VISUAL_PUZZLES,
              diff,
              "Polygon Geometry (#${i + 1}): How many interior diagonals can be drawn inside a convex $sides-sided polygon?",
              diagonals.toString(),
              numericWrongs(diagonals, listOf(-2, 3, 5)),
              "Formula n*(n-3)/2 = $sides * ${sides - 3} / 2 = $diagonals diagonals."
            )
          )
        }
      }
    }
    return list
  }
}
