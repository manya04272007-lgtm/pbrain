package com.example.data

import com.example.model.AptitudePracticeQuestion
import com.example.model.CompilerLanguage
import com.example.model.InterviewCodingChallenge
import com.example.model.InterviewDifficulty
import com.example.model.InterviewPrepQuestion
import com.example.model.InterviewPrepTab

object InterviewPrepRepository {

  val technicalQuestions: List<InterviewPrepQuestion> = listOf(
    InterviewPrepQuestion(
      id = "tech_b_dsa_1",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "DSA & Complexity",
      difficulty = InterviewDifficulty.BEGINNER,
      question = "How does a Hash Table achieve O(1) average lookup and how are hash collisions resolved?",
      modelAnswer = "A hash function maps each key into an array bucket index. When distinct keys produce the same bucket index (collision), implementations resolve them via separate chaining (linked list or balanced tree inside the bucket) or open addressing (linear/quadratic probing or double hashing). Resizing when load factor crosses ~0.75 preserves O(1) amortized operations.",
      keyTakeaway = "Mention load factor threshold (~0.75) plus both separate chaining and open addressing.",
      expectedPoints = listOf("hash function", "collision", "chaining", "open addressing", "load factor", "O(1)")
    ),
    InterviewPrepQuestion(
      id = "tech_b_oop_1",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "OOP & Design",
      difficulty = InterviewDifficulty.BEGINNER,
      question = "Explain the four pillars of Object-Oriented Programming with a real software example.",
      modelAnswer = "Encapsulation bundles state with controlled getters/methods (e.g., BankAccount validating private balance). Abstraction exposes high-level contracts while hiding internals (PaymentGateway.charge). Inheritance lets subclasses share base behavior. Polymorphism lets different implementations (CardPayment, UpiPayment) respond cleanly through one shared interface.",
      keyTakeaway = "Tie each pillar to a concrete class or interface instead of reciting textbook definitions.",
      expectedPoints = listOf("encapsulation", "abstraction", "inheritance", "polymorphism", "interface")
    ),
    InterviewPrepQuestion(
      id = "tech_i_os_1",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "OS & Concurrency",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "Compare Processes vs Threads, and explain how deadlocks occur and can be prevented.",
      modelAnswer = "A process runs in an isolated virtual memory space with its own heap and file descriptors, whereas threads inside a process share heap memory while maintaining separate call stacks and registers. Deadlocks happen when all 4 Coffman conditions hold simultaneously: Mutual Exclusion, Hold and Wait, No Preemption, and Circular Wait. Breaking circular wait via strict global lock ordering is a practical prevention technique.",
      keyTakeaway = "Explicitly name shared heap vs private stack plus the 4 Coffman deadlock conditions.",
      expectedPoints = listOf("isolated", "shared heap", "stack", "deadlock", "mutual exclusion", "circular wait")
    ),
    InterviewPrepQuestion(
      id = "tech_i_dsa_2",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "DSA & Complexity",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "When would you choose Breadth-First Search (BFS) over Depth-First Search (DFS) on graphs?",
      modelAnswer = "Choose BFS when finding the shortest path (minimum edges) in an unweighted graph or exploring levels closest to a source (social network degrees, level-order tree traversal). BFS uses a FIFO queue with O(V + E) time. Choose DFS for topological sort, cycle detection, connected components, and backtracking where full path exploration uses lower peak memory on wide shallow trees.",
      keyTakeaway = "Connect BFS + Queue to shortest unweighted paths and DFS + Stack/Recursion to backtracking & cycles.",
      expectedPoints = listOf("shortest path", "unweighted", "queue", "stack", "O(V + E)", "cycle")
    ),
    InterviewPrepQuestion(
      id = "tech_i_net_1",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "Networks & APIs",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "Walk through what happens when a user submits an HTTPS REST request from an Android app to a backend API.",
      modelAnswer = "First, DNS resolves the domain name to an IP address. Next, TCP completes a 3-way SYN/SYN-ACK/ACK handshake, followed by a TLS handshake verifying certificates and negotiating symmetric encryption keys. The app sends an HTTP method, path, headers (like Authorization), and JSON payload. The server validates auth tokens, executes business logic, and responds with HTTP status codes (200/401/500) and JSON.",
      keyTakeaway = "Cover DNS -> TCP 3-way handshake -> TLS handshake -> HTTP request/status codes.",
      expectedPoints = listOf("DNS", "TCP", "TLS", "handshake", "HTTP", "status")
    ),
    InterviewPrepQuestion(
      id = "tech_a_sys_1",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "System Design",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "How would you design a rate limiter for a public API handling 50,000 requests per second?",
      modelAnswer = "Use distributed token-bucket or sliding-window-counter rate limiting backed by in-memory atomic counters (like Redis Lua scripts) at the API gateway layer. Token bucket permits short bursts up to bucket capacity while refilling tokens steadily. Partition keys by user ID / API key / IP, set TTL expiration so unused buckets clean themselves up, return HTTP 429 Too Many Requests with Retry-After headers, and fail open safely if the counter store experiences transient blips.",
      keyTakeaway = "Contrast Token Bucket vs Sliding Window, mention atomic updates, HTTP 429, and Retry-After.",
      expectedPoints = listOf("token bucket", "sliding window", "429", "Retry-After", "atomic", "burst")
    ),
    InterviewPrepQuestion(
      id = "tech_a_dsa_3",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "DSA & Complexity",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "How do you design an LRU Cache achieving O(1) get and put operations?",
      modelAnswer = "Combine a HashMap (mapping key -> node reference for O(1) lookup) with a Doubly Linked List ordered by recency (dummy head and tail pointers for O(1) move-to-front and tail eviction). On get(key), lookup in the HashMap and unlink/move the node to the head. On put(key, value), update and move to head, or insert at head and evict tail.prev from both list and map when exceeding capacity.",
      keyTakeaway = "HashMap gives O(1) key lookup while Doubly Linked List gives O(1) unlink and eviction.",
      expectedPoints = listOf("HashMap", "Doubly Linked List", "O(1)", "evict", "head", "tail")
    ),
    InterviewPrepQuestion(
      id = "tech_a_oop_2",
      tab = InterviewPrepTab.TECHNICAL,
      topic = "OS & Concurrency",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "How do Kotlin Coroutines differ from OS Threads, and why does structured concurrency prevent leaks?",
      modelAnswer = "Coroutines are lightweight user-space state machines multiplexed over a small shared thread pool. Suspending pauses execution without blocking the underlying OS thread, enabling thousands of concurrent tasks cleanly. Structured concurrency binds coroutines to a CoroutineScope/Job hierarchy so canceling a parent screen/ViewModel automatically cancels all child coroutines and handles exceptions deterministically.",
      keyTakeaway = "Highlight suspension without blocking OS threads plus automatic parent-child lifecycle cancellation.",
      expectedPoints = listOf("suspend", "thread pool", "lightweight", "CoroutineScope", "cancel", "structured concurrency")
    )
  )

