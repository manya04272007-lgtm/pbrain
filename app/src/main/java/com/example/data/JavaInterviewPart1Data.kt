package com.example.data

import com.example.model.JavaInterviewQuestion

object JavaInterviewPart1Data {
  val questions: List<JavaInterviewQuestion> = listOf(
    JavaInterviewQuestion(
      id = "java_iq_001",
      number = 1,
      category = "Core Java",
      question = "Why is Java platform independent?",
      answer = "javac compiles .java source files into architecture-neutral bytecode (.class), not native CPU machine code. Any platform with a JVM (Windows, Linux, macOS) interprets and JIT-compiles that identical bytecode to run natively on the host OS.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Bytecode runs anywhere via JVM: " + System.getProperty("java.version"));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_002",
      number = 2,
      category = "Core Java",
      question = "Why is Java not 100% pure Object-Oriented?",
      answer = "Java supports eight primitive data types (byte, short, int, long, float, double, char, boolean) for memory and CPU efficiency instead of forcing everything to inherit from Object. Autoboxing and wrapper classes bridge primitives with generics.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        int primitive = 42;
        Integer boxed = primitive;
        System.out.println(primitive + " -> " + boxed.getClass().getSimpleName());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_003",
      number = 3,
      category = "Core Java",
      question = "What is the difference between == and equals() in Java?",
      answer = "== compares values for primitives and memory references for objects. equals() in Object defaults to ==, but classes like String, Integer, and records override it to compare logical contents.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        String a = new String("Pbrain");
        String b = new String("Pbrain");
        System.out.println("== : " + (a == b));
        System.out.println("equals : " + a.equals(b));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_004",
      number = 4,
      category = "Core Java",
      question = "What is the contract between hashCode() and equals()?",
      answer = "If two objects are equal according to equals(), they MUST return the same hashCode(). Two unequal objects may share a hashCode (collision), though distinct hash codes improve hash table performance.",
      codeExample = """import java.util.Objects;
class Key {
    final int id;
    Key(int id) { this.id = id; }
    public boolean equals(Object o) { return o instanceof Key k && k.id == id; }
    public int hashCode() { return Objects.hash(id); }
}
public class Main {
    public static void main(String[] args) {
        Key k1 = new Key(7), k2 = new Key(7);
        System.out.println(k1.equals(k2) + " " + (k1.hashCode() == k2.hashCode()));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_005",
      number = 5,
      category = "Core Java",
      question = "Explain the final, finally, and finalize() keywords.",
      answer = "final prevents reassignment (variable), overriding (method), or inheritance (class). finally executes cleanup code after try/catch regardless of exceptions. finalize() was a deprecated pre-GC hook removed from recommended use in favor of AutoCloseable/Cleaner.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        final int limit = 3;
        try { System.out.println("Limit: " + limit); }
        finally { System.out.println("Cleanup in finally"); }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_006",
      number = 6,
      category = "OOP",
      question = "What are the 4 pillars of OOP in Java?",
      answer = "Encapsulation (private fields with validated methods), Inheritance (extends for IS-A reuse), Polymorphism (compile-time overloading & runtime method overriding), and Abstraction (abstract classes & interfaces hiding implementation complexity).",
      codeExample = """interface Shape { double area(); }
class Square implements Shape {
    private final double side;
    Square(double side) { this.side = side; }
    public double area() { return side * side; }
}
public class Main {
    public static void main(String[] args) {
        Shape s = new Square(5);
        System.out.println("Area = " + s.area());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_007",
      number = 7,
      category = "OOP",
      question = "Difference between Abstract Class and Interface?",
      answer = "An abstract class can hold mutable instance state, constructors, and protected/package methods, and a class can extend only one. An interface defines behavioral contracts, allows multiple implementation, has public static final constants, and supports default/static/private methods.",
      codeExample = """interface Loggable { default void log(String m) { System.out.println("[LOG] " + m); } }
abstract class Service { abstract void run(); }
class ApiService extends Service implements Loggable {
    void run() { log("API ready"); }
}
public class Main {
    public static void main(String[] args) { new ApiService().run(); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_008",
      number = 8,
      category = "OOP",
      question = "Compare Method Overloading vs Method Overriding.",
      answer = "Overloading occurs within the same/subclass with the same name and different parameter lists (resolved at compile time). Overriding redefines an inherited instance method with compatible signature and covariant return type (dispatched at runtime via dynamic binding).",
      codeExample = """class Base { void greet() { System.out.println("Base"); } }
class Child extends Base {
    void greet() { System.out.println("Child"); }
    void greet(String name) { System.out.println("Hi " + name); }
}
public class Main {
    public static void main(String[] args) {
        Base b = new Child();
        b.greet();
        new Child().greet("Manya");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_009",
      number = 9,
      category = "OOP",
      question = "Can you override static or private methods in Java?",
      answer = "No. Static methods belong to the class and undergo method hiding, not runtime polymorphism. Private methods are invisible to subclasses, so declaring a matching signature in a subclass creates an unrelated method.",
      codeExample = """class Parent { static void ping() { System.out.println("Parent"); } }
class Sub extends Parent { static void ping() { System.out.println("Sub"); } }
public class Main {
    public static void main(String[] args) {
        Parent ref = new Sub();
        ref.ping();
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_010",
      number = 10,
      category = "OOP",
      question = "Why does Java prefer Composition over Inheritance?",
      answer = "Inheritance tightly couples subclasses to parent implementation details and allows only single class inheritance. Composition (HAS-A) delegates work to modular interfaces that can be swapped or mocked cleanly at runtime.",
      codeExample = """interface Engine { String start(); }
class ElectricEngine implements Engine { public String start() { return "Silent EV"; } }
class Car {
    private final Engine engine;
    Car(Engine engine) { this.engine = engine; }
    void drive() { System.out.println(engine.start()); }
}
public class Main {
    public static void main(String[] args) { new Car(new ElectricEngine()).drive(); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_011",
      number = 11,
      category = "Strings & Pool",
      question = "Why is String immutable in Java?",
      answer = "Immutability guarantees thread safety without synchronization, prevents tampering in security-sensitive APIs (ClassLoader, file paths, DB URLs), guarantees safe cached hashCodes for HashMap keys, and enables String Constant Pool sharing.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        String s = "Java";
        String upper = s.toUpperCase();
        System.out.println(s + " / " + upper);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_012",
      number = 12,
      category = "Strings & Pool",
      question = "How does the String Constant Pool work?",
      answer = "String literals live in a deduplicated pool in the heap. Two literals with identical text point to the same instance, whereas new String(\"...\") allocates a fresh heap wrapper unless intern() returns the pooled reference.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        String a = "Pbrain";
        String b = "Pbrain";
        String c = new String("Pbrain").intern();
        System.out.println((a == b) + " " + (a == c));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_013",
      number = 13,
      category = "Strings & Pool",
      question = "Compare String, StringBuilder, and StringBuffer.",
      answer = "String is immutable. StringBuilder is mutable and fast for single-threaded loops (O(N) append vs O(N^2) String concatenation). StringBuffer has identical API to StringBuilder but synchronizes every method for legacy thread safety.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 4; i++) sb.append(i);
        System.out.println(sb.reverse());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_014",
      number = 14,
      category = "JDK / JRE / JVM",
      question = "Distinguish between JDK, JRE, and JVM.",
      answer = "JVM executes bytecode and manages heap/GC. JRE = JVM + standard runtime libraries needed to run apps. JDK = JRE + compiler (javac), archiver (jar), debugger (jdb), and profiling tools for developers.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("VM: " + System.getProperty("java.vm.name"));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_015",
      number = 15,
      category = "JDK / JRE / JVM",
      question = "Explain the ClassLoader delegation hierarchy.",
      answer = "Java delegates class loading upward first: Application ClassLoader -> Platform ClassLoader -> Bootstrap ClassLoader (loads java.base). Parent-first delegation prevents malicious code from replacing core classes like java.lang.String.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("String loader: " + String.class.getClassLoader());
        System.out.println("App loader: " + Main.class.getClassLoader().getClass().getSimpleName());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_016",
      number = 16,
      category = "JDK / JRE / JVM",
      question = "How does the JIT compiler improve JVM performance?",
      answer = "The interpreter initially runs bytecode and profiles hot loops/methods. Once a threshold is crossed, the JIT compiler compiles that hot bytecode directly into optimized native machine instructions (C1/C2 compilers), giving near-C++ throughput.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        long sum = 0;
        for (int i = 0; i < 10_000; i++) sum += i;
        System.out.println("Sum = " + sum);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_017",
      number = 17,
      category = "Collections",
      question = "ArrayList vs LinkedList — when should you use each?",
      answer = "ArrayList uses a contiguous Object[] array with O(1) random access and great CPU cache locality. LinkedList uses doubly-linked nodes with O(N) indexed lookup and higher memory per node. ArrayList outperforms LinkedList in almost every real workload except frequent deque operations (prefer ArrayDeque).",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        List<String> items = new ArrayList<>(List.of("C", "Java"));
        items.add("Python");
        System.out.println(items.get(1));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_018",
      number = 18,
      category = "Collections",
      question = "Compare HashSet, LinkedHashSet, and TreeSet.",
      answer = "HashSet offers O(1) average lookup with unpredictable iteration order. LinkedHashSet preserves insertion order with O(1) lookup. TreeSet backs entries in a Red-Black tree keeping sorted order in O(log N) time.",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Set<Integer> sorted = new TreeSet<>(List.of(30, 10, 20, 10));
        System.out.println(sorted);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_019",
      number = 19,
      category = "Collections",
      question = "Comparable vs Comparator in Java?",
      answer = "Comparable<T> defines natural ordering inside the domain class via compareTo(T o). Comparator<T> defines external, custom, or multiple sort strategies via compare(T a, T b) without modifying the class.",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        List<String> langs = new ArrayList<>(List.of("Java", "C", "Python"));
        langs.sort(Comparator.comparingInt(String::length));
        System.out.println(langs);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_020",
      number = 20,
      category = "Collections",
      question = "Fail-Fast vs Fail-Safe iterators?",
      answer = "Fail-Fast iterators (ArrayList, HashMap) check modCount and immediately throw ConcurrentModificationException on structural modification during iteration. Fail-Safe / Weakly Consistent iterators (CopyOnWriteArrayList, ConcurrentHashMap) iterate over snapshots or concurrent nodes without throwing.",
      codeExample = """import java.util.concurrent.CopyOnWriteArrayList;
public class Main {
    public static void main(String[] args) {
        var list = new CopyOnWriteArrayList<>(java.util.List.of("A", "B"));
        for (String s : list) {
            if ("A".equals(s)) list.add("C");
        }
        System.out.println(list);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_021",
      number = 21,
      category = "HashMap Internals",
      question = "Explain how HashMap works internally in modern Java.",
      answer = "HashMap spreads key.hashCode() and maps it to a bucket index (n - 1) & hash. Empty buckets insert directly; collisions append to a linked list. Once a bucket exceeds TREEIFY_THRESHOLD (8) and table capacity >= 64, Java converts the chain into a Red-Black Tree for O(log N) worst-case lookup.",
      codeExample = """import java.util.HashMap;
public class Main {
    public static void main(String[] args) {
        var map = new HashMap<String, Integer>();
        map.merge("java", 1, Integer::sum);
        map.merge("java", 2, Integer::sum);
        System.out.println(map);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_022",
      number = 22,
      category = "HashMap Internals",
      question = "Why is HashMap capacity always a power of 2?",
      answer = "Power-of-2 capacity n enables fast bitwise masking (n - 1) & hash instead of slower modulo (%). When resizing (2x), each existing entry either stays at index i or moves cleanly to index i + oldCapacity based on a single bit.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        int cap = 16;
        int hash = "Pbrain".hashCode();
        System.out.println("Bucket index: " + ((cap - 1) & (hash ^ (hash >>> 16))));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_023",
      number = 23,
      category = "HashMap Internals",
      question = "What happens if a mutable object's fields change after putting it as a HashMap key?",
      answer = "Its hashCode() changes while the entry stays in the old bucket, making future get() or remove() calls fail to locate the entry (causing subtle bugs and memory leaks). Always use immutable keys like String, Integer, UUID, or immutable records.",
      codeExample = """import java.util.HashMap;
public class Main {
    public static void main(String[] args) {
        var map = new HashMap<String, String>();
        map.put("immutableKey", "Safe Value");
        System.out.println(map.get("immutableKey"));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_024",
      number = 24,
      category = "ConcurrentHashMap",
      question = "How does ConcurrentHashMap achieve thread safety without locking the entire map?",
      answer = "Instead of synchronizing every method on one lock (like Hashtable), modern ConcurrentHashMap uses lock-free CAS (Compare-And-Swap) operations for inserting into empty buckets and synchronizes only on the head node of the specific bucket during collisions. Reads are mostly lock-free using volatile reads.",
      codeExample = """import java.util.concurrent.ConcurrentHashMap;
public class Main {
    public static void main(String[] args) {
        var counts = new ConcurrentHashMap<String, Integer>();
        counts.compute("hits", (k, v) -> v == null ? 1 : v + 1);
        counts.compute("hits", (k, v) -> v == null ? 1 : v + 1);
        System.out.println(counts);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_025",
      number = 25,
      category = "ConcurrentHashMap",
      question = "Why does ConcurrentHashMap forbid null keys and null values while HashMap allows them?",
      answer = "In concurrent maps, a null return from map.get(key) would be ambiguous: does the key not exist, or is it mapped to null? In single-threaded HashMap, containsKey(key) resolves ambiguity safely, whereas concurrent threads can change the map between containsKey() and get().",
      codeExample = """import java.util.concurrent.ConcurrentHashMap;
public class Main {
    public static void main(String[] args) {
        var map = new ConcurrentHashMap<String, String>();
        try { map.put("k", null); }
        catch (NullPointerException e) { System.out.println("Null value rejected!"); }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_026",
      number = 26,
      category = "Generics",
      question = "What is Type Erasure in Java Generics?",
      answer = "The compiler validates generic type parameters at compile time for safety, then erases them (replacing T with Object or its upper bound and inserting casts) in bytecode so old JVMs stay binary-compatible. Because of erasure, new T() or instanceof List<String> is illegal.",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        List<String> a = new ArrayList<>();
        List<Integer> b = new ArrayList<>();
        System.out.println("Same runtime class? " + (a.getClass() == b.getClass()));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_027",
      number = 27,
      category = "Generics",
      question = "Explain PECS (Producer Extends, Consumer Super) with wildcards.",
      answer = "Use ? extends T when you only read/produce T values from a structure (List<? extends Number>). Use ? super T when you write/consume T values into a structure (List<? super Integer>).",
      codeExample = """import java.util.*;
public class Main {
    static double sum(List<? extends Number> nums) {
        double s = 0; for (Number n : nums) s += n.doubleValue(); return s;
    }
    public static void main(String[] args) {
        System.out.println(sum(List.of(1, 2.5, 3L)));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_028",
      number = 28,
      category = "Exceptions",
      question = "Checked vs Unchecked Exceptions vs Errors?",
      answer = "Checked exceptions (IOException, SQLException) must be caught or declared via throws. Unchecked RuntimeExceptions (NullPointerException, IllegalArgumentException) indicate programmer/contract errors and need not be declared. Errors (OutOfMemoryError) signal severe JVM failures.",
      codeExample = """public class Main {
    static void checkAge(int age) {
        if (age < 0) throw new IllegalArgumentException("Age < 0");
    }
    public static void main(String[] args) {
        try { checkAge(-1); } catch (IllegalArgumentException e) { System.out.println(e.getMessage()); }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_029",
      number = 29,
      category = "Exceptions",
      question = "How does try-with-resources prevent resource leaks?",
      answer = "Any object implementing AutoCloseable declared inside try (...) is automatically closed in reverse declaration order when the block exits—even if an exception occurs—suppressing secondary close exceptions cleanly instead of losing the primary cause.",
      codeExample = """class Resource implements AutoCloseable {
    public void work() { System.out.println("Working"); }
    public void close() { System.out.println("Closed safely"); }
}
public class Main {
    public static void main(String[] args) {
        try (var r = new Resource()) { r.work(); }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_030",
      number = 30,
      category = "Exceptions",
      question = "Difference between throw and throws?",
      answer = "throw is used inside a method or block to explicitly raise a single exception object. throws appears in a method signature to declare checked exception types the caller must handle.",
      codeExample = """public class Main {
    static int parsePos(String s) throws NumberFormatException {
        int v = Integer.parseInt(s);
        if (v < 0) throw new IllegalArgumentException("Negative");
        return v;
    }
    public static void main(String[] args) { System.out.println(parsePos("25")); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_031",
      number = 31,
      category = "Multithreading",
      question = "Difference between Runnable and Callable?",
      answer = "Runnable.run() returns void and cannot throw checked exceptions. Callable<V>.call() returns a typed result V, can throw checked exceptions, and produces a Future<V> when submitted to an ExecutorService.",
      codeExample = """import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newSingleThreadExecutor();
        Future<Integer> f = pool.submit(() -> 21 * 2);
        System.out.println("Callable result = " + f.get());
        pool.shutdown();
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_032",
      number = 32,
      category = "Multithreading",
      question = "Why is calling thread.run() directly wrong compared to start()?",
      answer = "Calling run() executes the method synchronously on the caller's thread like an ordinary method call. start() asks the JVM to allocate a new call stack/thread and invoke run() concurrently.",
      codeExample = """public class Main {
    public static void main(String[] args) throws InterruptedException {
        Thread t = new Thread(() -> System.out.println("Worker: " + Thread.currentThread().getName()));
        t.start();
        t.join();
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_033",
      number = 33,
      category = "Multithreading",
      question = "What are the lifecycle states of a Java Thread?",
      answer = "Thread.State defines: NEW (created), RUNNABLE (running or ready for OS CPU), BLOCKED (waiting for a monitor lock), WAITING (indefinite wait/join), TIMED_WAITING (sleep/timed wait), and TERMINATED (completed).",
      codeExample = """public class Main {
    public static void main(String[] args) throws InterruptedException {
        Thread t = new Thread(() -> {});
        System.out.println("Before start: " + t.getState());
        t.start(); t.join();
        System.out.println("After join: " + t.getState());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_034",
      number = 34,
      category = "Multithreading",
      question = "How does CompletableFuture improve asynchronous pipelines?",
      answer = "CompletableFuture supports non-blocking chained transformations (thenApply, thenCompose, allOf, exceptionally) without calling blocking get() between stages.",
      codeExample = """import java.util.concurrent.CompletableFuture;
public class Main {
    public static void main(String[] args) {
        String res = CompletableFuture.supplyAsync(() -> "Java")
            .thenApply(s -> s + " 25")
            .join();
        System.out.println(res);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_035",
      number = 35,
      category = "Locks & Sync",
      question = "What does the volatile keyword guarantee vs AtomicInteger?",
      answer = "volatile guarantees cross-thread visibility and prevents instruction reordering, but compound actions like count++ remain non-atomic race conditions. AtomicInteger uses hardware CAS instructions so incrementAndGet() is both visible and atomic.",
      codeExample = """import java.util.concurrent.atomic.AtomicInteger;
public class Main {
    public static void main(String[] args) {
        AtomicInteger counter = new AtomicInteger(0);
        System.out.println(counter.incrementAndGet());
        System.out.println(counter.addAndGet(4));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_036",
      number = 36,
      category = "Locks & Sync",
      question = "Compare synchronized vs ReentrantLock.",
      answer = "synchronized acquires and releases a monitor lock automatically on block exit. ReentrantLock requires explicit lock()/unlock() inside finally, but adds tryLock(timeout), lockInterruptibly(), fairness policies, and multiple Condition queues.",
      codeExample = """import java.util.concurrent.locks.ReentrantLock;
public class Main {
    public static void main(String[] args) {
        ReentrantLock lock = new ReentrantLock();
        lock.lock();
        try { System.out.println("Critical section protected"); }
        finally { lock.unlock(); }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_037",
      number = 37,
      category = "Locks & Sync",
      question = "What is a Deadlock and how do you prevent it?",
      answer = "Deadlock happens when two or more threads wait forever for locks held by each other (Circular Wait + Hold and Wait + Mutual Exclusion + No Preemption). Prevent it by enforcing a consistent global lock acquisition order or using tryLock() with timeouts.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        Object lockA = new Object(), lockB = new Object();
        synchronized (lockA) {
            synchronized (lockB) { System.out.println("Ordered lock avoids deadlock"); }
        }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_038",
      number = 38,
      category = "Virtual Threads",
      question = "What are Virtual Threads (Project Loom) and when should you use them?",
      answer = "Virtual threads (standardized in Java 21 LTS and enhanced without pinning on synchronized in Java 24/25) are lightweight JVM-managed threads scheduled onto a small pool of OS carrier threads. Whenever a virtual thread blocks on I/O, the JVM unmounts it cleanly, enabling millions of concurrent I/O tasks with simple blocking style code.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Virtual threads scale I/O concurrency cleanly via JDK 21+ Thread.ofVirtual()!");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_039",
      number = 39,
      category = "Virtual Threads",
      question = "How does Java 25 improve Virtual Threads over Java 21?",
      answer = "In Java 21, blocking inside a synchronized block pinned the OS carrier thread. Java 24/25 implements JEP 491, allowing virtual threads to unmount cleanly even inside synchronized monitors without needing ReentrantLock everywhere, and adds ScopedValue for safer immutable context sharing.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("JEP 491 in Java 25 removes synchronized pinning for virtual threads.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_040",
      number = 40,
      category = "Streams & Lambdas",
      question = "What is a Functional Interface and name four built-in ones?",
      answer = "A functional interface has exactly one abstract method (@FunctionalInterface) and can be implemented by a lambda or method reference. Core java.util.function interfaces: Predicate<T> (T -> boolean), Function<T,R> (T -> R), Consumer<T> (T -> void), and Supplier<T> (() -> T).",
      codeExample = """import java.util.function.*;
public class Main {
    public static void main(String[] args) {
        Predicate<Integer> isEven = n -> n % 2 == 0;
        Function<Integer, Integer> sq = n -> n * n;
        System.out.println(isEven.test(4) + " -> " + sq.apply(4));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_041",
      number = 41,
      category = "Streams & Lambdas",
      question = "Intermediate vs Terminal Stream operations?",
      answer = "Intermediate operations (filter, map, flatMap, sorted) are lazy and return a new Stream without executing until needed. Terminal operations (collect, toList, reduce, count, forEach) trigger the pipeline and produce a result or side effect.",
      codeExample = """import java.util.List;
public class Main {
    public static void main(String[] args) {
        int sum = List.of(1, 2, 3, 4).stream()
            .filter(n -> n % 2 == 0)
            .mapToInt(n -> n * 10)
            .sum();
        System.out.println("Sum = " + sum);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_042",
      number = 42,
      category = "Streams & Lambdas",
      question = "Difference between map() and flatMap() in Streams?",
      answer = "map() applies a 1-to-1 function (Stream<T> -> Stream<R>). flatMap() applies a 1-to-many function returning a Stream<R> per item and flattens all inner streams into one single Stream<R>.",
      codeExample = """import java.util.List;
public class Main {
    public static void main(String[] args) {
        var nested = List.of(List.of(1, 2), List.of(3, 4));
        var flat = nested.stream().flatMap(List::stream).toList();
        System.out.println(flat);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_043",
      number = 43,
      category = "Optional",
      question = "Why was Optional introduced, and compare orElse() vs orElseGet()?",
      answer = "Optional explicitly models an absent return value to eliminate surprise NullPointerExceptions. orElse(defaultVal) ALWAYS evaluates its argument expression eagerly even if a value is present, whereas orElseGet(supplier) evaluates the supplier lazily ONLY when Optional is empty.",
      codeExample = """import java.util.Optional;
public class Main {
    public static void main(String[] args) {
        Optional<String> name = Optional.ofNullable(null);
        System.out.println(name.orElseGet(() -> "Guest"));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_044",
      number = 44,
      category = "Optional",
      question = "What are common anti-patterns with Optional?",
      answer = "Avoid calling .get() without checking .isPresent() (use orElseThrow/orElse/ifPresent), avoid using Optional as class fields (not Serializable) or method parameters (use overloading or nullable validation instead).",
      codeExample = """import java.util.Optional;
public class Main {
    static Optional<Integer> parseInt(String s) {
        try { return Optional.of(Integer.parseInt(s)); }
        catch (NumberFormatException e) { return Optional.empty(); }
    }
    public static void main(String[] args) {
        parseInt("42").ifPresent(v -> System.out.println("Parsed " + v));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_045",
      number = 45,
      category = "Records & Sealed",
      question = "What is a Java record and when should you use it?",
      answer = "A record is an immutable, transparent data carrier whose private final fields, canonical constructor, accessors, equals(), hashCode(), and toString() are generated automatically. Ideal for DTOs, API responses, composite map keys, and value objects.",
      codeExample = """record Point(int x, int y) {
    Point { if (x < 0 || y < 0) throw new IllegalArgumentException(); }
}
public class Main {
    public static void main(String[] args) {
        var p = new Point(3, 4);
        System.out.println(p + " x=" + p.x());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_046",
      number = 46,
      category = "Records & Sealed",
      question = "How do Sealed Classes work with Pattern Matching switch?",
      answer = "A sealed class/interface declares permits SubType1, SubType2 to strictly control its subtype hierarchy. The compiler knows every possible subtype, allowing exhaustive pattern-matching switch expressions without an unreachable default branch (Java 21/25 LTS).",
      codeExample = """sealed interface Result permits Ok, Err {}
record Ok(int val) implements Result {}
record Err(String msg) implements Result {}
public class Main {
    public static void main(String[] args) {
        Result r = new Ok(200);
        if (r instanceof Ok ok) System.out.println("Status " + ok.val());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_047",
      number = 47,
      category = "Serialization",
      question = "What is serialVersionUID and transient in Java Serialization?",
      answer = "serialVersionUID is an explicit version identifier ensuring serialized bytes deserialize cleanly into compatible class versions (preventing InvalidClassException). Fields marked transient are excluded from byte serialization—critical for passwords, DB connections, and derived caches.",
      codeExample = """import java.io.*;
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    String name;
    transient String token;
    User(String n, String t) { name = n; token = t; }
}
public class Main {
    public static void main(String[] args) throws Exception {
        var baos = new ByteArrayOutputStream();
        try (var oos = new ObjectOutputStream(baos)) { oos.writeObject(new User("Manya", "secret")); }
        try (var ois = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            User u = (User) ois.readObject();
            System.out.println(u.name + " token=" + u.token);
        }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_048",
      number = 48,
      category = "Serialization",
      question = "Why is native Java ObjectInputStream considered risky for untrusted inputs?",
      answer = "Deserializing untrusted binary streams can trigger gadget chains inside arbitrary classes on the classpath before your code validates types, leading to remote code execution. Modern Java APIs prefer JSON/Protobuf or ObjectInputFilter allowlists.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Always use ObjectInputFilter or JSON/Protobuf for untrusted data!");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_049",
      number = 49,
      category = "File I/O & NIO",
      question = "Compare java.io (InputStream/Reader) vs java.nio.file (Path & Files).",
      answer = "Classic java.io uses blocking stream/reader hierarchies around File. Modern NIO.2 (java.nio.file.Path & Files) supports atomic copies, Files.readString/writeString, walking directory trees with Streams, non-blocking Channels, and better symlink/attribute error reporting.",
      codeExample = """import java.nio.file.*;
public class Main {
    public static void main(String[] args) throws Exception {
        Path p = Path.of("pbrain_nio.txt");
        Files.writeString(p, "Hello NIO.2!");
        System.out.println(Files.readString(p));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_050",
      number = 50,
      category = "File I/O & NIO",
      question = "Byte Streams vs Character Streams in Java?",
      answer = "Byte streams (InputStream, OutputStream) process raw 8-bit binary data for images, PDFs, and sockets. Character streams (Reader, Writer) handle 16-bit Unicode characters with explicit encoding such as StandardCharsets.UTF_8.",
      codeExample = """import java.io.*;
import java.nio.charset.StandardCharsets;
public class Main {
    public static void main(String[] args) throws Exception {
        byte[] bytes = "Java UTF-8".getBytes(StandardCharsets.UTF_8);
        System.out.println(new String(bytes, StandardCharsets.UTF_8));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_051",
      number = 51,
      category = "JDBC & SQL Injection",
      question = "Why must PreparedStatement replace Statement for user input?",
      answer = "Statement concatenates raw input into SQL text, allowing SQL Injection (e.g., ' OR '1'='1). PreparedStatement precompiles parameterized SQL placeholders (?) and binds values safely as data rather than executable SQL syntax, also improving query plan caching.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        String safeSql = "SELECT id, name FROM students WHERE email = ?";
        System.out.println("Always bind parameters with PreparedStatement: " + safeSql);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_052",
      number = 52,
      category = "JDBC & SQL Injection",
      question = "What is JDBC Connection Pooling (e.g., HikariCP) and why is it essential?",
      answer = "Opening a fresh TCP + TLS + DB authentication session per HTTP request takes tens of milliseconds. A connection pool (HikariCP, default in Spring Boot) keeps pre-warmed connections ready to borrow and return in sub-millisecond time.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Always wrap JDBC Connection/PreparedStatement/ResultSet in try-with-resources to return pooled connections!");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_053",
      number = 53,
      category = "Core Java",
      question = "Explain Pass-by-Value in Java for both primitives and objects.",
      answer = "Java is ALWAYS pass-by-value. For primitives, a copy of the numeric value is passed. For objects, a copy of the reference address is passed: mutating fields of that object affects the caller's object, but reassigning the parameter variable does NOT affect the caller's reference.",
      codeExample = """class Box { int v = 10; }
public class Main {
    static void mutate(Box b) { b.v = 99; b = new Box(); }
    public static void main(String[] args) {
        Box box = new Box(); mutate(box);
        System.out.println("box.v = " + box.v);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_054",
      number = 54,
      category = "Core Java",
      question = "What is the difference between StringJoiner, String.join(), and Collectors.joining()?",
      answer = "String.join(delimiter, elements) quickly joins strings; StringJoiner adds prefix/suffix and empty-value handling; Collectors.joining(delimiter, prefix, suffix) reduces Streams cleanly.",
      codeExample = """import java.util.List;
import java.util.stream.Collectors;
public class Main {
    public static void main(String[] args) {
        String joined = List.of("C", "Java", "Python").stream().collect(Collectors.joining(", ", "[", "]"));
        System.out.println(joined);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_055",
      number = 55,
      category = "Collections",
      question = "Compare Stack class vs ArrayDeque as a stack.",
      answer = "java.util.Stack extends legacy synchronized Vector, adding unnecessary locking overhead on every push/pop. ArrayDeque is faster, unsynchronized, non-null, and explicitly recommended by the Javadoc for both LIFO stacks and FIFO queues.",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Deque<String> stack = new ArrayDeque<>();
        stack.push("First"); stack.push("Second");
        System.out.println(stack.pop() + " then " + stack.pop());
    }
}"""
    )
  )
}
