package com.example.data.mindfresh

import com.example.data.mindfresh.MindFreshQuestionBuilder.buildMcq
import com.example.data.mindfresh.MindFreshQuestionBuilder.numericWrongs
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshQuestion

internal object MindFreshBankPart2 {

  fun memoryChallenges(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    val wordsPool = listOf("Binary", "Vertex", "Kotlin", "Lambda", "Matrix", "Packet", "Thread", "Kernel", "Tensor", "Vector", "Socket", "Signal")
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val len = 5 + (i % 3)
          val digits = (0 until len).map { ((i * 7 + it * 3) % 9) + 1 }
          val pos = (i % len) + 1
          val reversedPosVal = digits[len - pos]
          list.add(
            buildMcq(
              "mem_rev_$i",
              MindFreshCategory.MEMORY_CHALLENGES,
              diff,
              "Working Memory Span (#${i + 1}): Scan the code token [${digits.joinToString("-")}] and mentally reverse it. What is digit #$pos from the LEFT in the reversed sequence?",
              reversedPosVal.toString(),
              numericWrongs(reversedPosVal, listOf(1, 2, -1, 3)).filter { (it.toIntOrNull() ?: 0) in 1..9 }.ifEmpty { listOf("2", "5", "8") },
              "Reversed token is [${digits.reversed().joinToString("-")}]; position $pos from left equals $reversedPosVal."
            )
          )
        }
        1 -> {
          val subset = (0 until 4).map { wordsPool[(i + it * 3) % wordsPool.size] }
          val sorted = subset.sorted()
          val pickRank = i % 4
          val rankLabel = listOf("1st", "2nd", "3rd", "4th")[pickRank]
          list.add(
            buildMcq(
              "mem_sort_$i",
              MindFreshCategory.MEMORY_CHALLENGES,
              diff,
              "Recall & Alphabetical Reorder (#${i + 1}): Hold words [${subset.joinToString(", ")}] in mind and sort alphabetically. Which word lands $rankLabel?",
              sorted[pickRank],
              subset.filter { it != sorted[pickRank] }.take(3),
              "Alphabetical order: ${sorted.joinToString(" < ")}. The $rankLabel entry is ${sorted[pickRank]}."
            )
          )
        }
        2 -> {
          val start = (i % 9) + 3
          val add = (i % 5) + 4
          val mul = (i % 2) + 2
          val sub = (i % 4) + 1
          val result = ((start + add) * mul) - sub
          list.add(
            buildMcq(
              "mem_chain_$i",
              MindFreshCategory.MEMORY_CHALLENGES,
              diff,
              "Mental Register Trace (#${i + 1}): Start at $start. Step 1: add $add. Step 2: multiply by $mul. Step 3: subtract $sub. Final register value?",
              result.toString(),
              numericWrongs(result),
              "$start + $add = ${start + add}; * $mul = ${(start + add) * mul}; - $sub = $result."
            )
          )
        }
        else -> {
          val len = 6
          val seq = (0 until len).map { wordsPool[(i + it) % wordsPool.size] }
          val targetIdx = i % len
          val sumCounts = seq.count { it == seq[targetIdx] }
          val charsCount = seq[0].length + seq[1].length
          list.add(
            buildMcq(
              "mem_len_$i",
              MindFreshCategory.MEMORY_CHALLENGES,
              diff,
              "Dual-Focus Recall (#${i + 1}): Remember pair A='${seq[0]}', B='${seq[1]}'. What is the COMBINED letter count of both tokens?",
              charsCount.toString(),
              numericWrongs(charsCount, listOf(-2, -1, 1, 2)),
              "'${seq[0]}' has ${seq[0].length} letters + '${seq[1]}' has ${seq[1].length} letters = $charsCount."
            )
          )
        }
      }
    }
    return list
  }

  fun missingNumberPuzzles(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val a = (i % 8) + 2; val b = (i % 6) + 3
          val c = (i % 7) + 4; val d = (i % 5) + 2
          val r1 = a * b + 1
          val r2 = c * d + 1
          val e = (i % 6) + 5; val f = (i % 4) + 3
          val miss = e * f + 1
          list.add(
            buildMcq(
              "mn_tri_$i",
              MindFreshCategory.MISSING_NUMBER_PUZZLES,
              diff,
              "Triangle Rule (#${i + 1}): Tri-1 ($a, $b -> $r1), Tri-2 ($c, $d -> $r2). Tri-3 ($e, $f -> ?). Find the missing apex value:",
              miss.toString(),
              numericWrongs(miss),
              "Rule: left * right + 1. Thus $e * $f + 1 = $miss."
            )
          )
        }
        1 -> {
          val rowSum = 24 + (i % 15) * 2
          val v1 = (i % 9) + 4
          val v2 = (i % 7) + 5
          val missing = rowSum - v1 - v2
          list.add(
            buildMcq(
              "mn_grid_$i",
              MindFreshCategory.MISSING_NUMBER_PUZZLES,
              diff,
              "Magic Row Grid (#${i + 1}): Each row sums to $rowSum. Row-3 holds [$v1, ?, $v2]. What fills '?'?",
              missing.toString(),
              numericWrongs(missing),
              "$rowSum - ($v1 + $v2) = $missing."
            )
          )
        }
        2 -> {
          val x1 = (i % 6) + 2; val y1 = (i % 5) + 3
          val c1 = x1 * x1 + y1
          val x2 = x1 + 1; val y2 = y1 + 1
          val c2 = x2 * x2 + y2
          val x3 = x1 + 2; val y3 = y1 + 2
          val missing = x3 * x3 + y3
          list.add(
            buildMcq(
              "mn_sq_$i",
              MindFreshCategory.MISSING_NUMBER_PUZZLES,
              diff,
              "Circle Center (#${i + 1}): ($x1, $y1 -> $c1), ($x2, $y2 -> $c2), ($x3, $y3 -> ?). Find '?':",
              missing.toString(),
              numericWrongs(missing),
              "Rule: top^2 + bottom. So $x3^2 + $y3 = ${x3 * x3} + $y3 = $missing."
            )
          )
        }
        else -> {
          val a = (i % 9) + 6
          val b = (i % 5) + 2
          val c = a * 2 - b
          val p = a + 3; val q = b + 1
          val r = p * 2 - q
          val m = a + 5; val n = b + 2
          val missing = m * 2 - n
          list.add(
            buildMcq(
              "mn_cross_$i",
              MindFreshCategory.MISSING_NUMBER_PUZZLES,
              diff,
              "Cross-Bar Puzzle (#${i + 1}): [$a | $b -> $c], [$p | $q -> $r], [$m | $n -> ?]. Missing number?",
              missing.toString(),
              numericWrongs(missing),
              "Rule: (Left * 2) - Right. Thus ($m * 2) - $n = $missing."
            )
          )
        }
      }
    }
    return list
  }

  fun codingLogicPuzzles(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 5) {
        0 -> {
          val n = (i % 8) + 4
          val start = (i % 3) + 1
          var sum = 0
          for (x in start until start + n) {
            if (x % 2 == 0) sum += x
          }
          list.add(
            buildMcq(
              "cl_loop_$i",
              MindFreshCategory.CODING_LOGIC_PUZZLES,
              diff,
              "Trace Python (#${i + 1}): `s = 0; for x in range($start, ${start + n}): if x % 2 == 0: s += x; print(s)`",
              sum.toString(),
              numericWrongs(sum, listOf(-2, 2, 4, -4)).map { it.toIntOrNull()?.coerceAtLeast(0)?.toString() ?: "0" }.distinct().ifEmpty { listOf("1", "3", "5") },
              "Even integers inside [$start, ${start + n}) sum to $sum."
            )
          )
        }
        1 -> {
          val a = (i % 12) + 5
          val b = (i % 7) + 2
          val res = (a and b)
          list.add(
            buildMcq(
              "cl_bit_$i",
              MindFreshCategory.CODING_LOGIC_PUZZLES,
              diff,
              "Bitwise AND trace (#${i + 1}): What does `($a & $b)` evaluate to in C / Java / Python?",
              res.toString(),
              listOf((a or b).toString(), (a xor b).toString(), (a + b).toString()),
              "$a (bin ${a.toString(2)}) AND $b (bin ${b.toString(2)}) = $res (bin ${res.toString(2)})."
            )
          )
        }
        2 -> {
          val k = (i % 6) + 3
          fun f(v: Int): Int = if (v <= 1) 1 else v + f(v - 2)
          val ans = f(k)
          list.add(
            buildMcq(
              "cl_rec_$i",
              MindFreshCategory.CODING_LOGIC_PUZZLES,
              diff,
              "Recursion trace (#${i + 1}): Given `def f(n): return 1 if n <= 1 else n + f(n - 2)`, what does `f($k)` return?",
              ans.toString(),
              numericWrongs(ans),
              "Step downward by 2 until base case <= 1 returns 1: total = $ans."
            )
          )
        }
        3 -> {
          val x = (i % 9) + 2
          val shift = (i % 3) + 1
          val shifted = x shl shift
          list.add(
            buildMcq(
              "cl_shl_$i",
              MindFreshCategory.CODING_LOGIC_PUZZLES,
              diff,
              "Left Shift output (#${i + 1}): What does `$x << $shift` produce?",
              shifted.toString(),
              listOf((x + shift).toString(), (x * shift).toString(), (shifted + x).toString()),
              "Left-shifting by $shift multiplies by 2^$shift = ${1 shl shift}: $x * ${1 shl shift} = $shifted."
            )
          )
        }
        else -> {
          val modN = (i % 6) + 5
          val raw = (i % 20) + 17
          val rem = raw % modN
          val qVal = raw / modN
          val ans = qVal + rem
          list.add(
            buildMcq(
              "cl_divmod_$i",
              MindFreshCategory.CODING_LOGIC_PUZZLES,
              diff,
              "Expression evaluation (#${i + 1}): In Python, what is `($raw // $modN) + ($raw % $modN)`?",
              ans.toString(),
              numericWrongs(ans),
              "Integer quotient $raw // $modN = $qVal, remainder $raw % $modN = $rem; sum = $ans."
            )
          )
        }
      }
    }
    return list
  }

  fun iqChallenges(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val north = (i % 7) + 3
          val east = (i % 6) + 4
          val south = north
          val finalDist = east
          list.add(
            buildMcq(
              "iq_dir_$i",
              MindFreshCategory.IQ_CHALLENGES,
              diff,
              "Direction IQ (#${i + 1}): You walk $north km North, turn right and walk $east km East, then turn right and walk $south km South. How far are you from start?",
              "$finalDist km East",
              listOf("${north + east} km North", "$finalDist km West", "${east + south} km South"),
              "North $north km and South $south km cancel vertically, leaving $finalDist km strictly East."
            )
          )
        }
        1 -> {
          val weekdays = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
          val startIdx = i % 7
          val daysAhead = (i % 45) + 10
          val resultDay = weekdays[(startIdx + daysAhead) % 7]
          list.add(
            buildMcq(
              "iq_cal_$i",
              MindFreshCategory.IQ_CHALLENGES,
              diff,
              "Calendar IQ (#${i + 1}): If today is ${weekdays[startIdx]}, what day of the week will it be after $daysAhead days?",
              resultDay,
              weekdays.filter { it != resultDay }.take(3),
              "$daysAhead mod 7 = ${daysAhead % 7}. Advancing ${daysAhead % 7} days from ${weekdays[startIdx]} lands on $resultDay."
            )
          )
        }
        2 -> {
          val a = (i % 8) + 2
          val b = a * a + a
          val c = a + 3
          val ans = c * c + c
          list.add(
            buildMcq(
              "iq_ana_$i",
              MindFreshCategory.IQ_CHALLENGES,
              diff,
              "Number Analogy IQ (#${i + 1}): $a is related to $b in the same way as $c is related to ?",
              ans.toString(),
              numericWrongs(ans),
              "Transform rule: n -> n^2 + n. Here $a^2 + $a = $b, so $c^2 + $c = $ans."
            )
          )
        }
        else -> {
          val shift = (i % 4) + 1
          val words = listOf("CODE", "DATA", "NODE", "HASH", "BYTE", "SORT")
          val w = words[i % words.size]
          val encoded = w.map { ch -> ('A' + ((ch - 'A' + shift) % 26)) }.joinToString("")
          val testW = words[(i + 1) % words.size]
          val ans = testW.map { ch -> ('A' + ((ch - 'A' + shift) % 26)) }.joinToString("")
          list.add(
            buildMcq(
              "iq_cipher_$i",
              MindFreshCategory.IQ_CHALLENGES,
              diff,
              "Cipher Analogy IQ (#${i + 1}): In a secret shift code, '$w' maps to '$encoded'. How is '$testW' encoded?",
              ans,
              listOf(testW.reversed(), testW.map { ch -> ('A' + ((ch - 'A' + shift + 1) % 26)) }.joinToString(""), testW.map { ch -> ('A' + ((ch - 'A' + shift + 2) % 26)) }.joinToString("")),
              "Every letter shifts forward by +$shift positions in the alphabet -> $ans."
            )
          )
        }
      }
    }
    return list
  }

  fun dailyChallengeBank(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 3) {
        0 -> {
          val n = (i % 12) + 8
          val sum = n * (n + 1) / 2
          list.add(
            buildMcq(
              "dbc_sum_$i",
              MindFreshCategory.DAILY_BRAIN_CHALLENGE,
              diff,
              "Daily Sprint (#${i + 1}): Compute the sum of positive integers from 1 up to $n cleanly without adding one-by-one:",
              sum.toString(),
              numericWrongs(sum, listOf(-n, n, 2, -2)),
              "Gauss sum n*(n+1)/2 = $n * ${n + 1} / 2 = $sum."
            )
          )
        }
        1 -> {
          val base = (i % 5) + 3
          val terms = 4
          val total = (0 until terms).sumOf { base + it * 4 }
          val avg = total / terms
          list.add(
            buildMcq(
              "dbc_avg_$i",
              MindFreshCategory.DAILY_BRAIN_CHALLENGE,
              diff,
              "Daily Sprint (#${i + 1}): A 4-day study streak earned [$base, ${base + 4}, ${base + 8}, ${base + 12}] points. What was the average points per day?",
              avg.toString(),
              numericWrongs(avg, listOf(-2, 2, 4)),
              "Symmetric arithmetic spread averages to middle point = $avg."
            )
          )
        }
        else -> {
          val items = (i % 9) + 12
          val log2Upper = 32 - Integer.numberOfLeadingZeros(items - 1)
          list.add(
            buildMcq(
              "dbc_bs_$i",
              MindFreshCategory.DAILY_BRAIN_CHALLENGE,
              diff,
              "Daily Sprint (#${i + 1}): At most how many Binary Search probes are needed to test a sorted list of $items numbers?",
              "$log2Upper comparisons",
              listOf("${log2Upper + 3} comparisons", "${items / 2} comparisons", "${(log2Upper - 1).coerceAtLeast(1)} comparisons"),
              "ceil(log2($items + 1)) -> max $log2Upper comparisons since 2^$log2Upper >= $items."
            )
          )
        }
      }
    }
    return list
  }
}
