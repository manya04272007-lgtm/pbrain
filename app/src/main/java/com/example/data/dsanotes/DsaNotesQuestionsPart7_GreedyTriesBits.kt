package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty

internal val dsaQuestionsGreedyAndTriesBits: List<DsaInterviewQuestion> = listOf(
  // ==================== 12. Greedy & Intervals (7) ====================
  DsaInterviewQuestion(
    id = "q_12_01", topicId = "greedy_intervals", topicOrder = 12, numberInTopic = 1, globalNumber = 109,
    title = "Jump Game (I & II)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Track farthest reach",
    problemDescription = "Determine if index n - 1 is reachable (Jump Game I) and find the minimum number of jumps (Jump Game II) where nums[i] is max jump length.",
    approach = "Greedy BFS layers: track `farthest = max(farthest, i + nums[i])`. When `i` reaches current jump boundary `curEnd`, increment `jumps++` and set `curEnd = farthest`.",
    algorithmSteps = listOf(
      "Init farthest = 0, curEnd = 0, jumps = 0.",
      "Loop i = 0..n-2: if i > farthest return unreachable; farthest = max(farthest, i + nums[i]).",
      "If i == curEnd: jumps++; curEnd = farthest."
    ),
    sampleInput = "5\n2 3 1 1 4", expectedOutput = "CanReach=true MinJumps=2",
    explanation = "Jump 0->1 (2->3), then 1->4 (reaching index 4) takes 2 jumps.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,a[200]; scanf("%d",&n); for(int i=0;i<n;i++)scanf("%d",&a[i]);
    int far=0,end=0,jumps=0;
    for(int i=0;i<n-1;i++){
        if(i>far){printf("CanReach=false MinJumps=-1\n");return 0;}
        if(i+a[i]>far) far=i+a[i];
        if(i==end){jumps++; end=far;}
    }
    printf("CanReach=%s MinJumps=%d\n", far>=n-1?"true":"false", far>=n-1?jumps:-1); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n;cin>>n;vector<int> a(n);for(int& x:a)cin>>x;
    int far=0,end=0,jumps=0;
    for(int i=0;i<n-1;++i){
        if(i>far){cout<<"CanReach=false MinJumps=-1\n";return 0;}
        far=max(far,i+a[i]); if(i==end){++jumps;end=far;}
    }
    cout<<"CanReach="<<(far>=n-1?"true":"false")<<" MinJumps="<<(far>=n-1?jumps:-1)<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[] a=new int[n];
        for(int i=0;i<n;i++)a[i]=sc.nextInt();
        int far=0,end=0,jumps=0;
        for(int i=0;i<n-1;i++){
            if(i>far){System.out.println("CanReach=false MinJumps=-1");return;}
            far=Math.max(far,i+a[i]); if(i==end){jumps++;end=far;}
        }
        System.out.println("CanReach="+(far>=n-1)+" MinJumps="+(far>=n-1?jumps:-1));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n,a=d[0],d[1:1+d[0]]
far=end=jumps=0; ok=True
for i in range(n-1):
    if i>far: ok=False; break
    far=max(far,i+a[i])
    if i==end: jumps+=1; end=far
ok=ok and far>=n-1
print(f"CanReach={'true' if ok else 'false'} MinJumps={jumps if ok else -1}")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_12_02", topicId = "greedy_intervals", topicOrder = 12, numberInTopic = 2, globalNumber = 110,
    title = "Gas Station", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Reset start when tank < 0",
    problemDescription = "Find the unique starting gas station index to complete a circular tour (or -1 if total gas < total cost).",
    approach = "If sum(gas) < sum(cost), no circuit is possible (-1). Otherwise scan greedily: add `gas[i] - cost[i]` to `tank`; whenever `tank < 0`, reset `start = i + 1` and `tank = 0`.",
    algorithmSteps = listOf(
      "Track totalDiff = 0, tank = 0, start = 0.",
      "For i = 0..n-1: d = gas[i] - cost[i]; totalDiff += d; tank += d.",
      "If tank < 0 set start = i + 1, tank = 0.",
      "Return totalDiff >= 0 ? start : -1."
    ),
    sampleInput = "5\n1 2 3 4 5\n3 4 5 1 2", expectedOutput = "3",
    explanation = "Stations 0..2 leave negative tank; starting at index 3 (+3, +3, -2, -2, -2) completes full loop.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,g[200],c[200],tot=0,tank=0,st=0; scanf("%d",&n);
    for(int i=0;i<n;i++)scanf("%d",&g[i]); for(int i=0;i<n;i++)scanf("%d",&c[i]);
    for(int i=0;i<n;i++){int d=g[i]-c[i]; tot+=d; tank+=d; if(tank<0){st=i+1; tank=0;}}
    printf("%d\n", tot>=0?st:-1); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n,tot=0,tank=0,st=0;cin>>n;vector<int> g(n),c(n);
    for(int& x:g)cin>>x; for(int& x:c)cin>>x;
    for(int i=0;i<n;++i){int d=g[i]-c[i];tot+=d;tank+=d;if(tank<0){st=i+1;tank=0;}}
    cout<<(tot>=0?st:-1)<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt(),tot=0,tank=0,st=0;int[] g=new int[n],c=new int[n];
        for(int i=0;i<n;i++)g[i]=sc.nextInt(); for(int i=0;i<n;i++)c[i]=sc.nextInt();
        for(int i=0;i<n;i++){int d=g[i]-c[i];tot+=d;tank+=d;if(tank<0){st=i+1;tank=0;}}
        System.out.println(tot>=0?st:-1);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; g,c=d[1:1+n],d[1+n:1+2*n]
tot=tank=st=0
for i in range(n):
    diff=g[i]-c[i]; tot+=diff; tank+=diff
    if tank<0: st=i+1; tank=0
print(st if tot>=0 else -1)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_12_03", topicId = "greedy_intervals", topicOrder = 12, numberInTopic = 3, globalNumber = 111,
    title = "Merge Intervals", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Sort by start, merge overlaps",
    problemDescription = "Merge all overlapping [start, end] intervals and return non-overlapping intervals covering the exact same ranges.",
    approach = "Sort intervals by start time ascending. Append first interval; for each next interval, merge into last if `next.start <= last.end`, else append fresh.",
    algorithmSteps = listOf(
      "Sort intervals by start ascending.",
      "Loop each [s, e]: if merged empty or s > merged.back().end add [s, e].",
      "Else extend merged.back().end = max(merged.back().end, e)."
    ),
    sampleInput = "4\n1 3\n2 6\n8 10\n15 18", expectedOutput = "[1,6] [8,10] [15,18]",
    explanation = "[1,3] and [2,6] overlap since 2 <= 3, merging into [1,6].",
    timeComplexity = "O(n log n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct{int s,e;} Iv;
int cmp(const void* a,const void* b){return ((const Iv*)a)->s-((const Iv*)b)->s;}
int main(void){
    int n;scanf("%d",&n);Iv a[100],m[100];for(int i=0;i<n;i++)scanf("%d %d",&a[i].s,&a[i].e);
    qsort(a,n,sizeof(Iv),cmp);int cnt=0;
    for(int i=0;i<n;i++){if(cnt==0||a[i].s>m[cnt-1].e)m[cnt++]=a[i];else if(a[i].e>m[cnt-1].e)m[cnt-1].e=a[i].e;}
    for(int i=0;i<cnt;i++)printf("[%d,%d]%s",m[i].s,m[i].e,i+1==cnt?"\n":" "); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n;cin>>n;vector<pair<int,int>> a(n),m;for(auto& p:a)cin>>p.first>>p.second;
    sort(a.begin(),a.end());
    for(auto& p:a){if(m.empty()||p.first>m.back().second)m.push_back(p);else m.back().second=max(m.back().second,p.second);}
    for(size_t i=0;i<m.size();++i)cout<<"["<<m[i].first<<","<<m[i].second<<"]"<<(i+1==m.size()?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[][] a=new int[n][2];
        for(int i=0;i<n;i++){a[i][0]=sc.nextInt();a[i][1]=sc.nextInt();}
        Arrays.sort(a,Comparator.comparingInt(x->x[0]));
        List<int[]> m=new ArrayList<>();
        for(int[] p:a){if(m.isEmpty()||p[0]>m.get(m.size()-1)[1])m.add(p);else m.get(m.size()-1)[1]=Math.max(m.get(m.size()-1)[1],p[1]);}
        StringBuilder sb=new StringBuilder();for(int i=0;i<m.size();i++){if(i>0)sb.append(' ');sb.append("["+m.get(i)[0]+","+m.get(i)[1]+"]");}
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]
iv=sorted((d[1+2*i],d[2+2*i]) for i in range(n)); m=[]
for s,e in iv:
    if not m or s>m[-1][1]: m.append([s,e])
    else: m[-1][1]=max(m[-1][1],e)
print(" ".join(f"[{s},{e}]" for s,e in m))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_12_04", topicId = "greedy_intervals", topicOrder = 12, numberInTopic = 4, globalNumber = 112,
    title = "Insert Interval", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Before / overlap / after",
    problemDescription = "Insert a new interval [newStart, newEnd] into a sorted non-overlapping list of intervals and merge if necessary in O(n) time.",
    approach = "Three linear phases: (1) emit intervals ending strictly before `newStart`, (2) expand `[newStart, newEnd]` across all overlapping intervals (`cur.start <= newEnd`), (3) emit `newInterval` then all remaining intervals.",
    algorithmSteps = listOf(
      "While i < n && iv[i].end < newIv.start add iv[i++].",
      "While i < n && iv[i].start <= newIv.end: merge min start, max end, i++.",
      "Add merged newIv, then append remaining iv[i..n-1]."
    ),
    sampleInput = "5 4 8\n1 2\n3 5\n6 7\n8 10\n12 16", expectedOutput = "[1,2] [3,10] [12,16]",
    explanation = "[4,8] absorbs [3,5], [6,7], [8,10] into [3,10] while keeping [1,2] and [12,16] intact.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,ns,ne,s[100],e[100]; scanf("%d %d %d",&n,&ns,&ne);
    for(int i=0;i<n;i++) scanf("%d %d",&s[i],&e[i]);
    int i=0, first=1;
    while(i<n && e[i]<ns){printf("%s[%d,%d]",first?"":" ",s[i],e[i]);first=0;i++;}
    while(i<n && s[i]<=ne){if(s[i]<ns)ns=s[i]; if(e[i]>ne)ne=e[i]; i++;}
    printf("%s[%d,%d]",first?"":" ",ns,ne);
    while(i<n){printf(" [%d,%d]",s[i],e[i]);i++;}
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n,ns,ne;cin>>n>>ns>>ne;vector<pair<int,int>> a(n),res;
    for(auto& p:a)cin>>p.first>>p.second;
    int i=0;
    while(i<n && a[i].second<ns) res.push_back(a[i++]);
    while(i<n && a[i].first<=ne){ns=min(ns,a[i].first);ne=max(ne,a[i].second);++i;}
    res.push_back({ns,ne});
    while(i<n) res.push_back(a[i++]);
    for(size_t k=0;k<res.size();++k)cout<<"["<<res[k].first<<","<<res[k].second<<"]"<<(k+1==res.size()?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt(),ns=sc.nextInt(),ne=sc.nextInt();
        int[][] a=new int[n][2];for(int i=0;i<n;i++){a[i][0]=sc.nextInt();a[i][1]=sc.nextInt();}
        List<int[]> res=new ArrayList<>();int i=0;
        while(i<n&&a[i][1]<ns)res.add(a[i++]);
        while(i<n&&a[i][0]<=ne){ns=Math.min(ns,a[i][0]);ne=Math.max(ne,a[i][1]);i++;}
        res.add(new int[]{ns,ne});while(i<n)res.add(a[i++]);
        StringBuilder sb=new StringBuilder();for(int k=0;k<res.size();k++){if(k>0)sb.append(' ');sb.append("["+res.get(k)[0]+","+res.get(k)[1]+"]");}
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n,ns,ne=d[0],d[1],d[2]
iv=[(d[3+2*i],d[4+2*i]) for i in range(n)]; res=[]; i=0
while i<n and iv[i][1]<ns: res.append(iv[i]); i+=1
while i<n and iv[i][0]<=ne: ns=min(ns,iv[i][0]); ne=max(ne,iv[i][1]); i+=1
res.append((ns,ne))
while i<n: res.append(iv[i]); i+=1
print(" ".join(f"[{s},{e}]" for s,e in res))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_12_05", topicId = "greedy_intervals", topicOrder = 12, numberInTopic = 5, globalNumber = 113,
    title = "Non-overlapping Intervals", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Sort by end",
    problemDescription = "Find the minimum number of intervals to remove so the remaining intervals are non-overlapping.",
    approach = "Sort intervals by END time ascending. Keep the interval that finishes earliest (`lastEnd`); if the next interval has `start < lastEnd`, remove it (`removals++`).",
    algorithmSteps = listOf(
      "Sort intervals by end ascending.",
      "Set prevEnd = iv[0].end, removals = 0.",
      "For i = 1..n-1: if iv[i].start < prevEnd removals++ else prevEnd = iv[i].end."
    ),
    sampleInput = "4\n1 2\n2 3\n3 4\n1 3", expectedOutput = "1",
    explanation = "Removing [1,3] leaves [1,2], [2,3], [3,4] completely conflict-free.",
    timeComplexity = "O(n log n)", spaceComplexity = "O(1) extra",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct{int s,e;} Iv;
int cmp(const void* a,const void* b){return ((const Iv*)a)->e-((const Iv*)b)->e;}
int main(void){
    int n;scanf("%d",&n);Iv a[100];for(int i=0;i<n;i++)scanf("%d %d",&a[i].s,&a[i].e);
    qsort(a,n,sizeof(Iv),cmp);int end=a[0].e,rem=0;
    for(int i=1;i<n;i++) if(a[i].s<end)rem++; else end=a[i].e;
    printf("%d\n",rem); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n;cin>>n;vector<pair<int,int>> a(n);for(auto& p:a)cin>>p.first>>p.second;
    sort(a.begin(),a.end(),[](auto& x,auto& y){return x.second<y.second;});
    int end=a[0].second,rem=0;
    for(int i=1;i<n;++i) if(a[i].first<end)++rem; else end=a[i].second;
    cout<<rem<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[][] a=new int[n][2];
        for(int i=0;i<n;i++){a[i][0]=sc.nextInt();a[i][1]=sc.nextInt();}
        Arrays.sort(a,Comparator.comparingInt(x->x[1]));
        int end=a[0][1],rem=0; for(int i=1;i<n;i++) if(a[i][0]<end)rem++; else end=a[i][1];
        System.out.println(rem);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]
iv=sorted(((d[1+2*i],d[2+2*i]) for i in range(n)), key=lambda x:x[1])
end=iv[0][1]; rem=0
for s,e in iv[1:]:
    if s<end: rem+=1
    else: end=e
print(rem)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_12_06", topicId = "greedy_intervals", topicOrder = 12, numberInTopic = 6, globalNumber = 114,
    title = "Meeting Rooms II", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Min-heap of end times",
    problemDescription = "Given meeting intervals [start, end], find the minimum number of conference rooms required simultaneously.",
    approach = "Sort meetings by start time and keep a Min-Heap of occupied rooms' end times. Whenever `heap.peek() <= meeting.start`, reuse that room (pop), then push `meeting.end`. Heap size is rooms needed.",
    algorithmSteps = listOf(
      "Sort meetings by start ascending.",
      "For each [s, e]: if minHeap not empty and minHeap.peek() <= s pop it.",
      "Push e into minHeap; return minHeap.size()."
    ),
    sampleInput = "3\n0 30\n5 10\n15 20", expectedOutput = "2",
    explanation = "[0,30] and [5,10] overlap -> 2 rooms; [15,20] reuses the room freed at time 10.",
    timeComplexity = "O(n log n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int cmp(const void* a,const void* b){return *(int*)a-*(int*)b;}
int main(void){
    int n,st[100],en[100]; scanf("%d",&n); for(int i=0;i<n;i++)scanf("%d %d",&st[i],&en[i]);
    qsort(st,n,sizeof(int),cmp); qsort(en,n,sizeof(int),cmp);
    int rooms=0, best=0, s=0, e=0;
    while(s<n){ if(st[s]<en[e]){rooms++; s++; if(rooms>best)best=rooms;} else {rooms--; e++;} }
    printf("%d\n",best); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <functional>
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n;cin>>n;vector<pair<int,int>> m(n);for(auto& p:m)cin>>p.first>>p.second;
    sort(m.begin(),m.end());
    priority_queue<int,vector<int>,greater<int>> pq;
    for(auto& p:m){ if(!pq.empty()&&pq.top()<=p.first)pq.pop(); pq.push(p.second); }
    cout<<pq.size()<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[][] m=new int[n][2];
        for(int i=0;i<n;i++){m[i][0]=sc.nextInt();m[i][1]=sc.nextInt();}
        Arrays.sort(m,Comparator.comparingInt(a->a[0]));
        PriorityQueue<Integer> pq=new PriorityQueue<>();
        for(int[] x:m){if(!pq.isEmpty()&&pq.peek()<=x[0])pq.poll(); pq.offer(x[1]);}
        System.out.println(pq.size());
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
d=list(map(int,sys.stdin.read().split())); n=d[0]
iv=sorted((d[1+2*i],d[2+2*i]) for i in range(n)); h=[]
for s,e in iv:
    if h and h[0]<=s: heapq.heappop(h)
    heapq.heappush(h,e)
print(len(h))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_12_07", topicId = "greedy_intervals", topicOrder = 12, numberInTopic = 7, globalNumber = 115,
    title = "Partition Labels", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Last occurrence index",
    problemDescription = "Partition string s into as many pieces as possible so each letter appears in at most one piece, returning piece lengths.",
    approach = "Precompute `last[c]` = final index of each character. Scan with `start = 0, end = 0`; extend `end = max(end, last[s[i]])`. Whenever `i == end`, cut a partition of length `end - start + 1` and advance `start = i + 1`.",
    algorithmSteps = listOf(
      "Record lastIndex[c] for every char in s.",
      "Set start = 0, end = 0.",
      "For i = 0..n-1: end = max(end, lastIndex[s[i]]); if i == end emit (end - start + 1), start = i + 1."
    ),
    sampleInput = "ababcbacadefegdehijhklij", expectedOutput = "9 7 8",
    explanation = "Greedy furthest-end extension closes pieces at indices 8, 15, and 23 -> lengths 9, 7, 8.",
    timeComplexity = "O(n)", spaceComplexity = "O(1) 26 letters",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    char s[500]; scanf("%s",s); int last[26]={0};
    for(int i=0;s[i];i++) last[s[i]-'a']=i;
    int st=0,en=0,first=1;
    for(int i=0;s[i];i++){
        if(last[s[i]-'a']>en) en=last[s[i]-'a'];
        if(i==en){ printf("%s%d",first?"":" ",en-st+1); first=0; st=i+1; }
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <string>
using namespace std;
int main(){
    string s;cin>>s;int last[26]={0};
    for(int i=0;i<(int)s.size();++i) last[s[i]-'a']=i;
    int st=0,en=0;bool first=true;
    for(int i=0;i<(int)s.size();++i){en=max(en,last[s[i]-'a']);if(i==en){cout<<(first?"":" ")<<en-st+1;first=false;st=i+1;}}
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);String s=sc.next();int[] last=new int[26];
        for(int i=0;i<s.length();i++)last[s.charAt(i)-'a']=i;
        int st=0,en=0;StringBuilder sb=new StringBuilder();
        for(int i=0;i<s.length();i++){en=Math.max(en,last[s.charAt(i)-'a']);if(i==en){if(sb.length()>0)sb.append(' ');sb.append(en-st+1);st=i+1;}}
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s=sys.stdin.read().strip(); last={c:i for i,c in enumerate(s)}; st=en=0; res=[]
for i,c in enumerate(s):
    en=max(en,last[c])
    if i==en: res.append(en-st+1); st=i+1
print(*res)""".trimIndent()
    )
  ),

  // ==================== 13. Tries, Bits & Math (8) ====================
  DsaInterviewQuestion(
    id = "q_13_01", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 1, globalNumber = 116,
    title = "Implement Trie (Prefix Tree)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Insert / search / startsWith",
    problemDescription = "Implement a Trie supporting insert(word), search(word) exact match, and startsWith(prefix) prefix match.",
    approach = "Each TrieNode holds `children[26]` and `isEnd`. `insert` allocates missing nodes along the path and sets `isEnd = true`; `search` verifies `node != null && node.isEnd`; `startsWith` verifies `node != null`.",
    algorithmSteps = listOf(
      "Define TrieNode with 26 child pointers and boolean isEnd.",
      "insert(w): walk/allocate children; set cur.isEnd = true.",
      "search(w): walk children; return cur != null && cur.isEnd.",
      "startsWith(p): walk children; return cur != null."
    ),
    sampleInput = "4\nINS apple\nSRCH apple\nSRCH app\nPREF app", expectedOutput = "true false true",
    explanation = "After inserting 'apple', exact 'apple' is true, exact 'app' is false, prefix 'app' is true.",
    timeComplexity = "O(L) per op", spaceComplexity = "O(total characters)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
#include <stdbool.h>
typedef struct N{struct N* ch[26]; bool end;} N;
N* mk(void){return calloc(1,sizeof(N));}
void ins(N* r,const char* w){for(int i=0;w[i];i++){int k=w[i]-'a';if(!r->ch[k])r->ch[k]=mk();r=r->ch[k];}r->end=true;}
N* walk(N* r,const char* w){for(int i=0;w[i];i++){r=r->ch[w[i]-'a'];if(!r)return NULL;}return r;}
int main(void){
    int q;scanf("%d",&q);N* root=mk();char op[8],s[50];
    while(q--){scanf("%s %s",op,s);if(op[0]=='I')ins(root,s);else{N* f=walk(root,s);printf("%s ",(op[0]=='S'?(f&&f->end):f!=NULL)?"true":"false");}}
    printf("\n");return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
using namespace std;
struct N{N* ch[26]{}; bool end=false;};
void ins(N* r,const string& w){for(char c:w){if(!r->ch[c-'a'])r->ch[c-'a']=new N();r=r->ch[c-'a'];}r->end=true;}
N* walk(N* r,const string& w){for(char c:w){r=r->ch[c-'a'];if(!r)return nullptr;}return r;}
int main(){
    int q;cin>>q;N* root=new N();string op,s;bool first=true;
    while(q--){cin>>op>>s;if(op=="INS")ins(root,s);else{N* f=walk(root,s);cout<<(first?"":" ")<<((op=="SRCH"?(f&&f->end):f!=nullptr)?"true":"false");first=false;}}
    cout<<"\n";return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    static class N{N[] ch=new N[26];boolean end;}
    static void ins(N r,String w){for(char c:w.toCharArray()){if(r.ch[c-'a']==null)r.ch[c-'a']=new N();r=r.ch[c-'a'];}r.end=true;}
    static N walk(N r,String w){for(char c:w.toCharArray()){r=r.ch[c-'a'];if(r==null)return null;}return r;}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int q=sc.nextInt();N root=new N();StringBuilder sb=new StringBuilder();
        while(q-->0){String op=sc.next(),s=sc.next();if(op.equals("INS"))ins(root,s);else{N f=walk(root,s);if(sb.length()>0)sb.append(' ');sb.append(op.equals("SRCH")?(f!=null&&f.end):(f!=null));}}
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
lines=sys.stdin.read().strip().splitlines(); root={}; out=[]
for ln in lines[1:]:
    op,s=ln.split()
    if op=="INS":
        c=root
        for ch in s: c=c.setdefault(ch,{})
        c["#"]=True
    else:
        c=root; ok=True
        for ch in s:
            if ch not in c: ok=False; break
            c=c[ch]
        out.append("true" if (ok and ("#" in c if op=="SRCH" else True)) else "false")
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_13_02", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 2, globalNumber = 117,
    title = "Design Add and Search Words", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Trie + DFS for '.'",
    problemDescription = "Design a WordDictionary supporting addWord(word) and search(word) where '.' wildcard matches any single letter.",
    approach = "Store words in a Trie. On search(idx, node): for normal letters follow `node.ch[c - 'a']`; on wildcard `'.'`, recursively test all non-null children.",
    algorithmSteps = listOf(
      "Insert words normally into Trie.",
      "dfs(word, idx, node): if idx == word.length return node.isEnd.",
      "If word[idx] == '.' return true if ANY non-null child satisfies dfs(idx + 1).",
      "Else follow child word[idx]."
    ),
    sampleInput = "5\nADD bad\nADD dad\nSRCH pad\nSRCH b..\nSRCH .ad", expectedOutput = "false true true",
    explanation = "Wildcard '.ad' branches through children 'b' and 'd', matching 'bad'/'dad'.",
    timeComplexity = "O(L) exact, O(26^dots * L) wildcard", spaceComplexity = "O(total chars)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
#include <stdbool.h>
typedef struct N{struct N* ch[26]; bool end;} N;
N* mk(void){return calloc(1,sizeof(N));}
void add(N* r,const char* w){for(int i=0;w[i];i++){int k=w[i]-'a';if(!r->ch[k])r->ch[k]=mk();r=r->ch[k];}r->end=true;}
bool srch(N* r,const char* w,int i){
    if(!r) return false; if(!w[i]) return r->end;
    if(w[i]=='.'){for(int k=0;k<26;k++) if(srch(r->ch[k],w,i+1)) return true; return false;}
    return srch(r->ch[w[i]-'a'],w,i+1);
}
int main(void){
    int q;scanf("%d",&q);N* root=mk();char op[8],s[50];
    while(q--){scanf("%s %s",op,s);if(op[0]=='A')add(root,s);else printf("%s ",srch(root,s,0)?"true":"false");}
    printf("\n");return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
using namespace std;
struct N{N* ch[26]{};bool end=false;};
void add(N* r,const string& w){for(char c:w){if(!r->ch[c-'a'])r->ch[c-'a']=new N();r=r->ch[c-'a'];}r->end=true;}
bool srch(N* r,const string& w,size_t i){
    if(!r)return false;if(i==w.size())return r->end;
    if(w[i]=='.'){for(int k=0;k<26;++k)if(srch(r->ch[k],w,i+1))return true;return false;}
    return srch(r->ch[w[i]-'a'],w,i+1);
}
int main(){int q;cin>>q;N* root=new N();string op,s;bool f=true;while(q--){cin>>op>>s;if(op=="ADD")add(root,s);else{cout<<(f?"":" ")<<(srch(root,s,0)?"true":"false");f=false;}}cout<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    static class N{N[] ch=new N[26];boolean end;}
    static void add(N r,String w){for(char c:w.toCharArray()){if(r.ch[c-'a']==null)r.ch[c-'a']=new N();r=r.ch[c-'a'];}r.end=true;}
    static boolean srch(N r,String w,int i){
        if(r==null)return false;if(i==w.length())return r.end;
        if(w.charAt(i)=='.'){for(N nx:r.ch)if(srch(nx,w,i+1))return true;return false;}
        return srch(r.ch[w.charAt(i)-'a'],w,i+1);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int q=sc.nextInt();N root=new N();StringBuilder sb=new StringBuilder();
        while(q-->0){String op=sc.next(),s=sc.next();if(op.equals("ADD"))add(root,s);else{if(sb.length()>0)sb.append(' ');sb.append(srch(root,s,0));}}
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
lines=sys.stdin.read().strip().splitlines(); root={}; out=[]
def srch(node,w,i):
    if i==len(w): return "#" in node
    if w[i]=='.': return any(k!="#" and srch(nx,w,i+1) for k,nx in node.items())
    return w[i] in node and srch(node[w[i]],w,i+1)
for ln in lines[1:]:
    op,s=ln.split()
    if op=="ADD":
        c=root
        for ch in s: c=c.setdefault(ch,{})
        c["#"]=True
    else: out.append("true" if srch(root,s,0) else "false")
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_13_03", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 3, globalNumber = 118,
    title = "Word Search II", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Trie + grid backtracking",
    problemDescription = "Find all dictionary words simultaneously present on an m x n character board via adjacent horizontal/vertical paths without reusing cells.",
    approach = "Insert all words into a Trie, then run a single DFS sweep from each grid cell pruning immediately whenever no Trie child matches `board[r][c]`. Clear `node.word = null` upon collecting to prevent duplicate matches.",
    algorithmSteps = listOf(
      "Build Trie from words storing full word string on terminal nodes.",
      "For each cell (r, c), launch DFS following matching Trie child edges.",
      "When child.word != null collect it and clear child.word = null.",
      "Temporarily mark board[r][c] = '#' while exploring 4 neighbors, then restore."
    ),
    sampleInput = "4 4 4\noaan\netae\nihkr\niflv\noath pea eat rain", expectedOutput = "oath eat",
    explanation = "Single Trie-guided board pass discovers both 'oath' and 'eat' while pruning dead prefixes immediately.",
    timeComplexity = "O(R * C * 4 * 3^(L-1)) pruned", spaceComplexity = "O(total word chars)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
typedef struct N{struct N* ch[26]; const char* w;} N;
N* mk(void){return calloc(1,sizeof(N));}
int R,C,W; char b[20][25], words[30][30]; const char* found[30]; int fcnt=0;
void ins(N* r,const char* s){for(int i=0;s[i];i++){int k=s[i]-'a';if(!r->ch[k])r->ch[k]=mk();r=r->ch[k];}r->w=s;}
void dfs(int r,int c,N* n){
    if(r<0||r>=R||c<0||c>=C||b[r][c]=='#') return;
    char ch=b[r][c]; N* nx=n->ch[ch-'a']; if(!nx) return;
    if(nx->w){found[fcnt++]=nx->w; nx->w=NULL;}
    b[r][c]='#'; dfs(r+1,c,nx); dfs(r-1,c,nx); dfs(r,c+1,nx); dfs(r,c-1,nx); b[r][c]=ch;
}
int main(void){
    scanf("%d %d %d",&R,&C,&W); for(int i=0;i<R;i++)scanf("%s",b[i]);
    N* root=mk(); for(int i=0;i<W;i++){scanf("%s",words[i]); ins(root,words[i]);}
    for(int r=0;r<R;r++) for(int c=0;c<C;c++) dfs(r,c,root);
    for(int i=0;i<fcnt;i++) printf("%s%s",found[i],i+1==fcnt?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
struct N{N* ch[26]{}; string w;};
void dfs(vector<string>& b,int r,int c,N* n,vector<string>& out){
    if(r<0||r>=(int)b.size()||c<0||c>=(int)b[0].size()||b[r][c]=='#') return;
    char ch=b[r][c]; N* nx=n->ch[ch-'a']; if(!nx) return;
    if(!nx->w.empty()){out.push_back(nx->w); nx->w.clear();}
    b[r][c]='#'; dfs(b,r+1,c,nx,out); dfs(b,r-1,c,nx,out); dfs(b,r,c+1,nx,out); dfs(b,r,c-1,nx,out); b[r][c]=ch;
}
int main(){
    int R,C,W; cin>>R>>C>>W; vector<string> b(R); for(auto& s:b)cin>>s;
    N* root=new N(); while(W--){string w;cin>>w;N* c=root;for(char ch:w){if(!c->ch[ch-'a'])c->ch[ch-'a']=new N();c=c->ch[ch-'a'];}c->w=w;}
    vector<string> out; for(int r=0;r<R;++r) for(int c=0;c<C;++c) dfs(b,r,c,root,out);
    for(size_t i=0;i<out.size();++i) cout<<out[i]<<(i+1==out.size()?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    static class N{N[] ch=new N[26];String w;}
    static void dfs(char[][] b,int r,int c,N n,List<String> out){
        if(r<0||r>=b.length||c<0||c>=b[0].length||b[r][c]=='#')return;
        char ch=b[r][c]; N nx=n.ch[ch-'a']; if(nx==null)return;
        if(nx.w!=null){out.add(nx.w);nx.w=null;}
        b[r][c]='#'; dfs(b,r+1,c,nx,out); dfs(b,r-1,c,nx,out); dfs(b,r,c+1,nx,out); dfs(b,r,c-1,nx,out); b[r][c]=ch;
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int R=sc.nextInt(),C=sc.nextInt(),W=sc.nextInt();
        char[][] b=new char[R][];for(int i=0;i<R;i++)b[i]=sc.next().toCharArray();
        N root=new N();while(W-->0){String w=sc.next();N c=root;for(char ch:w.toCharArray()){if(c.ch[ch-'a']==null)c.ch[ch-'a']=new N();c=c.ch[ch-'a'];}c.w=w;}
        List<String> out=new ArrayList<>();for(int r=0;r<R;r++)for(int c=0;c<C;c++)dfs(b,r,c,root,out);
        System.out.println(String.join(" ",out));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
t=sys.stdin.read().split(); R,C,W=int(t[0]),int(t[1]),int(t[2])
b=[list(s) for s in t[3:3+R]]; words=t[3+R:3+R+W]; root={}
for w in words:
    c=root
    for ch in w: c=c.setdefault(ch,{})
    c["#"]=w
out=[]
def dfs(r,c,node):
    if r<0 or r>=R or c<0 or c>=C or b[r][c] not in node: return
    ch=b[r][c]; nx=node[ch]
    if "#" in nx: out.append(nx.pop("#"))
    b[r][c]="#"
    dfs(r+1,c,nx); dfs(r-1,c,nx); dfs(r,c+1,nx); dfs(r,c-1,nx)
    b[r][c]=ch
for r in range(R):
    for c in range(C): dfs(r,c,root)
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_13_04", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 4, globalNumber = 119,
    title = "Single Number", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "XOR all",
    problemDescription = "Every integer in nums appears twice except one single element. Find that unique element in O(n) time and O(1) space.",
    approach = "XOR all elements together. Identical pairs cancel (`a ^ a = 0`) and `0 ^ single = single`.",
    algorithmSteps = listOf(
      "Init ans = 0.",
      "For each x in nums: ans ^= x.",
      "Return ans."
    ),
    sampleInput = "5\n4 1 2 1 2", expectedOutput = "4",
    explanation = "4 ^ 1 ^ 2 ^ 1 ^ 2 = 4 ^ (1^1) ^ (2^2) = 4.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){int n,x,ans=0;scanf("%d",&n);while(n--){scanf("%d",&x);ans^=x;}printf("%d\n",ans);return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
int main(){int n,x,ans=0;cin>>n;while(n--){cin>>x;ans^=x;}cout<<ans<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{public static void main(String[] args){Scanner sc=new Scanner(System.in);int n=sc.nextInt(),ans=0;while(n-->0)ans^=sc.nextInt();System.out.println(ans);}}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); ans=0
for x in d[1:1+d[0]]: ans^=x
print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_13_05", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 5, globalNumber = 120,
    title = "Number of 1 Bits / Counting Bits", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "n & (n-1)",
    problemDescription = "Count the number of set '1' bits in integer n (and build DP counts[0..n] using counts[i] = counts[i & (i - 1)] + 1).",
    approach = "Repeatedly clear the lowest set bit via `x &= (x - 1)` until 0 (Number of 1 Bits), and for Counting Bits use `dp[i] = dp[i & (i - 1)] + 1` in O(n).",
    algorithmSteps = listOf(
      "For Counting Bits 0..n: dp[0] = 0; for i = 1..n set dp[i] = dp[i & (i - 1)] + 1.",
      "Single n Hamming weight = dp[n] (or count `n &= (n - 1)` steps)."
    ),
    sampleInput = "5", expectedOutput = "HammingWeight=2 | Bits(0..5)=0 1 1 2 1 2",
    explanation = "5 in binary is 101 (2 bits); dp[i & (i - 1)] + 1 computes all 0..5 in one linear pass.",
    timeComplexity = "O(n) for 0..n | O(bits) for single n", spaceComplexity = "O(n) for array | O(1) for single",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,dp[200]={0}; scanf("%d",&n);
    for(int i=1;i<=n;i++) dp[i]=dp[i&(i-1)]+1;
    printf("HammingWeight=%d | Bits(0..%d)=",dp[n],n);
    for(int i=0;i<=n;i++) printf("%d%s",dp[i],i==n?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n;cin>>n;vector<int> dp(n+1,0);for(int i=1;i<=n;++i)dp[i]=dp[i&(i-1)]+1;
    cout<<"HammingWeight="<<dp[n]<<" | Bits(0.."<<n<<")=";
    for(int i=0;i<=n;++i) cout<<dp[i]<<(i==n?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[] dp=new int[n+1];
        for(int i=1;i<=n;i++)dp[i]=dp[i&(i-1)]+1;
        StringBuilder sb=new StringBuilder("HammingWeight="+dp[n]+" | Bits(0.."+n+")=");
        for(int i=0;i<=n;i++)sb.append(i>0?" ":"").append(dp[i]);
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
n=int(sys.stdin.read().strip()); dp=[0]*(n+1)
for i in range(1,n+1): dp[i]=dp[i&(i-1)]+1
print(f"HammingWeight={dp[n]} | Bits(0..{n})="+" ".join(map(str,dp)))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_13_06", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 6, globalNumber = 121,
    title = "Missing Number", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "XOR or sum formula",
    problemDescription = "Given n distinct numbers taken from 0, 1, ..., n, return the single missing number in O(n) time and O(1) space.",
    approach = "XOR all indices 0..n together with all array values: every present number cancels its matching index, leaving only the missing value (overflow-free!).",
    algorithmSteps = listOf(
      "Init missing = n.",
      "For i = 0..n-1: missing ^= i ^ nums[i].",
      "Return missing."
    ),
    sampleInput = "3\n3 0 1", expectedOutput = "2",
    explanation = "3 ^ (0^3) ^ (1^0) ^ (2^1) = 2.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){int n,x;scanf("%d",&n);int ans=n;for(int i=0;i<n;i++){scanf("%d",&x);ans^=i^x;}printf("%d\n",ans);return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
int main(){int n,x;cin>>n;int ans=n;for(int i=0;i<n;++i){cin>>x;ans^=i^x;}cout<<ans<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{public static void main(String[] args){Scanner sc=new Scanner(System.in);int n=sc.nextInt(),ans=n;for(int i=0;i<n;i++)ans^=i^sc.nextInt();System.out.println(ans);}}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; ans=n
for i,x in enumerate(d[1:1+n]): ans^=i^x
print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_13_07", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 7, globalNumber = 122,
    title = "Reverse Integer / Pow(x, n)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Overflow check / fast power",
    problemDescription = "Reverse signed 32-bit integer digits returning 0 on overflow, AND compute x^n using O(log n) binary exponentiation.",
    approach = "Reverse digits while checking `res > INT_MAX / 10` BEFORE multiplying by 10. For Pow(x, n), square base repeatedly and multiply result whenever lowest bit `n & 1 == 1` (handle negative n with long exp).",
    algorithmSteps = listOf(
      "Reverse(x): extract digit d = x % 10; guard INT_MAX/10 and INT_MIN/10 bounds before res = res * 10 + d.",
      "Pow(x, n): if n < 0 set x = 1/x, e = -n; while e > 0: if e is odd res *= x; x *= x; e /= 2."
    ),
    sampleInput = "123 2.0 10", expectedOutput = "Rev=321 Pow=1024.00",
    explanation = "32-bit overflow-checked reversal gives 321; fast exponentiation computes 2^10 in 4 squarings.",
    timeComplexity = "O(log10 |x|) / O(log |n|)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <limits.h>
#include <stdio.h>
int revInt(int x){
    int r=0;
    while(x){
        int d=x%10; x/=10;
        if(r>INT_MAX/10 || r<INT_MIN/10) return 0;
        r=r*10+d;
    }
    return r;
}
double fastPow(double x,long long n){
    if(n<0){x=1.0/x; n=-n;}
    double res=1.0;
    while(n>0){if(n&1)res*=x; x*=x; n>>=1;}
    return res;
}
int main(void){int num; double x; long long p; scanf("%d %lf %lld",&num,&x,&p); printf("Rev=%d Pow=%.2f\n",revInt(num),fastPow(x,p)); return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <climits>
#include <iomanip>
#include <iostream>
using namespace std;
int revInt(int x){int r=0;while(x){int d=x%10;x/=10;if(r>INT_MAX/10||r<INT_MIN/10)return 0;r=r*10+d;}return r;}
double fastPow(double x,long long n){if(n<0){x=1.0/x;n=-n;}double res=1;while(n){if(n&1)res*=x;x*=x;n>>=1;}return res;}
int main(){int num;double x;long long p;cin>>num>>x>>p;cout<<"Rev="<<revInt(num)<<" Pow="<<fixed<<setprecision(2)<<fastPow(x,p)<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    static int revInt(int x){int r=0;while(x!=0){int d=x%10;x/=10;if(r>Integer.MAX_VALUE/10||r<Integer.MIN_VALUE/10)return 0;r=r*10+d;}return r;}
    static double fastPow(double x,long n){if(n<0){x=1.0/x;n=-n;}double res=1;while(n>0){if((n&1)==1)res*=x;x*=x;n>>=1;}return res;}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int num=sc.nextInt();double x=sc.nextDouble();long p=sc.nextLong();
        System.out.printf(Locale.US,"Rev=%d Pow=%.2f%n",revInt(num),fastPow(x,p));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
t=sys.stdin.read().split(); num,x,p=int(t[0]),float(t[1]),int(t[2])
sign=-1 if num<0 else 1; v=int(str(abs(num))[::-1])*sign
if not (-2**31<=v<=2**31-1): v=0
if p<0: x=1.0/x; p=-p
res=1.0
while p:
    if p&1: res*=x
    x*=x; p>>=1
print(f"Rev={v} Pow={res:.2f}")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_13_08", topicId = "tries_bits_math", topicOrder = 13, numberInTopic = 8, globalNumber = 123,
    title = "Rotate Image / Spiral Matrix / Set Matrix Zeroes", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Matrix index tricks",
    problemDescription = "Rotate an n x n matrix 90 degrees clockwise in-place (using Transpose + Reverse Rows), and apply similar in-place index boundaries for Spiral Matrix & Set Matrix Zeroes.",
    approach = "To rotate 90 degrees clockwise in O(1) space: Step 1 transpose across the main diagonal `swap(m[r][c], m[c][r])` for `c > r`; Step 2 reverse every row.",
    algorithmSteps = listOf(
      "Transpose matrix: for r = 0..n-1, c = r+1..n-1 swap m[r][c] and m[c][r].",
      "Reverse each row left-to-right.",
      "Bonus: Spiral uses 4 shrinking walls (top, bottom, left, right); Set Zeroes uses row 0 + col 0 as O(1) markers."
    ),
    sampleInput = "3\n1 2 3\n4 5 6\n7 8 9", expectedOutput = "7 4 1 | 8 5 2 | 9 6 3",
    explanation = "Transpose -> [1 4 7 / 2 5 8 / 3 6 9]; reverse rows -> [7 4 1 / 8 5 2 / 9 6 3].",
    timeComplexity = "O(n^2)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,m[30][30]; scanf("%d",&n);
    for(int r=0;r<n;r++) for(int c=0;c<n;c++) scanf("%d",&m[r][c]);
    for(int r=0;r<n;r++) for(int c=r+1;c<n;c++){int t=m[r][c];m[r][c]=m[c][r];m[c][r]=t;}
    for(int r=0;r<n;r++) for(int l=0,ri=n-1;l<ri;l++,ri--){int t=m[r][l];m[r][l]=m[r][ri];m[r][ri]=t;}
    for(int r=0;r<n;r++){ if(r>0)printf(" | "); for(int c=0;c<n;c++) printf("%s%d",c>0?" ":"",m[r][c]); }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int main(){
    int n;cin>>n;vector<vector<int>> m(n,vector<int>(n));
    for(int r=0;r<n;++r) for(int c=0;c<n;++c) cin>>m[r][c];
    for(int r=0;r<n;++r) for(int c=r+1;c<n;++c) swap(m[r][c],m[c][r]);
    for(int r=0;r<n;++r) reverse(m[r].begin(),m[r].end());
    for(int r=0;r<n;++r){ if(r>0)cout<<" | "; for(int c=0;c<n;++c) cout<<(c>0?" ":"")<<m[r][c]; }
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main{
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[][] m=new int[n][n];
        for(int r=0;r<n;r++) for(int c=0;c<n;c++) m[r][c]=sc.nextInt();
        for(int r=0;r<n;r++) for(int c=r+1;c<n;c++){int t=m[r][c];m[r][c]=m[c][r];m[c][r]=t;}
        for(int r=0;r<n;r++) for(int l=0,ri=n-1;l<ri;l++,ri--){int t=m[r][l];m[r][l]=m[r][ri];m[r][ri]=t;}
        StringBuilder sb=new StringBuilder();
        for(int r=0;r<n;r++){ if(r>0)sb.append(" | "); for(int c=0;c<n;c++){if(c>0)sb.append(' '); sb.append(m[r][c]);} }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]
m=[d[1+r*n:1+(r+1)*n] for r in range(n)]
for r in range(n):
    for c in range(r+1,n): m[r][c],m[c][r]=m[c][r],m[r][c]
for r in range(n): m[r].reverse()
print(" | ".join(" ".join(map(str,row)) for row in m))""".trimIndent()
    )
  )
)