  val hrQuestions: List<InterviewPrepQuestion> = listOf(
    InterviewPrepQuestion(
      id = "hr_b_intro_1",
      tab = InterviewPrepTab.HR,
      topic = "Self & Motivation",
      difficulty = InterviewDifficulty.BEGINNER,
      question = "Tell me about yourself and why you want to start your career in software engineering.",
      modelAnswer = "Use the Present-Past-Future formula in 60-90 seconds: Start with your current degree and core technical strengths (e.g., Kotlin, Python, data structures). Highlight 1-2 tangible projects where you built end-to-end features or solved measurable bugs. Close with why this company's engineering culture and product impact excite you.",
      keyTakeaway = "Keep it structured (Present -> Past Proof -> Future Fit) and under 90 seconds.",
      expectedPoints = listOf("project", "skills", "experience", "role", "company", "impact")
    ),
    InterviewPrepQuestion(
      id = "hr_b_strength_1",
      tab = InterviewPrepTab.HR,
      topic = "Self & Motivation",
      difficulty = InterviewDifficulty.BEGINNER,
      question = "What is your biggest technical strength and one genuine weakness you are actively improving?",
      modelAnswer = "Pair a job-relevant strength with concrete proof (e.g., methodical debugging—cut crash rate using unit tests and logs). For weakness, share a real, non-fatal habit (e.g., spending too long polishing UI details early) paired with the system you use now to fix it (e.g., strict milestone timeboxing and shipping MVP functionality first).",
      keyTakeaway = "Never claim 'I work too hard'; prove awareness + active corrective system.",
      expectedPoints = listOf("strength", "example", "weakness", "improve", "system")
    ),
    InterviewPrepQuestion(
      id = "hr_i_team_1",
      tab = InterviewPrepTab.HR,
      topic = "Teamwork & Conflict",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "Tell me about a time you disagreed with a teammate on a technical approach (STAR Method).",
      modelAnswer = "Situation: During our college hackathon app, a teammate wanted hardcoded JSON arrays while I proposed persistent storage. Task: Align quickly without slowing delivery. Action: I prototyped a clean repository interface in 30 minutes and benchmarked testability with both options side by side. Result: We shipped reliable offline persistence on schedule and agreed on a cleaner architecture.",
      keyTakeaway = "Focus on data, empathy, rapid prototyping, and shared outcome rather than winning an argument.",
      expectedPoints = listOf("Situation", "Task", "Action", "Result", "data", "collaborate")
    ),
    InterviewPrepQuestion(
      id = "hr_i_bug_1",
      tab = InterviewPrepTab.HR,
      topic = "Ownership & Pressure",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "Describe a difficult bug or tight deadline failure and what you learned from it.",
      modelAnswer = "Situation: An API integration stalled right before project submission due to UI-thread bitmap work. Task: Diagnose and ship stably within hours. Action: Profiled memory usage, moved processing to background coroutines with timeouts and caching, and added regression tests. Result: Screen remained responsive and submission passed cleanly.",
      keyTakeaway = "Own the root cause honestly and highlight the permanent preventative fix you built.",
      expectedPoints = listOf("root cause", "action", "test", "result", "learned")
    ),
    InterviewPrepQuestion(
      id = "hr_a_lead_1",
      tab = InterviewPrepTab.HR,
      topic = "Ownership & Pressure",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "Tell me about a time you took ownership beyond your assigned scope to improve a team project.",
      modelAnswer = "Situation: Our four-member project suffered manual merge conflicts and untested builds before demos. Task: Stabilize team velocity. Action: I created modular screen packages, wrote Robolectric smoke checks for critical user flows, and documented a clean checklist. Result: Integration defects dropped sharply and all members shipped features independently.",
      keyTakeaway = "Show multiplier impact—how your initiative helped the whole team move faster.",
      expectedPoints = listOf("initiative", "ownership", "team", "result", "metric")
    ),
    InterviewPrepQuestion(
      id = "hr_a_vision_1",
      tab = InterviewPrepTab.HR,
      topic = "Company Fit & Vision",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "Where do you see your engineering growth in 2-3 years, and how does this role align with it?",
      modelAnswer = "Connect deep mastery in the first year (shipping reliable production modules, absorbing code review standards) to broader architectural ownership in years 2-3 (leading feature design, mentoring incoming interns, optimizing scalability). Emphasize long-term curiosity and user impact matching the employer's roadmap.",
      keyTakeaway = "Balance humility to learn fundamentals first with clear progression toward system ownership.",
      expectedPoints = listOf("learn", "ownership", "architecture", "mentor", "impact")
    )
  )

