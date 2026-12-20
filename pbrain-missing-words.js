// PBrain Mind Fresh Zone — "Find the Missing Words" Interactive Game (Web Companion Parity)
// 13 Subjects x 4 Difficulty Tiers = 52 Progressive Levels (208 Globally Unique Words & Sentences)
const PBrainMissingWords = (() => {
  const STORAGE_KEY = "pbrain_missing_words_v1";

  const DIFFICULTIES = [
    { id: "BEGINNER", label: "Beginner", gridSize: 5, basePoints: 100 },
    { id: "INTERMEDIATE", label: "Intermediate", gridSize: 6, basePoints: 150 },
    { id: "ADVANCED", label: "Advanced", gridSize: 7, basePoints: 220 },
    { id: "EXPERT", label: "Expert", gridSize: 7, basePoints: 300 }
  ];

  const SUBJECTS = [
    { id: "C", name: "C", shortLabel: "C", accent: "#2563EB" },
    { id: "CPP", name: "C++", shortLabel: "C++", accent: "#7C3AED" },
    { id: "JAVA", name: "Java", shortLabel: "Java", accent: "#D97706" },
    { id: "PYTHON", name: "Python", shortLabel: "Py", accent: "#059669" },
    { id: "HTML", name: "HTML", shortLabel: "HTML", accent: "#E11D48" },
    { id: "CSS", name: "CSS", shortLabel: "CSS", accent: "#0284C7" },
    { id: "JAVASCRIPT", name: "JavaScript", shortLabel: "JS", accent: "#CA8A04" },
    { id: "R", name: "R", shortLabel: "R", accent: "#0369A1" },
    { id: "SQL", name: "SQL", shortLabel: "SQL", accent: "#0F766E" },
    { id: "DSA", name: "DSA", shortLabel: "DSA", accent: "#0D9488" },
    { id: "LINUX", name: "Linux", shortLabel: "CLI", accent: "#334155" },
    { id: "AI", name: "AI", shortLabel: "AI", accent: "#6366F1" },
    { id: "ML", name: "Machine Learning", shortLabel: "ML", accent: "#9333EA" }
  ];

  const DIRECTIONS = [
    { id: "HORIZONTAL", dr: 0, dc: 1, label: "left to right" },
    { id: "VERTICAL", dr: 1, dc: 0, label: "top to bottom" },
    { id: "DIAGONAL_DOWN", dr: 1, dc: 1, label: "diagonally down-right" },
    { id: "DIAGONAL_UP", dr: -1, dc: 1, label: "diagonally up-right" }
  ];

  const ALL_ENTRIES = [
  {
    "id": "mw_c_beginner_1",
    "subject": "C",
    "difficulty": "BEGINNER",
    "sentence": "EVERY C PROGRAM STARTS EXECUTION IN THE _____ FUNCTION.",
    "word": "MAIN",
    "hint": "Entry point function returning int."
  },
  {
    "id": "mw_c_beginner_2",
    "subject": "C",
    "difficulty": "BEGINNER",
    "sentence": "USE THE _____ KEYWORD TO EXIT A LOOP IMMEDIATELY.",
    "word": "BREAK",
    "hint": "Jumps out of for, while, or switch."
  },
  {
    "id": "mw_c_beginner_3",
    "subject": "C",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ TYPE STORES A SINGLE CHARACTER IN C.",
    "word": "CHAR",
    "hint": "Usually takes 1 byte of memory."
  },
  {
    "id": "mw_c_beginner_4",
    "subject": "C",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO PRINT FORMATTED OUTPUT TO STDOUT.",
    "word": "PRINTF",
    "hint": "Declared inside <stdio.h>."
  },
  {
    "id": "mw_c_intermediate_1",
    "subject": "C",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO GET THE BYTE SIZE OF A C TYPE.",
    "word": "SIZEOF",
    "hint": "Compile-time operator returning size_t."
  },
  {
    "id": "mw_c_intermediate_2",
    "subject": "C",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ GROUPS DIFFERENT FIELDS UNDER ONE NAME.",
    "word": "STRUCT",
    "hint": "Composite record type in C."
  },
  {
    "id": "mw_c_intermediate_3",
    "subject": "C",
    "difficulty": "INTERMEDIATE",
    "sentence": "THE _____ FUNCTION ALLOCATES HEAP MEMORY IN C.",
    "word": "MALLOC",
    "hint": "Declared in <stdlib.h>."
  },
  {
    "id": "mw_c_intermediate_4",
    "subject": "C",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ STORES THE ADDRESS OF ANOTHER VARIABLE.",
    "word": "POINTER",
    "hint": "Declared with the asterisk * operator."
  },
  {
    "id": "mw_c_advanced_1",
    "subject": "C",
    "difficulty": "ADVANCED",
    "sentence": "ALL MEMBERS OF A _____ SHARE ONE MEMORY BLOCK.",
    "word": "UNION",
    "hint": "Total size equals its largest field."
  },
  {
    "id": "mw_c_advanced_2",
    "subject": "C",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO ALLOCATE ZERO-FILLED ARRAY MEMORY.",
    "word": "CALLOC",
    "hint": "Takes item count and item size."
  },
  {
    "id": "mw_c_advanced_3",
    "subject": "C",
    "difficulty": "ADVANCED",
    "sentence": "THE _____ KEYWORD CREATES AN ALIAS FOR A TYPE.",
    "word": "TYPEDEF",
    "hint": "Simplifies struct and pointer declarations."
  },
  {
    "id": "mw_c_advanced_4",
    "subject": "C",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO CREATE A PREPROCESSOR MACRO.",
    "word": "DEFINE",
    "hint": "Directive written after the # symbol."
  },
  {
    "id": "mw_c_expert_1",
    "subject": "C",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO REFERENCE A GLOBAL FROM ANOTHER FILE.",
    "word": "EXTERN",
    "hint": "Gives external linkage without allocating."
  },
  {
    "id": "mw_c_expert_2",
    "subject": "C",
    "difficulty": "EXPERT",
    "sentence": "CALL _____ TO RESIZE AN EXISTING HEAP BUFFER.",
    "word": "REALLOC",
    "hint": "Preserves existing data while resizing."
  },
  {
    "id": "mw_c_expert_3",
    "subject": "C",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO PREVENT POINTER MEMORY LEAKS.",
    "word": "FREE",
    "hint": "Releases heap blocks allocated by malloc."
  },
  {
    "id": "mw_c_expert_4",
    "subject": "C",
    "difficulty": "EXPERT",
    "sentence": "A _____ VARIABLE KEEPS ITS VALUE BETWEEN CALLS.",
    "word": "STATIC",
    "hint": "Preserves local state across invocations."
  },
  {
    "id": "mw_cpp_beginner_1",
    "subject": "CPP",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO WRITE OUTPUT TO THE C++ CONSOLE.",
    "word": "COUT",
    "hint": "Stream object inside <iostream>."
  },
  {
    "id": "mw_cpp_beginner_2",
    "subject": "CPP",
    "difficulty": "BEGINNER",
    "sentence": "A _____ DEFINES DATA AND METHODS FOR OBJECTS.",
    "word": "CLASS",
    "hint": "Defaults its members to private."
  },
  {
    "id": "mw_cpp_beginner_3",
    "subject": "CPP",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ TYPE REPRESENTS TRUE OR FALSE IN C++.",
    "word": "BOOL",
    "hint": "Stores logical truth values."
  },
  {
    "id": "mw_cpp_beginner_4",
    "subject": "CPP",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO READ USER INPUT FROM KEYBOARD.",
    "word": "CIN",
    "hint": "Used with the >> extraction operator."
  },
  {
    "id": "mw_cpp_intermediate_1",
    "subject": "CPP",
    "difficulty": "INTERMEDIATE",
    "sentence": "THE STL _____ IS A RESIZABLE CONTIGUOUS ARRAY.",
    "word": "VECTOR",
    "hint": "Supports push_back() and fast indexing."
  },
  {
    "id": "mw_cpp_intermediate_2",
    "subject": "CPP",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO HIDE CLASS INTERNALS FROM CALLERS.",
    "word": "PRIVATE",
    "hint": "Accessible only inside the same class."
  },
  {
    "id": "mw_cpp_intermediate_3",
    "subject": "CPP",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ FUNCTION ENABLES RUNTIME POLYMORPHISM.",
    "word": "VIRTUAL",
    "hint": "Dispatched dynamically via vtable."
  },
  {
    "id": "mw_cpp_intermediate_4",
    "subject": "CPP",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO LET C++ DEDUCE A VARIABLE'S TYPE.",
    "word": "AUTO",
    "hint": "Introduced for type inference in C++11."
  },
  {
    "id": "mw_cpp_advanced_1",
    "subject": "CPP",
    "difficulty": "ADVANCED",
    "sentence": "A _____ ALLOWS ACCESS TO PRIVATE CLASS FIELDS.",
    "word": "FRIEND",
    "hint": "Breaks encapsulation cleanly when needed."
  },
  {
    "id": "mw_cpp_advanced_2",
    "subject": "CPP",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO HINT COMPILER TO EXPAND A BODY.",
    "word": "INLINE",
    "hint": "Avoids small function call overhead."
  },
  {
    "id": "mw_cpp_advanced_3",
    "subject": "CPP",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO FREE OWNED MEMORY AUTOMATICALLY.",
    "word": "UNIQUE",
    "hint": "Used with std::unique_ptr in RAII."
  },
  {
    "id": "mw_cpp_advanced_4",
    "subject": "CPP",
    "difficulty": "ADVANCED",
    "sentence": "THE _____ BLOCK ENCLOSES CODE THAT MAY THROW EXCEPTIONS.",
    "word": "TRY",
    "hint": "Starts an exception-handling block."
  },
  {
    "id": "mw_cpp_expert_1",
    "subject": "CPP",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO ALLOW MODIFYING CONST OBJECT STATE.",
    "word": "MUTABLE",
    "hint": "Helpful for internal mutexes or caches."
  },
  {
    "id": "mw_cpp_expert_2",
    "subject": "CPP",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO BLOCK SUBCLASSES FROM OVERRIDING.",
    "word": "FINAL",
    "hint": "Seals a class or virtual member."
  },
  {
    "id": "mw_cpp_expert_3",
    "subject": "CPP",
    "difficulty": "EXPERT",
    "sentence": "A _____ SMART POINTER SHARES REFERENCE COUNTS.",
    "word": "SHARED",
    "hint": "Part of std::shared_ptr ownership."
  },
  {
    "id": "mw_cpp_expert_4",
    "subject": "CPP",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO TRANSFER RESOURCES WITHOUT COPYING.",
    "word": "MOVE",
    "hint": "Casts an lvalue into an rvalue reference."
  },
  {
    "id": "mw_java_beginner_1",
    "subject": "JAVA",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO CREATE A FRESH JAVA OBJECT INSTANCE.",
    "word": "NEW",
    "hint": "Allocates memory on the JVM heap."
  },
  {
    "id": "mw_java_beginner_2",
    "subject": "JAVA",
    "difficulty": "BEGINNER",
    "sentence": "A _____ METHOD RETURNS NO VALUE TO ITS CALLER.",
    "word": "VOID",
    "hint": "Used for action-only methods."
  },
  {
    "id": "mw_java_beginner_3",
    "subject": "JAVA",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO REFER TO THE CURRENT OBJECT.",
    "word": "THIS",
    "hint": "Distinguishes fields from parameters."
  },
  {
    "id": "mw_java_beginner_4",
    "subject": "JAVA",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ TYPE STORES TEXT SEQUENCES IN JAVA.",
    "word": "STRING",
    "hint": "Immutable sequence of characters."
  },
  {
    "id": "mw_java_intermediate_1",
    "subject": "JAVA",
    "difficulty": "INTERMEDIATE",
    "sentence": "A CLASS USES _____ TO INHERIT A SUPERCLASS.",
    "word": "EXTENDS",
    "hint": "Supports single class inheritance."
  },
  {
    "id": "mw_java_intermediate_2",
    "subject": "JAVA",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO CALL A PARENT CLASS CONSTRUCTOR.",
    "word": "SUPER",
    "hint": "Accesses overridden base members."
  },
  {
    "id": "mw_java_intermediate_3",
    "subject": "JAVA",
    "difficulty": "INTERMEDIATE",
    "sentence": "THE _____ BLOCK ALWAYS RUNS AFTER TRY-CATCH.",
    "word": "FINALLY",
    "hint": "Ideal for releasing open resources."
  },
  {
    "id": "mw_java_intermediate_4",
    "subject": "JAVA",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO CREATE A CLASS-LEVEL MEMBER.",
    "word": "METHOD",
    "hint": "Reusable behavior attached to a class."
  },
  {
    "id": "mw_java_advanced_1",
    "subject": "JAVA",
    "difficulty": "ADVANCED",
    "sentence": "JAVA _____ SYNTAX REPRESENTS ANONYMOUS FUNCTIONS.",
    "word": "LAMBDA",
    "hint": "Written using the arrow -> operator."
  },
  {
    "id": "mw_java_advanced_2",
    "subject": "JAVA",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO PROCESS COLLECTIONS DECLARATIVELY.",
    "word": "STREAM",
    "hint": "Chains filter(), map(), and collect()."
  },
  {
    "id": "mw_java_advanced_3",
    "subject": "JAVA",
    "difficulty": "ADVANCED",
    "sentence": "A JAVA _____ DEFINES AN IMMUTABLE DATA CARRIER.",
    "word": "RECORD",
    "hint": "Auto-generates getters and equals()."
  },
  {
    "id": "mw_java_advanced_4",
    "subject": "JAVA",
    "difficulty": "ADVANCED",
    "sentence": "AN _____ HOLDS A FIXED SET OF NAMED CONSTANTS.",
    "word": "ENUM",
    "hint": "Type-safe constant enumeration."
  },
  {
    "id": "mw_java_expert_1",
    "subject": "JAVA",
    "difficulty": "EXPERT",
    "sentence": "A _____ CLASS LIMITS WHICH SUBTYPES EXTEND IT.",
    "word": "SEALED",
    "hint": "Creates closed inheritance hierarchies."
  },
  {
    "id": "mw_java_expert_2",
    "subject": "JAVA",
    "difficulty": "EXPERT",
    "sentence": "THE _____ CLASS RUNS CONCURRENT JVM TASKS.",
    "word": "THREAD",
    "hint": "Lightweight execution path in Java."
  },
  {
    "id": "mw_java_expert_3",
    "subject": "JAVA",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO SIGNAL AN ERROR CONDITION IN JAVA.",
    "word": "THROW",
    "hint": "Triggers exception unwinding."
  },
  {
    "id": "mw_java_expert_4",
    "subject": "JAVA",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO GROUP RELATED JAVA CLASSES.",
    "word": "PACKAGE",
    "hint": "Maps directly to folder namespaces."
  },
  {
    "id": "mw_python_beginner_1",
    "subject": "PYTHON",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO DISPLAY VALUES IN PYTHON OUTPUT.",
    "word": "PRINT",
    "hint": "Built-in console output function."
  },
  {
    "id": "mw_python_beginner_2",
    "subject": "PYTHON",
    "difficulty": "BEGINNER",
    "sentence": "A PYTHON _____ IS AN ORDERED, MUTABLE SEQUENCE.",
    "word": "LIST",
    "hint": "Written using square brackets []."
  },
  {
    "id": "mw_python_beginner_3",
    "subject": "PYTHON",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO DECLARE A FUNCTION IN PYTHON.",
    "word": "DEF",
    "hint": "Three-letter keyword before name."
  },
  {
    "id": "mw_python_beginner_4",
    "subject": "PYTHON",
    "difficulty": "BEGINNER",
    "sentence": "A _____ IS AN IMMUTABLE ORDERED SEQUENCE.",
    "word": "TUPLE",
    "hint": "Written with parentheses ()."
  },
  {
    "id": "mw_python_intermediate_1",
    "subject": "PYTHON",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO LOAD EXTERNAL PYTHON LIBRARIES.",
    "word": "IMPORT",
    "hint": "Brings modules into the current scope."
  },
  {
    "id": "mw_python_intermediate_2",
    "subject": "PYTHON",
    "difficulty": "INTERMEDIATE",
    "sentence": "A PYTHON _____ MAPS UNIQUE KEYS TO VALUES.",
    "word": "DICT",
    "hint": "Written with curly braces {k: v}."
  },
  {
    "id": "mw_python_intermediate_3",
    "subject": "PYTHON",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO AUTO-CLOSE OPENED FILE HANDLES.",
    "word": "WITH",
    "hint": "Runs context manager cleanup safely."
  },
  {
    "id": "mw_python_intermediate_4",
    "subject": "PYTHON",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO LOOP OVER NUMBERS FROM 0 TO N-1.",
    "word": "RANGE",
    "hint": "Produces a lazy integer sequence."
  },
  {
    "id": "mw_python_advanced_1",
    "subject": "PYTHON",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO EMIT LAZY VALUES IN A GENERATOR.",
    "word": "YIELD",
    "hint": "Pauses local state between next() calls."
  },
  {
    "id": "mw_python_advanced_2",
    "subject": "PYTHON",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO PAUSE INSIDE AN ASYNC COROUTINE.",
    "word": "AWAIT",
    "hint": "Waits cleanly for an awaitable task."
  },
  {
    "id": "mw_python_advanced_3",
    "subject": "PYTHON",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO DEFINE AN ASYNCHRONOUS FUNCTION.",
    "word": "ASYNC",
    "hint": "Placed directly before def."
  },
  {
    "id": "mw_python_advanced_4",
    "subject": "PYTHON",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO RETURN AN EMPTY PLACEHOLDER VALUE.",
    "word": "NONE",
    "hint": "Python singleton representing absence."
  },
  {
    "id": "mw_python_expert_1",
    "subject": "PYTHON",
    "difficulty": "EXPERT",
    "sentence": "THE _____ MODULE ENFORCES ABSTRACT BASE CLASSES.",
    "word": "ABC",
    "hint": "Supports @abstractmethod contracts."
  },
  {
    "id": "mw_python_expert_2",
    "subject": "PYTHON",
    "difficulty": "EXPERT",
    "sentence": "DEFINE _____ TO REDUCE PER-OBJECT RAM IN PYTHON.",
    "word": "SLOTS",
    "hint": "Written as __slots__ inside a class."
  },
  {
    "id": "mw_python_expert_3",
    "subject": "PYTHON",
    "difficulty": "EXPERT",
    "sentence": "THE _____ METHOD INITIALIZES A NEW INSTANCE.",
    "word": "INIT",
    "hint": "Constructor written as __init__."
  },
  {
    "id": "mw_python_expert_4",
    "subject": "PYTHON",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO TRIGGER AN INTENTIONAL EXCEPTION.",
    "word": "RAISE",
    "hint": "Python equivalent of throw."
  },
  {
    "id": "mw_html_beginner_1",
    "subject": "HTML",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ TAG CREATES A CLICKABLE HYPERLINK.",
    "word": "ANCHOR",
    "hint": "Written as <a> with an href attribute."
  },
  {
    "id": "mw_html_beginner_2",
    "subject": "HTML",
    "difficulty": "BEGINNER",
    "sentence": "USE THE _____ TAG TO EMBED A WEB PHOTO.",
    "word": "IMG",
    "hint": "Needs src and alt attributes."
  },
  {
    "id": "mw_html_beginner_3",
    "subject": "HTML",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ TAG COLLECTS TEXT, EMAIL, OR FILES.",
    "word": "INPUT",
    "hint": "Core interactive HTML form control."
  },
  {
    "id": "mw_html_beginner_4",
    "subject": "HTML",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ AS A GENERIC BLOCK-LEVEL WRAPPER.",
    "word": "DIV",
    "hint": "Non-semantic layout container."
  },
  {
    "id": "mw_html_intermediate_1",
    "subject": "HTML",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ FOR INTRODUCTORY TOP PAGE CONTENT.",
    "word": "HEADER",
    "hint": "Semantic banner landmark element."
  },
  {
    "id": "mw_html_intermediate_2",
    "subject": "HTML",
    "difficulty": "INTERMEDIATE",
    "sentence": "THE _____ TAG GROUPS MAIN NAVIGATION LINKS.",
    "word": "NAV",
    "hint": "Helps screen readers locate menus."
  },
  {
    "id": "mw_html_intermediate_3",
    "subject": "HTML",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ FOR SELF-CONTAINED BLOG ENTRIES.",
    "word": "ARTICLE",
    "hint": "Semantic content container tag."
  },
  {
    "id": "mw_html_intermediate_4",
    "subject": "HTML",
    "difficulty": "INTERMEDIATE",
    "sentence": "THE _____ TAG HOLDS BOTTOM COPYRIGHT DETAILS.",
    "word": "FOOTER",
    "hint": "Closing semantic landmark element."
  },
  {
    "id": "mw_html_advanced_1",
    "subject": "HTML",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO DRAW 2D GRAPHICS WITH SCRIPT.",
    "word": "CANVAS",
    "hint": "Dynamic bitmap drawing surface."
  },
  {
    "id": "mw_html_advanced_2",
    "subject": "HTML",
    "difficulty": "ADVANCED",
    "sentence": "THE _____ TAG PAIRS MEDIA WITH A CAPTION.",
    "word": "FIGURE",
    "hint": "Commonly wraps images and figcaption."
  },
  {
    "id": "mw_html_advanced_3",
    "subject": "HTML",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ FOR NATIVE ACCESSIBLE MODAL POPUPS.",
    "word": "DIALOG",
    "hint": "Opened via .showModal() method."
  },
  {
    "id": "mw_html_advanced_4",
    "subject": "HTML",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ FOR CRISP SCALABLE VECTOR ICONS.",
    "word": "SVG",
    "hint": "Stays sharp at every screen zoom."
  },
  {
    "id": "mw_html_expert_1",
    "subject": "HTML",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO PROVIDE IMAGE ACCESSIBILITY TEXT.",
    "word": "ALT",
    "hint": "Displayed if an image fails to load."
  },
  {
    "id": "mw_html_expert_2",
    "subject": "HTML",
    "difficulty": "EXPERT",
    "sentence": "THE _____ ATTRIBUTE DELAYS SCRIPT EXECUTION.",
    "word": "DEFER",
    "hint": "Runs after HTML parsing finishes."
  },
  {
    "id": "mw_html_expert_3",
    "subject": "HTML",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO BIND TEXT CAPTIONS TO INPUTS.",
    "word": "LABEL",
    "hint": "Connected using matching for/id values."
  },
  {
    "id": "mw_html_expert_4",
    "subject": "HTML",
    "difficulty": "EXPERT",
    "sentence": "USE _____ FOR EXPANDABLE ACCORDION CONTENT.",
    "word": "DETAILS",
    "hint": "Pairs directly with <summary> tag."
  },
  {
    "id": "mw_css_beginner_1",
    "subject": "CSS",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO STYLE FOREGROUND TEXT HUE.",
    "word": "COLOR",
    "hint": "Accepts hex, rgb, or named hues."
  },
  {
    "id": "mw_css_beginner_2",
    "subject": "CSS",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ PROPERTY ADDS INNER BOX BREATHING ROOM.",
    "word": "PADDING",
    "hint": "Space inside the element border."
  },
  {
    "id": "mw_css_beginner_3",
    "subject": "CSS",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO ADD OUTER SPACE AROUND BOXES.",
    "word": "MARGIN",
    "hint": "Separates adjacent elements cleanly."
  },
  {
    "id": "mw_css_beginner_4",
    "subject": "CSS",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ PROPERTY ROUNDS ELEMENT CORNERS.",
    "word": "RADIUS",
    "hint": "Used in border-radius declarations."
  },
  {
    "id": "mw_css_intermediate_1",
    "subject": "CSS",
    "difficulty": "INTERMEDIATE",
    "sentence": "CSS _____ ARRANGES ITEMS IN ONE AXIS EASILY.",
    "word": "FLEXBOX",
    "hint": "Activated with display: flex."
  },
  {
    "id": "mw_css_intermediate_2",
    "subject": "CSS",
    "difficulty": "INTERMEDIATE",
    "sentence": "CSS _____ BUILDS 2D ROW-AND-COLUMN LAYOUTS.",
    "word": "GRID",
    "hint": "Controls rows and columns together."
  },
  {
    "id": "mw_css_intermediate_3",
    "subject": "CSS",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO ADJUST AN ELEMENT TRANSPARENCY.",
    "word": "OPACITY",
    "hint": "Ranges smoothly between 0 and 1."
  },
  {
    "id": "mw_css_intermediate_4",
    "subject": "CSS",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO SET THE VISIBLE THICKNESS FRAME.",
    "word": "BORDER",
    "hint": "Combines width, style, and color."
  },
  {
    "id": "mw_css_advanced_1",
    "subject": "CSS",
    "difficulty": "ADVANCED",
    "sentence": "THE _____ POSITION PINS A HEADER ON SCROLL.",
    "word": "STICKY",
    "hint": "Hybrid of relative and fixed."
  },
  {
    "id": "mw_css_advanced_2",
    "subject": "CSS",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO ADD SOFT ELEVATION TO CARDS.",
    "word": "SHADOW",
    "hint": "Written via box-shadow property."
  },
  {
    "id": "mw_css_advanced_3",
    "subject": "CSS",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO POSITION TEXT LEFT, RIGHT, OR CENTER.",
    "word": "ALIGN",
    "hint": "Used in text-align and align-items."
  },
  {
    "id": "mw_css_advanced_4",
    "subject": "CSS",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO SET SPACE BETWEEN FLEX CHILDREN.",
    "word": "GAP",
    "hint": "Replaces awkward child margin hacks."
  },
  {
    "id": "mw_css_expert_1",
    "subject": "CSS",
    "difficulty": "EXPERT",
    "sentence": "THE _____ VALUE COPIES THE PARENT STYLE RULE.",
    "word": "INHERIT",
    "hint": "Pulls computed property from parent."
  },
  {
    "id": "mw_css_expert_2",
    "subject": "CSS",
    "difficulty": "EXPERT",
    "sentence": "CSS _____ QUERIES ADAPT UI TO SCREEN SIZES.",
    "word": "MEDIA",
    "hint": "Written with @media breakpoints."
  },
  {
    "id": "mw_css_expert_3",
    "subject": "CSS",
    "difficulty": "EXPERT",
    "sentence": "THE _____ POSITION LOCKS UI TO THE VIEWPORT.",
    "word": "FIXED",
    "hint": "Stays anchored during page scrolling."
  },
  {
    "id": "mw_css_expert_4",
    "subject": "CSS",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO RESIZE OR ROTATE ELEMENTS ON GPU.",
    "word": "SCALE",
    "hint": "Smooth function inside transform."
  },
  {
    "id": "mw_javascript_beginner_1",
    "subject": "JAVASCRIPT",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO DECLARE A BLOCK-SCOPED CONSTANT.",
    "word": "CONST",
    "hint": "Cannot be reassigned after creation."
  },
  {
    "id": "mw_javascript_beginner_2",
    "subject": "JAVASCRIPT",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ FOR A REASSIGNABLE BLOCK VARIABLE.",
    "word": "LET",
    "hint": "Modern safe alternative to var."
  },
  {
    "id": "mw_javascript_beginner_3",
    "subject": "JAVASCRIPT",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ OBJECT PRINTS LOGS IN DEVTOOLS.",
    "word": "CONSOLE",
    "hint": "Commonly used with .log()."
  },
  {
    "id": "mw_javascript_beginner_4",
    "subject": "JAVASCRIPT",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO TURN JSON TEXT INTO AN OBJECT.",
    "word": "PARSE",
    "hint": "Static helper on global JSON."
  },
  {
    "id": "mw_javascript_intermediate_1",
    "subject": "JAVASCRIPT",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ TRACKS AN EVENTUAL ASYNC VALUE.",
    "word": "PROMISE",
    "hint": "Can be pending, resolved, or rejected."
  },
  {
    "id": "mw_javascript_intermediate_2",
    "subject": "JAVASCRIPT",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO TRANSFORM EVERY ARRAY ITEM.",
    "word": "MAP",
    "hint": "Returns a new array of equal length."
  },
  {
    "id": "mw_javascript_intermediate_3",
    "subject": "JAVASCRIPT",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO KEEP ONLY MATCHING ARRAY ITEMS.",
    "word": "FILTER",
    "hint": "Selects elements passing a predicate."
  },
  {
    "id": "mw_javascript_intermediate_4",
    "subject": "JAVASCRIPT",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO REQUEST DATA FROM HTTP APIS.",
    "word": "FETCH",
    "hint": "Returns a Promise for the response."
  },
  {
    "id": "mw_javascript_advanced_1",
    "subject": "JAVASCRIPT",
    "difficulty": "ADVANCED",
    "sentence": "A _____ CAPTURES OUTER LEXICAL VARIABLES.",
    "word": "CLOSURE",
    "hint": "Retains scope after outer return."
  },
  {
    "id": "mw_javascript_advanced_2",
    "subject": "JAVASCRIPT",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO FOLD AN ARRAY INTO ONE RESULT.",
    "word": "REDUCE",
    "hint": "Accepts an accumulator callback."
  },
  {
    "id": "mw_javascript_advanced_3",
    "subject": "JAVASCRIPT",
    "difficulty": "ADVANCED",
    "sentence": "THE _____ OBJECT STORES UNIQUE VALUES ONLY.",
    "word": "SET",
    "hint": "Provides fast O(1) .has() checks."
  },
  {
    "id": "mw_javascript_advanced_4",
    "subject": "JAVASCRIPT",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO INSERT OR REMOVE ITEMS IN PLACE.",
    "word": "SPLICE",
    "hint": "Mutates array elements at an index."
  },
  {
    "id": "mw_javascript_expert_1",
    "subject": "JAVASCRIPT",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO INTERCEPT OBJECT READS AND WRITES.",
    "word": "PROXY",
    "hint": "Powers modern reactivity engines."
  },
  {
    "id": "mw_javascript_expert_2",
    "subject": "JAVASCRIPT",
    "difficulty": "EXPERT",
    "sentence": "A _____ PRIMITIVE IS ALWAYS UNIQUE AS A KEY.",
    "word": "SYMBOL",
    "hint": "Introduced in ES6 for hidden keys."
  },
  {
    "id": "mw_javascript_expert_3",
    "subject": "JAVASCRIPT",
    "difficulty": "EXPERT",
    "sentence": "EVENTS _____ UPWARD FROM CHILD TO PARENT DOM.",
    "word": "BUBBLE",
    "hint": "Stopped using stopPropagation()."
  },
  {
    "id": "mw_javascript_expert_4",
    "subject": "JAVASCRIPT",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO LOCK AN OBJECT AGAINST EDITS.",
    "word": "FREEZE",
    "hint": "Called via Object.freeze(obj)."
  },
  {
    "id": "mw_r_beginner_1",
    "subject": "R",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO COMPUTE A VECTOR AVERAGE IN R.",
    "word": "MEAN",
    "hint": "Add na.rm = TRUE to ignore NAs."
  },
  {
    "id": "mw_r_beginner_2",
    "subject": "R",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO ADD ALL NUMERIC VECTOR VALUES.",
    "word": "SUM",
    "hint": "Returns the arithmetic total."
  },
  {
    "id": "mw_r_beginner_3",
    "subject": "R",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO PREVIEW THE FIRST SIX TABLE ROWS.",
    "word": "HEAD",
    "hint": "Quick exploratory inspection call."
  },
  {
    "id": "mw_r_beginner_4",
    "subject": "R",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO PREVIEW THE FINAL SIX TABLE ROWS.",
    "word": "TAIL",
    "hint": "Shows the bottom of a data frame."
  },
  {
    "id": "mw_r_intermediate_1",
    "subject": "R",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ STORES CATEGORICAL LEVELS IN R.",
    "word": "FACTOR",
    "hint": "Ideal for nominal or ordinal data."
  },
  {
    "id": "mw_r_intermediate_2",
    "subject": "R",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO FIND THE MIDDLE SORTED VALUE.",
    "word": "MEDIAN",
    "hint": "Resistant to extreme outlier spikes."
  },
  {
    "id": "mw_r_intermediate_3",
    "subject": "R",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ STORES 2D VALUES OF ONE DATA TYPE.",
    "word": "MATRIX",
    "hint": "Created via matrix(data, nrow)."
  },
  {
    "id": "mw_r_intermediate_4",
    "subject": "R",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ IS A MODERN TIDYVERSE DATA FRAME.",
    "word": "TIBBLE",
    "hint": "Prints cleanly with column types."
  },
  {
    "id": "mw_r_advanced_1",
    "subject": "R",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO APPLY A FUNCTION OVER A LIST.",
    "word": "LAPPLY",
    "hint": "Always returns a list output."
  },
  {
    "id": "mw_r_advanced_2",
    "subject": "R",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO SIMPLIFY LIST RESULTS TO VECTORS.",
    "word": "SAPPLY",
    "hint": "User-friendly wrapper over lapply."
  },
  {
    "id": "mw_r_advanced_3",
    "subject": "R",
    "difficulty": "ADVANCED",
    "sentence": "THE _____ PACKAGE CREATES LAYERED R CHARTS.",
    "word": "GGPLOT",
    "hint": "Follows the Grammar of Graphics."
  },
  {
    "id": "mw_r_advanced_4",
    "subject": "R",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO REMOVE NA VALUES FROM VECTORS.",
    "word": "OMIT",
    "hint": "Part of the na.omit() helper."
  },
  {
    "id": "mw_r_expert_1",
    "subject": "R",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO BUILD INTERACTIVE R WEB APPS.",
    "word": "SHINY",
    "hint": "Reactive dashboard framework in R."
  },
  {
    "id": "mw_r_expert_2",
    "subject": "R",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO ADD NEW DPLYR DERIVED COLUMNS.",
    "word": "MUTATE",
    "hint": "Transforms data frames inside pipes."
  },
  {
    "id": "mw_r_expert_3",
    "subject": "R",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO CREATE A QUICK BASE SCATTERPLOT.",
    "word": "PLOT",
    "hint": "Core built-in R graphing function."
  },
  {
    "id": "mw_r_expert_4",
    "subject": "R",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO MERGE COLUMNS SIDE BY SIDE.",
    "word": "CBIND",
    "hint": "Short for column-bind in R."
  },
  {
    "id": "mw_sql_beginner_1",
    "subject": "SQL",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO READ COLUMNS FROM A SQL TABLE.",
    "word": "SELECT",
    "hint": "Opening keyword of read queries."
  },
  {
    "id": "mw_sql_beginner_2",
    "subject": "SQL",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ CLAUSE FILTERS INDIVIDUAL ROWS.",
    "word": "WHERE",
    "hint": "Applied before GROUP BY aggregation."
  },
  {
    "id": "mw_sql_beginner_3",
    "subject": "SQL",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO ADD NEW ROWS INTO A TABLE.",
    "word": "INSERT",
    "hint": "Paired with INTO and VALUES."
  },
  {
    "id": "mw_sql_beginner_4",
    "subject": "SQL",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO EDIT EXISTING DATABASE RECORDS.",
    "word": "UPDATE",
    "hint": "Modify matching rows with SET."
  },
  {
    "id": "mw_sql_intermediate_1",
    "subject": "SQL",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO COMBINE RELATED TABLES BY KEY.",
    "word": "JOIN",
    "hint": "INNER, LEFT, RIGHT, and FULL."
  },
  {
    "id": "mw_sql_intermediate_2",
    "subject": "SQL",
    "difficulty": "INTERMEDIATE",
    "sentence": "THE _____ CLAUSE FILTERS GROUPED SUMMARIES.",
    "word": "HAVING",
    "hint": "Evaluated after GROUP BY runs."
  },
  {
    "id": "mw_sql_intermediate_3",
    "subject": "SQL",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO REMOVE MATCHING ROWS FROM TABLE.",
    "word": "DELETE",
    "hint": "Supports rollback in transactions."
  },
  {
    "id": "mw_sql_intermediate_4",
    "subject": "SQL",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO CAP RETURNED QUERY ROW COUNT.",
    "word": "LIMIT",
    "hint": "Caps result set size cleanly."
  },
  {
    "id": "mw_sql_advanced_1",
    "subject": "SQL",
    "difficulty": "ADVANCED",
    "sentence": "ADD AN _____ TO SPEED UP COLUMN SEARCHES.",
    "word": "INDEX",
    "hint": "Commonly backed by a B+ tree."
  },
  {
    "id": "mw_sql_advanced_2",
    "subject": "SQL",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO SAVE TRANSACTION WRITES DURABLY.",
    "word": "COMMIT",
    "hint": "Finalizes pending ACID changes."
  },
  {
    "id": "mw_sql_advanced_3",
    "subject": "SQL",
    "difficulty": "ADVANCED",
    "sentence": "A _____ IS A SAVED VIRTUAL TABLE QUERY.",
    "word": "VIEW",
    "hint": "Simplifies reusable complex joins."
  },
  {
    "id": "mw_sql_advanced_4",
    "subject": "SQL",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ FUNCTIONS TO RANK OVER PARTITIONS.",
    "word": "WINDOW",
    "hint": "Written with OVER (PARTITION BY ...)."
  },
  {
    "id": "mw_sql_expert_1",
    "subject": "SQL",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO ORGANIZE TABLES IN NAMESPACES.",
    "word": "SCHEMA",
    "hint": "Logical database container structure."
  },
  {
    "id": "mw_sql_expert_2",
    "subject": "SQL",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO EMPTY ALL TABLE ROWS INSTANTLY.",
    "word": "DROP",
    "hint": "Removes a table or schema definition."
  },
  {
    "id": "mw_sql_expert_3",
    "subject": "SQL",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO MODIFY AN EXISTING TABLE COLUMN.",
    "word": "ALTER",
    "hint": "Changes DDL structure safely."
  },
  {
    "id": "mw_sql_expert_4",
    "subject": "SQL",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO TALLY MATCHING NON-NULL VALUES.",
    "word": "COUNT",
    "hint": "Essential SQL aggregate function."
  },
  {
    "id": "mw_dsa_beginner_1",
    "subject": "DSA",
    "difficulty": "BEGINNER",
    "sentence": "A _____ USES LAST-IN FIRST-OUT (LIFO) ORDER.",
    "word": "STACK",
    "hint": "Supports push and pop in O(1)."
  },
  {
    "id": "mw_dsa_beginner_2",
    "subject": "DSA",
    "difficulty": "BEGINNER",
    "sentence": "A _____ USES FIRST-IN FIRST-OUT (FIFO) ORDER.",
    "word": "QUEUE",
    "hint": "Drives level-order BFS traversals."
  },
  {
    "id": "mw_dsa_beginner_3",
    "subject": "DSA",
    "difficulty": "BEGINNER",
    "sentence": "AN _____ STORES ITEMS IN CONTIGUOUS SLOTS.",
    "word": "ARRAY",
    "hint": "Allows O(1) index access."
  },
  {
    "id": "mw_dsa_beginner_4",
    "subject": "DSA",
    "difficulty": "BEGINNER",
    "sentence": "A _____ CONNECTS VERTICES USING EDGES.",
    "word": "GRAPH",
    "hint": "Models networks, roads, and dependencies."
  },
  {
    "id": "mw_dsa_intermediate_1",
    "subject": "DSA",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ KEEPS THE MIN OR MAX AT THE ROOT.",
    "word": "HEAP",
    "hint": "Backs fast priority queues."
  },
  {
    "id": "mw_dsa_intermediate_2",
    "subject": "DSA",
    "difficulty": "INTERMEDIATE",
    "sentence": "A _____ STORES WORDS BY SHARED PREFIXES.",
    "word": "TRIE",
    "hint": "Ideal for autocomplete lookups."
  },
  {
    "id": "mw_dsa_intermediate_3",
    "subject": "DSA",
    "difficulty": "INTERMEDIATE",
    "sentence": "_____ SEARCH HALVES SORTED INPUT EACH STEP.",
    "word": "BINARY",
    "hint": "Runs in logarithmic O(log N) time."
  },
  {
    "id": "mw_dsa_intermediate_4",
    "subject": "DSA",
    "difficulty": "INTERMEDIATE",
    "sentence": "_____ SORT SPLITS AND MERGES SUBARRAYS.",
    "word": "MERGE",
    "hint": "Guaranteed stable O(N log N) sort."
  },
  {
    "id": "mw_dsa_advanced_1",
    "subject": "DSA",
    "difficulty": "ADVANCED",
    "sentence": "_____ VISITS GRAPH NODES LEVEL BY LEVEL.",
    "word": "BFS",
    "hint": "Breadth-First Search using a queue."
  },
  {
    "id": "mw_dsa_advanced_2",
    "subject": "DSA",
    "difficulty": "ADVANCED",
    "sentence": "_____ EXPLORES ONE BRANCH FULLY FIRST.",
    "word": "DFS",
    "hint": "Depth-First Search via stack/recursion."
  },
  {
    "id": "mw_dsa_advanced_3",
    "subject": "DSA",
    "difficulty": "ADVANCED",
    "sentence": "_____ SORT PICKS A PIVOT TO PARTITION DATA.",
    "word": "QUICK",
    "hint": "Fast in-place average O(N log N) sort."
  },
  {
    "id": "mw_dsa_advanced_4",
    "subject": "DSA",
    "difficulty": "ADVANCED",
    "sentence": "A _____ MAPS KEYS TO BUCKETS FOR O(1) GET.",
    "word": "HASH",
    "hint": "Core technique behind HashMaps."
  },
  {
    "id": "mw_dsa_expert_1",
    "subject": "DSA",
    "difficulty": "EXPERT",
    "sentence": "AN _____ TREE BALANCES HEIGHT BY ROTATIONS.",
    "word": "AVL",
    "hint": "Named after Adelson-Velsky & Landis."
  },
  {
    "id": "mw_dsa_expert_2",
    "subject": "DSA",
    "difficulty": "EXPERT",
    "sentence": "_____ TECHNIQUES PICK BEST LOCAL CHOICES.",
    "word": "GREEDY",
    "hint": "Works for MST and Huffman coding."
  },
  {
    "id": "mw_dsa_expert_3",
    "subject": "DSA",
    "difficulty": "EXPERT",
    "sentence": "A _____ NODE POINTS TO LEFT AND RIGHT KIDS.",
    "word": "TREE",
    "hint": "Hierarchical acyclic graph structure."
  },
  {
    "id": "mw_dsa_expert_4",
    "subject": "DSA",
    "difficulty": "EXPERT",
    "sentence": "A _____ IS A DIRECTED GRAPH WITH ZERO CYCLES.",
    "word": "DAG",
    "hint": "Directed Acyclic Graph for topo sort."
  },
  {
    "id": "mw_linux_beginner_1",
    "subject": "LINUX",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO SHOW YOUR CURRENT FOLDER PATH.",
    "word": "PWD",
    "hint": "Prints working directory."
  },
  {
    "id": "mw_linux_beginner_2",
    "subject": "LINUX",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO SEARCH TEXT LINES BY PATTERN.",
    "word": "GREP",
    "hint": "Essential CLI filtering utility."
  },
  {
    "id": "mw_linux_beginner_3",
    "subject": "LINUX",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO LIST DIRECTORY CONTENTS.",
    "word": "LS",
    "hint": "Try -la to see hidden files."
  },
  {
    "id": "mw_linux_beginner_4",
    "subject": "LINUX",
    "difficulty": "BEGINNER",
    "sentence": "USE _____ TO PRINT A FILE TO THE TERMINAL.",
    "word": "CAT",
    "hint": "Short for concatenate."
  },
  {
    "id": "mw_linux_intermediate_1",
    "subject": "LINUX",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO UPDATE FILE RWX PERMISSIONS.",
    "word": "CHMOD",
    "hint": "Modifies read, write, execute bits."
  },
  {
    "id": "mw_linux_intermediate_2",
    "subject": "LINUX",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO SEARCH FILES ACROSS FOLDERS.",
    "word": "FIND",
    "hint": "Matches name, type, size, or mtime."
  },
  {
    "id": "mw_linux_intermediate_3",
    "subject": "LINUX",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ TO CHANGE FILE OWNER AND GROUP.",
    "word": "CHOWN",
    "hint": "Updates user:group ownership."
  },
  {
    "id": "mw_linux_intermediate_4",
    "subject": "LINUX",
    "difficulty": "INTERMEDIATE",
    "sentence": "USE _____ FOR ENCRYPTED REMOTE LOGIN.",
    "word": "SSH",
    "hint": "Secure Shell over port 22."
  },
  {
    "id": "mw_linux_advanced_1",
    "subject": "LINUX",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ FOR INLINE STREAM TEXT EDITING.",
    "word": "SED",
    "hint": "Transforms text inside pipelines."
  },
  {
    "id": "mw_linux_advanced_2",
    "subject": "LINUX",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO ANALYZE DELIMITED TEXT FIELDS.",
    "word": "AWK",
    "hint": "Column-aware scripting utility."
  },
  {
    "id": "mw_linux_advanced_3",
    "subject": "LINUX",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO SCHEDULE REPEATED LINUX TASKS.",
    "word": "CRON",
    "hint": "Configured via crontab entries."
  },
  {
    "id": "mw_linux_advanced_4",
    "subject": "LINUX",
    "difficulty": "ADVANCED",
    "sentence": "USE _____ TO BUNDLE AND COMPRESS FOLDERS.",
    "word": "TAR",
    "hint": "Often used with -czf and -xzf flags."
  },
  {
    "id": "mw_linux_expert_1",
    "subject": "LINUX",
    "difficulty": "EXPERT",
    "sentence": "EVERY LINUX FILE HAS A METADATA _____.",
    "word": "INODE",
    "hint": "Tracks permissions and disk blocks."
  },
  {
    "id": "mw_linux_expert_2",
    "subject": "LINUX",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO INSPECT PROCESS SYSTEM CALLS.",
    "word": "STRACE",
    "hint": "Traces live kernel syscalls."
  },
  {
    "id": "mw_linux_expert_3",
    "subject": "LINUX",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO TERMINATE A STUCK PROCESS ID.",
    "word": "KILL",
    "hint": "Sends POSIX signals like SIGTERM."
  },
  {
    "id": "mw_linux_expert_4",
    "subject": "LINUX",
    "difficulty": "EXPERT",
    "sentence": "USE _____ TO CREATE A NEW CHILD PROCESS.",
    "word": "FORK",
    "hint": "Duplicates caller address space."
  },
  {
    "id": "mw_ai_beginner_1",
    "subject": "AI",
    "difficulty": "BEGINNER",
    "sentence": "AN AI _____ PERCEIVES AND ACTS IN A WORLD.",
    "word": "AGENT",
    "hint": "Combines sensors with actuators."
  },
  {
    "id": "mw_ai_beginner_2",
    "subject": "AI",
    "difficulty": "BEGINNER",
    "sentence": "A _____ IS A LARGE LANGUAGE MODEL.",
    "word": "LLM",
    "hint": "Generates coherent text and code."
  },
  {
    "id": "mw_ai_beginner_3",
    "subject": "AI",
    "difficulty": "BEGINNER",
    "sentence": "INPUT INSTRUCTIONS FOR AN LLM ARE A _____.",
    "word": "PROMPT",
    "hint": "Steers reasoning and answer format."
  },
  {
    "id": "mw_ai_beginner_4",
    "subject": "AI",
    "difficulty": "BEGINNER",
    "sentence": "A _____ REPRESENTS ONE SNAPSHOT IN A SEARCH SPACE.",
    "word": "STATE",
    "hint": "Models each step of problem space."
  },
  {
    "id": "mw_ai_intermediate_1",
    "subject": "AI",
    "difficulty": "INTERMEDIATE",
    "sentence": "_____ GROUNDS LLMS WITH RETRIEVED DOCUMENTS.",
    "word": "RAG",
    "hint": "Retrieval-Augmented Generation."
  },
  {
    "id": "mw_ai_intermediate_2",
    "subject": "AI",
    "difficulty": "INTERMEDIATE",
    "sentence": "MODELS SPLIT RAW TEXT INTO SUBWORD _____.",
    "word": "TOKEN",
    "hint": "Fundamental unit of LLM processing."
  },
  {
    "id": "mw_ai_intermediate_3",
    "subject": "AI",
    "difficulty": "INTERMEDIATE",
    "sentence": "_____ SEARCH COMBINES COST AND HEURISTIC.",
    "word": "ASTAR",
    "hint": "Evaluates f(n) = g(n) + h(n)."
  },
  {
    "id": "mw_ai_intermediate_4",
    "subject": "AI",
    "difficulty": "INTERMEDIATE",
    "sentence": "AN _____ MAPS TEXT INTO SEMANTIC NUMERIC SPACE.",
    "word": "EMBED",
    "hint": "Used in similarity search and RAG."
  },
  {
    "id": "mw_ai_advanced_1",
    "subject": "AI",
    "difficulty": "ADVANCED",
    "sentence": "_____ THEOREM UPDATES PROBABILITY BELIEFS.",
    "word": "BAYES",
    "hint": "Links priors with new evidence."
  },
  {
    "id": "mw_ai_advanced_2",
    "subject": "AI",
    "difficulty": "ADVANCED",
    "sentence": "A _____ MAPS STATES TO OPTIMAL ACTIONS.",
    "word": "POLICY",
    "hint": "Core output of reinforcement learning."
  },
  {
    "id": "mw_ai_advanced_3",
    "subject": "AI",
    "difficulty": "ADVANCED",
    "sentence": "_____ SEARCH PLAYS TWO-PLAYER BOARD GAMES.",
    "word": "ALPHA",
    "hint": "Part of Alpha-Beta pruning."
  },
  {
    "id": "mw_ai_advanced_4",
    "subject": "AI",
    "difficulty": "ADVANCED",
    "sentence": "_____ GUIDES AGENTS TOWARD BETTER GOALS.",
    "word": "REWARD",
    "hint": "Numeric feedback signal in RL."
  },
  {
    "id": "mw_ai_expert_1",
    "subject": "AI",
    "difficulty": "EXPERT",
    "sentence": "A _____ SOLVES CONSTRAINT RULE PROBLEMS.",
    "word": "CSP",
    "hint": "Constraint Satisfaction Problem."
  },
  {
    "id": "mw_ai_expert_2",
    "subject": "AI",
    "difficulty": "EXPERT",
    "sentence": "_____ MODELS SEQUENTIAL BELLMAN DECISIONS.",
    "word": "MDP",
    "hint": "Markov Decision Process."
  },
  {
    "id": "mw_ai_expert_3",
    "subject": "AI",
    "difficulty": "EXPERT",
    "sentence": "_____ ALIGNS LLMS WITH HUMAN PREFERENCES.",
    "word": "RLHF",
    "hint": "RL from Human Feedback."
  },
  {
    "id": "mw_ai_expert_4",
    "subject": "AI",
    "difficulty": "EXPERT",
    "sentence": "A _____ IS A TEXT INPUT OR OUTPUT CAP.",
    "word": "CONTEXT",
    "hint": "Window of tokens a model sees at once."
  },
  {
    "id": "mw_ml_beginner_1",
    "subject": "ML",
    "difficulty": "BEGINNER",
    "sentence": "THE _____ IS THE OUTPUT VALUE TO PREDICT.",
    "word": "TARGET",
    "hint": "Known answer during supervised runs."
  },
  {
    "id": "mw_ml_beginner_2",
    "subject": "ML",
    "difficulty": "BEGINNER",
    "sentence": "A _____ MEASURES PREDICTION ERROR SIZE.",
    "word": "LOSS",
    "hint": "Minimized by optimizer updates."
  },
  {
    "id": "mw_ml_beginner_3",
    "subject": "ML",
    "difficulty": "BEGINNER",
    "sentence": "ONE FULL PASS OVER TRAINING DATA IS AN _____.",
    "word": "EPOCH",
    "hint": "Deep nets train over many epochs."
  },
  {
    "id": "mw_ml_beginner_4",
    "subject": "ML",
    "difficulty": "BEGINNER",
    "sentence": "A _____ LEARNS PATTERNS FROM DATA EXAMPLES.",
    "word": "MODEL",
    "hint": "Outputs predictions on unseen input."
  },
  {
    "id": "mw_ml_intermediate_1",
    "subject": "ML",
    "difficulty": "INTERMEDIATE",
    "sentence": "_____ ERROR COMES FROM UNDERFITTING MODELS.",
    "word": "BIAS",
    "hint": "Happens when model is too simple."
  },
  {
    "id": "mw_ml_intermediate_2",
    "subject": "ML",
    "difficulty": "INTERMEDIATE",
    "sentence": "_____ CLUSTERS UNLABELED DATA BY CENTROIDS.",
    "word": "KMEANS",
    "hint": "Iterative unsupervised grouping."
  },
  {
    "id": "mw_ml_intermediate_3",
    "subject": "ML",
    "difficulty": "INTERMEDIATE",
    "sentence": "_____ MEASURES FOUND POSITIVES OUT OF ALL.",
    "word": "RECALL",
    "hint": "Vital metric for medical screening."
  },
  {
    "id": "mw_ml_intermediate_4",
    "subject": "ML",
    "difficulty": "INTERMEDIATE",
    "sentence": "SPLIT DATA INTO _____ AND TEST PORTIONS.",
    "word": "TRAIN",
    "hint": "Prevents evaluating on memorized rows."
  },
  {
    "id": "mw_ml_advanced_1",
    "subject": "ML",
    "difficulty": "ADVANCED",
    "sentence": "_____ CLAMPS NEGATIVE NEURON VALUES TO ZERO.",
    "word": "RELU",
    "hint": "Rectified Linear Unit: max(0, x)."
  },
  {
    "id": "mw_ml_advanced_2",
    "subject": "ML",
    "difficulty": "ADVANCED",
    "sentence": "_____ REDUCES DIMENSIONS BY VARIANCE AXES.",
    "word": "PCA",
    "hint": "Principal Component Analysis."
  },
  {
    "id": "mw_ml_advanced_3",
    "subject": "ML",
    "difficulty": "ADVANCED",
    "sentence": "A _____ IS A SINGLE MINI-GROUP OF EXAMPLES.",
    "word": "BATCH",
    "hint": "Controls GPU memory and step noise."
  },
  {
    "id": "mw_ml_advanced_4",
    "subject": "ML",
    "difficulty": "ADVANCED",
    "sentence": "_____ CURVES SHOW MODEL SENSITIVITY VS FPR.",
    "word": "ROC",
    "hint": "Paired with AUC evaluation score."
  },
  {
    "id": "mw_ml_expert_1",
    "subject": "ML",
    "difficulty": "EXPERT",
    "sentence": "_____ APPLIES L2 WEIGHT PENALTY SHRINKAGE.",
    "word": "RIDGE",
    "hint": "Reduces multicollinearity smoothly."
  },
  {
    "id": "mw_ml_expert_2",
    "subject": "ML",
    "difficulty": "EXPERT",
    "sentence": "_____ APPLIES L1 PENALTY FOR SPARSE WEIGHTS.",
    "word": "LASSO",
    "hint": "Zeros out irrelevant input features."
  },
  {
    "id": "mw_ml_expert_3",
    "subject": "ML",
    "difficulty": "EXPERT",
    "sentence": "THE _____ IS A FAST ADAPTIVE OPTIMIZER.",
    "word": "ADAM",
    "hint": "Combines momentum and RMSProp."
  },
  {
    "id": "mw_ml_expert_4",
    "subject": "ML",
    "difficulty": "EXPERT",
    "sentence": "_____ IS THE RATE OF LEARNING WEIGHT STEPS.",
    "word": "SLOPE",
    "hint": "Derivative guiding gradient descent."
  }
];

  const LEVELS = (() => {
    const out = [];
    let num = 1;
    for (const diff of DIFFICULTIES) {
      for (const subj of SUBJECTS) {
        const words = ALL_ENTRIES.filter(e => e.subject === subj.id && e.difficulty === diff.id);
        out.push({ levelNumber: num++, subject: subj, difficulty: diff, words });
      }
    }
    return out;
  })();

  const TILE_PALETTE = ["blue", "amber", "emerald", "coral"];
  const FILLER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";

  function escapeHtml(str) {
    return String(str == null ? "" : str)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  function createRng(seed) {
    let s = (seed >>> 0) || 1;
    return () => {
      s = (Math.imul(1664525, s) + 1013904223) >>> 0;
      return s / 4294967296;
    };
  }

  function buildBoard(level, seed) {
    const maxLen = Math.max(5, ...level.words.map(w => w.word.length));
    const baseGridSize = Math.min(8, Math.max(level.difficulty.gridSize, maxLen));
    const baseSeed = seed != null ? seed : level.levelNumber * 7919;
    const sorted = [...level.words].sort((a, b) => b.word.length - a.word.length);

    for (let extra = 0; extra <= 2; extra++) {
      const gridSize = Math.min(8, baseGridSize + extra);
      const attempts = extra === 0 ? 24 : 16;
      for (let attempt = 0; attempt < attempts; attempt++) {
        const rng = createRng(baseSeed + extra * 1009 + attempt * 97);
        const grid = Array.from({ length: gridSize }, () => Array(gridSize).fill(""));
        const placedMap = new Map();
        let allPlaced = true;

        for (let idx = 0; idx < sorted.length; idx++) {
          const entry = sorted[idx];
          const word = entry.word.toUpperCase();
          const firstDir = DIRECTIONS[(idx + level.levelNumber + attempt) % DIRECTIONS.length];
          const dirOrder = [firstDir, ...DIRECTIONS.filter(d => d.id !== firstDir.id)];
          let placed = null;

          for (const dir of dirOrder) {
            const candidates = [];
            for (let r = 0; r < gridSize; r++) {
              for (let c = 0; c < gridSize; c++) {
                const endR = r + dir.dr * (word.length - 1);
                const endC = c + dir.dc * (word.length - 1);
                if (endR < 0 || endR >= gridSize || endC < 0 || endC >= gridSize) continue;
                let fits = true;
                const coords = [];
                for (let i = 0; i < word.length; i++) {
                  const cr = r + dir.dr * i;
                  const cc = c + dir.dc * i;
                  const ex = grid[cr][cc];
                  if (ex !== "" && ex !== word[i]) { fits = false; break; }
                  coords.push({ r: cr, c: cc });
                }
                if (fits) candidates.push(coords);
              }
            }
            if (candidates.length > 0) {
              const chosen = candidates[Math.floor(rng() * candidates.length)];
              chosen.forEach((pt, i) => { grid[pt.r][pt.c] = word[i]; });
              placed = { entry, coords: chosen, direction: dir };
              break;
            }
          }
          if (!placed) { allPlaced = false; break; }
          placedMap.set(entry.id, placed);
        }

        if (allPlaced) {
          for (let r = 0; r < gridSize; r++) {
            for (let c = 0; c < gridSize; c++) {
              if (!grid[r][c]) grid[r][c] = FILLER[Math.floor(rng() * FILLER.length)];
            }
          }
          return {
            level,
            gridSize,
            letters: grid,
            placedWords: level.words.map(w => placedMap.get(w.id)).filter(Boolean)
          };
        }
      }
    }
    throw new Error("Unable to place all words for level " + level.levelNumber);
  }

  function computeStars(hintsUsed, wrongAttempts) {
    const p = hintsUsed + wrongAttempts;
    if (p === 0) return 5;
    if (p === 1) return 4;
    if (p <= 3) return 3;
    if (p <= 5) return 2;
    return 1;
  }

  function computeScore(diff, stars, wordsFound) {
    return diff.basePoints + (stars * 30) + (wordsFound * 25);
  }

  function defaultProgress() {
    return {
      completedLevels: [],
      unlockedLevels: [1, 14, 27, 40],
      bestStars: {},
      bestScores: {},
      totalScore: 0,
      totalWordsFound: 0
    };
  }

  function loadProgress() {
    try {
      if (typeof localStorage === "undefined") return defaultProgress();
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultProgress();
      const parsed = JSON.parse(raw);
      return Object.assign(defaultProgress(), parsed);
    } catch (_) {
      return defaultProgress();
    }
  }

  function saveProgress(p) {
    try {
      if (typeof localStorage !== "undefined") {
        localStorage.setItem(STORAGE_KEY, JSON.stringify(p));
      }
    } catch (_) {}
  }

  const state = {
    mode: "levels",
    diffFilter: null,
    subjFilter: null,
    board: null,
    currentWordIndex: 0,
    foundIds: [],
    selectedCoords: [],
    magnifierCoord: null,
    hintCoords: [],
    hintsForWord: 0,
    totalHintsInLevel: 0,
    wrongAttemptsInLevel: 0,
    feedbackMsg: "",
    feedbackTone: "none",
    celebrationVisible: false,
    lastStars: 0,
    lastScore: 0,
    errorShake: false,
    successPop: false,
    progress: loadProgress()
  };

  let isDragging = false;
  let dragStartCoord = null;
  let draggedAcross = false;
  let activePointerId = null;

  function coordKey(c) { return c.r + ":" + c.c; }
  function hasCoord(list, c) { return list.some(x => x.r === c.r && x.c === c.c); }
  function selectedText() {
    if (!state.board) return "";
    return state.selectedCoords.map(c => state.board.letters[c.r][c.c]).join("");
  }
  function currentPlaced() {
    return state.board ? state.board.placedWords[state.currentWordIndex] || null : null;
  }

  function starsSvg(filled, sizePx) {
    let html = "";
    const sz = sizePx || 26;
    for (let i = 0; i < 5; i++) {
      const on = i < filled;
      html += `<svg width="${sz}" height="${sz}" viewBox="0 0 24 24" class="mw-star-svg" aria-hidden="true">`
        + `<path d="M12 2.4l2.88 5.83 6.44.94-4.66 4.54 1.1 6.41L12 17.09 6.24 20.12l1.1-6.41L2.68 9.17l6.44-.94L12 2.4z"`
        + ` fill="${on ? "#FFC83D" : "#D7E8F3"}" stroke="${on ? "#D98200" : "#A2BDD0"}" stroke-width="1.6" stroke-linejoin="round"/></svg>`;
    }
    return html;
  }

  function mascotSvg() {
    return `<svg class="mw-mascot-svg" viewBox="0 0 140 140" role="img" aria-label="Cute celebrating PBrain mascot">
      <ellipse cx="70" cy="126" rx="34" ry="7" fill="rgba(15,76,92,0.14)"/>
      <line x1="36" y1="88" x2="20" y2="102" stroke="#2FA4D7" stroke-width="11" stroke-linecap="round"/>
      <g class="mw-mascot-arm-wave">
        <line x1="104" y1="82" x2="124" y2="54" stroke="#2FA4D7" stroke-width="11" stroke-linecap="round"/>
        <circle cx="126" cy="52" r="7.5" fill="#FFD166"/>
      </g>
      <rect x="44" y="106" width="18" height="13" rx="6" fill="#1F7EA8"/>
      <rect x="78" y="106" width="18" height="13" rx="6" fill="#1F7EA8"/>
      <line x1="70" y1="30" x2="70" y2="16" stroke="#2B8FC2" stroke-width="4.5" stroke-linecap="round"/>
      <circle cx="70" cy="13" r="7" fill="#FFCA3A"/>
      <circle cx="67.5" cy="10.5" r="2.5" fill="#ffffff" opacity="0.8"/>
      <defs>
        <linearGradient id="mwMascotBody" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0%" stop-color="#4FC3F7"/>
          <stop offset="100%" stop-color="#34C3A8"/>
        </linearGradient>
      </defs>
      <rect x="30" y="32" width="80" height="78" rx="26" fill="url(#mwMascotBody)" stroke="rgba(255,255,255,0.65)" stroke-width="3"/>
      <rect x="23" y="51" width="12" height="24" rx="6" fill="#FF9F43"/>
      <rect x="105" y="51" width="12" height="24" rx="6" fill="#FF9F43"/>
      <rect x="40" y="46" width="60" height="38" rx="14" fill="#F4FBFF"/>
      <g class="mw-mascot-eyes">
        <circle cx="56" cy="61" r="5.5" fill="#1E3A5F"/>
        <circle cx="84" cy="61" r="5.5" fill="#1E3A5F"/>
        <circle cx="54" cy="59" r="2" fill="#ffffff"/>
        <circle cx="82" cy="59" r="2" fill="#ffffff"/>
      </g>
      <ellipse cx="49" cy="70" rx="5.5" ry="3" fill="#FF7B93" opacity="0.58"/>
      <ellipse cx="91" cy="70" rx="5.5" ry="3" fill="#FF7B93" opacity="0.58"/>
      <path d="M58 69 Q70 80 82 69" fill="none" stroke="#1E3A5F" stroke-width="3.6" stroke-linecap="round"/>
      <circle cx="70" cy="96" r="10" fill="rgba(255,255,255,0.88)"/>
      <circle cx="70" cy="96" r="5.5" fill="#FFC13B"/>
    </svg>`;
  }

  function startLevel(levelNumber) {
    const level = LEVELS.find(l => l.levelNumber === levelNumber) || LEVELS[0];
    const board = buildBoard(level);
    const first = board.placedWords[0];
    state.mode = "playing";
    state.board = board;
    state.currentWordIndex = 0;
    state.foundIds = [];
    state.selectedCoords = [];
    state.magnifierCoord = first ? first.coords[0] : null;
    state.hintCoords = [];
    state.hintsForWord = 0;
    state.totalHintsInLevel = 0;
    state.wrongAttemptsInLevel = 0;
    state.feedbackMsg = "";
    state.feedbackTone = "none";
    state.celebrationVisible = false;
    state.lastStars = 0;
    state.lastScore = 0;
    state.errorShake = false;
    state.successPop = false;
    render();
  }

  function openLevelMap() {
    state.mode = "levels";
    state.celebrationVisible = false;
    state.feedbackMsg = "";
    state.feedbackTone = "none";
    render();
  }

  function toggleOrSelectTile(r, c) {
    if (!state.board || state.celebrationVisible) return;
    if (r < 0 || c < 0 || r >= state.board.gridSize || c >= state.board.gridSize) return;
    const coord = { r, c };
    const targetLen = (currentPlaced() && currentPlaced().entry.word.length) || 7;
    const cur = state.selectedCoords;
    if (cur.length && cur[cur.length - 1].r === r && cur[cur.length - 1].c === c) {
      state.selectedCoords = cur.slice(0, -1);
    } else if (!hasCoord(cur, coord) && cur.length < targetLen) {
      state.selectedCoords = [...cur, coord];
    }
    state.magnifierCoord = coord;
    if (state.feedbackTone === "error") {
      state.feedbackMsg = "";
      state.feedbackTone = "none";
    }
    render();
  }

  function beginDrag(r, c) {
    if (!state.board || state.celebrationVisible) return;
    state.selectedCoords = [{ r, c }];
    state.magnifierCoord = { r, c };
    if (state.feedbackTone === "error") {
      state.feedbackMsg = "";
      state.feedbackTone = "none";
    }
  }

  function displayGridSize(lvl) {
    const maxLen = Math.max(5, ...lvl.words.map(w => w.word.length));
    return Math.min(8, Math.max(lvl.difficulty.gridSize, maxLen));
  }

  function isStraightContiguousLine(coords) {
    if (!coords || !coords.length) return false;
    const seen = new Set(coords.map(coordKey));
    if (seen.size !== coords.length) return false;
    if (coords.length === 1) return true;
    const dr = coords[1].r - coords[0].r;
    const dc = coords[1].c - coords[0].c;
    const stepOk = dr >= -1 && dr <= 1 && dc >= -1 && dc <= 1 && (dr !== 0 || dc !== 0);
    if (!stepOk) return false;
    for (let i = 2; i < coords.length; i++) {
      if (coords[i].r - coords[i - 1].r !== dr || coords[i].c - coords[i - 1].c !== dc) {
        return false;
      }
    }
    return true;
  }

  function extendDrag(r, c) {
    if (!state.board || state.celebrationVisible) return;
    const coord = { r, c };
    const cur = state.selectedCoords;
    if (cur.length >= 2 && cur[cur.length - 2].r === r && cur[cur.length - 2].c === c) {
      state.selectedCoords = cur.slice(0, -1);
      state.magnifierCoord = coord;
      updatePlayingBoardDomFast();
      return;
    }
    const targetLen = (currentPlaced() && currentPlaced().entry.word.length) || 7;
    if (!hasCoord(cur, coord) && cur.length < targetLen) {
      state.selectedCoords = [...cur, coord];
    }
    state.magnifierCoord = coord;
    updatePlayingBoardDomFast();
  }

  function clearSelection() {
    state.selectedCoords = [];
    render();
  }

  function requestHint() {
    const placed = currentPlaced();
    if (!placed || state.celebrationVisible) return;
    state.hintsForWord++;
    state.totalHintsInLevel++;
    const revealCount = Math.min(state.hintsForWord, placed.coords.length);
    state.hintCoords = placed.coords.slice(0, revealCount);
    state.magnifierCoord = placed.coords[Math.max(0, revealCount - 1)];
    const firstChar = placed.entry.word[0];
    state.feedbackTone = "hint";
    state.feedbackMsg = state.hintsForWord === 1
      ? `Hint: ${placed.entry.hint} Look ${placed.direction.label} starting near '${firstChar}'.`
      : `Hint (${revealCount}/${placed.entry.word.length} letters glowing): ${placed.entry.hint}`;
    render();
  }

  function checkAnswer() {
    const placed = currentPlaced();
    if (!state.board || !placed || state.celebrationVisible) return;
    const typed = selectedText();
    if (!typed) {
      state.feedbackTone = "hint";
      state.feedbackMsg = "Tap or drag across letters in the grid to fill the blanks!";
      render();
      return;
    }
    const isTextMatch = typed.toUpperCase() === placed.entry.word.toUpperCase();
    const isLineMatch = isStraightContiguousLine(state.selectedCoords) &&
      state.selectedCoords.length === placed.entry.word.length &&
      state.selectedCoords.every(pt => pt.r >= 0 && pt.c >= 0 && pt.r < state.board.gridSize && pt.c < state.board.gridSize);

    if (isTextMatch && !isLineMatch) {
      state.wrongAttemptsInLevel++;
      state.selectedCoords = [];
      state.hintCoords = [placed.coords[0]];
      state.magnifierCoord = placed.coords[0];
      state.errorShake = true;
      state.feedbackTone = "error";
      state.feedbackMsg = `Select '${placed.entry.word}' in one continuous straight line (${placed.direction.label}) starting from the glowing letter!`;
      render();
      setTimeout(() => { state.errorShake = false; }, 320);
      return;
    }

    if (isTextMatch && isLineMatch) {
      if (!state.foundIds.includes(placed.entry.id)) {
        state.foundIds = [...state.foundIds, placed.entry.id];
      }
      state.selectedCoords = [];
      state.hintCoords = [];
      state.hintsForWord = 0;
      state.successPop = true;

      if (state.foundIds.length >= state.board.placedWords.length) {
        const lvl = state.board.level;
        const stars = computeStars(state.totalHintsInLevel, state.wrongAttemptsInLevel);
        const score = computeScore(lvl.difficulty, stars, state.board.placedWords.length);
        const nextNum = lvl.levelNumber < LEVELS.length ? lvl.levelNumber + 1 : null;
        const prev = state.progress;
        const wasDone = prev.completedLevels.includes(lvl.levelNumber);
        const prevBest = prev.bestScores[lvl.levelNumber] || 0;
        const newBest = Math.max(prevBest, score);
        const updated = {
          completedLevels: wasDone ? [...prev.completedLevels] : [...prev.completedLevels, lvl.levelNumber],
          unlockedLevels: Array.from(new Set([...prev.unlockedLevels, lvl.levelNumber, ...(nextNum ? [nextNum] : [])])),
          bestStars: Object.assign({}, prev.bestStars, { [lvl.levelNumber]: Math.max(prev.bestStars[lvl.levelNumber] || 0, stars) }),
          bestScores: Object.assign({}, prev.bestScores, { [lvl.levelNumber]: newBest }),
          totalScore: prev.totalScore + Math.max(0, newBest - prevBest),
          totalWordsFound: prev.totalWordsFound + (wasDone ? 0 : state.board.placedWords.length)
        };
        state.progress = updated;
        saveProgress(updated);
        state.lastStars = stars;
        state.lastScore = score;
        state.feedbackTone = "success";
        state.feedbackMsg = "Well done, Programmer!";
        state.celebrationVisible = true;
        if (typeof recordActivity === "function") {
          recordActivity("Missing Words Level " + lvl.levelNumber + ": " + stars + "/5 stars (+" + score + " pts)");
        }
      } else {
        const nextIdx = state.board.placedWords.findIndex(pw => !state.foundIds.includes(pw.entry.id));
        state.currentWordIndex = nextIdx >= 0 ? nextIdx : 0;
        const nextPw = state.board.placedWords[state.currentWordIndex];
        state.magnifierCoord = nextPw ? nextPw.coords[0] : null;
        state.feedbackTone = "success";
        state.feedbackMsg = `Awesome! Found ${placed.entry.word}!`;
      }
      render();
      setTimeout(() => { state.successPop = false; }, 280);
    } else {
      state.wrongAttemptsInLevel++;
      state.selectedCoords = [];
      state.hintCoords = [placed.coords[0]];
      state.magnifierCoord = placed.coords[0];
      state.errorShake = true;
      state.feedbackTone = "error";
      state.feedbackMsg = `Not quite ('${typed}'). Try again! Hint: starts with '${placed.entry.word[0]}', runs ${placed.direction.label}. (${placed.entry.hint})`;
      render();
      setTimeout(() => { state.errorShake = false; }, 320);
    }
  }

  function goToNextLevel() {
    if (!state.board) return openLevelMap();
    const cur = state.board.level.levelNumber;
    if (cur < LEVELS.length) startLevel(cur + 1);
    else openLevelMap();
  }

  function updatePlayingBoardDomFast() {
    if (!state.board) return;
    const gridEl = document.getElementById("mwGrid");
    if (!gridEl) return;
    const typed = selectedText();
    const slots = document.querySelectorAll("#mwSlots .mw-slot");
    slots.forEach((slot, i) => {
      slot.textContent = typed[i] || "";
      slot.classList.toggle("filled", i < typed.length);
      slot.classList.toggle("active", i === typed.length);
    });
    const tiles = gridEl.querySelectorAll(".mw-tile");
    tiles.forEach(tile => {
      const r = Number(tile.dataset.r);
      const c = Number(tile.dataset.c);
      const selIdx = state.selectedCoords.findIndex(pt => pt.r === r && pt.c === c);
      tile.classList.toggle("selected", selIdx >= 0);
      const badge = tile.querySelector(".mw-sel-order");
      if (selIdx >= 0) {
        if (badge) badge.textContent = String(selIdx + 1);
        else {
          const span = document.createElement("span");
          span.className = "mw-sel-order";
          span.textContent = String(selIdx + 1);
          tile.appendChild(span);
        }
      } else if (badge) {
        badge.remove();
      }
    });
    positionMagnifier();
  }

  function positionMagnifier() {
    const mag = document.getElementById("mwMagnifier");
    const gridEl = document.getElementById("mwGrid");
    if (!mag || !gridEl || !state.board || !state.magnifierCoord) return;
    const targetTile = gridEl.querySelector(`.mw-tile[data-r="${state.magnifierCoord.r}"][data-c="${state.magnifierCoord.c}"]`);
    if (!targetTile) return;
    const ch = state.board.letters[state.magnifierCoord.r][state.magnifierCoord.c];
    const letterEl = mag.querySelector(".mw-mag-letter");
    if (letterEl) letterEl.textContent = ch;
    const w = targetTile.offsetWidth || 50;
    const h = targetTile.offsetHeight || 50;
    mag.style.width = Math.round(w * 1.18) + "px";
    mag.style.height = Math.round(h * 1.18) + "px";
    mag.style.left = (targetTile.offsetLeft - w * 0.09) + "px";
    mag.style.top = (targetTile.offsetTop - h * 0.09) + "px";
    mag.style.display = "flex";
  }

  function wireGridPointerEvents() {
    const gridEl = document.getElementById("mwGrid");
    if (!gridEl) return;

    function coordFromEvent(ev) {
      const el = document.elementFromPoint(ev.clientX, ev.clientY);
      const tile = el && el.closest ? el.closest(".mw-tile") : null;
      if (!tile || !gridEl.contains(tile)) return null;
      return { r: Number(tile.dataset.r), c: Number(tile.dataset.c) };
    }

    gridEl.onpointerdown = (ev) => {
      if (!state.board || state.celebrationVisible) return;
      const coord = coordFromEvent(ev);
      if (!coord) return;
      isDragging = true;
      draggedAcross = false;
      dragStartCoord = coord;
      activePointerId = ev.pointerId;
      if (gridEl.setPointerCapture) {
        try { gridEl.setPointerCapture(ev.pointerId); } catch (_) {}
      }
    };

    gridEl.onpointermove = (ev) => {
      if (!isDragging || ev.pointerId !== activePointerId) return;
      const coord = coordFromEvent(ev);
      if (!coord || !dragStartCoord) return;
      if (coord.r !== dragStartCoord.r || coord.c !== dragStartCoord.c) {
        if (!draggedAcross) {
          draggedAcross = true;
          beginDrag(dragStartCoord.r, dragStartCoord.c);
        }
        extendDrag(coord.r, coord.c);
      }
    };

    const endGesture = (ev) => {
      if (!isDragging || (activePointerId !== null && ev.pointerId !== activePointerId)) return;
      const wasDrag = draggedAcross;
      const start = dragStartCoord;
      isDragging = false;
      draggedAcross = false;
      dragStartCoord = null;
      activePointerId = null;
      if (!wasDrag && start) {
        toggleOrSelectTile(start.r, start.c);
      } else if (wasDrag) {
        render();
      }
    };

    gridEl.onpointerup = endGesture;
    gridEl.onpointercancel = endGesture;
  }

  function renderLevels(host) {
    const p = state.progress;
    const totalStars = Object.values(p.bestStars || {}).reduce((a, b) => a + b, 0);
    const filtered = LEVELS.filter(l =>
      (!state.diffFilter || l.difficulty.id === state.diffFilter) &&
      (!state.subjFilter || l.subject.id === state.subjFilter)
    );

    host.innerHTML = `
      <div class="mw-shell">
        <div class="mw-topbar">
          <div class="mw-brand-pill">Mind Fresh Mini-Game</div>
          <div class="mw-stars-row" aria-label="Total stars earned">${starsSvg(Math.min(5, p.completedLevels.length ? Math.max(1, totalStars) : 0), 22)}</div>
        </div>

        <div class="mw-banner">
          <div class="mw-banner-title">FIND THE<br/>MISSING WORDS</div>
          <div class="mw-banner-sub">13 Languages • 52 Levels • 208 Unique Words</div>
        </div>

        <div class="mw-summary-card">
          <div class="mw-stat"><span class="mw-stat-val blue">${p.completedLevels.length}/${LEVELS.length}</span><span class="mw-stat-lbl">Completed</span></div>
          <div class="mw-stat"><span class="mw-stat-val amber">${totalStars}</span><span class="mw-stat-lbl">Stars</span></div>
          <div class="mw-stat"><span class="mw-stat-val emerald">${p.totalScore}</span><span class="mw-stat-lbl">Score</span></div>
          <div class="mw-stat"><span class="mw-stat-val violet">${p.totalWordsFound}</span><span class="mw-stat-lbl">Words</span></div>
        </div>

        <div class="mw-filter-group">
          <div class="mw-filter-label">Difficulty Level</div>
          <div class="mw-chip-row">
            <button type="button" class="mw-chip ${!state.diffFilter ? "active" : ""}" onclick="PBrainMissingWords.setDiffFilter(null)">All</button>
            ${DIFFICULTIES.map(d => `<button type="button" class="mw-chip ${state.diffFilter === d.id ? "active" : ""}" onclick="PBrainMissingWords.setDiffFilter('${d.id}')">${d.label}</button>`).join("")}
          </div>
        </div>

        <div class="mw-filter-group">
          <div class="mw-filter-label">Programming Subject</div>
          <div class="mw-chip-row">
            <button type="button" class="mw-chip mint ${!state.subjFilter ? "active" : ""}" onclick="PBrainMissingWords.setSubjFilter(null)">All 13</button>
            ${SUBJECTS.map(s => `<button type="button" class="mw-chip mint ${state.subjFilter === s.id ? "active" : ""}" onclick="PBrainMissingWords.setSubjFilter('${s.id}')">${escapeHtml(s.name)}</button>`).join("")}
          </div>
        </div>

        <div class="mw-levels-grid">
          ${filtered.map(lvl => {
            const done = p.completedLevels.includes(lvl.levelNumber);
            const unlocked = done || p.unlockedLevels.includes(lvl.levelNumber);
            const bestSt = p.bestStars[lvl.levelNumber] || 0;
            const bestSc = p.bestScores[lvl.levelNumber] || 0;
            return `<button type="button" class="mw-level-card ${done ? "completed" : unlocked ? "unlocked" : "locked"}" ${unlocked ? `onclick="PBrainMissingWords.startLevel(${lvl.levelNumber})"` : "disabled"}>
              <div class="mw-level-top">
                <span class="mw-level-badge" style="background:${unlocked ? lvl.subject.accent : "#94A3B8"}">LVL ${lvl.levelNumber}</span>
                <span class="mw-level-state">${done ? "✓" : unlocked ? "▶" : "🔒"}</span>
              </div>
              <div class="mw-level-subj">${escapeHtml(lvl.subject.name)}</div>
              <div class="mw-level-meta"><span>${lvl.difficulty.label}</span><span>${displayGridSize(lvl)}×${displayGridSize(lvl)}</span></div>
              <div class="mw-level-foot">
                <span>${starsSvg(bestSt, 13)}</span>
                <span class="mw-level-pts">${bestSc > 0 ? bestSc + " pts" : unlocked ? "Play" : "Locked"}</span>
              </div>
            </button>`;
          }).join("")}
        </div>
      </div>
    `;
  }

  function renderPlaying(host) {
    const board = state.board;
    const placed = currentPlaced();
    if (!board || !placed) return renderLevels(host);
    const entry = placed.entry;
    const typed = selectedText();
    const solvedSet = new Set();
    board.placedWords.forEach(pw => {
      if (state.foundIds.includes(pw.entry.id)) {
        pw.coords.forEach(pt => solvedSet.add(coordKey(pt)));
      }
    });
    const hintSet = new Set(state.hintCoords.map(coordKey));
    const projStars = computeStars(state.totalHintsInLevel, state.wrongAttemptsInLevel);
    const foundCount = state.foundIds.length;
    const totalWords = board.placedWords.length;
    const pct = Math.round((foundCount / Math.max(1, totalWords)) * 100);
    const nextExists = board.level.levelNumber < LEVELS.length;

    const confettiBits = [
      ["8%", "#FF5F7E", "0s"], ["19%", "#FFC13B", "0.3s"], ["34%", "#38BDF8", "0.7s"],
      ["48%", "#34D399", "0.2s"], ["62%", "#A78BFA", "0.9s"], ["75%", "#FF9F43", "0.4s"],
      ["87%", "#FF5F7E", "0.6s"], ["92%", "#38BDF8", "1.1s"]
    ].map(([left, color, delay]) =>
      `<span class="mw-confetti-bit" style="left:${left};background:${color};animation-delay:${delay};"></span>`
    ).join("");

    host.innerHTML = `
      <div class="mw-shell mw-play-shell">
        <div class="mw-topbar">
          <button type="button" class="mw-icon-btn" onclick="PBrainMissingWords.openLevelMap()" aria-label="Back to Levels">←</button>
          <div class="mw-stars-row" aria-label="${projStars} of 5 stars">${starsSvg(projStars, 26)}</div>
          <span class="mw-subj-pill" style="color:${board.level.subject.accent};border-color:${board.level.subject.accent}55;background:${board.level.subject.accent}18">${escapeHtml(board.level.subject.shortLabel)}</span>
        </div>

        <div class="mw-banner compact">
          <div class="mw-banner-title">FIND THE<br/>MISSING WORDS</div>
          <div class="mw-banner-sub">${escapeHtml(board.level.subject.name)} • ${board.level.difficulty.label} • Word ${Math.min(foundCount + 1, totalWords)} of ${totalWords}</div>
        </div>

        <div class="mw-sentence-card ${state.errorShake ? "mw-shake" : ""} ${state.successPop ? "mw-pop" : ""}">
          <div class="mw-sentence-text">${escapeHtml(entry.sentence)}</div>
          <div class="mw-slots" id="mwSlots">
            ${Array.from({ length: entry.word.length }, (_, i) => {
              const ch = typed[i] || "";
              const cls = i < typed.length ? "filled" : (i === typed.length ? "active" : "");
              return `<div class="mw-slot ${cls}">${escapeHtml(ch)}</div>`;
            }).join("")}
          </div>
        </div>

        ${state.feedbackMsg ? `<div class="mw-feedback ${state.feedbackTone}">${escapeHtml(state.feedbackMsg)}</div>` : ""}

        <div class="mw-grid-wrap">
          <div class="mw-grid" id="mwGrid" style="--mw-n:${board.gridSize}">
            ${board.letters.map((row, r) => row.map((ch, c) => {
              const key = r + ":" + c;
              const selIdx = state.selectedCoords.findIndex(pt => pt.r === r && pt.c === c);
              const colorClass = TILE_PALETTE[(r * 3 + c * 5 + board.level.levelNumber) % TILE_PALETTE.length];
              const cls = [
                "mw-tile",
                colorClass,
                selIdx >= 0 ? "selected" : "",
                solvedSet.has(key) ? "solved" : "",
                hintSet.has(key) ? "hinted" : ""
              ].filter(Boolean).join(" ");
              return `<button type="button" class="${cls}" data-r="${r}" data-c="${c}" aria-label="Letter ${ch}">${escapeHtml(ch)}${selIdx >= 0 ? `<span class="mw-sel-order">${selIdx + 1}</span>` : ""}</button>`;
            }).join("")).join("")}
            <div class="mw-magnifier" id="mwMagnifier" style="display:none;" aria-hidden="true">
              <span class="mw-mag-letter"></span>
              <span class="mw-mag-glint"></span>
              <span class="mw-mag-handle"></span>
            </div>
          </div>
        </div>

        <div class="mw-actions">
          <button type="button" class="mw-btn-hint" onclick="PBrainMissingWords.requestHint()">💡 HINT</button>
          ${state.selectedCoords.length ? `<button type="button" class="mw-btn-clear" onclick="PBrainMissingWords.clearSelection()" aria-label="Clear selection">✕</button>` : ""}
          <button type="button" class="mw-btn-check" onclick="PBrainMissingWords.checkAnswer()">CHECK</button>
        </div>

        <div class="mw-progress-label">LEVEL ${board.level.levelNumber} • ${foundCount} / ${totalWords} WORDS FOUND</div>
        <div class="mw-progress-track"><div class="mw-progress-fill" style="width:${pct}%;"></div></div>

        ${state.celebrationVisible ? `
          <div class="mw-modal-backdrop" role="dialog" aria-modal="true" aria-label="Level complete celebration">
            <div class="mw-modal-card">
              <div class="mw-confetti-layer">${confettiBits}</div>
              <div class="mw-modal-badge">LEVEL ${board.level.levelNumber} COMPLETE!</div>
              <div class="mw-mascot-wrap">${mascotSvg()}</div>
              <div class="mw-modal-title">Well done, Programmer!</div>
              <div class="mw-modal-sub">${nextExists ? `All words found! Level ${board.level.levelNumber + 1} is now unlocked.` : "Incredible! You mastered every word in this level!"}</div>
              <div class="mw-stars-row center">${starsSvg(state.lastStars, 34)}</div>
              <div class="mw-score-pill">Score Earned: <strong>+${state.lastScore} pts</strong></div>
              <div class="mw-modal-btns">
                <button type="button" class="mw-btn-outline" onclick="PBrainMissingWords.openLevelMap()">ALL LEVELS</button>
                ${nextExists ? `<button type="button" class="mw-btn-check" onclick="PBrainMissingWords.goToNextLevel()">NEXT LEVEL</button>` : ""}
              </div>
            </div>
          </div>
        ` : ""}
      </div>
    `;

    wireGridPointerEvents();
    if (typeof requestAnimationFrame === "function") {
      requestAnimationFrame(() => positionMagnifier());
    }
  }

  function render() {
    const host = document.getElementById("mf-panel-missingwords");
    if (!host) return;
    if (state.mode === "playing" && state.board) renderPlaying(host);
    else renderLevels(host);
  }

  return {
    DIFFICULTIES,
    SUBJECTS,
    ALL_ENTRIES,
    LEVELS,
    buildBoard,
    displayGridSize,
    isStraightContiguousLine,
    computeStars,
    computeScore,
    render,
    startLevel,
    openLevelMap,
    setDiffFilter(d) { state.diffFilter = d; render(); },
    setSubjFilter(s) { state.subjFilter = s; render(); },
    toggleOrSelectTile,
    beginDrag,
    extendDrag,
    clearSelection,
    requestHint,
    checkAnswer,
    goToNextLevel,
    getState() { return state; }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainMissingWords;
}
