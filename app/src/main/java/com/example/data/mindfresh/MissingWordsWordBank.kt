package com.example.data.mindfresh

/**
 * Curated bank of 208 real, properly spelled, 100%-unique programming words and
 * incomplete sentences across 13 subjects (C, C++, Java, Python, HTML, CSS,
 * JavaScript, R, SQL, DSA, Linux, AI, Machine Learning) and 4 difficulty tiers
 * (Beginner, Intermediate, Advanced, Expert). Organized into 52 levels of 4 words each.
 */
object MissingWordsWordBank {

  private fun mw(
    subject: MissingWordsSubject,
    diff: MissingWordsDifficulty,
    idx: Int,
    sentence: String,
    word: String,
    hint: String
  ): MissingWordEntry = MissingWordEntry(
    id = "mw_${subject.id}_${diff.name.lowercase()}_$idx",
    subject = subject,
    difficulty = diff,
    sentenceWithBlank = sentence,
    missingWord = word.uppercase(),
    hint = hint
  )

  val allEntries: List<MissingWordEntry> by lazy {
    listOf(
      // --- C (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.C, MissingWordsDifficulty.BEGINNER, 1, "EVERY C PROGRAM STARTS EXECUTION IN THE _____ FUNCTION.", "MAIN", "Entry point function returning int."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.BEGINNER, 2, "USE THE _____ KEYWORD TO EXIT A LOOP IMMEDIATELY.", "BREAK", "Jumps out of for, while, or switch."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.BEGINNER, 3, "THE _____ TYPE STORES A SINGLE CHARACTER IN C.", "CHAR", "Usually takes 1 byte of memory."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.BEGINNER, 4, "USE _____ TO PRINT FORMATTED OUTPUT TO STDOUT.", "PRINTF", "Declared inside <stdio.h>."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.INTERMEDIATE, 1, "USE _____ TO GET THE BYTE SIZE OF A C TYPE.", "SIZEOF", "Compile-time operator returning size_t."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.INTERMEDIATE, 2, "A _____ GROUPS DIFFERENT FIELDS UNDER ONE NAME.", "STRUCT", "Composite record type in C."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.INTERMEDIATE, 3, "THE _____ FUNCTION ALLOCATES HEAP MEMORY IN C.", "MALLOC", "Declared in <stdlib.h>."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.INTERMEDIATE, 4, "A _____ STORES THE ADDRESS OF ANOTHER VARIABLE.", "POINTER", "Declared with the asterisk * operator."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.ADVANCED, 1, "ALL MEMBERS OF A _____ SHARE ONE MEMORY BLOCK.", "UNION", "Total size equals its largest field."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO ALLOCATE ZERO-FILLED ARRAY MEMORY.", "CALLOC", "Takes item count and item size."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.ADVANCED, 3, "THE _____ KEYWORD CREATES AN ALIAS FOR A TYPE.", "TYPEDEF", "Simplifies struct and pointer declarations."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.ADVANCED, 4, "USE _____ TO CREATE A PREPROCESSOR MACRO.", "DEFINE", "Directive written after the # symbol."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.EXPERT, 1, "USE _____ TO REFERENCE A GLOBAL FROM ANOTHER FILE.", "EXTERN", "Gives external linkage without allocating."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.EXPERT, 2, "CALL _____ TO RESIZE AN EXISTING HEAP BUFFER.", "REALLOC", "Preserves existing data while resizing."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.EXPERT, 3, "USE _____ TO PREVENT POINTER MEMORY LEAKS.", "FREE", "Releases heap blocks allocated by malloc."),
      mw(MissingWordsSubject.C, MissingWordsDifficulty.EXPERT, 4, "A _____ VARIABLE KEEPS ITS VALUE BETWEEN CALLS.", "STATIC", "Preserves local state across invocations."),

      // --- C++ (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO WRITE OUTPUT TO THE C++ CONSOLE.", "COUT", "Stream object inside <iostream>."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.BEGINNER, 2, "A _____ DEFINES DATA AND METHODS FOR OBJECTS.", "CLASS", "Defaults its members to private."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.BEGINNER, 3, "THE _____ TYPE REPRESENTS TRUE OR FALSE IN C++.", "BOOL", "Stores logical truth values."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.BEGINNER, 4, "USE _____ TO READ USER INPUT FROM KEYBOARD.", "CIN", "Used with the >> extraction operator."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.INTERMEDIATE, 1, "THE STL _____ IS A RESIZABLE CONTIGUOUS ARRAY.", "VECTOR", "Supports push_back() and fast indexing."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.INTERMEDIATE, 2, "USE _____ TO HIDE CLASS INTERNALS FROM CALLERS.", "PRIVATE", "Accessible only inside the same class."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.INTERMEDIATE, 3, "A _____ FUNCTION ENABLES RUNTIME POLYMORPHISM.", "VIRTUAL", "Dispatched dynamically via vtable."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.INTERMEDIATE, 4, "USE _____ TO LET C++ DEDUCE A VARIABLE'S TYPE.", "AUTO", "Introduced for type inference in C++11."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.ADVANCED, 1, "A _____ ALLOWS ACCESS TO PRIVATE CLASS FIELDS.", "FRIEND", "Breaks encapsulation cleanly when needed."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO HINT COMPILER TO EXPAND A BODY.", "INLINE", "Avoids small function call overhead."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.ADVANCED, 3, "USE _____ TO FREE OWNED MEMORY AUTOMATICALLY.", "UNIQUE", "Used with std::unique_ptr in RAII."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.ADVANCED, 4, "THE _____ BLOCK ENCLOSES CODE THAT MAY THROW EXCEPTIONS.", "TRY", "Starts an exception-handling block."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.EXPERT, 1, "USE _____ TO ALLOW MODIFYING CONST OBJECT STATE.", "MUTABLE", "Helpful for internal mutexes or caches."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.EXPERT, 2, "USE _____ TO BLOCK SUBCLASSES FROM OVERRIDING.", "FINAL", "Seals a class or virtual member."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.EXPERT, 3, "A _____ SMART POINTER SHARES REFERENCE COUNTS.", "SHARED", "Part of std::shared_ptr ownership."),
      mw(MissingWordsSubject.CPP, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO TRANSFER RESOURCES WITHOUT COPYING.", "MOVE", "Casts an lvalue into an rvalue reference."),

      // --- JAVA (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO CREATE A FRESH JAVA OBJECT INSTANCE.", "NEW", "Allocates memory on the JVM heap."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.BEGINNER, 2, "A _____ METHOD RETURNS NO VALUE TO ITS CALLER.", "VOID", "Used for action-only methods."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.BEGINNER, 3, "USE _____ TO REFER TO THE CURRENT OBJECT.", "THIS", "Distinguishes fields from parameters."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.BEGINNER, 4, "THE _____ TYPE STORES TEXT SEQUENCES IN JAVA.", "STRING", "Immutable sequence of characters."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.INTERMEDIATE, 1, "A CLASS USES _____ TO INHERIT A SUPERCLASS.", "EXTENDS", "Supports single class inheritance."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.INTERMEDIATE, 2, "USE _____ TO CALL A PARENT CLASS CONSTRUCTOR.", "SUPER", "Accesses overridden base members."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.INTERMEDIATE, 3, "THE _____ BLOCK ALWAYS RUNS AFTER TRY-CATCH.", "FINALLY", "Ideal for releasing open resources."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.INTERMEDIATE, 4, "USE _____ TO CREATE A CLASS-LEVEL MEMBER.", "METHOD", "Reusable behavior attached to a class."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.ADVANCED, 1, "JAVA _____ SYNTAX REPRESENTS ANONYMOUS FUNCTIONS.", "LAMBDA", "Written using the arrow -> operator."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO PROCESS COLLECTIONS DECLARATIVELY.", "STREAM", "Chains filter(), map(), and collect()."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.ADVANCED, 3, "A JAVA _____ DEFINES AN IMMUTABLE DATA CARRIER.", "RECORD", "Auto-generates getters and equals()."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.ADVANCED, 4, "AN _____ HOLDS A FIXED SET OF NAMED CONSTANTS.", "ENUM", "Type-safe constant enumeration."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.EXPERT, 1, "A _____ CLASS LIMITS WHICH SUBTYPES EXTEND IT.", "SEALED", "Creates closed inheritance hierarchies."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.EXPERT, 2, "THE _____ CLASS RUNS CONCURRENT JVM TASKS.", "THREAD", "Lightweight execution path in Java."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.EXPERT, 3, "USE _____ TO SIGNAL AN ERROR CONDITION IN JAVA.", "THROW", "Triggers exception unwinding."),
      mw(MissingWordsSubject.JAVA, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO GROUP RELATED JAVA CLASSES.", "PACKAGE", "Maps directly to folder namespaces."),

      // --- PYTHON (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO DISPLAY VALUES IN PYTHON OUTPUT.", "PRINT", "Built-in console output function."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.BEGINNER, 2, "A PYTHON _____ IS AN ORDERED, MUTABLE SEQUENCE.", "LIST", "Written using square brackets []."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.BEGINNER, 3, "USE _____ TO DECLARE A FUNCTION IN PYTHON.", "DEF", "Three-letter keyword before name."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.BEGINNER, 4, "A _____ IS AN IMMUTABLE ORDERED SEQUENCE.", "TUPLE", "Written with parentheses ()."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.INTERMEDIATE, 1, "USE _____ TO LOAD EXTERNAL PYTHON LIBRARIES.", "IMPORT", "Brings modules into the current scope."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.INTERMEDIATE, 2, "A PYTHON _____ MAPS UNIQUE KEYS TO VALUES.", "DICT", "Written with curly braces {k: v}."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.INTERMEDIATE, 3, "USE _____ TO AUTO-CLOSE OPENED FILE HANDLES.", "WITH", "Runs context manager cleanup safely."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.INTERMEDIATE, 4, "USE _____ TO LOOP OVER NUMBERS FROM 0 TO N-1.", "RANGE", "Produces a lazy integer sequence."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.ADVANCED, 1, "USE _____ TO EMIT LAZY VALUES IN A GENERATOR.", "YIELD", "Pauses local state between next() calls."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO PAUSE INSIDE AN ASYNC COROUTINE.", "AWAIT", "Waits cleanly for an awaitable task."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.ADVANCED, 3, "USE _____ TO DEFINE AN ASYNCHRONOUS FUNCTION.", "ASYNC", "Placed directly before def."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.ADVANCED, 4, "USE _____ TO RETURN AN EMPTY PLACEHOLDER VALUE.", "NONE", "Python singleton representing absence."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.EXPERT, 1, "THE _____ MODULE ENFORCES ABSTRACT BASE CLASSES.", "ABC", "Supports @abstractmethod contracts."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.EXPERT, 2, "DEFINE _____ TO REDUCE PER-OBJECT RAM IN PYTHON.", "SLOTS", "Written as __slots__ inside a class."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.EXPERT, 3, "THE _____ METHOD INITIALIZES A NEW INSTANCE.", "INIT", "Constructor written as __init__."),
      mw(MissingWordsSubject.PYTHON, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO TRIGGER AN INTENTIONAL EXCEPTION.", "RAISE", "Python equivalent of throw."),

      // --- HTML (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.BEGINNER, 1, "THE _____ TAG CREATES A CLICKABLE HYPERLINK.", "ANCHOR", "Written as <a> with an href attribute."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.BEGINNER, 2, "USE THE _____ TAG TO EMBED A WEB PHOTO.", "IMG", "Needs src and alt attributes."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.BEGINNER, 3, "THE _____ TAG COLLECTS TEXT, EMAIL, OR FILES.", "INPUT", "Core interactive HTML form control."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.BEGINNER, 4, "USE _____ AS A GENERIC BLOCK-LEVEL WRAPPER.", "DIV", "Non-semantic layout container."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.INTERMEDIATE, 1, "USE _____ FOR INTRODUCTORY TOP PAGE CONTENT.", "HEADER", "Semantic banner landmark element."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.INTERMEDIATE, 2, "THE _____ TAG GROUPS MAIN NAVIGATION LINKS.", "NAV", "Helps screen readers locate menus."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.INTERMEDIATE, 3, "USE _____ FOR SELF-CONTAINED BLOG ENTRIES.", "ARTICLE", "Semantic content container tag."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.INTERMEDIATE, 4, "THE _____ TAG HOLDS BOTTOM COPYRIGHT DETAILS.", "FOOTER", "Closing semantic landmark element."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.ADVANCED, 1, "USE _____ TO DRAW 2D GRAPHICS WITH SCRIPT.", "CANVAS", "Dynamic bitmap drawing surface."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.ADVANCED, 2, "THE _____ TAG PAIRS MEDIA WITH A CAPTION.", "FIGURE", "Commonly wraps images and figcaption."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.ADVANCED, 3, "USE _____ FOR NATIVE ACCESSIBLE MODAL POPUPS.", "DIALOG", "Opened via .showModal() method."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.ADVANCED, 4, "USE _____ FOR CRISP SCALABLE VECTOR ICONS.", "SVG", "Stays sharp at every screen zoom."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.EXPERT, 1, "USE _____ TO PROVIDE IMAGE ACCESSIBILITY TEXT.", "ALT", "Displayed if an image fails to load."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.EXPERT, 2, "THE _____ ATTRIBUTE DELAYS SCRIPT EXECUTION.", "DEFER", "Runs after HTML parsing finishes."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.EXPERT, 3, "USE _____ TO BIND TEXT CAPTIONS TO INPUTS.", "LABEL", "Connected using matching for/id values."),
      mw(MissingWordsSubject.HTML, MissingWordsDifficulty.EXPERT, 4, "USE _____ FOR EXPANDABLE ACCORDION CONTENT.", "DETAILS", "Pairs directly with <summary> tag."),

      // --- CSS (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO STYLE FOREGROUND TEXT HUE.", "COLOR", "Accepts hex, rgb, or named hues."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.BEGINNER, 2, "THE _____ PROPERTY ADDS INNER BOX BREATHING ROOM.", "PADDING", "Space inside the element border."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.BEGINNER, 3, "USE _____ TO ADD OUTER SPACE AROUND BOXES.", "MARGIN", "Separates adjacent elements cleanly."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.BEGINNER, 4, "THE _____ PROPERTY ROUNDS ELEMENT CORNERS.", "RADIUS", "Used in border-radius declarations."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.INTERMEDIATE, 1, "CSS _____ ARRANGES ITEMS IN ONE AXIS EASILY.", "FLEXBOX", "Activated with display: flex."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.INTERMEDIATE, 2, "CSS _____ BUILDS 2D ROW-AND-COLUMN LAYOUTS.", "GRID", "Controls rows and columns together."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.INTERMEDIATE, 3, "USE _____ TO ADJUST AN ELEMENT TRANSPARENCY.", "OPACITY", "Ranges smoothly between 0 and 1."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.INTERMEDIATE, 4, "USE _____ TO SET THE VISIBLE THICKNESS FRAME.", "BORDER", "Combines width, style, and color."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.ADVANCED, 1, "THE _____ POSITION PINS A HEADER ON SCROLL.", "STICKY", "Hybrid of relative and fixed."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO ADD SOFT ELEVATION TO CARDS.", "SHADOW", "Written via box-shadow property."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.ADVANCED, 3, "USE _____ TO POSITION TEXT LEFT, RIGHT, OR CENTER.", "ALIGN", "Used in text-align and align-items."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.ADVANCED, 4, "USE _____ TO SET SPACE BETWEEN FLEX CHILDREN.", "GAP", "Replaces awkward child margin hacks."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.EXPERT, 1, "THE _____ VALUE COPIES THE PARENT STYLE RULE.", "INHERIT", "Pulls computed property from parent."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.EXPERT, 2, "CSS _____ QUERIES ADAPT UI TO SCREEN SIZES.", "MEDIA", "Written with @media breakpoints."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.EXPERT, 3, "THE _____ POSITION LOCKS UI TO THE VIEWPORT.", "FIXED", "Stays anchored during page scrolling."),
      mw(MissingWordsSubject.CSS, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO RESIZE OR ROTATE ELEMENTS ON GPU.", "SCALE", "Smooth function inside transform."),

      // --- JAVASCRIPT (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO DECLARE A BLOCK-SCOPED CONSTANT.", "CONST", "Cannot be reassigned after creation."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.BEGINNER, 2, "USE _____ FOR A REASSIGNABLE BLOCK VARIABLE.", "LET", "Modern safe alternative to var."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.BEGINNER, 3, "THE _____ OBJECT PRINTS LOGS IN DEVTOOLS.", "CONSOLE", "Commonly used with .log()."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.BEGINNER, 4, "USE _____ TO TURN JSON TEXT INTO AN OBJECT.", "PARSE", "Static helper on global JSON."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.INTERMEDIATE, 1, "A _____ TRACKS AN EVENTUAL ASYNC VALUE.", "PROMISE", "Can be pending, resolved, or rejected."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.INTERMEDIATE, 2, "USE _____ TO TRANSFORM EVERY ARRAY ITEM.", "MAP", "Returns a new array of equal length."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.INTERMEDIATE, 3, "USE _____ TO KEEP ONLY MATCHING ARRAY ITEMS.", "FILTER", "Selects elements passing a predicate."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.INTERMEDIATE, 4, "USE _____ TO REQUEST DATA FROM HTTP APIS.", "FETCH", "Returns a Promise for the response."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.ADVANCED, 1, "A _____ CAPTURES OUTER LEXICAL VARIABLES.", "CLOSURE", "Retains scope after outer return."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO FOLD AN ARRAY INTO ONE RESULT.", "REDUCE", "Accepts an accumulator callback."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.ADVANCED, 3, "THE _____ OBJECT STORES UNIQUE VALUES ONLY.", "SET", "Provides fast O(1) .has() checks."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.ADVANCED, 4, "USE _____ TO INSERT OR REMOVE ITEMS IN PLACE.", "SPLICE", "Mutates array elements at an index."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.EXPERT, 1, "USE _____ TO INTERCEPT OBJECT READS AND WRITES.", "PROXY", "Powers modern reactivity engines."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.EXPERT, 2, "A _____ PRIMITIVE IS ALWAYS UNIQUE AS A KEY.", "SYMBOL", "Introduced in ES6 for hidden keys."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.EXPERT, 3, "EVENTS _____ UPWARD FROM CHILD TO PARENT DOM.", "BUBBLE", "Stopped using stopPropagation()."),
      mw(MissingWordsSubject.JAVASCRIPT, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO LOCK AN OBJECT AGAINST EDITS.", "FREEZE", "Called via Object.freeze(obj)."),

      // --- R (16 unique real words, 2-7 letters) ---
      mw(MissingWordsSubject.R, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO COMPUTE A VECTOR AVERAGE IN R.", "MEAN", "Add na.rm = TRUE to ignore NAs."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.BEGINNER, 2, "USE _____ TO ADD ALL NUMERIC VECTOR VALUES.", "SUM", "Returns the arithmetic total."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.BEGINNER, 3, "USE _____ TO PREVIEW THE FIRST SIX TABLE ROWS.", "HEAD", "Quick exploratory inspection call."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.BEGINNER, 4, "USE _____ TO PREVIEW THE FINAL SIX TABLE ROWS.", "TAIL", "Shows the bottom of a data frame."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.INTERMEDIATE, 1, "A _____ STORES CATEGORICAL LEVELS IN R.", "FACTOR", "Ideal for nominal or ordinal data."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.INTERMEDIATE, 2, "USE _____ TO FIND THE MIDDLE SORTED VALUE.", "MEDIAN", "Resistant to extreme outlier spikes."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.INTERMEDIATE, 3, "A _____ STORES 2D VALUES OF ONE DATA TYPE.", "MATRIX", "Created via matrix(data, nrow)."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.INTERMEDIATE, 4, "A _____ IS A MODERN TIDYVERSE DATA FRAME.", "TIBBLE", "Prints cleanly with column types."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.ADVANCED, 1, "USE _____ TO APPLY A FUNCTION OVER A LIST.", "LAPPLY", "Always returns a list output."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO SIMPLIFY LIST RESULTS TO VECTORS.", "SAPPLY", "User-friendly wrapper over lapply."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.ADVANCED, 3, "THE _____ PACKAGE CREATES LAYERED R CHARTS.", "GGPLOT", "Follows the Grammar of Graphics."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.ADVANCED, 4, "USE _____ TO REMOVE NA VALUES FROM VECTORS.", "OMIT", "Part of the na.omit() helper."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.EXPERT, 1, "USE _____ TO BUILD INTERACTIVE R WEB APPS.", "SHINY", "Reactive dashboard framework in R."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.EXPERT, 2, "USE _____ TO ADD NEW DPLYR DERIVED COLUMNS.", "MUTATE", "Transforms data frames inside pipes."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.EXPERT, 3, "USE _____ TO CREATE A QUICK BASE SCATTERPLOT.", "PLOT", "Core built-in R graphing function."),
      mw(MissingWordsSubject.R, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO MERGE COLUMNS SIDE BY SIDE.", "CBIND", "Short for column-bind in R."),

      // --- SQL (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO READ COLUMNS FROM A SQL TABLE.", "SELECT", "Opening keyword of read queries."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.BEGINNER, 2, "THE _____ CLAUSE FILTERS INDIVIDUAL ROWS.", "WHERE", "Applied before GROUP BY aggregation."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.BEGINNER, 3, "USE _____ TO ADD NEW ROWS INTO A TABLE.", "INSERT", "Paired with INTO and VALUES."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.BEGINNER, 4, "USE _____ TO EDIT EXISTING DATABASE RECORDS.", "UPDATE", "Modify matching rows with SET."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.INTERMEDIATE, 1, "USE _____ TO COMBINE RELATED TABLES BY KEY.", "JOIN", "INNER, LEFT, RIGHT, and FULL."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.INTERMEDIATE, 2, "THE _____ CLAUSE FILTERS GROUPED SUMMARIES.", "HAVING", "Evaluated after GROUP BY runs."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.INTERMEDIATE, 3, "USE _____ TO REMOVE MATCHING ROWS FROM TABLE.", "DELETE", "Supports rollback in transactions."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.INTERMEDIATE, 4, "USE _____ TO CAP RETURNED QUERY ROW COUNT.", "LIMIT", "Caps result set size cleanly."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.ADVANCED, 1, "ADD AN _____ TO SPEED UP COLUMN SEARCHES.", "INDEX", "Commonly backed by a B+ tree."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO SAVE TRANSACTION WRITES DURABLY.", "COMMIT", "Finalizes pending ACID changes."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.ADVANCED, 3, "A _____ IS A SAVED VIRTUAL TABLE QUERY.", "VIEW", "Simplifies reusable complex joins."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.ADVANCED, 4, "USE _____ FUNCTIONS TO RANK OVER PARTITIONS.", "WINDOW", "Written with OVER (PARTITION BY ...)."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.EXPERT, 1, "USE _____ TO ORGANIZE TABLES IN NAMESPACES.", "SCHEMA", "Logical database container structure."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.EXPERT, 2, "USE _____ TO EMPTY ALL TABLE ROWS INSTANTLY.", "DROP", "Removes a table or schema definition."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.EXPERT, 3, "USE _____ TO MODIFY AN EXISTING TABLE COLUMN.", "ALTER", "Changes DDL structure safely."),
      mw(MissingWordsSubject.SQL, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO TALLY MATCHING NON-NULL VALUES.", "COUNT", "Essential SQL aggregate function."),

      // --- DSA (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.BEGINNER, 1, "A _____ USES LAST-IN FIRST-OUT (LIFO) ORDER.", "STACK", "Supports push and pop in O(1)."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.BEGINNER, 2, "A _____ USES FIRST-IN FIRST-OUT (FIFO) ORDER.", "QUEUE", "Drives level-order BFS traversals."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.BEGINNER, 3, "AN _____ STORES ITEMS IN CONTIGUOUS SLOTS.", "ARRAY", "Allows O(1) index access."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.BEGINNER, 4, "A _____ CONNECTS VERTICES USING EDGES.", "GRAPH", "Models networks, roads, and dependencies."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.INTERMEDIATE, 1, "A _____ KEEPS THE MIN OR MAX AT THE ROOT.", "HEAP", "Backs fast priority queues."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.INTERMEDIATE, 2, "A _____ STORES WORDS BY SHARED PREFIXES.", "TRIE", "Ideal for autocomplete lookups."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.INTERMEDIATE, 3, "_____ SEARCH HALVES SORTED INPUT EACH STEP.", "BINARY", "Runs in logarithmic O(log N) time."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.INTERMEDIATE, 4, "_____ SORT SPLITS AND MERGES SUBARRAYS.", "MERGE", "Guaranteed stable O(N log N) sort."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.ADVANCED, 1, "_____ VISITS GRAPH NODES LEVEL BY LEVEL.", "BFS", "Breadth-First Search using a queue."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.ADVANCED, 2, "_____ EXPLORES ONE BRANCH FULLY FIRST.", "DFS", "Depth-First Search via stack/recursion."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.ADVANCED, 3, "_____ SORT PICKS A PIVOT TO PARTITION DATA.", "QUICK", "Fast in-place average O(N log N) sort."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.ADVANCED, 4, "A _____ MAPS KEYS TO BUCKETS FOR O(1) GET.", "HASH", "Core technique behind HashMaps."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.EXPERT, 1, "AN _____ TREE BALANCES HEIGHT BY ROTATIONS.", "AVL", "Named after Adelson-Velsky & Landis."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.EXPERT, 2, "_____ TECHNIQUES PICK BEST LOCAL CHOICES.", "GREEDY", "Works for MST and Huffman coding."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.EXPERT, 3, "A _____ NODE POINTS TO LEFT AND RIGHT KIDS.", "TREE", "Hierarchical acyclic graph structure."),
      mw(MissingWordsSubject.DSA, MissingWordsDifficulty.EXPERT, 4, "A _____ IS A DIRECTED GRAPH WITH ZERO CYCLES.", "DAG", "Directed Acyclic Graph for topo sort."),

      // --- LINUX (16 unique real words, 2-7 letters) ---
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.BEGINNER, 1, "USE _____ TO SHOW YOUR CURRENT FOLDER PATH.", "PWD", "Prints working directory."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.BEGINNER, 2, "USE _____ TO SEARCH TEXT LINES BY PATTERN.", "GREP", "Essential CLI filtering utility."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.BEGINNER, 3, "USE _____ TO LIST DIRECTORY CONTENTS.", "LS", "Try -la to see hidden files."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.BEGINNER, 4, "USE _____ TO PRINT A FILE TO THE TERMINAL.", "CAT", "Short for concatenate."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.INTERMEDIATE, 1, "USE _____ TO UPDATE FILE RWX PERMISSIONS.", "CHMOD", "Modifies read, write, execute bits."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.INTERMEDIATE, 2, "USE _____ TO SEARCH FILES ACROSS FOLDERS.", "FIND", "Matches name, type, size, or mtime."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.INTERMEDIATE, 3, "USE _____ TO CHANGE FILE OWNER AND GROUP.", "CHOWN", "Updates user:group ownership."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.INTERMEDIATE, 4, "USE _____ FOR ENCRYPTED REMOTE LOGIN.", "SSH", "Secure Shell over port 22."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.ADVANCED, 1, "USE _____ FOR INLINE STREAM TEXT EDITING.", "SED", "Transforms text inside pipelines."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.ADVANCED, 2, "USE _____ TO ANALYZE DELIMITED TEXT FIELDS.", "AWK", "Column-aware scripting utility."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.ADVANCED, 3, "USE _____ TO SCHEDULE REPEATED LINUX TASKS.", "CRON", "Configured via crontab entries."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.ADVANCED, 4, "USE _____ TO BUNDLE AND COMPRESS FOLDERS.", "TAR", "Often used with -czf and -xzf flags."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.EXPERT, 1, "EVERY LINUX FILE HAS A METADATA _____.", "INODE", "Tracks permissions and disk blocks."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.EXPERT, 2, "USE _____ TO INSPECT PROCESS SYSTEM CALLS.", "STRACE", "Traces live kernel syscalls."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.EXPERT, 3, "USE _____ TO TERMINATE A STUCK PROCESS ID.", "KILL", "Sends POSIX signals like SIGTERM."),
      mw(MissingWordsSubject.LINUX, MissingWordsDifficulty.EXPERT, 4, "USE _____ TO CREATE A NEW CHILD PROCESS.", "FORK", "Duplicates caller address space."),

      // --- AI (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.BEGINNER, 1, "AN AI _____ PERCEIVES AND ACTS IN A WORLD.", "AGENT", "Combines sensors with actuators."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.BEGINNER, 2, "A _____ IS A LARGE LANGUAGE MODEL.", "LLM", "Generates coherent text and code."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.BEGINNER, 3, "INPUT INSTRUCTIONS FOR AN LLM ARE A _____.", "PROMPT", "Steers reasoning and answer format."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.BEGINNER, 4, "A _____ REPRESENTS ONE SNAPSHOT IN A SEARCH SPACE.", "STATE", "Models each step of problem space."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.INTERMEDIATE, 1, "_____ GROUNDS LLMS WITH RETRIEVED DOCUMENTS.", "RAG", "Retrieval-Augmented Generation."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.INTERMEDIATE, 2, "MODELS SPLIT RAW TEXT INTO SUBWORD _____.", "TOKEN", "Fundamental unit of LLM processing."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.INTERMEDIATE, 3, "_____ SEARCH COMBINES COST AND HEURISTIC.", "ASTAR", "Evaluates f(n) = g(n) + h(n)."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.INTERMEDIATE, 4, "AN _____ MAPS TEXT INTO SEMANTIC NUMERIC SPACE.", "EMBED", "Used in similarity search and RAG."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.ADVANCED, 1, "_____ THEOREM UPDATES PROBABILITY BELIEFS.", "BAYES", "Links priors with new evidence."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.ADVANCED, 2, "A _____ MAPS STATES TO OPTIMAL ACTIONS.", "POLICY", "Core output of reinforcement learning."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.ADVANCED, 3, "_____ SEARCH PLAYS TWO-PLAYER BOARD GAMES.", "ALPHA", "Part of Alpha-Beta pruning."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.ADVANCED, 4, "_____ GUIDES AGENTS TOWARD BETTER GOALS.", "REWARD", "Numeric feedback signal in RL."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.EXPERT, 1, "A _____ SOLVES CONSTRAINT RULE PROBLEMS.", "CSP", "Constraint Satisfaction Problem."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.EXPERT, 2, "_____ MODELS SEQUENTIAL BELLMAN DECISIONS.", "MDP", "Markov Decision Process."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.EXPERT, 3, "_____ ALIGNS LLMS WITH HUMAN PREFERENCES.", "RLHF", "RL from Human Feedback."),
      mw(MissingWordsSubject.AI, MissingWordsDifficulty.EXPERT, 4, "A _____ IS A TEXT INPUT OR OUTPUT CAP.", "CONTEXT", "Window of tokens a model sees at once."),

      // --- MACHINE LEARNING (16 unique real words, 3-7 letters) ---
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.BEGINNER, 1, "THE _____ IS THE OUTPUT VALUE TO PREDICT.", "TARGET", "Known answer during supervised runs."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.BEGINNER, 2, "A _____ MEASURES PREDICTION ERROR SIZE.", "LOSS", "Minimized by optimizer updates."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.BEGINNER, 3, "ONE FULL PASS OVER TRAINING DATA IS AN _____.", "EPOCH", "Deep nets train over many epochs."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.BEGINNER, 4, "A _____ LEARNS PATTERNS FROM DATA EXAMPLES.", "MODEL", "Outputs predictions on unseen input."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.INTERMEDIATE, 1, "_____ ERROR COMES FROM UNDERFITTING MODELS.", "BIAS", "Happens when model is too simple."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.INTERMEDIATE, 2, "_____ CLUSTERS UNLABELED DATA BY CENTROIDS.", "KMEANS", "Iterative unsupervised grouping."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.INTERMEDIATE, 3, "_____ MEASURES FOUND POSITIVES OUT OF ALL.", "RECALL", "Vital metric for medical screening."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.INTERMEDIATE, 4, "SPLIT DATA INTO _____ AND TEST PORTIONS.", "TRAIN", "Prevents evaluating on memorized rows."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.ADVANCED, 1, "_____ CLAMPS NEGATIVE NEURON VALUES TO ZERO.", "RELU", "Rectified Linear Unit: max(0, x)."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.ADVANCED, 2, "_____ REDUCES DIMENSIONS BY VARIANCE AXES.", "PCA", "Principal Component Analysis."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.ADVANCED, 3, "A _____ IS A SINGLE MINI-GROUP OF EXAMPLES.", "BATCH", "Controls GPU memory and step noise."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.ADVANCED, 4, "_____ CURVES SHOW MODEL SENSITIVITY VS FPR.", "ROC", "Paired with AUC evaluation score."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.EXPERT, 1, "_____ APPLIES L2 WEIGHT PENALTY SHRINKAGE.", "RIDGE", "Reduces multicollinearity smoothly."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.EXPERT, 2, "_____ APPLIES L1 PENALTY FOR SPARSE WEIGHTS.", "LASSO", "Zeros out irrelevant input features."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.EXPERT, 3, "THE _____ IS A FAST ADAPTIVE OPTIMIZER.", "ADAM", "Combines momentum and RMSProp."),
      mw(MissingWordsSubject.ML, MissingWordsDifficulty.EXPERT, 4, "_____ IS THE RATE OF LEARNING WEIGHT STEPS.", "SLOPE", "Derivative guiding gradient descent.")
    )
  }

  /**
   * 52 progressive levels:
   * - Levels 1..13: Beginner (one level per subject)
   * - Levels 14..26: Intermediate
   * - Levels 27..39: Advanced
   * - Levels 40..52: Expert
   */
  val levels: List<MissingWordLevel> by lazy {
    buildList {
      var levelNum = 1
      for (diff in MissingWordsDifficulty.entries) {
        for (subj in MissingWordsSubject.entries) {
          val words = allEntries.filter { it.subject == subj && it.difficulty == diff }
          add(
            MissingWordLevel(
              levelNumber = levelNum++,
              subject = subj,
              difficulty = diff,
              words = words
            )
          )
        }
      }
    }
  }

  fun levelByNumber(number: Int): MissingWordLevel =
    levels.firstOrNull { it.levelNumber == number } ?: levels.first()
}
