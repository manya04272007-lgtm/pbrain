package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty

internal val dsaQuestionsTrees: List<DsaInterviewQuestion> = listOf(
  // ==================== 7. Trees (14) ====================
  DsaInterviewQuestion(
    id = "q_07_01", topicId = "trees", topicOrder = 7, numberInTopic = 1, globalNumber = 55,
    title = "Maximum Depth of Binary Tree", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "1 + max(left, right)",
    problemDescription = "Compute the maximum depth (longest root-to-leaf node count) of a binary tree.",
    approach = "Use post-order recursion: return 0 if root is null, else 1 + max(maxDepth(left), maxDepth(right)).",
    algorithmSteps = listOf(
      "Base case: if node == null return 0.",
      "Recurse leftDepth = maxDepth(node.left) and rightDepth = maxDepth(node.right).",
      "Return 1 + max(leftDepth, rightDepth)."
    ),
    sampleInput = "7\n3 9 20 -1 -1 15 7", expectedOutput = "3",
    explanation = "Path 3 -> 20 -> 15 (or 7) visits 3 nodes, so max depth is 3.",
    timeComplexity = "O(n)", spaceComplexity = "O(h) stack",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int a[200], n;
int depth(int i){ if(i>=n || a[i]==-1) return 0; int l=depth(2*i+1), r=depth(2*i+2); return 1+(l>r?l:r); }
int main(void){ scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]); printf("%d\n", depth(0)); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int depth(int i, const vector<int>& a){ if(i>=(int)a.size()||a[i]==-1) return 0; return 1+max(depth(2*i+1,a),depth(2*i+2,a)); }
int main(){ int n; cin>>n; vector<int> a(n); for(int& x:a) cin>>x; cout<<depth(0,a)<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int depth(int i, int[] a){ if(i>=a.length||a[i]==-1) return 0; return 1+Math.max(depth(2*i+1,a),depth(2*i+2,a)); }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt();
        System.out.println(depth(0,a));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split()))
n, a = d[0], d[1:1+d[0]]
def depth(i):
    if i >= n or a[i] == -1: return 0
    return 1 + max(depth(2*i+1), depth(2*i+2))
print(depth(0))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_02", topicId = "trees", topicOrder = 7, numberInTopic = 2, globalNumber = 56,
    title = "Invert Binary Tree", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Swap children recursively",
    problemDescription = "Invert (mirror) a binary tree so every node's left and right subtrees are swapped.",
    approach = "At each non-null node, swap root.left and root.right, then recursively invert both children.",
    algorithmSteps = listOf(
      "If node == null return null.",
      "Swap node.left and node.right.",
      "Recursively invert(node.left) and invert(node.right)."
    ),
    sampleInput = "7\n4 2 7 1 3 6 9", expectedOutput = "4 7 2 9 6 3 1",
    explanation = "Swapping left and right recursively produces mirrored level order [4, 7, 2, 9, 6, 3, 1].",
    timeComplexity = "O(n)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node *l,*r;} Node;
Node* build(int a[], int n, int i){
    if(i>=n||a[i]==-1) return NULL;
    Node* nd=malloc(sizeof(Node)); nd->v=a[i]; nd->l=build(a,n,2*i+1); nd->r=build(a,n,2*i+2); return nd;
}
void inv(Node* r){ if(!r) return; Node* t=r->l; r->l=r->r; r->r=t; inv(r->l); inv(r->r); }
int main(void){
    int n,a[200]; scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]);
    Node* root=build(a,n,0); inv(root);
    Node* q[200]; int f=0,b=0; if(root) q[b++]=root;
    while(f<b){ Node* c=q[f++]; printf("%d%s",c->v,(f<b||c->l||c->r)?" ":"\n"); if(c->l)q[b++]=c->l; if(c->r)q[b++]=c->r; }
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
struct Node{int v; Node *l,*r; Node(int x):v(x),l(nullptr),r(nullptr){}};
Node* build(const vector<int>& a, int i){ if(i>=(int)a.size()||a[i]==-1) return nullptr; Node* r=new Node(a[i]); r->l=build(a,2*i+1); r->r=build(a,2*i+2); return r; }
void inv(Node* r){ if(!r) return; swap(r->l, r->r); inv(r->l); inv(r->r); }
int main(){
    int n; cin>>n; vector<int> a(n); for(int& x:a) cin>>x;
    Node* root=build(a,0); inv(root); queue<Node*> q; if(root) q.push(root); bool first=true;
    while(!q.empty()){ Node* c=q.front(); q.pop(); cout<<(first?"":" ")<<c->v; first=false; if(c->l)q.push(c->l); if(c->r)q.push(c->r); }
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node l,r; Node(int x){v=x;}}
    static Node build(int[] a, int i){ if(i>=a.length||a[i]==-1) return null; Node r=new Node(a[i]); r.l=build(a,2*i+1); r.r=build(a,2*i+2); return r; }
    static void inv(Node r){ if(r==null) return; Node t=r.l; r.l=r.r; r.r=t; inv(r.l); inv(r.r); }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt();
        Node root=build(a,0); inv(root); Queue<Node> q=new ArrayDeque<>(); if(root!=null) q.offer(root);
        StringBuilder sb=new StringBuilder();
        while(!q.isEmpty()){ Node c=q.poll(); if(sb.length()>0) sb.append(' '); sb.append(c.v); if(c.l!=null)q.offer(c.l); if(c.r!=null)q.offer(c.r); }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
