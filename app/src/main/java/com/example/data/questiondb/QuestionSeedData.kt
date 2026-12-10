package com.example.data.questiondb

object QuestionSeedData {

  const val SUBJECT_AI = "AI"
  const val SUBJECT_LINUX = "Linux"
  const val SUBJECT_C = "C"
  const val SUBJECT_CPP = "C++"
  const val SUBJECT_PYTHON = "Python"
  const val SUBJECT_JAVA = "Java"
  const val SUBJECT_HTML_CSS = "HTML & CSS"
  const val SUBJECT_R = "R Programming"

  val supportedSubjects: List<String> = listOf(
    SUBJECT_AI,
    SUBJECT_LINUX,
    SUBJECT_C,
    SUBJECT_CPP,
    SUBJECT_PYTHON,
    SUBJECT_JAVA,
    SUBJECT_HTML_CSS,
    SUBJECT_R
  )

  fun buildInitialQuestions(baseTimestamp: Long = 1_700_000_000_000L): List<Question> {
    val raw = listOf(
      // ==================== AI ====================
      Question(
        subject = SUBJECT_AI,
        questionText = "Which mechanism allows a Transformer model to weigh relationships between all tokens in a sequence simultaneously?",
        options = listOf("Self-Attention", "Max Pooling", "K-Means Clustering", "Dropout"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "Self-Attention computes Query, Key, and Value dot products across the sequence in parallel."
      ),
      Question(
        subject = SUBJECT_AI,
        questionText = "What is the primary purpose of Retrieval-Augmented Generation (RAG) in LLM applications?",
        options = listOf(
          "Replacing tokenizers with ASCII lookup",
          "Grounding responses in external up-to-date retrieved context",
          "Eliminating gradient descent during pre-training",
          "Quantizing weights to 1-bit integers"
        ),
        correctAnswerIndex = 1,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "RAG injects relevant retrieved documents into the prompt to reduce hallucinations and surface fresh knowledge."
      ),
      Question(
        subject = SUBJECT_AI,
        questionText = "Why are dot-product attention scores scaled by 1 / sqrt(d_k) before Softmax?",
        options = listOf(
          "To convert float32 tensors into int8",
          "To keep variance near 1 so Softmax avoids vanishing gradients",
          "To drop negative token embeddings",
          "To disable causal masking"
        ),
        correctAnswerIndex = 1,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "Large dot products push Softmax into saturation zones where gradients approach zero.",
        codeSnippet = "Attention(Q, K, V) = softmax((Q * K^T) / sqrt(d_k)) * V"
      ),
      Question(
        subject = SUBJECT_AI,
        questionText = "How does LoRA (Low-Rank Adaptation) reduce VRAM usage when fine-tuning foundation models?",
        options = listOf(
          "By retraining all weights in FP64",
          "By freezing base weights and training small low-rank matrices A and B",
          "By deleting feed-forward sublayers",
          "By replacing attention with decision trees"
        ),
        correctAnswerIndex = 1,
        difficultyLevel = DifficultyLevel.HARD,
        explanation = "LoRA freezes original weights W0 and learns low-rank updates ΔW = B·A with rank r << d."
      ),

      // ==================== LINUX ====================
      Question(
        subject = SUBJECT_LINUX,
        questionText = "What permissions does `chmod 750 deploy.sh` assign to Owner, Group, and Others?",
        options = listOf(
          "Owner: rwx, Group: r-x, Others: ---",
          "Owner: rw-, Group: r-x, Others: r--",
          "Owner: rwx, Group: rw-, Others: --x",
          "Owner: r-x, Group: rwx, Others: ---"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "7 = 4+2+1 (rwx), 5 = 4+1 (r-x), and 0 = ---.",
        codeSnippet = "$ chmod 750 deploy.sh"
      ),
      Question(
        subject = SUBJECT_LINUX,
        questionText = "Which signal sent via `kill -9 <PID>` cannot be caught, blocked, or ignored by user-space handlers?",
        options = listOf("SIGTERM (15)", "SIGHUP (1)", "SIGKILL (9)", "SIGINT (2)"),
        correctAnswerIndex = 2,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "The kernel handles SIGKILL (9) immediately to terminate the process."
      ),
      Question(
        subject = SUBJECT_LINUX,
        questionText = "Which `systemctl` command enables the `nginx` service at boot AND starts it right away?",
        options = listOf(
          "systemctl enable --now nginx",
          "systemctl reload nginx",
          "systemctl mask nginx",
          "systemctl list-units nginx"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "`systemctl enable --now <service>` enables the unit and activates it immediately."
      ),
      Question(
        subject = SUBJECT_LINUX,
        questionText = "What does a `Z` (zombie) process state represent in Linux `ps` output?",
        options = listOf(
          "A CPU-bound thread pinned to core 0",
          "A terminated child whose exit status has not yet been reaped by its parent via wait()",
          "A kernel daemon swapped out to disk",
          "An orphan process running in `/tmp`"
        ),
        correctAnswerIndex = 1,
        difficultyLevel = DifficultyLevel.HARD,
        explanation = "A zombie retains only its PID/exit code in the process table until the parent calls wait()/waitpid()."
      ),

      // ==================== C ====================
      Question(
        subject = SUBJECT_C,
        questionText = "Which operator dereferences a pointer in C to read or modify the value stored at its address?",
        options = listOf("* (Dereference)", "& (Address-of)", "-> (Arrow)", "% (Modulo)"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "Unary `*` accesses the value at the memory address held by a pointer."
      ),
      Question(
        subject = SUBJECT_C,
        questionText = "What happens if dynamically allocated memory from `malloc()` is never released with `free()`?",
        options = listOf(
          "The C compiler injects an automatic garbage collector",
          "A memory leak occurs until the process terminates",
          "The stack overflows immediately",
          "The pointer becomes `const`"
        ),
        correctAnswerIndex = 1,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "C requires manual heap deallocation via `free(ptr)` to return heap blocks before process exit."
      ),
      Question(
        subject = SUBJECT_C,
        questionText = "What is the key difference between `struct` and `union` in C?",
        options = listOf(
          "A struct allocates separate memory for every member; a union shares the same memory block across members",
          "A union only works inside headers",
          "A struct cannot hold pointers",
          "They have identical memory layout"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "In a union, size equals its largest member (plus alignment) because all fields overlay the same address."
      ),

      // ==================== C++ ====================
      Question(
        subject = SUBJECT_CPP,
        questionText = "Which C++ keyword enables runtime polymorphism through dynamic dispatch in a base class?",
        options = listOf("virtual", "inline", "constexpr", "mutable"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "Marking a base-class member function `virtual` dispatches calls via the vtable to the derived override."
      ),
      Question(
        subject = SUBJECT_CPP,
        questionText = "Which C++ smart pointer enforces exclusive single ownership and cannot be copied?",
        options = listOf("std::unique_ptr", "std::shared_ptr", "std::weak_ptr", "void*"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "`std::unique_ptr` models sole ownership via move semantics and automatically frees the resource on scope exit."
      ),
      Question(
        subject = SUBJECT_CPP,
        questionText = "What is the average-case lookup time complexity of `std::unordered_map`?",
        options = listOf("O(1)", "O(log N)", "O(N)", "O(N log N)"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "`std::unordered_map` is backed by a hash table, offering O(1) average search, insert, and erase."
      ),

      // ==================== PYTHON ====================
      Question(
        subject = SUBJECT_PYTHON,
        questionText = "What is the return type of `5 / 2` in Python 3?",
        options = listOf("int (2)", "float (2.5)", "complex", "Decimal"),
        correctAnswerIndex = 1,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "Single `/` performs true floating-point division in Python 3, while `//` performs floor division."
      ),
      Question(
        subject = SUBJECT_PYTHON,
        questionText = "Why is a generator `(x * x for x in range(10_000_000))` memory efficient compared to a list comprehension?",
        options = listOf(
          "It yields values lazily one at a time in O(1) memory",
          "It compiles automatically to C++ vectors",
          "It discards even-indexed elements",
          "It runs in a separate OS kernel thread"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "Generators compute items on demand via the iterator protocol without storing the entire sequence in RAM."
      ),
      Question(
        subject = SUBJECT_PYTHON,
        questionText = "What is the effect of CPython's Global Interpreter Lock (GIL) on CPU-bound `threading` tasks?",
        options = listOf(
          "Only one thread executes Python bytecode at a time inside a process",
          "It blocks `multiprocessing` from using multiple CPU cores",
          "It disables `asyncio` coroutines",
          "It turns tuples into mutable lists"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.HARD,
        explanation = "CPU-bound parallelism in CPython uses `multiprocessing` or native extensions that release the GIL."
      ),

      // ==================== JAVA ====================
      Question(
        subject = SUBJECT_JAVA,
        questionText = "Why should `.equals()` be used instead of `==` when comparing two `String` objects created with `new String(...)`?",
        options = listOf(
          "`==` compares object references, while `.equals()` compares character contents",
          "`==` throws a CheckedException on Strings",
          "`.equals()` ignores case automatically",
          "Java removes `==` for reference types"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "`==` checks reference identity on objects; `.equals()` checks logical value equality."
      ),
      Question(
        subject = SUBJECT_JAVA,
        questionText = "Which keyword prevents a Java class from being subclassed?",
        options = listOf("final", "static", "abstract", "volatile"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "Declaring a class `final` prohibits inheritance (e.g., `java.lang.String`)."
      ),
      Question(
        subject = SUBJECT_JAVA,
        questionText = "In Java 8+, how does `HashMap` optimize buckets that suffer high hash collisions?",
        options = listOf(
          "It converts linked-list buckets exceeding the treeify threshold into balanced Red-Black Trees",
          "It resets all values to `null`",
          "It switches internally to an `ArrayList`",
          "It rejects duplicate keys with an exception"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.HARD,
        explanation = "Treeifying long buckets reduces worst-case lookup from O(N) to O(log N)."
      ),

      // ==================== HTML & CSS ====================
      Question(
        subject = SUBJECT_HTML_CSS,
        questionText = "Which four layers make up the CSS Box Model from innermost to outermost?",
        options = listOf(
          "Content -> Padding -> Border -> Margin",
          "Margin -> Border -> Padding -> Content",
          "Border -> Content -> Margin -> Padding",
          "Padding -> Content -> Margin -> Border"
        ),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "Elements wrap content with inner padding, then a border, and finally outer margin spacing."
      ),
      Question(
        subject = SUBJECT_HTML_CSS,
        questionText = "Which CSS property aligns Flexbox children along the main axis?",
        options = listOf("justify-content", "align-items", "flex-wrap", "z-index"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "`justify-content` controls main-axis distribution, whereas `align-items` controls cross-axis alignment."
      ),

      // ==================== R PROGRAMMING ====================
      Question(
        subject = SUBJECT_R,
        questionText = "How does indexing behave for vectors in R programming?",
        options = listOf("1-based indexing", "0-based indexing", "-1-based indexing", "Randomized indexing"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.EASY,
        explanation = "Unlike C, Python, and Java, vectors and matrices in R start at index 1."
      ),
      Question(
        subject = SUBJECT_R,
        questionText = "Which core R data structure stores tabular columns of potentially different data types?",
        options = listOf("data.frame", "atomic vector", "matrix", "scalar"),
        correctAnswerIndex = 0,
        difficultyLevel = DifficultyLevel.MEDIUM,
        explanation = "A `data.frame` stores equal-length column vectors that can hold numeric, character, or logical types."
      )
    )

    return raw.mapIndexed { index, q ->
      q.copy(createdAt = baseTimestamp + (index * 100L))
    }
  }
}