  val aptitudeQuestions: List<AptitudePracticeQuestion> = listOf(
    AptitudePracticeQuestion(
      id = "apt_b_perc_1",
      topic = "Percentages & Ratios",
      difficulty = InterviewDifficulty.BEGINNER,
      question = "A laptop price increases by 20% and is then discounted by 20%. What is the net percentage change?",
      options = listOf("0% (No change)", "4% decrease", "4% increase", "2% decrease"),
      correctIndex = 1,
      explanation = "Starting at 100 -> +20% makes it 120. Discounting 20% removes 24 (0.20 * 120), leaving 96. Net change = -4%.",
      formulaTip = "Successive +x% and -x% always yields a net loss of (x^2 / 100)%."
    ),
    AptitudePracticeQuestion(
      id = "apt_b_ratio_1",
      topic = "Percentages & Ratios",
      difficulty = InterviewDifficulty.BEGINNER,
      question = "If A:B = 2:3 and B:C = 4:5, what is A:B:C?",
      options = listOf("2:3:5", "8:12:15", "6:12:15", "8:9:15"),
      correctIndex = 1,
      explanation = "Make B equal using LCM(3,4) = 12. Multiply A:B by 4 -> 8:12, and B:C by 3 -> 12:15. Combined ratio = 8:12:15.",
      formulaTip = "Align the shared ratio term to its Least Common Multiple."
    ),
    AptitudePracticeQuestion(
      id = "apt_b_seq_1",
      topic = "Logical Reasoning",
      difficulty = InterviewDifficulty.BEGINNER,
      question = "Find the next term in the series: 3, 8, 15, 24, 35, ?",
      options = listOf("46", "48", "49", "50"),
      correctIndex = 1,
      explanation = "Differences increase by +2 each step: +5, +7, +9, +11, so next difference is +13 -> 35 + 13 = 48 (also n^2 - 1 for n = 2..7).",
      formulaTip = "Check first and second differences before jumping to complex formulas."
    ),
    AptitudePracticeQuestion(
      id = "apt_i_time_1",
      topic = "Time, Speed & Work",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "A pipe fills a tank in 6 hours and a leak empties it in 8 hours. If both are open, how long to fill the tank?",
      options = listOf("14 hours", "18 hours", "24 hours", "48 hours"),
      correctIndex = 2,
      explanation = "Net hourly rate = 1/6 - 1/8 = (4 - 3)/24 = 1/24 tank per hour. Total time = 24 hours.",
      formulaTip = "Always add or subtract fractional work rates per unit hour."
    ),
    AptitudePracticeQuestion(
      id = "apt_i_speed_1",
      topic = "Time, Speed & Work",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "A train 180m long passes a pole in 9 seconds. What is its speed in km/h?",
      options = listOf("60 km/h", "72 km/h", "64.8 km/h", "80 km/h"),
      correctIndex = 1,
      explanation = "Speed = 180m / 9s = 20 m/s. Multiply m/s by 18/5 -> 20 * 18 / 5 = 72 km/h.",
      formulaTip = "m/s to km/h: multiply by 18/5. km/h to m/s: multiply by 5/18."
    ),
    AptitudePracticeQuestion(
      id = "apt_i_logic_1",
      topic = "Logical Reasoning",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      question = "Statements: All compilers are programs. Some programs are written in C. Conclusions: I. Some compilers are written in C. II. Some programs are compilers.",
      options = listOf(
        "Only Conclusion I follows",
        "Only Conclusion II follows",
        "Both I and II follow",
        "Neither follows"
      ),
      correctIndex = 1,
      explanation = "Because all compilers sit inside the programs circle, some programs must be compilers (II follows). The 'written in C' circle may overlap programs outside compilers, so I does not necessarily follow.",
      formulaTip = "Draw overlapping vs non-overlapping Venn circles to test necessity."
    ),
    AptitudePracticeQuestion(
      id = "apt_a_prob_1",
      topic = "Probability & PnC",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "Two fair 6-sided dice are rolled together. What is the probability that their sum is strictly greater than 9?",
      options = listOf("1/6", "1/9", "5/36", "7/36"),
      correctIndex = 0,
      explanation = "Sums > 9 are 10 {(4,6),(5,5),(6,4)}, 11 {(5,6),(6,5)}, and 12 {(6,6)} -> 6 favorable outcomes out of 36 total = 6/36 = 1/6.",
      formulaTip = "Count favorable pairs systematically by sum: 10 (3), 11 (2), 12 (1)."
    ),
    AptitudePracticeQuestion(
      id = "apt_a_pnc_1",
      topic = "Probability & PnC",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "In how many distinct ways can the letters of the word 'APPLE' be arranged?",
      options = listOf("120", "60", "24", "40"),
      correctIndex = 1,
      explanation = "APPLE has 5 letters where 'P' repeats 2 times. Distinct permutations = 5! / 2! = 120 / 2 = 60.",
      formulaTip = "For N items with repeated counts r1, r2...: divide N! by (r1! * r2! ...)."
    ),
    AptitudePracticeQuestion(
      id = "apt_a_work_2",
      topic = "Time, Speed & Work",
      difficulty = InterviewDifficulty.ADVANCED,
      question = "A finishes a job in 12 days and B finishes in 15 days. They work together for 4 days, then A leaves. How many more days does B need to finish?",
      options = listOf("5 days", "6 days", "7 days", "4 days"),
      correctIndex = 1,
      explanation = "Combined 1-day rate = 1/12 + 1/15 = 9/60 = 3/20. In 4 days they finish 4 * 3/20 = 12/20 = 3/5. Remaining work = 2/5. B's rate is 1/15 per day -> (2/5) / (1/15) = 6 days.",
      formulaTip = "Compute fraction completed during collaborative days, then divide remaining work by solo rate."
    )
  )

