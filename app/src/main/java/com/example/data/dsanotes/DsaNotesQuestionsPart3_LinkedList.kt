package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty

internal val dsaQuestionsLinkedList: List<DsaInterviewQuestion> = listOf(
  // ==================== 6. Linked List (12) ====================
  DsaInterviewQuestion(
    id = "q_06_01", topicId = "linked_list", topicOrder = 6, numberInTopic = 1, globalNumber = 43,
    title = "Reverse Linked List", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "prev / curr / next",
    problemDescription = "Reverse a singly linked list and return the new head node.",
    approach = "Iterate with three pointers: prev = null, curr = head. On each node save nxt = curr.next, point curr.next = prev, advance prev = curr, curr = nxt.",
    algorithmSteps = listOf(
      "Initialize prev = null, curr = head.",
      "While curr != null: nxt = curr.next; curr.next = prev; prev = curr; curr = nxt.",
      "Return prev."
    ),
    sampleInput = "5\n1 2 3 4 5", expectedOutput = "5 4 3 2 1",
    explanation = "Rewires every next pointer backward in a single O(n) pass with O(1) auxiliary space.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
int main(void){
    int n,x; scanf("%d",&n); Node d={0,NULL}, *t=&d;
    for(int i=0;i<n;i++){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
    Node *prev=NULL, *cur=d.next;
    while(cur){ Node* nxt=cur->next; cur->next=prev; prev=cur; cur=nxt; }
    for(Node* p=prev; p; p=p->next) printf("%d%s", p->v, p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
int main(){
    int n,x; cin>>n; Node d(0), *t=&d;
    while(n--){cin>>x; t->next=new Node(x); t=t->next;}
    Node *prev=nullptr, *cur=d.next;
    while(cur){ Node* nxt=cur->next; cur->next=prev; prev=cur; cur=nxt; }
    for(Node* p=prev; p; p=p->next) cout<<p->v<<(p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); Node d=new Node(0), t=d;
        for(int i=0;i<n;i++){t.next=new Node(sc.nextInt()); t=t.next;}
        Node prev=null, cur=d.next;
        while(cur!=null){ Node nxt=cur.next; cur.next=prev; prev=cur; cur=nxt; }
        StringBuilder sb=new StringBuilder();
        for(Node p=prev;p!=null;p=p.next) sb.append(p.v).append(p.next!=null?" ":"");
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self, v=0, nxt=None): self.v=v; self.next=nxt
d = list(map(int, sys.stdin.read().split()))
head = tail = Node()
for x in d[1:1+d[0]]: tail.next = Node(x); tail = tail.next
prev, cur = None, head.next
while cur: nxt = cur.next; cur.next = prev; prev = cur; cur = nxt
out = []
while prev: out.append(str(prev.v)); prev = prev.next
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_02", topicId = "linked_list", topicOrder = 6, numberInTopic = 2, globalNumber = 44,
    title = "Merge Two Sorted Lists", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Dummy node",
    problemDescription = "Merge two sorted singly linked lists into one sorted list by splicing nodes together.",
    approach = "Create a dummy node sentinel and tail pointer. Repeatedly attach the smaller of l1 and l2 to tail, then append whichever list remains.",
    algorithmSteps = listOf(
      "Create dummy = Node(0), tail = dummy.",
      "While l1 != null and l2 != null: attach smaller node to tail.next and advance it.",
      "Attach remaining non-null list; return dummy.next."
    ),
    sampleInput = "3 3\n1 2 4\n1 3 4", expectedOutput = "1 1 2 3 4 4",
    explanation = "Dummy sentinel avoids edge-case checks on empty initial head.",
    timeComplexity = "O(m + n)", spaceComplexity = "O(1) extra",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
Node* build(int n){
    Node d={0,NULL},*t=&d; int x;
    while(n--){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
    return d.next;
}
int main(void){
    int n1,n2; scanf("%d %d",&n1,&n2); Node *a=build(n1), *b=build(n2), d={0,NULL}, *t=&d;
    while(a && b){ if(a->v<=b->v){t->next=a;a=a->next;} else {t->next=b;b=b->next;} t=t->next; }
    t->next = a ? a : b;
    for(Node* p=d.next; p; p=p->next) printf("%d%s", p->v, p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
Node* build(int n){ Node d(0),*t=&d; int x; while(n--){cin>>x; t->next=new Node(x); t=t->next;} return d.next; }
int main(){
    int n1,n2; cin>>n1>>n2; Node *a=build(n1), *b=build(n2), d(0), *t=&d;
    while(a && b){ if(a->v<=b->v){t->next=a;a=a->next;} else {t->next=b;b=b->next;} t=t->next; }
    t->next = a ? a : b;
    for(Node* p=d.next; p; p=p->next) cout<<p->v<<(p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    static Node build(Scanner sc, int n){ Node d=new Node(0),t=d; for(int i=0;i<n;i++){t.next=new Node(sc.nextInt()); t=t.next;} return d.next; }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n1=sc.nextInt(), n2=sc.nextInt();
        Node a=build(sc,n1), b=build(sc,n2), d=new Node(0), t=d;
        while(a!=null && b!=null){ if(a.v<=b.v){t.next=a;a=a.next;} else {t.next=b;b=b.next;} t=t.next; }
        t.next = (a!=null)?a:b;
        StringBuilder sb=new StringBuilder();
        for(Node p=d.next;p!=null;p=p.next) sb.append(p.v).append(p.next!=null?" ":"");
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0,nxt=None): self.v=v; self.next=nxt
def build(vals):
    d=t=Node()
    for x in vals: t.next=Node(x); t=t.next
    return d.next
d = list(map(int, sys.stdin.read().split()))
n1, n2 = d[0], d[1]
a, b = build(d[2:2+n1]), build(d[2+n1:2+n1+n2])
dum = t = Node()
while a and b:
    if a.v <= b.v: t.next = a; a = a.next
    else: t.next = b; b = b.next
    t = t.next
t.next = a or b
out = []; p = dum.next
while p: out.append(str(p.v)); p = p.next
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_03", topicId = "linked_list", topicOrder = 6, numberInTopic = 3, globalNumber = 45,
    title = "Linked List Cycle (I & II)", difficulty = DsaNotesDifficulty.EASY_MEDIUM, keyIdeaPattern = "Floyd's tortoise & hare",
    problemDescription = "Detect if a linked list contains a cycle (I) and locate the cycle entry node index (II, -1 if acyclic).",
    approach = "Move slow 1 step and fast 2 steps. If they meet, a cycle exists; reset slow to head and advance both 1 step at a time until they meet at the cycle entrance.",
    algorithmSteps = listOf(
      "Advance slow = slow.next, fast = fast.next.next while fast != null && fast.next != null.",
      "If slow == fast, reset entry = head and advance entry & slow by 1 until equal.",
      "Return cycle entry value/index (or -1 if fast hit null)."
    ),
    sampleInput = "4 1\n3 2 0 -4", expectedOutput = "CycleAt=2",
    explanation = "Tail -4 links back to index 1 (value 2). Floyd phase 2 converges cleanly at node 2.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
int main(void){
    int n, pos, x; scanf("%d %d", &n, &pos);
    Node* nodes[200];
    for(int i=0;i<n;i++){ scanf("%d",&x); nodes[i]=malloc(sizeof(Node)); nodes[i]->v=x; nodes[i]->next=NULL; if(i>0) nodes[i-1]->next=nodes[i]; }
    if(pos>=0 && pos<n && n>0) nodes[n-1]->next = nodes[pos];
    Node *s=nodes[0], *f=nodes[0], *meet=NULL;
    while(f && f->next){ s=s->next; f=f->next->next; if(s==f){ meet=s; break; } }
    if(!meet){ printf("NoCycle\n"); return 0; }
    Node* e=nodes[0]; while(e!=s){ e=e->next; s=s->next; }
    printf("CycleAt=%d\n", e->v); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
int main(){
    int n, pos, x; cin>>n>>pos; vector<Node*> nd(n);
    for(int i=0;i<n;++i){cin>>x; nd[i]=new Node(x); if(i>0) nd[i-1]->next=nd[i];}
    if(pos>=0 && pos<n && n>0) nd[n-1]->next=nd[pos];
    Node *s=nd[0], *f=nd[0], *meet=nullptr;
    while(f && f->next){ s=s->next; f=f->next->next; if(s==f){ meet=s; break; } }
    if(!meet){ cout<<"NoCycle\n"; return 0; }
    Node* e=nd[0]; while(e!=s){ e=e->next; s=s->next; }
    cout<<"CycleAt="<<e->v<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), pos=sc.nextInt();
        Node[] nd=new Node[n];
        for(int i=0;i<n;i++){ nd[i]=new Node(sc.nextInt()); if(i>0) nd[i-1].next=nd[i]; }
        if(pos>=0 && pos<n && n>0) nd[n-1].next=nd[pos];
        Node s=nd[0], f=nd[0], meet=null;
        while(f!=null && f.next!=null){ s=s.next; f=f.next.next; if(s==f){meet=s; break;} }
        if(meet==null){ System.out.println("NoCycle"); return; }
        Node e=nd[0]; while(e!=s){ e=e.next; s=s.next; }
        System.out.println("CycleAt=" + e.v);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self, v): self.v=v; self.next=None
d = list(map(int, sys.stdin.read().split()))
n, pos, vals = d[0], d[1], d[2:2+d[0]]
nd = [Node(v) for v in vals]
for i in range(n - 1): nd[i].next = nd[i + 1]
if 0 <= pos < n: nd[-1].next = nd[pos]
s = f = nd[0]; meet = None
while f and f.next:
    s = s.next; f = f.next.next
    if s is f: meet = s; break
if not meet: print("NoCycle")
else:
    e = nd[0]
    while e is not s: e = e.next; s = s.next
    print(f"CycleAt={e.v}")""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_04", topicId = "linked_list", topicOrder = 6, numberInTopic = 4, globalNumber = 46,
    title = "Middle of the Linked List", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Fast/slow",
    problemDescription = "Return the middle node of a singly linked list (second middle if length is even).",
    approach = "Advance slow by 1 and fast by 2 starting from head; when fast reaches null or last node, slow sits at the exact middle.",
    algorithmSteps = listOf(
      "Set slow = head, fast = head.",
      "While fast != null && fast.next != null: slow = slow.next; fast = fast.next.next.",
      "Return slow."
    ),
    sampleInput = "6\n1 2 3 4 5 6", expectedOutput = "4",
    explanation = "Slow advances 3 steps while fast moves 0->2->4->null, landing on second middle 4.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
int main(void){
    int n,x; scanf("%d",&n); Node d={0,NULL},*t=&d;
    for(int i=0;i<n;i++){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
    Node *s=d.next, *f=d.next;
    while(f && f->next){ s=s->next; f=f->next->next; }
    printf("%d\n", s->v); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
int main(){
    int n,x; cin>>n; Node d(0),*t=&d;
    while(n--){cin>>x; t->next=new Node(x); t=t->next;}
    Node *s=d.next, *f=d.next;
    while(f && f->next){ s=s->next; f=f->next->next; }
    cout<<s->v<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); Node d=new Node(0),t=d;
        for(int i=0;i<n;i++){t.next=new Node(sc.nextInt()); t=t.next;}
        Node s=d.next, f=d.next;
        while(f!=null && f.next!=null){ s=s.next; f=f.next.next; }
        System.out.println(s.v);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0): self.v=v; self.next=None
d=list(map(int,sys.stdin.read().split()))
dum=t=Node()
for x in d[1:1+d[0]]: t.next=Node(x); t=t.next
s=f=dum.next
while f and f.next: s=s.next; f=f.next.next
print(s.v)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_05", topicId = "linked_list", topicOrder = 6, numberInTopic = 5, globalNumber = 47,
    title = "Remove Nth Node From End", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Gap of n between pointers",
    problemDescription = "Remove the nth node from the end of a singly linked list in one pass.",
    approach = "Attach a dummy sentinel before head. Advance fast n steps ahead of slow, then move both until fast.next == null so slow stops right before the target node.",
    algorithmSteps = listOf(
      "Create dummy -> head; slow = dummy, fast = dummy.",
      "Advance fast n times.",
      "While fast.next != null: slow = slow.next; fast = fast.next.",
      "Splice slow.next = slow.next.next; return dummy.next."
    ),
    sampleInput = "5 2\n1 2 3 4 5", expectedOutput = "1 2 3 5",
    explanation = "2nd from end is node 4; slow stops at 3 and bypasses 4 cleanly.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
int main(void){
    int len,k,x; scanf("%d %d",&len,&k); Node d={0,NULL},*t=&d;
    for(int i=0;i<len;i++){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
    Node *s=&d, *f=&d;
    for(int i=0;i<k;i++) f=f->next;
    while(f->next){ s=s->next; f=f->next; }
    s->next = s->next->next;
    for(Node* p=d.next;p;p=p->next) printf("%d%s",p->v,p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
int main(){
    int len,k,x; cin>>len>>k; Node d(0),*t=&d;
    while(len--){cin>>x; t->next=new Node(x); t=t->next;}
    Node *s=&d, *f=&d; for(int i=0;i<k;++i) f=f->next;
    while(f->next){ s=s->next; f=f->next; }
    s->next = s->next->next;
    for(Node* p=d.next;p;p=p->next) cout<<p->v<<(p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int len=sc.nextInt(), k=sc.nextInt(); Node d=new Node(0),t=d;
        for(int i=0;i<len;i++){t.next=new Node(sc.nextInt()); t=t.next;}
        Node s=d, f=d; for(int i=0;i<k;i++) f=f.next;
        while(f.next!=null){ s=s.next; f=f.next; }
        s.next = s.next.next;
        StringBuilder sb=new StringBuilder();
        for(Node p=d.next;p!=null;p=p.next) sb.append(p.v).append(p.next!=null?" ":"");
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0): self.v=v; self.next=None
d=list(map(int,sys.stdin.read().split()))
n,k=d[0],d[1]; dum=t=Node()
for x in d[2:2+n]: t.next=Node(x); t=t.next
s=f=dum
for _ in range(k): f=f.next
while f.next: s=s.next; f=f.next
s.next=s.next.next
out=[]; p=dum.next
while p: out.append(str(p.v)); p=p.next
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_06", topicId = "linked_list", topicOrder = 6, numberInTopic = 6, globalNumber = 48,
    title = "Reorder List", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Middle + reverse + merge",
    problemDescription = "Reorder list L0 -> L1 -> ... -> Ln into L0 -> Ln -> L1 -> Ln-1 -> ... in-place.",
    approach = "Find the middle using fast/slow, reverse the second half after slow.next = null, then interleave nodes from both halves.",
    algorithmSteps = listOf(
      "Find middle node slow; split second = slow.next and cut slow.next = null.",
      "Reverse second half iteratively.",
      "Alternate weaving nodes from first and reversed second half."
    ),
    sampleInput = "5\n1 2 3 4 5", expectedOutput = "1 5 2 4 3",
    explanation = "Splits into [1,2,3] and [4,5], reverses second to [5,4], and zips into 1->5->2->4->3.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
int main(void){
    int n,x; scanf("%d",&n); Node d={0,NULL},*t=&d;
    for(int i=0;i<n;i++){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
    Node *s=d.next, *f=d.next;
    while(f && f->next){ s=s->next; f=f->next->next; }
    Node *prev=NULL, *cur=s->next; s->next=NULL;
    while(cur){ Node* nxt=cur->next; cur->next=prev; prev=cur; cur=nxt; }
    Node *p1=d.next, *p2=prev;
    while(p2){ Node *t1=p1->next, *t2=p2->next; p1->next=p2; p2->next=t1; p1=t1; p2=t2; }
    for(Node* p=d.next;p;p=p->next) printf("%d%s",p->v,p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
int main(){
    int n,x; cin>>n; Node d(0),*t=&d;
    while(n--){cin>>x; t->next=new Node(x); t=t->next;}
    Node *s=d.next, *f=d.next;
    while(f && f->next){ s=s->next; f=f->next->next; }
    Node *prev=nullptr, *cur=s->next; s->next=nullptr;
    while(cur){ Node* nxt=cur->next; cur->next=prev; prev=cur; cur=nxt; }
    Node *p1=d.next, *p2=prev;
    while(p2){ Node *t1=p1->next, *t2=p2->next; p1->next=p2; p2->next=t1; p1=t1; p2=t2; }
    for(Node* p=d.next;p;p=p->next) cout<<p->v<<(p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); Node d=new Node(0),t=d;
        for(int i=0;i<n;i++){t.next=new Node(sc.nextInt()); t=t.next;}
        Node s=d.next, f=d.next;
        while(f!=null && f.next!=null){ s=s.next; f=f.next.next; }
        Node prev=null, cur=s.next; s.next=null;
        while(cur!=null){ Node nxt=cur.next; cur.next=prev; prev=cur; cur=nxt; }
        Node p1=d.next, p2=prev;
        while(p2!=null){ Node t1=p1.next, t2=p2.next; p1.next=p2; p2.next=t1; p1=t1; p2=t2; }
        StringBuilder sb=new StringBuilder();
        for(Node p=d.next;p!=null;p=p.next) sb.append(p.v).append(p.next!=null?" ":"");
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0): self.v=v; self.next=None
d=list(map(int,sys.stdin.read().split()))
dum=t=Node()
for x in d[1:1+d[0]]: t.next=Node(x); t=t.next
s=f=dum.next
while f and f.next: s=s.next; f=f.next.next
prev, cur = None, s.next; s.next = None
while cur: nxt=cur.next; cur.next=prev; prev=cur; cur=nxt
p1, p2 = dum.next, prev
while p2:
    t1, t2 = p1.next, p2.next; p1.next = p2; p2.next = t1; p1, p2 = t1, t2
out=[]; p=dum.next
while p: out.append(str(p.v)); p=p.next
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_07", topicId = "linked_list", topicOrder = 6, numberInTopic = 7, globalNumber = 49,
    title = "Add Two Numbers", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "Carry digit by digit",
    problemDescription = "Add two non-negative integers represented as reverse-order digit linked lists and return the sum as a linked list.",
    approach = "Loop while l1 != null || l2 != null || carry > 0. Sum digits + carry, create node(sum % 10), update carry = sum / 10.",
    algorithmSteps = listOf(
      "Create dummy head and carry = 0.",
      "While l1 or l2 or carry != 0: compute total = carry + val(l1) + val(l2).",
      "Append Node(total % 10), carry = total / 10, advance pointers."
    ),
    sampleInput = "3 3\n2 4 3\n5 6 4", expectedOutput = "7 0 8",
    explanation = "342 + 465 = 807, stored in reverse digit order as 7 -> 0 -> 8.",
    timeComplexity = "O(max(m, n))", spaceComplexity = "O(max(m, n))",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
Node* build(int n){ Node d={0,NULL},*t=&d; int x; while(n--){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;} return d.next; }
int main(void){
    int n1,n2; scanf("%d %d",&n1,&n2); Node *a=build(n1),*b=build(n2),d={0,NULL},*t=&d;
    int carry=0;
    while(a||b||carry){
        int s=carry+(a?a->v:0)+(b?b->v:0); carry=s/10;
        Node* p=malloc(sizeof(Node)); p->v=s%10; p->next=NULL; t->next=p; t=p;
        if(a)a=a->next; if(b)b=b->next;
    }
    for(Node* p=d.next;p;p=p->next) printf("%d%s",p->v,p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
Node* build(int n){ Node d(0),*t=&d; int x; while(n--){cin>>x; t->next=new Node(x); t=t->next;} return d.next; }
int main(){
    int n1,n2; cin>>n1>>n2; Node *a=build(n1),*b=build(n2),d(0),*t=&d; int carry=0;
    while(a||b||carry){
        int s=carry+(a?a->v:0)+(b?b->v:0); carry=s/10;
        t->next=new Node(s%10); t=t->next; if(a)a=a->next; if(b)b=b->next;
    }
    for(Node* p=d.next;p;p=p->next) cout<<p->v<<(p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    static Node build(Scanner sc, int n){ Node d=new Node(0),t=d; for(int i=0;i<n;i++){t.next=new Node(sc.nextInt()); t=t.next;} return d.next; }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n1=sc.nextInt(), n2=sc.nextInt();
        Node a=build(sc,n1), b=build(sc,n2), d=new Node(0), t=d; int carry=0;
        while(a!=null||b!=null||carry>0){
            int s=carry+(a!=null?a.v:0)+(b!=null?b.v:0); carry=s/10;
            t.next=new Node(s%10); t=t.next; if(a!=null)a=a.next; if(b!=null)b=b.next;
        }
        StringBuilder sb=new StringBuilder();
        for(Node p=d.next;p!=null;p=p.next) sb.append(p.v).append(p.next!=null?" ":"");
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0): self.v=v; self.next=None
def build(vals):
    d=t=Node()
    for x in vals: t.next=Node(x); t=t.next
    return d.next
d=list(map(int,sys.stdin.read().split()))
n1,n2=d[0],d[1]; a,b=build(d[2:2+n1]),build(d[2+n1:2+n1+n2])
dum=t=Node(); carry=0
while a or b or carry:
    s=carry+(a.v if a else 0)+(b.v if b else 0); carry=s//10
    t.next=Node(s%10); t=t.next; a=a.next if a else None; b=b.next if b else None
out=[]; p=dum.next
while p: out.append(str(p.v)); p=p.next
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_08", topicId = "linked_list", topicOrder = 6, numberInTopic = 8, globalNumber = 50,
    title = "Intersection of Two Linked Lists", difficulty = DsaNotesDifficulty.EASY, keyIdeaPattern = "Switch heads trick",
    problemDescription = "Find the first shared node where two singly linked lists intersect in O(1) space without modifying either list.",
    approach = "Run pointer pA starting at headA and pB at headB. When either reaches null, redirect it to the other list's head (`pA = pA ? pA.next : headB`). Both travel distance lenA + lenB and align cleanly at the intersection or null.",
    algorithmSteps = listOf(
      "Set pA = headA, pB = headB.",
      "While pA != pB: pA = (pA == null) ? headB : pA.next; pB = (pB == null) ? headA : pB.next.",
      "Return pA."
    ),
    sampleInput = "2 3 3\n4 1\n5 6 1\n8 4 5", expectedOutput = "8",
    explanation = "Both pointers traverse equal total prefix + tail lengths and meet at shared node 8.",
    timeComplexity = "O(m + n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
Node* build(int n, Node* tail){
    Node d={0,NULL},*t=&d; int x;
    while(n--){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
    t->next = tail; return d.next;
}
int main(void){
    int na,nb,nc; scanf("%d %d %d",&na,&nb,&nc);
    int va[50],vb[50],vc[50];
    for(int i=0;i<na;i++) scanf("%d",&va[i]);
    for(int i=0;i<nb;i++) scanf("%d",&vb[i]);
    for(int i=0;i<nc;i++) scanf("%d",&vc[i]);
    Node dc={0,NULL},*tc=&dc;
    for(int i=0;i<nc;i++){Node* p=malloc(sizeof(Node)); p->v=vc[i]; p->next=NULL; tc->next=p; tc=p;}
    Node da={0,NULL},*ta=&da,db={0,NULL},*tb=&db;
    for(int i=0;i<na;i++){Node* p=malloc(sizeof(Node)); p->v=va[i]; p->next=NULL; ta->next=p; ta=p;}
    for(int i=0;i<nb;i++){Node* p=malloc(sizeof(Node)); p->v=vb[i]; p->next=NULL; tb->next=p; tb=p;}
    ta->next = dc.next; tb->next = dc.next;
    Node *pa=da.next, *pb=db.next;
    while(pa != pb){ pa = pa ? pa->next : db.next; pb = pb ? pb->next : da.next; }
    printf("%d\n", pa ? pa->v : -1); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <vector>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
Node* mk(const vector<int>& vals, Node* tail){ Node d(0),*t=&d; for(int x:vals){t->next=new Node(x);t=t->next;} t->next=tail; return d.next; }
int main(){
    int na,nb,nc; cin>>na>>nb>>nc;
    vector<int> va(na),vb(nb),vc(nc);
    for(int& x:va) cin>>x; for(int& x:vb) cin>>x; for(int& x:vc) cin>>x;
    Node *common=mk(vc,nullptr), *hA=mk(va,common), *hB=mk(vb,common), *pA=hA, *pB=hB;
    while(pA != pB){ pA = pA ? pA->next : hB; pB = pB ? pB->next : hA; }
    cout << (pA ? pA->v : -1) << "\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    static Node mk(int[] vals, Node tail){ Node d=new Node(0),t=d; for(int x:vals){t.next=new Node(x);t=t.next;} t.next=tail; return d.next; }
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int na=sc.nextInt(), nb=sc.nextInt(), nc=sc.nextInt();
        int[] va=new int[na], vb=new int[nb], vc=new int[nc];
        for(int i=0;i<na;i++) va[i]=sc.nextInt(); for(int i=0;i<nb;i++) vb[i]=sc.nextInt(); for(int i=0;i<nc;i++) vc[i]=sc.nextInt();
        Node common=mk(vc,null), hA=mk(va,common), hB=mk(vb,common), pA=hA, pB=hB;
        while(pA != pB){ pA = (pA==null)?hB:pA.next; pB = (pB==null)?hA:pB.next; }
        System.out.println(pA!=null ? pA.v : -1);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0,nxt=None): self.v=v; self.next=nxt
def mk(vals, tail=None):
    d=t=Node()
    for x in vals: t.next=Node(x); t=t.next
    t.next=tail; return d.next
d=list(map(int,sys.stdin.read().split()))
na,nb,nc=d[0],d[1],d[2]
va=d[3:3+na]; vb=d[3+na:3+na+nb]; vc=d[3+na+nb:3+na+nb+nc]
common=mk(vc); hA=mk(va,common); hB=mk(vb,common)
pA, pB = hA, hB
while pA is not pB: pA = pA.next if pA else hB; pB = pB.next if pB else hA
print(pA.v if pA else -1)""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_09", topicId = "linked_list", topicOrder = 6, numberInTopic = 9, globalNumber = 51,
    title = "Copy List with Random Pointer", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "HashMap old -> new",
    problemDescription = "Deep-copy a linked list where each node carries both next and an arbitrary random pointer.",
    approach = "Two passes with HashMap oldNode -> clonedNode: Pass 1 creates clones for all original nodes; Pass 2 wires clone.next = map[orig.next] and clone.random = map[orig.random].",
    algorithmSteps = listOf(
      "Pass 1: for each cur, store map[cur] = Node(cur.val).",
      "Pass 2: for each cur, map[cur].next = map[cur.next], map[cur].random = map[cur.random].",
      "Return map[head]."
    ),
    sampleInput = "3\n7 -1\n13 0\n11 2", expectedOutput = "7(none) 13(7) 11(11)",
    explanation = "Mapping old references to freshly allocated clones ensures deep independence with zero shared objects.",
    timeComplexity = "O(n)", spaceComplexity = "O(n)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node *next, *rnd;} Node;
int main(void){
    int n, val, ri[50]; scanf("%d",&n); Node* orig[50]; Node* cp[50];
    for(int i=0;i<n;i++){ scanf("%d %d",&val,&ri[i]); orig[i]=malloc(sizeof(Node)); orig[i]->v=val; orig[i]->next=NULL; }
    for(int i=0;i<n;i++){ if(i+1<n) orig[i]->next=orig[i+1]; orig[i]->rnd=(ri[i]>=0)?orig[ri[i]]:NULL; }
    for(int i=0;i<n;i++){ cp[i]=malloc(sizeof(Node)); cp[i]->v=orig[i]->v; cp[i]->next=NULL; cp[i]->rnd=NULL; }
    for(int i=0;i<n;i++){
        if(orig[i]->next) cp[i]->next=cp[i+1];
        if(orig[i]->rnd) for(int j=0;j<n;j++) if(orig[j]==orig[i]->rnd) cp[i]->rnd=cp[j];
    }
    for(int i=0;i<n;i++) printf("%d(%d)%s", cp[i]->v, cp[i]->rnd?cp[i]->rnd->v:-1, i+1==n?"\n":" ");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <unordered_map>
#include <vector>
using namespace std;
struct Node{int v; Node *next=nullptr,*rnd=nullptr; Node(int x):v(x){}};
int main(){
    int n; cin>>n; vector<Node*> orig(n); vector<int> ri(n);
    for(int i=0;i<n;++i){int v; cin>>v>>ri[i]; orig[i]=new Node(v); if(i>0) orig[i-1]->next=orig[i];}
    for(int i=0;i<n;++i) if(ri[i]>=0) orig[i]->rnd=orig[ri[i]];
    unordered_map<Node*, Node*> mp;
    for(Node* cur=orig[0]; cur; cur=cur->next) mp[cur]=new Node(cur->v);
    for(Node* cur=orig[0]; cur; cur=cur->next){ mp[cur]->next=cur->next?mp[cur->next]:nullptr; mp[cur]->rnd=cur->rnd?mp[cur->rnd]:nullptr; }
    for(Node* p=mp[orig[0]]; p; p=p->next){
        cout<<p->v<<"("; if(p->rnd) cout<<p->rnd->v; else cout<<"none"; cout<<")"<<(p->next?" ":"\n");
    }
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next, rnd; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(); Node[] orig=new Node[n]; int[] ri=new int[n];
        for(int i=0;i<n;i++){ orig[i]=new Node(sc.nextInt()); ri[i]=sc.nextInt(); if(i>0) orig[i-1].next=orig[i]; }
        for(int i=0;i<n;i++) if(ri[i]>=0) orig[i].rnd=orig[ri[i]];
        Map<Node, Node> mp=new HashMap<>();
        for(Node c=orig[0];c!=null;c=c.next) mp.put(c, new Node(c.v));
        for(Node c=orig[0];c!=null;c=c.next){ mp.get(c).next=mp.get(c.next); mp.get(c).rnd=mp.get(c.rnd); }
        StringBuilder sb=new StringBuilder();
        for(Node p=mp.get(orig[0]);p!=null;p=p.next){
            sb.append(p.v).append("(").append(p.rnd!=null?p.rnd.v:"none").append(")").append(p.next!=null?" ":"");
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0): self.v=v; self.next=None; self.rnd=None
d=list(map(int,sys.stdin.read().split()))
n=d[0]; orig=[]; ri=[]
for i in range(n): orig.append(Node(d[1+2*i])); ri.append(d[2+2*i])
for i in range(n):
    if i+1<n: orig[i].next=orig[i+1]
    if ri[i]>=0: orig[i].rnd=orig[ri[i]]
mp = {None: None}
c = orig[0]
while c: mp[c] = Node(c.v); c = c.next
c = orig[0]
while c: mp[c].next = mp[c.next]; mp[c].rnd = mp[c.rnd]; c = c.next
out=[]; p=mp[orig[0]]
while p: out.append(f"{p.v}({p.rnd.v if p.rnd else 'none'})"); p=p.next
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_10", topicId = "linked_list", topicOrder = 6, numberInTopic = 10, globalNumber = 52,
    title = "LRU Cache", difficulty = DsaNotesDifficulty.MEDIUM, keyIdeaPattern = "HashMap + doubly linked list",
    problemDescription = "Design an O(1) Least Recently Used (LRU) Cache with fixed capacity supporting get(key) and put(key, value).",
    approach = "Pair a HashMap<key, DoublyNode> (for O(1) node lookup) with a Doubly Linked List flanked by head/tail sentinels (for O(1) remove and move-to-front).",
    algorithmSteps = listOf(
      "On get(key): if absent return -1; otherwise unlink node and re-insert right after head sentinel, return value.",
      "On put(key, val): update existing node and promote to front, OR insert new node at front and evict tail.prev when size > capacity."
    ),
    sampleInput = "2 6\nPUT 1 1\nPUT 2 2\nGET 1\nPUT 3 3\nGET 2\nGET 3", expectedOutput = "1 -1 3",
    explanation = "GET 1 marks key 1 recent, so PUT 3 evicts key 2 (returning -1 on GET 2).",
    timeComplexity = "O(1) get and put", spaceComplexity = "O(capacity)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
typedef struct { int k, v, t; } Entry;
int main(void){
    int cap, ops, k, v, tick = 0; char op[8]; scanf("%d %d", &cap, &ops);
    Entry c[50]; int sz = 0;
    while(ops--){
        scanf("%s", op);
        if(op[0]=='P'){
            scanf("%d %d",&k,&v); int f=-1;
            for(int i=0;i<sz;i++) if(c[i].k==k){ f=i; break; }
            if(f>=0){ c[f].v=v; c[f].t=++tick; }
            else if(sz<cap){ c[sz++]=(Entry){k,v,++tick}; }
            else {
                int lru=0; for(int i=1;i<sz;i++) if(c[i].t<c[lru].t) lru=i;
                c[lru]=(Entry){k,v,++tick};
            }
        } else {
            scanf("%d",&k); int res=-1;
            for(int i=0;i<sz;i++) if(c[i].k==k){ res=c[i].v; c[i].t=++tick; break; }
            printf("%d ", res);
        }
    }
    printf("\n"); return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <list>
#include <string>
#include <unordered_map>
using namespace std;
int main(){
    int cap, ops; cin>>cap>>ops;
    list<pair<int,int>> dll; unordered_map<int, list<pair<int,int>>::iterator> mp;
    bool first=true; string op;
    while(ops--){
        cin>>op;
        if(op=="PUT"){
            int k,v; cin>>k>>v;
            if(mp.count(k)){ dll.erase(mp[k]); }
            else if((int)dll.size()==cap){ mp.erase(dll.back().first); dll.pop_back(); }
            dll.push_front({k,v}); mp[k]=dll.begin();
        } else {
            int k; cin>>k; int ans=-1;
            if(mp.count(k)){ ans=mp[k]->second; dll.splice(dll.begin(), dll, mp[k]); }
            cout<<(first?"":" ")<<ans; first=false;
        }
    }
    cout<<"\n"; return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int cap=sc.nextInt(), ops=sc.nextInt();
        LinkedHashMap<Integer, Integer> cache = new LinkedHashMap<>(cap, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<Integer,Integer> e){ return size() > cap; }
        };
        StringBuilder sb=new StringBuilder();
        for(int i=0;i<ops;i++){
            String op=sc.next();
            if(op.equals("PUT")) cache.put(sc.nextInt(), sc.nextInt());
            else { if(sb.length()>0) sb.append(' '); sb.append(cache.getOrDefault(sc.nextInt(), -1)); }
        }
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
from collections import OrderedDict
lines=sys.stdin.read().strip().splitlines()
cap,_=map(int,lines[0].split()); cache=OrderedDict(); out=[]
for ln in lines[1:]:
    p=ln.split()
    if p[0]=="PUT":
        k,v=int(p[1]),int(p[2])
        if k in cache: cache.move_to_end(k)
        cache[k]=v
        if len(cache)>cap: cache.popitem(last=False)
    else:
        k=int(p[1])
        if k in cache: cache.move_to_end(k); out.append(str(cache[k]))
        else: out.append("-1")
print(" ".join(out))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_11", topicId = "linked_list", topicOrder = 6, numberInTopic = 11, globalNumber = 53,
    title = "Merge K Sorted Lists", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Min-heap",
    problemDescription = "Merge k sorted linked lists into a single sorted linked list in O(N log k) time.",
    approach = "Push the head node of every non-empty list into a min-heap ordered by node value. Repeatedly pop the smallest node, attach it to tail, and push its `.next` if non-null.",
    algorithmSteps = listOf(
      "Insert all k non-null heads into Min-Heap.",
      "While heap not empty: pop smallest node, append to merged tail.",
      "If popped.next != null push popped.next into heap."
    ),
    sampleInput = "3\n3 1 4 5\n3 1 3 4\n2 2 6", expectedOutput = "1 1 2 3 4 4 5 6",
    explanation = "Min-heap keeps at most k list heads simultaneously, giving O(N log k) total complexity.",
    timeComplexity = "O(N log k)", spaceComplexity = "O(k) heap",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
int main(void){
    int k,len,x; scanf("%d",&k); Node* heads[20]={0};
    for(int i=0;i<k;i++){
        scanf("%d",&len); Node d={0,NULL},*t=&d;
        for(int j=0;j<len;j++){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
        heads[i]=d.next;
    }
    Node dm={0,NULL},*tm=&dm;
    while(1){
        int best=-1;
        for(int i=0;i<k;i++) if(heads[i] && (best<0 || heads[i]->v < heads[best]->v)) best=i;
        if(best<0) break;
        tm->next=heads[best]; tm=tm->next; heads[best]=heads[best]->next;
    }
    for(Node* p=dm.next;p;p=p->next) printf("%d%s",p->v,p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
int main(){
    int k,len,x; cin>>k;
    auto cmp=[](Node* a, Node* b){return a->v > b->v;};
    priority_queue<Node*, vector<Node*>, decltype(cmp)> pq(cmp);
    for(int i=0;i<k;++i){
        cin>>len; Node d(0),*t=&d;
        while(len--){cin>>x; t->next=new Node(x); t=t->next;}
        if(d.next) pq.push(d.next);
    }
    Node dm(0),*tm=&dm;
    while(!pq.empty()){ Node* cur=pq.top(); pq.pop(); tm->next=cur; tm=tm->next; if(cur->next) pq.push(cur->next); }
    for(Node* p=dm.next;p;p=p->next) cout<<p->v<<(p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int k=sc.nextInt();
        PriorityQueue<Node> pq=new PriorityQueue<>(Comparator.comparingInt(a->a.v));
        for(int i=0;i<k;i++){
            int len=sc.nextInt(); Node d=new Node(0),t=d;
            for(int j=0;j<len;j++){t.next=new Node(sc.nextInt()); t=t.next;}
            if(d.next!=null) pq.offer(d.next);
        }
        Node dm=new Node(0), tm=dm;
        while(!pq.isEmpty()){ Node c=pq.poll(); tm.next=c; tm=tm.next; if(c.next!=null) pq.offer(c.next); }
        StringBuilder sb=new StringBuilder();
        for(Node p=dm.next;p!=null;p=p.next) sb.append(p.v).append(p.next!=null?" ":"");
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import heapq, sys
class Node:
    def __init__(self,v=0): self.v=v; self.next=None
d=list(map(int,sys.stdin.read().split()))
k=d[0]; idx=1; h=[]
for li in range(k):
    ln=d[idx]; idx+=1; dum=t=Node()
    for x in d[idx:idx+ln]: t.next=Node(x); t=t.next
    idx+=ln
    if dum.next: heapq.heappush(h,(dum.next.v,li,dum.next))
res=[]; dum=tm=Node(); cnt=k
while h:
    _,li,cur=heapq.heappop(h); tm.next=cur; tm=tm.next
    if cur.next: cnt+=1; heapq.heappush(h,(cur.next.v,cnt,cur.next))
p=dum.next
while p: res.append(str(p.v)); p=p.next
print(" ".join(res))""".trimIndent()
    )
  ),
  DsaInterviewQuestion(
    id = "q_06_12", topicId = "linked_list", topicOrder = 6, numberInTopic = 12, globalNumber = 54,
    title = "Reverse Nodes in k-Group", difficulty = DsaNotesDifficulty.HARD, keyIdeaPattern = "Reverse in chunks",
    problemDescription = "Reverse nodes of a linked list k at a time; if fewer than k nodes remain at the end, keep them in original order.",
    approach = "Use a dummy sentinel and `groupPrev`. For each block, find the kth node ahead; if absent stop. Reverse the block [groupPrev.next..kth], attach groupPrev.next = kth, and advance groupPrev.",
    algorithmSteps = listOf(
      "Create dummy -> head; groupPrev = dummy.",
      "Find kth node by stepping k times from groupPrev; break if null.",
      "Save groupNext = kth.next; reverse chunk starting at groupPrev.next with prev initialized to groupNext.",
      "Link groupPrev.next = kth and move groupPrev to the new chunk tail."
    ),
    sampleInput = "5 2\n1 2 3 4 5", expectedOutput = "2 1 4 3 5",
    explanation = "Pairs (1,2) and (3,4) reverse cleanly while single trailing node 5 remains untouched.",
    timeComplexity = "O(n)", spaceComplexity = "O(1)",
    codeByLanguage = mapOf(
      CompilerLanguage.C to """
#include <stdio.h>
#include <stdlib.h>
typedef struct Node{int v; struct Node* next;} Node;
int main(void){
    int n,k,x; scanf("%d %d",&n,&k); Node d={0,NULL},*t=&d;
    for(int i=0;i<n;i++){scanf("%d",&x); Node* p=malloc(sizeof(Node)); p->v=x; p->next=NULL; t->next=p; t=p;}
    Node* gp=&d;
    while(1){
        Node* kth=gp; for(int i=0;i<k && kth;i++) kth=kth->next;
        if(!kth) break;
        Node *gn=kth->next, *prev=gn, *cur=gp->next, *newTail=gp->next;
        while(cur!=gn){ Node* nxt=cur->next; cur->next=prev; prev=cur; cur=nxt; }
        gp->next=kth; gp=newTail;
    }
    for(Node* p=d.next;p;p=p->next) printf("%d%s",p->v,p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.CPP to """
#include <iostream>
using namespace std;
struct Node{int v; Node* next; Node(int x):v(x),next(nullptr){}};
int main(){
    int n,k,x; cin>>n>>k; Node d(0),*t=&d;
    while(n--){cin>>x; t->next=new Node(x); t=t->next;}
    Node* gp=&d;
    while(true){
        Node* kth=gp; for(int i=0;i<k && kth;++i) kth=kth->next;
        if(!kth) break;
        Node *gn=kth->next, *prev=gn, *cur=gp->next, *newTail=gp->next;
        while(cur!=gn){ Node* nxt=cur->next; cur->next=prev; prev=cur; cur=nxt; }
        gp->next=kth; gp=newTail;
    }
    for(Node* p=d.next;p;p=p->next) cout<<p->v<<(p->next?" ":"\n");
    return 0;
}""".trimIndent(),
      CompilerLanguage.JAVA to """
import java.util.*;
public class Main {
    static class Node{int v; Node next; Node(int x){v=x;}}
    public static void main(String[] args){
        Scanner sc=new Scanner(System.in); int n=sc.nextInt(), k=sc.nextInt(); Node d=new Node(0),t=d;
        for(int i=0;i<n;i++){t.next=new Node(sc.nextInt()); t=t.next;}
        Node gp=d;
        while(true){
            Node kth=gp; for(int i=0;i<k && kth!=null;i++) kth=kth.next;
            if(kth==null) break;
            Node gn=kth.next, prev=gn, cur=gp.next, newTail=gp.next;
            while(cur!=gn){ Node nxt=cur.next; cur.next=prev; prev=cur; cur=nxt; }
            gp.next=kth; gp=newTail;
        }
        StringBuilder sb=new StringBuilder();
        for(Node p=d.next;p!=null;p=p.next) sb.append(p.v).append(p.next!=null?" ":"");
        System.out.println(sb);
    }
}""".trimIndent(),
      CompilerLanguage.PYTHON to """
import sys
class Node:
    def __init__(self,v=0): self.v=v; self.next=None
d=list(map(int,sys.stdin.read().split()))
n,k=d[0],d[1]; dum=t=Node()
for x in d[2:2+n]: t.next=Node(x); t=t.next
gp=dum
while True:
    kth=gp
    for _ in range(k):
        kth=kth.next
        if not kth: break
    if not kth: break
    gn=kth.next; prev, cur, tail = gn, gp.next, gp.next
    while cur is not gn: nxt=cur.next; cur.next=prev; prev=cur; cur=nxt
    gp.next=kth; gp=tail
out=[]; p=dum.next
while p: out.append(str(p.v)); p=p.next
print(" ".join(out))""".trimIndent()
    )
  )
)
