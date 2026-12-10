package com.example.data.mcqdb

object TechnicalMcqSeedData {

  const val SUBJECT_AI = "sub_ai"
  const val SUBJECT_LINUX = "sub_linux"
  const val SUBJECT_OS = "sub_os"
  const val SUBJECT_DSA = "sub_dsa"
  const val SUBJECT_PYTHON = "sub_python"
  const val SUBJECT_C = "sub_c"
  const val SUBJECT_CPP = "sub_cpp"
  const val SUBJECT_JAVA = "sub_java"
  const val SUBJECT_HTML_CSS = "sub_html_css"
  const val SUBJECT_R = "sub_r"

  data class SeedBundle(
    val subjects: List<TechnicalSubjectEntity>,
    val questions: List<McqQuestionEntity>,
    val options: List<McqOptionEntity>
  )

  private data class RawSeedQuestion(
    val id: String,
    val subjectId: String,
    val prompt: String,
    val codeSnippet: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String,
    val difficulty: McqDifficulty
  )

  val subjects: List<TechnicalSubjectEntity> = listOf(
    TechnicalSubjectEntity(
      id = SUBJECT_AI,
      name = "AI & Machine Learning",
      categoryTag = "AI",
      description = "Neural networks, Transformers, RAG, regularization, loss functions, and ML fundamentals.",
      displayOrder = 1
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_LINUX,
      name = "Linux & Shell Systems",
      categoryTag = "Linux",
      description = "POSIX permissions, process lifecycle, pipes, systemd, networking tools, and kernel concepts.",
      displayOrder = 2
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_C,
      name = "C Programming",
      categoryTag = "C",
      description = "Pointers, memory allocation, structs, bitwise operators, and systems fundamentals.",
      displayOrder = 3
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_CPP,
      name = "C++ & STL",
      categoryTag = "C++",
      description = "OOP, smart pointers, templates, virtual functions, and STL containers.",
      displayOrder = 4
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_PYTHON,
      name = "Python & Systems",
      categoryTag = "Python",
      description = "GIL internals, generators, descriptors, memory management, and async I/O.",
      displayOrder = 5
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_JAVA,
      name = "Java & JVM",
      categoryTag = "Java",
      description = "JVM internals, collections, streams, generics, and concurrency.",
      displayOrder = 6
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_HTML_CSS,
      name = "HTML & CSS",
      categoryTag = "HTML/CSS",
      description = "Semantic markup, Box Model, Flexbox, CSS Grid, and responsive design.",
      displayOrder = 7
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_R,
      name = "R Programming",
      categoryTag = "R",
      description = "Vectors, data frames, statistical modeling, apply family, and ggplot2.",
      displayOrder = 8
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_OS,
      name = "Operating Systems",
      categoryTag = "OS",
      description = "CPU scheduling, deadlocks, virtual memory, paging, and synchronization primitives.",
      displayOrder = 9
    ),
    TechnicalSubjectEntity(
      id = SUBJECT_DSA,
      name = "Algorithms & Data Structures",
      categoryTag = "DSA",
      description = "Time/space complexity, trees, graphs, heaps, hashing, and dynamic programming.",
      displayOrder = 10
    )
  )

