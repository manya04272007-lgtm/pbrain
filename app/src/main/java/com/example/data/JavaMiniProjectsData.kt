package com.example.data

import com.example.model.JavaMiniProject

object JavaMiniProjectsData {
  val projects: List<JavaMiniProject> = listOf(
    JavaMiniProject(
      id = "java_proj_01", number = 1, title = "Student Management System", difficulty = "Intermediate",
      projectDescription = "Manage student records, search by roll number, compute GPA/topper, and sort honor roll using Java OOP Records, ArrayList, and Streams.",
      requirements = listOf("Student record with roll, name, marks", "Topper finder & average GPA calculation", "Sorted merit list output"),
      sourceCode = """import java.util.*;

record Student(int roll, String name, double marks) {}

public class Main {
    public static void main(String[] args) {
        List<Student> list = new ArrayList<>(List.of(
            new Student(101, "Ananya", 89.5),
            new Student(102, "Kiran", 95.0),
            new Student(103, "Rohan", 82.0)
        ));
        list.sort(Comparator.comparingDouble(Student::marks).reversed());
        double avg = list.stream().mapToDouble(Student::marks).average().orElse(0);
        System.out.println("=== Student Merit List ===");
        list.forEach(s -> System.out.printf("#%d %s -> %.1f%n", s.roll(), s.name(), s.marks()));
        System.out.printf("Class Avg: %.2f | Topper: %s (%.1f)%n", avg, list.get(0).name(), list.get(0).marks());
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Model Student cleanly as an immutable Java record.", "Sort students descending via Comparator.comparingDouble().reversed().", "Compute class average with DoubleStream average()."),
      howToRun = "Press Run Project to compile and view merit list rankings.",
      expectedOutput = "=== Student Merit List ===\n#102 Kiran -> 95.0\n#101 Ananya -> 89.5\n#103 Rohan -> 82.0\nClass Avg: 88.83 | Topper: Kiran (95.0)"
    ),
    JavaMiniProject(
      id = "java_proj_02", number = 2, title = "Library Management System", difficulty = "Intermediate",
      projectDescription = "Track catalog books, issue/return availability flags, and search titles cleanly using OOP + HashMap.",
      requirements = listOf("Book class tracking ISBN, title, issued status", "Issue & return state validation", "Available catalog report"),
      sourceCode = """import java.util.*;

class Book {
    final String isbn, title;
    boolean issued = false;
    Book(String i, String t) { isbn = i; title = t; }
}

public class Main {
    public static void main(String[] args) {
        Map<String, Book> catalog = new LinkedHashMap<>();
        catalog.put("J25", new Book("J25", "Java 25 Complete"));
        catalog.put("DSA", new Book("DSA", "Algorithms in Java"));
        catalog.get("J25").issued = true;
        System.out.println("=== Library Catalog ===");
        catalog.values().forEach(b -> System.out.println(b.isbn + " | " + b.title + " -> " + (b.issued ? "ISSUED" : "AVAILABLE")));
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Index Book instances by ISBN inside LinkedHashMap.", "Toggle issued flag on borrow/return.", "Print real-time inventory availability."),
      howToRun = "Run directly in Judge0 Java Compiler.",
      expectedOutput = "=== Library Catalog ===\nJ25 | Java 25 Complete -> ISSUED\nDSA | Algorithms in Java -> AVAILABLE"
    ),
    JavaMiniProject(
      id = "java_proj_03", number = 3, title = "Banking Management System", difficulty = "Intermediate",
      projectDescription = "Encapsulated multi-account bank ledger with deposit, guarded transfer, custom insufficient-funds exception, and statement history.",
      requirements = listOf("Encapsulated BankAccount with private balance", "Atomic transfer with InsufficientFundsException", "Transaction audit log"),
      sourceCode = """import java.util.*;

class InsufficientFundsException extends Exception {
    InsufficientFundsException(String m) { super(m); }
}

class BankAccount {
    final String owner;
    private double balance;
    final List<String> history = new ArrayList<>();
    BankAccount(String o, double b) { owner = o; balance = b; }
    void deposit(double amt) { balance += amt; history.add("+" + amt); }
    void withdraw(double amt) throws InsufficientFundsException {
        if (amt > balance) throw new InsufficientFundsException("Low balance for " + owner);
        balance -= amt; history.add("-" + amt);
    }
    double getBalance() { return balance; }
}

public class Main {
    public static void main(String[] args) {
        BankAccount acc = new BankAccount("Manya", 5000);
        try {
            acc.deposit(1500); acc.withdraw(2000);
            System.out.println(acc.owner + " Balance: " + acc.getBalance() + " | Tx: " + acc.history);
        } catch (InsufficientFundsException e) { System.out.println(e.getMessage()); }
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Protect balance behind private field and validated methods.", "Throw checked InsufficientFundsException on overdraft.", "Log each movement inside ArrayList history."),
      howToRun = "Click Launch in Compiler and press Run Code.",
      expectedOutput = "Manya Balance: 4500.0 | Tx: [+1500.0, -2000.0]"
    ),
    JavaMiniProject(
      id = "java_proj_04", number = 4, title = "Employee Management System", difficulty = "Intermediate",
      projectDescription = "Polymorphic payroll processor calculating monthly net salaries across FullTime and Contract employees.",
      requirements = listOf("Abstract Employee base class", "Polymorphic computePay() overrides", "Total payroll aggregation"),
      sourceCode = """import java.util.*;

abstract class Employee {
    final String name;
    Employee(String n) { name = n; }
    abstract double computePay();
}
class FullTime extends Employee {
    final double monthly;
    FullTime(String n, double m) { super(n); monthly = m; }
    @Override double computePay() { return monthly * 0.9; }
}
class Contractor extends Employee {
    final double rate; final int hours;
    Contractor(String n, double r, int h) { super(n); rate = r; hours = h; }
    @Override double computePay() { return rate * hours; }
}

public class Main {
    public static void main(String[] args) {
        List<Employee> staff = List.of(new FullTime("Riya", 80000), new Contractor("Arjun", 1000, 40));
        double total = 0;
        for (Employee e : staff) { System.out.printf("%s Net Pay: %.2f%n", e.name, e.computePay()); total += e.computePay(); }
        System.out.printf("Total Payroll: %.2f%n", total);
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Define abstract Employee contract computePay().", "Specialize FullTime (10% tax deduction) and Contractor.", "Sum monthly payroll polymorphically."),
      howToRun = "Run without stdin.",
      expectedOutput = "Riya Net Pay: 72000.00\nArjun Net Pay: 40000.00\nTotal Payroll: 112000.00"
    ),
    JavaMiniProject(
      id = "java_proj_05", number = 5, title = "Console Quiz Application", difficulty = "Beginner",
      projectDescription = "Interactive MCQ Quiz engine accepting answers via Scanner and grading score + percentage.",
      requirements = listOf("Question record with prompt and answer key", "Scanner user answer parsing", "Final score summary"),
      sourceCode = """import java.util.*;

record QuizItem(String prompt, String answer) {}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        List<QuizItem> bank = List.of(
            new QuizItem("1) Current Java LTS version? (21/25)", "25"),
            new QuizItem("2) Keyword defining immutable carrier? (record/var)", "record"),
            new QuizItem("3) Interface for Map key sorting? (TreeMap/HashMap)", "TreeMap")
        );
        int score = 0;
        for (QuizItem q : bank) {
            String ans = sc.hasNext() ? sc.next() : "";
            if (ans.equalsIgnoreCase(q.answer())) score++;
        }
        System.out.println("Quiz Score: " + score + "/" + bank.size());
        sc.close();
    }
}""",
      sampleStdin = "25 record TreeMap",
      stepByStepExplanation = listOf("Represent each question cleanly via QuizItem record.", "Read interactive tokens safely via sc.hasNext().", "Print cumulative score out of bank.size()."),
      howToRun = "Uses sample stdin '25 record TreeMap'.",
      expectedOutput = "Quiz Score: 3/3"
    ),
    JavaMiniProject(
      id = "java_proj_06", number = 6, title = "Contact Management System", difficulty = "Intermediate",
      projectDescription = "Searchable phonebook backed by TreeMap with prefix lookup and duplicate protection.",
      requirements = listOf("Sorted TreeMap contact directory", "Case-insensitive keyword search", "Add & print directory cleanly"),
      sourceCode = """import java.util.*;

public class Main {
    public static void main(String[] args) {
        NavigableMap<String, String> contacts = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        contacts.put("Aarav", "+91-9876543210");
        contacts.put("Divya", "+91-9123456789");
        contacts.put("Kiran", "+91-9988776655");
        System.out.println("=== Sorted Contacts ===");
        contacts.forEach((k, v) -> System.out.println(k + " : " + v));
        System.out.println("Search 'divya' -> " + contacts.get("divya"));
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Use TreeMap with String.CASE_INSENSITIVE_ORDER.", "Store and list contacts alphabetically.", "Perform O(log N) lookup ignoring case."),
      howToRun = "Run directly in Java Compiler.",
      expectedOutput = "=== Sorted Contacts ===\nAarav : +91-9876543210\nDivya : +91-9123456789\nKiran : +91-9988776655\nSearch 'divya' -> +91-9123456789"
    ),
    JavaMiniProject(
      id = "java_proj_07", number = 7, title = "ATM & Calculator Console System", difficulty = "Beginner",
      projectDescription = "Interactive PIN-verified ATM simulator supporting balance inquiry, deposit, withdrawal, and mini-calculator mode from stdin.",
      requirements = listOf("PIN check guard", "Menu dispatch using modern switch", "Updated balance confirmation"),
      sourceCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int pin = sc.nextInt();
        if (pin != 1234) { System.out.println("Invalid PIN"); sc.close(); return; }
        double balance = 8000;
        int op = sc.nextInt(); double amt = sc.nextDouble();
        switch (op) {
            case 1 -> balance += amt;
            case 2 -> { if (amt <= balance) balance -= amt; else System.out.println("Insufficient Funds"); }
            default -> System.out.println("Inquiry Only");
        }
        System.out.printf("ATM Final Balance: %.2f%n", balance);
        sc.close();
    }
}""",
      sampleStdin = "1234 2 2500",
      stepByStepExplanation = listOf("Authenticate user PIN before processing operations.", "Dispatch option 1 (Deposit) or 2 (Withdraw) with switch.", "Print formatted closing balance."),
      howToRun = "Passes PIN=1234, op=2 (Withdraw), amount=2500 via stdin.",
      expectedOutput = "ATM Final Balance: 5500.00"
    ),
    JavaMiniProject(
      id = "java_proj_08", number = 8, title = "Inventory Management System", difficulty = "Intermediate",
      projectDescription = "Track warehouse SKUs, stock levels, low-stock alerts, and total inventory valuation with Streams.",
      requirements = listOf("Item class with SKU, quantity, unit price", "Low-stock threshold alert (< 5)", "Stream valuation computation"),
      sourceCode = """import java.util.*;

record Sku(String id, String name, int qty, double price) {
    double value() { return qty * price; }
}

public class Main {
    public static void main(String[] args) {
        List<Sku> stock = List.of(
            new Sku("K1", "Keyboard", 12, 1500),
            new Sku("M2", "Monitor", 3, 12000),
            new Sku("C3", "USB-C Hub", 2, 900)
        );
        System.out.println("Low Stock Alerts (<5):");
        stock.stream().filter(s -> s.qty() < 5).forEach(s -> System.out.println(" - " + s.name() + " (" + s.qty() + " left)"));
        double totalVal = stock.stream().mapToDouble(Sku::value).sum();
        System.out.printf("Total Inventory Value: %.2f%n", totalVal);
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Model SKU item using Java record with computed value().", "Filter low stock alerts below threshold 5.", "Aggregate total valuation with mapToDouble().sum()."),
      howToRun = "Run directly in Java Compiler.",
      expectedOutput = "Low Stock Alerts (<5):\n - Monitor (3 left)\n - USB-C Hub (2 left)\nTotal Inventory Value: 55800.00"
    ),
    JavaMiniProject(
      id = "java_proj_09", number = 9, title = "Hospital Management System", difficulty = "Advanced",
      projectDescription = "Triage emergency patients dynamically using a Max-PriorityQueue sorted by severity urgency.",
      requirements = listOf("Patient record with severity score & arrival order", "Max-heap triage Comparator", "Ordered discharge queue"),
      sourceCode = """import java.util.*;

record Patient(String name, int severity, int arrival) {}

public class Main {
    public static void main(String[] args) {
        PriorityQueue<Patient> er = new PriorityQueue<>(
            Comparator.comparingInt(Patient::severity).reversed().thenComparingInt(Patient::arrival)
        );
        er.offer(new Patient("Amit (Sprain)", 3, 1));
        er.offer(new Patient("Neha (Critical)", 10, 2));
        er.offer(new Patient("Raju (Fever)", 6, 3));
        System.out.println("=== ER Triage Treatment Order ===");
        while (!er.isEmpty()) { Patient p = er.poll(); System.out.println("Treating [Sev " + p.severity() + "]: " + p.name()); }
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Combine severity descending with FIFO arrival tie-breaker.", "Poll patients sequentially from PriorityQueue.", "Print exact treatment sequence."),
      howToRun = "Run directly without stdin.",
      expectedOutput = "=== ER Triage Treatment Order ===\nTreating [Sev 10]: Neha (Critical)\nTreating [Sev 6]: Raju (Fever)\nTreating [Sev 3]: Amit (Sprain)"
    ),
    JavaMiniProject(
      id = "java_proj_10", number = 10, title = "Railway Reservation Demo", difficulty = "Advanced",
      projectDescription = "Seat booking engine handling confirmed berths, RAC/Waitlist queue promotion on cancellation, and passenger manifest.",
      requirements = listOf("Confirmed list vs FIFO Waiting Queue", "Cancel ticket auto-promotes next Waitlist passenger", "Live reservation chart"),
      sourceCode = """import java.util.*;

public class Main {
    public static void main(String[] args) {
        int maxSeats = 2;
        List<String> confirmed = new ArrayList<>();
        Queue<String> waitlist = new ArrayDeque<>();
        for (String p : List.of("Asha", "Vikram", "Suresh")) {
            if (confirmed.size() < maxSeats) confirmed.add(p); else waitlist.offer(p);
        }
        System.out.println("Initial Confirmed=" + confirmed + ", Waitlist=" + waitlist);
        confirmed.remove("Asha");
        if (!waitlist.isEmpty()) confirmed.add(waitlist.poll());
        System.out.println("After Cancellation -> Confirmed=" + confirmed + ", Waitlist=" + waitlist);
    }
}""",
      sampleStdin = "",
      stepByStepExplanation = listOf("Allocate limited confirmed berths first, overflow into FIFO ArrayDeque.", "On cancellation, promote head of waitlist cleanly.", "Display updated coach chart."),
      howToRun = "Click Launch & Run.",
      expectedOutput = "Initial Confirmed=[Asha, Vikram], Waitlist=[Suresh]\nAfter Cancellation -> Confirmed=[Vikram, Suresh], Waitlist=[]"
    )
  )
}
