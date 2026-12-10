package com.example.data.mindfresh

import com.example.data.mindfresh.MindFreshQuestionBuilder.buildMcq
import com.example.data.mindfresh.MindFreshQuestionBuilder.numericWrongs
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshQuestion

internal object MindFreshBankPart1 {

  fun logicPuzzles(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    val curated = listOf(
      Triple("Three switches stand outside a closed room containing 1 incandescent bulb. You enter only once. How do you identify the bulb switch?", "Leave Switch 1 on 5 minutes then turn off, turn Switch 2 on, enter and check light/heat", "Heat differentiates Switch 1 (off & warm) from Switch 3 (off & cold), while Switch 2 is lit."),
      Triple("If all servers in Cluster A run Linux, and Node-4 is in Cluster A, which statement MUST hold?", "Node-4 runs Linux", "Universal membership in Cluster A transfers directly to Node-4."),
      Triple("You have a 5L jug and a 3L jug with unlimited water. Minimum target state: leave exactly 4L in the 5L jug. First transfer fills:", "Fill 5L jug -> pour 3L into 3L jug -> empty 3L -> pour 2L -> refill 5L -> top up 3L", "5 -> 2 leftover -> move 2 into 3L -> pouring 1L from fresh 5L leaves 4L cleanly."),
      Triple("Knight always tells truth; Knave always lies. X says: 'Y is a Knave.' Y says: 'We are both the same type.' What are X and Y?", "X is a Knight and Y is a Knave", "If Y were Knight, 'both same' means X=Knight, contradicting X calling Y Knave. So Y is Knave and X tells truth."),
      Triple("In a race, overtaking the runner currently in 2nd place leaves you in what position?", "2nd place", "You take the 2nd runner's spot—you have not overtaken 1st place yet."),
      Triple("Five developers (A, B, C, D, E) sit in a row. A is left of B; C is right of D; B is left of D; E is left of A. Who sits in the middle?", "B", "Order from left to right: E, A, B, D, C — B occupies position 3."),
      Triple("If statement 'If tests pass, deploy succeeds' is TRUE, and deploy FAILED, what is logically guaranteed?", "Tests did NOT pass", "Modus Tollens: (P -> Q) and !Q forces !P."),
      Triple("A farmer must cross a wolf, goat, and cabbage across a river 1 at a time. Which item goes across FIRST?", "The goat", "Moving the goat leaves wolf + cabbage harmlessly together.")
    )
    curated.forEachIndexed { i, (q, ans, exp) ->
      val wrongs = when (i) {
        0 -> listOf("Flip all 3 switches together and guess", "Toggle Switch 1 rapidly 10 times", "Open door with switches half-pressed")
        1 -> listOf("All Linux machines belong to Cluster A", "Node-4 runs Windows", "Cluster A has zero servers")
        2 -> listOf("Fill 3L twice into 5L jug", "Fill both jugs halfway by eye", "Empty both jugs and pour 3L into ground")
        3 -> listOf("Both are Knights", "Both are Knaves", "X is a Knave and Y is a Knight")
        4 -> listOf("1st place", "3rd place", "Last place")
        5 -> listOf("A", "D", "E")
        6 -> listOf("Tests still passed", "Deploy succeeded silently", "Staging server crashed only")
        else -> listOf("The wolf", "The cabbage", "Go empty-handed first")
      }
      list.add(buildMcq("lp_cur_$i", MindFreshCategory.LOGIC_PUZZLES, MindFreshDifficulty.MEDIUM, q, ans, wrongs, exp))
    }

    val namesSets = listOf(
      listOf("Arjun", "Bhavna", "Chirag", "Diya", "Eshan"),
      listOf("Farah", "Gaurav", "Hina", "Ishan", "Jaya"),
      listOf("Kabir", "Lakshmi", "Manav", "Neha", "Omkar"),
      listOf("Priya", "Rohan", "Sana", "Tarun", "Uma")
    )
    val metrics = listOf("algorithm runtime", "code clarity score", "memory footprint", "debugging speed", "accuracy score")
    for (idx in 0 until 92) {
      val names = namesSets[idx % namesSets.size]
      val metric = metrics[(idx / 4) % metrics.size]
      val shift = idx % 5
      val ordered = (0..4).map { names[(it + shift) % 5] }
      val diff = when (idx % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (idx % 4) {
        0 -> {
          val targetRank = (idx % 5)
          val rankWord = listOf("1st (highest)", "2nd", "3rd", "4th", "5th (lowest)")[targetRank]
          val prompt = "Rank deduction (#${idx + 1}): Five engineers are ordered strictly by $metric. ${ordered[0]} beats ${ordered[1]}; ${ordered[1]} beats ${ordered[2]}; ${ordered[2]} beats ${ordered[3]}; ${ordered[3]} beats ${ordered[4]}. Who ranks $rankWord?"
          list.add(
            buildMcq(
              "lp_rank_$idx",
              MindFreshCategory.LOGIC_PUZZLES,
              diff,
              prompt,
              ordered[targetRank],
              ordered.filter { it != ordered[targetRank] }.take(3),
              "Full chain high-to-low: ${ordered.joinToString(" > ")}. Therefore ${ordered[targetRank]} is $rankWord."
            )
          )
        }
        1 -> {
          val a = ordered[0]
          val b = ordered[1]
          val c = ordered[2]
          val tA = (idx % 2 == 0)
          val statement = if (tA) "$a always speaks truth. $b lies whenever $a is right. $c agrees with $b." else "$a is lying today. Anyone agreeing with a liar also makes a false claim. $b says '$a tells the truth', and $c contradicts $b."
          val ans = if (tA) "$c is making a false claim" else "$c speaks the truth"
          val wrongs = if (tA) {
            listOf("$b and $c both speak truth", "$a is lying too", "$b speaks truth independently")
          } else {
            listOf("$b speaks truth", "$c is lying too", "Both $a and $b tell the truth")
          }
          list.add(
            buildMcq(
              "lp_truth_$idx",
              MindFreshCategory.LOGIC_PUZZLES,
              diff,
              "Truth-table deduction (#${idx + 1}): $statement Which conclusion holds?",
              ans,
              wrongs,
              "Trace truth values sequentially: here $ans without logical contradiction."
            )
          )
        }
        2 -> {
          val days = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
          val targetDay = (idx % 3) + 1
          val d0 = days[0]; val d1 = days[1]; val d2 = days[2]; val d3 = days[3]
          val prompt = "Lab schedule (#${idx + 1}): Labs run $d0-$d3 for ${ordered[0]}, ${ordered[1]}, ${ordered[2]}, and ${ordered[3]}. ${ordered[0]} presents on $d0. ${ordered[2]} goes immediately after ${ordered[1]}. ${ordered[3]} presents last on $d3. Who presents on ${days[targetDay]}?"
          list.add(
            buildMcq(
              "lp_sched_$idx",
              MindFreshCategory.LOGIC_PUZZLES,
              diff,
              prompt,
              ordered[targetDay],
              ordered.filterIndexed { i, _ -> i != targetDay && i < 4 }.take(3),
              "$d0=${ordered[0]}, $d1=${ordered[1]}, $d2=${ordered[2]}, $d3=${ordered[3]}."
            )
          )
        }
        else -> {
          val baseOffset = (idx % 6) + 2
          val prompt = "Badge puzzle (#${idx + 1}): Exactly ONE of four suspects (${ordered.take(4).joinToString(", ")}) pushed hotfix #$baseOffset, and ONLY ONE suspect tells the TRUTH. ${ordered[0]} says '${ordered[1]} did it'. ${ordered[1]} says '${ordered[3]} did it'. ${ordered[2]} says 'I did not do it'. ${ordered[3]} says '${ordered[1]} is lying'. Who pushed it?"
          val culprit = ordered[2]
          list.add(
            buildMcq(
              "lp_culprit_$idx",
              MindFreshCategory.LOGIC_PUZZLES,
              diff,
              prompt,
              culprit,
              listOf(ordered[0], ordered[1], ordered[3]),
              "Test all 4 cases: only when $culprit pushed it is there exactly ONE truthful statement (${ordered[3]} saying ${ordered[1]} lied), while the other three statements are false."
            )
          )
        }
      }
    }
    return list
  }

  fun numberPuzzles(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 5) {
        0 -> {
          val a = 12 + (i % 25)
          val b = 5 + ((i * 3) % 14)
          val sum = a + b
          val product = a * b
          val big = maxOf(a, b)
          list.add(
            buildMcq(
              "np_sp_$i",
              MindFreshCategory.NUMBER_PUZZLES,
              diff,
              "Two positive integers sum to $sum and multiply to $product. What is the LARGER integer?",
              big.toString(),
              numericWrongs(big),
              "Numbers $a and $b satisfy $a + $b = $sum and $a * $b = $product, so the larger is $big."
            )
          )
        }
        1 -> {
          val d1 = (i % 7) + 2
          val d2 = ((i + 3) % 7) + 1
          val num = d1 * 10 + d2
          val rev = d2 * 10 + d1
          val delta = num - rev
          val sumDigits = d1 + d2
          list.add(
            buildMcq(
              "np_rev_$i",
              MindFreshCategory.NUMBER_PUZZLES,
              diff,
              "A two-digit number has digit sum $sumDigits. Subtracting its reversed digits yields $delta. What is the original number?",
              num.toString(),
              listOf(rev.toString(), (num + 9).toString(), (num - 9).coerceAtLeast(10).toString()),
              "Since 10a + b - (10b + a) = 9(a - b) = $delta and a + b = $sumDigits, the number is $num."
            )
          )
        }
        2 -> {
          val modBase = listOf(7, 9, 11, 13)[i % 4]
          val mult = 10 + (i % 18)
          val rem = (i % (modBase - 1)) + 1
          val target = mult * modBase + rem
          val ans = modBase - rem
          list.add(
            buildMcq(
              "np_div_$i",
              MindFreshCategory.NUMBER_PUZZLES,
              diff,
              "What is the smallest positive integer to ADD to $target so the result becomes evenly divisible by $modBase?",
              ans.toString(),
              numericWrongs(ans, listOf(1, 2, -1, 3, 4)).filter { (it.toIntOrNull() ?: 0) > 0 }.ifEmpty { listOf("1", "2", "3") },
              "$target mod $modBase = $rem. Adding $modBase - $rem = $ans hits exact multiple ${(mult + 1) * modBase}."
            )
          )
        }
        3 -> {
          val n = (i % 15) + 4
          val consecutiveSum = 3 * n
          list.add(
            buildMcq(
              "np_cons_$i",
              MindFreshCategory.NUMBER_PUZZLES,
              diff,
              "The sum of 3 consecutive integers is $consecutiveSum. What is the SMALLEST of the three integers?",
              (n - 1).toString(),
              numericWrongs(n - 1, listOf(1, 2, -2, 3)),
              "Average = middle integer = $consecutiveSum / 3 = $n, so integers are ${n - 1}, $n, ${n + 1}."
            )
          )
        }
        else -> {
          val baseVal = (i % 30) + 15
          val cubeSqrt = (i % 7) + 3
          val ans = baseVal + cubeSqrt
          val sqSum = (cubeSqrt * cubeSqrt)
          list.add(
            buildMcq(
              "np_sq_$i",
              MindFreshCategory.NUMBER_PUZZLES,
              diff,
              "Add $baseVal to the positive square root of $sqSum, then check the resulting value:",
              ans.toString(),
              numericWrongs(ans),
              "sqrt($sqSum) = $cubeSqrt; $baseVal + $cubeSqrt = $ans."
            )
          )
        }
      }
    }
    return list
  }

  fun mathBrainTeasers(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 5) {
        0 -> {
          val people = (i % 14) + 5
          val handshakes = people * (people - 1) / 2
          list.add(
            buildMcq(
              "mbt_hs_$i",
              MindFreshCategory.MATH_BRAIN_TEASERS,
              diff,
              "In a campus meetup of $people students, every student shakes hands with every other student exactly once. How many total handshakes occur?",
              handshakes.toString(),
              numericWrongs(handshakes, listOf(-people, people, -5, 5, -2, 4)),
              "Formula n*(n-1)/2 = $people * ${people - 1} / 2 = $handshakes."
            )
          )
        }
        1 -> {
          val hour = (i % 11) + 1
          val minute = listOf(10, 20, 30, 40)[i % 4]
          val rawAngle = kotlin.math.abs(30.0 * hour + 0.5 * minute - 6.0 * minute)
          val angle = minOf(rawAngle, 360.0 - rawAngle).toInt()
          list.add(
            buildMcq(
              "mbt_clk_$i",
              MindFreshCategory.MATH_BRAIN_TEASERS,
              diff,
              "What is the smaller angle in degrees between the hour and minute hands of an analog clock at $hour:$minute?",
              "$angle°",
              listOf("${(angle + 15) % 180}°", "${kotlin.math.abs(angle - 10)}°", "${(angle + 30) % 180}°"),
              "Hour hand angle = ${30 * hour + minute / 2} deg; minute hand = ${6 * minute} deg; smaller gap = $angle deg."
            )
          )
        }
        2 -> {
          val diffAge = (i % 16) + 12
          val ratio = (i % 3) + 2
          val nowChild = (i % 10) + 6
          val futureYears = diffAge - nowChild
          val sonFuture = diffAge / (ratio - 1)
          val xYears = sonFuture - nowChild
          val cleanX = if (xYears > 0) xYears else xYears + (diffAge / (ratio - 1))
          val childAge = 8 + (i % 10)
          val parentAge = childAge + 24 + (i % 6)
          val mult = 2
          val yearsAgoOrFuture = (parentAge - mult * childAge) / (mult - 1)
          val targetYears = kotlin.math.abs(yearsAgoOrFuture)
          val text = if (yearsAgoOrFuture >= 0) {
            "A mentor is $parentAge years old and a student is $childAge. In how many years will the mentor be exactly TWICE as old as the student?"
          } else {
            "A mentor is $parentAge years old and a student is $childAge. How many years AGO was the mentor twice the student's age?"
          }
          list.add(
            buildMcq(
              "mbt_age_$i",
              MindFreshCategory.MATH_BRAIN_TEASERS,
              diff,
              text,
              "$targetYears years",
              listOf("${targetYears + 2} years", "${(targetYears - 2).coerceAtLeast(1)} years", "${targetYears + 5} years"),
              "Age gap remains ${parentAge - childAge}. When doubled, younger = ${parentAge - childAge}, giving shift of $targetYears years."
            )
          )
        }
        3 -> {
          val batTotal = 100 + (i % 25) * 10
          val diffCents = 80 + (i % 10) * 10
          val ball = (batTotal - diffCents) / 2
          list.add(
            buildMcq(
              "mbt_cost_$i",
              MindFreshCategory.MATH_BRAIN_TEASERS,
              diff,
              "A notebook and pen together cost $batTotal units. The notebook costs $diffCents units MORE than the pen. What does the pen cost?",
              ball.toString(),
              listOf((batTotal - diffCents).toString(), (ball + 10).toString(), (ball + 5).toString()),
              "Let pen = p. Then p + (p + $diffCents) = $batTotal => 2p = ${batTotal - diffCents} => p = $ball."
            )
          )
        }
        else -> {
          val speed1 = 30 + (i % 4) * 10
          val speed2 = speed1 * 2
          val avg = (2 * speed1 * speed2) / (speed1 + speed2)
          list.add(
            buildMcq(
              "mbt_spd_$i",
              MindFreshCategory.MATH_BRAIN_TEASERS,
              diff,
              "You drive to campus at $speed1 km/h and return via the exact same route at $speed2 km/h. What is your true average speed for the round trip?",
              "$avg km/h",
              listOf("${(speed1 + speed2) / 2} km/h", "${avg + 4} km/h", "${(avg - 4).coerceAtLeast(10)} km/h"),
              "Harmonic mean over equal distance = 2*v1*v2 / (v1 + v2) = 2*$speed1*$speed2 / ${speed1 + speed2} = $avg km/h."
            )
          )
        }
      }
    }
    return list
  }

  fun patternRecognition(): List<MindFreshQuestion> {
    val list = mutableListOf<MindFreshQuestion>()
    for (i in 0 until 102) {
      val diff = when (i % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      when (i % 4) {
        0 -> {
          val step = (i % 4) + 2
          val startChar = 'A' + (i % 6)
          val n0 = 2 + (i % 5)
          val nStep = 3 + (i % 4)
          val c1 = startChar
          val c2 = startChar + step
          val c3 = startChar + step * 2
          val c4 = startChar + step * 3
          val ans = "$c4${n0 + nStep * 3}"
          val prompt = "Spot the alphanumeric pattern: $c1$n0, $c2${n0 + nStep}, $c3${n0 + nStep * 2}, ?"
          list.add(
            buildMcq(
              "pat_alpha_$i",
              MindFreshCategory.PATTERN_RECOGNITION,
              diff,
              prompt,
              ans,
              listOf("${c4 + 1}${n0 + nStep * 3}", "$c4${n0 + nStep * 3 + 2}", "${c3 + 1}${n0 + nStep * 4}"),
              "Letters jump +$step alphabetical positions while numbers increase by +$nStep each term -> $ans."
            )
          )
        }
        1 -> {
          val base = (i % 7) + 2
          val mult = 2
          val offset = (i % 5) + 1
          val t1 = base
          val t2 = t1 * mult + offset
          val t3 = t2 * mult + offset
          val t4 = t3 * mult + offset
          list.add(
            buildMcq(
              "pat_mult_$i",
              MindFreshCategory.PATTERN_RECOGNITION,
              diff,
              "Identify the hidden growth pattern: $t1, $t2, $t3, ?",
              t4.toString(),
              numericWrongs(t4, listOf(-offset, offset, 3, -3)),
              "Rule: next = current * $mult + $offset. So $t3 * $mult + $offset = $t4."
            )
          )
        }
        2 -> {
          val k = (i % 8) + 3
          val t1 = 1 * k
          val t2 = 4 * k
          val t3 = 9 * k
          val t4 = 16 * k
          val t5 = 25 * k
          list.add(
            buildMcq(
              "pat_sqscale_$i",
              MindFreshCategory.PATTERN_RECOGNITION,
              diff,
              "What completes this scaled-square pattern: $t1, $t2, $t3, $t4, ?",
              t5.toString(),
              numericWrongs(t5, listOf(-k, k, -5, 10)),
              "Each term is $k * n^2 for n = 1, 2, 3, 4, 5. Thus 25 * $k = $t5."
            )
          )
        }
        else -> {
          val a = (i % 5) + 4
          val b = (i % 4) + 2
          val p1 = a * b
          val p2 = (a + 1) * (b + 1)
          val p3 = (a + 2) * (b + 2)
          val p4 = (a + 3) * (b + 3)
          list.add(
            buildMcq(
              "pat_rect_$i",
              MindFreshCategory.PATTERN_RECOGNITION,
              diff,
              "Paired factor pattern: $a*$b=$p1, ${a + 1}*${b + 1}=$p2, ${a + 2}*${b + 2}=$p3. What is term #4?",
              p4.toString(),
              numericWrongs(p4, listOf(-4, 4, -2, 6)),
              "Both factors increase by +1 each step -> ${a + 3} * ${b + 3} = $p4."
            )
          )
        }
      }
    }
    return list
  }

  fun riddles(): List<MindFreshQuestion> {
    val curatedRiddles = listOf(
      Triple("I have keys with no locks, space without rooms, and you can enter yet never step inside. What am I?", "A Keyboard", "Keyboards have Enter, Spacebar, and function keys!"),
      Triple("I always start at 0 in C/Java/Python, and stepping one past my limit causes chaos. What am I?", "An Array Index", "Zero-based array indexing."),
      Triple("The more you take away from me, the larger I become. What am I?", "A Hole", "Removing dirt makes a hole bigger."),
      Triple("I speak without a mouth and hear without ears. I have no body, yet come alive with wind. What am I?", "An Echo", "Sound waves bounce off cliffs or walls as an echo."),
      Triple("I follow you in the sun, vanish in pitch darkness, and cannot be picked up. What am I?", "Your Shadow", "Light blocked by an opaque body casts a shadow."),
      Triple("What grows heavier when wet and disappears the moment you speak its name?", "Silence (second half) / A Sponge (Wait—riddle says: breaks when you say its name)", "Wait—let's keep each riddle crystal clear: 'What is so fragile that merely saying its name breaks it?' -> Silence!"),
      Triple("What is so fragile that merely saying its name breaks it?", "Silence", "Speaking breaks silence immediately."),
      Triple("What has cities, mountains, and water, yet zero people, trees, or fish?", "A Map", "Maps illustrate geography symbolically."),
      Triple("Why did the developer walk out of the restaurant right after checking the menu?", "Because they didn't get arrays (a raise)", "Classic programming pun."),
      Triple("I am always ahead of you, cannot be seen or touched, yet everyone eventually meets me. What am I?", "Tomorrow", "Tomorrow always stays one day ahead in the present."),
      Triple("Turn me on my side and I am infinite; cut me in half and I become nothing. What number am I?", "The number 8", "Sideways 8 is infinity; sliced horizontally makes two 0s."),
      Triple("I contain hundreds of branches yet grow zero leaves, fruit, or bark. Developers merge onto me daily. What am I?", "A Git Repository", "Git tracks branches, commits, and merges."),
      Triple("Which English word retains identical pronunciation even after removing four of its five letters?", "Queue", "Removing 'ueue' still sounds like 'Q'."),
      Triple("I run tirelessly around your backyard yet never take a single step. What am I?", "A Fence", "A fence runs around the perimeter continuously."),
      Triple("Before Mount Everest was discovered, what was the tallest mountain on Earth?", "Mount Everest", "It was still the tallest physical peak before humans named it!"),
      Triple("I compress huge secrets into one-way fingerprints that can never be reversed cleanly. What am I?", "A Cryptographic Hash Function", "SHA-256 produces deterministic fixed-length hashes.")
    )

    val list = mutableListOf<MindFreshQuestion>()
    curatedRiddles.forEachIndexed { idx, (q, ans, exp) ->
      if (idx == 5) return@forEachIndexed // skip placeholder note above index 6
      val wrongs = when (idx) {
        0 -> listOf("A Database Trigger", "A Router Cable", "A Monitor Stand")
        1 -> listOf("A Boolean Flag", "A Constant Literal", "A Garbage Collector")
        2 -> listOf("A Stack Frame", "A Mountain Peak", "A Hard Drive")
        3 -> listOf("A Compass", "A Thermometer", "A Firewall")
        4 -> listOf("An Algorithm", "A Reflection Mirror", "A Cache Line")
        6 -> listOf("A Glass Server", "A Light Bulb", "A Promise")
        7 -> listOf("A Binary Tree", "A Globe Factory", "A Weather Radar")
        8 -> listOf("The soup was recursive", "There was no Wi-Fi", "The waiter forgot semicolons")
        9 -> listOf("Recursion", "Yesterday", "Gravity")
        10 -> listOf("Number 0", "Number 6", "Number 9")
        11 -> listOf("A River Delta", "A Solar Panel", "A Coral Reef")
        12 -> listOf("Stack", "Float", "Print")
        13 -> listOf("A Clock Pendulum", "A Garden Hose", "A Treadmill")
        14 -> listOf("K2", "Kilimanjaro", "Fuji")
        else -> listOf("An Encryption Key", "A Zip Archive", "A Loop Counter")
      }
      list.add(buildMcq("rid_cur_$idx", MindFreshCategory.RIDDLES, MindFreshDifficulty.EASY, q, ans, wrongs, exp))
    }

    val concepts = listOf(
      Triple("Stack", "LIFO data structure where the last plate placed on top is removed first", listOf("Queue", "Hash Set", "Linked List")),
      Triple("Queue", "FIFO lineup where the first process arriving gets served first", listOf("Binary Heap", "Stack", "Trie")),
      Triple("Binary Search", "Halves a sorted search space every single comparison to find elements in O(log N)", listOf("Linear Scan", "Bubble Sort", "Depth Search")),
      Triple("Compiler", "Translates entire source code files into machine instructions before execution starts", listOf("RAM Module", "DNS Resolver", "Display Driver")),
      Triple("Pointer / Reference", "Holds the memory address of another value instead of the raw value itself", listOf("Literal Integer", "Print Statement", "Comment Tag")),
      Triple("Infinite Loop", "Keeps repeating forever because its exit condition never turns false", listOf("Unit Test", "Syntax Warning", "Constant Variable")),
      Triple("Recursion", "Solves a big task by calling a smaller version of itself down to a base case", listOf("Iteration Only", "Hashing", "Multiplexing")),
      Triple("DNS", "Phonebook of the internet turning readable domain names into numeric IP addresses", listOf("CSS Stylesheet", "GPU Shader", "CPU Cache")),
      Triple("Cache", "Tiny ultra-fast memory sitting near the CPU holding recently used data", listOf("Archive Tape", "Printer Spool", "Network Switch")),
      Triple("Mutex Lock", "Only lets one thread hold a key into a critical section at any instant", listOf("Broadcast Radio", "Hash Collision", "Float Overflow")),
      Triple("Firewall", "Stands at the network gate deciding which packets enter or get blocked", listOf("Text Editor", "Battery Gauge", "Touchscreen")),
      Triple("Garbage Collector", "Automatically sweeps unreachable heap objects while your app keeps running", listOf("Syntax Checker", "Font Renderer", "Mouse Driver")),
      Triple("Binary Tree", "Root grows downward with at most two children per node", listOf("Circular Queue", "Matrix Row", "Flat File")),
      Triple("Bitmask", "Packs multiple true/false flags tightly inside single binary bits of one integer", listOf("CSV Header", "Thread Sleep", "Vector Clock"))
    )

    val tones = listOf(
      "CS Riddle — What am I?",
      "Developer Logic Clue — Identify the concept:",
      "Tech Mind Twister — Name it:",
      "Engineering Riddle — Guess what this describes:",
      "Pbrain Brain Teaser — Which CS tool matches?",
      "Classic Coding Clue — Pick the exact match:",
      "System Architecture Riddle — Identify me:"
    )

    var genIdx = 0
    while (list.size < 104) {
      val (answer, clue, wrongs) = concepts[genIdx % concepts.size]
      val tone = tones[(genIdx / concepts.size) % tones.size]
      val codeWordHint = when ((genIdx / 7) % 3) {
        0 -> "Focus on behavior: $clue."
        1 -> "Clue #${genIdx + 1}: $clue. No spoilers in the prompt—what fits?"
        else -> "Scenario ${genIdx + 1}: Engineers depend on this when '$clue'."
      }
      val diff = when (genIdx % 3) {
        0 -> MindFreshDifficulty.EASY
        1 -> MindFreshDifficulty.MEDIUM
        else -> MindFreshDifficulty.HARD
      }
      list.add(
        buildMcq(
          "rid_gen_$genIdx",
          MindFreshCategory.RIDDLES,
          diff,
          "$tone $codeWordHint",
          answer,
          wrongs,
          "Matches $answer: $clue."
        )
      )
      genIdx++
    }
    return list
  }
}