  private val rawQuestions: List<RawSeedQuestion> = listOf(
    // ======================== AI & ML (10 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_ai_1",
      subjectId = SUBJECT_AI,
      prompt = "Which component in a Transformer architecture enables the model to weigh the importance of different tokens in a sequence relative to each other?",
      options = listOf(
        "Self-Attention Mechanism",
        "Max-Pooling Layer",
        "Batch Normalization",
        "K-Means Clustering Head"
      ),
      correctIndex = 0,
      explanation = "Self-Attention computes Query, Key, and Value projections so every token can attend to relevant tokens anywhere in the context window.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_ai_2",
      subjectId = SUBJECT_AI,
      prompt = "What is the primary purpose of Retrieval-Augmented Generation (RAG) when building LLM applications?",
      options = listOf(
        "Replacing tokenization with ASCII encoding",
        "Grounding LLM responses in external up-to-date knowledge retrieved at inference time",
        "Eliminating the need for gradient descent during pre-training",
        "Compressing neural weights to 1-bit precision"
      ),
      correctIndex = 1,
      explanation = "RAG fetches relevant passages from a vector or hybrid index and injects them into the prompt context to reduce hallucinations and include fresh domain data.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_ai_3",
      subjectId = SUBJECT_AI,
      prompt = "In backpropagation, which problem occurs when gradients shrink exponentially as they are propagated through many deep layers?",
      options = listOf(
        "Catastrophic forgetting",
        "Covariate clipping",
        "Vanishing gradient problem",
        "Mode collapse"
      ),
      correctIndex = 2,
      explanation = "With saturating activations like sigmoid or tanh, repeated chain-rule multiplication of small derivatives drives earlier-layer gradients toward zero.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_ai_4",
      subjectId = SUBJECT_AI,
      prompt = "Which loss function is standard for multi-class classification where a Softmax output layer produces class probabilities?",
      options = listOf(
        "Categorical Cross-Entropy",
        "Hinge Loss",
        "Huber Loss",
        "Triplet Margin Loss"
      ),
      correctIndex = 0,
      explanation = "Categorical Cross-Entropy measures the divergence between the predicted Softmax probability distribution and the one-hot target label.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_ai_5",
      subjectId = SUBJECT_AI,
      prompt = "Why do scaled dot-product attention scores divide Q·Kᵀ by √d_k before applying Softmax?",
      codeSnippet = "Attention(Q, K, V) = softmax((Q * K^T) / sqrt(d_k)) * V",
      options = listOf(
        "To convert float32 tensors into int8",
        "To prevent large dot products from pushing Softmax into regions with tiny gradients",
        "To enforce sparsity on negative token embeddings",
        "To guarantee causal masking for decoder blocks"
      ),
      correctIndex = 1,
      explanation = "As embedding dimension d_k grows, dot products grow in magnitude; scaling by 1/√d_k keeps variance near 1 so Softmax gradients remain healthy.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_ai_6",
      subjectId = SUBJECT_AI,
      prompt = "Which technique randomly zeroes out a fraction of neuron activations during training to prevent co-adaptation and reduce overfitting?",
      options = listOf(
        "Dropout",
        "Beam Search",
        "Xavier Initialization",
        "Teacher Forcing"
      ),
      correctIndex = 0,
      explanation = "Dropout forces the network to learn redundant representations by randomly deactivating units each training step.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_ai_7",
      subjectId = SUBJECT_AI,
      prompt = "What is the key difference between L1 (Lasso) and L2 (Ridge) regularization?",
      options = listOf(
        "L1 increases variance while L2 increases bias",
        "L1 penalizes absolute weights and encourages sparsity; L2 penalizes squared weights and shrinks them smoothly",
        "L2 drops entire layers while L1 tunes learning rate",
        "L1 only works for CNNs while L2 only works for RNNs"
      ),
      correctIndex = 1,
      explanation = "L1's |w| penalty drives irrelevant feature weights to exact zero (feature selection), whereas L2's w² penalty shrinks all large weights proportionally.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_ai_8",
      subjectId = SUBJECT_AI,
      prompt = "When evaluating a heavily imbalanced binary fraud detector (0.5% positive cases), which metric is more informative than raw accuracy?",
      options = listOf(
        "Precision-Recall AUC (PR-AUC) and F1-Score",
        "Mean Absolute Percentage Error",
        "Silhouette Coefficient",
        "BLEU Score"
      ),
      correctIndex = 0,
      explanation = "A trivial model predicting 'not fraud' gets 99.5% accuracy; PR-AUC and F1 evaluate precision and recall on the rare positive class.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_ai_9",
      subjectId = SUBJECT_AI,
      prompt = "In Q-Learning, what does the discount factor γ (gamma ∈ [0, 1)) control?",
      options = listOf(
        "The size of the convolutional kernel",
        "How much weight the agent assigns to future rewards compared to immediate rewards",
        "The replay buffer eviction order",
        "The learning rate decay schedule"
      ),
      correctIndex = 1,
      explanation = "A gamma close to 0 makes the agent myopic (immediate rewards only), while gamma near 1 values long-term cumulative returns.",
      difficulty = McqDifficulty.HARD
    ),
    RawSeedQuestion(
      id = "mcq_ai_10",
      subjectId = SUBJECT_AI,
      prompt = "How does LoRA (Low-Rank Adaptation) enable efficient fine-tuning of large foundation models?",
      options = listOf(
        "It retrains all billion parameters using FP64",
        "It freezes pre-trained weights and injects small trainable low-rank matrices A and B into attention projections",
        "It deletes feed-forward layers after pre-training",
        "It swaps attention layers for decision trees"
      ),
      correctIndex = 1,
      explanation = "LoRA decomposes weight updates ΔW = B·A with rank r ≪ d, slashing trainable parameter count and VRAM usage while keeping base weights frozen.",
      difficulty = McqDifficulty.HARD
    ),