  val codingChallenges: List<InterviewCodingChallenge> = listOf(
    InterviewCodingChallenge(
      id = "code_b_two_sum",
      topic = "Arrays & Hashing",
      difficulty = InterviewDifficulty.BEGINNER,
      title = "Two Sum Indices",
      problemStatement = "Given integers [2, 7, 11, 15] and target 9, print the two 0-based indices i j whose elements sum to target.",
      sampleInput = "nums = [2, 7, 11, 15], target = 9",
      sampleOutput = "0 1",
      constraints = "Assume exactly one valid pair exists. Achieve O(N) average time using hashing.",
      hint = "Store seen value -> index in a dictionary/map while checking (target - num).",
      starterCodeByLang = mapOf(
        CompilerLanguage.PYTHON to """nums = [2, 7, 11, 15]
target = 9
# Print the two indices separated by a space
seen = {}
for i, val in enumerate(nums):
    need = target - val
    if need in seen:
        print(seen[need], i)
        break
    seen[val] = i
""",
        CompilerLanguage.CPP to """#include <iostream>
#include <unordered_map>
#include <vector>
using namespace std;

int main() {
    vector<int> nums = {2, 7, 11, 15};
    int target = 9;
    unordered_map<int, int> seen;
    for (int i = 0; i < (int)nums.size(); i++) {
        int need = target - nums[i];
        if (seen.count(need)) {
            cout << seen[need] << " " << i << endl;
            return 0;
        }
        seen[nums[i]] = i;
    }
    return 0;
}
""",
        CompilerLanguage.JAVA to """import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        int[] nums = {2, 7, 11, 15};
        int target = 9;
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < nums.length; i++) {
            int need = target - nums[i];
            if (seen.containsKey(need)) {
                System.out.println(seen.get(need) + " " + i);
                return;
            }
            seen.put(nums[i], i);
        }
    }
}
"""
      ),
      referenceSolutionByLang = mapOf(
        CompilerLanguage.PYTHON to """nums = [2, 7, 11, 15]
target = 9
seen = {}
for i, val in enumerate(nums):
    need = target - val
    if need in seen:
        print(seen[need], i)
        break
    seen[val] = i
"""
      ),
      complexityAnalysis = "Time Complexity: O(N) single pass | Space Complexity: O(N) hash map",
      explanation = "Checking complement (target - x) in an unordered map avoids the O(N^2) nested loop bottleneck."
    ),
    InterviewCodingChallenge(
      id = "code_i_valid_parens",
      topic = "Stacks & Strings",
      difficulty = InterviewDifficulty.INTERMEDIATE,
      title = "Valid Parentheses Matcher",
      problemStatement = "Check whether strings \"({[]})\" and \"([)]\" have validly balanced brackets and print true false.",
      sampleInput = "s1 = \"({[]})\", s2 = \"([)]\"",
      sampleOutput = "true false",
      constraints = "Must preserve LIFO nesting order using a Stack.",
      hint = "Push opening brackets; on closing bracket verify stack is non-empty and top matches.",
      starterCodeByLang = mapOf(
        CompilerLanguage.PYTHON to """def is_valid(s: str) -> bool:
    pairs = {')': '(', ']': '[', '}': '{'}
    stack = []
    for ch in s:
        if ch in '([{':
            stack.append(ch)
        elif not stack or stack.pop() != pairs.get(ch):
            return False
    return len(stack) == 0

print("true" if is_valid("({[]})") else "false", "true" if is_valid("([)]") else "false")
""",
        CompilerLanguage.CPP to """#include <iostream>
#include <stack>
#include <string>
using namespace std;

bool isValid(const string& s) {
    stack<char> st;
    for (char ch : s) {
        if (ch == '(' || ch == '[' || ch == '{') {
            st.push(ch);
        } else {
            if (st.empty()) return false;
            char top = st.top();
            st.pop();
            if ((ch == ')' && top != '(') || (ch == ']' && top != '[') || (ch == '}' && top != '{'))
                return false;
        }
    }
    return st.empty();
}

int main() {
    cout << (isValid("({[]})") ? "true" : "false") << " "
         << (isValid("([)]") ? "true" : "false") << endl;
    return 0;
}
""",
        CompilerLanguage.JAVA to """import java.util.ArrayDeque;
import java.util.Deque;

public class Main {
    static boolean isValid(String s) {
        Deque<Character> st = new ArrayDeque<>();
        for (char ch : s.toCharArray()) {
            if (ch == '(' || ch == '[' || ch == '{') {
                st.push(ch);
            } else {
                if (st.isEmpty()) return false;
                char top = st.pop();
                if ((ch == ')' && top != '(') || (ch == ']' && top != '[') || (ch == '}' && top != '{'))
                    return false;
            }
        }
        return st.isEmpty();
    }

    public static void main(String[] args) {
        System.out.println((isValid("({[]})") ? "true" : "false") + " " + (isValid("([)]") ? "true" : "false"));
    }
}
"""
      ),
      referenceSolutionByLang = mapOf(
        CompilerLanguage.PYTHON to """def is_valid(s: str) -> bool:
    pairs = {')': '(', ']': '[', '}': '{'}
    stack = []
    for ch in s:
        if ch in '([{':
            stack.append(ch)
        elif not stack or stack.pop() != pairs.get(ch):
            return False
    return len(stack) == 0

print("true" if is_valid("({[]})") else "false", "true" if is_valid("([)]") else "false")
"""
      ),
      complexityAnalysis = "Time Complexity: O(N) | Space Complexity: O(N) stack",
      explanation = "Using a Stack guarantees that the most recent unmatched opening delimiter closes first."
    ),
    InterviewCodingChallenge(
      id = "code_a_max_subarray",
      topic = "Dynamic Programming",
      difficulty = InterviewDifficulty.ADVANCED,
      title = "Kadane's Maximum Subarray Sum",
      problemStatement = "Find the largest contiguous subarray sum in [-2, 1, -3, 4, -1, 2, 1, -5, 4] in O(N) time and O(1) space.",
      sampleInput = "nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]",
      sampleOutput = "6",
      constraints = "Solve in linear time without O(N^2) prefix loops.",
      hint = "At each element, either extend the running subarray (cur + x) or restart at x if cur became negative.",
      starterCodeByLang = mapOf(
        CompilerLanguage.PYTHON to """nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]
cur = best = nums[0]
for x in nums[1:]:
    cur = max(x, cur + x)
    best = max(best, cur)
print(best)
""",
        CompilerLanguage.CPP to """#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;

int main() {
    vector<int> nums = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
    int cur = nums[0], best = nums[0];
    for (size_t i = 1; i < nums.size(); i++) {
        cur = max(nums[i], cur + nums[i]);
        best = max(best, cur);
    }
    cout << best << endl;
    return 0;
}
""",
        CompilerLanguage.JAVA to """public class Main {
    public static void main(String[] args) {
        int[] nums = {-2, 1, -3, 4, -1, 2, 1, -5, 4};
        int cur = nums[0], best = nums[0];
        for (int i = 1; i < nums.length; i++) {
            cur = Math.max(nums[i], cur + nums[i]);
            best = Math.max(best, cur);
        }
        System.out.println(best);
    }
}
"""
      ),
      referenceSolutionByLang = mapOf(
        CompilerLanguage.PYTHON to """nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]
cur = best = nums[0]
for x in nums[1:]:
    cur = max(x, cur + x)
    best = max(best, cur)
print(best)
"""
      ),
      complexityAnalysis = "Time Complexity: O(N) | Space Complexity: O(1)",
      explanation = "Kadane's DP recurrence cur = max(x, cur + x) discards negative prefixes automatically while tracking global maximum."
    )
  )

