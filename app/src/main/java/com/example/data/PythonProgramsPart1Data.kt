package com.example.data

import com.example.model.PythonPracticalProgram
import com.example.model.PythonProgramCategory

object PythonProgramsPart1Data {
  val programs: List<PythonPracticalProgram> = listOf(
    // ---- Basic Programs (1-10) ----
    PythonPracticalProgram(
      id = "py_p_01", number = 1, title = "Hello World Program",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Print the classic Hello World welcome message in Python.",
      sourceCode = """print("Hello, World!")
print("Welcome to Pbrain Python!")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Hello, World!
Welcome to Pbrain Python!""",
      explanation = "Calls `print()` to display strings directly on stdout."
    ),
    PythonPracticalProgram(
      id = "py_p_02", number = 2, title = "Add Two Numbers",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Read two integers from user input and display their sum.",
      sourceCode = """a = int(input())
b = int(input())
print("Sum =", a + b)""",
      requiredInput = "Two integers separated by newline", sampleStdin = "14\n26",
      expectedOutput = "Sum = 40",
      explanation = "`int(input())` parses stdin strings into integers before adding."
    ),
    PythonPracticalProgram(
      id = "py_p_03", number = 3, title = "Swap Two Variables",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Swap two numbers cleanly without any temporary variable.",
      sourceCode = """a, b = map(int, input().split())
print("Before:", a, b)
a, b = b, a
print("After:", a, b)""",
      requiredInput = "Two space-separated integers", sampleStdin = "10 25",
      expectedOutput = """Before: 10 25
After: 25 10""",
      explanation = "Python tuple unpacking evaluates `(b, a)` then unpacks back into `a, b`."
    ),
    PythonPracticalProgram(
      id = "py_p_04", number = 4, title = "Area of Circle",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Calculate the area and circumference of a circle given radius r.",
      sourceCode = """import math
r = float(input())
area = math.pi * r * r
print(f"Area = {area:.2f}")""",
      requiredInput = "Circle radius (float)", sampleStdin = "7",
      expectedOutput = "Area = 153.94",
      explanation = "Uses `math.pi` and formats the result to 2 decimal places."
    ),
    PythonPracticalProgram(
      id = "py_p_05", number = 5, title = "Simple Interest Calculator",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Compute Simple Interest SI = (P * R * T) / 100.",
      sourceCode = """p, r, t = map(float, input().split())
si = (p * r * t) / 100
print(f"Simple Interest = {si:.2f}")
print(f"Total Amount = {p + si:.2f}")""",
      requiredInput = "Principal, Rate, Time (space-separated)", sampleStdin = "10000 5 2",
      expectedOutput = """Simple Interest = 1000.00
Total Amount = 11000.00""",
      explanation = "Reads 3 floats via `map(float, input().split())` and applies SI formula."
    ),
    PythonPracticalProgram(
      id = "py_p_06", number = 6, title = "Celsius to Fahrenheit",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Convert Celsius temperature into Fahrenheit.",
      sourceCode = """c = float(input())
f = (c * 9 / 5) + 32
print(f"{c:.1f} C = {f:.1f} F")""",
      requiredInput = "Temperature in Celsius", sampleStdin = "37",
      expectedOutput = "37.0 C = 98.6 F",
      explanation = "Applies standard `(C * 9/5) + 32` conversion formula."
    ),
    PythonPracticalProgram(
      id = "py_p_07", number = 7, title = "Kilometers to Miles",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Convert distance from kilometers to miles using 1 km = 0.621371 miles.",
      sourceCode = """km = float(input())
miles = km * 0.621371
print(f"{km} km = {miles:.2f} miles")""",
      requiredInput = "Distance in km", sampleStdin = "10",
      expectedOutput = "10.0 km = 6.21 miles",
      explanation = "Multiplies kilometers by exact conversion factor and rounds output."
    ),
    PythonPracticalProgram(
      id = "py_p_08", number = 8, title = "ASCII Value of Character",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Print the Unicode/ASCII numeric code of a given character.",
      sourceCode = """ch = input().strip()[0]
print(f"ASCII code of '{ch}' is {ord(ch)}")""",
      requiredInput = "A single character", sampleStdin = "A",
      expectedOutput = "ASCII code of 'A' is 65",
      explanation = "Built-in `ord()` converts a single character to its integer code point."
    ),
    PythonPracticalProgram(
      id = "py_p_09", number = 9, title = "Square Root & Cube Power",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Find the square root and cube of a positive number.",
      sourceCode = """import math
n = float(input())
print(f"Square root: {math.sqrt(n):.2f}")
print(f"Cube: {n ** 3:.2f}")""",
      requiredInput = "A non-negative number", sampleStdin = "16",
      expectedOutput = """Square root: 4.00
Cube: 4096.00""",
      explanation = "Combines `math.sqrt(n)` and `**` exponentiation operator."
    ),
    PythonPracticalProgram(
      id = "py_p_10", number = 10, title = "Compound Interest Calculator",
      category = PythonProgramCategory.BASIC, difficulty = "Beginner",
      problemDescription = "Calculate Compound Interest CI = P * (1 + R/100)^T - P.",
      sourceCode = """p, r, t = map(float, input().split())
amount = p * ((1 + r / 100) ** t)
ci = amount - p
print(f"Compound Interest = {ci:.2f}")""",
      requiredInput = "Principal, Rate, Years (space-separated)", sampleStdin = "10000 10 2",
      expectedOutput = "Compound Interest = 2100.00",
      explanation = "Computes compounding growth cleanly using `**` power operator."
    ),

    // ---- Conditional Programs (11-20) ----
    PythonPracticalProgram(
      id = "py_p_11", number = 11, title = "Even or Odd Check",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Determine whether an input integer is Even or Odd.",
      sourceCode = """n = int(input())
print("Even" if n % 2 == 0 else "Odd")""",
      requiredInput = "One integer", sampleStdin = "42",
      expectedOutput = "Even",
      explanation = "Uses modulo `% 2 == 0` inside a concise ternary expression."
    ),
    PythonPracticalProgram(
      id = "py_p_12", number = 12, title = "Largest Among Three Numbers",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Find the largest of three integers using conditionals.",
      sourceCode = """a, b, c = map(int, input().split())
if a >= b and a >= c:
    largest = a
elif b >= c:
    largest = b
else:
    largest = c
print("Largest =", largest)""",
      requiredInput = "Three integers", sampleStdin = "15 42 29",
      expectedOutput = "Largest = 42",
      explanation = "Compares values across `if-elif-else` branches cleanly."
    ),
    PythonPracticalProgram(
      id = "py_p_13", number = 13, title = "Positive, Negative or Zero",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Classify a number as Positive, Negative, or Zero.",
      sourceCode = """n = float(input())
if n > 0:
    print("Positive")
elif n < 0:
    print("Negative")
else:
    print("Zero")""",
      requiredInput = "Any number", sampleStdin = "-18",
      expectedOutput = "Negative",
      explanation = "Uses a 3-way `if-elif-else` sign classifier."
    ),
    PythonPracticalProgram(
      id = "py_p_14", number = 14, title = "Leap Year Checker",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Check whether a calendar year is a leap year.",
      sourceCode = """year = int(input())
if (year % 400 == 0) or (year % 4 == 0 and year % 100 != 0):
    print(year, "is a Leap Year")
else:
    print(year, "is Not a Leap Year")""",
      requiredInput = "A year (integer)", sampleStdin = "2024",
      expectedOutput = "2024 is a Leap Year",
      explanation = "Divisible by 400 OR (divisible by 4 and NOT 100)."
    ),
    PythonPracticalProgram(
      id = "py_p_15", number = 15, title = "Student Grade Calculator",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Assign grade A+, A, B, C, D, or F from marks out of 100.",
      sourceCode = """m = int(input())
if m >= 90: grade = "A+"
elif m >= 80: grade = "A"
elif m >= 70: grade = "B"
elif m >= 60: grade = "C"
elif m >= 40: grade = "D"
else: grade = "F"
print("Grade:", grade)""",
      requiredInput = "Marks (0-100)", sampleStdin = "84",
      expectedOutput = "Grade: A",
      explanation = "Highest thresholds checked first in descending `elif` order."
    ),
    PythonPracticalProgram(
      id = "py_p_16", number = 16, title = "Vowel or Consonant",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Check whether a letter is a vowel or consonant.",
      sourceCode = """ch = input().strip()[0]
if not ch.isalpha():
    print("Not an alphabet")
elif ch.lower() in "aeiou":
    print("Vowel")
else:
    print("Consonant")""",
      requiredInput = "A single letter", sampleStdin = "E",
      expectedOutput = "Vowel",
      explanation = "Validates `.isalpha()` then checks membership in `\"aeiou\"`."
    ),
    PythonPracticalProgram(
      id = "py_p_17", number = 17, title = "Electricity Bill Estimator",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Calculate slab-based electricity bill (0-100: Rs.3, 101-200: Rs.5, >200: Rs.8).",
      sourceCode = """units = int(input())
if units <= 100:
    bill = units * 3
elif units <= 200:
    bill = 100 * 3 + (units - 100) * 5
else:
    bill = 100 * 3 + 100 * 5 + (units - 200) * 8
print("Total Bill = Rs.", bill)""",
      requiredInput = "Units consumed", sampleStdin = "250",
      expectedOutput = "Total Bill = Rs. 1200",
      explanation = "Accumulates tiered unit rates using `elif` slabs."
    ),
    PythonPracticalProgram(
      id = "py_p_18", number = 18, title = "Triangle Validity & Type",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Verify if three sides form a valid triangle and print Equilateral/Isosceles/Scalene.",
      sourceCode = """a, b, c = map(int, input().split())
if a + b > c and b + c > a and a + c > b:
    if a == b == c:
        print("Equilateral Triangle")
    elif a == b or b == c or a == c:
        print("Isosceles Triangle")
    else:
        print("Scalene Triangle")
else:
    print("Invalid Triangle")""",
      requiredInput = "Three side lengths", sampleStdin = "5 5 8",
      expectedOutput = "Isosceles Triangle",
      explanation = "Checks triangle inequality first via nested `if`, then classifies equal sides."
    ),
    PythonPracticalProgram(
      id = "py_p_19", number = 19, title = "Quadratic Equation Roots",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Intermediate",
      problemDescription = "Compute real or complex roots of ax^2 + bx + c = 0 using discriminant.",
      sourceCode = """import math
a, b, c = map(float, input().split())
d = b * b - 4 * a * c
if d > 0:
    r1 = (-b + math.sqrt(d)) / (2 * a)
    r2 = (-b - math.sqrt(d)) / (2 * a)
    print(f"Real roots: {r1:.2f}, {r2:.2f}")
elif d == 0:
    print(f"Equal root: {-b / (2 * a):.2f}")
else:
    print("Complex roots")""",
      requiredInput = "Coefficients a b c", sampleStdin = "1 -5 6",
      expectedOutput = "Real roots: 3.00, 2.00",
      explanation = "Inspects discriminant `b^2 - 4ac` to branch real, equal, or complex cases."
    ),
    PythonPracticalProgram(
      id = "py_p_20", number = 20, title = "Match-Case Day Lookup",
      category = PythonProgramCategory.CONDITIONAL, difficulty = "Beginner",
      problemDescription = "Map day number 1-7 to weekday name using Python `match-case`.",
      sourceCode = """day = int(input())
match day:
    case 1: print("Monday")
    case 2: print("Tuesday")
    case 3: print("Wednesday")
    case 4: print("Thursday")
    case 5: print("Friday")
    case 6 | 7: print("Weekend")
    case _: print("Invalid day")""",
      requiredInput = "Day number 1..7", sampleStdin = "6",
      expectedOutput = "Weekend",
      explanation = "Uses Python 3.10+ `match-case` with `|` OR-pattern for Saturday/Sunday."
    ),

    // ---- Loop Programs (21-30) ----
    PythonPracticalProgram(
      id = "py_p_21", number = 21, title = "Multiplication Table",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Print multiplication table of N from 1 to 10.",
      sourceCode = """n = int(input())
for i in range(1, 11):
    print(f"{n} x {i} = {n * i}")""",
      requiredInput = "Integer N", sampleStdin = "7",
      expectedOutput = """7 x 1 = 7
7 x 2 = 14
7 x 3 = 21
7 x 4 = 28
7 x 5 = 35
7 x 6 = 42
7 x 7 = 49
7 x 8 = 56
7 x 9 = 63
7 x 10 = 70""",
      explanation = "`for i in range(1, 11)` runs exactly 10 iterations."
    ),
    PythonPracticalProgram(
      id = "py_p_22", number = 22, title = "Sum of First N Natural Numbers",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Compute sum 1 + 2 + ... + N using a loop.",
      sourceCode = """n = int(input())
total = 0
for i in range(1, n + 1):
    total += i
print("Sum =", total)""",
      requiredInput = "Positive integer N", sampleStdin = "10",
      expectedOutput = "Sum = 55",
      explanation = "Accumulates running sum across `range(1, n + 1)`."
    ),
    PythonPracticalProgram(
      id = "py_p_23", number = 23, title = "Factorial Using Loop",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Compute N! using a `for` loop.",
      sourceCode = """n = int(input())
fact = 1
for i in range(2, n + 1):
    fact *= i
print(f"{n}! = {fact}")""",
      requiredInput = "Non-negative integer N", sampleStdin = "6",
      expectedOutput = "6! = 720",
      explanation = "Multiplies `fact` sequentially from 2 to N."
    ),
    PythonPracticalProgram(
      id = "py_p_24", number = 24, title = "Fibonacci Series Generator",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Print the first N terms of the Fibonacci sequence.",
      sourceCode = """n = int(input())
a, b = 0, 1
terms = []
for _ in range(n):
    terms.append(str(a))
    a, b = b, a + b
print(" ".join(terms))""",
      requiredInput = "Number of terms N", sampleStdin = "8",
      expectedOutput = "0 1 1 2 3 5 8 13",
      explanation = "Updates rolling variables `a, b = b, a + b` concisely inside the loop."
    ),
    PythonPracticalProgram(
      id = "py_p_25", number = 25, title = "Right Triangle Star Pattern",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Print a right-angled triangle of stars with N rows.",
      sourceCode = """rows = int(input())
for i in range(1, rows + 1):
    print("* " * i)""",
      requiredInput = "Number of rows", sampleStdin = "4",
      expectedOutput = """* 
* * 
* * * 
* * * * """,
      explanation = "String repetition `\"* \" * i` renders each row in one clean statement."
    ),
    PythonPracticalProgram(
      id = "py_p_26", number = 26, title = "Centered Pyramid Pattern",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Print a centered symmetric star pyramid of N rows.",
      sourceCode = """rows = int(input())
for i in range(1, rows + 1):
    spaces = " " * (rows - i)
    stars = "*" * (2 * i - 1)
    print(spaces + stars)""",
      requiredInput = "Number of rows", sampleStdin = "4",
      expectedOutput = """   *
  ***
 *****
*******""",
      explanation = "Combines decreasing leading spaces with odd counts `(2 * i - 1)` of stars."
    ),
    PythonPracticalProgram(
      id = "py_p_27", number = 27, title = "Count Digits in Integer",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Count total digits in an integer using a `while` loop.",
      sourceCode = """n = abs(int(input()))
if n == 0:
    count = 1
else:
    count = 0
    while n > 0:
        count += 1
        n //= 10
print("Digits =", count)""",
      requiredInput = "Integer", sampleStdin = "98765",
      expectedOutput = "Digits = 5",
      explanation = "Handles `0` edge case and divides repeatedly by 10 until `n == 0`."
    ),
    PythonPracticalProgram(
      id = "py_p_28", number = 28, title = "Sum of Digits",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Compute sum of all digits of an integer.",
      sourceCode = """n = abs(int(input()))
s = 0
while n > 0:
    s += n % 10
    n //= 10
print("Digit Sum =", s)""",
      requiredInput = "Integer", sampleStdin = "456",
      expectedOutput = "Digit Sum = 15",
      explanation = "Extracts each last digit via `% 10` and strips it with `//= 10`."
    ),
    PythonPracticalProgram(
      id = "py_p_29", number = 29, title = "Reverse an Integer",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Reverse the digits of a non-negative integer mathematically.",
      sourceCode = """n = int(input())
rev = 0
while n > 0:
    rev = rev * 10 + (n % 10)
    n //= 10
print("Reversed =", rev)""",
      requiredInput = "Non-negative integer", sampleStdin = "1204",
      expectedOutput = "Reversed = 4021",
      explanation = "Shifts existing reversed digits left (`rev * 10`) and adds `n % 10`."
    ),
    PythonPracticalProgram(
      id = "py_p_30", number = 30, title = "Floyd's Number Triangle",
      category = PythonProgramCategory.LOOP, difficulty = "Beginner",
      problemDescription = "Print Floyd's sequential number triangle for N rows.",
      sourceCode = """rows = int(input())
num = 1
for r in range(1, rows + 1):
    line = []
    for _ in range(r):
        line.append(str(num))
        num += 1
    print(" ".join(line))""",
      requiredInput = "Rows N", sampleStdin = "4",
      expectedOutput = """1
2 3
4 5 6
7 8 9 10""",
      explanation = "Nested loop increments continuous counter `num` across triangular rows."
    ),

    // ---- Number Programs (31-40) ----
    PythonPracticalProgram(
      id = "py_p_31", number = 31, title = "Prime Number Check",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Check whether an integer N is prime using O(sqrt(N)) trial division.",
      sourceCode = """n = int(input())
is_prime = n > 1
d = 2
while d * d <= n:
    if n % d == 0:
        is_prime = False
        break
    d += 1
print("Prime" if is_prime else "Not Prime")""",
      requiredInput = "Integer N", sampleStdin = "29",
      expectedOutput = "Prime",
      explanation = "Stops checking factors once `d * d > n` for fast O(sqrt(N)) speed."
    ),
    PythonPracticalProgram(
      id = "py_p_32", number = 32, title = "Primes Up To N (Sieve)",
      category = PythonProgramCategory.NUMBER, difficulty = "Intermediate",
      problemDescription = "List all prime numbers up to N using the Sieve of Eratosthenes.",
      sourceCode = """n = int(input())
prime = [True] * (n + 1)
for p in range(2, int(n ** 0.5) + 1):
    if prime[p]:
        for mult in range(p * p, n + 1, p):
            prime[mult] = False
print([i for i in range(2, n + 1) if prime[i]])""",
      requiredInput = "Upper bound N", sampleStdin = "30",
      expectedOutput = "[2, 3, 5, 7, 11, 13, 17, 19, 23, 29]",
      explanation = "Marks multiples of each prime starting from `p*p` as composite."
    ),
    PythonPracticalProgram(
      id = "py_p_33", number = 33, title = "Palindrome Number",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Check if a number reads the same forward and backward.",
      sourceCode = """s = input().strip()
print("Palindrome" if s == s[::-1] else "Not Palindrome")""",
      requiredInput = "Integer", sampleStdin = "12321",
      expectedOutput = "Palindrome",
      explanation = "Compares string representation against its slice reversal `s[::-1]`."
    ),
    PythonPracticalProgram(
      id = "py_p_34", number = 34, title = "Armstrong Number Check",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Check if N equals the sum of its digits raised to the power of digit count.",
      sourceCode = """s = input().strip()
p = len(s)
total = sum(int(d) ** p for d in s)
print("Armstrong" if total == int(s) else "Not Armstrong")""",
      requiredInput = "Positive integer", sampleStdin = "153",
      expectedOutput = "Armstrong",
      explanation = "`1^3 + 5^3 + 3^3 = 1 + 125 + 27 = 153` matches input."
    ),
    PythonPracticalProgram(
      id = "py_p_35", number = 35, title = "GCD and LCM",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Compute Greatest Common Divisor (Euclidean) and Least Common Multiple.",
      sourceCode = """import math
a, b = map(int, input().split())
g = math.gcd(a, b)
l = (a * b) // g
print(f"GCD = {g}, LCM = {l}")""",
      requiredInput = "Two positive integers", sampleStdin = "12 18",
      expectedOutput = "GCD = 6, LCM = 36",
      explanation = "Uses `math.gcd` and formula `LCM = (a * b) // GCD`."
    ),
    PythonPracticalProgram(
      id = "py_p_36", number = 36, title = "Perfect Number Check",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Check if N equals the sum of its proper positive divisors (e.g., 6, 28).",
      sourceCode = """n = int(input())
div_sum = sum(d for d in range(1, n // 2 + 1) if n % d == 0)
print("Perfect" if n > 1 and div_sum == n else "Not Perfect")""",
      requiredInput = "Integer N", sampleStdin = "28",
      expectedOutput = "Perfect",
      explanation = "1 + 2 + 4 + 7 + 14 = 28, so 28 is a perfect number."
    ),
    PythonPracticalProgram(
      id = "py_p_37", number = 37, title = "Decimal to Binary Converter",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Convert a base-10 integer into binary representation.",
      sourceCode = """n = int(input())
print("Binary:", bin(n)[2:])""",
      requiredInput = "Non-negative integer", sampleStdin = "42",
      expectedOutput = "Binary: 101010",
      explanation = "Built-in `bin(n)` returns `'0b101010'`; slicing `[2:]` drops `'0b'`."
    ),
    PythonPracticalProgram(
      id = "py_p_38", number = 38, title = "Binary to Decimal Converter",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Convert a binary string into base-10 integer.",
      sourceCode = """b = input().strip()
print("Decimal:", int(b, 2))""",
      requiredInput = "Binary string", sampleStdin = "101101",
      expectedOutput = "Decimal: 45",
      explanation = "`int(b, 2)` parses any string in base 2 directly."
    ),
    PythonPracticalProgram(
      id = "py_p_39", number = 39, title = "Factors of a Number",
      category = PythonProgramCategory.NUMBER, difficulty = "Beginner",
      problemDescription = "Print all positive divisors of N in ascending order.",
      sourceCode = """n = int(input())
factors = [i for i in range(1, n + 1) if n % i == 0]
print("Factors:", factors)""",
      requiredInput = "Positive integer N", sampleStdin = "24",
      expectedOutput = "Factors: [1, 2, 3, 4, 6, 8, 12, 24]",
      explanation = "Filters `1..N` where remainder `n % i == 0`."
    ),
    PythonPracticalProgram(
      id = "py_p_40", number = 40, title = "Strong Number Check",
      category = PythonProgramCategory.NUMBER, difficulty = "Intermediate",
      problemDescription = "Check if N equals the sum of factorials of its digits (e.g., 145 = 1! + 4! + 5!).",
      sourceCode = """import math
s = input().strip()
total = sum(math.factorial(int(d)) for d in s)
print("Strong Number" if total == int(s) else "Not Strong")""",
      requiredInput = "Positive integer", sampleStdin = "145",
      expectedOutput = "Strong Number",
      explanation = "Sums `math.factorial(digit)` across all digits."
    ),

    // ---- List Programs (41-50) ----
    PythonPracticalProgram(
      id = "py_p_41", number = 41, title = "Largest & Smallest in List",
      category = PythonProgramCategory.LIST, difficulty = "Beginner",
      problemDescription = "Find minimum and maximum elements in a list of numbers.",
      sourceCode = """nums = list(map(int, input().split()))
print(f"Min = {min(nums)}, Max = {max(nums)}")""",
      requiredInput = "Space-separated integers", sampleStdin = "12 45 7 89 23",
      expectedOutput = "Min = 7, Max = 89",
      explanation = "Uses built-ins `min()` and `max()` directly."
    ),
    PythonPracticalProgram(
      id = "py_p_42", number = 42, title = "Second Largest Element",
      category = PythonProgramCategory.LIST, difficulty = "Intermediate",
      problemDescription = "Find the second largest unique element in a list.",
      sourceCode = """nums = sorted(set(map(int, input().split())), reverse=True)
print("Second Largest =", nums[1] if len(nums) >= 2 else "None")""",
      requiredInput = "Space-separated integers", sampleStdin = "10 50 50 30 40",
      expectedOutput = "Second Largest = 40",
      explanation = "Removes duplicates with `set()`, sorts descending, and reads index 1."
    ),
    PythonPracticalProgram(
      id = "py_p_43", number = 43, title = "Reverse a List In-Place",
      category = PythonProgramCategory.LIST, difficulty = "Beginner",
      problemDescription = "Reverse a list using the two-pointer swap algorithm.",
      sourceCode = """arr = input().split()
l, r = 0, len(arr) - 1
while l < r:
    arr[l], arr[r] = arr[r], arr[l]
    l += 1
    r -= 1
print(" ".join(arr))""",
      requiredInput = "Space-separated items", sampleStdin = "1 2 3 4 5",
      expectedOutput = "5 4 3 2 1",
      explanation = "Swaps opposite ends moving inward in O(N) time and O(1) extra space."
    ),
    PythonPracticalProgram(
      id = "py_p_44", number = 44, title = "Remove Duplicates Preserving Order",
      category = PythonProgramCategory.LIST, difficulty = "Beginner",
      problemDescription = "Remove duplicate values from a list while preserving first-seen order.",
      sourceCode = """items = input().split()
unique = list(dict.fromkeys(items))
print(" ".join(unique))""",
      requiredInput = "Space-separated tokens", sampleStdin = "3 1 3 5 1 7",
      expectedOutput = "3 1 5 7",
      explanation = "`dict.fromkeys()` leverages Python 3.7+ insertion-ordered unique keys cleanly."
    ),
    PythonPracticalProgram(
      id = "py_p_45", number = 45, title = "Left Rotate List by K Steps",
      category = PythonProgramCategory.LIST, difficulty = "Intermediate",
      problemDescription = "Rotate a list left by K positions using slicing.",
      sourceCode = """arr = list(map(int, input().split()))
k = int(input()) % len(arr)
rotated = arr[k:] + arr[:k]
print(rotated)""",
      requiredInput = "List items on line 1, K on line 2", sampleStdin = "10 20 30 40 50\n2",
      expectedOutput = "[30, 40, 50, 10, 20]",
      explanation = "Normalizes `k % len(arr)` and joins slices `arr[k:] + arr[:k]`."
    ),
    PythonPracticalProgram(
      id = "py_p_46", number = 46, title = "Linear & Binary Search",
      category = PythonProgramCategory.LIST, difficulty = "Intermediate",
      problemDescription = "Search for target inside a sorted list using Binary Search.",
      sourceCode = """def binary_search(arr, target):
    lo, hi = 0, len(arr) - 1
    while lo <= hi:
        mid = (lo + hi) // 2
        if arr[mid] == target:
            return mid
        elif arr[mid] < target:
            lo = mid + 1
        else:
            hi = mid - 1
    return -1

nums = [5, 12, 19, 27, 34, 48]
print("Index of 27:", binary_search(nums, 27))
print("Index of 99:", binary_search(nums, 99))""",
      requiredInput = "None (uses built-in sorted array)", sampleStdin = "",
      expectedOutput = """Index of 27: 3
Index of 99: -1""",
      explanation = "Halves search interval on each step in O(log N) time."
    ),
    PythonPracticalProgram(
      id = "py_p_47", number = 47, title = "Two Sum Target Pair",
      category = PythonProgramCategory.LIST, difficulty = "Intermediate",
      problemDescription = "Find indices of two numbers in a list that add up to target.",
      sourceCode = """nums = [2, 7, 11, 15]
target = 9
seen = {}
for i, num in enumerate(nums):
    need = target - num
    if need in seen:
        print(f"Indices: {[seen[need], i]}")
        break
    seen[num] = i""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Indices: [0, 1]",
      explanation = "Stores visited numbers in a hash dict for O(N) linear lookup."
    ),
    PythonPracticalProgram(
      id = "py_p_48", number = 48, title = "Merge Two Sorted Lists",
      category = PythonProgramCategory.LIST, difficulty = "Intermediate",
      problemDescription = "Merge two pre-sorted lists into one sorted list in O(N + M).",
      sourceCode = """a = [1, 4, 7]
b = [2, 3, 8, 9]
i = j = 0
merged = []
while i < len(a) and j < len(b):
    if a[i] <= b[j]:
        merged.append(a[i]); i += 1
    else:
        merged.append(b[j]); j += 1
merged.extend(a[i:])
merged.extend(b[j:])
print("Merged:", merged)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Merged: [1, 2, 3, 4, 7, 8, 9]",
      explanation = "Two-pointer merge advances the smaller element cleanly."
    ),
    PythonPracticalProgram(
      id = "py_p_49", number = 49, title = "Matrix Transpose (Nested List)",
      category = PythonProgramCategory.LIST, difficulty = "Intermediate",
      problemDescription = "Transpose rows and columns of a 2x3 matrix using list comprehension.",
      sourceCode = """matrix = [[1, 2, 3], [4, 5, 6]]
transpose = [[row[i] for row in matrix] for i in range(len(matrix[0]))]
for row in transpose:
    print(row)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """[1, 4]
[2, 5]
[3, 6]""",
      explanation = "Nested comprehension collects column `i` across every row."
    ),
    PythonPracticalProgram(
      id = "py_p_50", number = 50, title = "Split Even & Odd Elements",
      category = PythonProgramCategory.LIST, difficulty = "Beginner",
      problemDescription = "Separate even and odd numbers from an input list using comprehensions.",
      sourceCode = """nums = list(map(int, input().split()))
evens = [x for x in nums if x % 2 == 0]
odds = [x for x in nums if x % 2 != 0]
print("Evens:", evens)
print("Odds:", odds)""",
      requiredInput = "Space-separated integers", sampleStdin = "1 2 3 4 5 6 7",
      expectedOutput = """Evens: [2, 4, 6]
Odds: [1, 3, 5, 7]""",
      explanation = "Filters evens and odds into two clean lists."
    )
  )
}
