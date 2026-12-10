package com.example.data

import com.example.model.CMiniProject

object CMiniProjectsData {

  val projects: List<CMiniProject> = listOf(
    CMiniProject(
      id = "c_proj_01",
      number = 1,
      title = "Student Management System",
      difficulty = "Beginner - Intermediate",
      projectDescription = "Stores student records (roll number, name, marks), prints a formatted report card table, and finds the class topper using structs.",
      requirements = listOf(
        "Define a Student struct with roll, name, and marks.",
        "Read N student records from standard input.",
        "Compute average marks and display the highest-scoring student."
      ),
      sourceCode = """#include <stdio.h>

struct Student {
    int roll;
    char name[40];
    float marks;
};

int main(void) {
    int n, topIdx = 0;
    float sum = 0.0f;
    if (scanf("%d", &n) != 1 || n <= 0 || n > 50) return 0;

    struct Student list[50];
    for (int i = 0; i < n; i++) {
        scanf("%d %39s %f", &list[i].roll, list[i].name, &list[i].marks);
        sum += list[i].marks;
        if (list[i].marks > list[topIdx].marks) topIdx = i;
    }

    printf("=== Student Records ===\n");
    for (int i = 0; i < n; i++) {
        printf("Roll: %d | Name: %-10s | Marks: %.2f\n",
               list[i].roll, list[i].name, list[i].marks);
    }
    printf("Class Average: %.2f\n", sum / n);
    printf("Topper: %s (%.2f)\n", list[topIdx].name, list[topIdx].marks);
    return 0;
}""",
      sampleStdin = "3\n101 Asha 88.5\n102 Kiran 94.0\n103 Meera 81.5",
      stepByStepExplanation = listOf(
        "Group student roll, name, and marks inside struct Student.",
        "Read N records safely with scanf(\"%d %39s %f\", ...).",
        "Track running sum and maximum marks index inside a single loop.",
        "Print a clean table, class average, and topper summary."
      ),
      howToRun = "Enter student count N followed by N lines of (roll name marks) in stdin, then tap Run Project.",
      expectedOutput = "=== Student Records ===\nRoll: 101 | Name: Asha       | Marks: 88.50\nRoll: 102 | Name: Kiran      | Marks: 94.00\nRoll: 103 | Name: Meera      | Marks: 81.50\nClass Average: 88.00\nTopper: Kiran (94.00)"
    ),
    CMiniProject(
      id = "c_proj_02",
      number = 2,
      title = "Library Management System",
      difficulty = "Intermediate",
      projectDescription = "Manages book inventory with issue/return actions by book ID and prints live catalog availability.",
      requirements = listOf(
        "Maintain array of Book structs (id, title, issued flag).",
        "Search a book by ID using a helper function.",
        "Process issue and return commands and display updated status."
      ),
      sourceCode = """#include <stdio.h>

struct Book {
    int id;
    char title[40];
    int issued;
};

int findBook(struct Book books[], int count, int id) {
    for (int i = 0; i < count; i++) {
        if (books[i].id == id) return i;
    }
    return -1;
}

int main(void) {
    struct Book catalog[3] = {
        {101, "C_Programming", 0},
        {102, "Data_Structures", 0},
        {103, "Operating_Systems", 1}
    };
    int issueId, returnId;
    if (scanf("%d %d", &issueId, &returnId) != 2) return 0;

    int idx1 = findBook(catalog, 3, issueId);
    if (idx1 != -1 && catalog[idx1].issued == 0) {
        catalog[idx1].issued = 1;
        printf("Issued: %s\n", catalog[idx1].title);
    }
    int idx2 = findBook(catalog, 3, returnId);
    if (idx2 != -1 && catalog[idx2].issued == 1) {
        catalog[idx2].issued = 0;
        printf("Returned: %s\n", catalog[idx2].title);
    }

    printf("=== Library Catalog ===\n");
    for (int i = 0; i < 3; i++) {
        printf("[%d] %-18s : %s\n", catalog[i].id, catalog[i].title,
               catalog[i].issued ? "Issued" : "Available");
    }
    return 0;
}""",
      sampleStdin = "101 103",
      stepByStepExplanation = listOf(
        "Initialize a catalog array of 3 Book structs.",
        "Use findBook() linear search helper to locate book IDs.",
        "Toggle issued flags for requested issue and return IDs.",
        "Print updated status for every book in the catalog."
      ),
      howToRun = "Provide two book IDs in stdin: <issueId> <returnId>.",
      expectedOutput = "Issued: C_Programming\nReturned: Operating_Systems\n=== Library Catalog ===\n[101] C_Programming      : Issued\n[102] Data_Structures    : Available\n[103] Operating_Systems  : Available"
    ),
    CMiniProject(
      id = "c_proj_03",
      number = 3,
      title = "Banking Management System",
      difficulty = "Intermediate",
      projectDescription = "Simulates bank account deposits, withdrawals with insufficient-balance protection, and balance inquiry using pointers.",
      requirements = listOf(
        "Use Account struct passed via pointer to update balance directly.",
        "Validate positive amounts and prevent overdraft.",
        "Display final account statement."
      ),
      sourceCode = """#include <stdio.h>

struct Account {
    int accNo;
    char holder[30];
    double balance;
};

void deposit(struct Account *acc, double amount) {
    if (amount > 0) {
        acc->balance += amount;
        printf("Deposited %.2f | Balance: %.2f\n", amount, acc->balance);
    }
}

void withdraw(struct Account *acc, double amount) {
    if (amount > acc->balance) {
        printf("Withdrawal failed: Insufficient funds!\n");
    } else if (amount > 0) {
        acc->balance -= amount;
        printf("Withdrawn %.2f | Balance: %.2f\n", amount, acc->balance);
    }
}

int main(void) {
    struct Account user = {5001, "Ananya", 2500.0};
    double dep, wd1, wd2;
    if (scanf("%lf %lf %lf", &dep, &wd1, &wd2) != 3) return 0;

    printf("Account %d (%s) Opening: %.2f\n", user.accNo, user.holder, user.balance);
    deposit(&user, dep);
    withdraw(&user, wd1);
    withdraw(&user, wd2);
    printf("Closing Balance: %.2f\n", user.balance);
    return 0;
}""",
      sampleStdin = "1000 1200 5000",
      stepByStepExplanation = listOf(
        "Pass struct Account* pointers to deposit() and withdraw().",
        "Mutate acc->balance in place using the arrow operator (->).",
        "Reject withdrawals exceeding current balance cleanly.",
        "Print opening, transaction log, and closing balance."
      ),
      howToRun = "Provide 3 amounts in stdin: <deposit> <validWithdraw> <overdraftWithdraw>.",
      expectedOutput = "Account 5001 (Ananya) Opening: 2500.00\nDeposited 1000.00 | Balance: 3500.00\nWithdrawn 1200.00 | Balance: 2300.00\nWithdrawal failed: Insufficient funds!\nClosing Balance: 2300.00"
    ),
    CMiniProject(
      id = "c_proj_04",
      number = 4,
      title = "Employee Management System",
      difficulty = "Intermediate",
      projectDescription = "Calculates gross salary (Basic + HRA + DA) for employees and prints payroll summary.",
      requirements = listOf(
        "Store employee ID, name, and basic pay in struct Employee.",
        "Compute 20% HRA, 15% DA, and 10% tax deduction.",
        "Print formatted payroll sheet."
      ),
      sourceCode = """#include <stdio.h>

struct Employee {
    int id;
    char name[30];
    double basic;
};

int main(void) {
    int n;
    if (scanf("%d", &n) != 1 || n <= 0 || n > 20) return 0;

    struct Employee emp[20];
    double totalNet = 0.0;
    printf("=== Payroll Summary ===\n");
    for (int i = 0; i < n; i++) {
        scanf("%d %29s %lf", &emp[i].id, emp[i].name, &emp[i].basic);
        double hra = emp[i].basic * 0.20;
        double da = emp[i].basic * 0.15;
        double gross = emp[i].basic + hra + da;
        double net = gross * 0.90;
        totalNet += net;
        printf("ID:%d | %-8s | Gross:%.2f | Net:%.2f\n",
               emp[i].id, emp[i].name, gross, net);
    }
    printf("Total Net Payout: %.2f\n", totalNet);
    return 0;
}""",
      sampleStdin = "2\n201 Ravi 20000\n202 Divya 30000",
      stepByStepExplanation = listOf(
        "Read employee count and store details in Employee array.",
        "Calculate HRA (20%), DA (15%), Gross Salary, and Net after 10% tax.",
        "Accumulate total organization payroll payout."
      ),
      howToRun = "Provide employee count N followed by N lines of (id name basicSalary).",
      expectedOutput = "=== Payroll Summary ===\nID:201 | Ravi     | Gross:27000.00 | Net:24300.00\nID:202 | Divya    | Gross:40500.00 | Net:36450.00\nTotal Net Payout: 60750.00"
    ),
    CMiniProject(
      id = "c_proj_05",
      number = 5,
      title = "Quiz App",
      difficulty = "Beginner",
      projectDescription = "Runs a 4-question C programming quiz, checks answers against an answer key, and computes percentage & pass grade.",
      requirements = listOf(
        "Store questions, 4 options, and correct option index in struct Question.",
        "Evaluate user option choices from stdin.",
        "Display question-by-question review and final score."
      ),
      sourceCode = """#include <stdio.h>

struct Question {
    char prompt[80];
    int correct;
};

int main(void) {
    struct Question quiz[4] = {
        {"Who developed C? (1:Ritchie 2:Gosling)", 1},
        {"Entry point function? (1:start 2:main)", 2},
        {"Header for printf? (1:math.h 2:stdio.h)", 2},
        {"Dereference operator? (1:* 2:&)", 1}
    };
    int ans, score = 0;
    for (int i = 0; i < 4; i++) {
        if (scanf("%d", &ans) != 1) ans = 0;
        if (ans == quiz[i].correct) {
            score++;
            printf("Q%d: Correct!\n", i + 1);
        } else {
            printf("Q%d: Wrong (Answer: %d)\n", i + 1, quiz[i].correct);
        }
    }
    printf("Final Score: %d/4 (%.0f%%)\n", score, (score / 4.0) * 100.0);
    return 0;
}""",
      sampleStdin = "1 2 2 1",
      stepByStepExplanation = listOf(
        "Represent quiz items as an array of Question structs.",
        "Read 4 integer answers sequentially with scanf().",
        "Compare each choice with correct index and compute percentage."
      ),
      howToRun = "Enter 4 space-separated integer option numbers (e.g. 1 2 2 1).",
      expectedOutput = "Q1: Correct!\nQ2: Correct!\nQ3: Correct!\nQ4: Correct!\nFinal Score: 4/4 (100%)"
    ),
    CMiniProject(
      id = "c_proj_06",
      number = 6,
      title = "Contact Management System",
      difficulty = "Intermediate",
      projectDescription = "Maintains an address book, searches contacts by name using strcmp(), and prints matching phone numbers.",
      requirements = listOf(
        "Use struct Contact holding name and phone string.",
        "Read contact entries and a search query.",
        "Perform exact name search via <string.h> strcmp()."
      ),
      sourceCode = """#include <stdio.h>
#include <string.h>

struct Contact {
    char name[30];
    char phone[20];
};

int main(void) {
    int n;
    if (scanf("%d", &n) != 1 || n <= 0 || n > 20) return 0;
    struct Contact book[20];
    for (int i = 0; i < n; i++) {
        scanf("%29s %19s", book[i].name, book[i].phone);
    }

    char query[30];
    scanf("%29s", query);
    int found = 0;
    for (int i = 0; i < n; i++) {
        if (strcmp(book[i].name, query) == 0) {
            printf("Found -> %s : %s\n", book[i].name, book[i].phone);
            found = 1;
        }
    }
    if (!found) printf("Contact '%s' not found.\n", query);
    printf("Total Saved Contacts: %d\n", n);
    return 0;
}""",
      sampleStdin = "3\nRohan 9876501122\nSneha 9123405566\nArjun 9988776655\nSneha",
      stepByStepExplanation = listOf(
        "Store contact name and phone number character arrays inside struct Contact.",
        "Read N contacts and the search target name.",
        "Loop through records and use strcmp() == 0 to match the target contact."
      ),
      howToRun = "Enter N, N pairs of (Name Phone), and a search name at the end.",
      expectedOutput = "Found -> Sneha : 9123405566\nTotal Saved Contacts: 3"
    ),
    CMiniProject(
      id = "c_proj_07",
      number = 7,
      title = "Simple Calculator",
      difficulty = "Beginner",
      projectDescription = "Executes +, -, *, /, and % arithmetic operations cleanly with switch-case and divide-by-zero validation.",
      requirements = listOf(
        "Read two operands and an operator symbol.",
        "Dispatch calculation using a switch statement.",
        "Guard against division or modulo by zero."
      ),
      sourceCode = """#include <stdio.h>

int main(void) {
    double a, b;
    char op;
    if (scanf("%lf %c %lf", &a, &op, &b) != 3) return 0;

    switch (op) {
        case '+': printf("%.2f + %.2f = %.2f\n", a, b, a + b); break;
        case '-': printf("%.2f - %.2f = %.2f\n", a, b, a - b); break;
        case '*': printf("%.2f * %.2f = %.2f\n", a, b, a * b); break;
        case '/':
            if (b == 0.0) printf("Error: Division by zero!\n");
            else printf("%.2f / %.2f = %.2f\n", a, b, a / b);
            break;
        default: printf("Unsupported operator: %c\n", op);
    }
    return 0;
}""",
      sampleStdin = "24 / 6",
      stepByStepExplanation = listOf(
        "Parse left number, operator character, and right number with scanf().",
        "Route each operator to its arithmetic branch using switch (op).",
        "Check if divisor b is zero before computing a / b."
      ),
      howToRun = "Provide an arithmetic expression like '24 / 6' in stdin.",
      expectedOutput = "24.00 / 6.00 = 4.00"
    ),
    CMiniProject(
      id = "c_proj_08",
      number = 8,
      title = "Inventory Management System",
      difficulty = "Intermediate",
      projectDescription = "Tracks product stock quantities, handles sales deduction, alerts low stock (< 5), and computes total inventory valuation.",
      requirements = listOf(
        "Use struct Item with code, name, qty, and unit price.",
        "Deduct sold units for an item code.",
        "Print stock warning and total inventory value."
      ),
      sourceCode = """#include <stdio.h>

struct Item {
    int code;
    char name[30];
    int qty;
    double price;
};

int main(void) {
    struct Item stock[3] = {
        {1, "Keyboard", 12, 750.0},
        {2, "Mouse", 8, 450.0},
        {3, "USB_Hub", 4, 600.0}
    };
    int sellCode, sellQty;
    if (scanf("%d %d", &sellCode, &sellQty) != 2) return 0;

    for (int i = 0; i < 3; i++) {
        if (stock[i].code == sellCode && sellQty <= stock[i].qty) {
            stock[i].qty -= sellQty;
            printf("Sold %d x %s\n", sellQty, stock[i].name);
        }
    }

    double totalValue = 0.0;
    printf("=== Inventory Report ===\n");
    for (int i = 0; i < 3; i++) {
        double val = stock[i].qty * stock[i].price;
        totalValue += val;
        printf("%-10s | Qty:%2d | Value:%.2f%s\n",
               stock[i].name, stock[i].qty, val,
               stock[i].qty < 5 ? " [LOW]" : "");
    }
    printf("Total Valuation: %.2f\n", totalValue);
    return 0;
}""",
      sampleStdin = "2 5",
      stepByStepExplanation = listOf(
        "Represent store SKUs as an array of Item structs.",
        "Deduct sold quantity when item code matches and stock is sufficient.",
        "Compute per-item valuation, flag low stock items (< 5), and sum total value."
      ),
      howToRun = "Enter <itemCode> <unitsSold> (e.g., 2 5).",
      expectedOutput = "Sold 5 x Mouse\n=== Inventory Report ===\nKeyboard   | Qty:12 | Value:9000.00\nMouse      | Qty: 3 | Value:1350.00 [LOW]\nUSB_Hub    | Qty: 4 | Value:2400.00 [LOW]\nTotal Valuation: 12750.00"
    ),
    CMiniProject(
      id = "c_proj_09",
      number = 9,
      title = "Hospital Management System",
      difficulty = "Intermediate",
      projectDescription = "Registers patients with ward triage priority, counts critical vs general cases, and prints patient roster.",
      requirements = listOf(
        "Use enum TriageLevel and struct Patient.",
        "Read patient records and classify into GENERAL or CRITICAL.",
        "Print triage summary counts."
      ),
      sourceCode = """#include <stdio.h>

enum Triage { GENERAL = 1, CRITICAL = 2 };

struct Patient {
    int id;
    char name[30];
    int level;
};

int main(void) {
    int n, critCount = 0;
    if (scanf("%d", &n) != 1 || n <= 0 || n > 20) return 0;

    struct Patient list[20];
    printf("=== Patient Triage Board ===\n");
    for (int i = 0; i < n; i++) {
        scanf("%d %29s %d", &list[i].id, list[i].name, &list[i].level);
        if (list[i].level == CRITICAL) critCount++;
        printf("P-%d | %-10s | %s\n", list[i].id, list[i].name,
               list[i].level == CRITICAL ? "CRITICAL" : "GENERAL");
    }
    printf("Total: %d | Critical: %d | General: %d\n", n, critCount, n - critCount);
    return 0;
}""",
      sampleStdin = "3\n301 Vikram 2\n302 Kavya 1\n303 Manoj 2",
      stepByStepExplanation = listOf(
        "Use enum Triage constants for readable priority codes.",
        "Store incoming patient IDs, names, and priority levels.",
        "Display labeled triage list and count critical patients."
      ),
      howToRun = "Provide N followed by N records of (id name triageLevel[1|2]).",
      expectedOutput = "=== Patient Triage Board ===\nP-301 | Vikram     | CRITICAL\nP-302 | Kavya      | GENERAL\nP-303 | Manoj      | CRITICAL\nTotal: 3 | Critical: 2 | General: 1"
    ),
    CMiniProject(
      id = "c_proj_10",
      number = 10,
      title = "Railway Reservation Demonstration",
      difficulty = "Advanced",
      projectDescription = "Allocates confirmed train berths dynamically up to capacity and places overflow passengers cleanly into Waiting List (WL).",
      requirements = listOf(
        "Track fixed berth seats plus waitlist queue logic.",
        "Process ticket booking requests for multiple passengers.",
        "Display PNR, coach/berth status, and remaining seats."
      ),
      sourceCode = """#include <stdio.h>

struct Ticket {
    int pnr;
    char passenger[30];
    int seatNo; // 0 means Waiting List
};

int main(void) {
    const int MAX_BERTHS = 2;
    int requests, booked = 0;
    if (scanf("%d", &requests) != 1 || requests <= 0 || requests > 20) return 0;

    struct Ticket t[20];
    printf("=== Railway Reservation Chart ===\n");
    for (int i = 0; i < requests; i++) {
        t[i].pnr = 8100 + i + 1;
        scanf("%29s", t[i].passenger);
        if (booked < MAX_BERTHS) {
            booked++;
            t[i].seatNo = booked;
            printf("PNR %d | %-8s | CONFIRMED (Seat B1-%d)\n",
                   t[i].pnr, t[i].passenger, t[i].seatNo);
        } else {
            t[i].seatNo = 0;
            printf("PNR %d | %-8s | WAITLIST (WL/%d)\n",
                   t[i].pnr, t[i].passenger, (i + 1) - MAX_BERTHS);
        }
    }
    printf("Confirmed: %d/%d | Waitlisted: %d\n",
           booked, MAX_BERTHS, requests > MAX_BERTHS ? requests - MAX_BERTHS : 0);
    return 0;
}""",
      sampleStdin = "3\nNeha\nVarun\nPooja",
      stepByStepExplanation = listOf(
        "Define berth capacity MAX_BERTHS = 2 to demonstrate waitlist rollover.",
        "Assign sequential PNR numbers and confirm berths while booked < MAX_BERTHS.",
        "Assign subsequent passengers to numbered Waiting List slots (WL/1, WL/2...)."
      ),
      howToRun = "Provide passenger request count followed by each passenger's first name.",
      expectedOutput = "=== Railway Reservation Chart ===\nPNR 8101 | Neha     | CONFIRMED (Seat B1-1)\nPNR 8102 | Varun    | CONFIRMED (Seat B1-2)\nPNR 8103 | Pooja    | WAITLIST (WL/1)\nConfirmed: 2/2 | Waitlisted: 1"
    )
  )
}