  fun evaluateStructuredTextAnswer(
    question: InterviewPrepQuestion,
    userAnswer: String
  ): com.example.model.InterviewEvaluationResult {
    val normalized = userAnswer.trim().lowercase()
    val matched = question.expectedPoints.filter { normalized.contains(it.lowercase()) }
    val missing = question.expectedPoints.filterNot { normalized.contains(it.lowercase()) }
    val wordCount = userAnswer.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.size

    val conceptCoverage = if (question.expectedPoints.isEmpty()) 1f else {
      matched.size.toFloat() / question.expectedPoints.size.toFloat()
    }
    val depthBonus = when {
      wordCount >= 35 -> 25
      wordCount >= 18 -> 16
      wordCount >= 8 -> 8
      else -> 0
    }
    val rawScore = (conceptCoverage * 75f).toInt() + depthBonus
    val score = rawScore.coerceIn(if (userAnswer.isBlank()) 0 else 15, 100)

    val verdict = when {
      score >= 80 -> "Strong Interview Answer"
      score >= 55 -> "Good Start — Refine Details"
      else -> "Needs Key Concepts & Structure"
    }
    val strengths = buildList {
      if (matched.isNotEmpty()) {
        add("Covered core points: ${matched.joinToString(", ")}.")
      }
      if (wordCount >= 18) {
        add("Clear explanatory length ($wordCount words) suitable for verbal delivery.")
      }
      if (isEmpty()) {
        add("Attempted the prompt directly.")
      }
    }
    val improvements = buildList {
      if (missing.isNotEmpty()) {
        add("Weave in missing technical/behavioral keywords: ${missing.take(4).joinToString(", ")}.")
      }
      if (wordCount < 18) {
        add("Expand with a concrete example, metric, or complexity trade-off.")
      }
      add("Takeaway reminder: ${question.keyTakeaway}")
    }

    return com.example.model.InterviewEvaluationResult(
      scorePercent = score,
      verdict = verdict,
      strengths = strengths,
      improvements = improvements,
      idealAnswer = question.modelAnswer
    )
  }
}
