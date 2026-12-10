package com.example.data

import com.example.model.RComparisonRow
import com.example.model.RHistoryInfo
import com.example.model.RRStudioPaneInfo
import com.example.model.RVersionInfo

object RHistoryAndSetupData {
  val info = RHistoryInfo(
    whatIsR = "R is a free, open-source programming language and software environment built specifically for statistical computing, data analysis, predictive modeling, and high-quality data visualization. R treats data vectors, matrices, tables (data frames), and statistical models as first-class citizens so analysts can explore datasets, run hypothesis tests, and plot charts in just a few readable lines.",
    fullFormAndMeaning = "R is not an acronym for a long phrase. Its single-letter name has two well-known meanings: first, it honors the shared first initial of its two creators, Ross Ihaka and Robert Gentleman; second, it is a playful alphabetical successor and homage to the earlier S programming language from Bell Laboratories.",
    creatorsOverview = "R was created by Ross Ihaka and Robert Gentleman in the Department of Statistics at the University of Auckland, New Zealand. Work began around 1991–1992 as a research project to build a cleaner, Scheme-inspired statistical language for teaching. They publicly announced R in August 1993, released the source code under the GNU General Public License (GPL) in June 1995, and the R Core Team was formed in 1997 alongside CRAN. R 1.0.0 was officially released on February 29, 2000.",
    relationshipWithS = "The S programming language was developed by John Chambers, Rick Becker, and Allan Wilks at Bell Laboratories starting in 1976 for interactive data analysis. R adopted most of S's user-facing syntax and statistical modeling design (formulas like y ~ x, data frames, S3 generic functions) so existing S users could transition smoothly, while changing the underlying scoping rules to Scheme-style lexical scoping and running under a completely free open-source license.",
    whyDeveloped = "In the early 1990s, the main commercial version of S (called S-PLUS) was expensive and closed-source, making it hard for university classrooms and researchers to install freely or inspect algorithms. Ross Ihaka and Robert Gentleman created R to give students, statisticians, and scientists a zero-cost, cross-platform, extensible statistical computing environment.",
    currentStableVersion = "R 4.6.2",
    currentReleaseDate = "October 29, 2026",
    currentCodename = "Diversified Portfolio",
    milestones = listOf(
      "1976 – S Language at Bell Labs" to "John Chambers and colleagues design S, establishing vectorized data analysis and formula notation.",
      "1991–1993 – Birth at University of Auckland" to "Ross Ihaka and Robert Gentleman prototype R for teaching statistics and announce it on the S-news mailing list (Aug 1993).",
      "1995 – Open Source (GNU GPL)" to "Following encouragement from Martin Maechler, R is licensed under GPL, welcoming global community contributions.",
      "1997 – R Core Team & CRAN Founded" to "Kurt Hornik and Fritz Leisch launch the Comprehensive R Archive Network (CRAN) and the R Core Team forms to steward releases.",
      "Feb 29, 2000 – R 1.0.0" to "First official stable production release of R.",
      "2001–2011 – Bioconductor, ggplot2 & RStudio" to "Bioconductor empowers genomics; Hadley Wickham introduces ggplot2 (2007); JJ Allaire launches RStudio IDE (2011).",
      "2016–2022 – Tidyverse & Posit Rebrand" to "Tidyverse unifies modern R data workflows (dplyr, tidyr, readr). RStudio PBC rebrands to Posit PBC (2022) to support R, Python, and Quarto.",
      "Oct 29, 2026 – R 4.6.2 (Current Stable)" to "Modern 4.6 branch continues active annual improvements to performance, memory safety, base pipe workflows, and graphics."
    ),
    versionHistory = listOf(
      RVersionInfo(
        year = "Feb 2000",
        versionName = "R 1.0.0",
        summary = "First production-ready stable release of the R language.",
        highlights = listOf(
          "Core vector, matrix, list, and data.frame structures",
          "S3 object system and classical base statistics (lm, glm, t.test)"
        )
      ),
      RVersionInfo(
        year = "Oct 2004",
        versionName = "R 2.0.0",
        summary = "Introduced lazy loading and sharper package infrastructure.",
        highlights = listOf(
          "Lazy loading reduced startup time and RAM usage for large packages",
          "Foundation for S4 formal classes and Bioconductor expansion"
        )
      ),
      RVersionInfo(
        year = "Apr 2013",
        versionName = "R 3.0.0",
        summary = "Unlocked large-scale big-data vectors in 64-bit R.",
        highlights = listOf(
          "Long vectors supporting more than 2^31 - 1 elements on 64-bit systems",
          "Improved vignette engines and compiler optimizations"
        )
      ),
      RVersionInfo(
        year = "Apr 2020",
        versionName = "R 4.0.0",
        summary = "Major modernization release ('Arbor Day').",
        highlights = listOf(
          "stringsAsFactors = FALSE became the default in data.frame() and read.table()",
          "Raw character strings r\"(...)\" introduced, plus reference-counting memory tuning"
        )
      ),
      RVersionInfo(
        year = "May 2021",
        versionName = "R 4.1.0",
        summary = "Introduced native pipe and shorthand anonymous function syntax.",
        highlights = listOf(
          "Built-in native forward pipe operator |> without extra packages",
          "Concise anonymous function shorthand \\(x) x + 1"
        )
      ),
      RVersionInfo(
        year = "Apr 2022 – Apr 2023",
        versionName = "R 4.2.0 & R 4.3.0",
        summary = "Cross-platform UTF-8 standardization and pipe enhancements.",
        highlights = listOf(
          "Native UTF-8 encoding default on Windows (R 4.2.0)",
          "Pipe placeholder _ improvements and stricter base coercion checks (R 4.3.0)"
        )
      ),
      RVersionInfo(
        year = "Apr 2024",
        versionName = "R 4.4.0",
        summary = "'Puppy Cup' release adding modern convenience operators.",
        highlights = listOf(
          "Null-coalescing operator %||% added directly to base R",
          "Faster sorting, updated experimental features, and refined diagnostics"
        )
      ),
      RVersionInfo(
        year = "Apr 2025",
        versionName = "R 4.5.0",
        summary = "'How About a Twenty-Six' annual minor release.",
        highlights = listOf(
          "New use() helper for cleaner selective package imports",
          "Built-in Palmer Penguins datasets (penguins) and enhanced C API safety"
        )
      ),
      RVersionInfo(
        year = "Oct 29, 2026",
        versionName = "R 4.6.2 (Current Stable)",
        summary = "'Diversified Portfolio' — verified latest stable release on CRAN.",
        highlights = listOf(
          "Latest R 4.6 branch bug fixes, stability updates, and compiler alignment",
          "Available cleanly for Windows, macOS (Apple Silicon & Intel), and Linux on cran.r-project.org"
        )
      )
    ),
    whatIsCran = "CRAN stands for the Comprehensive R Archive Network. It is an official worldwide network of web mirrors maintained by the R community that hosts pre-compiled R installers, source code, manuals, and over 20,000 vetted open-source add-on packages (such as ggplot2, dplyr, shiny, caret, data.table, and tidymodels). Running install.packages(\"pkg\") in R downloads directly from CRAN.",
    whatIsRStudio = "RStudio is the most popular Integrated Development Environment (IDE) built specifically for writing and running R code productively. It brings together a syntax-highlighted script editor, an interactive R Console, an Environment/Variable inspector, a Plots viewer, a File browser, a Packages manager, and built-in Help documentation inside a clean 4-pane window.",
    whatIsPosit = "Posit (Posit PBC, formerly known as RStudio PBC until July 2022) is the software company behind RStudio IDE, Shiny, Quarto, and key funding for the Tidyverse ecosystem. RStudio changed its name to Posit to reflect its broader open-source mission supporting both R and Python for reproducible scientific computing, dashboards, and enterprise data science.",
    rVsRStudio = listOf(
      RComparisonRow("Definition", "The core programming language & statistical runtime engine", "The graphical IDE (workspace) built to make using R easier"),
      RComparisonRow("Role", "Executes R commands, math, models & generates plots", "Provides script editor, tabs, autocomplete, Git & plot viewer"),
      RComparisonRow("Dependency", "Works standalone via terminal or RGui", "Requires R to be installed on your machine first"),
      RComparisonRow("Maintenance", "Maintained by the R Foundation & R Core Team (CRAN)", "Maintained by Posit PBC (posit.co)"),
      RComparisonRow("Analogy", "The car engine & fuel system", "The steering wheel, dashboard & navigation display")
    ),
    rVsPython = listOf(
      RComparisonRow("Primary Design Goal", "Built by statisticians for statistics, EDA & visualization", "General-purpose language expanded into AI, web & scripting"),
      RComparisonRow("Array Indexing", "1-based indexing (v[1] is the first element)", "0-based indexing (lst[0] is the first element)"),
      RComparisonRow("Visualization", "Unmatched native charts & publication-grade ggplot2", "Strong libraries (Matplotlib, Seaborn, Plotly)"),
      RComparisonRow("Statistical Libraries", "20,000+ CRAN packages; built-in distributions & lm/glm", "Requires NumPy, SciPy, Statsmodels, Scikit-learn imports"),
      RComparisonRow("Production / Web Apps", "Shiny dashboards, Plumber APIs & Quarto reports", "FastAPI, Django, PyTorch/TensorFlow production systems"),
      RComparisonRow("Learning Curve", "Quick interactive exploration with vectors & data frames", "Clean readable syntax for broad software engineering")
    ),
    features = listOf(
      "Vectorized Operations" to "Apply arithmetic and logical formulas to whole columns of numbers at once without slow explicit loops.",
      "Built-in Statistical Engine" to "Includes mean, median, sd, variance, probability distributions, ANOVA, linear/logistic regression, and time-series tools out of the box.",
      "Publication-Grade Visualization" to "Base graphics (hist, boxplot, plot) plus ggplot2 allow layering custom themes, facets, and statistical curves effortlessly.",
      "Rich Data Structures" to "Supports Atomic Vectors, Matrices, multi-dimensional Arrays, heterogeneous Lists, categorical Factors, and Data Frames natively.",
      "Cross-Platform & Reproducible" to "Runs identically on Windows, macOS, and Linux, pairing cleanly with R Markdown and Quarto for reproducible reports.",
      "20,000+ CRAN & Bioconductor Packages" to "Ready-made packages for bioinformatics, econometrics, geospatial mapping, Shiny web apps, and machine learning."
    ),
    advantages = listOf(
      "100% free and open-source under GNU GPL with zero licensing fees.",
      "Industry gold standard in academic research, clinical trials, biostatistics, and exploratory analysis.",
      "Vectorization makes mathematical formulas compact and readable.",
      "Superior built-in statistical tests and rich plotting grammar (ggplot2).",
      "Seamless connection to C/C++ (via Rcpp), Python (via reticulate), SQL, and Excel files."
    ),
    disadvantages = listOf(
      "Stores objects primarily in RAM by default, requiring care on huge multi-gigabyte datasets (solved via data.table/Arrow).",
      "1-based indexing and multiple OOP systems (S3, S4, R6) can feel unusual to C/Java/Python programmers at first.",
      "Slower raw scalar loops than compiled C/C++ unless code is vectorized or uses Rcpp.",
      "Less suited for general mobile/game development or low-level OS systems."
    ),
    applications = listOf(
      "Healthcare & Biostatistics" to "Clinical trial analysis, survival modeling, epidemiology, and DNA/RNA sequencing via Bioconductor.",
      "Finance & Quantitative Risk" to "Portfolio optimization, Monte Carlo risk simulation, algorithmic backtesting, and actuarial insurance modeling.",
      "Data Analytics & Business Intelligence" to "Interactive dashboards built with R Shiny and automated executive reports via Quarto.",
      "Tech & Product Experimentation" to "A/B testing, customer churn forecasting, marketing attribution, and survey analytics.",
      "Academia, Government & Public Policy" to "Census modeling, environmental climatology, econometrics, and peer-reviewed statistical publications."
    ),
    roleInDataAndAi = listOf(
      "Data Science" to "Powers rapid exploratory data analysis (EDA), data cleaning with tidyr/dplyr, and insight storytelling.",
      "Statistics" to "Acts as the primary tool for probability distributions, t-tests, chi-square tests, confidence intervals, and ANOVA.",
      "Machine Learning" to "Frameworks like tidymodels, caret, randomForest, and xgboost support end-to-end training, cross-validation, and ROC evaluation.",
      "Data Analytics" to "Transforms messy CSV/Excel/SQL tables into clean summaries, KPIs, and interactive Shiny web dashboards."
    ),
    osInstallSteps = listOf(
      "Step 1: Download R from CRAN" to "Visit https://cran.r-project.org/ and choose 'Download R for Windows', 'Download R for macOS', or 'Download R for Linux'. Current stable release: R 4.6.2.",
      "Step 2: Install R on Windows" to "Click 'base' -> 'Download R-4.6.2 for Windows', open the .exe installer, keep default options (Next -> Next), and finish. It installs both 64-bit RGui and Rscript.exe.",
      "Step 3: Install R on macOS" to "Choose the .pkg matching your Mac chip (arm64 for Apple Silicon M1–M4 or x86_64 for Intel). Double-click to install. Also install XQuartz (xquartz.org) if using X11 graphics.",
      "Step 4: Install R on Linux (Ubuntu/Debian/Fedora)" to "On Ubuntu/Debian run: sudo apt update && sudo apt install -y r-base r-base-dev\nOn Fedora/RHEL run: sudo dnf install R",
      "Step 5: Install RStudio Desktop" to "Go to https://posit.co/download/rstudio-desktop/, click 'Download RStudio Desktop' for your OS, and run the installer AFTER installing R.",
      "Step 6: Open R Console or RStudio" to "To open standalone R Console, type 'R' in terminal or open RGui/R.app. For full IDE workflow, launch RStudio — it automatically detects your installed R version."
    ),
    rstudioPanels = listOf(
      RRStudioPaneInfo(
        paneName = "1. Source Editor (R Scripts)",
        position = "Top-Left Pane",
        role = "Write, edit, and save multi-line .R script files cleanly before running them.",
        commonActions = listOf("File -> New File -> R Script (Ctrl+Shift+N)", "Ctrl+S / Cmd+S to save script", "Ctrl+Enter / Cmd+Return to run current or selected lines")
      ),
      RRStudioPaneInfo(
        paneName = "2. R Console",
        position = "Bottom-Left Pane",
        role = "Interactive prompt (>) where R executes commands immediately and displays text outputs, warnings, and errors.",
        commonActions = listOf("Type 2 + 2 and press Enter to evaluate immediately", "Up/Down arrow keys recall previous commands", "Ctrl+L clears Console screen")
      ),
      RRStudioPaneInfo(
        paneName = "3. Environment Panel",
        position = "Top-Right Pane",
        role = "Displays all active variables, vectors, functions, and data frames currently loaded in R memory along with their types and values.",
        commonActions = listOf("Click a data frame name to inspect it in a spreadsheet viewer", "Click broom icon to clear workspace variables")
      ),
      RRStudioPaneInfo(
        paneName = "4. Files Panel",
        position = "Bottom-Right Tab: Files",
        role = "Visual file explorer showing your current working directory, scripts, and CSV/Excel datasets.",
        commonActions = listOf("Click 'More -> Set As Working Directory' to point R to your data folder")
      ),
      RRStudioPaneInfo(
        paneName = "5. Plots Panel",
        position = "Bottom-Right Tab: Plots",
        role = "Renders graphs produced by plot(), hist(), barplot(), or ggplot2 with Zoom and Export buttons.",
        commonActions = listOf("Navigate back/forward through chart history arrows", "Export as PNG, PDF, or Copy to Clipboard")
      ),
      RRStudioPaneInfo(
        paneName = "6. Packages Panel",
        position = "Bottom-Right Tab: Packages",
        role = "Lists installed libraries with checkboxes to load/unload them or buttons to install/update CRAN packages.",
        commonActions = listOf("Click Install -> enter package name -> Install", "Equivalent code: install.packages(\"pkg\") and library(pkg)")
      ),
      RRStudioPaneInfo(
        paneName = "7. Help Panel",
        position = "Bottom-Right Tab: Help",
        role = "Shows built-in function manuals, parameters, usage syntax, and runnable examples.",
        commonActions = listOf("Type ?mean or help(lm) in the Console to view official documentation immediately")
      )
    ),
    workflowSteps = listOf(
      "Create & Save an R File" to "In RStudio: File -> New File -> R Script. Write your code (e.g., x <- c(10, 20, 30); mean(x)). Press Ctrl+S (Cmd+S) and save as analysis.R.",
      "Run Selected Lines" to "Highlight one or more lines (or place cursor on a line) and click 'Run' or press Ctrl+Enter (Windows/Linux) / Cmd+Return (macOS).",
      "Run an Entire R Program" to "Click 'Source' (top-right of Source Editor) or run Rscript analysis.R in terminal to execute every line top-to-bottom.",
      "Install & Load Packages" to "Install once per machine: install.packages(\"ggplot2\")\nLoad at the top of every new R session: library(ggplot2)"
    )
  )
}
