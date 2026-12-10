package com.example.data

import com.example.model.JavaFrameworkCategory
import com.example.model.JavaFrameworkInfo

object JavaFrameworksData {
  val frameworks: List<JavaFrameworkInfo> = listOf(
    JavaFrameworkInfo(
      id = "fw_jdbc",
      number = 1,
      name = "JDBC (Java Database Connectivity)",
      category = JavaFrameworkCategory.DATA_WEB,
      summary = "Standard JDK API (java.sql) for executing parameterized SQL queries and transactions against PostgreSQL, MySQL, Oracle, or SQLite.",
      whatItDoes = "Defines uniform Connection, PreparedStatement, and ResultSet interfaces while database vendors supply driver JARs.",
      coreVsExternalNote = "Core JDK API (java.sql module) — requires an external vendor JDBC driver JAR (e.g., postgresql / sqlite-jdbc) at runtime.",
      whenToUse = listOf("Direct lightweight SQL queries", "Batch ETL ingestion scripts", "Understanding the engine underneath JPA/Spring"),
      codeExample = """try (Connection conn = DriverManager.getConnection(url, user, pass);
     PreparedStatement ps = conn.prepareStatement("SELECT name FROM users WHERE id = ?")) {
    ps.setInt(1, 101);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) System.out.println(rs.getString("name"));
    }
}""",
      runnableInCompilerNote = "Snippet shows external database connection usage; core java.sql types are demonstrated in Lesson #83 & Program #99."
    ),
    JavaFrameworkInfo(
      id = "fw_servlet",
      number = 2,
      name = "Jakarta Servlet",
      category = JavaFrameworkCategory.DATA_WEB,
      summary = "Server-side HTTP request/response specification handling GET/POST requests inside web containers like Apache Tomcat or Jetty.",
      whatItDoes = "Routes incoming HttpServletRequest traffic cleanly through lifecycle hooks (init -> service/doGet/doPost -> destroy) into HttpServletResponse.",
      coreVsExternalNote = "External Specification / Container API (jakarta.servlet-api) — NOT part of core Java SE; runs inside Tomcat/Jetty or Spring Boot embedded Tomcat.",
      whenToUse = listOf("Building custom HTTP filters & auth middleware", "Understanding how Spring MVC DispatcherServlet works"),
      codeExample = """@WebServlet("/hello")
public class HelloServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("text/plain");
        resp.getWriter().println("Hello from Java Servlet!");
    }
}""",
      runnableInCompilerNote = "Requires Jakarta Servlet container (Tomcat/Jetty) dependency."
    ),
    JavaFrameworkInfo(
      id = "fw_jsp",
      number = 3,
      name = "JSP (Jakarta Server Pages)",
      category = JavaFrameworkCategory.DATA_WEB,
      summary = "Classic server-side HTML templating technology that compiles dynamic HTML pages directly into Java Servlets.",
      whatItDoes = "Lets developers render dynamic server data inside HTML views on Tomcat/Jakarta EE containers (in modern projects, often succeeded by Thymeleaf or REST + React/Android).",
      coreVsExternalNote = "External Web View Technology (Jakarta EE Web Profile) — compiled into Servlets by servlet containers, NOT built into core Java SE.",
      whenToUse = listOf("Maintaining enterprise intranet portals", "Legacy Jakarta EE MVC views"),
      codeExample = """<%@ page contentType="text/html;charset=UTF-8" %>
<html>
  <body>
    <h2>Welcome, ${'$'}{userName}!</h2>
  </body>
</html>""",
      runnableInCompilerNote = "Template markup compiled inside Servlet/JSP containers like Apache Tomcat."
    ),
    JavaFrameworkInfo(
      id = "fw_spring",
      number = 4,
      name = "Spring Framework",
      category = JavaFrameworkCategory.SPRING_ECOSYSTEM,
      summary = "Industry-standard enterprise application framework centered on Inversion of Control (IoC) and Dependency Injection (DI).",
      whatItDoes = "Manages object wiring (@Service, @Repository, constructor injection), Aspect-Oriented Programming (@Transactional), and declarative Spring MVC web routing cleanly.",
      coreVsExternalNote = "External Open-Source Framework (org.springframework) — completely separate from Oracle/OpenJDK core Java SE.",
      whenToUse = listOf("Scalable modular business backends", "Cleanly testable services via Constructor Dependency Injection"),
      codeExample = """@Service
public class GreetingService {
    public String welcome(String user) {
        return "Hello from Spring, " + user;
    }
}""",
      runnableInCompilerNote = "Requires Spring Core/Context dependencies via Maven or Gradle."
    ),
    JavaFrameworkInfo(
      id = "fw_spring_boot",
      number = 5,
      name = "Spring Boot",
      category = JavaFrameworkCategory.SPRING_ECOSYSTEM,
      summary = "Opinionated convention-over-configuration toolkit that launches production-ready Java 25 REST APIs & microservices in seconds.",
      whatItDoes = "Eliminates XML configuration via starter dependencies, auto-configuration, embedded Tomcat/Netty servers, Actuator metrics, and Java 21/25 Virtual Thread support.",
      coreVsExternalNote = "External Rapid-App Framework built atop Spring Framework — NOT included inside core Java SE JDK.",
      whenToUse = listOf("REST APIs & Microservices", "Production cloud backends with HikariCP, Security, & JPA"),
      codeExample = """@SpringBootApplication
@RestController
public class ApiApp {
    public static void main(String[] args) {
        SpringApplication.run(ApiApp.class, args);
    }

    @GetMapping("/api/status")
    public Map<String, String> status() {
        return Map.of("engine", "Pbrain Java 25");
    }
}""",
      runnableInCompilerNote = "Create projects cleanly at start.spring.io with Maven/Gradle."
    ),
    JavaFrameworkInfo(
      id = "fw_hibernate",
      number = 6,
      name = "Hibernate ORM (JPA)",
      category = JavaFrameworkCategory.DATA_WEB,
      summary = "Object-Relational Mapping framework implementing Jakarta Persistence (JPA) to map Java classes cleanly to SQL database tables.",
      whatItDoes = "Translates @Entity classes into SQL tables, handles lazy/eager relationships, dirty checking, first-level caching, and HQL/JPQL queries automatically.",
      coreVsExternalNote = "External ORM Library (org.hibernate.orm) implementing the Jakarta Persistence API — sits above core JDK JDBC.",
      whenToUse = listOf("Domain-driven CRUD microservices", "Spring Data JPA repositories without repetitive SQL boilerplate"),
      codeExample = """@Entity
public class StudentEntity {
    @Id @GeneratedValue
    private Long id;
    private String name;
    private int score;
}""",
      runnableInCompilerNote = "Configured via Maven/Gradle alongside spring-boot-starter-data-jpa & DB driver."
    ),
    JavaFrameworkInfo(
      id = "fw_jakarta_ee",
      number = 7,
      name = "Jakarta EE (formerly Java EE)",
      category = JavaFrameworkCategory.SPRING_ECOSYSTEM,
      summary = "Open vendor-neutral Eclipse Foundation specification suite defining standard enterprise APIs for REST, Persistence, Security, and Messaging.",
      whatItDoes = "Standardizes specs like JAX-RS (REST APIs), JPA (ORM), CDI (Dependency Injection), and Bean Validation running across servers such as Quarkus, WildFly, Payara, and Open Liberty.",
      coreVsExternalNote = "External Enterprise Specification (jakarta.* packages) — builds on top of core Java SE.",
      whenToUse = listOf("Banking/Telecom portable servers", "Quarkus & Open Liberty cloud-native Jakarta microservices"),
      codeExample = """@Path("/courses")
public class CourseResource {
    @GET @Produces(MediaType.APPLICATION_JSON)
    public List<String> list() {
        return List.of("Java 25 LTS", "Jakarta EE");
    }
}""",
      runnableInCompilerNote = "Runs inside Jakarta EE or Quarkus runtimes."
    ),
    JavaFrameworkInfo(
      id = "fw_android",
      number = 8,
      name = "Android Development with Java",
      category = JavaFrameworkCategory.UI_MOBILE,
      summary = "Android SDK framework enabling native mobile apps across smartphones, tablets, wearables, and TV using Java (and Kotlin/JVM interop).",
      whatItDoes = "Provides Activity/Fragment lifecycles, RecyclerView/Material UI components, SQLite/Room persistence, Sensors, Networking, and Google Play delivery.",
      coreVsExternalNote = "External Mobile Platform SDK (Google Android SDK + Jetpack) — shares core Java language syntax & java.util collections while using Android ART runtime instead of desktop JVM.",
      whenToUse = listOf("Maintaining large classic Android apps", "Android SDK hardware/binder libraries"),
      codeExample = """public class WelcomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Toast.makeText(this, "Welcome to Pbrain!", Toast.LENGTH_SHORT).show();
    }
}""",
      runnableInCompilerNote = "Compiled with Android Gradle Plugin inside Android Studio (requires Android SDK)."
    ),
    JavaFrameworkInfo(
      id = "fw_javafx",
      number = 9,
      name = "JavaFX (Modern Desktop UI)",
      category = JavaFrameworkCategory.UI_MOBILE,
      summary = "Hardware-accelerated modern GUI toolkit for building cross-platform Windows, macOS, and Linux desktop applications in Java.",
      whatItDoes = "Provides Stage/Scene graph rendering, CSS styling, FXML declarative layouts, charts, and observable property data binding.",
      coreVsExternalNote = "External Open-Source GUI Module (OpenJFX — decoupled from JDK since Java 11) — add via org.openjfx dependencies.",
      whenToUse = listOf("Engineering desktop tools, POS terminals, university desktop projects"),
      codeExample = """public class DesktopApp extends Application {
    @Override
    public void start(Stage stage) {
        stage.setScene(new Scene(new Label("Hello JavaFX!"), 320, 180));
        stage.show();
    }
}""",
      runnableInCompilerNote = "Add OpenJFX dependency in Maven/Gradle (desktop GUI window required)."
    ),
    JavaFrameworkInfo(
      id = "fw_maven",
      number = 10,
      name = "Apache Maven",
      category = JavaFrameworkCategory.BUILD_TESTING,
      summary = "Declarative XML build automation and dependency manager standardizing project layouts and Maven Central library resolution.",
      whatItDoes = "Downloads transitive JAR dependencies cleanly from pom.xml coordinates and executes standardized lifecycle phases (compile -> test -> package -> verify).",
      coreVsExternalNote = "External CLI Build Tool (not built into core JDK) — relies on your installed JDK javac/java.",
      whenToUse = listOf("Standard enterprise Spring Boot & Jakarta services", "Strict repeatable build lifecycles"),
      codeExample = """<!-- pom.xml dependency example -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.11.0</version>
    <scope>test</scope>
</dependency>""",
      runnableInCompilerNote = "Run locally via 'mvn test' or 'mvn clean package'."
    ),
    JavaFrameworkInfo(
      id = "fw_gradle",
      number = 11,
      name = "Gradle Build Tool",
      category = JavaFrameworkCategory.BUILD_TESTING,
      summary = "High-performance programmable Kotlin/Groovy DSL build system powering Android apps (including Pbrain!) and modern Spring microservices.",
      whatItDoes = "Accelerates builds via incremental compilation, parallel task execution, build caching, and Version Catalogs (libs.versions.toml).",
      coreVsExternalNote = "External Build Automation System — wraps JDK/Android toolchains externally.",
      whenToUse = listOf("All Android / Jetpack Compose projects", "Large multi-module Java repositories needing fast cached builds"),
      codeExample = """// build.gradle.kts
plugins {
    java
}
dependencies {
    testImplementation("org.junit.jupiter:junit-jupiter:5.11.0")
}""",
      runnableInCompilerNote = "Run locally via 'gradle test' or Wrapper."
    ),
    JavaFrameworkInfo(
      id = "fw_junit",
      number = 12,
      name = "JUnit 5 (Jupiter Testing Framework)",
      category = JavaFrameworkCategory.BUILD_TESTING,
      summary = "Java's universal automated unit & integration testing framework ensuring bug-free refactoring and CI/CD confidence.",
      whatItDoes = "Executes @Test methods, @ParameterizedTest data matrices, @BeforeEach setup hooks, and rich assertions like assertEquals, assertThrows, and assertAll.",
      coreVsExternalNote = "External Test Library (org.junit.jupiter) — NOT part of core java.lang JDK; added as testImplementation dependency.",
      whenToUse = listOf("Every professional Java project from day 1", "Automated GitHub Actions CI pipelines"),
      codeExample = """import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MathTest {
    @Test
    void factorialCheck() {
        assertEquals(120, 5 * 4 * 3 * 2 * 1);
    }
}""",
      runnableInCompilerNote = "Executed automatically by 'mvn test' or 'gradle test'."
    )
  )
}