    // ======================== LINUX & SHELL SYSTEMS (10 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_linux_1",
      subjectId = SUBJECT_LINUX,
      prompt = "What permissions does running `chmod 750 deploy.sh` grant to Owner, Group, and Others?",
      codeSnippet = "$ chmod 750 deploy.sh",
      options = listOf(
        "Owner: rwx, Group: r-x, Others: ---",
        "Owner: rw-, Group: r-x, Others: r--",
        "Owner: rwx, Group: rw-, Others: --x",
        "Owner: r-x, Group: rwx, Others: ---"
      ),
      correctIndex = 0,
      explanation = "7 = 4+2+1 (rwx) for owner, 5 = 4+0+1 (r-x) for group, and 0 = 0 (---) for others.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_linux_2",
      subjectId = SUBJECT_LINUX,
      prompt = "Which signal sent by `kill -9 <PID>` immediately terminates a process and cannot be caught, blocked, or ignored?",
      options = listOf(
        "SIGTERM (15)",
        "SIGHUP (1)",
        "SIGKILL (9)",
        "SIGINT (2)"
      ),
      correctIndex = 2,
      explanation = "SIGKILL (9) is handled directly by the Linux kernel to forcefully terminate a process without giving it a chance to run signal handlers.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_linux_3",
      subjectId = SUBJECT_LINUX,
      prompt = "In Linux filesystems, what happens if you delete the original filename of a file that has another hard link pointing to it?",
      options = listOf(
        "The second hard link becomes a dangling symlink",
        "The file's data and inode remain intact until the last hard link count reaches 0 and no process holds it open",
        "The kernel panics unless `fsck` is run",
        "Only the first 4 KB of the file remain readable"
      ),
      correctIndex = 1,
      explanation = "Hard links reference the same inode. `unlink` decrements the inode's link count; blocks are freed only when link count == 0 and open file descriptors == 0.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_linux_4",
      subjectId = SUBJECT_LINUX,
      prompt = "What does the shell pipeline below output?",
      codeSnippet = "grep -i \"error\" /var/log/syslog | wc -l",
      options = listOf(
        "Deletes all lines containing 'error' from syslog",
        "Counts the number of lines containing 'error' (case-insensitive)",
        "Sorts syslog alphabetically by timestamp",
        "Prints only the word count of the last line"
      ),
      correctIndex = 1,
      explanation = "`grep -i` matches lines case-insensitively and pipes them to `wc -l`, which counts newline-delimited lines.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_linux_5",
      subjectId = SUBJECT_LINUX,
      prompt = "Which virtual pseudo-filesystem in Linux exposes live kernel and per-process information (like `/proc/cpuinfo` and `/proc/<pid>/fd`)?",
      options = listOf(
        "/etc",
        "/proc",
        "/var",
        "/boot"
      ),
      correctIndex = 1,
      explanation = "`procfs` mounted at `/proc` dynamically generates files in memory representing kernel state and active processes.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_linux_6",
      subjectId = SUBJECT_LINUX,
      prompt = "In `systemd`, which command enables a service named `nginx` to start automatically on boot AND starts it immediately?",
      options = listOf(
        "systemctl enable --now nginx",
        "systemctl reload nginx",
        "systemctl mask nginx",
        "systemctl daemon-reexec nginx"
      ),
      correctIndex = 0,
      explanation = "`systemctl enable --now <unit>` creates the boot target symlinks and starts the unit in a single command.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_linux_7",
      subjectId = SUBJECT_LINUX,
      prompt = "Which command displays active listening TCP and UDP sockets along with the owning processes using modern netlink diagnostics?",
      options = listOf(
        "ss -tulnp",
        "df -h",
        "lsblk -f",
        "free -m"
      ),
      correctIndex = 0,
      explanation = "`ss` (socket statistics) with `-t` (TCP), `-u` (UDP), `-l` (listening), `-n` (numeric), `-p` (process) is the modern replacement for `netstat`.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_linux_8",
      subjectId = SUBJECT_LINUX,
      prompt = "Why does `fork()` followed by `execve()` in modern Linux avoid copying all parent memory pages upfront?",
      options = listOf(
        "It uses Copy-on-Write (CoW) page tables",
        "It forces swap-out to disk first",
        "It disables virtual memory during `fork()`",
        "It allocates a shared static stack"
      ),
      correctIndex = 0,
      explanation = "Linux marks parent pages read-only with Copy-on-Write so pages are only duplicated if written before `execve()` replaces the address space.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_linux_9",
      subjectId = SUBJECT_LINUX,
      prompt = "What is a 'zombie' (`Z` state) process in Linux, and how is it cleared?",
      options = listOf(
        "A process using 100% CPU; cleared with `nice`",
        "A terminated process whose exit status has not yet been reaped via `wait()`/`waitpid()` by its parent",
        "A kernel thread waiting on disk I/O; cleared with `sync`",
        "An orphan process running in `/tmp`"
      ),
      correctIndex = 1,
      explanation = "A zombie has already freed its memory and stopped executing, keeping only its process table slot until the parent calls `wait()` (or dies so PID 1 reaps it).",
      difficulty = McqDifficulty.HARD
    ),
    RawSeedQuestion(
      id = "mcq_linux_10",
      subjectId = SUBJECT_LINUX,
      prompt = "What is the effect of redirecting standard error to standard output in Bash using `cmd > out.log 2>&1`?",
      codeSnippet = "$ ./build.sh > out.log 2>&1",
      options = listOf(
        "Both stdout (fd 1) and stderr (fd 2) are written into `out.log`",
        "Stderr is discarded to `/dev/null`",
        "Stdout is appended while stderr overwrites the terminal",
        "Creates a background daemon on file descriptor 2"
      ),
      correctIndex = 0,
      explanation = "Order matters: `> out.log` redirects fd 1 to `out.log`, then `2>&1` points fd 2 to the same destination as fd 1.",
      difficulty = McqDifficulty.MEDIUM
    ),

    // ======================== OPERATING SYSTEMS (5 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_os_1",
      subjectId = SUBJECT_OS,
      prompt = "Which four Coffman conditions must all hold simultaneously for a resource deadlock to occur?",
      options = listOf(
        "Mutual Exclusion, Hold and Wait, No Preemption, Circular Wait",
        "Starvation, Thrashing, Paging, Context Switch",
        "Atomicity, Consistency, Isolation, Durability",
        "FIFO, Round Robin, SJF, Priority Inversion"
      ),
      correctIndex = 0,
      explanation = "Breaking any one of the four Coffman conditions guarantees deadlock cannot occur.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_os_2",
      subjectId = SUBJECT_OS,
      prompt = "What causes 'thrashing' in a virtual memory system?",
      options = listOf(
        "Excessive page faults when active working sets exceed available physical RAM frames",
        "Too many hardware interrupts from a USB keyboard",
        "A CPU clock multiplier running below base frequency",
        "Contiguous allocation of zero-byte files"
      ),
      correctIndex = 0,
      explanation = "When RAM is oversubscribed, processes spend more time swapping pages in and out than executing instructions, collapsing CPU utilization.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_os_3",
      subjectId = SUBJECT_OS,
      prompt = "What hardware component caches recent virtual-to-physical page translations to speed up memory access?",
      options = listOf(
        "Translation Lookaside Buffer (TLB)",
        "Branch Target Predictor",
        "DMA Controller",
        "Interrupt Descriptor Table"
      ),
      correctIndex = 0,
      explanation = "The TLB is a fast associative cache inside the MMU that avoids extra page-table memory walks on hits.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_os_4",
      subjectId = SUBJECT_OS,
      prompt = "Which key distinction separates a Mutex from a Counting Semaphore?",
      options = listOf(
        "A Mutex enforces ownership (only the locking thread unlocks it); a Semaphore acts as a signaling counter usable across threads",
        "Semaphores only work inside interrupts; Mutexes only work across networks",
        "A Mutex supports multiple concurrent owners; a Semaphore allows zero",
        "There is no semantic difference between them"
      ),
      correctIndex = 0,
      explanation = "Mutexes model exclusive ownership of a critical section, whereas counting semaphores track N available resource units or producer/consumer signals.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_os_5",
      subjectId = SUBJECT_OS,
      prompt = "Which CPU scheduling algorithm minimizes average waiting time for a known batch of jobs, assuming no preemption?",
      options = listOf(
        "Shortest Job First (SJF)",
        "First-Come First-Served (FCFS)",
        "Round Robin with 1ms quantum",
        "Multilevel Feedback Queue"
      ),
      correctIndex = 0,
      explanation = "SJF is provably optimal for average waiting time on non-preemptive workloads because shorter jobs do not wait behind long ones.",
      difficulty = McqDifficulty.MEDIUM
    ),

    // ======================== ALGORITHMS & DATA STRUCTURES (5 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_dsa_1",
      subjectId = SUBJECT_DSA,
      prompt = "What is the worst-case time complexity of searching for an element in a balanced Binary Search Tree (e.g., AVL or Red-Black Tree) with N nodes?",
      options = listOf(
        "O(log N)",
        "O(1)",
        "O(N)",
        "O(N log N)"
      ),
      correctIndex = 0,
      explanation = "Self-balancing BSTs keep height O(log N), bounding lookup, insertion, and deletion to O(log N) worst case.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_dsa_2",
      subjectId = SUBJECT_DSA,
      prompt = "Which graph algorithm finds shortest paths from a single source in a graph with non-negative edge weights in O((V + E) log V) time?",
      options = listOf(
        "Dijkstra's Algorithm (with a Min-Heap)",
        "Kruskal's Algorithm",
        "Floyd-Warshall Algorithm",
        "Depth-First Search"
      ),
      correctIndex = 0,
      explanation = "Dijkstra greedily relaxes vertices in order of minimum tentative distance using a binary priority queue.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_dsa_3",
      subjectId = SUBJECT_DSA,
      prompt = "How can you detect a cycle in a directed graph during Depth-First Search?",
      options = listOf(
        "If an edge leads to a vertex currently in the active recursion stack (GRAY state)",
        "If an edge leads to any previously visited vertex",
        "If the graph has more edges than vertices minus one",
        "If BFS visits two nodes at the same depth"
      ),
      correctIndex = 0,
      explanation = "In directed graphs, reaching an already completed (BLACK) node is just a cross/forward edge; a cycle exists iff a back-edge reaches an in-progress ancestor.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_dsa_4",
      subjectId = SUBJECT_DSA,
      prompt = "What is the time complexity of building a binary heap from an unsorted array of N elements using bottom-up heapify?",
      options = listOf(
        "O(N)",
        "O(N log N)",
        "O(N²)",
        "O(log N)"
      ),
      correctIndex = 0,
      explanation = "Most nodes are near the bottom of the heap and sift down only 0–2 levels; the geometric sum converges to O(N).",
      difficulty = McqDifficulty.HARD
    ),
    RawSeedQuestion(
      id = "mcq_dsa_5",
      subjectId = SUBJECT_DSA,
      prompt = "Which data structure achieves O(α(N)) amortized time for connectivity queries and union operations?",
      options = listOf(
        "Disjoint Set Union (Union-Find) with Path Compression & Union by Rank",
        "Skip List",
        "Trie (Prefix Tree)",
        "Doubly Linked List"
      ),
      correctIndex = 0,
      explanation = "Combining path compression and union by rank/size reduces find/union amortized cost to the inverse Ackermann function α(N), effectively constant.",
      difficulty = McqDifficulty.MEDIUM
    ),

    // ======================== PYTHON & SYSTEMS (5 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_py_1",
      subjectId = SUBJECT_PYTHON,
      prompt = "What is the impact of CPython's Global Interpreter Lock (GIL) on CPU-bound multithreaded Python programs?",
      options = listOf(
        "Only one thread executes Python bytecode at a time inside a process, limiting true parallel CPU scaling via `threading`",
        "It prevents Python from using `asyncio` event loops",
        "It makes `multiprocessing` impossible on Linux",
        "It disables garbage collection permanently"
      ),
      correctIndex = 0,
      explanation = "CPython protects reference-counting internals with the GIL; CPU-bound parallelism uses `multiprocessing` or C extensions, while I/O-bound concurrency benefits from `threading` or `asyncio`.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_py_2",
      subjectId = SUBJECT_PYTHON,
      prompt = "Why is a Python generator `(x * x for x in range(10_000_000))` far more memory-efficient than a list comprehension `[x * x for x in range(10_000_000)]`?",
      options = listOf(
        "A generator yields one item lazily on demand in O(1) memory instead of materializing all 10 million elements in RAM",
        "Generators automatically compile to GPU shaders",
        "List comprehensions store strings instead of integers",
        "Generators execute in separate OS processes"
      ),
      correctIndex = 0,
      explanation = "Generator expressions implement the iterator protocol and suspend execution frame state between `yield` / `next()` calls.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_py_3",
      subjectId = SUBJECT_PYTHON,
      prompt = "What bug commonly happens when using a mutable object like `[]` as a default function parameter in Python?",
      codeSnippet = "def add_item(item, bucket=[]):\n    bucket.append(item)\n    return bucket",
      options = listOf(
        "The default list is created once at `def` time and shared across subsequent calls that omit `bucket`",
        "Python raises a `SyntaxError` on `bucket=[]`",
        "The list is converted into an immutable tuple automatically",
        "Garbage collection deletes `bucket` before `return`"
      ),
      correctIndex = 0,
      explanation = "Default argument values are evaluated once when the function is defined. Use `bucket=None` and initialize `bucket = []` inside the body.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_py_4",
      subjectId = SUBJECT_PYTHON,
      prompt = "Which dunder method pair enables a class to work cleanly with Python's `with` context manager statement?",
      options = listOf(
        "`__enter__` and `__exit__`",
        "`__iter__` and `__next__`",
        "`__getattr__` and `__setattr__`",
        "`__new__` and `__del__`"
      ),
      correctIndex = 0,
      explanation = "`with` invokes `__enter__()` on entry and guarantees `__exit__(exc_type, exc_val, exc_tb)` runs for cleanup even when exceptions occur.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_py_5",
      subjectId = SUBJECT_PYTHON,
      prompt = "In Python's `is` vs `==` operators, when should you use `is`?",
      options = listOf(
        "Checking object identity (most commonly `x is None`), whereas `==` checks value equality",
        "Comparing large strings and lists by contents",
        "Comparing floating-point numbers safely",
        "Testing dictionary key membership"
      ),
      correctIndex = 0,
      explanation = "`is` compares memory identity (`id(a) == id(b)`), whereas `==` delegates to `__eq__()` to compare values.",
      difficulty = McqDifficulty.EASY
    ),

    // ======================== C PROGRAMMING (4 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_c_1",
      subjectId = SUBJECT_C,
      prompt = "Which operator dereferences a pointer in C to read or write the value stored at that address?",
      options = listOf("* (Dereference)", "& (Address-of)", "-> (Arrow)", "sizeof"),
      correctIndex = 0,
      explanation = "Unary `*` dereferences a pointer variable to access the underlying object in memory.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_c_2",
      subjectId = SUBJECT_C,
      prompt = "What is the key difference between `malloc(n * sizeof(int))` and `calloc(n, sizeof(int))` in C?",
      options = listOf(
        "`calloc` zero-initializes the allocated memory, while `malloc` leaves it uninitialized",
        "`malloc` allocates on the stack while `calloc` uses the heap",
        "`calloc` automatically frees memory at function return",
        "There is no difference"
      ),
      correctIndex = 0,
      explanation = "`calloc` zeroes out every byte in the allocated array, whereas `malloc` leaves indeterminate garbage bytes.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_c_3",
      subjectId = SUBJECT_C,
      prompt = "In C, what happens when you modify memory through a pointer after `free(ptr)` has already been called?",
      options = listOf(
        "Use-after-free undefined behavior (potential crash or memory corruption)",
        "The allocator automatically re-allocates the block",
        "The write silently updates a backup copy",
        "The compiler catches it as a syntax error"
      ),
      correctIndex = 0,
      explanation = "Dereferencing a dangling pointer causes undefined behavior; set `ptr = NULL` after freeing.",
      difficulty = McqDifficulty.HARD
    ),
    RawSeedQuestion(
      id = "mcq_c_4",
      subjectId = SUBJECT_C,
      prompt = "How does a C `union` differ in memory layout from a C `struct`?",
      options = listOf(
        "All members of a union share the same memory location; struct members have separate offsets",
        "A union always occupies twice the memory of a struct",
        "A union cannot store integers",
        "A struct cannot contain pointers"
      ),
      correctIndex = 0,
      explanation = "A union overlays all fields at offset 0 so its total size equals at least its largest member.",
      difficulty = McqDifficulty.MEDIUM
    ),

    // ======================== C++ & STL (4 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_cpp_1",
      subjectId = SUBJECT_CPP,
      prompt = "Which keyword on a C++ base-class method enables runtime polymorphism via dynamic dispatch?",
      options = listOf("virtual", "inline", "constexpr", "explicit"),
      correctIndex = 0,
      explanation = "`virtual` generates a vtable entry so calls through a base pointer/reference dispatch to the derived override.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_cpp_2",
      subjectId = SUBJECT_CPP,
      prompt = "Which modern C++ smart pointer enforces unique single ownership and forbids copying?",
      options = listOf("std::unique_ptr", "std::shared_ptr", "std::weak_ptr", "raw pointer"),
      correctIndex = 0,
      explanation = "`std::unique_ptr` is move-only and destroys its managed resource when leaving scope (RAII).",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_cpp_3",
      subjectId = SUBJECT_CPP,
      prompt = "Why should polymorphic C++ base classes declare a `virtual` destructor?",
      options = listOf(
        "So deleting a derived object through a base pointer invokes the derived destructor and avoids leaks",
        "To prevent subclasses from overloading `operator=`",
        "To allocate objects on the CPU register file",
        "To disable move constructors"
      ),
      correctIndex = 0,
      explanation = "Without a virtual destructor, `delete basePtr` results in undefined behavior and skips derived cleanup.",
      difficulty = McqDifficulty.HARD
    ),
    RawSeedQuestion(
      id = "mcq_cpp_4",
      subjectId = SUBJECT_CPP,
      prompt = "What is the time complexity of `std::sort` on a `std::vector<int>` of N elements?",
      options = listOf("O(N log N)", "O(N²)", "O(N)", "O(log N)"),
      correctIndex = 0,
      explanation = "Standard C++ implementations use Introsort, guaranteeing O(N log N) worst-case time.",
      difficulty = McqDifficulty.EASY
    ),

    // ======================== JAVA & JVM (4 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_java_1",
      subjectId = SUBJECT_JAVA,
      prompt = "Why should `.equals()` be used instead of `==` to compare the contents of two Java `String` objects?",
      options = listOf(
        "`==` compares object references, whereas `.equals()` compares character sequences",
        "`==` converts Strings to lowercase",
        "`.equals()` ignores leading whitespace",
        "`==` only works on integers"
      ),
      correctIndex = 0,
      explanation = "`==` checks reference identity in memory; `.equals()` checks value equality.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_java_2",
      subjectId = SUBJECT_JAVA,
      prompt = "Which contract must hold between `equals(Object)` and `hashCode()` in Java?",
      options = listOf(
        "If `a.equals(b)` is true, `a.hashCode()` MUST equal `b.hashCode()`",
        "Distinct objects must never return the same `hashCode()`",
        "`hashCode()` must always return the object's memory address",
        "Overriding `equals()` disables `hashCode()`"
      ),
      correctIndex = 0,
      explanation = "Hash-based collections (`HashMap`, `HashSet`) rely on equal objects producing identical hash codes.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_java_3",
      subjectId = SUBJECT_JAVA,
      prompt = "In Java 8+, how does `HashMap` handle buckets with many hash collisions?",
      options = listOf(
        "It converts the bucket linked list into a balanced Red-Black Tree once threshold is exceeded",
        "It throws a `CollisionException`",
        "It sorts keys inside an `ArrayDeque`",
        "It clears the map and re-inserts randomly"
      ),
      correctIndex = 0,
      explanation = "Treeification reduces worst-case collision bucket lookup from O(N) to O(log N).",
      difficulty = McqDifficulty.HARD
    ),
    RawSeedQuestion(
      id = "mcq_java_4",
      subjectId = SUBJECT_JAVA,
      prompt = "Which Java keyword prevents a class from being inherited?",
      options = listOf("final", "sealed", "transient", "synchronized"),
      correctIndex = 0,
      explanation = "A `final` class (like `String`) cannot be extended by any subclass.",
      difficulty = McqDifficulty.EASY
    ),

    // ======================== HTML & CSS (3 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_web_1",
      subjectId = SUBJECT_HTML_CSS,
      prompt = "From innermost to outermost, what is the correct order of the CSS Box Model?",
      options = listOf(
        "Content -> Padding -> Border -> Margin",
        "Margin -> Border -> Padding -> Content",
        "Border -> Padding -> Content -> Margin",
        "Padding -> Border -> Content -> Margin"
      ),
      correctIndex = 0,
      explanation = "Inner content is surrounded by padding, enclosed by a border, and spaced externally by margin.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_web_2",
      subjectId = SUBJECT_HTML_CSS,
      prompt = "Which CSS Flexbox property aligns items along the main axis?",
      options = listOf("justify-content", "align-items", "flex-direction", "gap"),
      correctIndex = 0,
      explanation = "`justify-content` controls main-axis alignment while `align-items` controls cross-axis alignment.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_web_3",
      subjectId = SUBJECT_HTML_CSS,
      prompt = "Which semantic HTML5 tag best represents self-contained content like a blog post or news card?",
      options = listOf("<article>", "<div>", "<span>", "<b>"),
      correctIndex = 0,
      explanation = "`<article>` communicates an independent, reusable composition to screen readers and search engines.",
      difficulty = McqDifficulty.EASY
    ),

    // ======================== R PROGRAMMING (3 MCQs) ========================
    RawSeedQuestion(
      id = "mcq_r_1",
      subjectId = SUBJECT_R,
      prompt = "What index does the first element of an R vector use?",
      options = listOf("1", "0", "-1", "NULL"),
      correctIndex = 0,
      explanation = "R uses 1-based indexing for vectors, lists, matrices, and data frames.",
      difficulty = McqDifficulty.EASY
    ),
    RawSeedQuestion(
      id = "mcq_r_2",
      subjectId = SUBJECT_R,
      prompt = "Which R object holds tabular columns where each column can have a different data type?",
      options = listOf("data.frame", "atomic vector", "matrix", "factor"),
      correctIndex = 0,
      explanation = "Unlike matrices (homogeneous type), a `data.frame` allows numeric, character, and logical columns side by side.",
      difficulty = McqDifficulty.MEDIUM
    ),
    RawSeedQuestion(
      id = "mcq_r_3",
      subjectId = SUBJECT_R,
      prompt = "Why are vectorized operations in R preferred over explicit `for` loops?",
      options = listOf(
        "Vectorized calls execute optimized compiled C/Fortran routines on contiguous arrays",
        "R does not support `for` loops",
        "Vectorization converts numbers into character strings",
        "`for` loops ignore missing `NA` values"
      ),
      correctIndex = 0,
      explanation = "Vectorized primitives avoid per-iteration R interpreter overhead, delivering orders-of-magnitude speedups.",
      difficulty = McqDifficulty.MEDIUM
    )
  )

  fun buildSeedBundle(baseTimestamp: Long = 1_700_000_000_000L): SeedBundle {
    val questionEntities = mutableListOf<McqQuestionEntity>()
    val optionEntities = mutableListOf<McqOptionEntity>()

    rawQuestions.forEachIndexed { index, raw ->
      questionEntities += McqQuestionEntity(
        id = raw.id,
        subjectId = raw.subjectId,
        prompt = raw.prompt,
        codeSnippet = raw.codeSnippet,
        explanation = raw.explanation,
        difficulty = raw.difficulty,
        isBookmarked = false,
        timesAttempted = 0,
        timesCorrect = 0,
        isUserCreated = false,
        createdAtMillis = baseTimestamp + (index * 100L)
      )
      raw.options.forEachIndexed { optIdx, text ->
        optionEntities += McqOptionEntity(
          questionId = raw.id,
          optionIndex = optIdx,
          optionText = text,
          isCorrect = (optIdx == raw.correctIndex)
        )
      }
    }

    return SeedBundle(
      subjects = subjects,
      questions = questionEntities,
      options = optionEntities
    )
  }
}
