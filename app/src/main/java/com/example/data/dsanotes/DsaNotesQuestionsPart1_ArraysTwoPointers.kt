package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty

internal val dsaQuestionsArraysAndTwoPointers: List<DsaInterviewQuestion> = listOf(
  // ==================== 1. Arrays & Hashing (11) ====================
  DsaInterviewQuestion(
    id = "q_01_01", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 1, globalNumber = 1,
    title = "Two Sum", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "HashMap of value -> index",
    problemDescription = "Given an integer array nums and an integer target, return the two 0-based indices whose elements add up to target. Exactly one valid pair exists.",
    approach = "Store previously visited values and their indices in a HashMap. At index i, check if complement = target - nums[i] is already present before inserting nums[i].",
    algorithmSteps = listOf(
      "Initialize empty map seen[value] = index.",
      "Loop i from 0 to n - 1 and compute need = target - nums[i].",
      "If need is in seen, return [seen[need], i].",
      "Otherwise store seen[nums[i]] = i."
    ),
    sampleInput = "4\n2 7 11 15\n9", expectedOutput = "0 1",
    explanation = "At i=0 we store 2->0. At i=1 complement 9-7=2 exists at index 0, so we output 0 1.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, target; scanf("%d", &n);
    int a[200]; for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    scanf("%d", &target);
    for (int i = 0; i < n; i++)
        for (int j = i + 1; j < n; j++)
            if (a[i] + a[j] == target) { printf("%d %d\n", i, j); return 0; }
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <unordered_map>
#include <vector>
using namespace std;
int main() {
    int n, t; cin >> n; vector<int> a(n);
    for (int& x : a) cin >> x; cin >> t;
    unordered_map<int, int> seen;
    for (int i = 0; i < n; ++i) {
        if (seen.count(t - a[i])) { cout << seen[t - a[i]] << " " << i << "\n"; return 0; }
        seen[a[i]] = i;
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int target = sc.nextInt();
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int need = target - a[i];
            if (seen.containsKey(need)) { System.out.println(seen.get(need) + " " + i); return; }
            seen.put(a[i], i);
        }
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a, target = d[0], d[1:1 + d[0]], d[1 + d[0]]
seen = {}
for i, x in enumerate(a):
    if target - x in seen:
        print(seen[target - x], i)
        break
    seen[x] = i""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_02", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 2, globalNumber = 2,
    title = "Contains Duplicate", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "HashSet",
    problemDescription = "Given an integer array nums, return true if any value appears at least twice, or false if all elements are distinct.",
    approach = "Insert elements one by one into a HashSet; if add() returns false (already seen), a duplicate exists immediately.",
    algorithmSteps = listOf(
      "Create an empty HashSet seen.",
      "For each element x in nums: if x is already in seen, return true.",
      "Insert x into seen; after loop return false."
    ),
    sampleInput = "4\n1 2 3 1", expectedOutput = "true",
    explanation = "1 is inserted first and detected again at index 3.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int cmp(const void* a, const void* b){ return (*(int*)a - *(int*)b); }
int main(void) {
    int n; scanf("%d", &n); int a[200];
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    qsort(a, n, sizeof(int), cmp);
    for (int i = 1; i < n; i++) if (a[i] == a[i - 1]) { printf("true\n"); return 0; }
    printf("false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <unordered_set>
using namespace std;
int main() {
    int n, x; cin >> n; unordered_set<int> s;
    while (n--) { cin >> x; if (!s.insert(x).second) { cout << "true\n"; return 0; } }
    cout << "false\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); Set<Integer> seen = new HashSet<>();
        for (int i = 0; i < n; i++) if (!seen.add(sc.nextInt())) { System.out.println("true"); return; }
        System.out.println("false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
nums = d[1:1 + d[0]]
print("true" if len(set(nums)) < len(nums) else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_03", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 3, globalNumber = 3,
    title = "Valid Anagram", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Frequency count",
    problemDescription = "Given two lowercase strings s and t, determine whether t is an anagram of s (same character frequencies).",
    approach = "Verify lengths match, then increment counts[c] for s and decrement counts[c] for t; all 26 buckets must end at 0.",
    algorithmSteps = listOf(
      "If s.length != t.length return false.",
      "Maintain int[26] counts.",
      "Add +1 for chars in s and -1 for chars in t.",
      "Verify every entry in counts equals 0."
    ),
    sampleInput = "anagram nagaram", expectedOutput = "true",
    explanation = "Both words have three a's, one g, one m, one n, and one r.",
    timeComplexity = "O(n)", spaceComplexity = "O(1) (26 letters)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int main(void) {
    char s[200], t[200]; scanf("%s %s", s, t);
    if (strlen(s) != strlen(t)) { printf("false\n"); return 0; }
    int cnt[26] = {0};
    for (int i = 0; s[i]; i++) { cnt[s[i] - 'a']++; cnt[t[i] - 'a']--; }
    for (int i = 0; i < 26; i++) if (cnt[i] != 0) { printf("false\n"); return 0; }
    printf("true\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
using namespace std;
int main() {
    string s, t; cin >> s >> t;
    if (s.size() != t.size()) { cout << "false\n"; return 0; }
    int cnt[26] = {0};
    for (size_t i = 0; i < s.size(); ++i) { cnt[s[i] - 'a']++; cnt[t[i] - 'a']--; }
    for (int x : cnt) if (x != 0) { cout << "false\n"; return 0; }
    cout << "true\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.next(), t = sc.next();
        if (s.length() != t.length()) { System.out.println("false"); return; }
        int[] cnt = new int[26];
        for (int i = 0; i < s.length(); i++) { cnt[s.charAt(i) - 'a']++; cnt[t.charAt(i) - 'a']--; }
        for (int x : cnt) if (x != 0) { System.out.println("false"); return; }
        System.out.println("true");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import Counter
s, t = sys.stdin.read().split()[:2]
print("true" if Counter(s) == Counter(t) else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_04", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 4, globalNumber = 4,
    title = "Group Anagrams", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Sorted string / count key in map",
    problemDescription = "Group an array of strings so that all strings sharing identical character counts appear in the same group.",
    approach = "Map each word to a canonical key (either sorted characters or '#'-delimited 26-letter count signature) in a HashMap<String, List<String>>.",
    algorithmSteps = listOf(
      "Create HashMap<String, List<String>> groups.",
      "For each string s, build sorted key or frequency signature key.",
      "Append s into groups[key].",
      "Return all grouped lists."
    ),
    sampleInput = "6\neat tea tan ate nat bat", expectedOutput = "eat tea ate | tan nat | bat",
    explanation = "eat/tea/ate share key 'aet'; tan/nat share 'ant'; bat has 'abt'.",
    timeComplexity = "O(n * k log k) or O(n * k) with count key", spaceComplexity = "O(n * k)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
typedef struct { char orig[32], key[32]; int idx; } Word;
int cmpC(const void* a, const void* b){ return *(const char*)a - *(const char*)b; }
int cmpW(const void* a, const void* b){
    const Word *x = (const Word*)a, *y = (const Word*)b;
    int r = strcmp(x->key, y->key);
    return r != 0 ? r : (x->idx - y->idx);
}
int main(void) {
    int n; scanf("%d", &n); Word w[50];
    for (int i = 0; i < n; i++) {
        scanf("%s", w[i].orig); strcpy(w[i].key, w[i].orig); w[i].idx = i;
        qsort(w[i].key, strlen(w[i].key), 1, cmpC);
    }
    qsort(w, n, sizeof(Word), cmpW);
    for (int i = 0; i < n; i++) {
        if (i > 0) printf(strcmp(w[i].key, w[i - 1].key) == 0 ? " " : " | ");
        printf("%s", w[i].orig);
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <map>
#include <string>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; map<string, vector<string>> g; vector<string> order;
    for (int i = 0; i < n; ++i) {
        string w; cin >> w; string k = w; sort(k.begin(), k.end());
        if (!g.count(k)) order.push_back(k);
        g[k].push_back(w);
    }
    for (size_t i = 0; i < order.size(); ++i) {
        if (i > 0) cout << " | ";
        auto& v = g[order[i]];
        for (size_t j = 0; j < v.size(); ++j) cout << (j ? " " : "") << v[j];
    }
    cout << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Map<String, List<String>> map = new LinkedHashMap<>();
        for (int i = 0; i < n; i++) {
            String w = sc.next(); char[] c = w.toCharArray(); Arrays.sort(c);
            map.computeIfAbsent(new String(c), k -> new ArrayList<>()).add(w);
        }
        List<String> parts = new ArrayList<>();
        for (List<String> grp : map.values()) parts.add(String.join(" ", grp));
        System.out.println(String.join(" | ", parts));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import defaultdict
tokens = sys.stdin.read().split()
n, words = int(tokens[0]), tokens[1:1 + int(tokens[0])]
groups = defaultdict(list)
for w in words:
    groups["".join(sorted(w))].append(w)
print(" | ".join(" ".join(v) for v in groups.values()))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_05", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 5, globalNumber = 5,
    title = "Top K Frequent Elements", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Count + bucket sort / heap",
    problemDescription = "Given an integer array nums and integer k, return the k most frequent elements.",
    approach = "Count element frequencies in a HashMap, then place elements into frequency buckets indexed 1..n (O(n)) or maintain a size-k min-heap (O(n log k)).",
    algorithmSteps = listOf(
      "Build frequency map freq[x].",
      "Create bucket array of size n + 1 where bucket[f] holds values occurring f times.",
      "Scan buckets from f = n down to 1, collecting elements until k items are gathered."
    ),
    sampleInput = "6 2\n1 1 1 2 2 3", expectedOutput = "1 2",
    explanation = "1 appears 3 times and 2 appears 2 times; scanning from highest bucket yields 1 and 2 in O(n).",
    timeComplexity = "O(n) with bucket sort", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct { int val, cnt; } Pair;
int cmp(const void* a, const void* b){ return ((const Pair*)b)->cnt - ((const Pair*)a)->cnt; }
int main(void) {
    int n, k, x; scanf("%d %d", &n, &k);
    Pair p[200]; int sz = 0;
    for (int i = 0; i < n; i++) {
        scanf("%d", &x); int found = 0;
        for (int j = 0; j < sz; j++) if (p[j].val == x) { p[j].cnt++; found = 1; break; }
        if (!found) { p[sz].val = x; p[sz++].cnt = 1; }
    }
    qsort(p, sz, sizeof(Pair), cmp);
    for (int i = 0; i < k && i < sz; i++) printf("%d%s", p[i].val, (i + 1 == k) ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <unordered_map>
#include <vector>
using namespace std;
int main() {
    int n, k, x; cin >> n >> k;
    unordered_map<int, int> freq;
    for (int i = 0; i < n; ++i) { cin >> x; freq[x]++; }
    vector<vector<int>> b(n + 1);
    for (auto& [v, c] : freq) b[c].push_back(v);
    vector<int> ans;
    for (int f = n; f >= 1 && (int)ans.size() < k; --f)
        for (int v : b[f]) { ans.push_back(v); if ((int)ans.size() == k) break; }
    for (int i = 0; i < (int)ans.size(); ++i) cout << ans[i] << (i + 1 == (int)ans.size() ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), k = sc.nextInt();
        Map<Integer, Integer> freq = new HashMap<>();
        for (int i = 0; i < n; i++) { int x = sc.nextInt(); freq.put(x, freq.getOrDefault(x, 0) + 1); }
        List<List<Integer>> b = new ArrayList<>(n + 1);
        for (int i = 0; i <= n; i++) b.add(new ArrayList<>());
        freq.forEach((v, c) -> b.get(c).add(v));
        List<Integer> ans = new ArrayList<>();
        for (int f = n; f >= 1 && ans.size() < k; f--)
            for (int v : b.get(f)) { ans.add(v); if (ans.size() == k) break; }
        for (int i = 0; i < ans.size(); i++) System.out.print((i > 0 ? " " : "") + ans.get(i));
        System.out.println();
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import Counter
d = list(map(int, sys.stdin.read().split()))
n, k, nums = d[0], d[1], d[2:2 + d[0]]
buckets = [[] for _ in range(n + 1)]
for v, c in Counter(nums).items():
    buckets[c].append(v)
ans = []
for f in range(n, 0, -1):
    for v in buckets[f]:
        ans.append(v)
        if len(ans) == k:
            print(*ans)
            sys.exit(0)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_06", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 6, globalNumber = 6,
    title = "Product of Array Except Self", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Prefix & suffix products",
    problemDescription = "Return an array res where res[i] equals the product of all elements of nums except nums[i], without using division and in O(n) time.",
    approach = "Fill res[i] with running left-prefix product in a forward pass, then multiply by running right-suffix product in a backward pass using one scalar variable.",
    algorithmSteps = listOf(
      "Initialize prefix = 1; for i = 0..n-1 set res[i] = prefix, prefix *= nums[i].",
      "Initialize suffix = 1; for i = n-1 down to 0 multiply res[i] *= suffix, suffix *= nums[i]."
    ),
    sampleInput = "4\n1 2 3 4", expectedOutput = "24 12 8 6",
    explanation = "Forward pass sets [1, 1, 2, 6]; backward pass multiplies by suffixes [24, 12, 4, 1] -> [24, 12, 8, 6].",
    timeComplexity = "O(n)", spaceComplexity = "O(1) extra excluding output",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n; scanf("%d", &n); int a[200], res[200];
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    int pre = 1;
    for (int i = 0; i < n; i++) { res[i] = pre; pre *= a[i]; }
    int suf = 1;
    for (int i = n - 1; i >= 0; i--) { res[i] *= suf; suf *= a[i]; }
    for (int i = 0; i < n; i++) printf("%d%s", res[i], (i + 1 == n) ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n), res(n, 1);
    for (int& x : a) cin >> x;
    int pre = 1, suf = 1;
    for (int i = 0; i < n; ++i) { res[i] = pre; pre *= a[i]; }
    for (int i = n - 1; i >= 0; --i) { res[i] *= suf; suf *= a[i]; }
    for (int i = 0; i < n; ++i) cout << res[i] << (i + 1 == n ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n], res = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int pre = 1, suf = 1;
        for (int i = 0; i < n; i++) { res[i] = pre; pre *= a[i]; }
        for (int i = n - 1; i >= 0; i--) { res[i] *= suf; suf *= a[i]; }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i > 0 ? " " : "").append(res[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a = d[0], d[1:1 + d[0]]
res = [1] * n
pre = 1
for i in range(n):
    res[i] = pre
    pre *= a[i]
suf = 1
for i in range(n - 1, -1, -1):
    res[i] *= suf
    suf *= a[i]
print(*res)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_07", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 7, globalNumber = 7,
    title = "Longest Consecutive Sequence", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "HashSet, start only at sequence heads",
    problemDescription = "Given an unsorted integer array nums, find the length of the longest consecutive elements sequence in O(n) time.",
    approach = "Put all numbers into a HashSet. Iterate over unique values x; only start counting upward (x+1, x+2, ...) when (x - 1) is NOT in the set, ensuring each number is visited at most twice.",
    algorithmSteps = listOf(
      "Insert all nums into HashSet s.",
      "For each x in s: skip if (x - 1) is in s.",
      "Walk curr = x while curr + 1 is in s, tracking max streak."
    ),
    sampleInput = "6\n100 4 200 1 3 2", expectedOutput = "4",
    explanation = "Only 100, 200, and 1 lack left neighbors. Starting from 1 counts 1->2->3->4 giving length 4.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int cmp(const void* a, const void* b){ return *(int*)a - *(int*)b; }
int main(void) {
    int n; scanf("%d", &n); if (n == 0) { printf("0\n"); return 0; }
    int a[200]; for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    qsort(a, n, sizeof(int), cmp);
    int best = 1, cur = 1;
    for (int i = 1; i < n; i++) {
        if (a[i] == a[i - 1]) continue;
        if (a[i] == a[i - 1] + 1) cur++; else cur = 1;
        if (cur > best) best = cur;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <unordered_set>
using namespace std;
int main() {
    int n, x; cin >> n; unordered_set<int> s;
    for (int i = 0; i < n; ++i) { cin >> x; s.insert(x); }
    int best = 0;
    for (int v : s) if (!s.count(v - 1)) {
        int cur = 1; while (s.count(v + cur)) ++cur;
        best = max(best, cur);
    }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); Set<Integer> s = new HashSet<>();
        for (int i = 0; i < n; i++) s.add(sc.nextInt());
        int best = 0;
        for (int v : s) if (!s.contains(v - 1)) {
            int cur = 1; while (s.contains(v + cur)) cur++;
            best = Math.max(best, cur);
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
s = set(d[1:1 + d[0]])
best = 0
for v in s:
    if v - 1 not in s:
        cur = 1
        while v + cur in s:
            cur += 1
        best = max(best, cur)
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_08", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 8, globalNumber = 8,
    title = "Maximum Subarray (Kadane)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Running sum, reset when negative",
    problemDescription = "Find the contiguous subarray (containing at least one number) which has the largest sum.",
    approach = "Kadane's Algorithm: at each number x, either extend the current subarray (cur + x) or start fresh at x (`cur = max(x, cur + x)`), tracking the global maximum.",
    algorithmSteps = listOf(
      "Set cur = nums[0], best = nums[0].",
      "For each element x from index 1..n-1: cur = max(x, cur + x), best = max(best, cur).",
      "Return best."
    ),
    sampleInput = "9\n-2 1 -3 4 -1 2 1 -5 4", expectedOutput = "6",
    explanation = "Subarray [4, -1, 2, 1] achieves maximum sum 6; negative prefixes are discarded cleanly.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, x; scanf("%d %d", &n, &x);
    int cur = x, best = x;
    for (int i = 1; i < n; i++) {
        scanf("%d", &x);
        cur = (cur + x > x) ? cur + x : x;
        if (cur > best) best = cur;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
using namespace std;
int main() {
    int n, x; cin >> n >> x;
    int cur = x, best = x;
    for (int i = 1; i < n; ++i) {
        cin >> x; cur = max(x, cur + x); best = max(best, cur);
    }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), cur = sc.nextInt(), best = cur;
        for (int i = 1; i < n; i++) {
            int x = sc.nextInt(); cur = Math.max(x, cur + x); best = Math.max(best, cur);
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
nums = d[1:1 + d[0]]
cur = best = nums[0]
for x in nums[1:]:
    cur = max(x, cur + x)
    best = max(best, cur)
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_09", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 9, globalNumber = 9,
    title = "Subarray Sum Equals K", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Prefix sum + HashMap",
    problemDescription = "Given an integer array nums (which may include negative values) and target k, count the total number of contiguous subarrays summing to k.",
    approach = "Maintain running prefixSum and HashMap prefCount storing how many times each prefix sum occurred. Initialize prefCount[0] = 1; add prefCount[prefixSum - k] at each step.",
    algorithmSteps = listOf(
      "Initialize map prefCount = {0: 1}, prefixSum = 0, ans = 0.",
      "For each x: prefixSum += x; ans += prefCount.getOrDefault(prefixSum - k, 0).",
      "Increment prefCount[prefixSum] by 1."
    ),
    sampleInput = "3 2\n1 1 1", expectedOutput = "2",
    explanation = "Both [1, 1] windows (indices 0..1 and 1..2) produce prefixSum - k present in map.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, k, a[200], pref[201] = {0};
    scanf("%d %d", &n, &k);
    for (int i = 0; i < n; i++) { scanf("%d", &a[i]); pref[i + 1] = pref[i] + a[i]; }
    int cnt = 0;
    for (int l = 0; l < n; l++)
        for (int r = l; r < n; r++) if (pref[r + 1] - pref[l] == k) cnt++;
    printf("%d\n", cnt); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <unordered_map>
using namespace std;
int main() {
    int n, k, x, sum = 0, ans = 0; cin >> n >> k;
    unordered_map<int, int> pref; pref[0] = 1;
    while (n--) { cin >> x; sum += x; ans += pref[sum - k]; pref[sum]++; }
    cout << ans << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), k = sc.nextInt(), sum = 0, ans = 0;
        Map<Integer, Integer> pref = new HashMap<>(); pref.put(0, 1);
        for (int i = 0; i < n; i++) {
            sum += sc.nextInt();
            ans += pref.getOrDefault(sum - k, 0);
            pref.put(sum, pref.getOrDefault(sum, 0) + 1);
        }
        System.out.println(ans);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import defaultdict
d = list(map(int, sys.stdin.read().split()))
n, k, nums = d[0], d[1], d[2:2 + d[0]]
pref = defaultdict(int, {0: 1})
s = ans = 0
for x in nums:
    s += x
    ans += pref[s - k]
    pref[s] += 1
print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_10", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 10, globalNumber = 10,
    title = "Majority Element", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Boyer-Moore voting",
    problemDescription = "Find the element appearing strictly more than floor(n / 2) times in an array of size n.",
    approach = "Boyer-Moore Voting cancels pairs of distinct elements: maintain candidate and count; reset candidate whenever count == 0.",
    algorithmSteps = listOf(
      "Initialize candidate = 0, count = 0.",
      "For each x: if count == 0 set candidate = x.",
      "Add +1 to count if x == candidate, else -1.",
      "Remaining candidate is guaranteed to be the majority."
    ),
    sampleInput = "7\n2 2 1 1 1 2 2", expectedOutput = "2",
    explanation = "Pairs of (2, 1) cancel out, leaving 2 with positive vote count.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, x, cand = 0, cnt = 0; scanf("%d", &n);
    while (n--) {
        scanf("%d", &x);
        if (cnt == 0) cand = x;
        cnt += (x == cand) ? 1 : -1;
    }
    printf("%d\n", cand); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
int main() {
    int n, x, cand = 0, cnt = 0; cin >> n;
    while (n--) { cin >> x; if (cnt == 0) cand = x; cnt += (x == cand ? 1 : -1); }
    cout << cand << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), cand = 0, cnt = 0;
        for (int i = 0; i < n; i++) {
            int x = sc.nextInt(); if (cnt == 0) cand = x; cnt += (x == cand ? 1 : -1);
        }
        System.out.println(cand);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
cand = cnt = 0
for x in d[1:1 + d[0]]:
    if cnt == 0: cand = x
    cnt += 1 if x == cand else -1
print(cand)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_01_11", topicId = "arrays_hashing", topicOrder = 1, numberInTopic = 11, globalNumber = 11,
    title = "Rotate Array / Next Permutation", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Reverse tricks",
    problemDescription = "Rotate an array right by k steps in-place in O(1) space (and know the reverse-suffix trick for Next Permutation).",
    approach = "Compute k %= n, reverse the entire array, reverse the first k elements, then reverse the remaining n - k elements.",
    algorithmSteps = listOf(
      "Normalize k = k % n.",
      "Reverse range [0..n-1].",
      "Reverse range [0..k-1].",
      "Reverse range [k..n-1]."
    ),
    sampleInput = "7 3\n1 2 3 4 5 6 7", expectedOutput = "5 6 7 1 2 3 4",
    explanation = "[1..7] -> [7,6,5,4,3,2,1] -> reverse first 3 -> [5,6,7,...] -> reverse rest -> [5,6,7,1,2,3,4].",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
void rev(int a[], int l, int r){ while(l < r){ int t=a[l]; a[l++]=a[r]; a[r--]=t; } }
int main(void) {
    int n, k, a[200]; scanf("%d %d", &n, &k);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    k %= n; rev(a, 0, n - 1); rev(a, 0, k - 1); rev(a, k, n - 1);
    for (int i = 0; i < n; i++) printf("%d%s", a[i], (i + 1 == n) ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, k; cin >> n >> k; vector<int> a(n);
    for (int& x : a) cin >> x;
    k %= n; reverse(a.begin(), a.end()); reverse(a.begin(), a.begin() + k); reverse(a.begin() + k, a.end());
    for (int i = 0; i < n; ++i) cout << a[i] << (i + 1 == n ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void rev(int[] a, int l, int r){ while(l<r){ int t=a[l]; a[l++]=a[r]; a[r--]=t; } }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), k = sc.nextInt() % n; int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        rev(a, 0, n - 1); rev(a, 0, k - 1); rev(a, k, n - 1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i > 0 ? " " : "").append(a[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, k, a = d[0], d[1] % d[0], d[2:2 + d[0]]
def rev(l, r):
    while l < r:
        a[l], a[r] = a[r], a[l]; l += 1; r -= 1
rev(0, n - 1); rev(0, k - 1); rev(k, n - 1)
print(*a)""".trimIndent()
    )
  ),

  // ==================== 2. Two Pointers (8) ====================
  DsaInterviewQuestion(
    id = "q_02_01", topicId = "two_pointers", topicOrder = 2, numberInTopic = 1, globalNumber = 12,
    title = "Valid Palindrome", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Pointers from both ends",
    problemDescription = "Check whether a given string is a palindrome considering only alphanumeric characters and ignoring case.",
    approach = "Place left = 0 and right = n - 1. Skip non-alphanumeric chars on either side, then compare lowercase(s[left]) == lowercase(s[right]).",
    algorithmSteps = listOf(
      "Initialize l = 0, r = s.length - 1.",
      "Advance l while s[l] is non-alphanumeric; decrement r while s[r] is non-alphanumeric.",
      "Compare lowercase characters; return false on mismatch; return true if l >= r."
    ),
    sampleInput = "raceacar", expectedOutput = "false",
    explanation = "'e' and 'a' mismatch when l=3, r=4.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <ctype.h>
#include <stdio.h>
#include <string.h>
int main(void) {
    char s[200]; scanf("%199s", s);
    int l = 0, r = (int)strlen(s) - 1;
    while (l < r) {
        while (l < r && !isalnum((unsigned char)s[l])) l++;
        while (l < r && !isalnum((unsigned char)s[r])) r--;
        if (tolower((unsigned char)s[l]) != tolower((unsigned char)s[r])) { printf("false\n"); return 0; }
        l++; r--;
    }
    printf("true\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <cctype>
#include <iostream>
#include <string>
using namespace std;
int main() {
    string s; getline(cin, s);
    int l = 0, r = (int)s.size() - 1;
    while (l < r) {
        while (l < r && !isalnum((unsigned char)s[l])) ++l;
        while (l < r && !isalnum((unsigned char)s[r])) --r;
        if (tolower((unsigned char)s[l]) != tolower((unsigned char)s[r])) { cout << "false\n"; return 0; }
        ++l; --r;
    }
    cout << "true\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.nextLine();
        int l = 0, r = s.length() - 1;
        while (l < r) {
            while (l < r && !Character.isLetterOrDigit(s.charAt(l))) l++;
            while (l < r && !Character.isLetterOrDigit(s.charAt(r))) r--;
            if (Character.toLowerCase(s.charAt(l)) != Character.toLowerCase(s.charAt(r))) {
                System.out.println("false"); return;
            }
            l++; r--;
        }
        System.out.println("true");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s = [c.lower() for c in sys.stdin.read().strip() if c.isalnum()]
l, r = 0, len(s) - 1
ok = True
while l < r:
    if s[l] != s[r]:
        ok = False; break
    l += 1; r -= 1
print("true" if ok else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_02_02", topicId = "two_pointers", topicOrder = 2, numberInTopic = 2, globalNumber = 13,
    title = "Two Sum II (sorted)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Move pointer by comparing sum",
    problemDescription = "Given a 1-indexed sorted array numbers and target, return the 1-based indices [index1, index2] adding to target in O(1) extra space.",
    approach = "Initialize l = 0 and r = n - 1. If a[l] + a[r] < target increment l; if > target decrement r; otherwise return (l+1, r+1).",
    algorithmSteps = listOf(
      "Set l = 0, r = n - 1.",
      "While l < r: sum = a[l] + a[r].",
      "Return l+1, r+1 on exact match; advance l if sum < target else r--."
    ),
    sampleInput = "4\n2 7 11 15\n9", expectedOutput = "1 2",
    explanation = "2 + 15 = 17 > 9 (r--), 2 + 11 = 13 > 9 (r--), 2 + 7 = 9 -> 1 2.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, t, a[200]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]); scanf("%d", &t);
    int l = 0, r = n - 1;
    while (l < r) {
        int s = a[l] + a[r];
        if (s == t) { printf("%d %d\n", l + 1, r + 1); return 0; }
        if (s < t) l++; else r--;
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, t; cin >> n; vector<int> a(n); for (int& x : a) cin >> x; cin >> t;
    int l = 0, r = n - 1;
    while (l < r) {
        int s = a[l] + a[r];
        if (s == t) { cout << l + 1 << " " << r + 1 << "\n"; return 0; }
        if (s < t) ++l; else --r;
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int t = sc.nextInt(), l = 0, r = n - 1;
        while (l < r) {
            int s = a[l] + a[r];
            if (s == t) { System.out.println((l + 1) + " " + (r + 1)); return; }
            if (s < t) l++; else r--;
        }
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a, t = d[0], d[1:1 + d[0]], d[1 + d[0]]
l, r = 0, n - 1
while l < r:
    s = a[l] + a[r]
    if s == t: print(l + 1, r + 1); break
    if s < t: l += 1
    else: r -= 1""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_02_03", topicId = "two_pointers", topicOrder = 2, numberInTopic = 3, globalNumber = 14,
    title = "3Sum", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Sort + fix one + two pointers, skip duplicates",
    problemDescription = "Find all unique triplets [a, b, c] in nums such that a + b + c == 0.",
    approach = "Sort the array. Fix index i (skip duplicate a[i] == a[i-1]), then run Two Pointers l = i+1, r = n-1 skipping duplicates after every valid match.",
    algorithmSteps = listOf(
      "Sort nums ascending.",
      "For i = 0..n-3: if i > 0 and nums[i] == nums[i-1] continue.",
      "Run l = i + 1, r = n - 1 checking sum = nums[i] + nums[l] + nums[r].",
      "When sum == 0 record triplet, advance l++, r-- and skip equal adjacent values."
    ),
    sampleInput = "6\n-1 0 1 2 -1 -4", expectedOutput = "[-1,-1,2] [-1,0,1]",
    explanation = "Sorted [-4,-1,-1,0,1,2] yields two distinct zero-sum triplets.",
    timeComplexity = "O(n^2)", spaceComplexity = "O(1) extra excluding sort/output",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int cmp(const void* a, const void* b){ return *(int*)a - *(int*)b; }
int main(void) {
    int n, a[200]; scanf("%d", &n); for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    qsort(a, n, sizeof(int), cmp); int first = 1;
    for (int i = 0; i < n - 2; i++) {
        if (i > 0 && a[i] == a[i - 1]) continue;
        int l = i + 1, r = n - 1;
        while (l < r) {
            int s = a[i] + a[l] + a[r];
            if (s == 0) {
                if (!first) printf(" "); first = 0;
                printf("[%d,%d,%d]", a[i], a[l], a[r]);
                while (l < r && a[l] == a[l + 1]) l++;
                while (l < r && a[r] == a[r - 1]) r--;
                l++; r--;
            } else if (s < 0) l++; else r--;
        }
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n); for (int& x : a) cin >> x;
    sort(a.begin(), a.end()); bool first = true;
    for (int i = 0; i < n - 2; ++i) {
        if (i > 0 && a[i] == a[i - 1]) continue;
        int l = i + 1, r = n - 1;
        while (l < r) {
            int s = a[i] + a[l] + a[r];
            if (s == 0) {
                if (!first) cout << " "; first = false;
                cout << "[" << a[i] << "," << a[l] << "," << a[r] << "]";
                while (l < r && a[l] == a[l + 1]) ++l;
                while (l < r && a[r] == a[r - 1]) --r;
                ++l; --r;
            } else if (s < 0) ++l; else --r;
        }
    }
    cout << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        Arrays.sort(a); List<String> res = new ArrayList<>();
        for (int i = 0; i < n - 2; i++) {
            if (i > 0 && a[i] == a[i - 1]) continue;
            int l = i + 1, r = n - 1;
            while (l < r) {
                int s = a[i] + a[l] + a[r];
                if (s == 0) {
                    res.add("[" + a[i] + "," + a[l] + "," + a[r] + "]");
                    while (l < r && a[l] == a[l + 1]) l++;
                    while (l < r && a[r] == a[r - 1]) r--;
                    l++; r--;
                } else if (s < 0) l++; else r--;
            }
        }
        System.out.println(String.join(" ", res));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a = d[0], sorted(d[1:1 + d[0]])
res = []
for i in range(n - 2):
    if i > 0 and a[i] == a[i - 1]: continue
    l, r = i + 1, n - 1
    while l < r:
        s = a[i] + a[l] + a[r]
        if s == 0:
            res.append(f"[{a[i]},{a[l]},{a[r]}]")
            while l < r and a[l] == a[l + 1]: l += 1
            while l < r and a[r] == a[r - 1]: r -= 1
            l += 1; r -= 1
        elif s < 0: l += 1
        else: r -= 1
print(" ".join(res))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_02_04", topicId = "two_pointers", topicOrder = 2, numberInTopic = 4, globalNumber = 15,
    title = "Container With Most Water", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Move the shorter wall",
    problemDescription = "Given vertical heights array h, choose two lines maximizing min(h[l], h[r]) * (r - l).",
    approach = "Start at widest boundaries l=0, r=n-1. Since width decreases every move, only moving the shorter height inward can possibly uncover a taller limiting line.",
    algorithmSteps = listOf(
      "Set l = 0, r = n - 1, best = 0.",
      "While l < r: compute area = min(h[l], h[r]) * (r - l); update best.",
      "If h[l] < h[r] increment l, else decrement r."
    ),
    sampleInput = "9\n1 8 6 2 5 4 8 3 7", expectedOutput = "49",
    explanation = "Lines at index 1 (height 8) and index 8 (height 7) span width 7 -> 7 * 7 = 49.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, h[200]; scanf("%d", &n); for (int i = 0; i < n; i++) scanf("%d", &h[i]);
    int l = 0, r = n - 1, best = 0;
    while (l < r) {
        int mh = h[l] < h[r] ? h[l] : h[r];
        int area = mh * (r - l); if (area > best) best = area;
        if (h[l] < h[r]) l++; else r--;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> h(n); for (int& x : h) cin >> x;
    int l = 0, r = n - 1, best = 0;
    while (l < r) {
        best = max(best, min(h[l], h[r]) * (r - l));
        if (h[l] < h[r]) ++l; else --r;
    }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] h = new int[n];
        for (int i = 0; i < n; i++) h[i] = sc.nextInt();
        int l = 0, r = n - 1, best = 0;
        while (l < r) {
            best = Math.max(best, Math.min(h[l], h[r]) * (r - l));
            if (h[l] < h[r]) l++; else r--;
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
h = d[1:1 + d[0]]
l, r, best = 0, len(h) - 1, 0
while l < r:
    best = max(best, min(h[l], h[r]) * (r - l))
    if h[l] < h[r]: l += 1
    else: r -= 1
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_02_05", topicId = "two_pointers", topicOrder = 2, numberInTopic = 5, globalNumber = 16,
    title = "Trapping Rain Water", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Left max / right max pointers",
    problemDescription = "Given n non-negative bar heights of width 1, compute total rainwater trapped after raining.",
    approach = "Maintain l=0, r=n-1 and running leftMax, rightMax. Whichever side has smaller max determines the exact water level above its inward bar in O(1) space.",
    algorithmSteps = listOf(
      "Initialize l = 0, r = n - 1, leftMax = 0, rightMax = 0, water = 0.",
      "While l < r: if h[l] <= h[r], update leftMax or add leftMax - h[l] and l++.",
      "Otherwise update rightMax or add rightMax - h[r] and r--."
    ),
    sampleInput = "12\n0 1 0 2 1 0 1 3 2 1 2 1", expectedOutput = "6",
    explanation = "Six total water units pool across the basins between bars of heights 1, 2, and 3.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, h[200]; scanf("%d", &n); for (int i = 0; i < n; i++) scanf("%d", &h[i]);
    int l = 0, r = n - 1, lm = 0, rm = 0, ans = 0;
    while (l < r) {
        if (h[l] <= h[r]) { if (h[l] >= lm) lm = h[l]; else ans += lm - h[l]; l++; }
        else { if (h[r] >= rm) rm = h[r]; else ans += rm - h[r]; r--; }
    }
    printf("%d\n", ans); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> h(n); for (int& x : h) cin >> x;
    int l = 0, r = n - 1, lm = 0, rm = 0, ans = 0;
    while (l < r) {
        if (h[l] <= h[r]) { lm = max(lm, h[l]); ans += lm - h[l++]; }
        else { rm = max(rm, h[r]); ans += rm - h[r--]; }
    }
    cout << ans << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] h = new int[n];
        for (int i = 0; i < n; i++) h[i] = sc.nextInt();
        int l = 0, r = n - 1, lm = 0, rm = 0, ans = 0;
        while (l < r) {
            if (h[l] <= h[r]) { lm = Math.max(lm, h[l]); ans += lm - h[l++]; }
            else { rm = Math.max(rm, h[r]); ans += rm - h[r--]; }
        }
        System.out.println(ans);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
h = d[1:1 + d[0]]
l, r, lm, rm, ans = 0, len(h) - 1, 0, 0, 0
while l < r:
    if h[l] <= h[r]:
        lm = max(lm, h[l]); ans += lm - h[l]; l += 1
    else:
        rm = max(rm, h[r]); ans += rm - h[r]; r -= 1
print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_02_06", topicId = "two_pointers", topicOrder = 2, numberInTopic = 6, globalNumber = 17,
    title = "Move Zeroes", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Write pointer",
    problemDescription = "Move all 0's to the end of the array while preserving the relative order of non-zero elements in-place.",
    approach = "Use a slow write pointer `w = 0`. Scan fast pointer `i = 0..n-1`; whenever nums[i] != 0, swap nums[w] and nums[i] and increment `w`.",
    algorithmSteps = listOf(
      "Set write = 0.",
      "For i = 0..n-1: if nums[i] != 0 swap(nums[write++], nums[i])."
    ),
    sampleInput = "5\n0 1 0 3 12", expectedOutput = "1 3 12 0 0",
    explanation = "Non-zeros 1, 3, 12 swap sequentially into indices 0, 1, 2 while zeros shift right.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, a[200]; scanf("%d", &n); for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    int w = 0;
    for (int i = 0; i < n; i++) if (a[i] != 0) { int t = a[w]; a[w++] = a[i]; a[i] = t; }
    for (int i = 0; i < n; i++) printf("%d%s", a[i], (i + 1 == n) ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n); for (int& x : a) cin >> x;
    for (int i = 0, w = 0; i < n; ++i) if (a[i] != 0) swap(a[w++], a[i]);
    for (int i = 0; i < n; ++i) cout << a[i] << (i + 1 == n ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        for (int i = 0, w = 0; i < n; i++) if (a[i] != 0) { int t = a[w]; a[w++] = a[i]; a[i] = t; }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i > 0 ? " " : "").append(a[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
a = d[1:1 + d[0]]
w = 0
for i in range(len(a)):
    if a[i] != 0:
        a[w], a[i] = a[i], a[w]; w += 1
print(*a)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_02_07", topicId = "two_pointers", topicOrder = 2, numberInTopic = 7, globalNumber = 18,
    title = "Sort Colors (Dutch Flag)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Three pointers",
    problemDescription = "Sort an array containing only 0s, 1s, and 2s in-place in a single pass with O(1) space.",
    approach = "Maintain three boundaries low, mid, high: [0..low-1]=0s, [low..mid-1]=1s, [high+1..n-1]=2s. Do NOT increment mid when swapping with high because the incoming item from high is uninspected.",
    algorithmSteps = listOf(
      "Set low = 0, mid = 0, high = n - 1.",
      "While mid <= high: if a[mid] == 0 swap(low++, mid++).",
      "Else if a[mid] == 1 mid++; else swap(mid, high--)."
    ),
    sampleInput = "6\n2 0 2 1 1 0", expectedOutput = "0 0 1 1 2 2",
    explanation = "Single Dutch National Flag partition separates 0s left, 1s middle, and 2s right.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
void swp(int* a, int* b){ int t=*a; *a=*b; *b=t; }
int main(void) {
    int n, a[200]; scanf("%d", &n); for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    int lo = 0, mid = 0, hi = n - 1;
    while (mid <= hi) {
        if (a[mid] == 0) swp(&a[lo++], &a[mid++]);
        else if (a[mid] == 1) mid++;
        else swp(&a[mid], &a[hi--]);
    }
    for (int i = 0; i < n; i++) printf("%d%s", a[i], (i + 1 == n) ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n); for (int& x : a) cin >> x;
    int lo = 0, mid = 0, hi = n - 1;
    while (mid <= hi) {
        if (a[mid] == 0) swap(a[lo++], a[mid++]);
        else if (a[mid] == 1) ++mid;
        else swap(a[mid], a[hi--]);
    }
    for (int i = 0; i < n; ++i) cout << a[i] << (i + 1 == n ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void swp(int[] a, int i, int j){ int t=a[i]; a[i]=a[j]; a[j]=t; }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int lo = 0, mid = 0, hi = n - 1;
        while (mid <= hi) {
            if (a[mid] == 0) swp(a, lo++, mid++);
            else if (a[mid] == 1) mid++;
            else swp(a, mid, hi--);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i > 0 ? " " : "").append(a[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
a = d[1:1 + d[0]]
lo, mid, hi = 0, 0, len(a) - 1
while mid <= hi:
    if a[mid] == 0:
        a[lo], a[mid] = a[mid], a[lo]; lo += 1; mid += 1
    elif a[mid] == 1:
        mid += 1
    else:
        a[mid], a[hi] = a[hi], a[mid]; hi -= 1
print(*a)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_02_08", topicId = "two_pointers", topicOrder = 2, numberInTopic = 8, globalNumber = 19,
    title = "Remove Duplicates from Sorted Array", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Slow/fast pointer",
    problemDescription = "Remove duplicates in-place from a sorted array so each unique element appears once and return the unique prefix length k.",
    approach = "Keep slow pointer `k = 1`. Scan `fast` from 1..n-1; whenever `a[fast] != a[k - 1]`, write `a[k++] = a[fast]`.",
    algorithmSteps = listOf(
      "If n == 0 return 0; set k = 1.",
      "For fast = 1..n-1: if a[fast] != a[k - 1] copy a[k++] = a[fast].",
      "Return k and unique prefix a[0..k-1]."
    ),
    sampleInput = "5\n0 0 1 1 2", expectedOutput = "k=3 | 0 1 2",
    explanation = "Unique values 0, 1, 2 compact smoothly into indices 0..2.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, a[200]; scanf("%d", &n); for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    int k = n > 0 ? 1 : 0;
    for (int f = 1; f < n; f++) if (a[f] != a[k - 1]) a[k++] = a[f];
    printf("k=%d |", k); for (int i = 0; i < k; i++) printf(" %d", a[i]); printf("\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n); for (int& x : a) cin >> x;
    int k = n > 0 ? 1 : 0;
    for (int f = 1; f < n; ++f) if (a[f] != a[k - 1]) a[k++] = a[f];
    cout << "k=" << k << " |"; for (int i = 0; i < k; ++i) cout << " " << a[i]; cout << "\n";
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int k = n > 0 ? 1 : 0;
        for (int f = 1; f < n; f++) if (a[f] != a[k - 1]) a[k++] = a[f];
        StringBuilder sb = new StringBuilder("k=" + k + " |");
        for (int i = 0; i < k; i++) sb.append(' ').append(a[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a = d[0], d[1:1 + d[0]]
k = 1 if n > 0 else 0
for f in range(1, n):
    if a[f] != a[k - 1]:
        a[k] = a[f]; k += 1
print(f"k={k} | " + " ".join(map(str, a[:k])))""".trimIndent()
    )
  )
)
