package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty

internal val dsaQuestionsWindowStackBs: List<DsaInterviewQuestion> = listOf(
  // ==================== 3. Sliding Window (7) ====================
  DsaInterviewQuestion(
    id = "q_03_01", topicId = "sliding_window", topicOrder = 3, numberInTopic = 1, globalNumber = 20,
    title = "Best Time to Buy and Sell Stock", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Track min price so far",
    problemDescription = "Given daily stock prices, maximize profit from buying on one day and selling on a later day (0 if no profit possible).",
    approach = "Maintain minPrice seen so far as the buy pointer; at each day update bestProfit = max(bestProfit, price - minPrice).",
    algorithmSteps = listOf(
      "Initialize minPrice = prices[0], maxProfit = 0.",
      "For each price p: update minPrice = min(minPrice, p) and maxProfit = max(maxProfit, p - minPrice)."
    ),
    sampleInput = "6\n7 1 5 3 6 4", expectedOutput = "5",
    explanation = "Buy at 1 (day 2) and sell at 6 (day 5) -> profit 5.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, p; scanf("%d %d", &n, &p); int minP = p, best = 0;
    for (int i = 1; i < n; i++) {
        scanf("%d", &p); if (p < minP) minP = p;
        if (p - minP > best) best = p - minP;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
using namespace std;
int main() {
    int n, p; cin >> n >> p; int minP = p, best = 0;
    for (int i = 1; i < n; ++i) { cin >> p; minP = min(minP, p); best = max(best, p - minP); }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), minP = sc.nextInt(), best = 0;
        for (int i = 1; i < n; i++) {
            int p = sc.nextInt(); minP = Math.min(minP, p); best = Math.max(best, p - minP);
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
prices = d[1:1 + d[0]]
min_p, best = prices[0], 0
for p in prices[1:]:
    min_p = min(min_p, p)
    best = max(best, p - min_p)
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_03_02", topicId = "sliding_window", topicOrder = 3, numberInTopic = 2, globalNumber = 21,
    title = "Longest Substring Without Repeating Characters", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Variable window + set/map",
    problemDescription = "Find the length of the longest substring of s that contains zero duplicate characters.",
    approach = "Expand right pointer; store each char's most recent index. When s[right] appeared at >= left, jump left = lastIdx[s[right]] + 1.",
    algorithmSteps = listOf(
      "Track lastSeen[char] = -1 and left = 0, best = 0.",
      "For right = 0..n-1: if lastSeen[c] >= left set left = lastSeen[c] + 1.",
      "Update lastSeen[c] = right and best = max(best, right - left + 1)."
    ),
    sampleInput = "pwwkew", expectedOutput = "3",
    explanation = "Substring 'wke' has length 3 with all distinct characters.",
    timeComplexity = "O(n)", spaceComplexity = "O(1) ASCII table",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    char s[500]; scanf("%499s", s); int last[256]; for(int i=0;i<256;i++) last[i]=-1;
    int l = 0, best = 0;
    for (int r = 0; s[r]; r++) {
        unsigned char c = s[r]; if (last[c] >= l) l = last[c] + 1;
        last[c] = r; if (r - l + 1 > best) best = r - l + 1;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <string>
#include <vector>
using namespace std;
int main() {
    string s; cin >> s; vector<int> last(256, -1); int l = 0, best = 0;
    for (int r = 0; r < (int)s.size(); ++r) {
        unsigned char c = s[r]; if (last[c] >= l) l = last[c] + 1;
        last[c] = r; best = max(best, r - l + 1);
    }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.next(); int[] last = new int[256]; Arrays.fill(last, -1);
        int l = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            char c = s.charAt(r); if (last[c] >= l) l = last[c] + 1;
            last[c] = r; best = Math.max(best, r - l + 1);
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s = sys.stdin.read().strip()
last, l, best = {}, 0, 0
for r, c in enumerate(s):
    if c in last and last[c] >= l: l = last[c] + 1
    last[c] = r; best = max(best, r - l + 1)
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_03_03", topicId = "sliding_window", topicOrder = 3, numberInTopic = 3, globalNumber = 22,
    title = "Longest Repeating Character Replacement", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Window size - max freq <= k",
    problemDescription = "Given uppercase string s and integer k, return length of longest substring where changing at most k chars makes all letters identical.",
    approach = "Track letter counts in window [l..r] and maxFreq. If (r - l + 1) - maxFreq > k, increment l and decrement count[s[l]].",
    algorithmSteps = listOf(
      "Initialize counts[26], left = 0, maxFreq = 0, best = 0.",
      "Expand right: counts[c]++, maxFreq = max(maxFreq, counts[c]).",
      "While (right - left + 1) - maxFreq > k: counts[s[left]]--, left++.",
      "Update best = max(best, right - left + 1)."
    ),
    sampleInput = "AABABBA 1", expectedOutput = "4",
    explanation = "Replace one B in 'AABA' or 'ABBA' to get 4 consecutive identical chars.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    char s[500]; int k; scanf("%499s %d", s, &k);
    int cnt[26] = {0}, l = 0, maxF = 0, best = 0;
    for (int r = 0; s[r]; r++) {
        int c = ++cnt[s[r] - 'A']; if (c > maxF) maxF = c;
        while ((r - l + 1) - maxF > k) cnt[s[l++] - 'A']--;
        if (r - l + 1 > best) best = r - l + 1;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <string>
using namespace std;
int main() {
    string s; int k; cin >> s >> k;
    int cnt[26] = {0}, l = 0, maxF = 0, best = 0;
    for (int r = 0; r < (int)s.size(); ++r) {
        maxF = max(maxF, ++cnt[s[r] - 'A']);
        while ((r - l + 1) - maxF > k) --cnt[s[l++] - 'A'];
        best = max(best, r - l + 1);
    }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.next(); int k = sc.nextInt();
        int[] cnt = new int[26]; int l = 0, maxF = 0, best = 0;
        for (int r = 0; r < s.length(); r++) {
            maxF = Math.max(maxF, ++cnt[s.charAt(r) - 'A']);
            while ((r - l + 1) - maxF > k) cnt[s.charAt(l++) - 'A']--;
            best = Math.max(best, r - l + 1);
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s, k_str = sys.stdin.read().split()[:2]
k = int(k_str); cnt = [0] * 26; l = max_f = best = 0
for r, ch in enumerate(s):
    idx = ord(ch) - 65; cnt[idx] += 1; max_f = max(max_f, cnt[idx])
    while (r - l + 1) - max_f > k:
        cnt[ord(s[l]) - 65] -= 1; l += 1
    best = max(best, r - l + 1)
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_03_04", topicId = "sliding_window", topicOrder = 3, numberInTopic = 4, globalNumber = 23,
    title = "Permutation in String", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Fixed window, compare counts",
    problemDescription = "Return true if s2 contains any permutation of s1 as a contiguous substring.",
    approach = "Maintain a fixed-size sliding window of length s1.length over s2, comparing the 26-letter frequency count vectors incrementally.",
    algorithmSteps = listOf(
      "If len(s1) > len(s2) return false.",
      "Count frequency c1[26] for s1 and initial window c2[26] over s2[0..len(s1)-1].",
      "Slide window by adding s2[r] and removing s2[r - len(s1)], checking equality."
    ),
    sampleInput = "ab eidbaooo", expectedOutput = "true",
    explanation = "Substring 'ba' at indices 3..4 matches frequency of 'ab'.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int same(int a[], int b[]){ for(int i=0;i<26;i++) if(a[i]!=b[i]) return 0; return 1; }
int main(void) {
    char s1[200], s2[500]; scanf("%s %s", s1, s2);
    int n1 = strlen(s1), n2 = strlen(s2);
    if (n1 > n2) { printf("false\n"); return 0; }
    int c1[26] = {0}, c2[26] = {0};
    for (int i = 0; i < n1; i++) { c1[s1[i]-'a']++; c2[s2[i]-'a']++; }
    if (same(c1, c2)) { printf("true\n"); return 0; }
    for (int i = n1; i < n2; i++) {
        c2[s2[i]-'a']++; c2[s2[i - n1]-'a']--;
        if (same(c1, c2)) { printf("true\n"); return 0; }
    }
    printf("false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <array>
#include <iostream>
#include <string>
using namespace std;
int main() {
    string s1, s2; cin >> s1 >> s2;
    if (s1.size() > s2.size()) { cout << "false\n"; return 0; }
    array<int, 26> c1{}, c2{};
    for (size_t i = 0; i < s1.size(); ++i) { c1[s1[i]-'a']++; c2[s2[i]-'a']++; }
    if (c1 == c2) { cout << "true\n"; return 0; }
    for (size_t i = s1.size(); i < s2.size(); ++i) {
        c2[s2[i]-'a']++; c2[s2[i - s1.size()]-'a']--;
        if (c1 == c2) { cout << "true\n"; return 0; }
    }
    cout << "false\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s1 = sc.next(), s2 = sc.next();
        if (s1.length() > s2.length()) { System.out.println("false"); return; }
        int[] c1 = new int[26], c2 = new int[26];
        for (int i = 0; i < s1.length(); i++) { c1[s1.charAt(i)-'a']++; c2[s2.charAt(i)-'a']++; }
        if (Arrays.equals(c1, c2)) { System.out.println("true"); return; }
        for (int i = s1.length(); i < s2.length(); i++) {
            c2[s2.charAt(i)-'a']++; c2[s2.charAt(i - s1.length())-'a']--;
            if (Arrays.equals(c1, c2)) { System.out.println("true"); return; }
        }
        System.out.println("false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s1, s2 = sys.stdin.read().split()[:2]
n1, n2 = len(s1), len(s2)
if n1 > n2: print("false"); sys.exit(0)
c1, c2 = [0]*26, [0]*26
for i in range(n1): c1[ord(s1[i])-97] += 1; c2[ord(s2[i])-97] += 1
ok = (c1 == c2)
for i in range(n1, n2):
    if ok: break
    c2[ord(s2[i])-97] += 1; c2[ord(s2[i-n1])-97] -= 1
    if c1 == c2: ok = True
print("true" if ok else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_03_05", topicId = "sliding_window", topicOrder = 3, numberInTopic = 5, globalNumber = 24,
    title = "Minimum Window Substring", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Expand then shrink, 'have/need' counters",
    problemDescription = "Find the shortest substring of s containing every character (including duplicates) of string t.",
    approach = "Track target frequencies `need`, distinct satisfied characters `have == required`. Expand right until `have == required`, then shrink left while valid to minimize window.",
    algorithmSteps = listOf(
      "Build need[c] counts from t; required = count of distinct chars.",
      "Expand r: update window[c]; if window[c] == need[c] increment have.",
      "While have == required: record shortest window, pop s[l++], decrement have if window[ch] < need[ch]."
    ),
    sampleInput = "ADOBECODEBANC ABC", expectedOutput = "BANC",
    explanation = "Expanding reaches covering windows, shrinking greedily from left isolates 'BANC'.",
    timeComplexity = "O(|s| + |t|)", spaceComplexity = "O(1) charset",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int main(void) {
    char s[500], t[200]; scanf("%s %s", s, t);
    int need[128] = {0}, win[128] = {0}, req = 0, have = 0;
    for (int i = 0; t[i]; i++) if (need[(int)t[i]]++ == 0) req++;
    int l = 0, bestL = 0, bestLen = 1e9, n = strlen(s);
    for (int r = 0; r < n; r++) {
        int c = s[r]; win[c]++;
        if (need[c] > 0 && win[c] == need[c]) have++;
        while (have == req) {
            if (r - l + 1 < bestLen) { bestLen = r - l + 1; bestL = l; }
            int lc = s[l++]; win[lc]--;
            if (need[lc] > 0 && win[lc] < need[lc]) have--;
        }
    }
    if (bestLen > n) printf("\n"); else printf("%.*s\n", bestLen, s + bestL);
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
using namespace std;
int main() {
    string s, t; cin >> s >> t;
    int need[128] = {0}, win[128] = {0}, req = 0, have = 0;
    for (char c : t) if (need[(int)c]++ == 0) req++;
    int l = 0, bestL = 0, bestLen = 1e9;
    for (int r = 0; r < (int)s.size(); ++r) {
        int c = s[r]; if (++win[c] == need[c] && need[c] > 0) have++;
        while (have == req) {
            if (r - l + 1 < bestLen) { bestLen = r - l + 1; bestL = l; }
            int lc = s[l++]; if (--win[lc] < need[lc] && need[lc] > 0) have--;
        }
    }
    cout << (bestLen > (int)s.size() ? "" : s.substr(bestL, bestLen)) << "\n";
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.next(), t = sc.next();
        int[] need = new int[128], win = new int[128]; int req = 0, have = 0;
        for (char c : t.toCharArray()) if (need[c]++ == 0) req++;
        int l = 0, bestL = 0, bestLen = Integer.MAX_VALUE;
        for (int r = 0; r < s.length(); r++) {
            char c = s.charAt(r);
            if (++win[c] == need[c] && need[c] > 0) have++;
            while (have == req) {
                if (r - l + 1 < bestLen) { bestLen = r - l + 1; bestL = l; }
                char lc = s.charAt(l++);
                if (--win[lc] < need[lc] && need[lc] > 0) have--;
            }
        }
        System.out.println(bestLen == Integer.MAX_VALUE ? "" : s.substring(bestL, bestL + bestLen));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import Counter
s, t = sys.stdin.read().split()[:2]
need = Counter(t); req = len(need); have = 0; win = {}
l = 0; best = (10**9, 0, 0)
for r, c in enumerate(s):
    win[c] = win.get(c, 0) + 1
    if c in need and win[c] == need[c]: have += 1
    while have == req:
        if r - l + 1 < best[0]: best = (r - l + 1, l, r)
        lc = s[l]; win[lc] -= 1
        if lc in need and win[lc] < need[lc]: have -= 1
        l += 1
print("" if best[0] == 10**9 else s[best[1]:best[2] + 1])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_03_06", topicId = "sliding_window", topicOrder = 3, numberInTopic = 6, globalNumber = 25,
    title = "Sliding Window Maximum", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Monotonic deque",
    problemDescription = "Given array nums and window width k, return the maximum element inside every window of length k as it slides left to right.",
    approach = "Maintain a deque of INDICES in decreasing value order: pop expired front index `dq.front <= i - k`, pop smaller tail indices `nums[dq.back] <= nums[i]`, push `i`, and record `nums[dq.front]`.",
    algorithmSteps = listOf(
      "Create empty deque dq storing indices.",
      "For i = 0..n-1: remove front if dq.front <= i - k.",
      "While dq not empty and nums[dq.back] <= nums[i], pop back.",
      "Push i; if i >= k - 1 emit nums[dq.front]."
    ),
    sampleInput = "8 3\n1 3 -1 -3 5 3 6 7", expectedOutput = "3 3 5 5 6 7",
    explanation = "Deque keeps decreasing candidates so the front always holds the max within [i-k+1..i] in O(n) total.",
    timeComplexity = "O(n)", spaceComplexity = "O(k)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, k, a[200], dq[200], f = 0, b = 0, first = 1;
    scanf("%d %d", &n, &k); for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    for (int i = 0; i < n; i++) {
        if (f < b && dq[f] <= i - k) f++;
        while (f < b && a[dq[b - 1]] <= a[i]) b--;
        dq[b++] = i;
        if (i >= k - 1) { printf("%s%d", first ? "" : " ", a[dq[f]]); first = 0; }
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <deque>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, k; cin >> n >> k; vector<int> a(n); for (int& x : a) cin >> x;
    deque<int> dq; bool first = true;
    for (int i = 0; i < n; ++i) {
        if (!dq.empty() && dq.front() <= i - k) dq.pop_front();
        while (!dq.empty() && a[dq.back()] <= a[i]) dq.pop_back();
        dq.push_back(i);
        if (i >= k - 1) { cout << (first ? "" : " ") << a[dq.front()]; first = false; }
    }
    cout << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), k = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        Deque<Integer> dq = new ArrayDeque<>(); StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (!dq.isEmpty() && dq.peekFirst() <= i - k) dq.pollFirst();
            while (!dq.isEmpty() && a[dq.peekLast()] <= a[i]) dq.pollLast();
            dq.offerLast(i);
            if (i >= k - 1) { if (sb.length() > 0) sb.append(' '); sb.append(a[dq.peekFirst()]); }
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
d = list(map(int, sys.stdin.read().split()))
n, k, a = d[0], d[1], d[2:2 + d[0]]
dq, ans = deque(), []
for i, x in enumerate(a):
    if dq and dq[0] <= i - k: dq.popleft()
    while dq and a[dq[-1]] <= x: dq.pop()
    dq.append(i)
    if i >= k - 1: ans.append(a[dq[0]])
print(*ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_03_07", topicId = "sliding_window", topicOrder = 3, numberInTopic = 7, globalNumber = 26,
    title = "Max Consecutive Ones III", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Window with at most k zeros",
    problemDescription = "Given binary array nums and integer k, return the maximum number of consecutive 1's if you can flip at most k 0's.",
    approach = "Expand right; count zeros in the window. While zeros > k, shrink left and decrement zeros when leaving a 0; update max window length.",
    algorithmSteps = listOf(
      "Set left = 0, zeros = 0, best = 0.",
      "For right = 0..n-1: if nums[right] == 0 zeros++.",
      "While zeros > k: if nums[left++] == 0 zeros--.",
      "Update best = max(best, right - left + 1)."
    ),
    sampleInput = "11 2\n1 1 1 0 0 0 1 1 1 1 0", expectedOutput = "6",
    explanation = "Flipping the two zeros at indices 4 and 5 creates [1,1,1,1,1,1] of length 6.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, k, a[200]; scanf("%d %d", &n, &k); for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    int l = 0, z = 0, best = 0;
    for (int r = 0; r < n; r++) {
        if (a[r] == 0) z++;
        while (z > k) if (a[l++] == 0) z--;
        if (r - l + 1 > best) best = r - l + 1;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, k; cin >> n >> k; vector<int> a(n); for (int& x : a) cin >> x;
    int l = 0, z = 0, best = 0;
    for (int r = 0; r < n; ++r) {
        if (a[r] == 0) ++z;
        while (z > k) if (a[l++] == 0) --z;
        best = max(best, r - l + 1);
    }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(), k = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int l = 0, z = 0, best = 0;
        for (int r = 0; r < n; r++) {
            if (a[r] == 0) z++;
            while (z > k) if (a[l++] == 0) z--;
            best = Math.max(best, r - l + 1);
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, k, a = d[0], d[1], d[2:2 + d[0]]
l = z = best = 0
for r, x in enumerate(a):
    if x == 0: z += 1
    while z > k:
        if a[l] == 0: z -= 1
        l += 1
    best = max(best, r - l + 1)
print(best)""".trimIndent()
    )
  ),

  // ==================== 4. Stack & Queue (8) ====================
  DsaInterviewQuestion(
    id = "q_04_01", topicId = "stack_queue", topicOrder = 4, numberInTopic = 1, globalNumber = 27,
    title = "Valid Parentheses", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Push opens, match closes",
    problemDescription = "Determine if an input string containing (), {}, [] has every bracket opened and closed in valid nested order.",
    approach = "Push opening brackets (or their expected closing pair) onto a stack; on each closing bracket verify the stack is non-empty and matches top.",
    algorithmSteps = listOf(
      "Create empty char stack.",
      "For each char c: if opening, push expected closer; else if empty or pop != c return false.",
      "Return stack.isEmpty()."
    ),
    sampleInput = "([]){}", expectedOutput = "true",
    explanation = "'(' then '[' pushed and matched by ']' then ')', followed by '{}'.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    char s[500], st[500]; scanf("%499s", s); int top = -1;
    for (int i = 0; s[i]; i++) {
        char c = s[i];
        if (c == '(') st[++top] = ')';
        else if (c == '[') st[++top] = ']';
        else if (c == '{') st[++top] = '}';
        else if (top < 0 || st[top--] != c) { printf("false\n"); return 0; }
    }
    printf(top == -1 ? "true\n" : "false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <stack>
#include <string>
using namespace std;
int main() {
    string s; cin >> s; stack<char> st;
    for (char c : s) {
        if (c == '(') st.push(')');
        else if (c == '[') st.push(']');
        else if (c == '{') st.push('}');
        else { if (st.empty() || st.top() != c) { cout << "false\n"; return 0; } st.pop(); }
    }
    cout << (st.empty() ? "true\n" : "false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in); String s = sc.next();
        Deque<Character> st = new ArrayDeque<>();
        for (char c : s.toCharArray()) {
            if (c == '(') st.push(')');
            else if (c == '[') st.push(']');
            else if (c == '{') st.push('}');
            else if (st.isEmpty() || st.pop() != c) { System.out.println("false"); return; }
        }
        System.out.println(st.isEmpty() ? "true" : "false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s = sys.stdin.read().strip()
pair = {'(': ')', '[': ']', '{': '}'}
st, ok = [], True
for c in s:
    if c in pair: st.append(pair[c])
    elif not st or st.pop() != c: ok = False; break
print("true" if ok and not st else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_04_02", topicId = "stack_queue", topicOrder = 4, numberInTopic = 2, globalNumber = 28,
    title = "Min Stack", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Store (value, current min)",
    problemDescription = "Design a stack supporting push, pop, top, and retrieving the minimum element in constant O(1) time.",
    approach = "Each pushed frame stores a pair (val, min(val, prevMin)) so popping automatically restores the historical minimum in O(1).",
    algorithmSteps = listOf(
      "Maintain stack of pairs (value, currentMin).",
      "On push(x): currentMin = empty ? x : min(x, stack.peek().currentMin).",
      "top() returns pair.value; getMin() returns pair.currentMin; pop() removes top pair."
    ),
    sampleInput = "5\nPUSH -2\nPUSH 0\nPUSH -3\nMIN\nPOP\nMIN", expectedOutput = "-3 -2",
    explanation = "Frames (-2,-2), (0,-2), (-3,-3) give MIN=-3, then after POP, MIN=-2.",
    timeComplexity = "O(1) per operation", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, v[100], mn[100], top = -1; char op[16]; int val;
    scanf("%d", &n);
    for (int i = 0; i < n; i++) {
        scanf("%s", op);
        if (op[0] == 'P' && op[1] == 'U') {
            scanf("%d", &val); int m = (top < 0 || val < mn[top]) ? val : mn[top];
            v[++top] = val; mn[top] = m;
        } else if (op[0] == 'P' && op[1] == 'O') { if (top >= 0) top--; }
        else if (op[0] == 'M') printf("%d ", mn[top]);
        else if (op[0] == 'T') printf("%d ", v[top]);
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <stack>
#include <string>
using namespace std;
int main() {
    int n, x; string op; cin >> n;
    stack<pair<int, int>> st; bool first = true;
    while (n--) {
        cin >> op;
        if (op == "PUSH") { cin >> x; st.push({x, st.empty() ? x : min(x, st.top().second)}); }
        else if (op == "POP") { if (!st.empty()) st.pop(); }
        else if (op == "MIN") { cout << (first ? "" : " ") << st.top().second; first = false; }
        else if (op == "TOP") { cout << (first ? "" : " ") << st.top().first; first = false; }
    }
    cout << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); Deque<int[]> st = new ArrayDeque<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            String op = sc.next();
            if (op.equals("PUSH")) {
                int x = sc.nextInt(); int m = st.isEmpty() ? x : Math.min(x, st.peek()[1]);
                st.push(new int[]{x, m});
            } else if (op.equals("POP") && !st.isEmpty()) st.pop();
            else if (op.equals("MIN")) { if (sb.length() > 0) sb.append(' '); sb.append(st.peek()[1]); }
            else if (op.equals("TOP")) { if (sb.length() > 0) sb.append(' '); sb.append(st.peek()[0]); }
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
lines = sys.stdin.read().strip().splitlines()
st, out = [], []
for line in lines[1:]:
    parts = line.split()
    if parts[0] == "PUSH":
        x = int(parts[1]); st.append((x, x if not st else min(x, st[-1][1])))
    elif parts[0] == "POP" and st: st.pop()
    elif parts[0] == "MIN": out.append(str(st[-1][1]))
    elif parts[0] == "TOP": out.append(str(st[-1][0]))
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_04_03", topicId = "stack_queue", topicOrder = 4, numberInTopic = 3, globalNumber = 29,
    title = "Evaluate Reverse Polish Notation", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Stack of operands",
    problemDescription = "Evaluate an arithmetic expression given in Reverse Polish Notation (postfix tokens +, -, *, / with truncation toward zero).",
    approach = "Push integer tokens onto a stack; on each operator pop right operand b then left operand a, compute a op b, and push the result back.",
    algorithmSteps = listOf(
      "Create empty integer stack.",
      "For each token: if number, push int(token).",
      "If operator, pop b then a, compute (a op b), push result.",
      "Pop and return final stack top."
    ),
    sampleInput = "5\n2 1 + 3 *", expectedOutput = "9",
    explanation = "(2 + 1) = 3 pushed, then 3 * 3 = 9.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int main(void) {
    int n, st[200], top = -1; char tok[32]; scanf("%d", &n);
    for (int i = 0; i < n; i++) {
        scanf("%s", tok);
        if ((tok[0]=='+'||tok[0]=='-'||tok[0]=='*'||tok[0]=='/') && tok[1]=='\0') {
            int b = st[top--], a = st[top--];
            st[++top] = tok[0]=='+' ? a+b : tok[0]=='-' ? a-b : tok[0]=='*' ? a*b : a/b;
        } else st[++top] = atoi(tok);
    }
    printf("%d\n", st[top]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <stack>
#include <string>
using namespace std;
int main() {
    int n; cin >> n; stack<int> st; string tok;
    while (n--) {
        cin >> tok;
        if (tok == "+" || tok == "-" || tok == "*" || tok == "/") {
            int b = st.top(); st.pop(); int a = st.top(); st.pop();
            st.push(tok == "+" ? a+b : tok == "-" ? a-b : tok == "*" ? a*b : a/b);
        } else st.push(stoi(tok));
    }
    cout << st.top() << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            String tok = sc.next();
            if ("+-*/".contains(tok)) {
                int b = st.pop(), a = st.pop();
                st.push(tok.equals("+") ? a+b : tok.equals("-") ? a-b : tok.equals("*") ? a*b : a/b);
            } else st.push(Integer.parseInt(tok));
        }
        System.out.println(st.pop());
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
toks = sys.stdin.read().split()[1:]
st = []
for tok in toks:
    if tok in "+-*/":
        b, a = st.pop(), st.pop()
        if tok == "+": st.append(a + b)
        elif tok == "-": st.append(a - b)
        elif tok == "*": st.append(a * b)
        else: st.append(int(a / b))
    else: st.append(int(tok))
print(st[0])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_04_04", topicId = "stack_queue", topicOrder = 4, numberInTopic = 4, globalNumber = 30,
    title = "Daily Temperatures", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Monotonic decreasing stack",
    problemDescription = "Given daily temperatures, return how many days you must wait for a warmer temperature at each index (0 if none).",
    approach = "Maintain a monotonic decreasing stack of day indices. When temp[i] > temp[st.peek()], pop index `prev` and record `ans[prev] = i - prev`.",
    algorithmSteps = listOf(
      "Create ans = [0]*n and empty stack of indices.",
      "For i = 0..n-1: while stack not empty and T[stack.top] < T[i]: prev = stack.pop(); ans[prev] = i - prev.",
      "Push i onto stack."
    ),
    sampleInput = "8\n73 74 75 71 69 72 76 73", expectedOutput = "1 1 4 2 1 1 0 0",
    explanation = "76 at day 6 resolves waiting cooler days 72 (1), 69 (2 -> resolved by 72), 71 (2), and 75 (4).",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, t[200], ans[200] = {0}, st[200], top = -1; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &t[i]);
    for (int i = 0; i < n; i++) {
        while (top >= 0 && t[st[top]] < t[i]) { int p = st[top--]; ans[p] = i - p; }
        st[++top] = i;
    }
    for (int i = 0; i < n; i++) printf("%d%s", ans[i], (i + 1 == n) ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <stack>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> t(n), ans(n, 0); for (int& x : t) cin >> x;
    stack<int> st;
    for (int i = 0; i < n; ++i) {
        while (!st.empty() && t[st.top()] < t[i]) { ans[st.top()] = i - st.top(); st.pop(); }
        st.push(i);
    }
    for (int i = 0; i < n; ++i) cout << ans[i] << (i + 1 == n ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] t = new int[n], ans = new int[n];
        for (int i = 0; i < n; i++) t[i] = sc.nextInt();
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && t[st.peek()] < t[i]) { int p = st.pop(); ans[p] = i - p; }
            st.push(i);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i > 0 ? " " : "").append(ans[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, t = d[0], d[1:1 + d[0]]
ans, st = [0] * n, []
for i, v in enumerate(t):
    while st and t[st[-1]] < v:
        p = st.pop(); ans[p] = i - p
    st.append(i)
print(*ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_04_05", topicId = "stack_queue", topicOrder = 4, numberInTopic = 5, globalNumber = 31,
    title = "Next Greater Element", difficulty = DsaNotesDifficulty.EASY_MEDIUM, keyIdeaPattern = "Monotonic stack",
    problemDescription = "For each element in array nums (or circular Next Greater Element II), find the first strictly greater number to its right (-1 if none).",
    approach = "Maintain a decreasing stack of waiting values/indices; whenever current element x > stack.peek(), map stack.pop() -> x.",
    algorithmSteps = listOf(
      "Initialize ans = [-1]*n and empty stack.",
      "For each index i: pop all waiting indices with a[idx] < a[i] and set ans[idx] = a[i].",
      "Push i onto stack."
    ),
    sampleInput = "5\n4 5 2 25 7", expectedOutput = "5 25 25 -1 -1",
    explanation = "5 is next greater for 4; 25 resolves both 5 and 2; 25 and 7 have no greater right neighbor.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, a[200], ans[200], st[200], top = -1; scanf("%d", &n);
    for (int i = 0; i < n; i++) { scanf("%d", &a[i]); ans[i] = -1; }
    for (int i = 0; i < n; i++) {
        while (top >= 0 && a[st[top]] < a[i]) ans[st[top--]] = a[i];
        st[++top] = i;
    }
    for (int i = 0; i < n; i++) printf("%d%s", ans[i], (i + 1 == n) ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <stack>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n), ans(n, -1); for (int& x : a) cin >> x;
    stack<int> st;
    for (int i = 0; i < n; ++i) {
        while (!st.empty() && a[st.top()] < a[i]) { ans[st.top()] = a[i]; st.pop(); }
        st.push(i);
    }
    for (int i = 0; i < n; ++i) cout << ans[i] << (i + 1 == n ? "\n" : " ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n], ans = new int[n]; Arrays.fill(ans, -1);
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && a[st.peek()] < a[i]) ans[st.pop()] = a[i];
            st.push(i);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(i > 0 ? " " : "").append(ans[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a = d[0], d[1:1 + d[0]]
ans, st = [-1] * n, []
for i, v in enumerate(a):
    while st and a[st[-1]] < v: ans[st.pop()] = v
    st.append(i)
print(*ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_04_06", topicId = "stack_queue", topicOrder = 4, numberInTopic = 6, globalNumber = 32,
    title = "Largest Rectangle in Histogram", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Monotonic increasing stack",
    problemDescription = "Given bar heights of width 1, compute the area of the largest rectangle inside the histogram.",
    approach = "Maintain a monotonic INCREASING stack of bar indices. When a shorter bar `h[i]` arrives (plus a sentinel 0 at index n), pop bar `mid`: left smaller boundary is new stack top (or -1), right smaller boundary is `i`, so width = `i - left - 1`.",
    algorithmSteps = listOf(
      "Loop i from 0 to n (treating h[n] = 0 as sentinel).",
      "While stack not empty and currH < h[stack.top]: pop hIdx, width = empty ? i : i - stack.top - 1, update maxArea.",
      "Push i."
    ),
    sampleInput = "6\n2 1 5 6 2 3", expectedOutput = "10",
    explanation = "Bars 5 and 6 at indices 2..3 form width 2 * height 5 = area 10.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, h[205], st[205], top = -1, best = 0; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &h[i]); h[n] = 0;
    for (int i = 0; i <= n; i++) {
        while (top >= 0 && h[st[top]] > h[i]) {
            int ht = h[st[top--]];
            int w = (top < 0) ? i : (i - st[top] - 1);
            if (ht * w > best) best = ht * w;
        }
        st[++top] = i;
    }
    printf("%d\n", best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <stack>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> h(n + 1, 0); for (int i = 0; i < n; ++i) cin >> h[i];
    stack<int> st; int best = 0;
    for (int i = 0; i <= n; ++i) {
        while (!st.empty() && h[st.top()] > h[i]) {
            int ht = h[st.top()]; st.pop();
            int w = st.empty() ? i : i - st.top() - 1;
            best = max(best, ht * w);
        }
        st.push(i);
    }
    cout << best << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] h = new int[n + 1];
        for (int i = 0; i < n; i++) h[i] = sc.nextInt();
        Deque<Integer> st = new ArrayDeque<>(); int best = 0;
        for (int i = 0; i <= n; i++) {
            while (!st.isEmpty() && h[st.peek()] > h[i]) {
                int ht = h[st.pop()], w = st.isEmpty() ? i : i - st.peek() - 1;
                best = Math.max(best, ht * w);
            }
            st.push(i);
        }
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
h = d[1:1 + d[0]] + [0]
st, best = [], 0
for i, cur in enumerate(h):
    while st and h[st[-1]] > cur:
        ht = h[st.pop()]
        w = i if not st else i - st[-1] - 1
        best = max(best, ht * w)
    st.append(i)
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_04_07", topicId = "stack_queue", topicOrder = 4, numberInTopic = 7, globalNumber = 33,
    title = "Implement Queue using Stacks", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Two stacks",
    problemDescription = "Implement FIFO Queue operations (push, pop, peek) using only two LIFO stacks with amortized O(1) operations.",
    approach = "Push incoming elements into `inStack`. When popping or peeking, if `outStack` is empty, pour all elements from `inStack` into `outStack` (reversing order once per element).",
    algorithmSteps = listOf(
      "enqueue(x): push x onto inStack.",
      "transferIfNeeded(): if outStack is empty, pop every element from inStack and push onto outStack.",
      "dequeue()/peek(): call transferIfNeeded(), then pop()/top() outStack."
    ),
    sampleInput = "5\nENQ 10\nENQ 20\nPEEK\nDEQ\nDEQ", expectedOutput = "10 10 20",
    explanation = "Transferring [10,20] turns outStack into [20,10] (10 on top), preserving exact FIFO order.",
    timeComplexity = "Amortized O(1) per op", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, in[100], out[100], it = -1, ot = -1, x; char op[16]; scanf("%d", &n);
    while (n--) {
        scanf("%s", op);
        if (op[0] == 'E') { scanf("%d", &x); in[++it] = x; }
        else {
            if (ot < 0) while (it >= 0) out[++ot] = in[it--];
            printf("%d ", op[0] == 'P' ? out[ot] : out[ot--]);
        }
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <stack>
#include <string>
using namespace std;
int main() {
    int n, x; string op; cin >> n; stack<int> in, out; bool first = true;
    while (n--) {
        cin >> op;
        if (op == "ENQ") { cin >> x; in.push(x); }
        else {
            if (out.empty()) while (!in.empty()) { out.push(in.top()); in.pop(); }
            cout << (first ? "" : " ") << out.top(); first = false;
            if (op == "DEQ") out.pop();
        }
    }
    cout << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); Deque<Integer> in = new ArrayDeque<>(), out = new ArrayDeque<>();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            String op = sc.next();
            if (op.equals("ENQ")) in.push(sc.nextInt());
            else {
                if (out.isEmpty()) while (!in.isEmpty()) out.push(in.pop());
                if (sb.length() > 0) sb.append(' ');
                sb.append(op.equals("PEEK") ? out.peek() : out.pop());
            }
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
lines = sys.stdin.read().strip().splitlines()
in_s, out_s, res = [], [], []
for line in lines[1:]:
    p = line.split()
    if p[0] == "ENQ": in_s.append(p[1])
    else:
        if not out_s:
            while in_s: out_s.append(in_s.pop())
        res.append(out_s[-1] if p[0] == "PEEK" else out_s.pop())
print(" ".join(res))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_04_08", topicId = "stack_queue", topicOrder = 4, numberInTopic = 8, globalNumber = 34,
    title = "Generate Parentheses", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Backtracking with open/close counts",
    problemDescription = "Given n pairs of parentheses, generate all well-formed balanced parentheses combinations.",
    approach = "Track open and close counts along a recursive char path (implicit call stack). You can add '(' if open < n, and ')' only if close < open.",
    algorithmSteps = listOf(
      "If open == n and close == n, emit built string.",
      "If open < n append '(' and recurse (open + 1, close).",
      "If close < open append ')' and recurse (open, close + 1)."
    ),
    sampleInput = "3", expectedOutput = "((())) (()()) (())() ()(()) ()()",
    explanation = "Validates balance at every prefix by enforcing close <= open <= n.",
    timeComplexity = "O(4^n / sqrt(n)) Catalan", spaceComplexity = "O(n) stack depth",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
char buf[30]; int n, first = 1;
void gen(int open, int close, int idx) {
    if (open == n && close == n) { buf[idx] = '\0'; printf("%s%s", first ? "" : " ", buf); first = 0; return; }
    if (open < n) { buf[idx] = '('; gen(open + 1, close, idx + 1); }
    if (close < open) { buf[idx] = ')'; gen(open, close + 1, idx + 1); }
}
int main(void) { scanf("%d", &n); gen(0, 0, 0); printf("\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
using namespace std;
void gen(int n, int o, int c, string& cur, bool& first) {
    if (o == n && c == n) { cout << (first ? "" : " ") << cur; first = false; return; }
    if (o < n) { cur.push_back('('); gen(n, o + 1, c, cur, first); cur.pop_back(); }
    if (c < o) { cur.push_back(')'); gen(n, o, c + 1, cur, first); cur.pop_back(); }
}
int main() { int n; cin >> n; string cur; bool first = true; gen(n, 0, 0, cur, first); cout << "\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void gen(int n, int o, int c, StringBuilder cur, List<String> out) {
        if (o == n && c == n) { out.add(cur.toString()); return; }
        if (o < n) { cur.append('('); gen(n, o + 1, c, cur, out); cur.deleteCharAt(cur.length() - 1); }
        if (c < o) { cur.append(')'); gen(n, o, c + 1, cur, out); cur.deleteCharAt(cur.length() - 1); }
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in); int n = sc.nextInt();
        List<String> out = new ArrayList<>(); gen(n, 0, 0, new StringBuilder(), out);
        System.out.println(String.join(" ", out));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
n = int(sys.stdin.read().strip())
res = []
def gen(o, c, path):
    if o == n and c == n: res.append(path); return
    if o < n: gen(o + 1, c, path + "(")
    if c < o: gen(o, c + 1, path + ")")
gen(0, 0, "")
print(" ".join(res))""".trimIndent()
    )
  ),

  // ==================== 5. Binary Search (8) ====================
  DsaInterviewQuestion(
    id = "q_05_01", topicId = "binary_search", topicOrder = 5, numberInTopic = 1, globalNumber = 35,
    title = "Binary Search", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Classic template",
    problemDescription = "Given a sorted integer array nums and target, return the 0-based index of target or -1 if absent.",
    approach = "Maintain lo = 0, hi = n - 1. Compute mid = lo + (hi - lo) / 2 and halve the remaining range each step.",
    algorithmSteps = listOf(
      "lo = 0, hi = n - 1.",
      "While lo <= hi: mid = lo + (hi - lo) / 2.",
      "If nums[mid] == target return mid; if < target lo = mid + 1 else hi = mid - 1.",
      "Return -1."
    ),
    sampleInput = "6\n-1 0 3 5 9 12\n9", expectedOutput = "4",
    explanation = "Checks mid=2(3), lo=3, mid=4(9) -> returns 4 in 2 steps.",
    timeComplexity = "O(log n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, t, a[200]; scanf("%d", &n); for(int i=0;i<n;i++) scanf("%d",&a[i]); scanf("%d",&t);
    int l = 0, r = n - 1;
    while (l <= r) { int m = l + (r - l) / 2; if (a[m] == t) { printf("%d\n", m); return 0; } if (a[m] < t) l = m + 1; else r = m - 1; }
    printf("-1\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, t; cin >> n; vector<int> a(n); for(int& x:a) cin >> x; cin >> t;
    int l = 0, r = n - 1;
    while (l <= r) { int m = l + (r - l) / 2; if (a[m] == t) { cout << m << "\n"; return 0; } if (a[m] < t) l = m + 1; else r = m - 1; }
    cout << "-1\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n]; for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int t = sc.nextInt(), l = 0, r = n - 1;
        while (l <= r) { int m = l + (r - l) / 2; if (a[m] == t) { System.out.println(m); return; } if (a[m] < t) l = m + 1; else r = m - 1; }
        System.out.println(-1);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a, t = d[0], d[1:1 + d[0]], d[1 + d[0]]
l, r, ans = 0, n - 1, -1
while l <= r:
    m = l + (r - l) // 2
    if a[m] == t: ans = m; break
    if a[m] < t: l = m + 1
    else: r = m - 1
print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_05_02", topicId = "binary_search", topicOrder = 5, numberInTopic = 2, globalNumber = 36,
    title = "Search in Rotated Sorted Array", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Find which half is sorted",
    problemDescription = "Search for target in a distinct sorted array rotated at an unknown pivot in O(log n) time.",
    approach = "At mid, either [lo..mid] is sorted (`a[lo] <= a[mid]`) or [mid..hi] is sorted. Test whether target lies inside the sorted half to decide which side to keep.",
    algorithmSteps = listOf(
      "While lo <= hi: compute mid.",
      "If a[mid] == target return mid.",
      "If a[lo] <= a[mid]: left half sorted -> keep left if a[lo] <= target < a[mid], else go right.",
      "Else right half sorted -> keep right if a[mid] < target <= a[hi], else go left."
    ),
    sampleInput = "7\n4 5 6 7 0 1 2\n0", expectedOutput = "4",
    explanation = "Left half [4,5,6,7] is sorted; 0 is outside [4,7], so search continues right and lands on 0 at index 4.",
    timeComplexity = "O(log n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, t, a[200]; scanf("%d", &n); for(int i=0;i<n;i++) scanf("%d",&a[i]); scanf("%d",&t);
    int l = 0, r = n - 1;
    while (l <= r) {
        int m = l + (r - l) / 2; if (a[m] == t) { printf("%d\n", m); return 0; }
        if (a[l] <= a[m]) { if (t >= a[l] && t < a[m]) r = m - 1; else l = m + 1; }
        else { if (t > a[m] && t <= a[r]) l = m + 1; else r = m - 1; }
    }
    printf("-1\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, t; cin >> n; vector<int> a(n); for(int& x:a) cin >> x; cin >> t;
    int l = 0, r = n - 1;
    while (l <= r) {
        int m = l + (r - l) / 2; if (a[m] == t) { cout << m << "\n"; return 0; }
        if (a[l] <= a[m]) { if (t >= a[l] && t < a[m]) r = m - 1; else l = m + 1; }
        else { if (t > a[m] && t <= a[r]) l = m + 1; else r = m - 1; }
    }
    cout << "-1\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n]; for(int i=0;i<n;i++) a[i]=sc.nextInt();
        int t = sc.nextInt(), l = 0, r = n - 1;
        while (l <= r) {
            int m = l + (r - l) / 2; if (a[m] == t) { System.out.println(m); return; }
            if (a[l] <= a[m]) { if (t >= a[l] && t < a[m]) r = m - 1; else l = m + 1; }
            else { if (t > a[m] && t <= a[r]) l = m + 1; else r = m - 1; }
        }
        System.out.println(-1);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a, t = d[0], d[1:1 + d[0]], d[1 + d[0]]
l, r, ans = 0, n - 1, -1
while l <= r:
    m = l + (r - l) // 2
    if a[m] == t: ans = m; break
    if a[l] <= a[m]:
        if a[l] <= t < a[m]: r = m - 1
        else: l = m + 1
    else:
        if a[m] < t <= a[r]: l = m + 1
        else: r = m - 1
print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_05_03", topicId = "binary_search", topicOrder = 5, numberInTopic = 3, globalNumber = 37,
    title = "Find Minimum in Rotated Sorted Array", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Compare mid with right",
    problemDescription = "Find the minimum value in a distinct rotated sorted array in O(log n) time.",
    approach = "Compare a[mid] against a[hi]: if a[mid] > a[hi], the rotation cliff and minimum sit strictly in [mid+1..hi]; otherwise minimum sits in [lo..mid].",
    algorithmSteps = listOf(
      "Set lo = 0, hi = n - 1.",
      "While lo < hi: mid = lo + (hi - lo) / 2.",
      "If a[mid] > a[hi] set lo = mid + 1, else set hi = mid.",
      "Return a[lo]."
    ),
    sampleInput = "5\n3 4 5 1 2", expectedOutput = "1",
    explanation = "5 > 2 pushes lo right to index 3 (value 1), converging lo == hi on 1.",
    timeComplexity = "O(log n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, a[200]; scanf("%d", &n); for(int i=0;i<n;i++) scanf("%d",&a[i]);
    int l = 0, r = n - 1;
    while (l < r) { int m = l + (r - l) / 2; if (a[m] > a[r]) l = m + 1; else r = m; }
    printf("%d\n", a[l]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n); for(int& x:a) cin >> x;
    int l = 0, r = n - 1;
    while (l < r) { int m = l + (r - l) / 2; if (a[m] > a[r]) l = m + 1; else r = m; }
    cout << a[l] << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n]; for(int i=0;i<n;i++) a[i]=sc.nextInt();
        int l = 0, r = n - 1;
        while (l < r) { int m = l + (r - l) / 2; if (a[m] > a[r]) l = m + 1; else r = m; }
        System.out.println(a[l]);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a = d[0], d[1:1 + d[0]]
l, r = 0, n - 1
while l < r:
    m = l + (r - l) // 2
    if a[m] > a[r]: l = m + 1
    else: r = m
print(a[l])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_05_04", topicId = "binary_search", topicOrder = 5, numberInTopic = 4, globalNumber = 38,
    title = "Search a 2D Matrix", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Treat as 1D array",
    problemDescription = "Search target in an m x n matrix where rows are sorted left-to-right and the first element of each row exceeds the previous row's last element.",
    approach = "Treat the matrix as a virtual sorted 1D array of length m * n, mapping mid -> matrix[mid / n][mid % n].",
    algorithmSteps = listOf(
      "Set lo = 0, hi = m * n - 1.",
      "While lo <= hi: mid = lo + (hi - lo) / 2, val = matrix[mid / n][mid % n].",
      "Return true if val == target, else adjust lo/hi."
    ),
    sampleInput = "3 4 3\n1 3 5 7\n10 11 16 20\n23 30 34 60", expectedOutput = "true",
    explanation = "Index 1 maps to row 0 col 1 -> value 3 == target.",
    timeComplexity = "O(log(m * n))", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int m, n, t, mat[400]; scanf("%d %d %d", &m, &n, &t);
    for (int i = 0; i < m * n; i++) scanf("%d", &mat[i]);
    int l = 0, r = m * n - 1;
    while (l <= r) { int mid = l + (r - l) / 2; if (mat[mid] == t) { printf("true\n"); return 0; } if (mat[mid] < t) l = mid + 1; else r = mid - 1; }
    printf("false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int m, n, t; cin >> m >> n >> t; vector<vector<int>> mat(m, vector<int>(n));
    for (int r = 0; r < m; ++r) for (int c = 0; c < n; ++c) cin >> mat[r][c];
    int l = 0, r = m * n - 1;
    while (l <= r) {
        int mid = l + (r - l) / 2, v = mat[mid / n][mid % n];
        if (v == t) { cout << "true\n"; return 0; }
        if (v < t) l = mid + 1; else r = mid - 1;
    }
    cout << "false\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int m = sc.nextInt(), n = sc.nextInt(), t = sc.nextInt();
        int[][] mat = new int[m][n];
        for (int r = 0; r < m; r++) for (int c = 0; c < n; c++) mat[r][c] = sc.nextInt();
        int l = 0, r = m * n - 1;
        while (l <= r) {
            int mid = l + (r - l) / 2, v = mat[mid / n][mid % n];
            if (v == t) { System.out.println("true"); return; }
            if (v < t) l = mid + 1; else r = mid - 1;
        }
        System.out.println("false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
m, n, t = d[0], d[1], d[2]
mat = d[3:3 + m * n]
l, r, found = 0, m * n - 1, False
while l <= r:
    mid = l + (r - l) // 2
    if mat[mid] == t: found = True; break
    if mat[mid] < t: l = mid + 1
    else: r = mid - 1
print("true" if found else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_05_05", topicId = "binary_search", topicOrder = 5, numberInTopic = 5, globalNumber = 39,
    title = "Koko Eating Bananas", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Binary search on answer",
    problemDescription = "Given banana piles and h hours, find the minimum integer eating speed k (bananas/hour) to finish all piles within h hours.",
    approach = "Binary search over possible speeds k in [1, max(piles)]. For speed mid, total hours = sum(ceil(p / mid)). Decrease hi if hours <= h.",
    algorithmSteps = listOf(
      "Set lo = 1, hi = max(piles).",
      "While lo < hi: mid = lo + (hi - lo) / 2.",
      "Compute hours = sum((p + mid - 1) / mid); if hours <= h hi = mid else lo = mid + 1.",
      "Return lo."
    ),
    sampleInput = "4 8\n3 6 7 11", expectedOutput = "4",
    explanation = "At speed 4: 1+2+2+3 = 8 hours <= 8; speed 3 takes 10 > 8.",
    timeComplexity = "O(n log(maxPile))", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n; long long h; int p[200], mx = 1; scanf("%d %lld", &n, &h);
    for (int i = 0; i < n; i++) { scanf("%d", &p[i]); if (p[i] > mx) mx = p[i]; }
    int l = 1, r = mx;
    while (l < r) {
        int m = l + (r - l) / 2; long long hrs = 0;
        for (int i = 0; i < n; i++) hrs += (p[i] + m - 1) / m;
        if (hrs <= h) r = m; else l = m + 1;
    }
    printf("%d\n", l); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; long long h; cin >> n >> h; vector<int> p(n); int mx = 1;
    for (int& x : p) { cin >> x; mx = max(mx, x); }
    int l = 1, r = mx;
    while (l < r) {
        int m = l + (r - l) / 2; long long hrs = 0;
        for (int x : p) hrs += (x + m - 1) / m;
        if (hrs <= h) r = m; else l = m + 1;
    }
    cout << l << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); long h = sc.nextLong(); int[] p = new int[n]; int mx = 1;
        for (int i = 0; i < n; i++) { p[i] = sc.nextInt(); mx = Math.max(mx, p[i]); }
        int l = 1, r = mx;
        while (l < r) {
            int m = l + (r - l) / 2; long hrs = 0;
            for (int x : p) hrs += (x + m - 1) / m;
            if (hrs <= h) r = m; else l = m + 1;
        }
        System.out.println(l);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, h, p = d[0], d[1], d[2:2 + d[0]]
l, r = 1, max(p)
while l < r:
    m = (l + r) // 2
    if sum((x + m - 1) // m for x in p) <= h: r = m
    else: l = m + 1
print(l)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_05_06", topicId = "binary_search", topicOrder = 5, numberInTopic = 6, globalNumber = 40,
    title = "First & Last Position of Element", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Two lower-bound searches",
    problemDescription = "Find the starting and ending index of target in a sorted array containing duplicates ([-1, -1] if absent).",
    approach = "Run lowerBound(target) for the start index; if missing return [-1, -1]. Otherwise run lowerBound(target + 1) - 1 for the inclusive end index.",
    algorithmSteps = listOf(
      "Define lowerBound(x): smallest index with a[idx] >= x.",
      "first = lowerBound(target).",
      "If first == n or a[first] != target return -1 -1.",
      "last = lowerBound(target + 1) - 1; return [first, last]."
    ),
    sampleInput = "6\n5 7 7 8 8 10\n8", expectedOutput = "3 4",
    explanation = "lowerBound(8) gives index 3; lowerBound(9) gives 5, so 5 - 1 = 4.",
    timeComplexity = "O(log n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int lb(int a[], int n, int t) {
    int l = 0, r = n;
    while (l < r) { int m = l + (r - l) / 2; if (a[m] >= t) r = m; else l = m + 1; }
    return l;
}
int main(void) {
    int n, t, a[200]; scanf("%d", &n); for(int i=0;i<n;i++) scanf("%d",&a[i]); scanf("%d",&t);
    int f = lb(a, n, t);
    if (f == n || a[f] != t) printf("-1 -1\n"); else printf("%d %d\n", f, lb(a, n, t + 1) - 1);
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, t; cin >> n; vector<int> a(n); for(int& x:a) cin >> x; cin >> t;
    int f = lower_bound(a.begin(), a.end(), t) - a.begin();
    if (f == n || a[f] != t) cout << "-1 -1\n";
    else cout << f << " " << (lower_bound(a.begin(), a.end(), t + 1) - a.begin() - 1) << "\n";
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int lb(int[] a, int t) {
        int l = 0, r = a.length;
        while (l < r) { int m = l + (r - l) / 2; if (a[m] >= t) r = m; else l = m + 1; }
        return l;
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n]; for(int i=0;i<n;i++) a[i]=sc.nextInt();
        int t = sc.nextInt(), f = lb(a, t);
        System.out.println((f == n || a[f] != t) ? "-1 -1" : (f + " " + (lb(a, t + 1) - 1)));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import bisect, sys
d = list(map(int, sys.stdin.read().split()))
n, a, t = d[0], d[1:1 + d[0]], d[1 + d[0]]
f = bisect.bisect_left(a, t)
if f == n or a[f] != t: print("-1 -1")
else: print(f, bisect.bisect_right(a, t) - 1)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_05_07", topicId = "binary_search", topicOrder = 5, numberInTopic = 7, globalNumber = 41,
    title = "Median of Two Sorted Arrays", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Partition search on smaller array",
    problemDescription = "Find the median of two sorted arrays of sizes m and n in O(log(min(m, n))) time.",
    approach = "Binary search cut `i` on the smaller array A; cut `j = (m + n + 1) / 2 - i` follows automatically on B. Valid partition satisfies Aleft <= Bright and Bleft <= Aright.",
    algorithmSteps = listOf(
      "Ensure A is smaller array; binary search i in [0, m].",
      "Compute j = (m + n + 1) / 2 - i and boundary values +/-INF.",
      "If Al <= Br and Bl <= Ar compute median from max(Al,Bl) and min(Ar,Br).",
      "Else adjust lo/hi based on Al > Br."
    ),
    sampleInput = "2 1\n1 3\n2", expectedOutput = "2.0",
    explanation = "Merged sorted sequence [1, 2, 3] has exact median 2.0 found via partition search.",
    timeComplexity = "O(log(min(m, n)))", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <limits.h>
#include <stdio.h>
int max2(int a,int b){return a>b?a:b;} int min2(int a,int b){return a<b?a:b;}
int main(void) {
    int m, n, A[100], B[100]; scanf("%d %d", &m, &n);
    for(int i=0;i<m;i++) scanf("%d",&A[i]); for(int i=0;i<n;i++) scanf("%d",&B[i]);
    if (m > n) { int tmp[100]; for(int i=0;i<m;i++) tmp[i]=A[i]; for(int i=0;i<n;i++) A[i]=B[i]; for(int i=0;i<m;i++) B[i]=tmp[i]; int t=m; m=n; n=t; }
    int l = 0, r = m, half = (m + n + 1) / 2;
    while (l <= r) {
        int i = l + (r - l) / 2, j = half - i;
        int Al = i>0?A[i-1]:INT_MIN, Ar = i<m?A[i]:INT_MAX;
        int Bl = j>0?B[j-1]:INT_MIN, Br = j<n?B[j]:INT_MAX;
        if (Al <= Br && Bl <= Ar) {
            double ans = ((m + n) % 2) ? max2(Al, Bl) : (max2(Al, Bl) + min2(Ar, Br)) / 2.0;
            printf("%.1f\n", ans); return 0;
        } else if (Al > Br) r = i - 1; else l = i + 1;
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <climits>
#include <iomanip>
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int m, n; cin >> m >> n; vector<int> A(m), B(n);
    for(int& x:A) cin>>x; for(int& x:B) cin>>x;
    if (m > n) { swap(A, B); swap(m, n); }
    int l = 0, r = m, half = (m + n + 1) / 2;
    while (l <= r) {
        int i = (l + r) / 2, j = half - i;
        int Al = i>0?A[i-1]:INT_MIN, Ar = i<m?A[i]:INT_MAX;
        int Bl = j>0?B[j-1]:INT_MIN, Br = j<n?B[j]:INT_MAX;
        if (Al <= Br && Bl <= Ar) {
            double med = ((m + n) % 2) ? max(Al, Bl) : (max(Al, Bl) + min(Ar, Br)) / 2.0;
            cout << fixed << setprecision(1) << med << "\n"; return 0;
        } else if (Al > Br) r = i - 1; else l = i + 1;
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int m = sc.nextInt(), n = sc.nextInt();
        int[] A = new int[m], B = new int[n];
        for(int i=0;i<m;i++) A[i]=sc.nextInt(); for(int i=0;i<n;i++) B[i]=sc.nextInt();
        if (m > n) { int[] t=A; A=B; B=t; int tm=m; m=n; n=tm; }
        int l = 0, r = m, half = (m + n + 1) / 2;
        while (l <= r) {
            int i = (l + r) / 2, j = half - i;
            int Al = i>0?A[i-1]:Integer.MIN_VALUE, Ar = i<m?A[i]:Integer.MAX_VALUE;
            int Bl = j>0?B[j-1]:Integer.MIN_VALUE, Br = j<n?B[j]:Integer.MAX_VALUE;
            if (Al <= Br && Bl <= Ar) {
                double med = ((m + n) % 2 == 1) ? Math.max(Al, Bl) : (Math.max(Al, Bl) + Math.min(Ar, Br)) / 2.0;
                System.out.printf(Locale.US, "%.1f%n", med); return;
            } else if (Al > Br) r = i - 1; else l = i + 1;
        }
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
m, n = d[0], d[1]
A, B = d[2:2 + m], d[2 + m:2 + m + n]
if m > n: A, B, m, n = B, A, n, m
l, r, half = 0, m, (m + n + 1) // 2
INF = 10**18
while l <= r:
    i = (l + r) // 2; j = half - i
    Al = A[i - 1] if i > 0 else -INF; Ar = A[i] if i < m else INF
    Bl = B[j - 1] if j > 0 else -INF; Br = B[j] if j < n else INF
    if Al <= Br and Bl <= Ar:
        med = float(max(Al, Bl)) if (m + n) % 2 else (max(Al, Bl) + min(Ar, Br)) / 2.0
        print(f"{med:.1f}"); break
    elif Al > Br: r = i - 1
    else: l = i + 1""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_05_08", topicId = "binary_search", topicOrder = 5, numberInTopic = 8, globalNumber = 42,
    title = "Find Peak Element", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Move toward the bigger neighbour",
    problemDescription = "Find any peak index i where nums[i] > nums[i - 1] and nums[i] > nums[i + 1] (outside edges are -infinity) in O(log n).",
    approach = "If nums[mid] < nums[mid + 1], an uphill slope leads to a peak on the right (`lo = mid + 1`); otherwise a peak lies on the left including mid (`hi = mid`).",
    algorithmSteps = listOf(
      "Set lo = 0, hi = n - 1.",
      "While lo < hi: mid = lo + (hi - lo) / 2.",
      "If nums[mid] < nums[mid + 1] lo = mid + 1, else hi = mid.",
      "Return lo."
    ),
    sampleInput = "4\n1 2 3 1", expectedOutput = "2",
    explanation = "Value 3 at index 2 is strictly greater than neighbors 2 and 1.",
    timeComplexity = "O(log n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void) {
    int n, a[200]; scanf("%d", &n); for(int i=0;i<n;i++) scanf("%d",&a[i]);
    int l = 0, r = n - 1;
    while (l < r) { int m = l + (r - l) / 2; if (a[m] < a[m + 1]) l = m + 1; else r = m; }
    printf("%d\n", l); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n); for(int& x:a) cin>>x;
    int l = 0, r = n - 1;
    while (l < r) { int m = l + (r - l) / 2; if (a[m] < a[m + 1]) l = m + 1; else r = m; }
    cout << l << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n]; for(int i=0;i<n;i++) a[i]=sc.nextInt();
        int l = 0, r = n - 1;
        while (l < r) { int m = l + (r - l) / 2; if (a[m] < a[m + 1]) l = m + 1; else r = m; }
        System.out.println(l);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d = list(map(int, sys.stdin.read().split()))
n, a = d[0], d[1:1 + d[0]]
l, r = 0, n - 1
while l < r:
    m = (l + r) // 2
    if a[m] < a[m + 1]: l = m + 1
    else: r = m
print(l)""".trimIndent()
    )
  )
)
