package com.example.data

import com.example.model.JavaEditionRow
import com.example.model.JavaHistoryInfo
import com.example.model.JavaIntroTopic
import com.example.model.JavaVersionRelease
import com.example.model.JavaVsJsRow

object JavaHistoryAndOverviewData {
  val info = JavaHistoryInfo(
    defaultTargetVersion = "Java 25 LTS (JDK 25)",
    latestFeatureVersion = "Java 27 (Sept 2026)",
    ltsExplanation = "Oracle and the OpenJDK community ship a new Java version every 6 months. LTS (Long-Term Support) releases—such as Java 8, 11, 17, 21, and Java 25 (current LTS)—receive years of security patches and production stability updates, making them the standard for companies and universities. Non-LTS feature releases—such as Java 22, 23, 24, 26, and Java 27 (latest release as of November 2026)—introduce cutting-edge JVM and language enhancements every six months and receive updates until the next six-month release.",
    introTopics = listOf(
      JavaIntroTopic(
        number = 1,
        id = "java_intro_01",
        title = "What is Java?",
        summary = "Java is a high-level, strongly typed, object-oriented, class-based programming language designed to have as few implementation dependencies as possible. It powers Android mobile apps, cloud microservices, banking backends, big data platforms, and desktop software.",
        keyPoints = listOf(
          "Combines clean C-like syntax with automatic memory management (Garbage Collection).",
          "Compiles to portable bytecode executed on the Java Virtual Machine (JVM).",
          "Built around classes, objects, interfaces, and strict compile-time type safety."
        )
      ),
      JavaIntroTopic(
        number = 2,
        id = "java_intro_02",
        title = "History of Java",
        summary = "Java began in 1991 at Sun Microsystems as part of the secret 'Green Project' led by engineers building software for interactive television, set-top boxes, and smart consumer electronics before pivoting to dominate the World Wide Web and enterprise servers.",
        keyPoints = listOf(
          "1991: Green Team formed at Sun Microsystems to solve embedded device portability.",
          "1995: Publicly unveiled at SunWorld with Netscape browser applet support.",
          "2010–present: Maintained by Oracle and the global OpenJDK community on a 6-month cadence."
        )
      ),
      JavaIntroTopic(
        number = 3,
        id = "java_intro_03",
        title = "Who developed Java?",
        summary = "Java was created by the Green Team at Sun Microsystems—led by James Gosling alongside Patrick Naughton and Mike Sheridan—who designed a small, reliable, hardware-independent language and virtual runtime.",
        keyPoints = listOf(
          "Principal architect and lead creator: James Gosling.",
          "Built under Sun Microsystems in California before Oracle acquired Sun in 2010.",
          "Now evolved openly through OpenJDK JEPs (JDK Enhancement Proposals)."
        )
      ),
      JavaIntroTopic(
        number = 4,
        id = "java_intro_04",
        title = "James Gosling",
        summary = "Canadian computer scientist James Gosling is widely honored as the 'Father of Java'. He authored the original Java compiler and virtual machine architecture in the early 1990s.",
        keyPoints = listOf(
          "Created the bytecode compiler and early JVM design to replace fragile C++ embedded builds.",
          "Awarded the IEEE John von Neumann Medal for Java's impact on modern computing.",
          "Focused on simplicity, network safety, and eliminating raw pointer memory corruption."
        )
      ),
      JavaIntroTopic(
        number = 5,
        id = "java_intro_05",
        title = "Sun Microsystems",
        summary = "Sun Microsystems was the pioneering Silicon Valley workstation and software company where Java was born in 1991 and championed with the famous slogan 'Write Once, Run Anywhere' (WORA).",
        keyPoints = listOf(
          "Funded the Green Project to build next-generation networked consumer systems.",
          "Released JDK 1.0 openly to attract web and enterprise developers globally.",
          "Acquired by Oracle Corporation in January 2010, continuing stewardship of Java SE and OpenJDK."
        )
      ),
      JavaIntroTopic(
        number = 6,
        id = "java_intro_06",
        title = "Java development started in 1991",
        summary = "In June 1991, the Green Team started designing a brand-new platform-independent language because C++ was too tied to specific processor architectures and manual memory pointers for reliable consumer appliances.",
        keyPoints = listOf(
          "Hardware diversity across TV chips forced the invention of a portable bytecode layer.",
          "Over 18 months in 1991–1992, the team built both the Star7 handheld prototype and language.",
          "Early goals prioritized network safety, small runtime footprint, and zero crashes."
        )
      ),
      JavaIntroTopic(
        number = 7,
        id = "java_intro_07",
        title = "Originally called Oak",
        summary = "James Gosling originally named the new programming language 'Oak' after the large oak tree standing right outside his office window at Sun Microsystems.",
        keyPoints = listOf(
          "Brief interim name 'Greentalk' (with .gt files) gave way to 'Oak'.",
          "Used to power the interactive Star7 remote prototype in 1992.",
          "Had to be renamed later when trademark searches found an existing 'Oak Technology' company."
        )
      ),
      JavaIntroTopic(
        number = 8,
        id = "java_intro_08",
        title = "Renamed Java in 1995",
        summary = "During brainstorming sessions around 1994–1995, the team searched for a lively, memorable name inspired by Java coffee beans from Indonesia—settling officially on 'Java', hence Java's iconic steaming coffee-cup logo.",
        keyPoints = listOf(
          "Selected from a shortlist that included Silk, DNA, Ruby, and Java.",
          "Notice that Java bytecode class files still start with the hex magic number 0xCAFEBABE!",
          "Symbolized speed, energy, and developer friendliness."
        )
      ),
      JavaIntroTopic(
        number = 9,
        id = "java_intro_09",
        title = "First public release in 1995",
        summary = "Sun Microsystems publicly announced Java on May 23, 1995, at the SunWorld conference, followed by JDK 1.0 in January 1996. Instant browser integration via Java Applets propelled Java into worldwide adoption.",
        keyPoints = listOf(
          "Announced in May 1995 alongside Netscape Navigator browser partnership.",
          "JDK 1.0 (Jan 1996) shipped core packages java.lang, java.util, java.io, java.net, and java.awt.",
          "Named one of TIME Magazine's Ten Best Products of 1995."
        )
      ),
      JavaIntroTopic(
        number = 10,
        id = "java_intro_10",
        title = "Why Java was developed",
        summary = "Java was created to eliminate the portability, security, and memory-safety headaches of early C/C++ programming across diverse CPUs while keeping a familiar curly-brace syntax.",
        keyPoints = listOf(
          "Write code once and run on Windows, Linux, macOS, ARM, and servers without recompiling.",
          "Eliminate dangling pointers and buffer overflows with automatic Garbage Collection.",
          "Provide built-in multithreading, networking, and runtime bytecode verification."
        )
      ),
      JavaIntroTopic(
        number = 11,
        id = "java_intro_11",
        title = "Evolution of Java",
        summary = "Java evolved from classic verbose OOP in JDK 1.0 into a modern, expressive, high-throughput language featuring generics (Java 5), lambdas & streams (Java 8), var & HTTP client (Java 11), records & sealed classes (Java 17), virtual threads (Java 21), and compact source files/flexible constructors (Java 25 LTS) up to Java 27 (Sept 2026).",
        keyPoints = listOf(
          "Maintains legendary backward compatibility so older libraries still run on modern JVMs.",
          "Shifted in 2017 to a predictable 6-month release train (March & September every year).",
          "Modern Java (17/21/25 LTS) removes boilerplate while delivering record startup and GC speed."
        )
      ),
      JavaIntroTopic(
        number = 12,
        id = "java_intro_12",
        title = "Java versions and release history",
        summary = "Java classifies releases into Long-Term Support (LTS) milestones—Java 8, 11, 17, 21, and Java 25 (current LTS)—and 6-month feature releases culminating in Java 27 (latest feature release as of November 2026).",
        keyPoints = listOf(
          "Java 25 (Sept 2025) is the current LTS default learning and enterprise standard.",
          "Java 27 (Sept 2026) is the newest feature release with Compact Object Headers on by default.",
          "LTS versions get multi-year security updates; non-LTS versions preview and deliver rapid upgrades."
        )
      ),
      JavaIntroTopic(
        number = 13,
        id = "java_intro_13",
        title = "Java SE, Java EE (Jakarta EE), and Java ME",
        summary = "Java spans three specialized platforms sharing the core language: Java SE for standard desktop/core APIs, Jakarta EE (formerly Java EE) for large enterprise web and distributed systems, and Java ME for tiny embedded IoT hardware.",
        keyPoints = listOf(
          "Java SE (Standard Edition): Core JDK language, Collections, Streams, Concurrency, File I/O, JDBC.",
          "Jakarta EE (formerly Java EE): Enterprise APIs—Servlets, JSP, JPA, REST (JAX-RS), CDI.",
          "Java ME (Micro Edition): Compact runtime tailored for constrained sensors, smart cards, and wearables."
        )
      ),
      JavaIntroTopic(
        number = 14,
        id = "java_intro_14",
        title = "JDK, JRE and JVM",
        summary = "JVM executes compiled bytecode; JRE bundles the JVM plus standard class libraries needed to run apps; JDK includes the full JRE/JVM plus developer tools like javac compiler, debugger, and javadoc.",
        keyPoints = listOf(
          "JVM (Java Virtual Machine): Abstract computing engine that executes .class bytecode.",
          "JRE (Java Runtime Environment): JVM + core rt libraries required to run Java programs.",
          "JDK (Java Development Kit): JRE + javac compiler + jshell + jdb + jar packager for building apps."
        )
      ),
      JavaIntroTopic(
        number = 15,
        id = "java_intro_15",
        title = "Java Bytecode",
        summary = "Java bytecode is a compact, platform-neutral intermediate instruction set stored inside .class files created by the javac compiler. Every operating system's JVM understands the exact same bytecode.",
        keyPoints = listOf(
          "Neither human source code nor raw x86/ARM machine code—it sits cleanly in between.",
          "Verified by the JVM Bytecode Verifier before execution to prevent illegal memory access.",
          "Inspectable using the 'javap -c Main' disassembler tool inside the JDK."
        )
      ),
      JavaIntroTopic(
        number = 16,
        id = "java_intro_16",
        title = "Java Compilation Process",
        summary = "Java uses a two-stage hybrid model: first, javac compiles your .java source file ahead of time into .class bytecode; second, the JVM loads, verifies, interprets, and JIT-compiles hot loops into fast native CPU instructions at runtime.",
        keyPoints = listOf(
          "Step 1 (Compile-Time): javac Main.java -> checks syntax & types -> emits Main.class.",
          "Step 2 (Class Loading): JVM ClassLoader loads .class bytecode and verifies safety.",
          "Step 3 (JIT Execution): HotSpot JIT compiles frequently executed methods straight to native code."
        )
      ),
      JavaIntroTopic(
        number = 17,
        id = "java_intro_17",
        title = "Java Virtual Machine Architecture",
        summary = "Inside the JVM, three cooperating subsystems manage execution: Class Loader Subsystem (Loading, Linking, Initialization), Runtime Data Areas (Method Area, Heap, JVM Stacks, PC Registers, Native Stacks), and the Execution Engine (Interpreter, JIT Compiler, Garbage Collector).",
        keyPoints = listOf(
          "Heap: Shared memory where all objects and arrays live and get Garbage Collected.",
          "Stack Frames: Thread-private call stack storing local primitive variables and object references.",
          "Execution Engine: Combines fast startup interpreter with optimizing JIT compiler + GC."
        )
      ),
      JavaIntroTopic(
        number = 18,
        id = "java_intro_18",
        title = "Platform Independence",
        summary = "Java delivers 'Write Once, Run Anywhere' (WORA): you compile Main.java into Main.class once on macOS or Windows, and that identical .class file runs unchanged on Linux servers, ARM containers, and Windows PCs.",
        keyPoints = listOf(
          "The JVM itself is platform-specific, hiding OS and CPU differences from your Java program.",
          "Java guarantees fixed sizes for int (32-bit), long (64-bit), and UTF-16 char across all OSes.",
          "Unlike C/C++, you do not recompile separate binaries for every OS."
        )
      ),
      JavaIntroTopic(
        number = 19,
        id = "java_intro_19",
        title = "Object-Oriented Programming",
        summary = "Nearly everything in Java is modeled with classes and objects built on four foundational OOP pillars: Encapsulation, Inheritance, Polymorphism, and Abstraction.",
        keyPoints = listOf(
          "Encapsulation protects object state behind private fields and public methods.",
          "Inheritance reuses behavior with 'extends' while Interfaces define clean contracts.",
          "Polymorphism allows one interface type to invoke specialized subclass behavior dynamically."
        )
      ),
      JavaIntroTopic(
        number = 20,
        id = "java_intro_20",
        title = "Features of Java",
        summary = "Java blends simplicity, pure OOP design, platform portability, enterprise security, exception handling, automatic GC, built-in multithreading, and JIT-boosted high performance.",
        keyPoints = listOf(
          "Simple & Familiar: No manual pointer arithmetic, no multiple class inheritance ambiguity.",
          "Robust & Secure: Strong compile-time checks, bounds-checked arrays, no raw pointers.",
          "Multithreaded & Scalable: Native threads, Executors, and Java 21/25 Virtual Threads."
        )
      ),
      JavaIntroTopic(
        number = 21,
        id = "java_intro_21",
        title = "Advantages and Disadvantages",
        summary = "Java shines in long-lived backend services, Android engineering, strict type safety, massive libraries, and concurrency—while trading slightly higher memory usage and startup verbosity compared with C.",
        keyPoints = listOf(
          "Pros: Cross-platform portability, automatic GC, rich Spring/Jakarta ecosystem, elite tooling.",
          "Cons: JVM uses more RAM than tiny C binaries; traditionally verbose (solved largely in Java 17–25).",
          "Verdict: Unmatched balance of productivity, maintainability, and server speed."
        )
      ),
      JavaIntroTopic(
        number = 22,
        id = "java_intro_22",
        title = "Applications of Java",
        summary = "Java runs silently behind banks, stock exchanges, e-commerce carts, Android phones, scientific big data pipelines, and cloud platforms globally.",
        keyPoints = listOf(
          "Backend Web APIs & Microservices: Spring Boot at Netflix, Amazon, LinkedIn, banking cores.",
          "Android Mobile Apps: Classic Android SDK and Kotlin/JVM interoperability.",
          "Big Data & Distributed Systems: Apache Kafka, Hadoop, Elasticsearch, Spark."
        )
      ),
      JavaIntroTopic(
        number = 23,
        id = "java_intro_23",
        title = "Java Career Opportunities",
        summary = "Java consistently ranks among the top most-hired languages globally for campus placements and experienced roles across fintech, SaaS backends, enterprise cloud, and mobile engineering.",
        keyPoints = listOf(
          "Roles: Java Backend Developer, Spring Boot Microservices Engineer, Android Engineer, SDET.",
          "Cloud & Enterprise demand: Financial institutions and enterprise SaaS run heavily on Java LTS.",
          "Interview focus: Core OOP, Collections internals (HashMap), Streams, Multithreading, SQL."
        )
      ),
      JavaIntroTopic(
        number = 24,
        id = "java_intro_24",
        title = "Difference between Java and JavaScript",
        summary = "Despite sharing four letters from 1995 marketing history, Java and JavaScript are completely different languages: Java is statically typed, compiled to JVM bytecode, and class-based, while JavaScript is dynamically typed, primarily runs in browsers/Node.js, and uses prototype-based objects.",
        keyPoints = listOf(
          "Typing: Java enforces strict compile-time types; JS checks types dynamically at runtime.",
          "Execution: Java runs compiled .class bytecode on JVM; JS runs interpreted/JIT inside V8/browsers.",
          "Analogy: 'Java is to JavaScript what car is to carpet.'"
        )
      ),
      JavaIntroTopic(
        number = 25,
        id = "java_intro_25",
        title = "Why students should learn Java",
        summary = "Learning Java gives students rock-solid mastery of OOP architecture, Data Structures & Algorithms, strong static typing, clean debugging habits, and immediate readiness for campus placements and real enterprise backends.",
        keyPoints = listOf(
          "Universities and tech interviews love Java's clear OOP and Collections API.",
          "Teaches strict discipline that transfers effortlessly to Kotlin, C#, TypeScript, and Go.",
          "Direct bridge to Android development, Spring Boot APIs, and competitive DSA."
        )
      )
    ),
    versionsTimeline = listOf(
      JavaVersionRelease(
        version = "Java 8 (LTS)",
        releaseDate = "March 2014",
        isLts = true,
        statusLabel = "Historic LTS • Widely Taught",
        highlights = listOf(
          "Introduced Lambda Expressions & Functional Interfaces",
          "Added the Stream API, Optional<T>, and java.time Date/Time API",
          "Added default & static methods inside interfaces"
        )
      ),
      JavaVersionRelease(
        version = "Java 11 (LTS)",
        releaseDate = "September 2018",
        isLts = true,
        statusLabel = "Enterprise LTS Baseline",
        highlights = listOf(
          "Standardized java.net.http.HttpClient & WebSocket support",
          "Popularized 'var' (from Java 10) for local variable type inference",
          "Run single-file programs directly with 'java Hello.java' & added String helpers"
        )
      ),
      JavaVersionRelease(
        version = "Java 17 (LTS)",
        releaseDate = "September 2021",
        isLts = true,
        statusLabel = "Core Modern LTS • Spring Boot 3 Baseline",
        highlights = listOf(
          "Finalized Sealed Classes & Interfaces (sealed / permits)",
          "Promoted Records (record) & Text Blocks (\"\"\" ... \"\"\") for clean data models",
          "Strong encapsulation of JDK internals & Switch Expressions"
        )
      ),
      JavaVersionRelease(
        version = "Java 21 (LTS)",
        releaseDate = "September 2023",
        isLts = true,
        statusLabel = "Cloud-Scale Concurrency LTS",
        highlights = listOf(
          "Introduced Virtual Threads (Project Loom) for massive lightweight concurrency",
          "Added Pattern Matching for switch and Record Patterns",
          "Introduced Sequenced Collections (getFirst(), getLast(), reversed())"
        )
      ),
      JavaVersionRelease(
        version = "Java 25 (Current LTS)",
        releaseDate = "September 16, 2025",
        isLts = true,
        statusLabel = "DEFAULT LEARNING TARGET • CURRENT LTS",
        highlights = listOf(
          "Compact Source Files & Instance Main Methods (JEP 512): simpler beginner 'void main()' programs",
          "Flexible Constructor Bodies (JEP 513): validate arguments before super(...)",
          "Module Import Declarations (JEP 511), Scoped Values (JEP 506), & Compact Object Headers (experimental/opt-in)"
        )
      ),
      JavaVersionRelease(
        version = "Java 27 (Latest Feature Release)",
        releaseDate = "September 15, 2026",
        isLts = false,
        statusLabel = "LATEST FEATURE RELEASE (AS OF NOV 2026)",
        highlights = listOf(
          "Non-LTS 6-month feature release delivering latest OpenJDK innovations",
          "Compact Object Headers (JEP 534) enabled by default to cut heap footprint",
          "G1 GC unified across platforms (JEP 523) & Post-Quantum Hybrid TLS 1.3 key exchange (JEP 527)"
        )
      )
    ),
    editions = listOf(
      JavaEditionRow("Java SE", "Standard Edition", "Core language, console tools, desktop & foundation for everything else", "java.lang, Collections, Streams, Concurrency, NIO, JDBC, HttpClient"),
      JavaEditionRow("Jakarta EE (Java EE)", "Enterprise Edition", "Large-scale distributed web applications, banks & cloud APIs", "Servlets, JSP, JPA, JAX-RS REST, CDI, Bean Validation"),
      JavaEditionRow("Java ME", "Micro Edition", "Embedded sensors, smart cards, gateways & tiny devices", "Connected Limited Device Config (CLDC), embedded profiles")
    ),
    jdkJreJvmBreakdown = listOf(
      "JVM (Java Virtual Machine)" to "The execution engine that loads, verifies, and runs .class bytecode on a specific OS/CPU. Implements Platform Independence.",
      "JRE (Java Runtime Environment)" to "JVM + standard runtime libraries (java.lang, java.util, etc.) required simply to RUN compiled Java programs.",
      "JDK (Java Development Kit)" to "Complete toolkit for DEVELOPERS: includes JRE + JVM + javac compiler + jshell + jar + javadoc + jdb debugger."
    ),
    jvmArchitectureSteps = listOf(
      "1. Write Source Code (.java)" to "Author strongly typed classes like Main.java using any IDE or Pbrain's editor.",
      "2. Compile via javac (.class Bytecode)" to "javac checks syntax and types, emitting portable platform-neutral .class bytecode.",
      "3. ClassLoader Subsystem" to "Loads Main.class and JDK classes dynamically: Loading -> Linking (Verify, Prepare, Resolve) -> Initialization.",
      "4. Runtime Data Areas" to "Manages Heap (objects & arrays), JVM Stacks (frames & local vars), Method Area (class metadata), PC Register, Native Stack.",
      "5. Execution Engine & GC" to "Interpreter starts execution fast; JIT Compiler optimizes hot methods to native CPU instructions while GC reclaims unused heap objects."
    ),
    javaVsJavascript = listOf(
      JavaVsJsRow("Type System", "Statically typed (checked at compile time)", "Dynamically typed (checked at runtime)"),
      JavaVsJsRow("Compilation", "Compiled to .class bytecode (javac -> JVM)", "Interpreted / JIT directly in browser or Node.js"),
      JavaVsJsRow("OOP Model", "Class-based inheritance & interfaces", "Prototype-based (ES6 'class' syntax sugar)"),
      JavaVsJsRow("Concurrency", "True multi-threading + Java 21/25 Virtual Threads", "Single-threaded Event Loop + Async Promises"),
      JavaVsJsRow("Primary Domains", "Enterprise backends, Android, Banking, Big Data", "Browser UIs (React/DOM), Node.js APIs"),
      JavaVsJsRow("File Extension", ".java -> .class / .jar", ".js / .mjs / .ts")
    ),
    features = listOf(
      "Simple & Clean" to "Predictable syntax without manual pointers, header files, or operator overloading confusion.",
      "Object-Oriented" to "Everything models cleanly via Classes, Objects, Encapsulation, Inheritance, Interfaces & Polymorphism.",
      "Platform Independent" to "Same compiled .class bytecode runs unchanged across Windows, Linux, and macOS.",
      "Automatic Memory Management" to "Garbage Collector automatically reclaims unreferenced objects on the Heap.",
      "Rich Standard API" to "Built-in Collections, Streams, Concurrency, Math, NIO Files, HTTP Client, and Date/Time.",
      "High Performance & Scalable" to "HotSpot JIT compiles critical loops to native code; Virtual Threads handle millions of concurrent tasks."
    ),
    advantages = listOf(
      "Write Once, Run Anywhere (WORA) across servers, desktops, cloud containers, and embedded devices.",
      "Strict static typing catches bugs early at compile time instead of failing unexpectedly in production.",
      "Unmatched ecosystem: Spring Boot, Hibernate, Kafka, Maven, Gradle, JUnit, and Android.",
      "Legendary backward compatibility protects multi-year enterprise investments."
    ),
    disadvantages = listOf(
      "Higher baseline RAM consumption than bare-metal C/C++ due to JVM heap and runtime metadata.",
      "Requires JVM installation (or bundled jlink runtime) on target machines.",
      "Traditional boilerplate in older versions (greatly reduced with Records, var, Switch Expressions, and Java 25 Compact Source Files)."
    ),
    applications = listOf(
      "Enterprise Cloud Backends" to "Spring Boot & Jakarta EE microservices powering banking, fintech, healthcare, and e-commerce",
      "Android Mobile Development" to "Native Android SDK APIs and high-scale mobile ecosystems",
      "Big Data & Messaging" to "Apache Kafka, Spark, Hadoop, Elasticsearch, and Flink distributed engines",
      "Desktop, Trading & Dev Tools" to "IntelliJ IDEA, Minecraft Java Edition, high-frequency low-latency engines"
    ),
    careerOpportunities = listOf(
      "Java Backend / Spring Boot Engineer" to "Design REST APIs, microservices, and SQL/NoSQL cloud architectures.",
      "Android Application Engineer" to "Build consumer mobile apps across smartphones, tablets, foldables, and TV.",
      "Full-Stack Java Developer" to "Combine Spring Boot APIs with modern TypeScript/React or Angular frontends.",
      "Cloud / Big Data Engineer" to "Build streaming Kafka pipelines and resilient distributed Java systems."
    ),
    whyStudentsLearn = listOf(
      "Top choice for university OOP, Data Structures & Algorithms, and campus placement coding rounds.",
      "Builds clean mental discipline for types, classes, interfaces, and modular architecture.",
      "Direct pathway into enterprise Spring Boot internships, Android engineering, and backend roles.",
      "Learning Java 25 LTS equips you with both classic fundamentals and cutting-edge modern syntax."
    ),
    jdkAndIdeSetup = listOf(
      "1. Install Java 25 LTS JDK" to "Download Eclipse Temurin JDK 25 LTS (adoptium.net) or Oracle JDK 25 via winget, brew install temurin@25, or apt.",
      "2. Verify Terminal Commands" to "Run 'java -version' and 'javac -version' -> Compile with: javac Main.java && java Main (or single-file 'java Main.java').",
      "3. Top Java IDEs & Pbrain" to "IntelliJ IDEA Community, VS Code (Extension Pack for Java), Eclipse, NetBeans, and Pbrain's built-in Live Java Compiler!"
    )
  )
}
