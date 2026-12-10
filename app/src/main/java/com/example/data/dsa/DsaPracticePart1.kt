package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaDifficulty
import com.example.model.DsaPracticeCategory
import com.example.model.DsaPracticeProblem
import com.example.model.DsaTestCase

object DsaPracticePart1 {

  private fun starterTemplate(title: String, hint: String): Map<CompilerLanguage, String> = mapOf(
    CompilerLanguage.C to """#include <stdio.h>
// $title
int main() {
    // $hint
    return 0;
}""",
    CompilerLanguage.CPP to """#include <iostream>
using namespace std;
// $title
int main() {
    // $hint
    return 0;
}""",
    CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    // $title
    public static void main(String[] args) {
        // $hint
    }
}""",
    CompilerLanguage.PYTHON to """# $title
import sys
# $hint
"""
  )

  val problems: List<DsaPracticeProblem> = listOf(
    // ================= ARRAYS (5) =================
    DsaPracticeProblem(
      id = "dsa_p1",
      number = 1,
      title = "Find largest element",
      category = DsaPracticeCategory.ARRAYS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read an integer N followed by N space-separated integers, then print the largest element.",
      sampleInput = "5\n12 45 7 89 23",
      expectedOutput = "89",
      testCases = listOf(
        DsaTestCase("Sample 1", "5\n12 45 7 89 23", "89"),
        DsaTestCase("Negative values", "4\n-10 -3 -25 -8", "-3")
      ),
      starterCodeByLanguage = starterTemplate("Find largest element", "Read n and array, track maxVal"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, x, mx;
    if (scanf("%d", &n) != 1 || n <= 0) return 0;
    scanf("%d", &mx);
    for (int i = 1; i < n; i++) { scanf("%d", &x); if (x > mx) mx = x; }
    printf("%d\n", mx);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
int main() {
    int n, x, mx;
    if (!(cin >> n) || n <= 0) return 0;
    cin >> mx;
    for (int i = 1; i < n; i++) { cin >> x; if (x > mx) mx = x; }
    cout << mx << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        int mx = sc.nextInt();
        for (int i = 1; i < n; i++) mx = Math.max(mx, sc.nextInt());
        System.out.println(mx);
    }
}""",
        CompilerLanguage.PYTHON to """data = list(map(int, input().split()))
n = data[0]
arr = data[1:] if len(data) > 1 else list(map(int, input().split()))
print(max(arr[:n]))"""
      ),
      explanation = "Initialize `max` to the first element (never 0, so negative numbers work too!) and scan once updating whenever a bigger element is seen in O(N) time and O(1) space."
    ),

    DsaPracticeProblem(
      id = "dsa_p2",
      number = 2,
      title = "Find second largest element",
      category = DsaPracticeCategory.ARRAYS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Given N and N integers, find and print the second largest distinct value in a single linear pass.",
      sampleInput = "6\n12 35 1 10 34 1",
      expectedOutput = "34",
      testCases = listOf(
        DsaTestCase("Sample 1", "6\n12 35 1 10 34 1", "34"),
        DsaTestCase("With duplicate max", "5\n99 99 40 20 85", "85")
      ),
      starterCodeByLanguage = starterTemplate("Find second largest element", "Maintain first and second largest distinct values"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <limits.h>
int main() {
    int n, x, first = INT_MIN, second = INT_MIN;
    scanf("%d", &n);
    for (int i = 0; i < n; i++) {
        scanf("%d", &x);
        if (x > first) { second = first; first = x; }
        else if (x > second && x < first) { second = x; }
    }
    printf("%d\n", second);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <climits>
using namespace std;
int main() {
    int n, x, first = INT_MIN, second = INT_MIN;
    cin >> n;
    for (int i = 0; i < n; i++) {
        cin >> x;
        if (x > first) { second = first; first = x; }
        else if (x > second && x < first) { second = x; }
    }
    cout << second << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int first = Integer.MIN_VALUE, second = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            int x = sc.nextInt();
            if (x > first) { second = first; first = x; }
            else if (x > second && x < first) { second = x; }
        }
        System.out.println(second);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, arr = nums[0], nums[1:1 + nums[0]]
first = second = -10**18
for x in arr:
    if x > first:
        second = first
        first = x
    elif first > x > second:
        second = x
print(second)"""
      ),
      explanation = "Track `first` and `second`. Whenever `x > first`, demote `first` into `second` and set `first = x`. Otherwise update `second` if `first > x > second`. Runs in O(N) without sorting."
    ),

    DsaPracticeProblem(
      id = "dsa_p3",
      number = 3,
      title = "Reverse an array",
      category = DsaPracticeCategory.ARRAYS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read N integers into an array, reverse it in-place using two pointers, and print elements separated by spaces.",
      sampleInput = "5\n1 2 3 4 5",
      expectedOutput = "5 4 3 2 1",
      testCases = listOf(
        DsaTestCase("Odd count", "5\n1 2 3 4 5", "5 4 3 2 1"),
        DsaTestCase("Even count", "4\n10 20 30 40", "40 30 20 10")
      ),
      starterCodeByLanguage = starterTemplate("Reverse an array", "Swap arr[l] and arr[r] while l < r"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, a[1000];
    scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    for (int l = 0, r = n - 1; l < r; l++, r--) {
        int t = a[l]; a[l] = a[r]; a[r] = t;
    }
    for (int i = 0; i < n; i++) printf("%d%s", a[i], i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
#include <utility>
using namespace std;
int main() {
    int n; cin >> n;
    vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    for (int l = 0, r = n - 1; l < r; l++, r--) swap(a[l], a[r]);
    for (int i = 0; i < n; i++) cout << a[i] << (i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        for (int l = 0, r = n - 1; l < r; l++, r--) {
            int t = a[l]; a[l] = a[r]; a[r] = t;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(" ");
            sb.append(a[i]);
        }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, arr = nums[0], nums[1:1 + nums[0]]
l, r = 0, len(arr) - 1
while l < r:
    arr[l], arr[r] = arr[r], arr[l]
    l += 1
    r -= 1
print(*arr)"""
      ),
      explanation = "Two pointers start at opposite ends and swap inward until they meet, achieving O(N) time and strictly O(1) extra memory."
    ),

    DsaPracticeProblem(
      id = "dsa_p4",
      number = 4,
      title = "Remove duplicates",
      category = DsaPracticeCategory.ARRAYS,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Given N sorted integers, remove duplicates in-place and print the unique elements separated by spaces.",
      sampleInput = "7\n1 1 2 2 2 3 4",
      expectedOutput = "1 2 3 4",
      testCases = listOf(
        DsaTestCase("Sorted duplicates", "7\n1 1 2 2 2 3 4", "1 2 3 4"),
        DsaTestCase("All identical", "4\n5 5 5 5", "5")
      ),
      starterCodeByLanguage = starterTemplate("Remove duplicates from sorted array", "Use slow write pointer and fast read pointer"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, a[1000];
    scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    if (n == 0) return 0;
    int k = 1;
    for (int i = 1; i < n; i++) if (a[i] != a[k - 1]) a[k++] = a[i];
    for (int i = 0; i < k; i++) printf("%d%s", a[i], i + 1 < k ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n;
    vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    if (n == 0) return 0;
    int k = 1;
    for (int i = 1; i < n; i++) if (a[i] != a[k - 1]) a[k++] = a[i];
    for (int i = 0; i < k; i++) cout << a[i] << (i + 1 < k ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int k = n > 0 ? 1 : 0;
        for (int i = 1; i < n; i++) if (a[i] != a[k - 1]) a[k++] = a[i];
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < k; i++) {
            if (i > 0) sb.append(" ");
            sb.append(a[i]);
        }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, arr = nums[0], nums[1:1 + nums[0]]
if n == 0:
    print("")
else:
    k = 1
    for i in range(1, n):
        if arr[i] != arr[k - 1]:
            arr[k] = arr[i]
            k += 1
    print(*arr[:k])"""
      ),
      explanation = "Slow pointer `k` tracks the end of unique elements; fast pointer `i` skips equal neighbors and writes new distinct values in O(N) time, O(1) space."
    ),

    DsaPracticeProblem(
      id = "dsa_p5",
      number = 5,
      title = "Find missing number",
      category = DsaPracticeCategory.ARRAYS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Given N followed by N-1 distinct integers from range 1..N, find the single missing number.",
      sampleInput = "5\n1 2 4 5",
      expectedOutput = "3",
      testCases = listOf(
        DsaTestCase("Missing 3 in 1..5", "5\n1 2 4 5", "3"),
        DsaTestCase("Missing 6 in 1..6", "6\n2 5 1 3 4", "6")
      ),
      starterCodeByLanguage = starterTemplate("Find missing number", "Compare expected sum N*(N+1)/2 with actual sum"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    long long n, x, sum = 0;
    scanf("%lld", &n);
    for (int i = 0; i < n - 1; i++) { scanf("%lld", &x); sum += x; }
    printf("%lld\n", (n * (n + 1)) / 2 - sum);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
int main() {
    long long n, x, sum = 0;
    cin >> n;
    for (int i = 0; i < n - 1; i++) { cin >> x; sum += x; }
    cout << (n * (n + 1)) / 2 - sum << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        long n = sc.nextLong(), sum = 0;
        for (int i = 0; i < n - 1; i++) sum += sc.nextLong();
        System.out.println((n * (n + 1)) / 2 - sum);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, arr = nums[0], nums[1:nums[0]]
print(n * (n + 1) // 2 - sum(arr))"""
      ),
      explanation = "Gauss's sum formula `N * (N + 1) / 2` gives the complete total; subtracting the sum of present numbers reveals the missing number in O(N) time and O(1) space."
    ),

    // ================= STRINGS (4) =================
    DsaPracticeProblem(
      id = "dsa_p6",
      number = 6,
      title = "Reverse a string",
      category = DsaPracticeCategory.STRINGS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read a single-word string and print its reverse.",
      sampleInput = "algorithm",
      expectedOutput = "mhtirogla",
      testCases = listOf(
        DsaTestCase("Word reversal", "algorithm", "mhtirogla"),
        DsaTestCase("Short word", "pbrain", "niarbp")
      ),
      starterCodeByLanguage = starterTemplate("Reverse a string", "Swap characters from both ends"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    char s[1005];
    scanf("%1000s", s);
    int l = 0, r = strlen(s) - 1;
    while (l < r) { char t = s[l]; s[l++] = s[r]; s[r--] = t; }
    printf("%s\n", s);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <algorithm>
using namespace std;
int main() {
    string s; cin >> s;
    reverse(s.begin(), s.end());
    cout << s << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.next();
        System.out.println(new StringBuilder(s).reverse());
    }
}""",
        CompilerLanguage.PYTHON to """s = input().strip()
print(s[::-1])"""
      ),
      explanation = "Swap symmetric indices `s[l]` and `s[r]` inward until `l >= r`, running in O(N) time."
    ),

    DsaPracticeProblem(
      id = "dsa_p7",
      number = 7,
      title = "Check palindrome",
      category = DsaPracticeCategory.STRINGS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read a string (no spaces) and print `Palindrome` if it reads the same backward, otherwise `Not Palindrome`.",
      sampleInput = "racecar",
      expectedOutput = "Palindrome",
      testCases = listOf(
        DsaTestCase("True case", "racecar", "Palindrome"),
        DsaTestCase("False case", "binary", "Not Palindrome")
      ),
      starterCodeByLanguage = starterTemplate("Check palindrome", "Compare outer characters inward"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    char s[1005];
    scanf("%1000s", s);
    int l = 0, r = strlen(s) - 1, ok = 1;
    while (l < r) if (s[l++] != s[r--]) { ok = 0; break; }
    printf("%s\n", ok ? "Palindrome" : "Not Palindrome");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
int main() {
    string s; cin >> s;
    int l = 0, r = (int)s.size() - 1;
    bool ok = true;
    while (l < r) if (s[l++] != s[r--]) { ok = false; break; }
    cout << (ok ? "Palindrome" : "Not Palindrome") << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        String s = new Scanner(System.in).next();
        int l = 0, r = s.length() - 1;
        boolean ok = true;
        while (l < r) if (s.charAt(l++) != s.charAt(r--)) { ok = false; break; }
        System.out.println(ok ? "Palindrome" : "Not Palindrome");
    }
}""",
        CompilerLanguage.PYTHON to """s = input().strip()
print("Palindrome" if s == s[::-1] else "Not Palindrome")"""
      ),
      explanation = "Two pointers verify `s[l] == s[r]` from both ends and stop early on the very first mismatch."
    ),

    DsaPracticeProblem(
      id = "dsa_p8",
      number = 8,
      title = "Count vowels",
      category = DsaPracticeCategory.STRINGS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read a line of text and print the total number of vowels (`a, e, i, o, u`, case-insensitive).",
      sampleInput = "Data Structures and Algorithms",
      expectedOutput = "10",
      testCases = listOf(
        DsaTestCase("Mixed case phrase", "Data Structures and Algorithms", "10"),
        DsaTestCase("All vowels", "aeiouAEIOU", "10")
      ),
      starterCodeByLanguage = starterTemplate("Count vowels", "Check each character lowercased against aeiou"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <ctype.h>
int main() {
    char s[1005];
    if (!fgets(s, sizeof(s), stdin)) return 0;
    int cnt = 0;
    for (int i = 0; s[i]; i++) {
        char c = tolower((unsigned char)s[i]);
        if (c=='a'||c=='e'||c=='i'||c=='o'||c=='u') cnt++;
    }
    printf("%d\n", cnt);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <cctype>
using namespace std;
int main() {
    string s; getline(cin, s);
    int cnt = 0;
    for (unsigned char ch : s) {
        char c = tolower(ch);
        if (c=='a'||c=='e'||c=='i'||c=='o'||c=='u') cnt++;
    }
    cout << cnt << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.hasNextLine() ? sc.nextLine() : "";
        int cnt = 0;
        for (char ch : s.toLowerCase().toCharArray()) {
            if ("aeiou".indexOf(ch) >= 0) cnt++;
        }
        System.out.println(cnt);
    }
}""",
        CompilerLanguage.PYTHON to """s = input().lower()
print(sum(1 for c in s if c in "aeiou"))"""
      ),
      explanation = "Scan every character once, normalize to lowercase, and increment a counter whenever it belongs to `{a, e, i, o, u}`."
    ),

    DsaPracticeProblem(
      id = "dsa_p9",
      number = 9,
      title = "Find duplicate characters",
      category = DsaPracticeCategory.STRINGS,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Read a lowercase word and print all characters that appear more than once in ascending alphabetical order (or `None` if all are unique).",
      sampleInput = "programming",
      expectedOutput = "g m r",
      testCases = listOf(
        DsaTestCase("Multiple repeats", "programming", "g m r"),
        DsaTestCase("Unique characters", "swift", "None")
      ),
      starterCodeByLanguage = starterTemplate("Find duplicate characters", "Use a 26-letter frequency table"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    char s[1005]; int freq[26] = {0}, first = 1;
    scanf("%1000s", s);
    for (int i = 0; s[i]; i++) if (s[i] >= 'a' && s[i] <= 'z') freq[s[i]-'a']++;
    for (int i = 0; i < 26; i++) {
        if (freq[i] > 1) { printf("%s%c", first ? "" : " ", 'a' + i); first = 0; }
    }
    if (first) printf("None");
    printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
int main() {
    string s; cin >> s;
    int freq[26] = {0};
    for (char c : s) if (c >= 'a' && c <= 'z') freq[c - 'a']++;
    bool any = false;
    for (int i = 0; i < 26; i++) if (freq[i] > 1) {
        if (any) cout << " ";
        cout << char('a' + i);
        any = true;
    }
    cout << (any ? "" : "None") << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        String s = new Scanner(System.in).next();
        int[] freq = new int[26];
        for (char c : s.toCharArray()) if (c >= 'a' && c <= 'z') freq[c - 'a']++;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 26; i++) if (freq[i] > 1) {
            if (sb.length() > 0) sb.append(" ");
            sb.append((char)('a' + i));
        }
        System.out.println(sb.length() > 0 ? sb.toString() : "None");
    }
}""",
        CompilerLanguage.PYTHON to """s = input().strip()
freq = {}
for c in s:
    freq[c] = freq.get(c, 0) + 1
dups = sorted(c for c, cnt in freq.items() if cnt > 1)
print(" ".join(dups) if dups else "None")"""
      ),
      explanation = "Counting frequencies with a 26-slot array runs in O(N) time and constant O(1) alphabet space, while iterating `'a'..'z'` prints duplicates sorted automatically."
    ),

    // ================= LINKED LISTS (4) =================
    DsaPracticeProblem(
      id = "dsa_p10",
      number = 10,
      title = "Insert a node",
      category = DsaPracticeCategory.LINKED_LISTS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read N initial node values, insert value V at 0-based position P into the singly linked list, and print the updated list.",
      sampleInput = "4\n10 20 30 40\n2 25",
      expectedOutput = "10 20 25 30 40",
      testCases = listOf(
        DsaTestCase("Middle insert", "4\n10 20 30 40\n2 25", "10 20 25 30 40"),
        DsaTestCase("Head insert", "3\n2 3 4\n0 1", "1 2 3 4")
      ),
      starterCodeByLanguage = starterTemplate("Insert a node into linked list", "Build nodes, walk to P-1, rewire newNode->next"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <stdlib.h>
struct Node { int d; struct Node* next; };
struct Node* make(int d) { struct Node* p = malloc(sizeof(struct Node)); p->d = d; p->next = NULL; return p; }
int main() {
    int n, x, pos, val;
    scanf("%d", &n);
    struct Node dummy = {0, NULL}, *tail = &dummy;
    for (int i = 0; i < n; i++) { scanf("%d", &x); tail->next = make(x); tail = tail->next; }
    scanf("%d %d", &pos, &val);
    struct Node* cur = &dummy;
    for (int i = 0; i < pos && cur->next; i++) cur = cur->next;
    struct Node* ins = make(val); ins->next = cur->next; cur->next = ins;
    for (struct Node* p = dummy.next; p; p = p->next) printf("%d%s", p->d, p->next ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
struct Node { int d; Node* next; Node(int x): d(x), next(nullptr) {} };
int main() {
    int n, x, pos, val; cin >> n;
    Node dummy(0), *tail = &dummy;
    for (int i = 0; i < n; i++) { cin >> x; tail->next = new Node(x); tail = tail->next; }
    cin >> pos >> val;
    Node* cur = &dummy;
    for (int i = 0; i < pos && cur->next; i++) cur = cur->next;
    Node* ins = new Node(val); ins->next = cur->next; cur->next = ins;
    for (Node* p = dummy.next; p; p = p->next) cout << p->d << (p->next ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static class Node { int d; Node next; Node(int x) { d = x; } }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Node dummy = new Node(0), tail = dummy;
        for (int i = 0; i < n; i++) { tail.next = new Node(sc.nextInt()); tail = tail.next; }
        int pos = sc.nextInt(), val = sc.nextInt();
        Node cur = dummy;
        for (int i = 0; i < pos && cur.next != null; i++) cur = cur.next;
        Node ins = new Node(val); ins.next = cur.next; cur.next = ins;
        StringBuilder sb = new StringBuilder();
        for (Node p = dummy.next; p != null; p = p.next) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(p.d);
        }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
class Node:
    def __init__(self, d, nxt=None): self.d, self.next = d, nxt
vals = list(map(int, sys.stdin.read().split()))
n = vals[0]
dummy = tail = Node(0)
for v in vals[1:1 + n]:
    tail.next = Node(v); tail = tail.next
pos, val = vals[1 + n], vals[2 + n]
cur = dummy
for _ in range(pos):
    if cur.next: cur = cur.next
cur.next = Node(val, cur.next)
out = []
p = dummy.next
while p: out.append(str(p.d)); p = p.next
print(" ".join(out))"""
      ),
      explanation = "Using a sentinel `dummy` node handles head insertion (`pos = 0`) and middle/tail insertion uniformly without special-case `head` checks."
    ),

    DsaPracticeProblem(
      id = "dsa_p11",
      number = 11,
      title = "Delete a node",
      category = DsaPracticeCategory.LINKED_LISTS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read N linked list node values followed by key K. Delete the first node whose value equals K and print the remaining list.",
      sampleInput = "5\n10 20 30 40 50\n30",
      expectedOutput = "10 20 40 50",
      testCases = listOf(
        DsaTestCase("Middle delete", "5\n10 20 30 40 50\n30", "10 20 40 50"),
        DsaTestCase("Head delete", "4\n7 8 9 10\n7", "8 9 10")
      ),
      starterCodeByLanguage = starterTemplate("Delete a node from linked list", "Stop at predecessor of target and set prev->next = target->next"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <stdlib.h>
struct Node { int d; struct Node* next; };
int main() {
    int n, x, key; scanf("%d", &n);
    struct Node dummy = {0, NULL}, *tail = &dummy;
    for (int i = 0; i < n; i++) {
        scanf("%d", &x);
        struct Node* p = malloc(sizeof(struct Node)); p->d = x; p->next = NULL;
        tail->next = p; tail = p;
    }
    scanf("%d", &key);
    struct Node* cur = &dummy;
    while (cur->next && cur->next->d != key) cur = cur->next;
    if (cur->next) { struct Node* tmp = cur->next; cur->next = tmp->next; free(tmp); }
    for (struct Node* p = dummy.next; p; p = p->next) printf("%d%s", p->d, p->next ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
struct Node { int d; Node* next; Node(int x): d(x), next(nullptr) {} };
int main() {
    int n, x, key; cin >> n;
    Node dummy(0), *tail = &dummy;
    for (int i = 0; i < n; i++) { cin >> x; tail->next = new Node(x); tail = tail->next; }
    cin >> key;
    Node* cur = &dummy;
    while (cur->next && cur->next->d != key) cur = cur->next;
    if (cur->next) cur->next = cur->next->next;
    for (Node* p = dummy.next; p; p = p->next) cout << p->d << (p->next ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static class Node { int d; Node next; Node(int x) { d = x; } }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Node dummy = new Node(0), tail = dummy;
        for (int i = 0; i < n; i++) { tail.next = new Node(sc.nextInt()); tail = tail.next; }
        int key = sc.nextInt();
        Node cur = dummy;
        while (cur.next != null && cur.next.d != key) cur = cur.next;
        if (cur.next != null) cur.next = cur.next.next;
        StringBuilder sb = new StringBuilder();
        for (Node p = dummy.next; p != null; p = p.next) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(p.d);
        }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
class Node:
    def __init__(self, d, nxt=None): self.d, self.next = d, nxt
vals = list(map(int, sys.stdin.read().split()))
n, key = vals[0], vals[1 + vals[0]]
dummy = tail = Node(0)
for v in vals[1:1 + n]:
    tail.next = Node(v); tail = tail.next
cur = dummy
while cur.next and cur.next.d != key: cur = cur.next
if cur.next: cur.next = cur.next.next
out = []
p = dummy.next
while p: out.append(str(p.d)); p = p.next
print(" ".join(out))"""
      ),
      explanation = "Checking `cur.next.d == key` keeps `cur` at the predecessor node so bypassing takes `cur.next = cur.next.next` in O(1) rewiring after O(N) search."
    ),

    DsaPracticeProblem(
      id = "dsa_p12",
      number = 12,
      title = "Reverse a linked list",
      category = DsaPracticeCategory.LINKED_LISTS,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Build a singly linked list from N input integers, reverse its links iteratively using three pointers (`prev`, `curr`, `next`), and print the reversed sequence.",
      sampleInput = "5\n1 2 3 4 5",
      expectedOutput = "5 4 3 2 1",
      testCases = listOf(
        DsaTestCase("Five nodes", "5\n1 2 3 4 5", "5 4 3 2 1"),
        DsaTestCase("Two nodes", "2\n99 10", "10 99")
      ),
      starterCodeByLanguage = starterTemplate("Reverse a linked list", "Flip curr->next = prev iteratively"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <stdlib.h>
struct Node { int d; struct Node* next; };
int main() {
    int n, x; scanf("%d", &n);
    struct Node *head = NULL, *tail = NULL;
    for (int i = 0; i < n; i++) {
        scanf("%d", &x);
        struct Node* p = malloc(sizeof(struct Node)); p->d = x; p->next = NULL;
        if (!head) head = tail = p; else { tail->next = p; tail = p; }
    }
    struct Node *prev = NULL, *cur = head;
    while (cur) { struct Node* nxt = cur->next; cur->next = prev; prev = cur; cur = nxt; }
    for (struct Node* p = prev; p; p = p->next) printf("%d%s", p->d, p->next ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
struct Node { int d; Node* next; Node(int x): d(x), next(nullptr) {} };
int main() {
    int n, x; cin >> n;
    Node *head = nullptr, *tail = nullptr;
    for (int i = 0; i < n; i++) {
        cin >> x;
        Node* p = new Node(x);
        if (!head) head = tail = p; else { tail->next = p; tail = p; }
    }
    Node *prev = nullptr, *cur = head;
    while (cur) { Node* nxt = cur->next; cur->next = prev; prev = cur; cur = nxt; }
    for (Node* p = prev; p; p = p->next) cout << p->d << (p->next ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static class Node { int d; Node next; Node(int x) { d = x; } }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Node head = null, tail = null;
        for (int i = 0; i < n; i++) {
            Node p = new Node(sc.nextInt());
            if (head == null) { head = tail = p; } else { tail.next = p; tail = p; }
        }
        Node prev = null, cur = head;
        while (cur != null) { Node nxt = cur.next; cur.next = prev; prev = cur; cur = nxt; }
        StringBuilder sb = new StringBuilder();
        for (Node p = prev; p != null; p = p.next) {
            if (sb.length() > 0) sb.append(" ");
            sb.append(p.d);
        }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
class Node:
    def __init__(self, d, nxt=None): self.d, self.next = d, nxt
vals = list(map(int, sys.stdin.read().split()))
head = tail = None
for v in vals[1:1 + vals[0]]:
    p = Node(v)
    if not head: head = tail = p
    else: tail.next = p; tail = p
prev, cur = None, head
while cur:
    nxt = cur.next; cur.next = prev; prev = cur; cur = nxt
out = []
while prev: out.append(str(prev.d)); prev = prev.next
print(" ".join(out))"""
      ),
      explanation = "Saving `nxt = cur.next` before reversing `cur.next = prev` prevents losing the remainder of the chain. Runs in O(N) time and O(1) space."
    ),

    DsaPracticeProblem(
      id = "dsa_p13",
      number = 13,
      title = "Search an element",
      category = DsaPracticeCategory.LINKED_LISTS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read N linked list values and a target key K. Print the 0-based index of the first matching node, or `-1` if not found.",
      sampleInput = "5\n14 28 35 42 56\n35",
      expectedOutput = "2",
      testCases = listOf(
        DsaTestCase("Found at 2", "5\n14 28 35 42 56\n35", "2"),
        DsaTestCase("Absent key", "4\n10 20 30 40\n99", "-1")
      ),
      starterCodeByLanguage = starterTemplate("Search element in linked list", "Walk from head incrementing index until key matches"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <stdlib.h>
struct Node { int d; struct Node* next; };
int main() {
    int n, x, target; scanf("%d", &n);
    struct Node *head = NULL, *tail = NULL;
    for (int i = 0; i < n; i++) {
        scanf("%d", &x);
        struct Node* p = malloc(sizeof(struct Node)); p->d = x; p->next = NULL;
        if (!head) head = tail = p; else { tail->next = p; tail = p; }
    }
    scanf("%d", &target);
    int idx = 0, ans = -1;
    for (struct Node* cur = head; cur; cur = cur->next, idx++) {
        if (cur->d == target) { ans = idx; break; }
    }
    printf("%d\n", ans);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
struct Node { int d; Node* next; Node(int x): d(x), next(nullptr) {} };
int main() {
    int n, x, target; cin >> n;
    Node *head = nullptr, *tail = nullptr;
    for (int i = 0; i < n; i++) {
        cin >> x; Node* p = new Node(x);
        if (!head) head = tail = p; else { tail->next = p; tail = p; }
    }
    cin >> target;
    int idx = 0, ans = -1;
    for (Node* cur = head; cur; cur = cur->next, idx++) if (cur->d == target) { ans = idx; break; }
    cout << ans << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static class Node { int d; Node next; Node(int x) { d = x; } }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Node head = null, tail = null;
        for (int i = 0; i < n; i++) {
            Node p = new Node(sc.nextInt());
            if (head == null) head = tail = p; else { tail.next = p; tail = p; }
        }
        int target = sc.nextInt(), idx = 0, ans = -1;
        for (Node cur = head; cur != null; cur = cur.next, idx++) if (cur.d == target) { ans = idx; break; }
        System.out.println(ans);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
class Node:
    def __init__(self, d, nxt=None): self.d, self.next = d, nxt
vals = list(map(int, sys.stdin.read().split()))
n, target = vals[0], vals[1 + vals[0]]
head = tail = None
for v in vals[1:1 + n]:
    p = Node(v)
    if not head: head = tail = p
    else: tail.next = p; tail = p
idx, cur, ans = 0, head, -1
while cur:
    if cur.d == target:
        ans = idx; break
    cur = cur.next; idx += 1
print(ans)"""
      ),
      explanation = "Linked lists require sequential search from `head`, taking O(N) time and O(1) extra space."
    ),

    // ================= STACK (3) =================
    DsaPracticeProblem(
      id = "dsa_p14",
      number = 14,
      title = "Implement stack",
      category = DsaPracticeCategory.STACK,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read M operations (`PUSH X`, `POP`, `PEEK`). Print popped/peeked values on separate lines (`EMPTY` if empty).",
      sampleInput = "5\nPUSH 10\nPUSH 20\nPEEK\nPOP\nPOP",
      expectedOutput = "20\n20\n10",
      testCases = listOf(
        DsaTestCase("Basic stack ops", "5\nPUSH 10\nPUSH 20\nPEEK\nPOP\nPOP", "20\n20\n10"),
        DsaTestCase("Underflow check", "3\nPOP\nPUSH 7\nPEEK", "EMPTY\n7")
      ),
      starterCodeByLanguage = starterTemplate("Implement stack", "Maintain array + top index starting at -1"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    int m, st[1000], top = -1, x; char op[16];
    scanf("%d", &m);
    while (m--) {
        scanf("%s", op);
        if (strcmp(op, "PUSH") == 0) { scanf("%d", &x); st[++top] = x; }
        else if (strcmp(op, "POP") == 0) { if (top < 0) printf("EMPTY\n"); else printf("%d\n", st[top--]); }
        else if (strcmp(op, "PEEK") == 0) { if (top < 0) printf("EMPTY\n"); else printf("%d\n", st[top]); }
    }
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
using namespace std;
int main() {
    int m, st[1000], top = -1, x; string op;
    cin >> m;
    while (m--) {
        cin >> op;
        if (op == "PUSH") { cin >> x; st[++top] = x; }
        else if (op == "POP") { cout << (top < 0 ? "EMPTY" : to_string(st[top--])) << "\n"; }
        else if (op == "PEEK") { cout << (top < 0 ? "EMPTY" : to_string(st[top])) << "\n"; }
    }
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int m = sc.nextInt();
        int[] st = new int[1000];
        int top = -1;
        while (m-- > 0) {
            String op = sc.next();
            if (op.equals("PUSH")) st[++top] = sc.nextInt();
            else if (op.equals("POP")) System.out.println(top < 0 ? "EMPTY" : st[top--]);
            else if (op.equals("PEEK")) System.out.println(top < 0 ? "EMPTY" : st[top]);
        }
    }
}""",
        CompilerLanguage.PYTHON to """m = int(input())
st = []
for _ in range(m):
    parts = input().split()
    if parts[0] == "PUSH":
        st.append(int(parts[1]))
    elif parts[0] == "POP":
        print(st.pop() if st else "EMPTY")
    elif parts[0] == "PEEK":
        print(st[-1] if st else "EMPTY")"""
      ),
      explanation = "Using an array with `top = -1` handles `PUSH`, `POP`, and `PEEK` in O(1) worst-case time while guarding against stack underflow."
    ),

    DsaPracticeProblem(
      id = "dsa_p15",
      number = 15,
      title = "Push and Pop",
      category = DsaPracticeCategory.STACK,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Push N integers onto a stack in order, pop K times (printing each popped item), then print remaining items from top to bottom.",
      sampleInput = "4\n10 20 30 40\n2",
      expectedOutput = "Popped: 40 30\nRemaining: 20 10",
      testCases = listOf(
        DsaTestCase("Pop 2 of 4", "4\n10 20 30 40\n2", "Popped: 40 30\nRemaining: 20 10"),
        DsaTestCase("Pop 1 of 3", "3\n5 6 7\n1", "Popped: 7\nRemaining: 6 5")
      ),
      starterCodeByLanguage = starterTemplate("Push and Pop", "Observe LIFO order when popping K times"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, k, x, st[1000], top = -1;
    scanf("%d", &n);
    for (int i = 0; i < n; i++) { scanf("%d", &x); st[++top] = x; }
    scanf("%d", &k);
    printf("Popped:");
    for (int i = 0; i < k && top >= 0; i++) printf(" %d", st[top--]);
    printf("\nRemaining:");
    while (top >= 0) printf(" %d", st[top--]);
    printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <stack>
using namespace std;
int main() {
    int n, k, x; cin >> n;
    stack<int> st;
    for (int i = 0; i < n; i++) { cin >> x; st.push(x); }
    cin >> k;
    cout << "Popped:";
    for (int i = 0; i < k && !st.empty(); i++) { cout << " " << st.top(); st.pop(); }
    cout << "\nRemaining:";
    while (!st.empty()) { cout << " " << st.top(); st.pop(); }
    cout << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        ArrayDeque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) st.push(sc.nextInt());
        int k = sc.nextInt();
        StringBuilder p = new StringBuilder("Popped:");
        for (int i = 0; i < k && !st.isEmpty(); i++) p.append(" ").append(st.pop());
        StringBuilder r = new StringBuilder("Remaining:");
        while (!st.isEmpty()) r.append(" ").append(st.pop());
        System.out.println(p);
        System.out.println(r);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, vals, k = nums[0], nums[1:1 + nums[0]], nums[1 + nums[0]]
st = []
for v in vals: st.append(v)
popped = [str(st.pop()) for _ in range(min(k, len(st)))]
rem = [str(st.pop()) for _ in range(len(st))]
print("Popped: " + " ".join(popped))
print("Remaining: " + " ".join(rem))"""
      ),
      explanation = "Pushing `10, 20, 30, 40` puts `40` on top, so popping removes `40` then `30` (Last In, First Out)."
    ),

    DsaPracticeProblem(
      id = "dsa_p16",
      number = 16,
      title = "Balanced parentheses checking",
      category = DsaPracticeCategory.STACK,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Given a string of brackets `()[]{}`, print `Balanced` if every opener matches its closer in proper LIFO nesting order, else `Not Balanced`.",
      sampleInput = "{[()]}",
      expectedOutput = "Balanced",
      testCases = listOf(
        DsaTestCase("Nested valid", "{[()]}", "Balanced"),
        DsaTestCase("Mismatched order", "([)]", "Not Balanced")
      ),
      starterCodeByLanguage = starterTemplate("Balanced parentheses checking", "Push opening brackets; pop & match on closing brackets"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int match(char a, char b) { return (a=='('&&b==')')||(a=='['&&b==']')||(a=='{'&&b=='}'); }
int main() {
    char s[1005], st[1005]; int top = -1, ok = 1;
    scanf("%1000s", s);
    for (int i = 0; s[i]; i++) {
        char c = s[i];
        if (c=='('||c=='['||c=='{') st[++top] = c;
        else if (top < 0 || !match(st[top--], c)) { ok = 0; break; }
    }
    if (top != -1) ok = 0;
    printf("%s\n", ok ? "Balanced" : "Not Balanced");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <stack>
using namespace std;
int main() {
    string s; cin >> s;
    stack<char> st; bool ok = true;
    for (char c : s) {
        if (c=='('||c=='['||c=='{') st.push(c);
        else {
            if (st.empty()) { ok = false; break; }
            char o = st.top(); st.pop();
            if ((c==')'&&o!='(')||(c==']'&&o!='[')||(c=='}'&&o!='{')) { ok = false; break; }
        }
    }
    cout << (ok && st.empty() ? "Balanced" : "Not Balanced") << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        String s = new Scanner(System.in).next();
        ArrayDeque<Character> st = new ArrayDeque<>();
        boolean ok = true;
        for (char c : s.toCharArray()) {
            if (c=='('||c=='['||c=='{') st.push(c);
            else {
                if (st.isEmpty()) { ok = false; break; }
                char o = st.pop();
                if ((c==')'&&o!='(')||(c==']'&&o!='[')||(c=='}'&&o!='{')) { ok = false; break; }
            }
        }
        System.out.println(ok && st.isEmpty() ? "Balanced" : "Not Balanced");
    }
}""",
        CompilerLanguage.PYTHON to """s = input().strip()
pairs = {')': '(', ']': '[', '}': '{'}
st = []
ok = True
for c in s:
    if c in "([{":
        st.append(c)
    elif not st or st.pop() != pairs.get(c):
        ok = False
        break
print("Balanced" if ok and not st else "Not Balanced")"""
      ),
      explanation = "The most recent unclosed opening bracket must match the next closing bracket — making Stack the natural O(N) solution."
    )
  )
}
