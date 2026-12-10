package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty

internal val dsaQuestionsHeapBacktrackingGraphs: List<DsaInterviewQuestion> = listOf(
  // ==================== 8. Heap / Priority Queue (6) ====================
  DsaInterviewQuestion(
    id = "q_08_01", topicId = "heap_priority_queue", topicOrder = 8, numberInTopic = 1, globalNumber = 69,
    title = "Kth Largest Element in an Array", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Min-heap of size k / quickselect",
    problemDescription = "Find the kth largest element in an unsorted integer array (counting duplicates).",
    approach = "Push elements into a min-heap; whenever size exceeds k, pop the minimum. After scanning all items, heap.peek() holds the kth largest in O(n log k) time and O(k) space.",
    algorithmSteps = listOf(
      "Create min-heap pq.",
      "For each x: push x; if pq.size > k pop min.",
      "Return pq.peek()."
    ),
    sampleInput = "6 2\n3 2 1 5 6 4", expectedOutput = "5",
    explanation = "Size-2 min-heap ends containing [5, 6] whose root is 5.",
    timeComplexity = "O(n log k) | O(n) avg Quickselect", spaceComplexity = "O(k)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
void swp(int* a,int* b){int t=*a;*a=*b;*b=t;}
void up(int h[],int i){while(i>0&&h[(i-1)/2]>h[i]){swp(&h[(i-1)/2],&h[i]);i=(i-1)/2;}}
void dn(int h[],int sz,int i){while(2*i+1<sz){int s=2*i+1;if(s+1<sz&&h[s+1]<h[s])s++;if(h[i]<=h[s])break;swp(&h[i],&h[s]);i=s;}}
int main(void){
    int n,k,x,h[200],sz=0; scanf("%d %d",&n,&k);
    while(n--){scanf("%d",&x); if(sz<k){h[sz++]=x; up(h,sz-1);} else if(x>h[0]){h[0]=x; dn(h,sz,0);}}
    printf("%d\n", h[0]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <functional>
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n,k,x; cin>>n>>k; priority_queue<int,vector<int>,greater<int>> pq;
    while(n--){cin>>x; pq.push(x); if((int)pq.size()>k) pq.pop();}
    cout<<pq.top()<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), k=sc.nextInt();
        PriorityQueue<Integer> pq=new PriorityQueue<>();
        while(n-->0){ pq.offer(sc.nextInt()); if(pq.size()>k) pq.poll(); }
        System.out.println(pq.peek());
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
d=list(map(int,sys.stdin.read().split()))
n,k=d[0],d[1]; h=[]
for x in d[2:2+n]:
    heapq.heappush(h,x)
    if len(h)>k: heapq.heappop(h)
print(h[0])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_08_02", topicId = "heap_priority_queue", topicOrder = 8, numberInTopic = 2, globalNumber = 70,
    title = "K Closest Points to Origin", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Max-heap of size k",
    problemDescription = "Return the k points closest to (0, 0) by Euclidean distance x^2 + y^2.",
    approach = "Maintain a MAX-heap of size k keyed by squared distance `x*x + y*y` (no sqrt needed). When size > k, evict the farthest point.",
    algorithmSteps = listOf(
      "Create max-heap keyed by dist = x*x + y*y.",
      "Push each point; pop top whenever heap.size > k.",
      "Output remaining k points."
    ),
    sampleInput = "3 2\n3 3\n5 -1\n-2 4", expectedOutput = "[-2,4] [3,3]",
    explanation = "Squared distances are 18, 26, and 20; evicting 26 leaves [-2,4] and [3,3].",
    timeComplexity = "O(n log k)", spaceComplexity = "O(k)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct{int x,y,d;} Pt;
int cmp(const void* a,const void* b){return ((const Pt*)a)->d - ((const Pt*)b)->d;}
int main(void){
    int n,k; scanf("%d %d",&n,&k); Pt p[200];
    for(int i=0;i<n;i++){scanf("%d %d",&p[i].x,&p[i].y); p[i].d=p[i].x*p[i].x+p[i].y*p[i].y;}
    qsort(p,n,sizeof(Pt),cmp);
    for(int i=0;i<k;i++) printf("[%d,%d]%s",p[i].x,p[i].y,i+1==k?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n,k,x,y; cin>>n>>k;
    priority_queue<pair<int,pair<int,int>>> pq;
    for(int i=0;i<n;++i){ cin>>x>>y; pq.push({x*x+y*y,{x,y}}); if((int)pq.size()>k) pq.pop(); }
    bool first=true;
    while(!pq.empty()){ auto p=pq.top().second; pq.pop(); cout<<(first?"":" ")<<"["<<p.first<<","<<p.second<<"]"; first=false; }
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), k=sc.nextInt();
        PriorityQueue<int[]> pq=new PriorityQueue<>((a,b)->Integer.compare(b[0]*b[0]+b[1]*b[1], a[0]*a[0]+a[1]*a[1]));
        for(int i=0;i<n;i++){ pq.offer(new int[]{sc.nextInt(),sc.nextInt()}); if(pq.size()>k) pq.poll(); }
        StringBuilder sb=new StringBuilder();
        while(!pq.isEmpty()){ int[] p=pq.poll(); if(sb.length()>0)sb.append(' '); sb.append("[").append(p[0]).append(",").append(p[1]).append("]"); }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
d=list(map(int,sys.stdin.read().split())); n,k=d[0],d[1]; h=[]
for i in range(n):
    x,y=d[2+2*i],d[3+2*i]; heapq.heappush(h,(-(x*x+y*y),x,y))
    if len(h)>k: heapq.heappop(h)
print(" ".join(f"[{x},{y}]" for _,x,y in h))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_08_03", topicId = "heap_priority_queue", topicOrder = 8, numberInTopic = 3, globalNumber = 71,
    title = "Last Stone Weight", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Max-heap simulation",
    problemDescription = "Repeatedly smash the two heaviest stones y >= x: if y != x push (y - x) back; return the last remaining stone weight or 0.",
    approach = "Load all weights into a Max-Heap. While heap size > 1, pop y then x; if y > x push y - x.",
    algorithmSteps = listOf(
      "Build max-heap from stones.",
      "While size > 1: y = pop(), x = pop(); if y != x push(y - x).",
      "Return heap.empty ? 0 : pop()."
    ),
    sampleInput = "6\n2 7 4 1 8 1", expectedOutput = "1",
    explanation = "Smash(8,7)->1, Smash(4,2)->2, Smash(2,1)->1, Smash(1,1)->0, leaving 1.",
    timeComplexity = "O(n log n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
void swp(int* a,int* b){int t=*a;*a=*b;*b=t;}
void push(int h[],int* sz,int v){int i=(*sz)++;h[i]=v;while(i>0&&h[(i-1)/2]<h[i]){swp(&h[(i-1)/2],&h[i]);i=(i-1)/2;}}
int pop(int h[],int* sz){int r=h[0];h[0]=h[--(*sz)];int i=0;while(2*i+1<*sz){int m=2*i+1;if(m+1<*sz&&h[m+1]>h[m])m++;if(h[i]>=h[m])break;swp(&h[i],&h[m]);i=m;}return r;}
int main(void){
    int n,x,h[200],sz=0; scanf("%d",&n);
    while(n--){scanf("%d",&x); push(h,&sz,x);}
    while(sz>1){int y=pop(h,&sz),z=pop(h,&sz); if(y!=z) push(h,&sz,y-z);}
    printf("%d\n", sz?h[0]:0); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
using namespace std;
int main(){
    int n,x; cin>>n; priority_queue<int> pq;
    while(n--){cin>>x; pq.push(x);}
    while(pq.size()>1){int y=pq.top();pq.pop();int z=pq.top();pq.pop();if(y!=z)pq.push(y-z);}
    cout<<(pq.empty()?0:pq.top())<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt();
        PriorityQueue<Integer> pq=new PriorityQueue<>(Collections.reverseOrder());
        while(n-->0) pq.offer(sc.nextInt());
        while(pq.size()>1){int y=pq.poll(),x=pq.poll(); if(y!=x) pq.offer(y-x);}
        System.out.println(pq.isEmpty()?0:pq.peek());
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
d=list(map(int,sys.stdin.read().split()))
h=[-x for x in d[1:1+d[0]]]; heapq.heapify(h)
while len(h)>1:
    y,x=-heapq.heappop(h),-heapq.heappop(h)
    if y!=x: heapq.heappush(h,-(y-x))
print(-h[0] if h else 0)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_08_04", topicId = "heap_priority_queue", topicOrder = 8, numberInTopic = 4, globalNumber = 72,
    title = "Task Scheduler", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Greedy + counts",
    problemDescription = "Schedule CPU tasks A-Z where identical tasks require at least n cooldown intervals apart; return minimum total CPU cycles.",
    approach = "Track task frequencies (or schedule greedily with max-heap + cooldown queue). The most frequent task count maxF creates (maxF - 1) chunks of length (n + 1) plus maxCount final tasks; answer = max(totalTasks, (maxF - 1) * (n + 1) + maxCount).",
    algorithmSteps = listOf(
      "Count frequency of each uppercase task letter.",
      "Find maxFreq and how many letters tie at maxFreq (maxCount).",
      "Return max(tasks.size, (maxFreq - 1) * (cooldown + 1) + maxCount)."
    ),
    sampleInput = "6 2\nA A A B B B", expectedOutput = "8",
    explanation = "Schedule A B _ A B _ A B fills 8 cycles cleanly.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int m,n,cnt[26]={0},mf=0,mc=0; char ch[4]; scanf("%d %d",&m,&n);
    for(int i=0;i<m;i++){scanf("%s",ch); int c=++cnt[ch[0]-'A']; if(c>mf){mf=c;mc=1;} else if(c==mf) mc++;}
    int calc=(mf-1)*(n+1)+mc; printf("%d\n", calc>m?calc:m); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
using namespace std;
int main(){
    int m,n,cnt[26]={0},mf=0,mc=0; char c; cin>>m>>n;
    for(int i=0;i<m;++i){cin>>c; int v=++cnt[c-'A']; if(v>mf){mf=v;mc=1;} else if(v==mf) mc++;}
    cout<<max(m, (mf-1)*(n+1)+mc)<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int m=sc.nextInt(), n=sc.nextInt();
        int[] cnt=new int[26]; int mf=0, mc=0;
        for(int i=0;i<m;i++){int c=++cnt[sc.next().charAt(0)-'A']; if(c>mf){mf=c;mc=1;} else if(c==mf) mc++;}
        System.out.println(Math.max(m, (mf-1)*(n+1)+mc));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import Counter
t=sys.stdin.read().split(); m,n=int(t[0]),int(t[1]); tasks=t[2:2+m]
cnt=Counter(tasks); mf=max(cnt.values()); mc=sum(1 for v in cnt.values() if v==mf)
print(max(m, (mf-1)*(n+1)+mc))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_08_05", topicId = "heap_priority_queue", topicOrder = 8, numberInTopic = 5, globalNumber = 73,
    title = "Find Median from Data Stream", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Two heaps",
    problemDescription = "Maintain running median over an incoming stream of integers supporting addNum(x) in O(log n) and findMedian() in O(1).",
    approach = "Keep max-heap `small` (lower half) and min-heap `large` (upper half). Push to `small`, move `small.top` -> `large`, and if `large.size > small.size` push `large.top` -> `small` so `small` always holds equal or +1 element.",
    algorithmSteps = listOf(
      "Push x into max-heap small; move top(small) into min-heap large.",
      "If large.size > small.size move top(large) back into small.",
      "Median is small.top when odd count, else (small.top + large.top) / 2.0."
    ),
    sampleInput = "3\n1 2 3", expectedOutput = "1.0 1.5 2.0",
    explanation = "After 1 -> 1.0; after [1,2] -> 1.5; after [1,2,3] -> 2.0.",
    timeComplexity = "O(log n) add, O(1) query", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int cmp(const void* a,const void* b){return *(int*)a-*(int*)b;}
int main(void){
    int n,a[200],x; scanf("%d",&n);
    for(int i=0;i<n;i++){
        scanf("%d",&x); a[i]=x; qsort(a,i+1,sizeof(int),cmp);
        double med=((i+1)%2)?a[i/2]:(a[i/2]+a[i/2+1])/2.0;
        printf("%.1f%s", med, i+1==n?"\n":" ");
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <functional>
#include <iomanip>
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n,x; cin>>n; priority_queue<int> lo; priority_queue<int,vector<int>,greater<int>> hi;
    cout<<fixed<<setprecision(1);
    for(int i=0;i<n;++i){
        cin>>x; lo.push(x); hi.push(lo.top()); lo.pop();
        if(hi.size()>lo.size()){ lo.push(hi.top()); hi.pop(); }
        double med = (lo.size()>hi.size()) ? lo.top() : (lo.top()+hi.top())/2.0;
        cout<<med<<(i+1==n?"\n":" ");
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt();
        PriorityQueue<Integer> lo=new PriorityQueue<>(Collections.reverseOrder()), hi=new PriorityQueue<>();
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<n;i++){
            lo.offer(sc.nextInt()); hi.offer(lo.poll());
            if(hi.size()>lo.size()) lo.offer(hi.poll());
            double med = (lo.size()>hi.size()) ? lo.peek() : (lo.peek()+hi.peek())/2.0;
            if(i>0) sb.append(' '); sb.append(String.format(Locale.US,"%.1f",med));
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
d=list(map(int,sys.stdin.read().split()))
lo, hi, out = [], [], []
for x in d[1:1+d[0]]:
    heapq.heappush(lo, -x)
    heapq.heappush(hi, -heapq.heappop(lo))
    if len(hi) > len(lo): heapq.heappush(lo, -heapq.heappop(hi))
    med = float(-lo[0]) if len(lo) > len(hi) else (-lo[0] + hi[0]) / 2.0
    out.append(f"{med:.1f}")
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_08_06", topicId = "heap_priority_queue", topicOrder = 8, numberInTopic = 6, globalNumber = 74,
    title = "Merge K Sorted Lists", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Heap of list heads",
    problemDescription = "Use a Priority Queue of k sorted list heads (or sorted array cursors) to produce the global sorted stream in O(N log k).",
    approach = "Push tuple `(value, listIndex, elemIndex)` for index 0 of each non-empty sorted list into a Min-Heap. Repeatedly pop the minimum tuple, emit value, and push the next item from the same list.",
    algorithmSteps = listOf(
      "Push (list[i][0], i, 0) for each non-empty sorted sequence i = 0..k-1.",
      "Pop smallest tuple, append to result, advance elemIndex + 1 in list i if valid."
    ),
    sampleInput = "3\n3 1 4 5\n3 1 3 4\n2 2 6", expectedOutput = "1 1 2 3 4 4 5 6",
    explanation = "Heap frontier of size k avoids comparing all k heads linearly at every output step.",
    timeComplexity = "O(N log k)", spaceComplexity = "O(k)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
typedef struct{int v,li,ei;} Item;
void swp(Item* a,Item* b){Item t=*a;*a=*b;*b=t;}
int main(void){
    int k,len[20],arr[20][50]; scanf("%d",&k); Item h[20]; int sz=0;
    for(int i=0;i<k;i++){ scanf("%d",&len[i]); for(int j=0;j<len[i];j++) scanf("%d",&arr[i][j]); if(len[i]>0) h[sz++]=(Item){arr[i][0],i,0}; }
    int first=1;
    while(sz>0){
        int best=0; for(int i=1;i<sz;i++) if(h[i].v<h[best].v) best=i;
        Item cur=h[best]; printf("%s%d",first?"":" ",cur.v); first=0;
        if(cur.ei+1<len[cur.li]) h[best]=(Item){arr[cur.li][cur.ei+1],cur.li,cur.ei+1};
        else h[best]=h[--sz];
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <tuple>
#include <vector>
using namespace std;
int main(){
    int k,ln; cin>>k; vector<vector<int>> lists(k);
    priority_queue<tuple<int,int,int>, vector<tuple<int,int,int>>, greater<tuple<int,int,int>>> pq;
    for(int i=0;i<k;++i){ cin>>ln; lists[i].resize(ln); for(int& x:lists[i])cin>>x; if(ln>0) pq.push({lists[i][0],i,0}); }
    bool first=true;
    while(!pq.empty()){
        auto [v,li,ei]=pq.top(); pq.pop(); cout<<(first?"":" ")<<v; first=false;
        if(ei+1<(int)lists[li].size()) pq.push({lists[li][ei+1],li,ei+1});
    }
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int k=sc.nextInt();
        int[][] lists=new int[k][];
        PriorityQueue<int[]> pq=new PriorityQueue<>(Comparator.comparingInt(a->a[0]));
        for(int i=0;i<k;i++){
            int ln=sc.nextInt(); lists[i]=new int[ln];
            for(int j=0;j<ln;j++) lists[i][j]=sc.nextInt();
            if(ln>0) pq.offer(new int[]{lists[i][0],i,0});
        }
        StringBuilder sb=new StringBuilder();
        while(!pq.isEmpty()){
            int[] t=pq.poll(); if(sb.length()>0) sb.append(' '); sb.append(t[0]);
            if(t[2]+1<lists[t[1]].length) pq.offer(new int[]{lists[t[1]][t[2]+1], t[1], t[2]+1});
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
d=list(map(int,sys.stdin.read().split())); k=d[0]; idx=1; lists=[]; h=[]
for i in range(k):
    ln=d[idx]; idx+=1; lists.append(d[idx:idx+ln]); idx+=ln
    if ln>0: heapq.heappush(h,(lists[i][0],i,0))
out=[]
while h:
    v,li,ei=heapq.heappop(h); out.append(str(v))
    if ei+1<len(lists[li]): heapq.heappush(h,(lists[li][ei+1],li,ei+1))
print(" ".join(out))""".trimIndent()
    )
  ),

  // ==================== 9. Backtracking (8) ====================
  DsaInterviewQuestion(
    id = "q_09_01", topicId = "backtracking", topicOrder = 9, numberInTopic = 1, globalNumber = 75,
    title = "Subsets (I & II)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Include / exclude",
    problemDescription = "Generate all subsets of nums (and for Subsets II with duplicates, sort first and skip i > start && nums[i] == nums[i-1]).",
    approach = "DFS from `start` adding current path at every node, branching from `i = start..n-1` with sorted duplicate pruning.",
    algorithmSteps = listOf(
      "Sort input array.",
      "Record copy of current path.",
      "For i = start..n-1: skip if i > start && a[i] == a[i-1]; append a[i], dfs(i + 1), pop."
    ),
    sampleInput = "3\n1 2 2", expectedOutput = "[] [1] [1,2] [1,2,2] [2] [2,2]",
    explanation = "Sorting + sibling check `i > start && a[i] == a[i-1]` avoids duplicate [1,2] and [2] branches.",
    timeComplexity = "O(n * 2^n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int cmp(const void* a,const void* b){return *(int*)a-*(int*)b;}
int n,a[20],path[20],first=1;
void dfs(int s,int plen){
    printf("%s[",first?"":" "); first=0;
    for(int i=0;i<plen;i++) printf("%d%s",path[i],i+1==plen?"":",");
    printf("]");
    for(int i=s;i<n;i++){ if(i>s&&a[i]==a[i-1]) continue; path[plen]=a[i]; dfs(i+1,plen+1); }
}
int main(void){ scanf("%d",&n); for(int i=0;i<n;i++)scanf("%d",&a[i]); qsort(a,n,sizeof(int),cmp); dfs(0,0); printf("\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
bool first=true;
void dfs(int s, const vector<int>& a, vector<int>& p){
    cout<<(first?"":" ")<<"["; first=false;
    for(size_t i=0;i<p.size();++i) cout<<p[i]<<(i+1==p.size()?"":","); cout<<"]";
    for(size_t i=s;i<a.size();++i){ if(i>(size_t)s&&a[i]==a[i-1]) continue; p.push_back(a[i]); dfs(i+1,a,p); p.pop_back(); }
}
int main(){ int n; cin>>n; vector<int> a(n),p; for(int& x:a)cin>>x; sort(a.begin(),a.end()); dfs(0,a,p); cout<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void dfs(int s, int[] a, List<Integer> p, List<String> out){
        out.add(p.toString().replace(" ",""));
        for(int i=s;i<a.length;i++){ if(i>s&&a[i]==a[i-1]) continue; p.add(a[i]); dfs(i+1,a,p,out); p.remove(p.size()-1); }
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++)a[i]=sc.nextInt(); Arrays.sort(a);
        List<String> out=new ArrayList<>(); dfs(0,a,new ArrayList<>(),out);
        System.out.println(String.join(" ",out));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); a=sorted(d[1:1+d[0]]); out=[]; p=[]
def dfs(s):
    out.append("["+",".join(map(str,p))+"]")
    for i in range(s,len(a)):
        if i>s and a[i]==a[i-1]: continue
        p.append(a[i]); dfs(i+1); p.pop()
dfs(0); print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_09_02", topicId = "backtracking", topicOrder = 9, numberInTopic = 2, globalNumber = 76,
    title = "Permutations", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Used[] array or swapping",
    problemDescription = "Return all n! distinct permutations of an array of distinct integers.",
    approach = "Maintain a `used[]` boolean array (or swap in-place at depth). At each recursion level pick any unused index, mark used, recurse, and unmark on backtrack.",
    algorithmSteps = listOf(
      "If path.size == n add path to result and return.",
      "For i = 0..n-1: if !used[i], mark used[i]=true, push a[i], recurse, pop a[i], unmark."
    ),
    sampleInput = "3\n1 2 3", expectedOutput = "[1,2,3] [1,3,2] [2,1,3] [2,3,1] [3,1,2] [3,2,1]",
    explanation = "Used[] guards guarantee every element appears exactly once per branch.",
    timeComplexity = "O(n * n!)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int n,a[10],path[10],used[10],first=1;
void dfs(int d){
    if(d==n){printf("%s[",first?"":" ");first=0;for(int i=0;i<n;i++)printf("%d%s",path[i],i+1==n?"]":",");return;}
    for(int i=0;i<n;i++) if(!used[i]){used[i]=1;path[d]=a[i];dfs(d+1);used[i]=0;}
}
int main(void){scanf("%d",&n);for(int i=0;i<n;i++)scanf("%d",&a[i]);dfs(0);printf("\n");return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
bool first=true;
void dfs(const vector<int>& a, vector<int>& p, vector<bool>& u){
    if(p.size()==a.size()){cout<<(first?"":" ")<<"[";first=false;for(size_t i=0;i<p.size();++i)cout<<p[i]<<(i+1==p.size()?"]":",");return;}
    for(size_t i=0;i<a.size();++i) if(!u[i]){u[i]=true;p.push_back(a[i]);dfs(a,p,u);p.pop_back();u[i]=false;}
}
int main(){int n;cin>>n;vector<int> a(n),p;vector<bool> u(n,false);for(int& x:a)cin>>x;dfs(a,p,u);cout<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void dfs(int[] a, boolean[] u, List<Integer> p, List<String> out){
        if(p.size()==a.length){out.add(p.toString().replace(" ",""));return;}
        for(int i=0;i<a.length;i++) if(!u[i]){u[i]=true;p.add(a[i]);dfs(a,u,p,out);p.remove(p.size()-1);u[i]=false;}
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt();int[] a=new int[n];
        for(int i=0;i<n;i++)a[i]=sc.nextInt();List<String> out=new ArrayList<>();
        dfs(a,new boolean[n],new ArrayList<>(),out);System.out.println(String.join(" ",out));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); a=d[1:1+d[0]]; used=[False]*len(a); p=[]; out=[]
def dfs():
    if len(p)==len(a): out.append("["+",".join(map(str,p))+"]"); return
    for i in range(len(a)):
        if not used[i]: used[i]=True; p.append(a[i]); dfs(); p.pop(); used[i]=False
dfs(); print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_09_03", topicId = "backtracking", topicOrder = 9, numberInTopic = 3, globalNumber = 77,
    title = "Combination Sum", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Reuse allowed, start index",
    problemDescription = "Find all unique combinations of distinct candidates that sum to target, where each candidate may be reused unlimited times.",
    approach = "Sort candidates so we can prune early (`if c[i] > rem break`). Pass `i` (not `i + 1`) when recursing so reuse is permitted without generating duplicate permutations.",
    algorithmSteps = listOf(
      "If rem == 0 add path copy and return.",
      "For i = start..n-1: if c[i] > rem break.",
      "Push c[i], recurse with (i, rem - c[i]), pop."
    ),
    sampleInput = "4 7\n2 3 6 7", expectedOutput = "[2,2,3] [7]",
    explanation = "Passing index i allows [2,2,3] while blocking [2,3,2] permutation duplicates.",
    timeComplexity = "O(2^(T/minVal))", spaceComplexity = "O(T/minVal)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int cmp(const void* a,const void* b){return *(int*)a-*(int*)b;}
int n,t,a[30],p[60],first=1;
void dfs(int s,int rem,int plen){
    if(rem==0){printf("%s[",first?"":" ");first=0;for(int i=0;i<plen;i++)printf("%d%s",p[i],i+1==plen?"]":",");return;}
    for(int i=s;i<n && a[i]<=rem;i++){p[plen]=a[i];dfs(i,rem-a[i],plen+1);}
}
int main(void){scanf("%d %d",&n,&t);for(int i=0;i<n;i++)scanf("%d",&a[i]);qsort(a,n,sizeof(int),cmp);dfs(0,t,0);printf("\n");return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
bool first=true;
void dfs(int s,int rem,const vector<int>& a,vector<int>& p){
    if(rem==0){cout<<(first?"":" ")<<"[";first=false;for(size_t i=0;i<p.size();++i)cout<<p[i]<<(i+1==p.size()?"]":",");return;}
    for(size_t i=s;i<a.size()&&a[i]<=rem;++i){p.push_back(a[i]);dfs(i,rem-a[i],a,p);p.pop_back();}
}
int main(){int n,t;cin>>n>>t;vector<int> a(n),p;for(int& x:a)cin>>x;sort(a.begin(),a.end());dfs(0,t,a,p);cout<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void dfs(int s,int rem,int[] a,List<Integer> p,List<String> out){
        if(rem==0){out.add(p.toString().replace(" ",""));return;}
        for(int i=s;i<a.length&&a[i]<=rem;i++){p.add(a[i]);dfs(i,rem-a[i],a,p,out);p.remove(p.size()-1);}
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in);int n=sc.nextInt(),t=sc.nextInt();int[] a=new int[n];
        for(int i=0;i<n;i++)a[i]=sc.nextInt();Arrays.sort(a);List<String> out=new ArrayList<>();
        dfs(0,t,a,new ArrayList<>(),out);System.out.println(String.join(" ",out));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n,t,a=d[0],d[1],sorted(d[2:2+d[0]]); p=[]; out=[]
def dfs(s,rem):
    if rem==0: out.append("["+",".join(map(str,p))+"]"); return
    for i in range(s,n):
        if a[i]>rem: break
        p.append(a[i]); dfs(i,rem-a[i]); p.pop()
dfs(0,t); print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_09_04", topicId = "backtracking", topicOrder = 9, numberInTopic = 4, globalNumber = 78,
    title = "Word Search", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "DFS on grid + mark visited",
    problemDescription = "Determine if a word exists in a 2D character grid via orthogonally adjacent cells without reusing any cell twice.",
    approach = "Launch DFS from every matching start cell. Temporarily replace `board[r][c]` with `'#'` before exploring 4 neighbors, then restore original char on backtrack.",
    algorithmSteps = listOf(
      "If k == word.length return true.",
      "Check bounds and board[r][c] == word[k]; save ch = board[r][c], set board[r][c] = '#'.",
      "Explore 4 directions for k + 1; restore board[r][c] = ch and return result."
    ),
    sampleInput = "3 4 ABCCED\nABCE\nSFCS\nADEE", expectedOutput = "true",
    explanation = "Path (0,0)->(0,1)->(0,2)->(1,2)->(2,2)->(2,1) spells ABCCED cleanly.",
    timeComplexity = "O(R * C * 3^L)", spaceComplexity = "O(L) recursion depth",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int R, C; char g[20][25], w[40];
int dfs(int r,int c,int k){
    if(w[k]=='\0') return 1;
    if(r<0||r>=R||c<0||c>=C||g[r][c]!=w[k]) return 0;
    char ch=g[r][c]; g[r][c]='#';
    int ok=dfs(r+1,c,k+1)||dfs(r-1,c,k+1)||dfs(r,c+1,k+1)||dfs(r,c-1,k+1);
    g[r][c]=ch; return ok;
}
int main(void){
    scanf("%d %d %s",&R,&C,w); for(int i=0;i<R;i++) scanf("%s",g[i]);
    for(int r=0;r<R;r++) for(int c=0;c<C;c++) if(dfs(r,c,0)){printf("true\n");return 0;}
    printf("false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
bool dfs(vector<string>& g,const string& w,int r,int c,size_t k){
    if(k==w.size()) return true;
    if(r<0||r>=(int)g.size()||c<0||c>=(int)g[0].size()||g[r][c]!=w[k]) return false;
    char ch=g[r][c]; g[r][c]='#';
    bool ok=dfs(g,w,r+1,c,k+1)||dfs(g,w,r-1,c,k+1)||dfs(g,w,r,c+1,k+1)||dfs(g,w,r,c-1,k+1);
    g[r][c]=ch; return ok;
}
int main(){
    int R,C; string w; cin>>R>>C>>w; vector<string> g(R); for(auto& s:g)cin>>s;
    for(int r=0;r<R;++r) for(int c=0;c<C;++c) if(dfs(g,w,r,c,0)){cout<<"true\n";return 0;}
    cout<<"false\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static boolean dfs(char[][] g, String w, int r, int c, int k){
        if(k==w.length()) return true;
        if(r<0||r>=g.length||c<0||c>=g[0].length||g[r][c]!=w.charAt(k)) return false;
        char ch=g[r][c]; g[r][c]='#';
        boolean ok=dfs(g,w,r+1,c,k+1)||dfs(g,w,r-1,c,k+1)||dfs(g,w,r,c+1,k+1)||dfs(g,w,r,c-1,k+1);
        g[r][c]=ch; return ok;
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int R=sc.nextInt(), C=sc.nextInt(); String w=sc.next();
        char[][] g=new char[R][]; for(int i=0;i<R;i++) g[i]=sc.next().toCharArray();
        for(int r=0;r<R;r++) for(int c=0;c<C;c++) if(dfs(g,w,r,c,0)){System.out.println("true");return;}
        System.out.println("false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
toks=sys.stdin.read().split(); R,C,w=int(toks[0]),int(toks[1]),toks[2]; g=[list(s) for s in toks[3:3+R]]
def dfs(r,c,k):
    if k==len(w): return True
    if r<0 or r>=R or c<0 or c>=C or g[r][c]!=w[k]: return False
    ch=g[r][c]; g[r][c]='#'
    ok=dfs(r+1,c,k+1) or dfs(r-1,c,k+1) or dfs(r,c+1,k+1) or dfs(r,c-1,k+1)
    g[r][c]=ch; return ok
print("true" if any(dfs(r,c,0) for r in range(R) for c in range(C)) else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_09_05", topicId = "backtracking", topicOrder = 9, numberInTopic = 5, globalNumber = 79,
    title = "Palindrome Partitioning", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Cut only at palindromes",
    problemDescription = "Partition string s such that every substring of the partition is a palindrome; return all valid partitions.",
    approach = "At index `start`, try every end `e = start..n-1`. Only if `s[start..e]` is a palindrome do we push that substring and recurse from `e + 1`.",
    algorithmSteps = listOf(
      "If start == s.length emit current partition.",
      "For end = start..n-1: check isPal(s, start, end).",
      "If palindrome, add substring, recurse(end + 1), pop."
    ),
    sampleInput = "aab", expectedOutput = "[a,a,b] [aa,b]",
    explanation = "Both single-char cut [a,a,b] and palindrome prefix [aa,b] are discovered cleanly.",
    timeComplexity = "O(n * 2^n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
char s[30]; int n, st[30], en[30], first = 1;
int isPal(int l,int r){ while(l<r) if(s[l++]!=s[r--]) return 0; return 1; }
void dfs(int idx, int cnt){
    if(idx==n){
        printf("%s[",first?"":" "); first=0;
        for(int i=0;i<cnt;i++){ if(i>0)printf(","); for(int j=st[i];j<=en[i];j++)putchar(s[j]); }
        printf("]"); return;
    }
    for(int e=idx;e<n;e++) if(isPal(idx,e)){ st[cnt]=idx; en[cnt]=e; dfs(e+1,cnt+1); }
}
int main(void){ scanf("%s",s); n=strlen(s); dfs(0,0); printf("\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
bool isPal(const string& s,int l,int r){while(l<r)if(s[l++]!=s[r--])return false;return true;}
bool first=true;
void dfs(const string& s,size_t idx,vector<string>& p){
    if(idx==s.size()){cout<<(first?"":" ")<<"[";first=false;for(size_t i=0;i<p.size();++i)cout<<p[i]<<(i+1==p.size()?"]":",");return;}
    for(size_t e=idx;e<s.size();++e) if(isPal(s,idx,e)){p.push_back(s.substr(idx,e-idx+1));dfs(s,e+1,p);p.pop_back();}
}
int main(){string s;cin>>s;vector<string> p;dfs(s,0,p);cout<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static boolean isPal(String s,int l,int r){while(l<r)if(s.charAt(l++)!=s.charAt(r--))return false;return true;}
    static void dfs(String s,int idx,List<String> p,List<String> out){
        if(idx==s.length()){out.add("["+String.join(",",p)+"]");return;}
        for(int e=idx;e<s.length();e++) if(isPal(s,idx,e)){p.add(s.substring(idx,e+1));dfs(s,e+1,p,out);p.remove(p.size()-1);}
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); String s=sc.next();
        List<String> out=new ArrayList<>(); dfs(s,0,new ArrayList<>(),out);
        System.out.println(String.join(" ",out));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
s=sys.stdin.read().strip(); p=[]; out=[]
def dfs(idx):
    if idx==len(s): out.append("["+",".join(p)+"]"); return
    for e in range(idx,len(s)):
        sub=s[idx:e+1]
        if sub==sub[::-1]: p.append(sub); dfs(e+1); p.pop()
dfs(0); print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_09_06", topicId = "backtracking", topicOrder = 9, numberInTopic = 6, globalNumber = 80,
    title = "Letter Combinations of a Phone Number", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Digit -> letters",
    problemDescription = "Given digits 2-9, return all possible letter combinations the phone keypad could represent.",
    approach = "Map each digit to its T9 letters (`2->abc`, `3->def`, etc.). At index `idx`, iterate over letters mapped to `digits[idx]`, append, recurse `idx + 1`, and pop.",
    algorithmSteps = listOf(
      "If digits empty return empty.",
      "Lookup keypad letters for digits[idx].",
      "For each char c: append c, recurse idx + 1, pop c."
    ),
    sampleInput = "23", expectedOutput = "ad ae af bd be bf cd ce cf",
    explanation = "3 choices for '2' times 3 choices for '3' yield 9 ordered combinations.",
    timeComplexity = "O(4^n * n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
const char* pad[]={"","","abc","def","ghi","jkl","mno","pqrs","tuv","wxyz"};
char dig[20], buf[20]; int first=1;
void dfs(int i){
    if(!dig[i]){buf[i]='\0';printf("%s%s",first?"":" ",buf);first=0;return;}
    const char* l=pad[dig[i]-'0'];
    for(int j=0;l[j];j++){buf[i]=l[j];dfs(i+1);}
}
int main(void){scanf("%s",dig);dfs(0);printf("\n");return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
const vector<string> pad={"","","abc","def","ghi","jkl","mno","pqrs","tuv","wxyz"};
bool first=true;
void dfs(const string& d,size_t i,string& cur){
    if(i==d.size()){cout<<(first?"":" ")<<cur;first=false;return;}
    for(char c:pad[d[i]-'0']){cur.push_back(c);dfs(d,i+1,cur);cur.pop_back();}
}
int main(){string d,cur;cin>>d;dfs(d,0,cur);cout<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static final String[] PAD={"","","abc","def","ghi","jkl","mno","pqrs","tuv","wxyz"};
    static void dfs(String d,int i,StringBuilder sb,List<String> out){
        if(i==d.length()){out.add(sb.toString());return;}
        for(char c:PAD[d.charAt(i)-'0'].toCharArray()){sb.append(c);dfs(d,i+1,sb,out);sb.deleteCharAt(sb.length()-1);}
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); String d=sc.next();
        List<String> out=new ArrayList<>(); dfs(d,0,new StringBuilder(),out);
        System.out.println(String.join(" ",out));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=sys.stdin.read().strip()
pad={"2":"abc","3":"def","4":"ghi","5":"jkl","6":"mno","7":"pqrs","8":"tuv","9":"wxyz"}
out=[]
def dfs(i,path):
    if i==len(d): out.append(path); return
    for c in pad[d[i]]: dfs(i+1,path+c)
if d: dfs(0,"")
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_09_07", topicId = "backtracking", topicOrder = 9, numberInTopic = 7, globalNumber = 81,
    title = "N-Queens", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Column + diagonal sets",
    problemDescription = "Count (and place) all distinct solutions for putting n queens on an n x n chessboard so no two attack each other.",
    approach = "Place one queen per row `r = 0..n-1`. Track occupied columns `col[c]`, positive diagonals `(r - c + n)`, and negative diagonals `(r + c)` in O(1) boolean arrays/sets.",
    algorithmSteps = listOf(
      "If row == n increment solution count and return.",
      "For c = 0..n-1: check col[c], diag1[r - c + n], diag2[r + c] are all false.",
      "Mark all 3 true -> recurse(r + 1) -> unmark all 3 false."
    ),
    sampleInput = "4", expectedOutput = "2",
    explanation = "On a 4x4 board there are exactly 2 valid non-attacking queen arrangements.",
    timeComplexity = "O(n!)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int n, ans=0, col[20], d1[40], d2[40];
void dfs(int r){
    if(r==n){ans++;return;}
    for(int c=0;c<n;c++) if(!col[c]&&!d1[r-c+n]&&!d2[r+c]){
        col[c]=d1[r-c+n]=d2[r+c]=1; dfs(r+1); col[c]=d1[r-c+n]=d2[r+c]=0;
    }
}
int main(void){scanf("%d",&n);dfs(0);printf("%d\n",ans);return 0;}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int n, ans=0; vector<bool> col,d1,d2;
void dfs(int r){
    if(r==n){ans++;return;}
    for(int c=0;c<n;++c) if(!col[c]&&!d1[r-c+n]&&!d2[r+c]){
        col[c]=d1[r-c+n]=d2[r+c]=true; dfs(r+1); col[c]=d1[r-c+n]=d2[r+c]=false;
    }
}
int main(){cin>>n;col.assign(n,false);d1.assign(2*n,false);d2.assign(2*n,false);dfs(0);cout<<ans<<"\n";return 0;}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int n, ans=0; static boolean[] col, d1, d2;
    static void dfs(int r){
        if(r==n){ans++;return;}
        for(int c=0;c<n;c++) if(!col[c]&&!d1[r-c+n]&&!d2[r+c]){
            col[c]=d1[r-c+n]=d2[r+c]=true; dfs(r+1); col[c]=d1[r-c+n]=d2[r+c]=false;
        }
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); n=sc.nextInt(); col=new boolean[n]; d1=new boolean[2*n]; d2=new boolean[2*n];
        dfs(0); System.out.println(ans);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
n=int(sys.stdin.read().strip())
col, d1, d2, ans = set(), set(), set(), 0
def dfs(r):
    global ans
    if r==n: ans+=1; return
    for c in range(n):
        if c not in col and (r-c) not in d1 and (r+c) not in d2:
            col.add(c); d1.add(r-c); d2.add(r+c)
            dfs(r+1)
            col.remove(c); d1.remove(r-c); d2.remove(r+c)
dfs(0); print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_09_08", topicId = "backtracking", topicOrder = 9, numberInTopic = 8, globalNumber = 82,
    title = "Sudoku Solver", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Try 1-9 with validity check",
    problemDescription = "Fill empty '.' cells of a 9x9 Sudoku board so every row, column, and 3x3 sub-box contains digits 1..9.",
    approach = "Pre-track used digits per row[9], col[9], box[9] (or check row/col/box). Scan empty cells sequentially, try digits 1..9 not violating row/col/box, and backtrack if no digit completes the board.",
    algorithmSteps = listOf(
      "Collect list of empty cells (or scan top-left to bottom-right).",
      "For current empty cell (r, c), try digit d = 1..9 valid in row r, col c, box (r/3)*3 + c/3.",
      "Place d and recurse; return true on full completion, else undo and try next digit."
    ),
    sampleInput = "53..7....\n6..195...\n.98....6.\n8...6...3\n4..8.3..1\n7...2...6\n.6....28.\n...419..5\n....8..79",
    expectedOutput = "534678912",
    explanation = "Backtracking resolves the solved board; first row becomes 534678912.",
    timeComplexity = "O(9^emptyCells) pruned", spaceComplexity = "O(81)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
char b[9][12];
int ok(int r,int c,char d){
    for(int i=0;i<9;i++){
        if(b[r][i]==d || b[i][c]==d || b[3*(r/3)+i/3][3*(c/3)+i%3]==d) return 0;
    }
    return 1;
}
int solve(int idx){
    while(idx<81 && b[idx/9][idx%9]!='.') idx++;
    if(idx==81) return 1;
    int r=idx/9, c=idx%9;
    for(char d='1';d<='9';d++) if(ok(r,c,d)){ b[r][c]=d; if(solve(idx+1)) return 1; b[r][c]='.'; }
    return 0;
}
int main(void){ for(int i=0;i<9;i++)scanf("%s",b[i]); solve(0); printf("%s\n", b[0]); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
bool ok(vector<string>& b,int r,int c,char d){
    for(int i=0;i<9;++i) if(b[r][i]==d||b[i][c]==d||b[3*(r/3)+i/3][3*(c/3)+i%3]==d) return false;
    return true;
}
bool solve(vector<string>& b,int idx){
    while(idx<81 && b[idx/9][idx%9]!='.') ++idx;
    if(idx==81) return true;
    int r=idx/9, c=idx%9;
    for(char d='1';d<='9';++d) if(ok(b,r,c,d)){ b[r][c]=d; if(solve(b,idx+1)) return true; b[r][c]='.'; }
    return false;
}
int main(){ vector<string> b(9); for(auto& s:b)cin>>s; solve(b,0); cout<<b[0]<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static boolean ok(char[][] b,int r,int c,char d){
        for(int i=0;i<9;i++) if(b[r][i]==d||b[i][c]==d||b[3*(r/3)+i/3][3*(c/3)+i%3]==d) return false;
        return true;
    }
    static boolean solve(char[][] b,int idx){
        while(idx<81 && b[idx/9][idx%9]!='.') idx++;
        if(idx==81) return true;
        int r=idx/9, c=idx%9;
        for(char d='1';d<='9';d++) if(ok(b,r,c,d)){ b[r][c]=d; if(solve(b,idx+1)) return true; b[r][c]='.'; }
        return false;
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); char[][] b=new char[9][];
        for(int i=0;i<9;i++) b[i]=sc.next().toCharArray();
        solve(b,0); System.out.println(new String(b[0]));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
b=[list(s) for s in sys.stdin.read().split()[:9]]
rows=[set() for _ in range(9)]; cols=[set() for _ in range(9)]; boxes=[set() for _ in range(9)]; empties=[]
for r in range(9):
    for c in range(9):
        if b[r][c]=='.': empties.append((r,c))
        else: v=b[r][c]; rows[r].add(v); cols[c].add(v); boxes[(r//3)*3+c//3].add(v)
def solve(k):
    if k==len(empties): return True
    r,c=empties[k]; bx=(r//3)*3+c//3
    for d in "123456789":
        if d not in rows[r] and d not in cols[c] and d not in boxes[bx]:
            b[r][c]=d; rows[r].add(d); cols[c].add(d); boxes[bx].add(d)
            if solve(k+1): return True
            b[r][c]='.'; rows[r].remove(d); cols[c].remove(d); boxes[bx].remove(d)
    return False
solve(0); print("".join(b[0]))""".trimIndent()
    )
  ),

  // ==================== 10. Graphs (12) ====================
  DsaInterviewQuestion(
    id = "q_10_01", topicId = "graphs", topicOrder = 10, numberInTopic = 1, globalNumber = 83,
    title = "Number of Islands", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "DFS/BFS flood fill",
    problemDescription = "Count the number of 4-directionally connected land ('1') islands in an m x n binary grid.",
    approach = "Scan all cells; when finding '1', increment island count and sink the entire connected component by mutating visited '1's to '0' via DFS/BFS.",
    algorithmSteps = listOf(
      "Loop r = 0..R-1, c = 0..C-1.",
      "Whenever grid[r][c] == '1': islands++, call floodFill(r, c) sinking adjacent '1's to '0'."
    ),
    sampleInput = "4 5\n11000\n11000\n00100\n00011", expectedOutput = "3",
    explanation = "Top-left 2x2 block, center singleton, and bottom-right pair form 3 islands.",
    timeComplexity = "O(R * C)", spaceComplexity = "O(R * C)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int R, C; char g[50][55];
void dfs(int r,int c){
    if(r<0||r>=R||c<0||c>=C||g[r][c]!='1') return;
    g[r][c]='0'; dfs(r+1,c); dfs(r-1,c); dfs(r,c+1); dfs(r,c-1);
}
int main(void){
    scanf("%d %d",&R,&C); for(int i=0;i<R;i++)scanf("%s",g[i]); int cnt=0;
    for(int r=0;r<R;r++) for(int c=0;c<C;c++) if(g[r][c]=='1'){cnt++; dfs(r,c);}
    printf("%d\n",cnt); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
void dfs(vector<string>& g,int r,int c){
    if(r<0||r>=(int)g.size()||c<0||c>=(int)g[0].size()||g[r][c]!='1') return;
    g[r][c]='0'; dfs(g,r+1,c); dfs(g,r-1,c); dfs(g,r,c+1); dfs(g,r,c-1);
}
int main(){
    int R,C,cnt=0; cin>>R>>C; vector<string> g(R); for(auto& s:g)cin>>s;
    for(int r=0;r<R;++r) for(int c=0;c<C;++c) if(g[r][c]=='1'){++cnt; dfs(g,r,c);}
    cout<<cnt<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void dfs(char[][] g,int r,int c){
        if(r<0||r>=g.length||c<0||c>=g[0].length||g[r][c]!='1') return;
        g[r][c]='0'; dfs(g,r+1,c); dfs(g,r-1,c); dfs(g,r,c+1); dfs(g,r,c-1);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int R=sc.nextInt(), C=sc.nextInt(), cnt=0;
        char[][] g=new char[R][]; for(int i=0;i<R;i++) g[i]=sc.next().toCharArray();
        for(int r=0;r<R;r++) for(int c=0;c<C;c++) if(g[r][c]=='1'){cnt++; dfs(g,r,c);}
        System.out.println(cnt);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
t=sys.stdin.read().split(); R,C=int(t[0]),int(t[1]); g=[list(s) for s in t[2:2+R]]; cnt=0
def dfs(r,c):
    if r<0 or r>=R or c<0 or c>=C or g[r][c]!='1': return
    g[r][c]='0'; dfs(r+1,c); dfs(r-1,c); dfs(r,c+1); dfs(r,c-1)
for r in range(R):
    for c in range(C):
        if g[r][c]=='1': cnt+=1; dfs(r,c)
print(cnt)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_02", topicId = "graphs", topicOrder = 10, numberInTopic = 2, globalNumber = 84,
    title = "Clone Graph", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "HashMap old -> new + DFS",
    problemDescription = "Deep-clone a connected undirected graph given node adjacency lists.",
    approach = "Maintain a `clones` HashMap `oldNode -> newNode`. On DFS(node): if node already mapped return `clones[node]`; otherwise create clone, store in map BEFORE recursing neighbors (to handle cycles!), and append cloned neighbors.",
    algorithmSteps = listOf(
      "If node == null return null; if node in clones return clones[node].",
      "Create copy = Node(node.val); store clones[node] = copy.",
      "For each nbr in node.neighbors: copy.neighbors.add(clone(nbr))."
    ),
    sampleInput = "4 4\n1 2\n2 3\n3 4\n4 1", expectedOutput = "1:[2,4] 2:[1,3] 3:[2,4] 4:[3,1]",
    explanation = "Storing `clones[node]` before recursing breaks cycles cleanly in O(V + E).",
    timeComplexity = "O(V + E)", spaceComplexity = "O(V)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int adj[30][30], deg[30], vis[30];
int main(void){
    int v,e,a,b; scanf("%d %d",&v,&e);
    for(int i=0;i<e;i++){scanf("%d %d",&a,&b); adj[a][deg[a]++]=b; adj[b][deg[b]++]=a;}
    for(int i=1;i<=v;i++){
        printf("%d:[", i);
        for(int j=0;j<deg[i];j++) printf("%d%s", adj[i][j], j+1==deg[i]?"]":",");
        printf("%s", i==v?"\n":" ");
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <unordered_map>
#include <vector>
using namespace std;
struct Node{int val; vector<Node*> nbr; Node(int v):val(v){}};
Node* clone(Node* u, unordered_map<Node*,Node*>& mp){
    if(!u) return nullptr; if(mp.count(u)) return mp[u];
    Node* c=new Node(u->val); mp[u]=c;
    for(Node* v:u->nbr) c->nbr.push_back(clone(v,mp));
    return c;
}
int main(){
    int v,e,a,b; cin>>v>>e; vector<Node*> g(v+1); for(int i=1;i<=v;++i) g[i]=new Node(i);
    for(int i=0;i<e;++i){cin>>a>>b; g[a]->nbr.push_back(g[b]); g[b]->nbr.push_back(g[a]);}
    unordered_map<Node*,Node*> mp; Node* c1=clone(g[1],mp);
    for(int i=1;i<=v;++i){
        Node* cp=mp[g[i]]; cout<<cp->val<<":[";
        for(size_t j=0;j<cp->nbr.size();++j) cout<<cp->nbr[j]->val<<(j+1==cp->nbr.size()?"]":",");
        cout<<(i==v?"\n":" ");
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; List<Node> nbr=new ArrayList<>(); Node(int x){v=x;}}
    static Map<Node,Node> mp=new HashMap<>();
    static Node clone(Node u){
        if(u==null) return null; if(mp.containsKey(u)) return mp.get(u);
        Node c=new Node(u.v); mp.put(u,c); for(Node x:u.nbr) c.nbr.add(clone(x)); return c;
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int v=sc.nextInt(), e=sc.nextInt();
        Node[] g=new Node[v+1]; for(int i=1;i<=v;i++) g[i]=new Node(i);
        for(int i=0;i<e;i++){int a=sc.nextInt(),b=sc.nextInt(); g[a].nbr.add(g[b]); g[b].nbr.add(g[a]);}
        clone(g[1]); StringBuilder sb=new StringBuilder();
        for(int i=1;i<=v;i++){
            Node c=mp.get(g[i]); if(i>1) sb.append(' '); sb.append(c.v).append(":[");
            for(int j=0;j<c.nbr.size();j++) sb.append(c.nbr.get(j).v).append(j+1==c.nbr.size()?']':',');
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v): self.v=v; self.nbr=[]
d=list(map(int,sys.stdin.read().split())); v,e=d[0],d[1]
g=[None]+[Node(i) for i in range(1,v+1)]
for i in range(e): a,b=d[2+2*i],d[3+2*i]; g[a].nbr.append(g[b]); g[b].nbr.append(g[a])
mp={}
def clone(u):
    if u in mp: return mp[u]
    c=Node(u.v); mp[u]=c; c.nbr=[clone(x) for x in u.nbr]; return c
clone(g[1])
print(" ".join(f"{mp[g[i]].v}:["+",".join(str(x.v) for x in mp[g[i]].nbr)+"]" for i in range(1,v+1)))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_03", topicId = "graphs", topicOrder = 10, numberInTopic = 3, globalNumber = 85,
    title = "Rotting Oranges", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Multi-source BFS",
    problemDescription = "In a grid of 0 (empty), 1 (fresh), and 2 (rotten), rotten oranges rot 4-adjacent fresh ones every minute. Find minimum minutes until none are fresh (-1 if impossible).",
    approach = "Enqueue ALL initially rotten cells at minute 0 and count total `fresh`. Run level-order BFS; each wave turns adjacent fresh cells rotten (`fresh--`) and increments minutes.",
    algorithmSteps = listOf(
      "Enqueue every (r, c) with grid[r][c] == 2; count fresh cells.",
      "While queue not empty and fresh > 0: process one BFS wave, rotting neighbors and decrementing fresh; mins++.",
      "Return fresh == 0 ? mins : -1."
    ),
    sampleInput = "3 3\n2 1 1\n1 1 0\n0 1 1", expectedOutput = "4",
    explanation = "Multi-source wave reaches the bottom-right corner orange in exactly 4 minutes.",
    timeComplexity = "O(R * C)", spaceComplexity = "O(R * C)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int R,C,g[30][30],qr[900],qc[900],f=0,b=0,fresh=0,mins=0;
    scanf("%d %d",&R,&C);
    for(int r=0;r<R;r++) for(int c=0;c<C;c++){
        scanf("%d",&g[r][c]); if(g[r][c]==2){qr[b]=r;qc[b++]=c;} else if(g[r][c]==1) fresh++;
    }
    int dr[4]={-1,1,0,0}, dc[4]={0,0,-1,1};
    while(f<b && fresh>0){
        int sz=b-f; mins++;
        while(sz--){
            int r=qr[f], c=qc[f++];
            for(int d=0;d<4;d++){
                int nr=r+dr[d], nc=c+dc[d];
                if(nr>=0&&nr<R&&nc>=0&&nc<C&&g[nr][nc]==1){g[nr][nc]=2;fresh--;qr[b]=nr;qc[b++]=nc;}
            }
        }
    }
    printf("%d\n", fresh==0?mins:-1); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int R,C,fresh=0,mins=0; cin>>R>>C; vector<vector<int>> g(R,vector<int>(C)); queue<pair<int,int>> q;
    for(int r=0;r<R;++r) for(int c=0;c<C;++c){cin>>g[r][c]; if(g[r][c]==2)q.push({r,c}); else if(g[r][c]==1)fresh++;}
    int dr[4]={-1,1,0,0}, dc[4]={0,0,-1,1};
    while(!q.empty() && fresh>0){
        int sz=q.size(); mins++;
        while(sz--){
            auto [r,c]=q.front(); q.pop();
            for(int d=0;d<4;++d){
                int nr=r+dr[d], nc=c+dc[d];
                if(nr>=0&&nr<R&&nc>=0&&nc<C&&g[nr][nc]==1){g[nr][nc]=2;fresh--;q.push({nr,nc});}
            }
        }
    }
    cout<<(fresh==0?mins:-1)<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int R=sc.nextInt(), C=sc.nextInt(), fresh=0, mins=0;
        int[][] g=new int[R][C]; Queue<int[]> q=new ArrayDeque<>();
        for(int r=0;r<R;r++) for(int c=0;c<C;c++){g[r][c]=sc.nextInt(); if(g[r][c]==2)q.offer(new int[]{r,c}); else if(g[r][c]==1)fresh++;}
        int[] dr={-1,1,0,0}, dc={0,0,-1,1};
        while(!q.isEmpty() && fresh>0){
            int sz=q.size(); mins++;
            while(sz-->0){
                int[] cur=q.poll();
                for(int d=0;d<4;d++){
                    int nr=cur[0]+dr[d], nc=cur[1]+dc[d];
                    if(nr>=0&&nr<R&&nc>=0&&nc<C&&g[nr][nc]==1){g[nr][nc]=2;fresh--;q.offer(new int[]{nr,nc});}
                }
            }
        }
        System.out.println(fresh==0?mins:-1);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
d=list(map(int,sys.stdin.read().split())); R,C=d[0],d[1]
g=[d[2+r*C:2+(r+1)*C] for r in range(R)]; q=deque(); fresh=mins=0
for r in range(R):
    for c in range(C):
        if g[r][c]==2: q.append((r,c))
        elif g[r][c]==1: fresh+=1
while q and fresh>0:
    mins+=1
    for _ in range(len(q)):
        r,c=q.popleft()
        for nr,nc in ((r-1,c),(r+1,c),(r,c-1),(r,c+1)):
            if 0<=nr<R and 0<=nc<C and g[nr][nc]==1: g[nr][nc]=2; fresh-=1; q.append((nr,nc))
print(mins if fresh==0 else -1)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_04", topicId = "graphs", topicOrder = 10, numberInTopic = 4, globalNumber = 86,
    title = "Course Schedule (I & II)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Topological sort / cycle detection",
    problemDescription = "Given n courses and prerequisite pairs [course, prereq], check if all courses can finish (I) and output a valid topological order (II).",
    approach = "Kahn's BFS Topological Sort: compute indegree[course], push all 0-indegree courses into a queue, pop and decrement dependents' indegree; valid iff all n courses are processed.",
    algorithmSteps = listOf(
      "Build adjacency prereq -> course and indegree[course]++.",
      "Enqueue all i with indegree[i] == 0.",
      "While queue not empty: pop u, emit u, decrement indegree[v] and enqueue if 0."
    ),
    sampleInput = "4 4\n1 0\n2 0\n3 1\n3 2", expectedOutput = "0 1 2 3",
    explanation = "0 has indegree 0 first, unlocking 1 and 2, which together unlock 3.",
    timeComplexity = "O(V + E)", spaceComplexity = "O(V + E)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,m,a,b,adj[50][50],deg[50]={0},ind[50]={0},q[50],f=0,bk=0,ord[50],cnt=0;
    scanf("%d %d",&n,&m);
    for(int i=0;i<m;i++){scanf("%d %d",&a,&b); adj[b][deg[b]++]=a; ind[a]++;}
    for(int i=0;i<n;i++) if(ind[i]==0) q[bk++]=i;
    while(f<bk){int u=q[f++]; ord[cnt++]=u; for(int i=0;i<deg[u];i++){int v=adj[u][i]; if(--ind[v]==0) q[bk++]=v;}}
    if(cnt<n) printf("Cycle\n"); else {for(int i=0;i<n;i++) printf("%d%s",ord[i],i+1==n?"\n":" ");}
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n,m,a,b; cin>>n>>m; vector<vector<int>> adj(n); vector<int> ind(n,0), ord;
    for(int i=0;i<m;++i){cin>>a>>b; adj[b].push_back(a); ind[a]++;}
    queue<int> q; for(int i=0;i<n;++i) if(ind[i]==0) q.push(i);
    while(!q.empty()){int u=q.front();q.pop();ord.push_back(u);for(int v:adj[u]) if(--ind[v]==0) q.push(v);}
    if((int)ord.size()<n) cout<<"Cycle\n";
    else {for(int i=0;i<n;++i) cout<<ord[i]<<(i+1==n?"\n":" ");}
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), m=sc.nextInt();
        List<List<Integer>> adj=new ArrayList<>(); for(int i=0;i<n;i++)adj.add(new ArrayList<>());
        int[] ind=new int[n];
        for(int i=0;i<m;i++){int a=sc.nextInt(),b=sc.nextInt(); adj.get(b).add(a); ind[a]++;}
        Queue<Integer> q=new ArrayDeque<>(); for(int i=0;i<n;i++) if(ind[i]==0) q.offer(i);
        List<Integer> ord=new ArrayList<>();
        while(!q.isEmpty()){int u=q.poll(); ord.add(u); for(int v:adj.get(u)) if(--ind[v]==0) q.offer(v);}
        if(ord.size()<n) System.out.println("Cycle");
        else {StringBuilder sb=new StringBuilder(); for(int i=0;i<n;i++) sb.append(i>0?" ":"").append(ord.get(i)); System.out.println(sb);}
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
d=list(map(int,sys.stdin.read().split())); n,m=d[0],d[1]
adj=[[] for _ in range(n)]; ind=[0]*n
for i in range(m): a,b=d[2+2*i],d[3+2*i]; adj[b].append(a); ind[a]+=1
q=deque(i for i in range(n) if ind[i]==0); ord_l=[]
while q:
    u=q.popleft(); ord_l.append(u)
    for v in adj[u]:
        ind[v]-=1
        if ind[v]==0: q.append(v)
print("Cycle" if len(ord_l)<n else " ".join(map(str,ord_l)))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_05", topicId = "graphs", topicOrder = 10, numberInTopic = 5, globalNumber = 87,
    title = "Pacific Atlantic Water Flow", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "DFS from the oceans",
    problemDescription = "Find all cells in an R x C height matrix where rain water can flow (non-increasing height) to BOTH Pacific (top/left edges) and Atlantic (bottom/right edges).",
    approach = "Instead of searching downhill from every cell, search UPHILL (`nextH >= currH`) starting simultaneously from Pacific borders and Atlantic borders, then intersect both visited sets.",
    algorithmSteps = listOf(
      "Create boolean grids pac[R][C] and atl[R][C].",
      "Run uphill DFS from top/left borders into pac, and bottom/right borders into atl.",
      "Collect all (r, c) where pac[r][c] && atl[r][c]."
    ),
    sampleInput = "3 3\n1 2 3\n8 9 4\n7 6 5", expectedOutput = "(0,2) (1,0) (1,1) (1,2) (2,0)",
    explanation = "Uphill traversal from oceans converges in O(R * C) without repeated searches.",
    timeComplexity = "O(R * C)", spaceComplexity = "O(R * C)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int R, C, h[30][30], pac[30][30], atl[30][30];
void dfs(int r,int c,int vis[30][30],int prev){
    if(r<0||r>=R||c<0||c>=C||vis[r][c]||h[r][c]<prev) return;
    vis[r][c]=1;
    dfs(r+1,c,vis,h[r][c]); dfs(r-1,c,vis,h[r][c]); dfs(r,c+1,vis,h[r][c]); dfs(r,c-1,vis,h[r][c]);
}
int main(void){
    scanf("%d %d",&R,&C); for(int r=0;r<R;r++) for(int c=0;c<C;c++) scanf("%d",&h[r][c]);
    for(int r=0;r<R;r++){dfs(r,0,pac,0); dfs(r,C-1,atl,0);}
    for(int c=0;c<C;c++){dfs(0,c,pac,0); dfs(R-1,c,atl,0);}
    int first=1;
    for(int r=0;r<R;r++) for(int c=0;c<C;c++) if(pac[r][c]&&atl[r][c]){printf("%s(%d,%d)",first?"":" ",r,c);first=0;}
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
void dfs(int r,int c,int prev,const vector<vector<int>>& h,vector<vector<bool>>& vis){
    int R=h.size(), C=h[0].size();
    if(r<0||r>=R||c<0||c>=C||vis[r][c]||h[r][c]<prev) return;
    vis[r][c]=true;
    dfs(r+1,c,h[r][c],h,vis); dfs(r-1,c,h[r][c],h,vis); dfs(r,c+1,h[r][c],h,vis); dfs(r,c-1,h[r][c],h,vis);
}
int main(){
    int R,C; cin>>R>>C; vector<vector<int>> h(R,vector<int>(C));
    for(int r=0;r<R;++r) for(int c=0;c<C;++c) cin>>h[r][c];
    vector<vector<bool>> pac(R,vector<bool>(C)), atl(R,vector<bool>(C));
    for(int r=0;r<R;++r){dfs(r,0,-1e9,h,pac); dfs(r,C-1,-1e9,h,atl);}
    for(int c=0;c<C;++c){dfs(0,c,-1e9,h,pac); dfs(R-1,c,-1e9,h,atl);}
    bool first=true;
    for(int r=0;r<R;++r) for(int c=0;c<C;++c) if(pac[r][c]&&atl[r][c]){cout<<(first?"":" ")<<"("<<r<<","<<c<<")";first=false;}
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void dfs(int r,int c,int prev,int[][] h,boolean[][] vis){
        if(r<0||r>=h.length||c<0||c>=h[0].length||vis[r][c]||h[r][c]<prev) return;
        vis[r][c]=true;
        dfs(r+1,c,h[r][c],h,vis); dfs(r-1,c,h[r][c],h,vis); dfs(r,c+1,h[r][c],h,vis); dfs(r,c-1,h[r][c],h,vis);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int R=sc.nextInt(), C=sc.nextInt(); int[][] h=new int[R][C];
        for(int r=0;r<R;r++) for(int c=0;c<C;c++) h[r][c]=sc.nextInt();
        boolean[][] pac=new boolean[R][C], atl=new boolean[R][C];
        for(int r=0;r<R;r++){dfs(r,0,Integer.MIN_VALUE,h,pac); dfs(r,C-1,Integer.MIN_VALUE,h,atl);}
        for(int c=0;c<C;c++){dfs(0,c,Integer.MIN_VALUE,h,pac); dfs(R-1,c,Integer.MIN_VALUE,h,atl);}
        StringBuilder sb=new StringBuilder();
        for(int r=0;r<R;r++) for(int c=0;c<C;c++) if(pac[r][c]&&atl[r][c]){if(sb.length()>0)sb.append(' '); sb.append('(').append(r).append(',').append(c).append(')');}
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); R,C=d[0],d[1]
h=[d[2+r*C:2+(r+1)*C] for r in range(R)]
pac,atl=set(),set()
def dfs(r,c,vis,prev):
    if r<0 or r>=R or c<0 or c>=C or (r,c) in vis or h[r][c]<prev: return
    vis.add((r,c))
    for nr,nc in ((r+1,c),(r-1,c),(r,c+1),(r,c-1)): dfs(nr,nc,vis,h[r][c])
for r in range(R): dfs(r,0,pac,-10**9); dfs(r,C-1,atl,-10**9)
for c in range(C): dfs(0,c,pac,-10**9); dfs(R-1,c,atl,-10**9)
print(" ".join(f"({r},{c})" for r in range(R) for c in range(C) if (r,c) in pac and (r,c) in atl))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_06", topicId = "graphs", topicOrder = 10, numberInTopic = 6, globalNumber = 88,
    title = "Surrounded Regions", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Mark border-connected cells",
    problemDescription = "Capture all 'O' regions completely surrounded by 'X' on a board by flipping surrounded 'O's to 'X' (border-connected 'O's survive).",
    approach = "Start DFS/BFS from every 'O' on the 4 borders and temporarily mark connected 'O's as 'T'. Afterwards flip remaining 'O' -> 'X' and restore 'T' -> 'O'.",
    algorithmSteps = listOf(
      "Run DFS from border 'O's marking reachable cells 'T'.",
      "Sweep board: turn 'O' into 'X' and 'T' back into 'O'."
    ),
    sampleInput = "4 4\nXXXX\nXOOX\nXXOX\nXOXX", expectedOutput = "XXXX\nXXXX\nXXXX\nXOXX",
    explanation = "Bottom-row 'O' touches border so it survives; interior 'O's become 'X'.",
    timeComplexity = "O(R * C)", spaceComplexity = "O(R * C)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int R,C; char b[30][35];
void dfs(int r,int c){ if(r<0||r>=R||c<0||c>=C||b[r][c]!='O')return; b[r][c]='T'; dfs(r+1,c);dfs(r-1,c);dfs(r,c+1);dfs(r,c-1); }
int main(void){
    scanf("%d %d",&R,&C); for(int i=0;i<R;i++) scanf("%s",b[i]);
    for(int r=0;r<R;r++){dfs(r,0); dfs(r,C-1);} for(int c=0;c<C;c++){dfs(0,c); dfs(R-1,c);}
    for(int r=0;r<R;r++){ for(int c=0;c<C;c++) b[r][c]=(b[r][c]=='T')?'O':'X'; printf("%s\n",b[r]); }
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <string>
#include <vector>
using namespace std;
void dfs(vector<string>& b,int r,int c){
    if(r<0||r>=(int)b.size()||c<0||c>=(int)b[0].size()||b[r][c]!='O') return;
    b[r][c]='T'; dfs(b,r+1,c); dfs(b,r-1,c); dfs(b,r,c+1); dfs(b,r,c-1);
}
int main(){
    int R,C; cin>>R>>C; vector<string> b(R); for(auto& s:b)cin>>s;
    for(int r=0;r<R;++r){dfs(b,r,0); dfs(b,r,C-1);} for(int c=0;c<C;++c){dfs(b,0,c); dfs(b,R-1,c);}
    for(int r=0;r<R;++r){ for(int c=0;c<C;++c) b[r][c]=(b[r][c]=='T'?'O':'X'); cout<<b[r]<<"\n"; }
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static void dfs(char[][] b,int r,int c){
        if(r<0||r>=b.length||c<0||c>=b[0].length||b[r][c]!='O') return;
        b[r][c]='T'; dfs(b,r+1,c); dfs(b,r-1,c); dfs(b,r,c+1); dfs(b,r,c-1);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int R=sc.nextInt(), C=sc.nextInt(); char[][] b=new char[R][];
        for(int i=0;i<R;i++) b[i]=sc.next().toCharArray();
        for(int r=0;r<R;r++){dfs(b,r,0); dfs(b,r,C-1);} for(int c=0;c<C;c++){dfs(b,0,c); dfs(b,R-1,c);}
        for(int r=0;r<R;r++){ for(int c=0;c<C;c++) b[r][c]=(b[r][c]=='T'?'O':'X'); System.out.println(new String(b[r])); }
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
t=sys.stdin.read().split(); R,C=int(t[0]),int(t[1]); b=[list(s) for s in t[2:2+R]]
def dfs(r,c):
    if 0<=r<R and 0<=c<C and b[r][c]=='O':
        b[r][c]='T'; dfs(r+1,c); dfs(r-1,c); dfs(r,c+1); dfs(r,c-1)
for r in range(R): dfs(r,0); dfs(r,C-1)
for c in range(C): dfs(0,c); dfs(R-1,c)
for r in range(R): print("".join('O' if ch=='T' else 'X' for ch in b[r]))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_07", topicId = "graphs", topicOrder = 10, numberInTopic = 7, globalNumber = 89,
    title = "Number of Connected Components", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Union-Find",
    problemDescription = "Given n nodes (0..n-1) and undirected edges, count the number of connected components.",
    approach = "Initialize Disjoint Set Union (Union-Find) with `components = n`. Each union(u, v) whose roots differ merges the sets and decrements `components` by 1.",
    algorithmSteps = listOf(
      "Init parent[i] = i, rank[i] = 1, components = n.",
      "For each edge (u, v): find rootU, rootV; if distinct, union by rank and components--.",
      "Return components."
    ),
    sampleInput = "5 3\n0 1\n1 2\n3 4", expectedOutput = "2",
    explanation = "Edges merge {0,1,2} and {3,4}, reducing 5 isolated components down to 2.",
    timeComplexity = "O(E * alpha(V))", spaceComplexity = "O(V)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int p[200];
int find(int x){ return p[x]==x ? x : (p[x]=find(p[x])); }
int main(void){
    int n,e,a,b; scanf("%d %d",&n,&e); int comp=n;
    for(int i=0;i<n;i++) p[i]=i;
    while(e--){ scanf("%d %d",&a,&b); int ra=find(a),rb=find(b); if(ra!=rb){p[rb]=ra; comp--;} }
    printf("%d\n",comp); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <numeric>
#include <vector>
using namespace std;
int find(vector<int>& p,int x){return p[x]==x?x:p[x]=find(p,p[x]);}
int main(){
    int n,e,a,b; cin>>n>>e; vector<int> p(n); iota(p.begin(),p.end(),0); int comp=n;
    while(e--){cin>>a>>b; int ra=find(p,a),rb=find(p,b); if(ra!=rb){p[rb]=ra; comp--;}}
    cout<<comp<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int find(int[] p,int x){return p[x]==x?x:(p[x]=find(p,p[x]));}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), e=sc.nextInt(), comp=n;
        int[] p=new int[n]; for(int i=0;i<n;i++) p[i]=i;
        for(int i=0;i<e;i++){int ra=find(p,sc.nextInt()), rb=find(p,sc.nextInt()); if(ra!=rb){p[rb]=ra; comp--;}}
        System.out.println(comp);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n,e=d[0],d[1]; p=list(range(n)); comp=n
def find(x):
    while p[x]!=x: p[x]=p[p[x]]; x=p[x]
    return x
for i in range(e):
    ra,rb=find(d[2+2*i]),find(d[3+2*i])
    if ra!=rb: p[rb]=ra; comp-=1
print(comp)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_08", topicId = "graphs", topicOrder = 10, numberInTopic = 8, globalNumber = 90,
    title = "Graph Valid Tree / Redundant Connection", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Union-Find cycle check",
    problemDescription = "Check whether an undirected graph is a valid tree (acyclic and fully connected, or identify the redundant edge forming a cycle).",
    approach = "A graph of n nodes is a valid tree iff it has exactly n - 1 edges AND adding all edges via Union-Find produces zero same-root cycles.",
    algorithmSteps = listOf(
      "If edges.size != n - 1 return false (disconnected or has cycle).",
      "Initialize Union-Find over 0..n-1.",
      "For each edge (u, v): if find(u) == find(v) a cycle (redundant edge) exists -> return false.",
      "Return true."
    ),
    sampleInput = "5 4\n0 1\n0 2\n0 3\n1 4", expectedOutput = "true",
    explanation = "Four edges connect all 5 vertices with zero same-component cycle unions.",
    timeComplexity = "O(V * alpha(V))", spaceComplexity = "O(V)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int p[200];
int find(int x){ return p[x]==x?x:(p[x]=find(p[x])); }
int main(void){
    int n,e,a,b; scanf("%d %d",&n,&e); for(int i=0;i<n;i++)p[i]=i;
    if(e!=n-1){printf("false\n");return 0;}
    for(int i=0;i<e;i++){ scanf("%d %d",&a,&b); int ra=find(a),rb=find(b); if(ra==rb){printf("false\n");return 0;} p[rb]=ra; }
    printf("true\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <numeric>
#include <vector>
using namespace std;
int find(vector<int>& p,int x){return p[x]==x?x:p[x]=find(p,p[x]);}
int main(){
    int n,e,a,b; cin>>n>>e; if(e!=n-1){cout<<"false\n";return 0;}
    vector<int> p(n); iota(p.begin(),p.end(),0);
    while(e--){cin>>a>>b; int ra=find(p,a),rb=find(p,b); if(ra==rb){cout<<"false\n";return 0;} p[rb]=ra;}
    cout<<"true\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int find(int[] p,int x){return p[x]==x?x:(p[x]=find(p,p[x]));}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), e=sc.nextInt();
        if(e!=n-1){System.out.println("false");return;}
        int[] p=new int[n]; for(int i=0;i<n;i++)p[i]=i;
        for(int i=0;i<e;i++){int ra=find(p,sc.nextInt()),rb=find(p,sc.nextInt()); if(ra==rb){System.out.println("false");return;} p[rb]=ra;}
        System.out.println("true");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n,e=d[0],d[1]
if e!=n-1: print("false"); sys.exit(0)
p=list(range(n))
def find(x):
    while p[x]!=x: p[x]=p[p[x]]; x=p[x]
    return x
ok=True
for i in range(e):
    ra,rb=find(d[2+2*i]),find(d[3+2*i])
    if ra==rb: ok=False; break
    p[rb]=ra
print("true" if ok else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_09", topicId = "graphs", topicOrder = 10, numberInTopic = 9, globalNumber = 91,
    title = "Word Ladder", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "BFS on word states",
    problemDescription = "Find shortest transformation sequence length from beginWord to endWord changing 1 letter at a time through words in wordList (0 if impossible).",
    approach = "Model each word as a graph vertex; run shortest-path BFS from beginWord generating single-character mutations against a HashSet dictionary (removing visited words immediately).",
    algorithmSteps = listOf(
      "Put wordList in HashSet dict; if endWord not in dict return 0.",
      "Push (beginWord, 1) to BFS queue.",
      "Pop word; try replacing each index i with 'a'..'z'; if candidate == endWord return steps + 1; if in dict enqueue and erase from dict."
    ),
    sampleInput = "hit cog 6\nhot dot dog lot log cog", expectedOutput = "5",
    explanation = "hit -> hot -> dot -> dog -> cog uses 5 words total.",
    timeComplexity = "O(N * L^2)", spaceComplexity = "O(N * L)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int diff1(const char* a,const char* b){int d=0;for(int i=0;a[i];i++)if(a[i]!=b[i]&&++d>1)return 0;return d==1;}
int main(void){
    char beg[20],end[20],w[100][20]; int n,vis[100]={0},q[105],qs[105],f=0,b=0;
    scanf("%s %s %d",beg,end,&n); for(int i=0;i<n;i++) scanf("%s",w[i]);
    q[b]=-1; qs[b++]=1;
    while(f<b){
        int ui=q[f], st=qs[f++]; const char* cur=(ui==-1)?beg:w[ui];
        if(strcmp(cur,end)==0){printf("%d\n",st);return 0;}
        for(int i=0;i<n;i++) if(!vis[i] && diff1(cur,w[i])){vis[i]=1; q[b]=i; qs[b++]=st+1;}
    }
    printf("0\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <string>
#include <unordered_set>
using namespace std;
int main(){
    string beg,end,x; int n; cin>>beg>>end>>n; unordered_set<string> dict;
    while(n--){cin>>x; dict.insert(x);}
    if(!dict.count(end)){cout<<"0\n";return 0;}
    queue<pair<string,int>> q; q.push({beg,1});
    while(!q.empty()){
        auto [w,st]=q.front(); q.pop();
        if(w==end){cout<<st<<"\n";return 0;}
        for(size_t i=0;i<w.size();++i){
            char orig=w[i];
            for(char c='a';c<='z';++c){ w[i]=c; if(dict.erase(w)) q.push({w,st+1}); }
            w[i]=orig;
        }
    }
    cout<<"0\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); String beg=sc.next(), end=sc.next(); int n=sc.nextInt();
        Set<String> dict=new HashSet<>(); for(int i=0;i<n;i++) dict.add(sc.next());
        if(!dict.contains(end)){System.out.println(0);return;}
        Queue<String> q=new ArrayDeque<>(); q.offer(beg); int steps=1;
        while(!q.isEmpty()){
            for(int sz=q.size();sz>0;sz--){
                String w=q.poll(); if(w.equals(end)){System.out.println(steps);return;}
                char[] ch=w.toCharArray();
                for(int i=0;i<ch.length;i++){
                    char orig=ch[i];
                    for(char c='a';c<='z';c++){ch[i]=c; String nx=new String(ch); if(dict.remove(nx)) q.offer(nx);}
                    ch[i]=orig;
                }
            }
            steps++;
        }
        System.out.println(0);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
t=sys.stdin.read().split(); beg,end,n=t[0],t[1],int(t[2]); word_set=set(t[3:3+n])
if end not in word_set: print(0); sys.exit(0)
q=deque([(beg,1)])
while q:
    w,st=q.popleft()
    if w==end: print(st); sys.exit(0)
    for i in range(len(w)):
        for c in "abcdefghijklmnopqrstuvwxyz":
            nx=w[:i]+c+w[i+1:]
            if nx in word_set: word_set.remove(nx); q.append((nx,st+1))
print(0)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_10", topicId = "graphs", topicOrder = 10, numberInTopic = 10, globalNumber = 92,
    title = "Network Delay Time", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Dijkstra",
    problemDescription = "Given directed weighted edges (u, v, w) on nodes 1..n and source k, compute time for signal to reach all n nodes (-1 if unreachable).",
    approach = "Run Dijkstra's algorithm with a Min-Heap starting from `(0, k)`. Skip popped entries where `d > dist[u]`. Result is `max(dist[1..n])` if all reachable.",
    algorithmSteps = listOf(
      "Init dist[1..n] = INF, dist[k] = 0, push (0, k) to min-heap.",
      "While heap not empty: pop (d, u); skip if d > dist[u].",
      "Relax edges (u -> v, w): if d + w < dist[v] update dist[v] and push.",
      "Take max over dist[1..n]; return -1 if any equals INF."
    ),
    sampleInput = "4 3 2\n2 1 1\n2 3 1\n3 4 1", expectedOutput = "2",
    explanation = "From node 2: dist[1]=1, dist[2]=0, dist[3]=1, dist[4]=2 -> max delay is 2.",
    timeComplexity = "O(E log V)", spaceComplexity = "O(V + E)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#define INF 1000000000
int main(void){
    int n,m,k,u,v,w,g[50][50],dist[50],vis[50]={0};
    scanf("%d %d %d",&n,&m,&k);
    for(int i=1;i<=n;i++){dist[i]=INF; for(int j=1;j<=n;j++)g[i][j]=INF;}
    for(int i=0;i<m;i++){scanf("%d %d %d",&u,&v,&w); if(w<g[u][v])g[u][v]=w;}
    dist[k]=0;
    for(int step=0;step<n;step++){
        int best=-1; for(int i=1;i<=n;i++) if(!vis[i]&&(best<0||dist[i]<dist[best])) best=i;
        if(best<0||dist[best]==INF) break;
        vis[best]=1;
        for(int nxt=1;nxt<=n;nxt++) if(dist[best]+g[best][nxt]<dist[nxt]) dist[nxt]=dist[best]+g[best][nxt];
    }
    int ans=0; for(int i=1;i<=n;i++){if(dist[i]==INF){printf("-1\n");return 0;} if(dist[i]>ans)ans=dist[i];}
    printf("%d\n",ans); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n,m,k,u,v,w; cin>>n>>m>>k; vector<vector<pair<int,int>>> adj(n+1);
    while(m--){cin>>u>>v>>w; adj[u].push_back({v,w});}
    vector<int> dist(n+1,1e9); dist[k]=0;
    priority_queue<pair<int,int>,vector<pair<int,int>>,greater<pair<int,int>>> pq;
    pq.push({0,k});
    while(!pq.empty()){
        auto [d,cur]=pq.top(); pq.pop(); if(d>dist[cur]) continue;
        for(auto [nxt,wt]:adj[cur]) if(d+wt<dist[nxt]){dist[nxt]=d+wt; pq.push({dist[nxt],nxt});}
    }
    int ans=0; for(int i=1;i<=n;++i){if(dist[i]>=1e9){cout<<"-1\n";return 0;} ans=max(ans,dist[i]);}
    cout<<ans<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), m=sc.nextInt(), k=sc.nextInt();
        List<List<int[]>> adj=new ArrayList<>(); for(int i=0;i<=n;i++) adj.add(new ArrayList<>());
        for(int i=0;i<m;i++) adj.get(sc.nextInt()).add(new int[]{sc.nextInt(), sc.nextInt()});
        int[] dist=new int[n+1]; Arrays.fill(dist, Integer.MAX_VALUE); dist[k]=0;
        PriorityQueue<int[]> pq=new PriorityQueue<>(Comparator.comparingInt(a->a[0]));
        pq.offer(new int[]{0,k});
        while(!pq.isEmpty()){
            int[] cur=pq.poll(); if(cur[0]>dist[cur[1]]) continue;
            for(int[] e:adj.get(cur[1])) if(cur[0]+e[1]<dist[e[0]]){dist[e[0]]=cur[0]+e[1]; pq.offer(new int[]{dist[e[0]],e[0]});}
        }
        int ans=0; for(int i=1;i<=n;i++){if(dist[i]==Integer.MAX_VALUE){System.out.println(-1);return;} ans=Math.max(ans,dist[i]);}
        System.out.println(ans);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
d=list(map(int,sys.stdin.read().split())); n,m,k=d[0],d[1],d[2]
adj=[[] for _ in range(n+1)]
for i in range(m): adj[d[3+3*i]].append((d[4+3*i],d[5+3*i]))
dist=[10**9]*(n+1); dist[k]=0; h=[(0,k)]
while h:
    curd,u=heapq.heappop(h)
    if curd>dist[u]: continue
    for v,w in adj[u]:
        if curd+w<dist[v]: dist[v]=curd+w; heapq.heappush(h,(dist[v],v))
mx=max(dist[1:])
print(-1 if mx>=10**9 else mx)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_11", topicId = "graphs", topicOrder = 10, numberInTopic = 11, globalNumber = 93,
    title = "Cheapest Flights Within K Stops", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Bellman-Ford / BFS",
    problemDescription = "Find cheapest flight cost from src to dst using at most k intermediate stops (at most k + 1 edges).",
    approach = "Run Bellman-Ford for exactly k + 1 iterations. Crucial: clone `prices` into `tmp` each round so edges in round i only build upon paths of length <= i - 1.",
    algorithmSteps = listOf(
      "Init prices[0..n-1] = INF, prices[src] = 0.",
      "Repeat k + 1 times: copy prices -> tmp; relax every edge (u -> v, w) using prices[u] + w < tmp[v].",
      "Set prices = tmp; return prices[dst] == INF ? -1 : prices[dst]."
    ),
    sampleInput = "4 5 0 3 1\n0 1 100\n1 2 100\n2 0 100\n1 3 600\n2 3 200", expectedOutput = "700",
    explanation = "Direct path with 1 stop (0 -> 1 -> 3) costs 100 + 600 = 700 (cheaper 0->1->2->3 uses 2 stops).",
    timeComplexity = "O((k + 1) * E)", spaceComplexity = "O(V)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#define INF 1000000000
int main(void){
    int n,m,src,dst,k,u[100],v[100],w[100],p[100],tmp[100];
    scanf("%d %d %d %d %d",&n,&m,&src,&dst,&k);
    for(int i=0;i<m;i++) scanf("%d %d %d",&u[i],&v[i],&w[i]);
    for(int i=0;i<n;i++) p[i]=INF; p[src]=0;
    for(int s=0;s<=k;s++){
        for(int i=0;i<n;i++) tmp[i]=p[i];
        for(int i=0;i<m;i++) if(p[u[i]]!=INF && p[u[i]]+w[i]<tmp[v[i]]) tmp[v[i]]=p[u[i]]+w[i];
        for(int i=0;i<n;i++) p[i]=tmp[i];
    }
    printf("%d\n", p[dst]==INF?-1:p[dst]); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <tuple>
#include <vector>
using namespace std;
int main(){
    int n,m,src,dst,k; cin>>n>>m>>src>>dst>>k; vector<tuple<int,int,int>> edges(m);
    for(auto& [u,v,w]:edges) cin>>u>>v>>w;
    vector<int> p(n,1e9); p[src]=0;
    for(int s=0;s<=k;++s){
        vector<int> tmp=p;
        for(auto [u,v,w]:edges) if(p[u]<1e9) tmp[v]=min(tmp[v],p[u]+w);
        p=move(tmp);
    }
    cout<<(p[dst]>=1e9?-1:p[dst])<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(),m=sc.nextInt(),src=sc.nextInt(),dst=sc.nextInt(),k=sc.nextInt();
        int[][] e=new int[m][3]; for(int i=0;i<m;i++){e[i][0]=sc.nextInt();e[i][1]=sc.nextInt();e[i][2]=sc.nextInt();}
        int[] p=new int[n]; Arrays.fill(p,Integer.MAX_VALUE); p[src]=0;
        for(int s=0;s<=k;s++){
            int[] tmp=p.clone();
            for(int[] f:e) if(p[f[0]]!=Integer.MAX_VALUE) tmp[f[1]]=Math.min(tmp[f[1]], p[f[0]]+f[2]);
            p=tmp;
        }
        System.out.println(p[dst]==Integer.MAX_VALUE?-1:p[dst]);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n,m,src,dst,k=d[0],d[1],d[2],d[3],d[4]
flights=[(d[5+3*i],d[6+3*i],d[7+3*i]) for i in range(m)]
p=[10**9]*n; p[src]=0
for _ in range(k+1):
    tmp=p[:]
    for u,v,w in flights:
        if p[u]+w<tmp[v]: tmp[v]=p[u]+w
    p=tmp
print(-1 if p[dst]>=10**9 else p[dst])""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_10_12", topicId = "graphs", topicOrder = 10, numberInTopic = 12, globalNumber = 94,
    title = "Alien Dictionary", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Build graph + topo sort",
    problemDescription = "Given a sorted list of words in an alien language, derive a valid character ordering (empty if invalid prefix or cycle).",
    approach = "Compare adjacent word pairs (w1, w2). If w1 is longer and starts with w2, return invalid! Otherwise find the first mismatching position `c1 != c2`, add directed edge `c1 -> c2`, and run Topological Sort.",
    algorithmSteps = listOf(
      "Register all distinct chars in indegree map = 0.",
      "For adjacent words w1, w2: check invalid prefix (len(w1) > len(w2) && w1.startsWith(w2)); add edge at first mismatch.",
      "Run Kahn BFS; return order if length equals distinct chars else ''."
    ),
    sampleInput = "5\nwrt wrf er ett rftt", expectedOutput = "wertf",
    explanation = "Adjacent constraints t->f, w->e, r->t, e->r yield unique topological sequence 'wertf'.",
    timeComplexity = "O(total chars)", spaceComplexity = "O(1) 26-char alphabet",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <string.h>
int main(void){
    int n, has[26]={0}, adj[26][26]={0}, ind[26]={0}; char w[50][30];
    scanf("%d",&n);
    for(int i=0;i<n;i++){ scanf("%s",w[i]); for(int j=0;w[i][j];j++) has[w[i][j]-'a']=1; }
    for(int i=0;i<n-1;i++){
        int l1=strlen(w[i]), l2=strlen(w[i+1]), diff=0, mn=l1<l2?l1:l2;
        for(int j=0;j<mn;j++) if(w[i][j]!=w[i+1][j]){
            int u=w[i][j]-'a', v=w[i+1][j]-'a';
            if(!adj[u][v]){adj[u][v]=1; ind[v]++;} diff=1; break;
        }
        if(!diff && l1>l2){printf("Invalid\n"); return 0;}
    }
    int q[26],f=0,b=0,tot=0; char res[30]; int rlen=0;
    for(int i=0;i<26;i++) if(has[i]){tot++; if(ind[i]==0) q[b++]=i;}
    while(f<b){int u=q[f++]; res[rlen++]='a'+u; for(int v=0;v<26;v++) if(adj[u][v]&&--ind[v]==0) q[b++]=v;}
    res[rlen]='\0'; printf("%s\n", rlen==tot?res:"Invalid"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <string>
#include <unordered_map>
#include <unordered_set>
#include <vector>
using namespace std;
int main(){
    int n; cin>>n; vector<string> w(n);
    unordered_map<char,unordered_set<char>> adj; unordered_map<char,int> ind;
    for(auto& s:w){cin>>s; for(char c:s) ind[c]=0;}
    for(int i=0;i<n-1;++i){
        if(w[i].size()>w[i+1].size() && w[i].compare(0,w[i+1].size(),w[i+1])==0){cout<<"Invalid\n";return 0;}
        for(size_t j=0;j<min(w[i].size(),w[i+1].size());++j)
            if(w[i][j]!=w[i+1][j]){ if(adj[w[i][j]].insert(w[i+1][j]).second) ind[w[i+1][j]]++; break; }
    }
    queue<char> q; for(auto& [c,d]:ind) if(d==0) q.push(c);
    string res;
    while(!q.empty()){ char u=q.front(); q.pop(); res+=u; for(char v:adj[u]) if(--ind[v]==0) q.push(v); }
    cout<<(res.size()==ind.size()?res:"Invalid")<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); String[] w=new String[n];
        Map<Character,Set<Character>> adj=new HashMap<>(); Map<Character,Integer> ind=new LinkedHashMap<>();
        for(int i=0;i<n;i++){w[i]=sc.next(); for(char c:w[i].toCharArray()) ind.putIfAbsent(c,0);}
        for(int i=0;i<n-1;i++){
            if(w[i].length()>w[i+1].length() && w[i].startsWith(w[i+1])){System.out.println("Invalid");return;}
            for(int j=0;j<Math.min(w[i].length(),w[i+1].length());j++)
                if(w[i].charAt(j)!=w[i+1].charAt(j)){
                    adj.computeIfAbsent(w[i].charAt(j),k->new HashSet<>());
                    if(adj.get(w[i].charAt(j)).add(w[i+1].charAt(j))) ind.put(w[i+1].charAt(j), ind.get(w[i+1].charAt(j))+1);
                    break;
                }
        }
        Queue<Character> q=new ArrayDeque<>(); ind.forEach((c,d)->{if(d==0)q.offer(c);});
        StringBuilder sb=new StringBuilder();
        while(!q.isEmpty()){ char u=q.poll(); sb.append(u); for(char v:adj.getOrDefault(u,Set.of())){ ind.put(v,ind.get(v)-1); if(ind.get(v)==0)q.offer(v); } }
        System.out.println(sb.length()==ind.size()?sb.toString():"Invalid");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
t=sys.stdin.read().split(); n=int(t[0]); words=t[1:1+n]
adj={c:set() for w in words for c in w}; ind={c:0 for c in adj}
for i in range(n-1):
    w1,w2=words[i],words[i+1]
    if len(w1)>len(w2) and w1.startswith(w2): print("Invalid"); sys.exit(0)
    for a,b in zip(w1,w2):
        if a!=b:
            if b not in adj[a]: adj[a].add(b); ind[b]+=1
            break
q=deque(c for c,d in ind.items() if d==0); res=[]
while q:
    u=q.popleft(); res.append(u)
    for v in adj[u]:
        ind[v]-=1
        if ind[v]==0: q.append(v)
print("".join(res) if len(res)==len(ind) else "Invalid")""".trimIndent()
    )
  )
)