class Node:
    def __init__(self,v): self.v=v; self.l=None; self.r=None
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]
def build(i):
    if i>=n or a[i]==-1: return None
    nd=Node(a[i]); nd.l=build(2*i+1); nd.r=build(2*i+2); return nd
def inv(r):
    if r: r.l, r.r = r.r, r.l; inv(r.l); inv(r.r)
root=build(0); inv(root); q=deque([root] if root else []); out=[]
while q: c=q.popleft(); out.append(str(c.v)); c.l and q.append(c.l); c.r and q.append(c.r)
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_03", topicId = "trees", topicOrder = 7, numberInTopic = 3, globalNumber = 57,
    title = "Same Tree / Symmetric Tree", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Compare recursively",
    problemDescription = "Verify if two trees are structurally identical (Same Tree) or mirror images (Symmetric Tree: isMirror(left, right)).",
    approach = "Two nodes match iff both are null, or neither is null with p.val == q.val and children matching pairwise (direct for Same Tree; cross-paired left/right for Symmetric).",
    algorithmSteps = listOf(
      "If p == null && q == null return true.",
      "If p == null || q == null || p.val != q.val return false.",
      "Return same(p.left, q.left) && same(p.right, q.right)."
    ),
    sampleInput = "3 3\n1 2 3\n1 2 3", expectedOutput = "true",
    explanation = "Both trees match values and structure recursively at root and both children.",
    timeComplexity = "O(n)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int same(int a[], int na, int b[], int nb, int i){
    int ha = (i<na && a[i]!=-1), hb = (i<nb && b[i]!=-1);
    if(!ha && !hb) return 1; if(!ha || !hb || a[i]!=b[i]) return 0;
    return same(a,na,b,nb,2*i+1) && same(a,na,b,nb,2*i+2);
}
int main(void){
    int na,nb,a[100],b[100]; scanf("%d %d",&na,&nb);
    for(int i=0;i<na;i++) scanf("%d",&a[i]); for(int i=0;i<nb;i++) scanf("%d",&b[i]);
    printf(same(a,na,b,nb,0)?"true\n":"false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
bool same(const vector<int>& a, const vector<int>& b, int i){
    bool ha = i<(int)a.size() && a[i]!=-1, hb = i<(int)b.size() && b[i]!=-1;
    if(!ha && !hb) return true; if(!ha || !hb || a[i]!=b[i]) return false;
    return same(a,b,2*i+1) && same(a,b,2*i+2);
}
int main(){
    int na,nb; cin>>na>>nb; vector<int> a(na),b(nb);
    for(int& x:a)cin>>x; for(int& x:b)cin>>x;
    cout<<(same(a,b,0)?"true\n":"false\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static boolean same(int[] a, int[] b, int i){
        boolean ha = i<a.length && a[i]!=-1, hb = i<b.length && b[i]!=-1;
        if(!ha && !hb) return true; if(!ha || !hb || a[i]!=b[i]) return false;
        return same(a,b,2*i+1) && same(a,b,2*i+2);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int na=sc.nextInt(), nb=sc.nextInt();
        int[] a=new int[na], b=new int[nb];
        for(int i=0;i<na;i++) a[i]=sc.nextInt(); for(int i=0;i<nb;i++) b[i]=sc.nextInt();
        System.out.println(same(a,b,0)?"true":"false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split()))
na,nb=d[0],d[1]; a=d[2:2+na]; b=d[2+na:2+na+nb]
def same(i):
    ha = i<na and a[i]!=-1; hb = i<nb and b[i]!=-1
    if not ha and not hb: return True
    if not ha or not hb or a[i]!=b[i]: return False
    return same(2*i+1) and same(2*i+2)
print("true" if same(0) else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_04", topicId = "trees", topicOrder = 7, numberInTopic = 4, globalNumber = 58,
    title = "Diameter of Binary Tree", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Max of left+right height",
    problemDescription = "Find the longest path (in number of edges) between any two nodes in a binary tree.",
    approach = "At each node, compute leftHeight and rightHeight bottom-up, update global best = max(best, leftHeight + rightHeight), and return 1 + max(leftHeight, rightHeight) to parent.",
    algorithmSteps = listOf(
      "Initialize global best = 0.",
      "dfs(node): if null return 0; lh = dfs(left), rh = dfs(right).",
      "best = max(best, lh + rh); return 1 + max(lh, rh)."
    ),
    sampleInput = "5\n1 2 3 4 5", expectedOutput = "3",
    explanation = "Path 4 -> 2 -> 1 -> 3 (or 5 -> 2 -> 1 -> 3) spans 3 edges.",
    timeComplexity = "O(n)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int a[200], n, best = 0;
int h(int i){
    if(i>=n || a[i]==-1) return 0;
    int l = h(2*i+1), r = h(2*i+2);
    if(l + r > best) best = l + r;
    return 1 + (l > r ? l : r);
}
int main(void){ scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]); h(0); printf("%d\n", best); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int best = 0;
int h(int i, const vector<int>& a){
    if(i>=(int)a.size() || a[i]==-1) return 0;
    int l = h(2*i+1, a), r = h(2*i+2, a); best = max(best, l + r); return 1 + max(l, r);
}
int main(){ int n; cin>>n; vector<int> a(n); for(int& x:a) cin>>x; h(0,a); cout<<best<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int best = 0;
    static int h(int i, int[] a){
        if(i>=a.length || a[i]==-1) return 0;
        int l = h(2*i+1,a), r = h(2*i+2,a); best = Math.max(best, l + r); return 1 + Math.max(l, r);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt(); h(0,a); System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]; best=0
def h(i):
    global best
    if i>=n or a[i]==-1: return 0
    l, r = h(2*i+1), h(2*i+2)
    best = max(best, l + r)
    return 1 + max(l, r)
h(0); print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_05", topicId = "trees", topicOrder = 7, numberInTopic = 5, globalNumber = 59,
    title = "Balanced Binary Tree", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Return height or -1",
    problemDescription = "Check whether a binary tree is height-balanced (every node's left and right subtree heights differ by at most 1).",
    approach = "Bottom-up post-order helper returns actual subtree height if balanced, or sentinel -1 immediately upon detecting |lh - rh| > 1.",
    algorithmSteps = listOf(
      "If node == null return 0.",
      "lh = check(left); if lh == -1 return -1.",
      "rh = check(right); if rh == -1 or abs(lh - rh) > 1 return -1.",
      "Return 1 + max(lh, rh)."
    ),
    sampleInput = "7\n3 9 20 -1 -1 15 7", expectedOutput = "true",
    explanation = "Bottom-up check avoids repeated O(n^2) height recomputations and terminates early on imbalance.",
    timeComplexity = "O(n)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
int a[200], n;
int chk(int i){
    if(i>=n||a[i]==-1) return 0;
    int l=chk(2*i+1); if(l==-1) return -1;
    int r=chk(2*i+2); if(r==-1 || abs(l-r)>1) return -1;
    return 1+(l>r?l:r);
}
int main(void){ scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]); printf(chk(0)!=-1?"true\n":"false\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <cstdlib>
#include <iostream>
#include <vector>
using namespace std;
int chk(int i, const vector<int>& a){
    if(i>=(int)a.size()||a[i]==-1) return 0;
    int l=chk(2*i+1,a); if(l==-1) return -1;
    int r=chk(2*i+2,a); if(r==-1||abs(l-r)>1) return -1;
    return 1+max(l,r);
}
int main(){ int n; cin>>n; vector<int> a(n); for(int& x:a)cin>>x; cout<<(chk(0,a)!=-1?"true\n":"false\n"); return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int chk(int i, int[] a){
        if(i>=a.length||a[i]==-1) return 0;
        int l=chk(2*i+1,a); if(l==-1) return -1;
        int r=chk(2*i+2,a); if(r==-1||Math.abs(l-r)>1) return -1;
        return 1+Math.max(l,r);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt(); System.out.println(chk(0,a)!=-1?"true":"false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]
def chk(i):
    if i>=n or a[i]==-1: return 0
    l=chk(2*i+1)
    if l==-1: return -1
    r=chk(2*i+2)
    if r==-1 or abs(l-r)>1: return -1
    return 1+max(l,r)
print("true" if chk(0)!=-1 else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_06", topicId = "trees", topicOrder = 7, numberInTopic = 6, globalNumber = 60,
    title = "Binary Tree Level Order Traversal", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "BFS by level size",
    problemDescription = "Return node values grouped level by level from left to right.",
    approach = "Use a FIFO queue initialized with root. Each outer iteration snapshots `sz = queue.size()` and pops exactly `sz` nodes for that level.",
    algorithmSteps = listOf(
      "Push root into queue if non-null.",
      "While queue not empty: sz = queue.size(), collect sz nodes and enqueue their non-null children."
    ),
    sampleInput = "7\n3 9 20 -1 -1 15 7", expectedOutput = "[3] [9,20] [15,7]",
    explanation = "Freezing queue size separates depth 0, depth 1, and depth 2 cleanly.",
    timeComplexity = "O(n)", spaceComplexity = "O(w) queue width",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,a[200]; scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]);
    int q[200],f=0,b=0,first=1; if(n>0 && a[0]!=-1) q[b++]=0;
    while(f<b){
        int sz=b-f; printf("%s[", first?"":" "); first=0;
        for(int k=0;k<sz;k++){
            int idx=q[f++]; printf("%d%s", a[idx], k+1==sz?"]":",");
            if(2*idx+1<n && a[2*idx+1]!=-1) q[b++]=2*idx+1;
            if(2*idx+2<n && a[2*idx+2]!=-1) q[b++]=2*idx+2;
        }
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n; cin>>n; vector<int> a(n); for(int& x:a)cin>>x;
    queue<int> q; if(n>0 && a[0]!=-1) q.push(0); bool first=true;
    while(!q.empty()){
        int sz=q.size(); cout<<(first?"":" ")<<"["; first=false;
        for(int k=0;k<sz;++k){
            int i=q.front(); q.pop(); cout<<a[i]<<(k+1==sz?"]":",");
            if(2*i+1<n && a[2*i+1]!=-1) q.push(2*i+1);
            if(2*i+2<n && a[2*i+2]!=-1) q.push(2*i+2);
        }
    }
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt();
        Queue<Integer> q=new ArrayDeque<>(); if(n>0 && a[0]!=-1) q.offer(0);
        StringBuilder sb=new StringBuilder();
        while(!q.isEmpty()){
            int sz=q.size(); if(sb.length()>0) sb.append(' '); sb.append('[');
            for(int k=0;k<sz;k++){
                int i=q.poll(); sb.append(a[i]).append(k+1==sz?']':',');
                if(2*i+1<n && a[2*i+1]!=-1) q.offer(2*i+1);
                if(2*i+2<n && a[2*i+2]!=-1) q.offer(2*i+2);
            }
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]
q=deque([0] if n>0 and a[0]!=-1 else []); lvls=[]
while q:
    cur=[]
    for _ in range(len(q)):
        i=q.popleft(); cur.append(str(a[i]))
        if 2*i+1<n and a[2*i+1]!=-1: q.append(2*i+1)
        if 2*i+2<n and a[2*i+2]!=-1: q.append(2*i+2)
    lvls.append("["+",".join(cur)+"]")
print(" ".join(lvls))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_07", topicId = "trees", topicOrder = 7, numberInTopic = 7, globalNumber = 61,
    title = "Binary Tree Right Side View", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Last node of each level",
    problemDescription = "Return the values of the nodes visible when looking at a binary tree from its right side (top to bottom).",
    approach = "Run BFS level-by-level and emit the last popped element (`k == levelSize - 1`) of each level.",
    algorithmSteps = listOf(
      "Run standard BFS queue.",
      "Inside level loop i = 0..sz-1, record value when i == sz - 1."
    ),
    sampleInput = "7\n1 2 3 -1 5 -1 4", expectedOutput = "1 3 4",
    explanation = "Level 0 last=1, Level 1 last=3, Level 2 last=4.",
    timeComplexity = "O(n)", spaceComplexity = "O(w)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int main(void){
    int n,a[200]; scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]);
    int q[200],f=0,b=0,first=1; if(n>0 && a[0]!=-1) q[b++]=0;
    while(f<b){
        int sz=b-f, last=-1;
        for(int k=0;k<sz;k++){
            int idx=q[f++]; last=a[idx];
            if(2*idx+1<n && a[2*idx+1]!=-1) q[b++]=2*idx+1;
            if(2*idx+2<n && a[2*idx+2]!=-1) q[b++]=2*idx+2;
        }
        printf("%s%d", first?"":" ", last); first=0;
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
int main(){
    int n; cin>>n; vector<int> a(n); for(int& x:a)cin>>x;
    queue<int> q; if(n>0&&a[0]!=-1) q.push(0); bool first=true;
    while(!q.empty()){
        int sz=q.size(), last=0;
        for(int k=0;k<sz;++k){
            int i=q.front(); q.pop(); last=a[i];
            if(2*i+1<n&&a[2*i+1]!=-1) q.push(2*i+1);
            if(2*i+2<n&&a[2*i+2]!=-1) q.push(2*i+2);
        }
        cout<<(first?"":" ")<<last; first=false;
    }
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt();
        Queue<Integer> q=new ArrayDeque<>(); if(n>0&&a[0]!=-1) q.offer(0);
        StringBuilder sb=new StringBuilder();
        while(!q.isEmpty()){
            int sz=q.size(), last=0;
            for(int k=0;k<sz;k++){
                int i=q.poll(); last=a[i];
                if(2*i+1<n&&a[2*i+1]!=-1) q.offer(2*i+1);
                if(2*i+2<n&&a[2*i+2]!=-1) q.offer(2*i+2);
            }
            if(sb.length()>0) sb.append(' '); sb.append(last);
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import deque
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]
q=deque([0] if n>0 and a[0]!=-1 else []); res=[]
while q:
    last=None
    for _ in range(len(q)):
        i=q.popleft(); last=a[i]
        if 2*i+1<n and a[2*i+1]!=-1: q.append(2*i+1)
        if 2*i+2<n and a[2*i+2]!=-1: q.append(2*i+2)
    res.append(str(last))
print(" ".join(res))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_08", topicId = "trees", topicOrder = 7, numberInTopic = 8, globalNumber = 62,
    title = "Validate Binary Search Tree", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Pass min/max bounds",
    problemDescription = "Determine whether a binary tree satisfies the strict BST invariant across entire left and right subtrees.",
    approach = "Pass down allowable `(minBound, maxBound)` range as `long`: verify `minBound < node.val < maxBound`, then recurse left with `(minBound, node.val)` and right with `(node.val, maxBound)`.",
    algorithmSteps = listOf(
      "valid(node, lo, hi): if node == null return true.",
      "If node.val <= lo or node.val >= hi return false.",
      "Return valid(left, lo, node.val) && valid(right, node.val, hi)."
    ),
    sampleInput = "7\n5 1 4 -1 -1 3 6", expectedOutput = "false",
    explanation = "Node 4 sits in right subtree of 5 (minBound=5) violating 4 > 5.",
    timeComplexity = "O(n)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <limits.h>
#include <stdio.h>
int a[200], n;
int valid(int i, long long lo, long long hi){
    if(i>=n||a[i]==-1) return 1;
    if(a[i]<=lo || a[i]>=hi) return 0;
    return valid(2*i+1, lo, a[i]) && valid(2*i+2, a[i], hi);
}
int main(void){ scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]); printf(valid(0,LLONG_MIN,LLONG_MAX)?"true\n":"false\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <climits>
#include <iostream>
#include <vector>
using namespace std;
bool valid(int i, long long lo, long long hi, const vector<int>& a){
    if(i>=(int)a.size()||a[i]==-1) return true;
    if(a[i]<=lo||a[i]>=hi) return false;
    return valid(2*i+1,lo,a[i],a) && valid(2*i+2,a[i],hi,a);
}
int main(){ int n; cin>>n; vector<int> a(n); for(int& x:a)cin>>x; cout<<(valid(0,LLONG_MIN,LLONG_MAX,a)?"true\n":"false\n"); return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static boolean valid(int i, long lo, long hi, int[] a){
        if(i>=a.length||a[i]==-1) return true;
        if(a[i]<=lo||a[i]>=hi) return false;
        return valid(2*i+1,lo,a[i],a) && valid(2*i+2,a[i],hi,a);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt();
        System.out.println(valid(0,Long.MIN_VALUE,Long.MAX_VALUE,a)?"true":"false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]
def valid(i, lo, hi):
    if i>=n or a[i]==-1: return True
    if not (lo < a[i] < hi): return False
    return valid(2*i+1, lo, a[i]) and valid(2*i+2, a[i], hi)
print("true" if valid(0, -10**18, 10**18) else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_09", topicId = "trees", topicOrder = 7, numberInTopic = 9, globalNumber = 63,
    title = "Lowest Common Ancestor (BT & BST)", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Split point",
    problemDescription = "Find the lowest (deepest) common ancestor of nodes p and q in a Binary Tree (or BST).",
    approach = "In a general Binary Tree, recurse left and right returning `root` if root matches p or q; the node receiving non-null results from both sides is the split-point LCA. In a BST, simply walk down until p and q diverge.",
    algorithmSteps = listOf(
      "If root == null or root.val == p or root.val == q return root.",
      "l = lca(root.left), r = lca(root.right).",
      "If l != null && r != null return root; else return l != null ? l : r."
    ),
    sampleInput = "9 5 1\n3 5 1 6 2 0 8 -1 -1", expectedOutput = "3",
    explanation = "5 lies in left subtree of 3 and 1 lies in right subtree of 3, making 3 the split-point LCA.",
    timeComplexity = "O(n) BT | O(h) BST", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int a[200], n, p, q;
int lca(int i){
    if(i>=n||a[i]==-1) return -1;
    if(a[i]==p||a[i]==q) return a[i];
    int l=lca(2*i+1), r=lca(2*i+2);
    if(l!=-1 && r!=-1) return a[i];
    return l!=-1?l:r;
}
int main(void){ scanf("%d %d %d",&n,&p,&q); for(int i=0;i<n;i++) scanf("%d",&a[i]); printf("%d\n", lca(0)); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int lca(int i, int p, int q, const vector<int>& a){
    if(i>=(int)a.size()||a[i]==-1) return -1;
    if(a[i]==p||a[i]==q) return a[i];
    int l=lca(2*i+1,p,q,a), r=lca(2*i+2,p,q,a);
    return (l!=-1 && r!=-1) ? a[i] : (l!=-1?l:r);
}
int main(){ int n,p,q; cin>>n>>p>>q; vector<int> a(n); for(int& x:a)cin>>x; cout<<lca(0,p,q,a)<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int lca(int i, int p, int q, int[] a){
        if(i>=a.length||a[i]==-1) return -1;
        if(a[i]==p||a[i]==q) return a[i];
        int l=lca(2*i+1,p,q,a), r=lca(2*i+2,p,q,a);
        return (l!=-1 && r!=-1) ? a[i] : (l!=-1?l:r);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(),p=sc.nextInt(),q=sc.nextInt();
        int[] a=new int[n]; for(int i=0;i<n;i++) a[i]=sc.nextInt();
        System.out.println(lca(0,p,q,a));
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split()))
n,p,q,a=d[0],d[1],d[2],d[3:3+d[0]]
def lca(i):
    if i>=n or a[i]==-1: return -1
    if a[i]==p or a[i]==q: return a[i]
    l, r = lca(2*i+1), lca(2*i+2)
    return a[i] if (l!=-1 and r!=-1) else (l if l!=-1 else r)
print(lca(0))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_10", topicId = "trees", topicOrder = 7, numberInTopic = 10, globalNumber = 64,
    title = "Kth Smallest Element in a BST", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Inorder traversal",
    problemDescription = "Given the root of a Binary Search Tree and integer k, return the kth smallest (1-indexed) element.",
    approach = "Inorder traversal (Left -> Node -> Right) visits BST keys in ascending sorted order. Stop immediately on the kth visited node.",
    algorithmSteps = listOf(
      "Traverse left subtree.",
      "Decrement k; when k == 0 record current node's value and stop.",
      "Traverse right subtree."
    ),
    sampleInput = "6 3\n5 3 6 2 4 -1", expectedOutput = "4",
    explanation = "Inorder traversal visits 2, 3, 4, 5, 6 -> 3rd smallest element is 4.",
    timeComplexity = "O(h + k)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int a[200], n, k, ans = -1;
void ino(int i){
    if(i>=n||a[i]==-1||k<=0) return;
    ino(2*i+1); if(--k==0) ans=a[i]; ino(2*i+2);
}
int main(void){ scanf("%d %d",&n,&k); for(int i=0;i<n;i++) scanf("%d",&a[i]); ino(0); printf("%d\n",ans); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
int k, ans = -1;
void ino(int i, const vector<int>& a){ if(i>=(int)a.size()||a[i]==-1||k<=0) return; ino(2*i+1,a); if(--k==0) ans=a[i]; ino(2*i+2,a); }
int main(){ int n; cin>>n>>k; vector<int> a(n); for(int& x:a)cin>>x; ino(0,a); cout<<ans<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int k, ans = -1;
    static void ino(int i, int[] a){ if(i>=a.length||a[i]==-1||k<=0) return; ino(2*i+1,a); if(--k==0) ans=a[i]; ino(2*i+2,a); }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); k=sc.nextInt();
        int[] a=new int[n]; for(int i=0;i<n;i++) a[i]=sc.nextInt(); ino(0,a); System.out.println(ans);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split()))
n,k,a=d[0],d[1],d[2:2+d[0]]; ans=-1
def ino(i):
    global k, ans
    if i>=n or a[i]==-1 or k<=0: return
    ino(2*i+1)
    k-=1
    if k==0: ans=a[i]
    ino(2*i+2)
ino(0); print(ans)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_11", topicId = "trees", topicOrder = 7, numberInTopic = 11, globalNumber = 65,
    title = "Construct Tree from Preorder & Inorder", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Root from preorder, split inorder",
    problemDescription = "Reconstruct a binary tree (with unique values) from its preorder and inorder traversal arrays.",
    approach = "Preorder[0] is always the root. Locate root's index `mid` inside inorder (via O(1) HashMap) to know left subtree size `mid - inL`, then build left and right subtrees recursively.",
    algorithmSteps = listOf(
      "Build HashMap inIdx[val] = inorder index.",
      "Take rootVal = preorder[preIdx++]; create root node.",
      "Split inorder [inL..mid-1] for root.left and [mid+1..inR] for root.right."
    ),
    sampleInput = "5\n3 9 20 15 7\n9 3 15 20 7", expectedOutput = "9 15 7 20 3",
    explanation = "Postorder verification [9, 15, 7, 20, 3] confirms root 3 with left 9 and right subtree [20, 15, 7].",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int pre[100], ino[100], pIdx = 0, first = 1;
void post(int inL, int inR){
    if(inL > inR) return;
    int r = pre[pIdx++], mid = inL;
    while(ino[mid] != r) mid++;
    post(inL, mid - 1); post(mid + 1, inR);
    printf("%s%d", first?"":" ", r); first = 0;
}
int main(void){ int n; scanf("%d",&n); for(int i=0;i<n;i++)scanf("%d",&pre[i]); for(int i=0;i<n;i++)scanf("%d",&ino[i]); post(0,n-1); printf("\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <unordered_map>
#include <vector>
using namespace std;
int pIdx = 0; unordered_map<int,int> inPos; bool first = true;
void post(int l, int r, const vector<int>& pre){
    if(l>r) return; int val=pre[pIdx++], m=inPos[val];
    post(l,m-1,pre); post(m+1,r,pre); cout<<(first?"":" ")<<val; first=false;
}
int main(){
    int n,x; cin>>n; vector<int> pre(n); for(int& v:pre)cin>>v;
    for(int i=0;i<n;++i){cin>>x; inPos[x]=i;}
    post(0,n-1,pre); cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int pIdx=0; static Map<Integer,Integer> pos=new HashMap<>(); static StringBuilder sb=new StringBuilder();
    static void post(int l, int r, int[] pre){
        if(l>r) return; int v=pre[pIdx++], m=pos.get(v);
        post(l,m-1,pre); post(m+1,r,pre); if(sb.length()>0) sb.append(' '); sb.append(v);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] pre=new int[n];
        for(int i=0;i<n;i++) pre[i]=sc.nextInt();
        for(int i=0;i<n;i++) pos.put(sc.nextInt(), i);
        post(0,n-1,pre); System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]
pre, ino = d[1:1+n], d[1+n:1+2*n]
pos = {v: i for i, v in enumerate(ino)}; pIdx = 0; out = []
def post(l, r):
    global pIdx
    if l > r: return
    v = pre[pIdx]; pIdx += 1; m = pos[v]
    post(l, m - 1); post(m + 1, r); out.append(str(v))
post(0, n - 1); print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_12", topicId = "trees", topicOrder = 7, numberInTopic = 12, globalNumber = 66,
    title = "Subtree of Another Tree", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "isSameTree at each node",
    problemDescription = "Check whether binary tree subRoot occurs as an exact subtree inside binary tree root.",
    approach = "Traverse root; at every node test `isSameTree(node, subRoot)` or recurse `isSubtree(node.left, subRoot) || isSubtree(node.right, subRoot)`.",
    algorithmSteps = listOf(
      "If subRoot == null return true; if root == null return false.",
      "If isSameTree(root, subRoot) return true.",
      "Return isSubtree(root.left, subRoot) || isSubtree(root.right, subRoot)."
    ),
    sampleInput = "7 3\n3 4 5 1 2 -1 -1\n4 1 2", expectedOutput = "true",
    explanation = "Left child 4 with children 1 and 2 matches subRoot identically.",
    timeComplexity = "O(m * n)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int a[200], na, b[200], nb;
int same(int ia, int ib){
    int ha=(ia<na && a[ia]!=-1), hb=(ib<nb && b[ib]!=-1);
    if(!ha && !hb) return 1; if(!ha || !hb || a[ia]!=b[ib]) return 0;
    return same(2*ia+1,2*ib+1) && same(2*ia+2,2*ib+2);
}
int sub(int ia){ if(ia>=na || a[ia]==-1) return 0; return same(ia,0) || sub(2*ia+1) || sub(2*ia+2); }
int main(void){ scanf("%d %d",&na,&nb); for(int i=0;i<na;i++)scanf("%d",&a[i]); for(int i=0;i<nb;i++)scanf("%d",&b[i]); printf(sub(0)?"true\n":"false\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
bool same(int ia,int ib,const vector<int>& a,const vector<int>& b){
    bool ha=ia<(int)a.size()&&a[ia]!=-1, hb=ib<(int)b.size()&&b[ib]!=-1;
    if(!ha&&!hb) return true; if(!ha||!hb||a[ia]!=b[ib]) return false;
    return same(2*ia+1,2*ib+1,a,b)&&same(2*ia+2,2*ib+2,a,b);
}
bool sub(int ia,const vector<int>& a,const vector<int>& b){
    if(ia>=(int)a.size()||a[ia]==-1) return false;
    return same(ia,0,a,b)||sub(2*ia+1,a,b)||sub(2*ia+2,a,b);
}
int main(){ int na,nb; cin>>na>>nb; vector<int> a(na),b(nb); for(int& x:a)cin>>x; for(int& x:b)cin>>x; cout<<(sub(0,a,b)?"true\n":"false\n"); return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static boolean same(int ia,int ib,int[] a,int[] b){
        boolean ha=ia<a.length&&a[ia]!=-1, hb=ib<b.length&&b[ib]!=-1;
        if(!ha&&!hb) return true; if(!ha||!hb||a[ia]!=b[ib]) return false;
        return same(2*ia+1,2*ib+1,a,b)&&same(2*ia+2,2*ib+2,a,b);
    }
    static boolean sub(int ia,int[] a,int[] b){
        if(ia>=a.length||a[ia]==-1) return false;
        return same(ia,0,a,b)||sub(2*ia+1,a,b)||sub(2*ia+2,a,b);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int na=sc.nextInt(),nb=sc.nextInt(); int[] a=new int[na],b=new int[nb];
        for(int i=0;i<na;i++)a[i]=sc.nextInt(); for(int i=0;i<nb;i++)b[i]=sc.nextInt();
        System.out.println(sub(0,a,b)?"true":"false");
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); na,nb=d[0],d[1]; a,b=d[2:2+na],d[2+na:2+na+nb]
def same(ia, ib):
    ha=ia<na and a[ia]!=-1; hb=ib<nb and b[ib]!=-1
    if not ha and not hb: return True
    if not ha or not hb or a[ia]!=b[ib]: return False
    return same(2*ia+1,2*ib+1) and same(2*ia+2,2*ib+2)
def sub(ia):
    if ia>=na or a[ia]==-1: return False
    return same(ia,0) or sub(2*ia+1) or sub(2*ia+2)
print("true" if sub(0) else "false")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_13", topicId = "trees", topicOrder = 7, numberInTopic = 13, globalNumber = 67,
    title = "Binary Tree Maximum Path Sum", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Return best one-side gain",
    problemDescription = "Find the maximum sum along any non-empty node-to-node path in a binary tree (values can be negative).",
    approach = "Post-order DFS clamps negative child gains to 0 (`max(0, dfs(child))`), updates global best with `node.val + leftGain + rightGain` (path arching through node), and returns `node.val + max(leftGain, rightGain)` upward.",
    algorithmSteps = listOf(
      "Initialize global best = root.val.",
      "dfs(node): if null return 0; lg = max(0, dfs(left)), rg = max(0, dfs(right)).",
      "best = max(best, node.val + lg + rg); return node.val + max(lg, rg)."
    ),
    sampleInput = "7\n-10 9 20 -999 -999 15 7", expectedOutput = "42",
    explanation = "Path 15 -> 20 -> 7 achieves sum 42 (clamping negative children or skipping root -10).",
    timeComplexity = "O(n)", spaceComplexity = "O(h)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
int a[200], n, best = -1000000000;
int max2(int x,int y){return x>y?x:y;}
int dfs(int i){
    if(i>=n || a[i]==-999) return 0;
    int lg=max2(0,dfs(2*i+1)), rg=max2(0,dfs(2*i+2));
    best=max2(best, a[i]+lg+rg); return a[i]+max2(lg,rg);
}
int main(void){ scanf("%d",&n); for(int i=0;i<n;i++) scanf("%d",&a[i]); dfs(0); printf("%d\n",best); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;
int best = -1e9;
int dfs(int i, const vector<int>& a){
    if(i>=(int)a.size()||a[i]==-999) return 0;
    int lg=max(0,dfs(2*i+1,a)), rg=max(0,dfs(2*i+2,a));
    best=max(best, a[i]+lg+rg); return a[i]+max(lg,rg);
}
int main(){ int n; cin>>n; vector<int> a(n); for(int& x:a)cin>>x; dfs(0,a); cout<<best<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static int best = Integer.MIN_VALUE;
    static int dfs(int i, int[] a){
        if(i>=a.length||a[i]==-999) return 0;
        int lg=Math.max(0,dfs(2*i+1,a)), rg=Math.max(0,dfs(2*i+2,a));
        best=Math.max(best, a[i]+lg+rg); return a[i]+Math.max(lg,rg);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt(); dfs(0,a); System.out.println(best);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]; best=-10**18
def dfs(i):
    global best
    if i>=n or a[i]==-999: return 0
    lg=max(0,dfs(2*i+1)); rg=max(0,dfs(2*i+2))
    best=max(best, a[i]+lg+rg); return a[i]+max(lg,rg)
dfs(0); print(best)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_07_14", topicId = "trees", topicOrder = 7, numberInTopic = 14, globalNumber = 68,
    title = "Serialize & Deserialize Binary Tree", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Preorder with null markers",
    problemDescription = "Design an algorithm to serialize a binary tree to a compact string and deserialize it back to the identical tree.",
    approach = "Emit preorder tokens appending `'#'` for null pointers; during deserialization consume tokens sequentially from a shared index/iterator to reconstruct left then right subtrees.",
    algorithmSteps = listOf(
      "serialize(node): if null emit '#'; else emit val, serialize(left), serialize(right).",
      "deserialize(tokens): pop next token; if '#' return null; else create Node(val), node.left = deserialize(), node.right = deserialize()."
    ),
    sampleInput = "7\n1 2 3 -1 -1 4 5", expectedOutput = "1,2,#,#,3,4,#,#,5,#,#",
    explanation = "Preorder with explicit '#' null sentinels uniquely determines any binary tree in O(n) time.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node *l,*r;} Node;
int a[200], n, first = 1;
Node* build(int i){ if(i>=n||a[i]==-1) return NULL; Node* r=malloc(sizeof(Node)); r->v=a[i]; r->l=build(2*i+1); r->r=build(2*i+2); return r; }
void ser(Node* r){
    printf("%s", first?"":","); first=0;
    if(!r){ printf("#"); return; }
    printf("%d", r->v); ser(r->l); ser(r->r);
}
int main(void){ scanf("%d",&n); for(int i=0;i<n;i++)scanf("%d",&a[i]); Node* root=build(0); ser(root); printf("\n"); return 0; }""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <sstream>
#include <string>
#include <vector>
using namespace std;
struct Node{int v; Node *l=nullptr,*r=nullptr; Node(int x):v(x){}};
Node* build(int i,const vector<int>& a){ if(i>=(int)a.size()||a[i]==-1) return nullptr; Node* r=new Node(a[i]); r->l=build(2*i+1,a); r->r=build(2*i+2,a); return r; }
void ser(Node* r, string& out){ if(!r){out+="#,";return;} out+=to_string(r->v)+","; ser(r->l,out); ser(r->r,out); }
int main(){ int n; cin>>n; vector<int> a(n); for(int& x:a)cin>>x; string out; ser(build(0,a),out); if(!out.empty()) out.pop_back(); cout<<out<<"\n"; return 0; }""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node l,r; Node(int x){v=x;}}
    static Node build(int i, int[] a){ if(i>=a.length||a[i]==-1) return null; Node r=new Node(a[i]); r.l=build(2*i+1,a); r.r=build(2*i+2,a); return r; }
    static void ser(Node r, StringBuilder sb){
        if(sb.length()>0) sb.append(',');
        if(r==null){sb.append('#'); return;}
        sb.append(r.v); ser(r.l,sb); ser(r.r,sb);
    }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); int[] a=new int[n];
        for(int i=0;i<n;i++) a[i]=sc.nextInt();
        StringBuilder sb=new StringBuilder(); ser(build(0,a),sb); System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
d=list(map(int,sys.stdin.read().split())); n=d[0]; a=d[1:1+n]; out=[]
def ser(i):
    if i>=n or a[i]==-1: out.append("#"); return
    out.append(str(a[i])); ser(2*i+1); ser(2*i+2)
ser(0); print(",".join(out))""".trimIndent()
    )
  )
)
