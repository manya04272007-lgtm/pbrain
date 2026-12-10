package com.example.data

import com.example.model.JavaInterviewQuestion

object JavaInterviewPart2Data {
  val questions: List<JavaInterviewQuestion> = listOf(
    JavaInterviewQuestion(
      id = "java_iq_056",
      number = 56,
      category = "Spring vs Spring Boot",
      question = "What is the key difference between Spring Framework and Spring Boot?",
      answer = "Spring Framework provides core IoC/DI, AOP, MVC, and Transaction support but requires manual XML/Java configuration, dependency alignment, and external servlet deployment. Spring Boot builds on Spring with starter POMs, auto-configuration, embedded Tomcat/Jetty/Netty, and Actuator production metrics.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Spring = Core DI/MVC engine | Spring Boot = Auto-configured opinionated starter platform");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_057",
      number = 57,
      category = "Spring vs Spring Boot",
      question = "Why is Constructor Injection preferred over @Autowired Field Injection in Spring?",
      answer = "Constructor injection makes dependencies final/immutable, guarantees required collaborators are non-null at instantiation, eliminates Spring reflection hacks in plain JUnit unit tests, and exposes circular dependencies early at startup.",
      codeExample = """interface Repo { String find(); }
class Service {
    private final Repo repo;
    Service(Repo repo) { this.repo = repo; }
    void run() { System.out.println(repo.find()); }
}
public class Main {
    public static void main(String[] args) { new Service(() -> "Constructor DI works!").run(); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_058",
      number = 58,
      category = "Spring vs Spring Boot",
      question = "Explain the Bean Scopes in Spring.",
      answer = "Singleton (default: one shared bean per Spring IoC container), Prototype (new instance every request), Request (one per HTTP request), Session (one per HTTP session), Application (one per ServletContext), and WebSocket.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Default Spring bean scope is Singleton — keep beans stateless!");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_059",
      number = 59,
      category = "Spring vs Spring Boot",
      question = "How does @SpringBootApplication work under the hood?",
      answer = "@SpringBootApplication combines three annotations: @SpringBootConfiguration (Java config class), @EnableAutoConfiguration (triggers auto-config beans based on classpath dependencies), and @ComponentScan (scans packages for @Service, @Repository, @RestController).",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("@SpringBootApplication = @Configuration + @EnableAutoConfiguration + @ComponentScan");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_060",
      number = 60,
      category = "Hibernate / JPA",
      question = "Compare JDBC vs JPA vs Hibernate.",
      answer = "JDBC is the low-level standard Java SQL API. JPA (Jakarta Persistence) is the high-level ORM specification (@Entity, EntityManager, JPQL). Hibernate is the most widely used JPA implementation engine that adds caching, dirty checking, and dialect SQL generation.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("JPA = Standard Spec (Jakarta Persistence) | Hibernate = ORM Implementation");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_061",
      number = 61,
      category = "Hibernate / JPA",
      question = "What is the N+1 Select Problem in Hibernate/JPA and how do you fix it?",
      answer = "Fetching N parent entities (1 query) and then lazily loading a child collection on each triggers N extra SQL queries (N+1 total). Fix it using JPQL JOIN FETCH, @EntityGraph, or batch fetching (@BatchSize).",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Fix N+1 with: SELECT o FROM Order o JOIN FETCH o.items");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_062",
      number = 62,
      category = "Hibernate / JPA",
      question = "First-Level Cache vs Second-Level Cache in Hibernate?",
      answer = "First-Level Cache is built into each EntityManager/Session and deduplicates repeated entity lookups within one transaction. Second-Level Cache is optional and shared across sessions (e.g., via Caffeine/Ehcache) for read-mostly reference data.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("L1 cache = Session scoped (always on) | L2 cache = SessionFactory/App scoped (opt-in)");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_063",
      number = 63,
      category = "Maven & Gradle",
      question = "Compare Apache Maven vs Gradle.",
      answer = "Maven uses declarative pom.xml and fixed standard lifecycles (clean, compile, test, package). Gradle uses concise Kotlin/Groovy DSLs (build.gradle.kts), incremental task graphs, and build caches—offering faster incremental builds on large multi-module and Android apps.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Maven = pom.xml conventions | Gradle = build.gradle.kts incremental build cache");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_064",
      number = 64,
      category = "Maven & Gradle",
      question = "In Gradle, how do implementation and api dependencies differ?",
      answer = "implementation dependencies are hidden from downstream consumer modules, keeping compile classpaths small and enabling faster incremental recompilation. api exposes transitive types in your library's public signature to consumers.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Prefer Gradle `implementation(...)` by default for faster rebuilds.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_065",
      number = 65,
      category = "JUnit 5",
      question = "Compare JUnit 5 @BeforeEach vs @BeforeAll and @ParameterizedTest.",
      answer = "@BeforeEach runs fresh before every test method for state isolation. @BeforeAll (static by default) runs once before all tests in a class for expensive setup. @ParameterizedTest reuses one test body across @ValueSource or @CsvSource inputs.",
      codeExample = """public class Main {
    static int add(int a, int b) { return a + b; }
    public static void main(String[] args) {
        assert add(2, 3) == 5;
        System.out.println("Verified add(2, 3) == 5");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_066",
      number = 66,
      category = "JUnit 5",
      question = "What is the purpose of Mockito alongside JUnit 5?",
      answer = "Unit tests must test one class in isolation without hitting real databases or external REST endpoints. Mockito creates fast test doubles (@Mock, when().thenReturn(), verify()) to simulate collaborator behavior deterministically.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Arrange (stub mock) -> Act (call unit) -> Assert (assertEquals + verify)");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_067",
      number = 67,
      category = "GC & JVM Memory",
      question = "Explain the main runtime memory areas of the JVM.",
      answer = "Heap (shared objects collected by GC), Metaspace (native memory storing class metadata & static structure, replacing PermGen since Java 8), JVM Stacks (per-thread method frames & local primitives/references), PC Register, and Native Method Stack.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        Runtime rt = Runtime.getRuntime();
        System.out.println("Max Heap MB: " + (rt.maxMemory() / (1024 * 1024)));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_068",
      number = 68,
      category = "GC & JVM Memory",
      question = "What is Stop-The-World (STW) and how do G1GC vs ZGC minimize it?",
      answer = "STW pauses application threads briefly while GC relocates objects or updates roots. G1GC divides heap into regions and incrementally evacuates high-garbage regions within predictable pause targets. Generational ZGC (Java 21/25) performs almost all marking and compaction concurrently, keeping pauses under ~1 millisecond even on multi-gigabyte heaps.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("G1GC = balanced default | Generational ZGC = sub-ms pauses on Java 25 LTS");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_069",
      number = 69,
      category = "GC & JVM Memory",
      question = "Can Java still have memory leaks even with Garbage Collection?",
      answer = "Yes! A memory leak in Java occurs when useless objects remain reachable from GC roots—for instance via unbounded static caches, unclosed ThreadLocal values in thread pools, registered listeners never removed, or unclosed JDBC/stream handles.",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Map<String, String> cache = new WeakHashMap<>();
        String key = new String("tempKey");
        cache.put(key, "Temp Data");
        System.out.println("Cache size: " + cache.size());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_070",
      number = 70,
      category = "Security",
      question = "Why is char[] or zeroed secrets sometimes preferred over String for passwords in desktop/JVM security, and how should passwords be stored?",
      answer = "Strings remain immutable in heap/pools until GC, whereas a mutable char[]/byte[] can be overwritten with zeros immediately after authentication. For storage, NEVER encrypt/store plaintext; hash passwords using slow salted KDFs like Argon2id or BCrypt.",
      codeExample = """import java.util.Arrays;
public class Main {
    public static void main(String[] args) {
        char[] pwd = {'s', 'e', 'c', 'r', 'e', 't'};
        Arrays.fill(pwd, '\0');
        System.out.println("Password char[] cleared after verification.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_071",
      number = 71,
      category = "Security",
      question = "How did Java improve security after removing the legacy SecurityManager?",
      answer = "Java 17 deprecated SecurityManager and Java 24/25 permanently disabled it. Security is now enforced via strong module encapsulation (--illegal-access removed), OS container sandboxing, TLS 1.3 defaults, PreparedStatements, and ObjectInputFilter serialization allowlists.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Modern Java security uses JPMS strong encapsulation + OS/container isolation + TLS 1.3.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_072",
      number = 72,
      category = "Java 25 LTS",
      question = "Why is Java 25 LTS (September 2025) the recommended enterprise and learning baseline?",
      answer = "Java 25 is an Oracle/OpenJDK Long-Term Support release receiving multi-year security and stability updates (through at least 2033 with vendors like Eclipse Temurin/Oracle). It combines Virtual Threads without synchronized pinning, Pattern Matching enhancements, Scoped Values, Generational ZGC, Compact Object Headers, and Compact Source Files for learners.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Java 25 LTS: Enterprise stability + modern developer ergonomics!");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_073",
      number = 73,
      category = "Java 25 LTS",
      question = "What are Compact Source Files & Instance Main Methods (JEP 512 in Java 25)?",
      answer = "In Java 25 LTS, beginners can omit boilerplate public class Main and public static void main(String[] args), writing simply void main() { IO.println(\"Hello!\"); } inside a compact source file—while full class-based syntax remains required when teaching packages, OOP, and Judge0 JDK 17 execution.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Java 25 adds `void main()` + `IO.println()` while keeping full `public class Main` compatible.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_074",
      number = 74,
      category = "Java 25 LTS",
      question = "What is Flexible Constructor Bodies (JEP 513 in Java 25 LTS)?",
      answer = "Historically, super(...) or this(...) had to be the very first statement in a constructor. Java 25 stabilizes Flexible Constructor Bodies so constructors can validate arguments, compute helper values, and initialize fields before calling super(...), avoiding subtle superclass method-dispatch bugs.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Java 25 JEP 513 permits validation & safe setup statements before super(...).");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_075",
      number = 75,
      category = "Java 25 LTS",
      question = "What are Scoped Values (JEP 506 in Java 25 LTS) vs ThreadLocal?",
      answer = "ThreadLocal stores mutable per-thread state that often leaks in thread pools if remove() is forgotten and wastes memory if copied across thousands of virtual threads. ScopedValue binds immutable data strictly for the lifetime of a bounded call tree, auto-clearing on exit with zero leak risk.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("ScopedValue replaces mutable ThreadLocal for virtual-thread request context in Java 25 LTS.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_076",
      number = 76,
      category = "Java 25 LTS",
      question = "How do Compact Object Headers (JEP 519) & Ahead-of-Time Method Profiling (JEP 515) in Java 25 help production apps?",
      answer = "Compact Object Headers shrink HotSpot object header overhead from 96–128 bits down to 64 bits (-XX:+UseCompactObjectHeaders), cutting heap footprint by 10–20%. AOT method profiling caches warmup runtime profiles so newly launched cloud containers hit peak JIT speed almost immediately.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Java 25 LTS reduces microservice RAM and cold-start warmup time.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_077",
      number = 77,
      category = "Java 27",
      question = "What is the relationship between Java 25 LTS and Java 27 (September 2026 feature release)?",
      answer = "Following Oracle's 6-month release cadence: Java 25 (Sept 2025) is an LTS release, Java 26 (March 2026) is a short-term 6-month feature release, and Java 27 (September 2026) is the latest feature release as of November 2026. Production systems typically standardize on Java 25 LTS while evaluating new features on Java 27.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("LTS: 8, 11, 17, 21, 25 | Latest Feature Release (Nov 2026): Java 27");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_078",
      number = 78,
      category = "Java 27",
      question = "Why do production teams stay on Java 25 LTS rather than deploying Java 27 everywhere immediately?",
      answer = "Non-LTS releases like Java 27 receive OpenJDK updates for only 6 months until Java 28 ships, forcing frequent upgrades. LTS releases like Java 25 receive years of security backports, vendor certifications (Spring Boot, Gradle, Hibernate, Docker images), and enterprise stability.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("LTS = 6+ years support | Non-LTS = 6 months window between feature releases.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_079",
      number = 79,
      category = "Core Java",
      question = "Difference between StringTokenizer, String.split(), and Scanner?",
      answer = "StringTokenizer is legacy; String.split(regex) splits using regex into a String[] array; Scanner parses primitive tokens (nextInt(), nextDouble()) and lines from InputStream/String with configurable delimiters.",
      codeExample = """import java.util.Arrays;
public class Main {
    public static void main(String[] args) {
        String[] parts = "Java,C,Python".split(",");
        System.out.println(Arrays.toString(parts));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_080",
      number = 80,
      category = "Core Java",
      question = "What is Autoboxing and Unboxing, and what trap exists around Integer caching?",
      answer = "Autoboxing converts primitives to wrappers (int -> Integer). Java caches Integer values between -128 and 127 via Integer.valueOf(), so == succeeds for 100 == 100 but FAILS for 200 == 200. Always use .equals() for wrapper objects.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        Integer a = 127, b = 127, x = 200, y = 200;
        System.out.println((a == b) + " / " + (x == y) + " / equals=" + x.equals(y));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_081",
      number = 81,
      category = "Core Java",
      question = "What is BigDecimal and why should float/double NEVER be used for currency?",
      answer = "IEEE-754 binary floats cannot represent decimal fractions like 0.1 + 0.2 accurately (producing 0.30000000000000004). BigDecimal represents exact base-10 decimals with explicit RoundingMode for banking and tax calculations.",
      codeExample = """import java.math.BigDecimal;
public class Main {
    public static void main(String[] args) {
        BigDecimal sum = new BigDecimal("0.1").add(new BigDecimal("0.2"));
        System.out.println("Exact currency sum = " + sum);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_082",
      number = 82,
      category = "OOP",
      question = "Explain Covariant Return Types in method overriding.",
      answer = "An overriding method in a subclass can declare a more specific return type (subclass of the parent method's return type), reducing casts for callers.",
      codeExample = """class Animal { Animal spawn() { return this; } }
class Dog extends Animal { @Override Dog spawn() { return this; } }
public class Main {
    public static void main(String[] args) {
        Dog d = new Dog().spawn();
        System.out.println(d.getClass().getSimpleName());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_083",
      number = 83,
      category = "OOP",
      question = "Explain SOLID Principles concisely with Java examples.",
      answer = "Single Responsibility (one reason to change), Open/Closed (extend via interfaces, don't rewrite stable code), Liskov Substitution (subclasses honor parent contracts), Interface Segregation (small focused interfaces), Dependency Inversion (depend on abstractions, not concrete classes).",
      codeExample = """interface Notifier { void send(String msg); }
class EmailNotifier implements Notifier { public void send(String m) { System.out.println("Email: " + m); } }
public class Main {
    public static void main(String[] args) { Notifier n = new EmailNotifier(); n.send("SOLID works"); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_084",
      number = 84,
      category = "OOP",
      question = "How do you write a thread-safe Singleton in Java?",
      answer = "Two cleanest approaches: (1) Enum Singleton (public enum Registry { INSTANCE; }) which protects against reflection and serialization automatically, or (2) Initialization-on-Demand Holder idiom using a static inner class.",
      codeExample = """enum AppConfig {
    INSTANCE;
    public String env() { return "Production"; }
}
public class Main {
    public static void main(String[] args) {
        System.out.println(AppConfig.INSTANCE.env());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_085",
      number = 85,
      category = "Collections",
      question = "Why should HashMap initial capacity and load factor be considered for large fixed maps?",
      answer = "Default capacity is 16 and load factor 0.75 (resizes at 12 entries). Pre-sizing with Math.ceil(expectedSize / 0.75) + 1 avoids repeated O(N) table rehashing when loading known large datasets.",
      codeExample = """import java.util.HashMap;
public class Main {
    public static void main(String[] args) {
        var map = new HashMap<Integer, String>(128);
        map.put(1, "Pre-sized map");
        System.out.println(map);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_086",
      number = 86,
      category = "Collections",
      question = "Compare List.of() / Map.of() vs Arrays.asList() vs new ArrayList<>().",
      answer = "List.of() (Java 9+) creates a truly unmodifiable list that rejects null elements and all mutations. Arrays.asList() creates a fixed-size list backed by an array (set() works, add/remove throw, nulls allowed). ArrayList is fully mutable.",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        List<String> fixed = List.of("A", "B");
        List<String> mutable = new ArrayList<>(fixed);
        mutable.add("C");
        System.out.println(mutable);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_087",
      number = 87,
      category = "Collections",
      question = "How does PriorityQueue work internally?",
      answer = "PriorityQueue is backed by a binary min-heap array: peek() is O(1), while offer() and poll() are O(log N). Iteration order is NOT sorted—use repeated poll() to extract elements in priority order.",
      codeExample = """import java.util.PriorityQueue;
public class Main {
    public static void main(String[] args) {
        var pq = new PriorityQueue<Integer>();
        pq.add(30); pq.add(10); pq.add(20);
        while (!pq.isEmpty()) System.out.print(pq.poll() + " ");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_088",
      number = 88,
      category = "Streams & Lambdas",
      question = "What are Effectively Final variables in Java lambdas?",
      answer = "A local variable referenced inside a lambda or anonymous class must be final or effectively final (never reassigned after initialization), because lambdas capture a copy of the stack variable value.",
      codeExample = """import java.util.List;
public class Main {
    public static void main(String[] args) {
        String prefix = "Lang: ";
        List.of("Java", "C").forEach(s -> System.out.println(prefix + s));
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_089",
      number = 89,
      category = "Streams & Lambdas",
      question = "How does Collectors.groupingBy() aggregate lists into maps?",
      answer = "groupingBy(classifier, downstream) partitions stream elements by a key function and can summarize each group with downstream collectors like counting(), summingInt(), or toSet().",
      codeExample = """import java.util.*;
import java.util.stream.Collectors;
public class Main {
    public static void main(String[] args) {
        var words = List.of("ant", "cat", "bear", "dog");
        var byLen = words.stream().collect(Collectors.groupingBy(String::length));
        System.out.println(byLen);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_090",
      number = 90,
      category = "Streams & Lambdas",
      question = "When can parallelStream() actually slow down or break an application?",
      answer = "parallelStream() splits work across the shared common ForkJoinPool. For small datasets, splitting overhead exceeds CPU savings; for blocking I/O or shared mutable state, it creates race conditions or starves the shared pool.",
      codeExample = """import java.util.stream.IntStream;
public class Main {
    public static void main(String[] args) {
        int total = IntStream.rangeClosed(1, 100).parallel().sum();
        System.out.println("Parallel sum = " + total);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_091",
      number = 91,
      category = "Exceptions",
      question = "What happens if both try and finally blocks return or throw?",
      answer = "The finally block runs before the method exits; any return or throw inside finally OVERRIDES the return/exception from try, hiding the original error. Never put return statements inside finally.",
      codeExample = """public class Main {
    static String safeDemo() {
        try { return "from-try"; }
        finally { System.out.println("finally ran"); }
    }
    public static void main(String[] args) { System.out.println(safeDemo()); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_092",
      number = 92,
      category = "JDK / JRE / JVM",
      question = "What happens during Class Initialization (`<clinit>`) vs Object Instantiation (`<init>`)?",
      answer = "Static fields and static {} blocks execute once when a class is first actively used (`<clinit>`). Instance field initializers, instance {} blocks, and constructors execute (`<init>`) every time `new` allocates an object, starting from java.lang.Object downward.",
      codeExample = """class OrderTest {
    static { System.out.println("1. Static init"); }
    { System.out.println("2. Instance init"); }
    OrderTest() { System.out.println("3. Constructor"); }
}
public class Main {
    public static void main(String[] args) { new OrderTest(); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_093",
      number = 93,
      category = "Core Java",
      question = "Why is java.time (LocalDate, Instant, ZonedDateTime) vastly superior to legacy java.util.Date?",
      answer = "java.util.Date and SimpleDateFormat are mutable, 0-based-month confusing, and NOT thread-safe. java.time (JSR-310) is completely immutable, thread-safe, ISO-8601 standard, and separates machine Instant from human LocalDate/ZonedDateTime.",
      codeExample = """import java.time.*;
public class Main {
    public static void main(String[] args) {
        LocalDate d = LocalDate.of(2025, 9, 16);
        System.out.println("Java 25 LTS release: " + d);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_094",
      number = 94,
      category = "Core Java",
      question = "Explain Deep Copy vs Shallow Copy in Java.",
      answer = "Shallow copy duplicates top-level fields, sharing references to mutable nested objects. Deep copy recursively duplicates all mutable nested objects so changes to the clone never leak back to the original.",
      codeExample = """import java.util.*;
public class Main {
    public static void main(String[] args) {
        List<String> orig = new ArrayList<>(List.of("Java"));
        List<String> copy = new ArrayList<>(orig);
        copy.add("Spring");
        System.out.println(orig + " vs " + copy);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_095",
      number = 95,
      category = "Multithreading",
      question = "What is the Java Memory Model (JMM) 'happens-before' guarantee?",
      answer = "Happens-before guarantees that memory writes performed by one action are reliably visible to another thread reading afterward—established by synchronized unlock->lock, volatile write->read, Thread.start(), and Thread.join().",
      codeExample = """public class Main {
    private static volatile boolean ready = false;
    private static int data = 0;
    public static void main(String[] args) throws Exception {
        Thread w = new Thread(() -> { data = 42; ready = true; });
        w.start(); w.join();
        if (ready) System.out.println("Visible data = " + data);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_096",
      number = 96,
      category = "Multithreading",
      question = "Compare ExecutorService fixedThreadPool vs cachedThreadPool vs VirtualThreadPerTaskExecutor.",
      answer = "Fixed pool caps OS threads (great for CPU-bound work matched to core count). Cached pool grows unboundedly (risking OOM on traffic spikes). VirtualThreadPerTaskExecutor (Java 21/25) creates cheap virtual threads per I/O request without OS thread explosion.",
      codeExample = """import java.util.concurrent.*;
public class Main {
    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        Future<String> res = pool.submit(() -> "Pool task OK");
        System.out.println(res.get());
        pool.shutdown();
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_097",
      number = 97,
      category = "Locks & Sync",
      question = "How do wait(), notify(), and notifyAll() work, and why are they on Object instead of Thread?",
      answer = "Because every Java object carries an intrinsic monitor lock, wait()/notify() coordinate threads waiting on that shared object's monitor and MUST be called inside a synchronized block on that same object inside a `while` condition loop.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Always call wait() inside `while (!condition)` within `synchronized (monitor)`!");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_098",
      number = 98,
      category = "Generics",
      question = "What is the difference between List<Object> and List<?>?",
      answer = "List<Object> accepts only an actual List<Object> (because generics are invariant—List<String> is NOT a List<Object>). List<?> is an unbounded wildcard accepting any List<T> for safe read-only Object inspection.",
      codeExample = """import java.util.List;
public class Main {
    static void printAll(List<?> list) {
        for (Object o : list) System.out.print(o + " ");
        System.out.println();
    }
    public static void main(String[] args) { printAll(List.of("Java", 25)); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_099",
      number = 99,
      category = "Records & Sealed",
      question = "Can a Java record extend another class or implement interfaces?",
      answer = "A record implicitly extends java.lang.Record, so it CANNOT extend any other class (records are also implicitly final). However, a record CAN implement multiple interfaces and define static fields/methods and compact constructors.",
      codeExample = """interface Printable { String display(); }
record Course(String name) implements Printable {
    public String display() { return "Course: " + name; }
}
public class Main {
    public static void main(String[] args) { System.out.println(new Course("Java 25").display()); }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_100",
      number = 100,
      category = "Strings & Pool",
      question = "How do Java Text Blocks (\"\"\" ... \"\"\") handle indentation and trailing whitespace?",
      answer = "Introduced in Java 15, text blocks automatically strip incidental common leading indentation based on the closing \"\"\" position and strip trailing spaces on each line unless escaped with \\s.",
      codeExample = "public class Main {\n    public static void main(String[] args) {\n        String json = \"\"\"\n                {\n                  \"app\": \"Pbrain\",\n                  \"lts\": 25\n                }\n                \"\"\";\n        System.out.println(json);\n    }\n}"
    ),
    JavaInterviewQuestion(
      id = "java_iq_101",
      number = 101,
      category = "Spring vs Spring Boot",
      question = "Explain @RestController vs @Controller and @Transactional.",
      answer = "@Controller resolves view templates, while @RestController combines @Controller + @ResponseBody to serialize return objects directly to JSON/HTTP bodies. @Transactional wraps service methods in a DB transaction, rolling back automatically on unchecked exceptions.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("@RestController -> JSON APIs | @Transactional -> atomic commit/rollback");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_102",
      number = 102,
      category = "Hibernate / JPA",
      question = "What are the four JPA Entity lifecycle states?",
      answer = "Transient (newly constructed, not yet saved), Persistent/Managed (attached to EntityManager with dirty tracking), Detached (Session closed, changes ignored until merge), and Removed (scheduled for DELETE on flush).",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("JPA Entity States: Transient -> Managed -> Detached / Removed");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_103",
      number = 103,
      category = "GC & JVM Memory",
      question = "How do Strong, Soft, Weak, and Phantom References differ?",
      answer = "Strong references prevent GC. SoftReferences are cleared only when heap memory runs low (memory-sensitive caches). WeakReferences are collected on the next GC cycle once no strong refs remain (WeakHashMap). PhantomReferences enqueue after finalization for native resource cleanup.",
      codeExample = """import java.lang.ref.WeakReference;
public class Main {
    public static void main(String[] args) {
        String s = new String("Cached");
        WeakReference<String> ref = new WeakReference<>(s);
        System.out.println("Alive now: " + ref.get());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_104",
      number = 104,
      category = "Java 25 LTS",
      question = "What are Module Import Declarations (JEP 511) in Java 25 LTS?",
      answer = "In Java 25, `import module java.base;` imports all public top-level classes from exported packages of a module in a single line—reducing multi-import boilerplate especially alongside Compact Source Files.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Java 25 JEP 511 introduces `import module java.base;` for cleaner imports.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_105",
      number = 105,
      category = "Java 27",
      question = "How should a student answer version questions about Java 17, 21, 25 LTS, and Java 27 in interviews?",
      answer = "State clearly: Java 8 & 11 modernized enterprise with Lambdas/Streams/HTTP Client; Java 17 LTS brought Records/Sealed classes/Text Blocks; Java 21 LTS introduced Virtual Threads & Pattern Matching switch; Java 25 LTS (Sept 2025) is the current Long-Term Support default adding Compact Source Files, Scoped Values, Flexible Constructor Bodies & JEP 491 unpinned virtual threads; Java 27 (Sept 2026) is the newest 6-month feature release.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("Default LTS: Java 25 | Latest Feature Release (Nov 2026): Java 27");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_106",
      number = 106,
      category = "Core Java",
      question = "How does Switch Expression (-> syntax with yield) differ from classic switch?",
      answer = "Modern switch expressions (Java 14+) use arrow labels `->` with no accidental fall-through, return a value directly, use `yield` inside multi-line blocks, and enforce exhaustiveness checking by the compiler.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        int day = 3;
        String type = switch (day) {
            case 6, 7 -> "Weekend";
            default -> { yield "Weekday #" + day; }
        };
        System.out.println(type);
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_107",
      number = 107,
      category = "Maven & Gradle",
      question = "What is the purpose of the Gradle Wrapper (gradlew) and Maven Wrapper (mvnw)?",
      answer = "They pin an exact build tool version inside the Git repository so CI servers and every developer build identically with zero pre-installed Maven/Gradle mismatches.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        System.out.println("gradle-wrapper.properties pins reproducible Gradle versions across teams.");
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_108",
      number = 108,
      category = "JUnit 5",
      question = "How do you test that a method throws an expected exception in JUnit 5?",
      answer = "Use Assertions.assertThrows(IllegalArgumentException.class, () -> service.validate(-1)) and inspect the returned exception message directly instead of old JUnit 4 `@Test(expected=...)`.",
      codeExample = """public class Main {
    public static void main(String[] args) {
        try { Integer.parseInt("abc"); }
        catch (NumberFormatException ex) { System.out.println("Caught expected: " + ex.getClass().getSimpleName()); }
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_109",
      number = 109,
      category = "File I/O & NIO",
      question = "Difference between BufferedReader and Scanner for competitive programming & large files?",
      answer = "Scanner parses regex delimiters and is relatively slow (~5–10x slower) on hundreds of thousands of lines. BufferedReader + StringTokenizer buffers 8KB blocks and avoids regex parsing, making I/O drastically faster.",
      codeExample = """import java.io.*;
public class Main {
    public static void main(String[] args) throws Exception {
        BufferedReader br = new BufferedReader(new StringReader("42\nJava"));
        System.out.println(br.readLine() + " " + br.readLine());
    }
}"""
    ),
    JavaInterviewQuestion(
      id = "java_iq_110",
      number = 110,
      category = "Security",
      question = "How do you compute cryptographic hashes (SHA-256) safely in standard Java?",
      answer = "Use java.security.MessageDigest.getInstance(\"SHA-256\") with HexFormat (Java 17+) to format digest bytes without external libraries.",
      codeExample = """import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
public class Main {
    public static void main(String[] args) throws Exception {
        byte[] digest = MessageDigest.getInstance("SHA-256")
            .digest("Pbrain".getBytes(StandardCharsets.UTF_8));
        System.out.println("SHA-256 len=" + HexFormat.of().formatHex(digest).length());
    }
}"""
    )
  )
}
