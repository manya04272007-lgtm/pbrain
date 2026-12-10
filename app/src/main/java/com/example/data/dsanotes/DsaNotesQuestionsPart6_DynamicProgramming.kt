package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty

internal val dsaQuestionsDp: List<DsaInterviewQuestion> = listOf(
  // ==================== 11. Dynamic Programming (14) ====================
  DsaInterviewQuestion(
    id = "q_11_01", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 1, globalNumber = 95,
    title = "Climbing Stairs", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Fibonacci",
    problemDescription = "You can climb 1 or 2 steps at a time. How many distinct ways can you reach step n?",
    approach = "Step i is reached only from i-1 (1 step) or i-2 (2 steps): dp[i] = dp[i-1] + dp[i-2], compressed to two rolling variables.",
    algorithmSteps = listOf(
      "If n <= 2 return n.",
      "Set a = 1, b = 2.",
      "Loop 3..n: c = a + b; a = b; b = c; return b."
    ),
    sampleInput = "5", expectedOutput = "8",
    explanation = "Ways for 1..5 are 1, 2, 3, 5, 8.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){int n;scanf("%d",&n);int a=1,b=1;for(int i=2;i<=n;i++){int c=a+b;a=b;b=c;}printf("%d\n",b);return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
int main(){int n;cin>>n;int a=1,b=1;for(int i=2;i<=n;++i){int c=a+b;a=b;b=c;}cout<<b<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{public static void main(String[] args){Scanner sc=new Scanner(System.in);int n=sc.nextInt(),a=1,b=1;for(int i=2;i<=n;i++){int c=a+b;a=b;b=c;}System.out.println(b);}}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
n=int(sys.stdin.read().strip()); a,b=1,1
for _ in range(2,n+1): a,b=b,a+b
print(b)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_02", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 2, globalNumber = 96,
    title = "House Robber (I & II)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Rob or skip",
    problemDescription = "Maximize money robbed from non-adjacent houses (for circular House Robber II, take max(rob[0..n-2], rob[1..n-1])).",
    approach = "Maintain rolling `rob1` (up to i-2) and `rob2` (up to i-1): at house `x`, `cur = max(rob2, rob1 + x)`.",
    algorithmSteps = listOf(
      "Set rob1 = 0, rob2 = 0.",
      "For each house x: tmp = max(rob2, rob1 + x); rob1 = rob2; rob2 = tmp.",
      "Return rob2 (run twice excluding first vs last for circular II)."
    ),
    sampleInput = "4\n2 7 9 3", expectedOutput = "11",
    explanation = "Robbing 2 + 9 = 11 outperforms 7 + 3 = 10.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){int n,x,r1=0,r2=0;scanf("%d",&n);while(n--){scanf("%d",&x);int t=(r1+x>r2)?r1+x:r2;r1=r2;r2=t;}printf("%d\n",r2);return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
using namespace std;
int main(){int n,x,r1=0,r2=0;cin>>n;while(n--){cin>>x;int t=max(r2,r1+x);r1=r2;r2=t;}cout<<r2<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{public static void main(String[] args){Scanner sc=new Scanner(System.in);int n=sc.nextInt(),r1=0,r2=0;while(n-->0){int t=Math.max(r2,r1+sc.nextInt());r1=r2;r2=t;}System.out.println(r2);}}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); r1=r2=0
for x in d[1:1+d[0]]: r1,r2=r2,max(r2,r1+x)
print(r2)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_03", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 3, globalNumber = 97,
    title = "Coin Change", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Min coins, unbounded knapsack",
    problemDescription = "Find the fewest coins needed to make up target amount using unlimited supplies of given coin values (-1 if impossible).",
    approach = "Bottom-up 1D DP: dp[0] = 0, dp[1..amount] = amount + 1. For each amount a = 1..amount and each coin c <= a, dp[a] = min(dp[a], 1 + dp[a - c]).",
    algorithmSteps = listOf(
      "Fill dp[0..amount] with amount + 1; dp[0] = 0.",
      "For a = 1..amount and c in coins: if c <= a, dp[a] = min(dp[a], 1 + dp[a - c]).",
      "Return dp[amount] > amount ? -1 : dp[amount]."
    ),
    sampleInput = "3 11\n1 2 5", expectedOutput = "3",
    explanation = "5 + 5 + 1 = 11 uses only 3 coins.",
    timeComplexity = "O(amount * k)", spaceComplexity = "O(amount)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int k,amt,c[50],dp[10001]; scanf("%d %d",&k,&amt);
    for(int i=0;i<k;i++)scanf("%d",&c[i]);
    for(int i=0;i<=amt;i++)dp[i]=amt+1; dp[0]=0;
    for(int a=1;a<=amt;a++) for(int i=0;i<k;i++) if(c[i]<=a && dp[a-c[i]]+1<dp[a]) dp[a]=dp[a-c[i]]+1;
    printf("%d\n", dp[amt]>amt?-1:dp[amt]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int k,amt;cin>>k>>amt;vector<int> c(k),dp(amt+1,amt+1);dp[0]=0;
    for(int& x:c)cin>>x;
    for(int a=1;a<=amt;++a) for(int x:c) if(x<=a) dp[a]=min(dp[a],dp[a-x]+1);
    cout<<(dp[amt]>amt?-1:dp[amt])<<"\n";return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int k=sc.nextInt(),amt=sc.nextInt();int[] c=new int[k];
        for(int i=0;i<k;i++)c[i]=sc.nextInt();
        int[] dp=new int[amt+1]; Arrays.fill(dp,amt+1); dp[0]=0;
        for(int a=1;a<=amt;a++) for(int x:c) if(x<=a) dp[a]=Math.min(dp[a],dp[a-x]+1);
        System.out.println(dp[amt]>amt?-1:dp[amt]);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); k,amt,coins=d[0],d[1],d[2:2+d[0]]
dp=[amt+1]*(amt+1); dp[0]=0
for a in range(1,amt+1):
    for c in coins:
        if c<=a: dp[a]=min(dp[a],dp[a-c]+1)
print(-1 if dp[amt]>amt else dp[amt])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_04", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 4, globalNumber = 98,
    title = "Longest Increasing Subsequence", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "O(n^2) DP / O(n log n) patience",
    problemDescription = "Find the length of the longest strictly increasing subsequence in an integer array.",
    approach = "Patience sorting maintains `tails[len]` = smallest possible tail of an increasing subsequence of length `len + 1`. Binary search first index >= x and overwrite (or append if larger than all tails).",
    algorithmSteps = listOf(
      "Maintain sorted list tails = [].",
      "For each x in nums: find lowerBound index pos in tails where tails[pos] >= x.",
      "If pos == tails.size append x; else tails[pos] = x.",
      "Return tails.size."
    ),
    sampleInput = "8\n10 9 2 5 3 7 101 18", expectedOutput = "4",
    explanation = "Increasing subsequence [2, 3, 7, 18] has length 4.",
    timeComplexity = "O(n log n) patience | O(n^2) DP", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,x,t[200],len=0; scanf("%d",&n);
    while(n--){
        scanf("%d",&x); int l=0,r=len;
        while(l<r){int m=(l+r)/2; if(t[m]>=x)r=m; else l=m+1;}
        t[l]=x; if(l==len) len++;
    }
    printf("%d\n",len); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n,x;cin>>n;vector<int> t;
    while(n--){cin>>x;auto it=lower_bound(t.begin(),t.end(),x);if(it==t.end())t.push_back(x);else *it=x;}
    cout<<t.size()<<"\n";return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[] t=new int[n];int len=0;
        while(n-->0){
            int x=sc.nextInt(),l=0,r=len;
            while(l<r){int m=(l+r)/2;if(t[m]>=x)r=m;else l=m+1;}
            t[l]=x;if(l==len)len++;
        }
        System.out.println(len);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import bisect, sys
d=list(map(int,sys.stdin.read().split())); tails=[]
for x in d[1:1+d[0]]:
    pos=bisect.bisect_left(tails,x)
    if pos==len(tails): tails.append(x)
    else: tails[pos]=x
print(len(tails))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_05", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 5, globalNumber = 99,
    title = "Longest Common Subsequence", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "2D DP on two strings",
    problemDescription = "Given strings text1 and text2, return the length of their longest common subsequence.",
    approach = "Define dp[i][j] = LCS of prefixes text1[0..i-1] and text2[0..j-1]. If text1[i-1] == text2[j-1], take 1 + dp[i-1][j-1]; otherwise max(dp[i-1][j], dp[i][j-1]).",
    algorithmSteps = listOf(
      "Allocate (m+1) x (n+1) table initialized to 0.",
      "For i = 1..m, j = 1..n: if s1[i-1] == s2[j-1] dp[i][j] = 1 + dp[i-1][j-1] else max(dp[i-1][j], dp[i][j-1]).",
      "Return dp[m][n]."
    ),
    sampleInput = "abcde ace", expectedOutput = "3",
    explanation = "Common subsequence 'ace' has length 3.",
    timeComplexity = "O(m * n)", spaceComplexity = "O(m * n) (O(min(m,n)) rolled)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int main(void){
    char a[100],b[100]; scanf("%s %s",a,b); int m=strlen(a),n=strlen(b),dp[101][101]={0};
    for(int i=1;i<=m;i++) for(int j=1;j<=n;j++)
        dp[i][j]=(a[i-1]==b[j-1]) ? 1+dp[i-1][j-1] : (dp[i-1][j]>dp[i][j-1]?dp[i-1][j]:dp[i][j-1]);
    printf("%d\n",dp[m][n]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <string>
#include <vector>
using namespace std;
int main(){
    string a,b;cin>>a>>b;int m=a.size(),n=b.size();vector<vector<int>> dp(m+1,vector<int>(n+1,0));
    for(int i=1;i<=m;++i) for(int j=1;j<=n;++j) dp[i][j]=(a[i-1]==b[j-1])?1+dp[i-1][j-1]:max(dp[i-1][j],dp[i][j-1]);
    cout<<dp[m][n]<<"\n";return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);String a=sc.next(),b=sc.next();int m=a.length(),n=b.length();
        int[][] dp=new int[m+1][n+1];
        for(int i=1;i<=m;i++) for(int j=1;j<=n;j++)
            dp[i][j]=(a.charAt(i-1)==b.charAt(j-1))?1+dp[i-1][j-1]:Math.max(dp[i-1][j],dp[i][j-1]);
        System.out.println(dp[m][n]);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
a,b=sys.stdin.read().split()[:2]; m,n=len(a),len(b)
dp=[[0]*(n+1) for _ in range(m+1)]
for i in range(1,m+1):
    for j in range(1,n+1):
        dp[i][j]=1+dp[i-1][j-1] if a[i-1]==b[j-1] else max(dp[i-1][j],dp[i][j-1])
print(dp[m][n])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_06", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 6, globalNumber = 100,
    title = "Word Break", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "dp[i] = can split prefix",
    problemDescription = "Determine if string s can be segmented into a space-separated sequence of one or more dictionary words.",
    approach = "Let dp[i] be true if prefix s[0..i) can be segmented. Base case dp[0] = true. For i = 1..n check any word `w` ending at i with dp[i - len(w)] == true.",
    algorithmSteps = listOf(
      "Create boolean dp[n + 1]; set dp[0] = true.",
      "For i = 1..n: for each dict word w, if len(w) <= i && dp[i - len(w)] && s.endsWithAt(i, w) set dp[i] = true.",
      "Return dp[n]."
    ),
    sampleInput = "applepenapple 2\napple pen", expectedOutput = "true",
    explanation = "dp[5]=true ('apple'), dp[8]=true ('pen'), dp[13]=true ('apple').",
    timeComplexity = "O(n * dictSize * avgLen)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int main(void){
    char s[200], w[30][50]; int k; scanf("%s %d",s,&k);
    for(int i=0;i<k;i++) scanf("%s",w[i]);
    int n=strlen(s), dp[205]={0}; dp[0]=1;
    for(int i=1;i<=n;i++) for(int j=0;j<k;j++){
        int l=strlen(w[j]); if(l<=i && dp[i-l] && strncmp(s+i-l,w[j],l)==0){dp[i]=1; break;}
    }
    printf(dp[n]?"true\n":"false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
int main(){
    string s; int k; cin>>s>>k; vector<string> dict(k); for(auto& w:dict)cin>>w;
    int n=s.size(); vector<bool> dp(n+1,false); dp[0]=true;
    for(int i=1;i<=n;++i) for(const auto& w:dict){
        int l=w.size(); if(l<=i && dp[i-l] && s.compare(i-l,l,w)==0){dp[i]=true; break;}
    }
    cout<<(dp[n]?"true\n":"false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); String s=sc.next(); int k=sc.nextInt();
        String[] dict=new String[k]; for(int i=0;i<k;i++) dict[i]=sc.next();
        boolean[] dp=new boolean[s.length()+1]; dp[0]=true;
        for(int i=1;i<=s.length();i++) for(String w:dict){
            int l=w.length(); if(l<=i && dp[i-l] && s.substring(i-l,i).equals(w)){dp[i]=true;break;}
        }
        System.out.println(dp[s.length()]?"true":"false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
t=sys.stdin.read().split(); s,k=t[0],int(t[1]); words=set(t[2:2+k])
dp=[False]*(len(s)+1); dp[0]=True
for i in range(1,len(s)+1):
    for j in range(i):
        if dp[j] and s[j:i] in words: dp[i]=True; break
print("true" if dp[len(s)] else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_07", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 7, globalNumber = 101,
    title = "Unique Paths", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Grid DP",
    problemDescription = "Count total distinct paths from top-left (0,0) to bottom-right (m-1,n-1) in an m x n grid moving only right or down.",
    approach = "Maintain a 1D row dp[0..n-1] initialized to 1 (top row has 1 way each). For each subsequent row, update left-to-right `dp[c] += dp[c - 1]`.",
    algorithmSteps = listOf(
      "Initialize dp = [1]*n.",
      "Repeat m - 1 rows: for c = 1..n-1 set dp[c] += dp[c - 1].",
      "Return dp[n - 1]."
    ),
    sampleInput = "3 7", expectedOutput = "28",
    explanation = "3x7 grid requires 2 downs and 6 rights: C(8,2) = 28 unique paths.",
    timeComplexity = "O(m * n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){int m,n,dp[100];scanf("%d %d",&m,&n);for(int i=0;i<n;i++)dp[i]=1;for(int r=1;r<m;r++)for(int c=1;c<n;c++)dp[c]+=dp[c-1];printf("%d\n",dp[n-1]);return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main(){int m,n;cin>>m>>n;vector<int> dp(n,1);for(int r=1;r<m;++r)for(int c=1;c<n;++c)dp[c]+=dp[c-1];cout<<dp[n-1]<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{public static void main(String[] args){Scanner sc=new Scanner(System.in);int m=sc.nextInt(),n=sc.nextInt();int[] dp=new int[n];Arrays.fill(dp,1);for(int r=1;r<m;r++)for(int c=1;c<n;c++)dp[c]+=dp[c-1];System.out.println(dp[n-1]);}}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
m,n=map(int,sys.stdin.read().split()[:2]); dp=[1]*n
for _ in range(1,m):
    for c in range(1,n): dp[c]+=dp[c-1]
print(dp[-1])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_08", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 8, globalNumber = 102,
    title = "Partition Equal Subset Sum", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "0/1 knapsack",
    problemDescription = "Determine if an array of positive integers can be partitioned into two subsets with equal sum.",
    approach = "If total sum is odd return false. Otherwise check 0/1 subset-sum for target = total / 2 by iterating `s` BACKWARDS from `target` down to `x` so each item is used at most once.",
    algorithmSteps = listOf(
      "Compute total; if odd return false; target = total / 2.",
      "Boolean dp[target + 1]; dp[0] = true.",
      "For each num x: for s = target down to x: dp[s] = dp[s] || dp[s - x]."
    ),
    sampleInput = "4\n1 5 11 5", expectedOutput = "true",
    explanation = "Subset [1, 5, 5] equals half total sum 22 / 2 = 11.",
    timeComplexity = "O(n * target)", spaceComplexity = "O(target)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,a[100],tot=0; scanf("%d",&n); for(int i=0;i<n;i++){scanf("%d",&a[i]); tot+=a[i];}
    if(tot%2){printf("false\n"); return 0;}
    int t=tot/2, dp[10001]={0}; dp[0]=1;
    for(int i=0;i<n;i++) for(int s=t;s>=a[i];s--) if(dp[s-a[i]]) dp[s]=1;
    printf(dp[t]?"true\n":"false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n,tot=0; cin>>n; vector<int> a(n); for(int& x:a){cin>>x; tot+=x;}
    if(tot%2){cout<<"false\n";return 0;}
    int t=tot/2; vector<bool> dp(t+1,false); dp[0]=true;
    for(int x:a) for(int s=t;s>=x;--s) if(dp[s-x]) dp[s]=true;
    cout<<(dp[t]?"true\n":"false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt(),tot=0;int[] a=new int[n];
        for(int i=0;i<n;i++){a[i]=sc.nextInt();tot+=a[i];}
        if(tot%2!=0){System.out.println("false");return;}
        int t=tot/2;boolean[] dp=new boolean[t+1];dp[0]=true;
        for(int x:a) for(int s=t;s>=x;s--) if(dp[s-x]) dp[s]=true;
        System.out.println(dp[t]?"true":"false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); a=d[1:1+d[0]]; tot=sum(a)
if tot%2: print("false"); sys.exit(0)
t=tot//2; dp=[False]*(t+1); dp[0]=True
for x in a:
    for s in range(t,x-1,-1):
        if dp[s-x]: dp[s]=True
print("true" if dp[t] else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_09", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 9, globalNumber = 103,
    title = "Longest Palindromic Substring", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Expand around centre",
    problemDescription = "Find the longest palindromic substring inside s.",
    approach = "Treat every index i as an odd-length center `(i, i)` and even-length center `(i, i + 1)`, expanding outward while `s[l] == s[r]` in O(1) space.",
    algorithmSteps = listOf(
      "Keep bestStart = 0, bestLen = 1.",
      "For each center i = 0..n-1: expand(i, i) and expand(i, i+1).",
      "Return s.substring(bestStart, bestStart + bestLen)."
    ),
    sampleInput = "babad", expectedOutput = "bab",
    explanation = "Center i=1 expands to 'bab' (length 3); center i=2 yields 'aba' of equal length 3.",
    timeComplexity = "O(n^2)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int main(void){
    char s[500]; scanf("%s",s); int n=strlen(s), bl=0, blen=1;
    for(int i=0;i<n;i++) for(int k=0;k<2;k++){
        int l=i,r=i+k; while(l>=0&&r<n&&s[l]==s[r]){ if(r-l+1>blen){blen=r-l+1;bl=l;} l--;r++; }
    }
    printf("%.*s\n",blen,s+bl); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
using namespace std;
int main(){
    string s; cin>>s; int n=s.size(), bl=0, blen=1;
    for(int i=0;i<n;++i) for(int k=0;k<2;++k){
        int l=i,r=i+k; while(l>=0&&r<n&&s[l]==s[r]){ if(r-l+1>blen){blen=r-l+1;bl=l;} --l;++r; }
    }
    cout<<s.substr(bl,blen)<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); String s=sc.next(); int n=s.length(), bl=0, blen=1;
        for(int i=0;i<n;i++) for(int k=0;k<2;k++){
            int l=i,r=i+k; while(l>=0&&r<n&&s.charAt(l)==s.charAt(r)){ if(r-l+1>blen){blen=r-l+1;bl=l;} l--;r++; }
        }
        System.out.println(s.substring(bl,bl+blen));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s=sys.stdin.read().strip(); bl,blen=0,1
for i in range(len(s)):
    for k in (0,1):
        l,r=i,i+k
        while l>=0 and r<len(s) and s[l]==s[r]:
            if r-l+1>blen: blen=r-l+1; bl=l
            l-=1; r+=1
print(s[bl:bl+blen])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_10", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 10, globalNumber = 104,
    title = "Decode Ways", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "1 or 2 digit choices",
    problemDescription = "Count ways to decode a digit string where 'A'=1..'Z'=26 (leading zero '0' cannot stand alone).",
    approach = "dp[i] = ways to decode suffix s[i..]. Single digit `s[i] != '0'` adds `dp[i+1]`; valid two digits `10..26` adds `dp[i+2]`.",
    algorithmSteps = listOf(
      "Set next1 = 1, next2 = 0 (walking right-to-left).",
      "For i = n-1 down to 0: cur = (s[i]=='0') ? 0 : next1; if two-digit s[i..i+1] in 10..26 add next2.",
      "Shift next2 = next1; next1 = cur."
    ),
    sampleInput = "226", expectedOutput = "3",
    explanation = "226 decodes as (2,2,6) BBF, (22,6) VF, or (2,26) BZ -> 3 ways.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int main(void){
    char s[200]; scanf("%s",s); int n=strlen(s), n1=1, n2=0;
    for(int i=n-1;i>=0;i--){
        int cur = (s[i]=='0') ? 0 : n1;
        if(i+1<n && (s[i]=='1' || (s[i]=='2' && s[i+1]<='6'))) cur += n2;
        n2=n1; n1=cur;
    }
    printf("%d\n",n1); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
using namespace std;
int main(){
    string s; cin>>s; int n=s.size(), n1=1, n2=0;
    for(int i=n-1;i>=0;--i){
        int cur=(s[i]=='0')?0:n1;
        if(i+1<n && (s[i]=='1'||(s[i]=='2'&&s[i+1]<='6'))) cur+=n2;
        n2=n1; n1=cur;
    }
    cout<<n1<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); String s=sc.next(); int n=s.length(), n1=1, n2=0;
        for(int i=n-1;i>=0;i--){
            int cur=(s.charAt(i)=='0')?0:n1;
            if(i+1<n && (s.charAt(i)=='1'||(s.charAt(i)=='2'&&s.charAt(i+1)<='6'))) cur+=n2;
            n2=n1; n1=cur;
        }
        System.out.println(n1);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s=sys.stdin.read().strip(); n1,n2=1,0
for i in range(len(s)-1,-1,-1):
    cur = 0 if s[i]=='0' else n1
    if i+1<len(s) and 10<=int(s[i:i+2])<=26: cur+=n2
    n1,n2=cur,n1
print(n1)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_11", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 11, globalNumber = 105,
    title = "Maximum Product Subarray", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Track max & min",
    problemDescription = "Find the contiguous subarray within nums (which may contain negative integers and zeroes) that has the largest product.",
    approach = "Because multiplying by a negative flips the minimum negative product into a maximum positive product, track BOTH `curMax` and `curMin` ending at i.",
    algorithmSteps = listOf(
      "Init curMax = curMin = best = nums[0].",
      "For each x from index 1: compute candidates (x, curMax * x, curMin * x).",
      "Update curMax = max(candidates), curMin = min(candidates), best = max(best, curMax)."
    ),
    sampleInput = "4\n2 3 -2 4", expectedOutput = "6",
    explanation = "Subarray [2, 3] yields maximum product 6.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,x; scanf("%d %d",&n,&x); int cmx=x,cmn=x,best=x;
    for(int i=1;i<n;i++){
        scanf("%d",&x);
        if(x<0){int t=cmx;cmx=cmn;cmn=t;}
        cmx=(x>cmx*x)?x:cmx*x; cmn=(x<cmn*x)?x:cmn*x;
        if(cmx>best) best=cmx;
    }
    printf("%d\n",best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
using namespace std;
int main(){
    int n,x; cin>>n>>x; int cmx=x,cmn=x,best=x;
    for(int i=1;i<n;++i){ cin>>x; if(x<0) swap(cmx,cmn); cmx=max(x,cmx*x); cmn=min(x,cmn*x); best=max(best,cmx); }
    cout<<best<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt(),cmx=sc.nextInt(),cmn=cmx,best=cmx;
        for(int i=1;i<n;i++){int x=sc.nextInt();if(x<0){int t=cmx;cmx=cmn;cmn=t;} cmx=Math.max(x,cmx*x); cmn=Math.min(x,cmn*x); best=Math.max(best,cmx);}
        System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); a=d[1:1+d[0]]
cmx=cmn=best=a[0]
for x in a[1:]:
    if x<0: cmx,cmn=cmn,cmx
    cmx=max(x,cmx*x); cmn=min(x,cmn*x); best=max(best,cmx)
print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_12", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 12, globalNumber = 106,
    title = "Edit Distance", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Insert/delete/replace 2D DP",
    problemDescription = "Compute minimum operations (insert, delete, replace a character) required to transform word1 into word2.",
    approach = "2D DP table dp[i][j] = edit distance between w1[0..i) and w2[0..j). If w1[i-1] == w2[j-1] take dp[i-1][j-1], else 1 + min(dp[i-1][j], dp[i][j-1], dp[i-1][j-1]).",
    algorithmSteps = listOf(
      "Base cases: dp[i][0] = i, dp[0][j] = j.",
      "For i = 1..m, j = 1..n: equal chars cost 0 extra (dp[i-1][j-1]); mismatch takes 1 + min(delete, insert, replace).",
      "Return dp[m][n]."
    ),
    sampleInput = "horse ros", expectedOutput = "3",
    explanation = "horse -> rorse (replace h->r) -> rose (delete r) -> ros (delete e).",
    timeComplexity = "O(m * n)", spaceComplexity = "O(m * n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int min3(int a,int b,int c){int m=a<b?a:b; return m<c?m:c;}
int main(void){
    char a[100],b[100]; scanf("%s %s",a,b); int m=strlen(a),n=strlen(b),dp[101][101];
    for(int i=0;i<=m;i++) dp[i][0]=i; for(int j=0;j<=n;j++) dp[0][j]=j;
    for(int i=1;i<=m;i++) for(int j=1;j<=n;j++)
        dp[i][j]=(a[i-1]==b[j-1])?dp[i-1][j-1]:1+min3(dp[i-1][j],dp[i][j-1],dp[i-1][j-1]);
    printf("%d\n",dp[m][n]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <string>
#include <vector>
using namespace std;
int main(){
    string a,b;cin>>a>>b;int m=a.size(),n=b.size();vector<vector<int>> dp(m+1,vector<int>(n+1));
    for(int i=0;i<=m;++i)dp[i][0]=i; for(int j=0;j<=n;++j)dp[0][j]=j;
    for(int i=1;i<=m;++i) for(int j=1;j<=n;++j)
        dp[i][j]=(a[i-1]==b[j-1])?dp[i-1][j-1]:1+min({dp[i-1][j],dp[i][j-1],dp[i-1][j-1]});
    cout<<dp[m][n]<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);String a=sc.next(),b=sc.next();int m=a.length(),n=b.length();
        int[][] dp=new int[m+1][n+1];
        for(int i=0;i<=m;i++)dp[i][0]=i; for(int j=0;j<=n;j++)dp[0][j]=j;
        for(int i=1;i<=m;i++) for(int j=1;j<=n;j++)
            dp[i][j]=(a.charAt(i-1)==b.charAt(j-1))?dp[i-1][j-1]:1+Math.min(dp[i-1][j-1],Math.min(dp[i-1][j],dp[i][j-1]));
        System.out.println(dp[m][n]);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
a,b=sys.stdin.read().split()[:2]; m,n=len(a),len(b)
dp=[[0]*(n+1) for _ in range(m+1)]
for i in range(m+1): dp[i][0]=i
for j in range(n+1): dp[0][j]=j
for i in range(1,m+1):
    for j in range(1,n+1):
        dp[i][j]=dp[i-1][j-1] if a[i-1]==b[j-1] else 1+min(dp[i-1][j],dp[i][j-1],dp[i-1][j-1])
print(dp[m][n])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_13", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 13, globalNumber = 107,
    title = "0/1 Knapsack", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Take or leave item",
    problemDescription = "Given n items with weights wt[i] and values val[i] plus capacity W, maximize total value without exceeding W (each item taken at most once).",
    approach = "1D rolling knapsack: dp[w] holds best value for capacity w. Loop over each item and update `w` BACKWARDS from `W` down to `wt[i]`: `dp[w] = max(dp[w], val[i] + dp[w - wt[i]])`.",
    algorithmSteps = listOf(
      "Create dp[W + 1] = 0.",
      "For each item (wt, val): for w = W down to wt set dp[w] = max(dp[w], val + dp[w - wt]).",
      "Return dp[W]."
    ),
    sampleInput = "3 50\n10 20 30\n60 100 120", expectedOutput = "220",
    explanation = "Taking items of weights 20 and 30 fits capacity 50 with optimal value 100 + 120 = 220.",
    timeComplexity = "O(n * W)", spaceComplexity = "O(W)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,W,wt[100],val[100],dp[1001]={0}; scanf("%d %d",&n,&W);
    for(int i=0;i<n;i++)scanf("%d",&wt[i]); for(int i=0;i<n;i++)scanf("%d",&val[i]);
    for(int i=0;i<n;i++) for(int w=W;w>=wt[i];w--) if(val[i]+dp[w-wt[i]]>dp[w]) dp[w]=val[i]+dp[w-wt[i]];
    printf("%d\n",dp[W]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n,W;cin>>n>>W;vector<int> wt(n),val(n),dp(W+1,0);
    for(int& x:wt)cin>>x; for(int& x:val)cin>>x;
    for(int i=0;i<n;++i) for(int w=W;w>=wt[i];--w) dp[w]=max(dp[w],val[i]+dp[w-wt[i]]);
    cout<<dp[W]<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt(),W=sc.nextInt();int[] wt=new int[n],val=new int[n],dp=new int[W+1];
        for(int i=0;i<n;i++)wt[i]=sc.nextInt(); for(int i=0;i<n;i++)val[i]=sc.nextInt();
        for(int i=0;i<n;i++) for(int w=W;w>=wt[i];w--) dp[w]=Math.max(dp[w],val[i]+dp[w-wt[i]]);
        System.out.println(dp[W]);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n,W=d[0],d[1]
wt,val=d[2:2+n],d[2+n:2+2*n]; dp=[0]*(W+1)
for i in range(n):
    for w in range(W,wt[i]-1,-1): dp[w]=max(dp[w],val[i]+dp[w-wt[i]])
print(dp[W])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_11_14", topicId = "dynamic_programming", topicOrder = 11, numberInTopic = 14, globalNumber = 108,
    title = "Burst Balloons", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Interval DP",
    problemDescription = "Given n balloons with coin values (padded with 1 on both sides), burst them all to maximize coins earned where bursting balloon i yields left * nums[i] * right.",
    approach = "Interval DP in reverse: think about which balloon `k` is burst LAST inside open interval `(l, r)`. Because `k` is last inside `(l, r)`, its neighbors at burst time are fixed as `a[l]` and `a[r]`, cleanly decoupling subproblems `dp[l][k]` and `dp[k][r]`!",
    algorithmSteps = listOf(
      "Pad array with 1 at start and end -> length N = n + 2.",
      "Iterate gap length from 2 to N - 1; for each l, r = l + len:",
      "dp[l][r] = max over k in (l+1..r-1) of a[l]*a[k]*a[r] + dp[l][k] + dp[k][r].",
      "Return dp[0][N - 1]."
    ),
    sampleInput = "4\n3 1 5 8", expectedOutput = "167",
    explanation = "Bursting 1 -> 5 -> 3 -> 8 yields 15 + 120 + 24 + 8 = 167 coins.",
    timeComplexity = "O(n^3)", spaceComplexity = "O(n^2)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,a[60],dp[60][60]={0}; scanf("%d",&n); a[0]=a[n+1]=1;
    for(int i=1;i<=n;i++) scanf("%d",&a[i]);
    for(int len=2;len<=n+1;len++) for(int l=0;l+len<=n+1;l++){
        int r=l+len;
        for(int k=l+1;k<r;k++){
            int v=a[l]*a[k]*a[r]+dp[l][k]+dp[k][r];
            if(v>dp[l][r]) dp[l][r]=v;
        }
    }
    printf("%d\n",dp[0][n+1]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n;cin>>n;vector<int> a(n+2,1);for(int i=1;i<=n;++i)cin>>a[i];
    vector<vector<int>> dp(n+2,vector<int>(n+2,0));
    for(int len=2;len<=n+1;++len) for(int l=0;l+len<=n+1;++l){
        int r=l+len;
        for(int k=l+1;k<r;++k) dp[l][r]=max(dp[l][r], a[l]*a[k]*a[r]+dp[l][k]+dp[k][r]);
    }
    cout<<dp[0][n+1]<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[] a=new int[n+2];a[0]=a[n+1]=1;
        for(int i=1;i<=n;i++)a[i]=sc.nextInt();
        int[][] dp=new int[n+2][n+2];
        for(int len=2;len<=n+1;len++) for(int l=0;l+len<=n+1;l++){
            int r=l+len;
            for(int k=l+1;k<r;k++) dp[l][r]=Math.max(dp[l][r],a[l]*a[k]*a[r]+dp[l][k]+dp[k][r]);
        }
        System.out.println(dp[0][n+1]);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=[1]+d[1:1+n]+[1]
dp=[[0]*(n+2) for _ in range(n+2)]
for ln in range(2,n+2):
    for l in range(0,n+2-ln):
        r=l+ln
        dp[l][r]=max(a[l]*a[k]*a[r]+dp[l][k]+dp[k][r] for k in range(l+1,r))
print(dp[0][n+1])""".trimIndent()
    )
  )
)
