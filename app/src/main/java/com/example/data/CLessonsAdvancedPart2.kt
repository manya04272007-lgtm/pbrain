package com.example.data

import com.example.model.CLesson
import com.example.model.CLessonMcq
import com.example.model.CLevel
import com.example.model.CLineExplanation

object CLessonsAdvancedPart2 {

  val lessons: List<CLesson> = listOf(
    CLesson(
      id = "c_a_28", number = 28, level = CLevel.ADVANCED, sectionTag = "Preprocessor",
      topicName = "#define",
      introduction = "Replacing repeated magic numbers or tiny expression helpers can be done at zero function-call cost.",
      definition = "#define creates object-like constant macros or parameterized function-like macros expanded inline via text substitution.",
      detailedExplanation = "Always wrap BOTH every macro argument AND the whole replacement expression in parentheses—e.g. #define SQR(x) ((x) * (x))—so SQR(1 + 2) expands to ((1 + 2) * (1 + 2)) = 9 rather than 1 + 2 * 1 + 2 = 5! Avoid side effects like SQR(i++) inside macros.",
      importantPoints = listOf(
        "No '=' and no trailing ';' inside #define.",
        "Always parenthesize parameters and the full expression.",
        "Prefer const or static inline functions for type safety when appropriate."
      ),
      syntax = "#define PI 3.14159\n#define MIN(a, b) (((a) < (b)) ? (a) : (b))",
      exampleSummary = "Define an object macro and a safely parenthesized function-like macro.",
      workingProgram = "#include <stdio.h>\n#define TAX_PCT 10\n#define SQR(x) ((x) * (x))\n\nint main(void) {\n    printf(\"Tax=%d%% SQR(2+3)=%d\\n\", TAX_PCT, SQR(2 + 3));\n    return 0;\n}",
      expectedOutput = "Tax=10% SQR(2+3)=25",
      lineByLineExplanation = listOf(
        CLineExplanation("#define TAX_PCT 10", "Object-like constant macro."),
        CLineExplanation("#define SQR(x) ((x) * (x))", "Parentheses ensure 2+3 is evaluated before multiplying.")
      ),
      realWorldApplications = listOf("Array capacities, bitmask constants, debug helpers"),
      commonErrors = listOf("Calling SQR(i++) causes i to increment TWICE inside ((i++) * (i++))"),
      practiceQuestions = listOf("Write a parenthesized MAX(a, b) macro and test it with MAX(3 + 4, 2 * 5)."),
      mcq = CLessonMcq("Given #define MUL(a, b) a * b (without parentheses), what does MUL(2 + 3, 4) evaluate to?", listOf("20", "14", "24", "Compile error"), 1, "Blind text expansion gives 2 + 3 * 4 = 14! Always wrap macro parameters in parentheses.")
    ),
    CLesson(
      id = "c_a_29", number = 29, level = CLevel.ADVANCED, sectionTag = "Preprocessor",
      topicName = "Conditional Compilation",
      introduction = "How do cross-platform C libraries enable Linux vs Windows code or toggle debug logs with zero runtime overhead?",
      definition = "Conditional compilation directives (#ifdef, #ifndef, #if, #elif, #else, #endif) instruct the compiler to include or skip source sections at compile time.",
      detailedExplanation = "Disabled branches are completely stripped before compilation, consuming zero CPU cycles and zero binary bytes. Also powers '#ifndef HEADER_H ... #endif' include guards.",
      importantPoints = listOf(
        "#ifdef MACRO checks if MACRO is defined (even if empty).",
        "#if EXPR evaluates constant integer preprocessor expressions.",
        "Every #if / #ifdef / #ifndef MUST match an #endif."
      ),
      syntax = "#ifdef DEBUG\n    printf(\"Debug active\\n\");\n#endif",
      exampleSummary = "Toggle build mode output cleanly with #ifdef / #else / #endif.",
      workingProgram = "#include <stdio.h>\n#define BUILD_RELEASE\n\nint main(void) {\n#ifdef BUILD_RELEASE\n    printf(\"Mode: Release\\n\");\n#else\n    printf(\"Mode: Debug\\n\");\n#endif\n    return 0;\n}",
      expectedOutput = "Mode: Release",
      lineByLineExplanation = listOf(
        CLineExplanation("#ifdef BUILD_RELEASE", "Checks whether BUILD_RELEASE macro exists."),
        CLineExplanation("#else ... #endif", "Skips compiling the Debug printf completely.")
      ),
      realWorldApplications = listOf("Platform detection (#ifdef _WIN32), debug logging switches, header guards"),
      commonErrors = listOf("Using runtime C variables inside #if (preprocessor cannot see runtime values)"),
      practiceQuestions = listOf("Use #ifndef PI to provide a fallback #define PI 3.14."),
      mcq = CLessonMcq("Which directive closes every #ifdef or #ifndef conditional block?", listOf("#close", "#done", "#endif", "#end"), 2, "#endif closes every #if/#ifdef/#ifndef block.")
    ),
    CLesson(
      id = "c_a_30", number = 30, level = CLevel.ADVANCED, sectionTag = "Preprocessor",
      topicName = "Header Files",
      introduction = "Multi-file C engineering relies on .h interface files paired with .c implementation files.",
      definition = "A header file (.h) stores shared declarations—function prototypes, struct/typedef/enum definitions, and macros—included across multiple .c files.",
      detailedExplanation = "Always wrap custom headers in an include guard (#ifndef MY_H / #define MY_H / #endif) so double-including a header never causes redefinition compiler errors. Avoid placing function bodies or mutable global definitions inside .h files.",
      importantPoints = listOf(
        "Standard headers: <stdio.h>, <stdlib.h>, <string.h>, <math.h>, <ctype.h>, <stdbool.h>.",
        "Include guards protect against diamond double-inclusion.",
        "Place declarations in .h; place actual code definitions in .c."
      ),
      syntax = "#ifndef MATH_UTILS_H\n#define MATH_UTILS_H\nint square(int x);\n#endif",
      exampleSummary = "Demonstrate standard header combination plus include-guard idiom.",
      workingProgram = "#include <stdio.h>\n#include <ctype.h>\n#ifndef PBRAIN_CONST_H\n#define PBRAIN_CONST_H\n#define COURSE_YEAR 2025\n#endif\n\nint main(void) {\n    printf(\"Upper=%c Year=%d\\n\", toupper('c'), COURSE_YEAR);\n    return 0;\n}",
      expectedOutput = "Upper=C Year=2025",
      lineByLineExplanation = listOf(
        CLineExplanation("#ifndef PBRAIN_CONST_H ... #endif", "Prevents redefining macros if header is included twice."),
        CLineExplanation("toupper('c')", "Uses <ctype.h> declaration cleanly.")
      ),
      realWorldApplications = listOf("Public SDK API headers across multi-team software projects"),
      commonErrors = listOf("Defining int counter = 0; directly in a shared .h file included by two .c files"),
      practiceQuestions = listOf("Name the standard headers needed for printf, malloc, strlen, and sqrt."),
      mcq = CLessonMcq("Why do custom C header files start with #ifndef FILE_H / #define FILE_H?", listOf("Encrypts code", "Prevents duplicate declaration errors if included multiple times", "Speeds up CPU clock", "Required for printf"), 1, "Include guards prevent multiple inclusion of the same declarations.")
    ),
    CLesson(
      id = "c_a_31", number = 31, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "File Handling",
      introduction = "RAM disappears when a program exits—files persist logs, user accounts, scores, and datasets on disk.",
      definition = "File handling in C performs persistent read/write operations on disk streams through FILE * pointers declared in <stdio.h>.",
      detailedExplanation = "The standard lifecycle for every file task is: (1) open with fopen() -> (2) verify fp != NULL -> (3) read/write -> (4) close with fclose(). C treats text and binary files uniformly as byte streams.",
      importantPoints = listOf(
        "FILE *fp manages buffered stream state cleanly.",
        "Always verify fp != NULL right after fopen().",
        "Always call fclose(fp) to flush buffers and free OS file descriptors."
      ),
      syntax = "FILE *fp = fopen(\"notes.txt\", \"w\");\nif (fp) { /* I/O */ fclose(fp); }",
      exampleSummary = "Write a line into notes.txt, close it, then verify its content by reading it back.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"notes.txt\", \"w\");\n    if (!fp) return 1;\n    fputs(\"Persistent C File\\n\", fp);\n    fclose(fp);\n\n    fp = fopen(\"notes.txt\", \"r\");\n    if (!fp) return 1;\n    char buf[64];\n    if (fgets(buf, sizeof(buf), fp)) printf(\"Read: %s\", buf);\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "Read: Persistent C File",
      lineByLineExplanation = listOf(
        CLineExplanation("FILE *fp = fopen(\"notes.txt\", \"w\");", "Creates/opens notes.txt for writing."),
        CLineExplanation("fclose(fp);", "Flushes written line to disk before reopening in \"r\" mode.")
      ),
      realWorldApplications = listOf("Saving high scores, configuration files, logs, CSV reports"),
      commonErrors = listOf("Reopening a file for reading without calling fclose() first after writing"),
      practiceQuestions = listOf("Write two lines into notes.txt and print both back."),
      mcq = CLessonMcq("Which standard C type represents an open file stream handle?", listOf("Stream *", "FILE *", "FileHandle", "char **"), 1, "All <stdio.h> file functions operate on a FILE * stream pointer.")
    ),
    CLesson(
      id = "c_a_32", number = 32, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "File Opening",
      introduction = "Opening a file asks the OS for read, write, append, or binary access permissions.",
      definition = "FILE *fopen(const char *filename, const char *mode) opens a file stream in the specified mode or returns NULL if opening fails.",
      detailedExplanation = "Key modes: \"r\" (read existing—fails if missing), \"w\" (create or TRUNCATE existing), \"a\" (append at end or create), plus \"rb\"/\"wb\"/\"ab\" for binary files and \"r+\"/\"w+\" for read-write.",
      importantPoints = listOf(
        "\"r\" returns NULL if file doesn't exist.",
        "\"w\" erases previous file contents immediately upon open!",
        "Check fp != NULL immediately after fopen()."
      ),
      syntax = "FILE *in = fopen(\"data.txt\", \"r\");\nif (!in) perror(\"fopen\");",
      exampleSummary = "Safely handle a missing read file vs creating and opening a new file.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *missing = fopen(\"does_not_exist_xyz.txt\", \"r\");\n    printf(\"Missing file NULL? %s\\n\", missing == NULL ? \"YES\" : \"NO\");\n    FILE *out = fopen(\"sample.txt\", \"w\");\n    if (out) { fprintf(out, \"OK\\n\"); fclose(out); }\n    return 0;\n}",
      expectedOutput = "Missing file NULL? YES",
      lineByLineExplanation = listOf(
        CLineExplanation("fopen(\"does_not_exist_xyz.txt\", \"r\")", "Returns NULL cleanly because \"r\" won't create missing files."),
        CLineExplanation("fopen(\"sample.txt\", \"w\")", "Creates sample.txt for writing.")
      ),
      realWorldApplications = listOf("Checking whether a user config file already exists before initializing defaults"),
      commonErrors = listOf("Opening a precious data file in \"w\" mode by mistake and wiping it empty"),
      practiceQuestions = listOf("List the difference between \"r\", \"w\", and \"a\" file modes."),
      mcq = CLessonMcq("Which fopen() mode deletes existing file contents immediately if the file already exists?", listOf("\"r\"", "\"w\"", "\"a\"", "\"rb\""), 1, "\"w\" truncates existing files to zero length on open.")
    ),
    CLesson(
      id = "c_a_33", number = 33, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "File Closing",
      introduction = "C buffers output in memory for speed—meaning data written via fprintf() might NOT reach disk until you close the file!",
      definition = "int fclose(FILE *fp) flushes all buffered output bytes, detaches the stream from the OS handle, and releases internal buffers.",
      detailedExplanation = "Forgetting fclose() risks truncated/empty files on disk and exhausts OS file descriptor limits in long-running applications. fclose() returns 0 on success or EOF on error.",
      importantPoints = listOf(
        "Flushes pending buffered writes cleanly to storage.",
        "Returns 0 on success, EOF on error.",
        "Never call fclose(NULL)—that causes undefined behavior."
      ),
      syntax = "if (fp != NULL) { fclose(fp); fp = NULL; }",
      exampleSummary = "Write a message, flush via fclose(), and re-verify file size on read.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"flush_demo.txt\", \"w\");\n    if (!fp) return 1;\n    fprintf(fp, \"Flushed!\\n\");\n    int rc = fclose(fp);\n    fp = NULL;\n    printf(\"fclose status = %d\\n\", rc);\n    return 0;\n}",
      expectedOutput = "fclose status = 0",
      lineByLineExplanation = listOf(
        CLineExplanation("int rc = fclose(fp);", "Flushes buffered text and closes OS stream, returning 0."),
        CLineExplanation("fp = NULL;", "Prevents accidental double-close later.")
      ),
      realWorldApplications = listOf("Ensuring crash-safe log commits", "Preventing descriptor leaks"),
      commonErrors = listOf("Calling fclose(fp) without checking if fp != NULL first"),
      practiceQuestions = listOf("Why should you never call fclose(fp) twice on the same pointer?"),
      mcq = CLessonMcq("What value does fclose(fp) return when closing succeeds cleanly?", listOf("1", "0", "EOF", "NULL"), 1, "fclose() returns 0 on success and EOF if flushing/closing failed.")
    ),
    CLesson(
      id = "c_a_34", number = 34, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "Reading Files",
      introduction = "Reading text files line-by-line or token-by-token lets C apps load configs, CSVs, and logs.",
      definition = "Reading files retrieves bytes, lines, or formatted values from an opened \"r\" stream until EOF is reached.",
      detailedExplanation = "Prefer checking the return value of fgets() != NULL or fscanf() == expectedCount rather than 'while (!feof(fp))', which wrongly repeats one extra iteration after EOF.",
      importantPoints = listOf(
        "Loop while (fgets(line, sizeof(line), fp) != NULL) to read full lines cleanly.",
        "Check fscanf() return count to detect end-of-file properly.",
        "Avoid while (!feof(fp)) antipattern."
      ),
      syntax = "while (fgets(buf, sizeof(buf), fp) != NULL) {\n    printf(\"%s\", buf);\n}",
      exampleSummary = "Create a multi-line file and read every line cleanly in a loop.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"lines.txt\", \"w\");\n    if (!fp) return 1;\n    fprintf(fp, \"Alpha\\nBeta\\nGamma\\n\");\n    fclose(fp);\n\n    fp = fopen(\"lines.txt\", \"r\");\n    if (!fp) return 1;\n    char line[64];\n    int count = 0;\n    while (fgets(line, sizeof(line), fp) != NULL) { count++; printf(\"%d: %s\", count, line); }\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "1: Alpha\n2: Beta\n3: Gamma",
      lineByLineExplanation = listOf(
        CLineExplanation("while (fgets(line, sizeof(line), fp) != NULL)", "Stops cleanly right when end-of-file is hit."),
        CLineExplanation("count++", "Counts lines without duplicating the last line.")
      ),
      realWorldApplications = listOf("Log analyzers, config loaders, text search utilities (grep)"),
      commonErrors = listOf("Using while (!feof(fp)) which executes the loop body once too many times at EOF"),
      practiceQuestions = listOf("Write a program that counts total characters inside a file."),
      mcq = CLessonMcq("Which loop header is the cleanest, bug-free way to read all lines from a text file?", listOf("while (!feof(fp))", "while (fgets(buf, sizeof(buf), fp) != NULL)", "while (fp != NULL)", "for (;;) scanf(fp)"), 1, "Testing fgets() directly stops cleanly at EOF without duplicating the final line.")
    ),
    CLesson(
      id = "c_a_35", number = 35, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "Writing Files",
      introduction = "Saving generated reports or structured output to disk uses write mode.",
      definition = "Writing files sends characters, strings, or formatted text into a stream opened in \"w\" (write) or \"w+\" mode.",
      detailedExplanation = "Functions include fprintf() for formatted data, fputs() for strings, and fputc() for single characters. Opening in \"w\" creates a fresh file or overwrites any existing file cleanly.",
      importantPoints = listOf(
        "\"w\" creates new file or clears existing content.",
        "Always check return values if write reliability matters.",
        "Close stream afterwards so OS flushes buffered writes."
      ),
      syntax = "FILE *fp = fopen(\"report.txt\", \"w\");\nfprintf(fp, \"Total=%d\\n\", total);\nfclose(fp);",
      exampleSummary = "Generate a tiny multiplication table file and read its contents back.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"table.txt\", \"w\");\n    if (!fp) return 1;\n    for (int i = 1; i <= 3; i++) fprintf(fp, \"5 x %d = %d\\n\", i, 5 * i);\n    fclose(fp);\n\n    fp = fopen(\"table.txt\", \"r\");\n    if (!fp) return 1;\n    char line[64];\n    while (fgets(line, sizeof(line), fp)) printf(\"%s\", line);\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "5 x 1 = 5\n5 x 2 = 10\n5 x 3 = 15",
      lineByLineExplanation = listOf(
        CLineExplanation("fopen(\"table.txt\", \"w\")", "Opens file for writing."),
        CLineExplanation("fprintf(fp, ...)", "Writes formatted multiplication rows directly to stream.")
      ),
      realWorldApplications = listOf("Exporting invoices, HTML/CSV reports, compiler assembly output"),
      commonErrors = listOf("Trying to call fprintf() on a file opened with \"r\""),
      practiceQuestions = listOf("Write squares 1..5 to a file and print it back."),
      mcq = CLessonMcq("Which mode creates a new empty file for writing if it does not exist, or truncates it if it does?", listOf("\"r\"", "\"w\"", "\"r+\"", "\"rb\""), 1, "\"w\" opens for writing from byte 0, creating or truncating.")
    ),
    CLesson(
      id = "c_a_36", number = 36, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "Appending Files",
      introduction = "Application logs and transaction ledgers must add new lines to the end without erasing history.",
      definition = "Appending files opens an existing file in \"a\" mode so every write automatically attaches at the end of the file.",
      detailedExplanation = "If the file does not yet exist, \"a\" creates it cleanly. Existing bytes stay completely untouched, and new writes always append at the end.",
      importantPoints = listOf(
        "\"a\" keeps previous data safe and writes strictly at end-of-file.",
        "\"a+\" enables reading from anywhere while appending writes at the end.",
        "Always close after appending to flush."
      ),
      syntax = "FILE *log = fopen(\"app.log\", \"a\");",
      exampleSummary = "Write an initial line with \"w\", append a second line with \"a\", and print both.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"log.txt\", \"w\");\n    if (!fp) return 1;\n    fprintf(fp, \"Event 1\\n\"); fclose(fp);\n\n    fp = fopen(\"log.txt\", \"a\");\n    if (!fp) return 1;\n    fprintf(fp, \"Event 2\\n\"); fclose(fp);\n\n    fp = fopen(\"log.txt\", \"r\");\n    char b[64];\n    while (fgets(b, sizeof(b), fp)) printf(\"%s\", b);\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "Event 1\nEvent 2",
      lineByLineExplanation = listOf(
        CLineExplanation("fopen(\"log.txt\", \"a\")", "Opens existing file at its tail without erasing Event 1."),
        CLineExplanation("fprintf(fp, \"Event 2\\n\");", "Adds Event 2 right after Event 1.")
      ),
      realWorldApplications = listOf("Audit logs, daily attendance ledgers, telemetry journals"),
      commonErrors = listOf("Using \"w\" instead of \"a\" and losing prior log history"),
      practiceQuestions = listOf("Append a 3rd event and confirm all 3 events remain intact."),
      mcq = CLessonMcq("Which file mode preserves existing content and adds new writes at the end?", listOf("\"w\"", "\"r\"", "\"a\"", "\"wb\""), 2, "\"a\" (append mode) preserves existing data and writes at EOF.")
    ),
    CLesson(
      id = "c_a_37", number = 37, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "fprintf()",
      introduction = "You already master printf()—writing formatted text into ANY file works identically!",
      definition = "int fprintf(FILE *fp, const char *format, ...) writes formatted integers, floats, strings, and delimiters directly into a file stream.",
      detailedExplanation = "The only extra argument is the destination FILE * pointer first. Passing stdout as the FILE * makes fprintf(stdout, ...) identical to printf(...).",
      importantPoints = listOf(
        "Takes FILE *fp as first argument, followed by printf-style format + args.",
        "Returns total characters written (or negative on error).",
        "fprintf(stderr, ...) writes unbuffered diagnostics to standard error."
      ),
      syntax = "fprintf(fp, \"ID=%d Name=%s\\n\", id, name);",
      exampleSummary = "Format structured CSV columns to a file using fprintf() and read them back.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"scores.csv\", \"w\");\n    if (!fp) return 1;\n    fprintf(fp, \"%s,%d\\n%s,%d\\n\", \"Asha\", 94, \"Ravi\", 87);\n    fclose(fp);\n\n    fp = fopen(\"scores.csv\", \"r\");\n    char line[64];\n    while (fgets(line, sizeof(line), fp)) printf(\"%s\", line);\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "Asha,94\nRavi,87",
      lineByLineExplanation = listOf(
        CLineExplanation("fprintf(fp, \"%s,%d\\n...\", ...)", "Formats both names and scores directly into scores.csv.")
      ),
      realWorldApplications = listOf("Writing CSV datasets, config files, stderr diagnostics"),
      commonErrors = listOf("Forgetting fp as first argument (writing fprintf(\"hi\") instead of fprintf(fp, \"hi\"))"),
      practiceQuestions = listOf("Format float values with %.2f into a file using fprintf()."),
      mcq = CLessonMcq("What is the first argument passed to fprintf()?", listOf("Format string", "FILE * stream pointer", "Buffer size", "Mode string"), 1, "fprintf(fp, format, ...) always takes the destination FILE * pointer first.")
    ),
    CLesson(
      id = "c_a_38", number = 38, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "fscanf()",
      introduction = "When a text file stores space-separated records like 'Arjun 92', fscanf() parses typed fields straight into variables.",
      definition = "int fscanf(FILE *fp, const char *format, ...) reads formatted tokens from a file stream and returns the count of successfully parsed items (or EOF).",
      detailedExplanation = "Always compare fscanf() return value against the number of items expected (e.g. while (fscanf(fp, \"%31s %d\", name, &score) == 2)) so loops stop cleanly at EOF or malformed lines.",
      importantPoints = listOf(
        "Returns count of fields matched (or EOF at end of stream).",
        "Include width specifiers like %31s to prevent buffer overflow.",
        "Whitespaces act as field separators automatically."
      ),
      syntax = "while (fscanf(fp, \"%31s %d\", name, &score) == 2) { ... }",
      exampleSummary = "Write space-separated records and parse them cleanly via fscanf().",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"marks.txt\", \"w\");\n    if (!fp) return 1;\n    fprintf(fp, \"Kiran 88\\nNeha 95\\n\"); fclose(fp);\n\n    fp = fopen(\"marks.txt\", \"r\");\n    char name[32]; int score;\n    while (fscanf(fp, \"%31s %d\", name, &score) == 2) {\n        printf(\"%s -> %d\\n\", name, score);\n    }\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "Kiran -> 88\nNeha -> 95",
      lineByLineExplanation = listOf(
        CLineExplanation("fscanf(fp, \"%31s %d\", name, &score) == 2", "Parses word + int cleanly until EOF.")
      ),
      realWorldApplications = listOf("Loading graph edge lists, word-score datasets, structured logs"),
      commonErrors = listOf("Passing name with & (&name) or forgetting & on scalar &score"),
      practiceQuestions = listOf("Sum all integer scores read from marks.txt using fscanf()."),
      mcq = CLessonMcq("What does fscanf(fp, \"%d %d\", &a, &b) return when both integers are read successfully?", listOf("0", "1", "2", "EOF"), 2, "fscanf returns the count of successfully matched and assigned fields (2).")
    ),
    CLesson(
      id = "c_a_39", number = 39, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "fgetc()",
      introduction = "Byte-level utilities like character counters and simple file copiers scan streams one character at a time.",
      definition = "int fgetc(FILE *fp) reads the next unsigned character from fp and returns it as an int, or returns EOF at end-of-file.",
      detailedExplanation = "Store the return value of fgetc() in an INT—never a char! Because EOF is -1 (outside unsigned char range 0..255), storing into char can confuse valid byte 0xFF with EOF on some architectures.",
      importantPoints = listOf(
        "Return type is int (specifically so EOF = -1 fits cleanly).",
        "Advances file cursor automatically by 1 byte.",
        "Great for counting characters, vowels, or lines cleanly."
      ),
      syntax = "int ch;\nwhile ((ch = fgetc(fp)) != EOF) { putchar(ch); }",
      exampleSummary = "Read a file character-by-character using fgetc() and count total characters.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"chars.txt\", \"w\");\n    if (!fp) return 1;\n    fputs(\"ABC\", fp); fclose(fp);\n\n    fp = fopen(\"chars.txt\", \"r\");\n    int ch, cnt = 0;\n    while ((ch = fgetc(fp)) != EOF) { cnt++; printf(\"[%c]\", ch); }\n    fclose(fp);\n    printf(\" Total=%d\\n\", cnt);\n    return 0;\n}",
      expectedOutput = "[A][B][C] Total=3",
      lineByLineExplanation = listOf(
        CLineExplanation("int ch;", "Uses int so EOF (-1) is never confused with a character byte."),
        CLineExplanation("while ((ch = fgetc(fp)) != EOF)", "Reads each byte until EOF.")
      ),
      realWorldApplications = listOf("Lexers/tokenizers, byte checksums, file copy loops"),
      commonErrors = listOf("Declaring char ch = fgetc(fp); instead of int ch"),
      practiceQuestions = listOf("Count how many 'a' or 'A' characters appear inside a file."),
      mcq = CLessonMcq("Why must the return value of fgetc(fp) be stored in an int variable instead of a char?", listOf("char cannot hold letters", "To distinguish all 256 byte values safely from negative EOF (-1)", "int prints faster", "fgetc returns double"), 1, "EOF (-1) needs a wider type than char so valid bytes aren't misread as EOF.")
    ),
    CLesson(
      id = "c_a_40", number = 40, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "fputc()",
      introduction = "Writing individual characters or encoding transformed bytes back to a file uses fputc().",
      definition = "int fputc(int ch, FILE *fp) writes a single character (converted to unsigned char) to stream fp and returns the character written or EOF on error.",
      detailedExplanation = "Notice argument order: character first, FILE * second! Pairs naturally with fgetc() for character-by-character filtering, encryption (XOR/Caesar cipher), or line-ending normalization.",
      importantPoints = listOf(
        "Order: fputc(ch, fp).",
        "Returns written character as int, or EOF if write fails.",
        "Useful for character stream transformations."
      ),
      syntax = "fputc('A', fp);",
      exampleSummary = "Write uppercase letters A-E one by one with fputc() and read them back.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"abc.txt\", \"w\");\n    if (!fp) return 1;\n    for (int ch = 'A'; ch <= 'E'; ch++) fputc(ch, fp);\n    fclose(fp);\n\n    fp = fopen(\"abc.txt\", \"r\");\n    int c; while ((c = fgetc(fp)) != EOF) putchar(c);\n    putchar('\\n'); fclose(fp);\n    return 0;\n}",
      expectedOutput = "ABCDE",
      lineByLineExplanation = listOf(
        CLineExplanation("fputc(ch, fp);", "Writes character ch ('A'..'E') onto the open stream.")
      ),
      realWorldApplications = listOf("File encryption/compression filters, ASCII stream writers"),
      commonErrors = listOf("Reversing arguments as fputc(fp, ch)"),
      practiceQuestions = listOf("Copy chars from one file to another converting lowercase to uppercase."),
      mcq = CLessonMcq("What is the correct argument order for fputc()?", listOf("fputc(fp, ch)", "fputc(ch, fp)", "fputc(fp, ch, 1)", "fputc(ch)"), 1, "Both fputc(ch, fp) and fputs(str, fp) take data first and FILE * second.")
    ),
    CLesson(
      id = "c_a_41", number = 41, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "fgets()",
      introduction = "Reading whole lines safely without buffer overflow bugs is essential for real C tools.",
      definition = "char *fgets(char *buf, int n, FILE *fp) reads at most n - 1 characters from fp until a newline '\\n' or EOF, and appends '\\0'.",
      detailedExplanation = "Unlike deprecated gets(), fgets() knows your buffer size and stops before overflowing. It preserves '\\n' if present in the buffer; returns buf on success or NULL on EOF/error.",
      importantPoints = listOf(
        "Reads up to n - 1 characters leaving room for '\\0'.",
        "Includes '\\n' inside buf when newline fits.",
        "Works identically for stdin and disk FILE * streams."
      ),
      syntax = "char line[128];\nif (fgets(line, sizeof(line), fp) != NULL) { ... }",
      exampleSummary = "Read a line from file with fgets(), strip its trailing newline, and print length.",
      workingProgram = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    FILE *fp = fopen(\"line_io.txt\", \"w\");\n    fputs(\"Safe Line Input\\n\", fp); fclose(fp);\n\n    fp = fopen(\"line_io.txt\", \"r\");\n    char line[64];\n    if (fgets(line, sizeof(line), fp) != NULL) {\n        line[strcspn(line, \"\\n\")] = '\\0';\n        printf(\"[%s] len=%zu\\n\", line, strlen(line));\n    }\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "[Safe Line Input] len=15",
      lineByLineExplanation = listOf(
        CLineExplanation("fgets(line, sizeof(line), fp)", "Bounded read preventing stack buffer overflow."),
        CLineExplanation("strcspn(line, \"\\n\")", "Replaces trailing newline cleanly with '\\0'.")
      ),
      realWorldApplications = listOf("Line-oriented text parsers, CSV row readers"),
      commonErrors = listOf("Forgetting fgets() keeps '\\n' at the end of the string"),
      practiceQuestions = listOf("Read lines with fgets() and print only non-empty lines."),
      mcq = CLessonMcq("If buf has size 10, at most how many characters does fgets(buf, 10, fp) read into buf?", listOf("10", "9", "8", "Unlimited"), 1, "fgets reads at most n - 1 (9) characters so the 10th byte holds '\\0'.")
    ),
    CLesson(
      id = "c_a_42", number = 42, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "fputs()",
      introduction = "When you already have a finished string and don't need printf formatting overhead, fputs() is cleaner and safer.",
      definition = "int fputs(const char *str, FILE *fp) writes the null-terminated string str to fp without appending an extra newline.",
      detailedExplanation = "Note an important difference from puts(): puts() adds '\\n' automatically; fputs() writes ONLY the exact characters in str. Also fputs avoids format-string bugs when printing arbitrary user text.",
      importantPoints = listOf(
        "Does NOT automatically append '\\n' (unlike puts).",
        "Safer than fprintf(fp, userStr) when userStr could contain '%'.",
        "Returns non-negative on success, EOF on error."
      ),
      syntax = "fputs(\"Line one\\n\", fp);",
      exampleSummary = "Demonstrate fputs() writing two strings sequentially without implicit newlines.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"fputs_demo.txt\", \"w\");\n    if (!fp) return 1;\n    fputs(\"Hello \", fp);\n    fputs(\"World!\\n\", fp);\n    fclose(fp);\n\n    fp = fopen(\"fputs_demo.txt\", \"r\");\n    char out[40];\n    if (fgets(out, sizeof(out), fp)) printf(\"%s\", out);\n    fclose(fp);\n    return 0;\n}",
      expectedOutput = "Hello World!",
      lineByLineExplanation = listOf(
        CLineExplanation("fputs(\"Hello \", fp);", "Writes \"Hello \" without adding any newline."),
        CLineExplanation("fputs(\"World!\\n\", fp);", "Appends \"World!\\n\" immediately after.")
      ),
      realWorldApplications = listOf("Writing literal text headers, safe unformatted log output"),
      commonErrors = listOf("Expecting fputs() to automatically insert '\\n' like puts() does"),
      practiceQuestions = listOf("Contrast puts(s) vs fputs(s, stdout)."),
      mcq = CLessonMcq("How does fputs(\"Hi\", stdout) differ from puts(\"Hi\")?", listOf("puts reverses text", "fputs does NOT automatically print a trailing newline '\\n'", "fputs skips spaces", "No difference"), 1, "puts appends '\\n' automatically while fputs writes exact string characters only.")
    ),
    CLesson(
      id = "c_a_43", number = 43, level = CLevel.ADVANCED, sectionTag = "File Handling",
      topicName = "Binary File Handling",
      introduction = "Storing structs, images, or large numeric arrays as raw memory bytes is compact and much faster than parsing decimal text.",
      definition = "Binary file handling reads and writes raw byte blocks using \"wb\"/\"rb\" modes alongside fread() and fwrite().",
      detailedExplanation = "fwrite(ptr, elementSize, count, fp) dumps count structs straight from memory to disk; fread(ptr, elementSize, count, fp) loads them straight back in O(1) parsing time! Use fseek()/ftell() for random-access byte offsets.",
      importantPoints = listOf(
        "Always include 'b' in mode strings: \"wb\", \"rb\", \"ab\".",
        "fread() and fwrite() return the number of elements transferred.",
        "Avoid writing raw pointer fields inside binary structs (save values, not addresses!)."
      ),
      syntax = "fwrite(&rec, sizeof(rec), 1, fp);\nfread(&rec, sizeof(rec), 1, fp);",
      exampleSummary = "Serialize an array of 2 structs to data.bin with fwrite() and read back with fread().",
      workingProgram = "#include <stdio.h>\n\ntypedef struct { int id; double gpa; } Student;\n\nint main(void) {\n    Student out[2] = {{1, 8.9}, {2, 9.4}}, in[2];\n    FILE *fp = fopen(\"data.bin\", \"wb\");\n    if (!fp) return 1;\n    fwrite(out, sizeof(Student), 2, fp);\n    fclose(fp);\n\n    fp = fopen(\"data.bin\", \"rb\");\n    if (!fp) return 1;\n    size_t n = fread(in, sizeof(Student), 2, fp);\n    fclose(fp);\n    printf(\"Loaded %zu: #%d=%.1f, #%d=%.1f\\n\", n, in[0].id, in[0].gpa, in[1].id, in[1].gpa);\n    return 0;\n}",
      expectedOutput = "Loaded 2: #1=8.9, #2=9.4",
      lineByLineExplanation = listOf(
        CLineExplanation("fwrite(out, sizeof(Student), 2, fp);", "Writes raw bytes of both structs directly to data.bin."),
        CLineExplanation("fread(in, sizeof(Student), 2, fp);", "Reads exact binary records back into in[].")
      ),
      realWorldApplications = listOf("SQLite database pages, game save files, audio/image codecs"),
      commonErrors = listOf("Saving a struct containing a char *name pointer—only the useless RAM address gets saved instead of the text!"),
      practiceQuestions = listOf("Modify Student to use char name[20] directly inside the struct and test binary roundtrip."),
      mcq = CLessonMcq("Which pair of <stdio.h> functions reads and writes raw struct blocks cleanly to binary files?", listOf("fscanf & fprintf", "fgets & fputs", "fread & fwrite", "fgetc & fputc"), 2, "fread() and fwrite() transfer raw byte blocks of any size.")
    ),
    CLesson(
      id = "c_a_44", number = 44, level = CLevel.ADVANCED, sectionTag = "System & Stdlib",
      topicName = "Command Line Arguments",
      introduction = "Tools like 'gcc main.c -o app' receive options straight from the terminal when launched.",
      definition = "Command-line arguments arrive via int main(int argc, char *argv[]) where argc is the argument count and argv holds C-string arguments.",
      detailedExplanation = "argv[0] is always the program name/path; user arguments occupy argv[1] through argv[argc - 1], and argv[argc] is guaranteed NULL. Convert numeric text arguments via atoi() or strtol().",
      importantPoints = listOf(
        "argc >= 1 (includes executable name at argv[0]).",
        "Check argc >= requiredCount before indexing argv[i].",
        "Use strtol() or atoi() to parse numeric CLI flags."
      ),
      syntax = "int main(int argc, char *argv[]) {\n    for (int i = 0; i < argc; i++) puts(argv[i]);\n}",
      exampleSummary = "Inspect argc and safely handle optional argv[1] fallback.",
      workingProgram = "#include <stdio.h>\n\nint main(int argc, char *argv[]) {\n    printf(\"argc >= 1? %s\\n\", argc >= 1 ? \"YES\" : \"NO\");\n    const char *mode = (argc > 1) ? argv[1] : \"default\";\n    printf(\"Active mode: %s\\n\", mode);\n    return 0;\n}",
      expectedOutput = "argc >= 1? YES\nActive mode: default",
      lineByLineExplanation = listOf(
        CLineExplanation("int argc, char *argv[]", "Standard entry point receiving command-line count and strings."),
        CLineExplanation("(argc > 1) ? argv[1] : \"default\"", "Safely checks argc before reading argv[1].")
      ),
      realWorldApplications = listOf("CLI utilities (ls, git, gcc), batch automation scripts"),
      commonErrors = listOf("Reading argv[1] directly when argc == 1 (NULL dereference crash)"),
      practiceQuestions = listOf("Explain what argv[0] holds when a compiled C binary starts."),
      mcq = CLessonMcq("In int main(int argc, char *argv[]), what does argv[0] normally contain?", listOf("First numeric argument", "Program name / executable path", "NULL", "Total count"), 1, "argv[0] holds the executable invocation name; user arguments start at argv[1].")
    ),
    CLesson(
      id = "c_a_45", number = 45, level = CLevel.ADVANCED, sectionTag = "System & Stdlib",
      topicName = "Error Handling",
      introduction = "C has no try/catch exceptions—robust C code detects failures via return values, NULL checks, and errno.",
      definition = "Error handling in C checks function return status (NULL, -1, EOF) and inspects global errno alongside strerror()/perror() from <errno.h>/<string.h>.",
      detailedExplanation = "When a system/library function like fopen() or strtol() fails, it sets errno (thread-local error code) and returns a sentinel error value. Use stderr for printing diagnostic messages cleanly.",
      importantPoints = listOf(
        "Check errno ONLY immediately after a function reports an error.",
        "perror(\"prefix\") prints \"prefix: <OS error text>\" to stderr.",
        "strerror(errno) returns the human-readable error message string."
      ),
      syntax = "#include <errno.h>\nif (!fp) { perror(\"File open failed\"); return 1; }",
      exampleSummary = "Reset errno = 0, trigger a missing file open failure, and inspect strerror(errno).",
      workingProgram = "#include <stdio.h>\n#include <errno.h>\n#include <string.h>\n\nint main(void) {\n    errno = 0;\n    FILE *fp = fopen(\"no_such_file_999.txt\", \"r\");\n    if (!fp) {\n        printf(\"Error detected (%d): %s\\n\", errno != 0, strerror(errno));\n    }\n    return 0;\n}",
      expectedOutput = "Error detected (1): No such file or directory",
      lineByLineExplanation = listOf(
        CLineExplanation("errno = 0;", "Clears previous error code cleanly before call."),
        CLineExplanation("strerror(errno)", "Translates numeric OS error code into readable text.")
      ),
      realWorldApplications = listOf("Graceful recovery in file servers, network sockets, CLI utilities"),
      commonErrors = listOf("Ignoring return codes of fopen()/malloc()/scanf()"),
      practiceQuestions = listOf("Write a safe non-zero exit path returning 1 when a required file cannot open."),
      mcq = CLessonMcq("Which <stdio.h> function automatically prints your message plus the current errno description to stderr?", listOf("printf()", "perror()", "fputs()", "abort()"), 1, "perror(\"msg\") outputs msg followed by strerror(errno) to stderr.")
    ),
    CLesson(
      id = "c_a_46", number = 46, level = CLevel.ADVANCED, sectionTag = "System & Stdlib",
      topicName = "Standard Library Functions",
      introduction = "Knowing C's built-in library saves reinventing sorting, math, character classification, and time.",
      definition = "The C Standard Library supplies battle-tested routines across <stdio.h>, <stdlib.h>, <string.h>, <math.h>, <ctype.h>, and <time.h>.",
      detailedExplanation = "Examples include qsort() & bsearch() & abs() in <stdlib.h>, sqrt() & pow() in <math.h>, isalpha() & isdigit() in <ctype.h>, and time()/difftime() in <time.h>.",
      importantPoints = listOf(
        "abs() handles int; fabs() handles double (from <math.h>).",
        "qsort() sorts arrays of any type via a comparator.",
        "Always include the matching header so prototypes are known."
      ),
      syntax = "qsort(arr, n, sizeof(arr[0]), cmp);",
      exampleSummary = "Combine <stdlib.h> abs/qsort and <ctype.h> isdigit in one compact demo.",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n#include <ctype.h>\n\nint cmp(const void *a, const void *b) { return (*(const int *)a - *(const int *)b); }\n\nint main(void) {\n    int a[] = {30, 5, 18};\n    qsort(a, 3, sizeof(int), cmp);\n    printf(\"Sorted: %d %d %d | abs(-9)=%d | isdigit('7')=%d\\n\", a[0], a[1], a[2], abs(-9), isdigit('7') != 0);\n    return 0;\n}",
      expectedOutput = "Sorted: 5 18 30 | abs(-9)=9 | isdigit('7')=1",
      lineByLineExplanation = listOf(
        CLineExplanation("qsort(a, 3, sizeof(int), cmp);", "Sorts array in-place using standard library."),
        CLineExplanation("abs(-9), isdigit('7')", "Uses standard numeric and character helpers.")
      ),
      realWorldApplications = listOf("Fast sorting/searching, text parsers, scientific computing"),
      commonErrors = listOf("Using abs() on floating-point values (truncates decimals—use fabs() instead)"),
      practiceQuestions = listOf("Test bsearch() on sorted array {5, 18, 30} after qsort()."),
      mcq = CLessonMcq("Which standard header provides qsort(), malloc(), and atoi()?", listOf("<stdio.h>", "<stdlib.h>", "<ctype.h>", "<math.h>"), 1, "<stdlib.h> declares general utilities including qsort, malloc, free, and atoi.")
    ),
    CLesson(
      id = "c_a_47", number = 47, level = CLevel.ADVANCED, sectionTag = "System & Stdlib",
      topicName = "Memory Management",
      introduction = "Understanding Stack vs Heap, alignment, leaks, and ownership keeps C programs crash-free.",
      definition = "Memory management covers organizing Text (code), Data/BSS (globals/statics), Stack (automatic locals), and Heap (malloc/free), while eliminating leaks and dangling pointers.",
      detailedExplanation = "Establish clear ownership: every function that calls malloc() should document who calls free(). Prefer valgrind or AddressSanitizer (-fsanitize=address) during development to catch leaks and out-of-bounds bugs immediately.",
      importantPoints = listOf(
        "Avoid memory leaks: always free dynamically allocated objects.",
        "Avoid dangling pointers: set pointers to NULL after free().",
        "Avoid buffer overflows: track capacity n alongside every buffer pointer."
      ),
      syntax = "memset(buf, 0, sizeof(buf)); // <string.h>",
      exampleSummary = "Demonstrate clean create/destroy ownership wrapper functions alongside memset().",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n#include <string.h>\n\nint* createZeroBuf(size_t n) { return (int *)calloc(n, sizeof(int)); }\nvoid destroyBuf(int **p) { if (p && *p) { free(*p); *p = NULL; } }\n\nint main(void) {\n    int *data = createZeroBuf(3);\n    if (!data) return 1;\n    data[1] = 77;\n    printf(\"%d %d %d\\n\", data[0], data[1], data[2]);\n    destroyBuf(&data);\n    printf(\"After destroy NULL? %s\\n\", data == NULL ? \"YES\" : \"NO\");\n    return 0;\n}",
      expectedOutput = "0 77 0\nAfter destroy NULL? YES",
      lineByLineExplanation = listOf(
        CLineExplanation("destroyBuf(&data);", "Frees heap buffer and automatically sets caller pointer to NULL.")
      ),
      realWorldApplications = listOf("High-uptime daemons, OS kernels, game asset managers"),
      commonErrors = listOf("Reassigning pointer to new malloc without freeing the previous block first"),
      practiceQuestions = listOf("Name the 4 main memory segments of a running C process."),
      mcq = CLessonMcq("Which pattern prevents BOTH memory leaks and dangling pointers cleanly?", listOf("Never free heap memory", "Pair every malloc with free() and immediately set pointer = NULL", "Put everything in globals", "Use register on heap pointers"), 1, "Releasing with free() stops leaks and zeroing the pointer to NULL avoids dangling use-after-free.")
    ),
    CLesson(
      id = "c_a_48", number = 48, level = CLevel.ADVANCED, sectionTag = "Data Structures",
      topicName = "Data Structures Using C",
      introduction = "Arrays aren't always ideal when insertions happen everywhere or capacity keeps changing.",
      definition = "Data structures organize information in memory (Linear: Arrays, Linked Lists, Stacks, Queues; Non-Linear: Trees, Graphs, Hash Tables) for efficient operations.",
      detailedExplanation = "In C, structs + pointers form the building blocks of almost every data structure: self-referential structs define linked-list and tree nodes allocated cleanly on the heap.",
      importantPoints = listOf(
        "Array: O(1) index access, O(n) middle insert/delete.",
        "Linked List: O(1) insert/delete at known node, O(n) search.",
        "Stack (LIFO) and Queue (FIFO) restrict access to specific ends cleanly."
      ),
      syntax = "struct Node { int value; struct Node *next; };",
      exampleSummary = "Link two struct Node instances together manually and traverse them.",
      workingProgram = "#include <stdio.h>\n\nstruct Node { int val; struct Node *next; };\n\nint main(void) {\n    struct Node b = {20, NULL};\n    struct Node a = {10, &b};\n    for (struct Node *cur = &a; cur != NULL; cur = cur->next) {\n        printf(\"%d \", cur->val);\n    }\n    printf(\"\\n\");\n    return 0;\n}",
      expectedOutput = "10 20 ",
      lineByLineExplanation = listOf(
        CLineExplanation("struct Node { int val; struct Node *next; };", "Self-referential struct pointing to next Node."),
        CLineExplanation("cur = cur->next", "Advances traversal pointer from node a to node b.")
      ),
      realWorldApplications = listOf("OS task queues, browser history stacks, filesystem B-trees"),
      commonErrors = listOf("Trying to embed 'struct Node next;' by value instead of pointer 'struct Node *next;' (infinite size!)"),
      practiceQuestions = listOf("Why must the link inside struct Node be a pointer instead of a direct struct value?"),
      mcq = CLessonMcq("Why must a self-referential struct Node contain struct Node *next rather than struct Node next?", listOf("Pointers print nicer", "Direct value embedding would cause infinite recursive struct size", "C forbids multiple structs", "Only arrays allow value embedding"), 1, "A struct cannot contain a complete instance of itself because its size would be infinite.")
    ),
    CLesson(
      id = "c_a_49", number = 49, level = CLevel.ADVANCED, sectionTag = "Data Structures",
      topicName = "Linked Lists",
      introduction = "A dynamic chain of heap nodes can grow or shrink effortlessly one node at a time.",
      definition = "A singly linked list is a dynamic linear collection of heap nodes where each node stores data and a next pointer to the succeeding node.",
      detailedExplanation = "Inserting or deleting at the head runs in O(1) by updating head pointers—no element shifting required. Always free every node sequentially from head to NULL before exiting.",
      importantPoints = listOf(
        "Final node's next pointer MUST be NULL.",
        "Insert at front runs in O(1) time.",
        "Free nodes by saving next in a temp pointer before free(cur)."
      ),
      syntax = "struct Node *n = malloc(sizeof(struct Node));\nn->data = val; n->next = head; head = n;",
      exampleSummary = "Build a 3-node heap singly linked list, print it, and free every node.",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n\ntypedef struct Node { int data; struct Node *next; } Node;\n\nNode* pushFront(Node *head, int v) {\n    Node *n = (Node *)malloc(sizeof(Node));\n    if (!n) return head;\n    n->data = v; n->next = head;\n    return n;\n}\n\nint main(void) {\n    Node *head = NULL;\n    head = pushFront(head, 30); head = pushFront(head, 20); head = pushFront(head, 10);\n    for (Node *c = head; c; c = c->next) printf(\"%d%s\", c->data, c->next ? \" -> \" : \" -> NULL\\n\");\n    while (head) { Node *t = head; head = head->next; free(t); }\n    return 0;\n}",
      expectedOutput = "10 -> 20 -> 30 -> NULL",
      lineByLineExplanation = listOf(
        CLineExplanation("n->next = head;", "Links new node ahead of current list head."),
        CLineExplanation("while (head) { Node *t = head; head = head->next; free(t); }", "Frees all heap nodes safely without reading freed memory.")
      ),
      realWorldApplications = listOf("Dynamic playlists, OS process chains, LRU cache lists"),
      commonErrors = listOf("Writing free(head); head = head->next; (reads freed node's next pointer!)"),
      practiceQuestions = listOf("Add a function that counts total nodes in the linked list."),
      mcq = CLessonMcq("What is the time complexity of inserting a new node at the head of a singly linked list?", listOf("O(1)", "O(log n)", "O(n)", "O(n^2)"), 0, "Head insertion only rewires one pointer and updates head in constant O(1) time.")
    ),
    CLesson(
      id = "c_a_50", number = 50, level = CLevel.ADVANCED, sectionTag = "Data Structures",
      topicName = "Stack",
      introduction = "Function call frames, browser Back buttons, and Undo/Redo history all follow Last-In, First-Out order.",
      definition = "A stack is a linear LIFO (Last-In, First-Out) data structure supporting push (insert top), pop (remove top), and peek (inspect top) in O(1).",
      detailedExplanation = "An array-based stack uses an index 'top' starting at -1 (empty). Check overflow (top == CAP - 1) before push and underflow (top == -1) before pop.",
      importantPoints = listOf(
        "LIFO: most recently pushed element pops first.",
        "top = -1 represents an empty stack.",
        "Powers expression evaluation, balanced parentheses checks, and recursion."
      ),
      syntax = "st[++top] = value; // push\nint x = st[top--]; // pop",
      exampleSummary = "Push 10, 20, 30 onto an array stack and pop twice to observe LIFO order.",
      workingProgram = "#include <stdio.h>\n#define CAP 8\n\nint main(void) {\n    int st[CAP], top = -1;\n    st[++top] = 10; st[++top] = 20; st[++top] = 30;\n    printf(\"Pop1=%d Pop2=%d TopNow=%d\\n\", st[top], st[top - 1], st[top - 2]);\n    top -= 2;\n    printf(\"Current top index=%d val=%d\\n\", top, st[top]);\n    return 0;\n}",
      expectedOutput = "Pop1=30 Pop2=20 TopNow=10\nCurrent top index=0 val=10",
      lineByLineExplanation = listOf(
        CLineExplanation("st[++top] = 10;", "Increments top from -1 to 0, then stores 10."),
        CLineExplanation("Pop1=30 Pop2=20", "Last element pushed (30) comes off first.")
      ),
      realWorldApplications = listOf("Undo/Redo stacks, compiler bracket matching, CPU call stack"),
      commonErrors = listOf("Popping when top == -1 (underflow) or pushing past CAP - 1 (overflow)"),
      practiceQuestions = listOf("Write safe push(int v) and pop(int *out) helpers checking capacity bounds."),
      mcq = CLessonMcq("Which principle governs Stack push and pop ordering?", listOf("FIFO", "LIFO (Last-In, First-Out)", "Priority First", "Random Access"), 1, "Stacks always pop the most recently pushed item first (LIFO).")
    ),
    CLesson(
      id = "c_a_51", number = 51, level = CLevel.ADVANCED, sectionTag = "Data Structures",
      topicName = "Queue",
      introduction = "Print jobs, customer ticket lines, and BFS graph traversal serve items in fair arrival order.",
      definition = "A queue is a linear FIFO (First-In, First-Out) data structure where elements enqueue at rear and dequeue from front in O(1).",
      detailedExplanation = "A circular buffer array avoids wasted space after dequeues by wrapping front and rear indices via '(idx + 1) % CAP' and tracking element count.",
      importantPoints = listOf(
        "FIFO: earliest enqueued element dequeues first.",
        "Circular modulo wrapping prevents false-full queue arrays.",
        "Essential in OS CPU scheduling, BFS, and producer-consumer pipes."
      ),
      syntax = "q[rear] = val; rear = (rear + 1) % CAP; cnt++;",
      exampleSummary = "Enqueue 3 items into a circular queue, dequeue one, and inspect the new front.",
      workingProgram = "#include <stdio.h>\n#define CAP 4\n\nint main(void) {\n    int q[CAP], front = 0, rear = 0, cnt = 0;\n    q[rear] = 10; rear = (rear + 1) % CAP; cnt++;\n    q[rear] = 20; rear = (rear + 1) % CAP; cnt++;\n    q[rear] = 30; rear = (rear + 1) % CAP; cnt++;\n    int firstOut = q[front]; front = (front + 1) % CAP; cnt--;\n    printf(\"Dequeued=%d NewFront=%d Remaining=%d\\n\", firstOut, q[front], cnt);\n    return 0;\n}",
      expectedOutput = "Dequeued=10 NewFront=20 Remaining=2",
      lineByLineExplanation = listOf(
        CLineExplanation("rear = (rear + 1) % CAP;", "Wraps rear smoothly back to index 0 at array end."),
        CLineExplanation("Dequeued=10", "First inserted item (10) leaves first.")
      ),
      realWorldApplications = listOf("Printer spoolers, Breadth-First Search, network packet buffers"),
      commonErrors = listOf("Failing to check cnt == CAP before enqueue or cnt == 0 before dequeue"),
      practiceQuestions = listOf("Wrap enqueue and dequeue into reusable functions returning 1 on success and 0 when full/empty."),
      mcq = CLessonMcq("Why is a circular array preferred over a plain linear array for fixed-size Queues?", listOf("Uses double RAM", "Reuses freed front slots cleanly via modulo wrap without shifting elements", "Converts queue to stack", "Required by stdio.h"), 1, "Circular wrap reuses dequeued slots in O(1) without O(n) array shifting.")
    ),
    CLesson(
      id = "c_a_52", number = 52, level = CLevel.ADVANCED, sectionTag = "Algorithms",
      topicName = "Searching Algorithms",
      introduction = "Picking the right search strategy can speed up lookups from millions of steps down to twenty!",
      definition = "Searching algorithms locate target keys inside data collections—primarily Linear Search O(n) and Binary Search O(log n).",
      detailedExplanation = "Linear search scans sequentially and needs no sorting. Binary search inspects mid = lo + (hi - lo) / 2 inside sorted arrays to cut the search space in half each iteration. Note: lo + (hi - lo) / 2 prevents integer overflow compared to (lo + hi) / 2.",
      importantPoints = listOf(
        "Linear Search: O(n), works on unsorted or sorted arrays.",
        "Binary Search: O(log n), requires sorted arrays.",
        "Always write mid = lo + (hi - lo) / 2 cleanly."
      ),
      syntax = "int mid = lo + (hi - lo) / 2;",
      exampleSummary = "Implement Binary Search to locate a target inside a sorted array and report steps.",
      workingProgram = "#include <stdio.h>\n\nint binarySearch(const int a[], int n, int key) {\n    int lo = 0, hi = n - 1;\n    while (lo <= hi) {\n        int mid = lo + (hi - lo) / 2;\n        if (a[mid] == key) return mid;\n        if (a[mid] < key) lo = mid + 1; else hi = mid - 1;\n    }\n    return -1;\n}\n\nint main(void) {\n    int arr[] = {3, 9, 14, 22, 35, 48, 61};\n    printf(\"Index(35)=%d Index(50)=%d\\n\", binarySearch(arr, 7, 35), binarySearch(arr, 7, 50));\n    return 0;\n}",
      expectedOutput = "Index(35)=4 Index(50)=-1",
      lineByLineExplanation = listOf(
        CLineExplanation("int mid = lo + (hi - lo) / 2;", "Overflow-safe midpoint calculation."),
        CLineExplanation("lo = mid + 1; else hi = mid - 1;", "Eliminates half the range every loop.")
      ),
      realWorldApplications = listOf("Database B-tree index lookups, dictionary word lookup"),
      commonErrors = listOf("Writing while (lo < hi) and skipping a match when lo == hi"),
      practiceQuestions = listOf("Count how many comparisons binarySearch makes vs linearSearch on 1,024 sorted elements."),
      mcq = CLessonMcq("Roughly how many comparisons does Binary Search need at most for 1,024 sorted items?", listOf("512", "100", "10 to 11", "1024"), 2, "log2(1024) = 10 halvings!")
    ),
    CLesson(
      id = "c_a_53", number = 53, level = CLevel.ADVANCED, sectionTag = "Algorithms",
      topicName = "Sorting Algorithms",
      introduction = "Different sorting algorithms trade code simplicity, memory usage, stability, and speed.",
      definition = "Sorting algorithms arrange elements in order—including O(n^2) Selection/Insertion/Bubble sorts and O(n log n) Merge Sort, Quick Sort, and standard qsort().",
      detailedExplanation = "Selection Sort finds the minimum element each pass and swaps it into position i, minimizing total swaps. Insertion Sort excels on small or nearly sorted arrays. Merge Sort guarantees O(n log n) worst-case stability.",
      importantPoints = listOf(
        "Selection & Insertion Sort: O(n^2), O(1) extra RAM.",
        "Merge Sort: O(n log n) guaranteed, stable, O(n) extra RAM.",
        "Quick Sort / qsort(): fast in-place O(n log n) average."
      ),
      syntax = "if (a[j] < a[minIdx]) minIdx = j;",
      exampleSummary = "Sort an array using Selection Sort cleanly in ascending order.",
      workingProgram = "#include <stdio.h>\n\nvoid selectionSort(int a[], int n) {\n    for (int i = 0; i < n - 1; i++) {\n        int minIdx = i;\n        for (int j = i + 1; j < n; j++) if (a[j] < a[minIdx]) minIdx = j;\n        int t = a[i]; a[i] = a[minIdx]; a[minIdx] = t;\n    }\n}\n\nint main(void) {\n    int a[] = {29, 10, 14, 37, 13};\n    selectionSort(a, 5);\n    for (int i = 0; i < 5; i++) printf(\"%s%d\", i ? \" \" : \"\", a[i]);\n    printf(\"\\n\");\n    return 0;\n}",
      expectedOutput = "10 13 14 29 37",
      lineByLineExplanation = listOf(
        CLineExplanation("if (a[j] < a[minIdx]) minIdx = j;", "Locates smallest element index in unsorted suffix."),
        CLineExplanation("int t = a[i]; ...", "Places smallest item at slot i with just 1 swap per outer pass.")
      ),
      realWorldApplications = listOf("Ranking leaderboards, deduplication pipelines, interval scheduling"),
      commonErrors = listOf("Starting inner loop j at 0 instead of i + 1 in Selection Sort"),
      practiceQuestions = listOf("Write Insertion Sort and compare its swaps on an already-sorted array."),
      mcq = CLessonMcq("Which sorting algorithm guarantees O(n log n) time even in the worst case?", listOf("Bubble Sort", "Selection Sort", "Merge Sort", "Insertion Sort"), 2, "Merge Sort always divides in half and merges linearly in O(n log n) time.")
    ),
    CLesson(
      id = "c_a_54", number = 54, level = CLevel.ADVANCED, sectionTag = "Algorithms",
      topicName = "Time Complexity Basics",
      introduction = "Why does one solution finish in 10 milliseconds for N = 1,000,000 while another hangs for hours?",
      definition = "Time complexity measures how an algorithm's operation count grows relative to input size n using Big-O notation.",
      detailedExplanation = "Common classes from fastest to slowest: O(1) constant (array index), O(log n) logarithmic (binary search), O(n) linear (single loop), O(n log n) linearithmic (merge/quicksort), O(n^2) quadratic (nested loops). Always analyze loops and dominant terms.",
      importantPoints = listOf(
        "Drop constant multipliers: 5n + 10 simplifies to O(n).",
        "Two sequential O(n) loops remain O(n), whereas nested O(n) loops multiply to O(n^2).",
        "Space complexity similarly tracks extra memory allocated vs input size n."
      ),
      syntax = "// O(1) arithmetic sum formula vs O(n) loop:\nlong long sum = (long long)n * (n + 1) / 2;",
      exampleSummary = "Compare an O(n) loop vs O(1) Gauss formula for computing 1 + 2 + ... + n.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    long long n = 1000;\n    long long loopSum = 0;\n    for (long long i = 1; i <= n; i++) loopSum += i; // O(n)\n    long long fastSum = n * (n + 1) / 2;               // O(1)\n    printf(\"O(n)=%lld O(1)=%lld\\n\", loopSum, fastSum);\n    return 0;\n}",
      expectedOutput = "O(n)=500500 O(1)=500500",
      lineByLineExplanation = listOf(
        CLineExplanation("for (long long i = 1; i <= n; i++)", "Scales linearly with n: O(n)."),
        CLineExplanation("n * (n + 1) / 2", "Runs in constant 3 arithmetic operations regardless of n: O(1).")
      ),
      realWorldApplications = listOf("Technical interviews, competitive programming, latency-critical backend services"),
      commonErrors = listOf("Assuming nested loops over fixed small sizes like 5 are O(n^2) when size is constant O(1)"),
      practiceQuestions = listOf("Determine Big-O complexity of printing all pairs (i, j) where 0 <= i < j < n."),
      mcq = CLessonMcq("Which Big-O time complexity is fastest as input size n grows toward 10,000,000?", listOf("O(n^2)", "O(n log n)", "O(n)", "O(log n)"), 3, "O(log n) grows slowest—taking ~24 steps for 10 million items.")
    )
  )
}
