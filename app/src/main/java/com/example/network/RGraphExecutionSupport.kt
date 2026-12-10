package com.example.network

import com.example.model.LanguageQuickSample
import okio.ByteString.Companion.encodeUtf8

enum class RPackageAvailability(val badgeLabel: String) {
  VERIFIED_NATIVE("Verified Native"),
  COMPATIBILITY_LAYER("R Cairo Compat Layer"),
  UNSUPPORTED_ON_SANDBOX("Not Installed on Judge0 CE")
}

data class RSupportedPackageInfo(
  val packageName: String,
  val verifiedVersion: String,
  val availability: RPackageAvailability,
  val summary: String
)

object RGraphExecutionSupport {

  const val PLOT_MARKER_PREFIX = UniversalGraphRenderingEngine.PLOT_MARKER_PREFIX
  const val PLOT_PDF_MARKER_PREFIX = UniversalGraphRenderingEngine.PLOT_PDF_MARKER_PREFIX
  const val MAX_CAPTURED_PLOTS = UniversalGraphRenderingEngine.MAX_CAPTURED_PLOTS

  val supportedPackages: List<RSupportedPackageInfo> = listOf(
    RSupportedPackageInfo(
      packageName = "graphics",
      verifiedVersion = "4.0.0",
      availability = RPackageAvailability.VERIFIED_NATIVE,
      summary = "Base R plotting: plot(), barplot(), pie(), hist(), boxplot(), dotchart(), stripchart(), contour(), heatmap(), persp()."
    ),
    RSupportedPackageInfo(
      packageName = "grDevices",
      verifiedVersion = "4.0.0",
      availability = RPackageAvailability.VERIFIED_NATIVE,
      summary = "Headless Cairo PNG graphics device (type = \"cairo\") & color palettes."
    ),
    RSupportedPackageInfo(
      packageName = "lattice",
      verifiedVersion = "0.20-41",
      availability = RPackageAvailability.VERIFIED_NATIVE,
      summary = "Trellis multivariate & 3D graphs: xyplot(), barchart(), bwplot(), densityplot(), levelplot(), wireframe(), cloud()."
    ),
    RSupportedPackageInfo(
      packageName = "MASS",
      verifiedVersion = "7.3-51.6",
      availability = RPackageAvailability.VERIFIED_NATIVE,
      summary = "2D kernel density estimation kde2d(), truehist(), and parcoord()."
    ),
    RSupportedPackageInfo(
      packageName = "ggplot2",
      verifiedVersion = "Compat Layer",
      availability = RPackageAvailability.COMPATIBILITY_LAYER,
      summary = "Uses native ggplot2 if present, or Pbrain's pure-R Grammar of Graphics Cairo engine on Judge0 CE (geom_bar/col/point/line/area/histogram/boxplot/density/smooth, facet_wrap/grid, themes & labs)."
    ),
    RSupportedPackageInfo(
      packageName = "corrplot",
      verifiedVersion = "Not installed",
      availability = RPackageAvailability.UNSUPPORTED_ON_SANDBOX,
      summary = "Not installed on Judge0 CE R 4.0.0; use heatmap(), image(), or lattice::levelplot(cor(df)) instead."
    ),
    RSupportedPackageInfo(
      packageName = "plotly",
      verifiedVersion = "Not installed",
      availability = RPackageAvailability.UNSUPPORTED_ON_SANDBOX,
      summary = "Interactive HTML/JS widgets are not installed on headless Judge0 CE; use persp(), lattice::wireframe(), or lattice::cloud() for 3D graphs."
    )
  )

  val verifiedGraphSamples: List<LanguageQuickSample> = listOf(
    LanguageQuickSample(
      title = "Barplot",
      code = """# Basic Customized Barplot
langs <- c("R", "Python", "Go", "Julia", "Scala")
users <- c(68, 92, 81, 34, 45)
cols <- c("#7C3AED", "#2563EB", "#059669", "#D97706", "#DB2777")
bp <- barplot(
  users,
  names.arg = langs,
  col = cols,
  border = NA,
  ylim = c(0, 108),
  main = "Data Science Language Adoption",
  xlab = "Language",
  ylab = "Adoption Score (%)",
  las = 1
)
grid(nx = NA, ny = NULL, col = "#CBD5E1", lty = "dotted")
text(bp, users + 4, labels = paste0(users, "%"), font = 2, cex = 0.9)
cat("Rendered barplot for", length(langs), "languages\n")"""
    ),
    LanguageQuickSample(
      title = "Pie Chart",
      code = """# Customized Pie Chart with Percentages & Legend
slices <- c(38, 27, 20, 15)
labels <- c("ML Models", "ETL Pipelines", "Visualization", "Reporting")
pct <- round(100 * slices / sum(slices), 1)
pal <- c("#2563EB", "#10B981", "#F59E0B", "#8B5CF6")
pie(
  slices,
  labels = paste0(labels, " (", pct, "%)"),
  col = pal,
  border = "white",
  main = "Analytics Time Allocation"
)
legend("bottomleft", legend = labels, fill = pal, bty = "n", cex = 0.85)
cat("Pie chart rendered\n")"""
    ),
    LanguageQuickSample(
      title = "Histogram & Density",
      code = """# Histogram + Overlaid Density Curve
set.seed(42)
scores <- c(rnorm(140, mean = 72, sd = 8), rnorm(60, mean = 88, sd = 5))
hist(
  scores,
  breaks = 16,
  probability = TRUE,
  col = adjustcolor("#38BDF8", alpha.f = 0.55),
  border = "#0284C7",
  main = "Exam Score Distribution & Density",
  xlab = "Score",
  ylab = "Density",
  las = 1
)
d <- density(scores)
lines(d, col = "#7C3AED", lwd = 3)
abline(v = mean(scores), col = "#DC2626", lwd = 2, lty = 2)
legend("topleft", legend = c("Histogram", "Kernel Density", "Mean"),
       fill = c(adjustcolor("#38BDF8", 0.55), NA, NA),
       border = c("#0284C7", NA, NA),
       lty = c(NA, 1, 2), lwd = c(NA, 3, 2),
       col = c(NA, "#7C3AED", "#DC2626"), bty = "n")
cat("Mean score:", round(mean(scores), 2), "\n")"""
    ),
    LanguageQuickSample(
      title = "Scatter + Trend",
      code = """# Customized Scatter Plot with Regression Line
data(mtcars)
cols <- c("#2563EB", "#10B981", "#EF4444")[factor(mtcars${'$'}cyl)]
plot(
  mtcars${'$'}wt, mtcars${'$'}mpg,
  col = cols,
  pch = c(16, 17, 15)[factor(mtcars${'$'}cyl)],
  cex = 1.4,
  main = "Car Weight vs Fuel Efficiency (mtcars)",
  xlab = "Weight (1000 lbs)",
  ylab = "Miles Per Gallon (MPG)",
  las = 1
)
grid(col = "#E2E8F0")
abline(lm(mpg ~ wt, data = mtcars), col = "#0F172A", lwd = 2.5, lty = 2)
legend("topright", legend = c("4 cyl", "6 cyl", "8 cyl", "Linear Fit"),
       col = c("#2563EB", "#10B981", "#EF4444", "#0F172A"),
       pch = c(16, 17, 15, NA), lty = c(NA, NA, NA, 2), lwd = c(NA, NA, NA, 2.5),
       bty = "o", bg = "#F8FAFC")
cat("Correlation r =", round(cor(mtcars${'$'}wt, mtcars${'$'}mpg), 3), "\n")"""
    ),
    LanguageQuickSample(
      title = "Line & Area",
      code = """# Multi-Series Line & Area Chart
months <- 1:12
rev <- c(18, 22, 25, 29, 34, 38, 42, 40, 47, 53, 58, 66)
cost <- c(12, 14, 15, 16, 18, 20, 22, 21, 23, 25, 27, 30)
par(bg = "#F8FAFC")
plot(
  months, rev,
  type = "o", pch = 19, lwd = 3, col = "#059669",
  ylim = c(0, 75), xaxt = "n",
  main = "Monthly Revenue vs Operating Cost",
  xlab = "Month", ylab = "USD (Thousands)", las = 1
)
axis(1, at = months, labels = month.abb)
grid(col = "#CBD5E1")
polygon(c(months, rev(months)), c(rev, rev(cost)),
        col = adjustcolor("#10B981", alpha.f = 0.22), border = NA)
lines(months, cost, type = "o", pch = 17, lwd = 2.5, lty = 2, col = "#DC2626")
legend("topleft", legend = c("Revenue", "Cost", "Profit Margin"),
       col = c("#059669", "#DC2626", adjustcolor("#10B981", 0.35)),
       lty = c(1, 2, NA), lwd = c(3, 2.5, NA), pch = c(19, 17, 15), bty = "n")
cat("Total profit:", sum(rev - cost), "K\n")"""
    ),
    LanguageQuickSample(
      title = "Multi-Plot Dashboard",
      code = """# 2x2 Dashboard + Second Figure (Multiple Graphs)
par(mfrow = c(2, 2), mar = c(4, 4, 3, 1), bg = "#FFFFFF")
boxplot(mpg ~ cyl, data = mtcars, col = c("#93C5FD", "#6EE7B7", "#FCA5A5"),
        main = "MPG by Cylinders", xlab = "Cylinders", ylab = "MPG")
dotchart(head(mtcars${'$'}hp, 8), labels = head(rownames(mtcars), 8),
         col = "#7C3AED", pch = 19, main = "Top Cars Horsepower")
stripchart(Sepal.Length ~ Species, data = iris, vertical = TRUE, method = "jitter",
           pch = 16, col = c("#2563EB", "#059669", "#D97706"),
           main = "Iris Sepal Length")
plot(AirPassengers, col = "#0284C7", lwd = 2, main = "Airline Time Series")

# Second standalone figure:
par(mfrow = c(1, 1))
heatmap(cor(mtcars[, 1:6]), symm = TRUE, main = "mtcars Correlation Heatmap")
cat("Generated 2 figures (2x2 dashboard + heatmap)\n")"""
    ),
    LanguageQuickSample(
      title = "Contour & 3D Surface",
      code = """# Advanced 3D Surface & Filled Contour (2 Figures)
x <- seq(-3, 3, length.out = 36)
y <- seq(-3, 3, length.out = 36)
z <- outer(x, y, function(a, b) sin(sqrt(a^2 + b^2)) / (sqrt(a^2 + b^2) + 0.3))

filled.contour(
  x, y, z,
  color.palette = terrain.colors,
  plot.title = title(main = "2D Wave Interference Contour", xlab = "X", ylab = "Y")
)

persp(
  x, y, z,
  theta = 35, phi = 28, expand = 0.65,
  col = "#38BDF8", border = "#0F172A", shade = 0.45,
  ticktype = "detailed",
  main = "3D Sinc Wave Surface (persp)",
  xlab = "X", ylab = "Y", zlab = "Amplitude"
)
cat("Rendered contour + 3D surface\n")"""
    ),
    LanguageQuickSample(
      title = "ggplot2 Bar & Scatter",
      code = """# ggplot2 Grammar of Graphics (Bar + Faceted Scatter)
library(ggplot2)

dept_df <- data.frame(
  dept = c("AI/ML", "Cloud", "Security", "Mobile", "Data"),
  avg_score = c(91, 84, 88, 79, 86)
)
p1 <- ggplot(dept_df, aes(x = dept, y = avg_score, fill = dept)) +
  geom_col(width = 0.65) +
  labs(title = "ggplot2: Department Benchmark", x = "Track", y = "Score", fill = "Track") +
  theme_minimal()
print(p1)

p2 <- ggplot(mtcars, aes(x = wt, y = mpg, color = factor(cyl))) +
  geom_point(size = 3) +
  geom_smooth(method = "lm", se = FALSE) +
  facet_wrap(~cyl) +
  labs(title = "ggplot2: Faceted Weight vs MPG", x = "Weight", y = "MPG", color = "Cylinders") +
  theme_bw()
print(p2)
cat("Rendered 2 ggplot2 figures\n")"""
    ),
    LanguageQuickSample(
      title = "Lattice 3D Cloud",
      code = """# Native Lattice Multivariate & 3D Cloud Plot
library(lattice)
p <- cloud(
  mpg ~ wt * hp | factor(cyl),
  data = mtcars,
  pch = 19,
  col = "#7C3AED",
  main = "Lattice 3D Cloud: MPG ~ Weight * HP by Cylinders"
)
print(p)
cat("Lattice 3D plot rendered\n")"""
    )
  )

  private val plottingCallRegex = Regex(
    """\b(?:plot|plot\.default|plot\.ts|ts\.plot|barplot|pie|hist|boxplot|dotchart|stripchart|matplot|curve|coplot|pairs|mosaicplot|assocplot|sunflowerplot|symbols|contour|filled\.contour|image|heatmap|persp|stars|qqnorm|qqplot|acf|pacf|interaction\.plot|spineplot|cdplot|fourfoldplot|biplot|screeplot|abline|lines|points|polygon|legend|par|layout|png|jpeg|bmp|tiff|svg|X11|x11|windows|quartz|dev\.new|ggplot|qplot|ggsave|xyplot|barchart|bwplot|densityplot|histogram|levelplot|contourplot|wireframe|cloud|splom|parallelplot|dotplot|stripplot|grid\.newpage|grid\.draw|corrplot|plot_ly)\s*\(""",
    RegexOption.IGNORE_CASE
  )

  private val plottingLibraryRegex = Regex(
    """\b(?:library|require|requireNamespace)\s*\(\s*["']?(?:ggplot2|lattice|graphics|grDevices|grid|corrplot|plotly)["']?""",
    RegexOption.IGNORE_CASE
  )

  private val plottingNamespaceRegex = Regex(
    """\b(?:ggplot2|lattice|graphics|grDevices|grid|corrplot|plotly)::[A-Za-z0-9_.]+"""
  )

  fun usesRPlotting(code: String): Boolean {
    if (code.isBlank()) return false
    val stripped = stripRCommentsAndStrings(code)
    return plottingCallRegex.containsMatchIn(stripped) ||
      plottingLibraryRegex.containsMatchIn(stripped) ||
      plottingNamespaceRegex.containsMatchIn(stripped)
  }

  private fun usesGgplot2(code: String): Boolean {
    val stripped = stripRCommentsAndStrings(code)
    return Regex("""\b(?:ggplot|qplot|ggsave)\s*\(""").containsMatchIn(stripped) ||
      Regex("""\b(?:library|require)\s*\(\s*["']?ggplot2["']?""").containsMatchIn(stripped) ||
      stripped.contains("ggplot2::")
  }

  /**
   * Wraps plotting R scripts with an isolated headless Cairo PNG graphics pipeline that:
   * - Enables Cairo PNG rendering on headless Linux sandboxes (`options(bitmapType = "cairo")`)
   * - Automatically captures multi-page base R, lattice, grid, and ggplot2 output as high-res PNGs
   * - Captures explicit `png(...)` / `dev.new(...)` outputs created by the user script
   * - Emits `__PBRAIN_PLOT_PNG__:<idx>:<w>x<h>:<title_b64>:<png_b64>` markers cleanly and removes temp files
   *
   * Non-plotting scripts are returned verbatim so standard stdout/stdin behavior is 100% preserved.
   */
  fun prepareRSourceForExecution(code: String): String {
    if (!usesRPlotting(code)) return code
    val userCodeBase64 = code.encodeUtf8().base64()
    val includeGgplotCompat = usesGgplot2(code)
    val ggplotCompatBlock = if (includeGgplotCompat) GGPLOT2_COMPAT_R_CODE else ""

    return buildString {
      appendLine("suppressWarnings(try({ if (isTRUE(capabilities(\"cairo\"))) options(bitmapType = \"cairo\") }, silent = TRUE))")
      appendLine("options(warn = 1)")
      appendLine(".pb_b64_chars <- c(LETTERS, letters, as.character(0:9), \"+\", \"/\")")
      appendLine(".pb_b64_decode <- function(s) {")
      appendLine("  s <- gsub(\"[^A-Za-z0-9+/=]\", \"\", as.character(s)[1L])")
      appendLine("  n <- nchar(s, type = \"bytes\")")
      appendLine("  if (n == 0L || (n %% 4L) != 0L) return(raw(0))")
      appendLine("  pad <- 0L")
      appendLine("  if (n >= 1L && substr(s, n, n) == \"=\") pad <- pad + 1L")
      appendLine("  if (n >= 2L && substr(s, n - 1L, n - 1L) == \"=\") pad <- pad + 1L")
      appendLine("  idx <- match(strsplit(s, \"\", fixed = TRUE)[[1L]], .pb_b64_chars) - 1L")
      appendLine("  idx[is.na(idx)] <- 0L")
      appendLine("  m <- matrix(as.integer(idx), nrow = 4L)")
      appendLine("  b1 <- bitwOr(bitwShiftL(m[1L, ], 2L), bitwShiftR(m[2L, ], 4L))")
      appendLine("  b2 <- bitwOr(bitwShiftL(bitwAnd(m[2L, ], 15L), 4L), bitwShiftR(m[3L, ], 2L))")
      appendLine("  b3 <- bitwOr(bitwShiftL(bitwAnd(m[3L, ], 3L), 6L), m[4L, ])")
      appendLine("  out <- as.raw(as.vector(rbind(b1, b2, b3)))")
      appendLine("  if (pad > 0L) out <- out[seq_len(length(out) - pad)]")
      appendLine("  out")
      appendLine("}")
      appendLine(".pb_b64_encode <- function(r) {")
      appendLine("  r <- as.raw(r)")
      appendLine("  n <- length(r)")
      appendLine("  if (n == 0L) return(\"\")")
      appendLine("  vals <- as.integer(r)")
      appendLine("  rem <- n %% 3L")
      appendLine("  pad <- if (rem == 0L) 0L else 3L - rem")
      appendLine("  if (pad > 0L) vals <- c(vals, rep(0L, pad))")
      appendLine("  m <- matrix(vals, nrow = 3L)")
      appendLine("  i1 <- bitwShiftR(m[1L, ], 2L)")
      appendLine("  i2 <- bitwOr(bitwShiftL(bitwAnd(m[1L, ], 3L), 4L), bitwShiftR(m[2L, ], 4L))")
      appendLine("  i3 <- bitwOr(bitwShiftL(bitwAnd(m[2L, ], 15L), 2L), bitwShiftR(m[3L, ], 6L))")
      appendLine("  i4 <- bitwAnd(m[3L, ], 63L)")
      appendLine("  enc <- .pb_b64_chars[as.vector(rbind(i1, i2, i3, i4)) + 1L]")
      appendLine("  if (pad > 0L) {")
      appendLine("    len_e <- length(enc)")
      appendLine("    enc[(len_e - pad + 1L):len_e] <- \"=\"")
      appendLine("  }")
      appendLine("  paste0(enc, collapse = \"\")")
      appendLine("}")
      appendLine(".pb_pdf_fallback_seq <- 0L")
      appendLine(".pb_open_png_device <- function(pat, w_px, h_px, dpi = 144) {")
      appendLine("  if (isTRUE(capabilities(\"cairo\"))) {")
      appendLine("    ok_cairo <- tryCatch({")
      appendLine("      grDevices::png(filename = pat, width = w_px, height = h_px, res = dpi, type = \"cairo\")")
      appendLine("      TRUE")
      appendLine("    }, error = function(e) FALSE)")
      appendLine("    if (isTRUE(ok_cairo)) return(invisible(TRUE))")
      appendLine("  }")
      appendLine("  if (isTRUE(capabilities(\"png\"))) {")
      appendLine("    ok_png <- tryCatch({")
      appendLine("      grDevices::png(filename = pat, width = w_px, height = h_px, res = dpi)")
      appendLine("      TRUE")
      appendLine("    }, error = function(e) FALSE)")
      appendLine("    if (isTRUE(ok_png)) return(invisible(TRUE))")
      appendLine("  }")
      appendLine("  .pb_pdf_fallback_seq <<- .pb_pdf_fallback_seq + 1L")
      appendLine("  pdf_path <- file.path(.pb_plot_dir, sprintf(\"pb_fallback_%03d_%dx%d.pdf\", .pb_pdf_fallback_seq, as.integer(w_px), as.integer(h_px)))")
      appendLine("  tryCatch({")
      appendLine("    grDevices::pdf(file = pdf_path, width = max(3.5, w_px / dpi), height = max(2.5, h_px / dpi), onefile = TRUE, paper = \"special\")")
      appendLine("    invisible(TRUE)")
      appendLine("  }, error = function(e) {")
      appendLine("    stop(paste0(\"Failed to initialize headless R graphics device: \", conditionMessage(e)))")
      appendLine("  })")
      appendLine("}")
      appendLine(".pb_plot_dir <- tempfile(\"pb_r_plots_\")")
      appendLine("dir.create(.pb_plot_dir, recursive = TRUE, showWarnings = FALSE)")
      appendLine(".pb_plot_titles <- character(0)")
      appendLine(".pb_push_title <- function(t) {")
      appendLine("  if (!is.null(t) && length(t) > 0L) {")
      appendLine("    s <- trimws(as.character(t[[1L]]))")
      appendLine("    if (nzchar(s)) .pb_plot_titles <<- c(.pb_plot_titles, s)")
      appendLine("  }")
      appendLine("}")
      appendLine(".pb_wd_pngs_before <- list.files(getwd(), pattern = \"\\\\.png$\", full.names = TRUE, ignore.case = TRUE)")
      appendLine(".pb_tmp_pngs_before <- list.files(tempdir(), pattern = \"\\\\.png$\", full.names = TRUE, ignore.case = TRUE)")
      appendLine(".pb_custom_dev_seq <- 0L")
      appendLine(".pb_dev_env <- new.env(parent = emptyenv())")
      appendLine(".pb_dev_env${'$'}X11 <- function(...) grDevices::dev.new(...)")
      appendLine(".pb_dev_env${'$'}x11 <- function(...) grDevices::dev.new(...)")
      appendLine(".pb_dev_env${'$'}windows <- function(...) grDevices::dev.new(...)")
      appendLine(".pb_dev_env${'$'}quartz <- function(...) grDevices::dev.new(...)")
      appendLine(".pb_dev_env${'$'}png <- function(filename = \"Rplot%03d.png\", width = 480, height = 480, units = \"px\", res = 144, ...) {")
      appendLine("  w_px <- if (identical(units, \"in\")) as.integer(round(width * res)) else as.integer(round(width))")
      appendLine("  h_px <- if (identical(units, \"in\")) as.integer(round(height * res)) else as.integer(round(height))")
      appendLine("  w_px <- max(360L, min(2000L, if (is.na(w_px) || w_px <= 0L) 720L else w_px))")
      appendLine("  h_px <- max(280L, min(1600L, if (is.na(h_px) || h_px <= 0L) 540L else h_px))")
      appendLine("  args <- list(...)")
      appendLine("  if (isTRUE(capabilities(\"cairo\")) && is.null(args${'$'}type)) {")
      appendLine("    ok_c <- tryCatch({")
      appendLine("      do.call(grDevices::png, c(list(filename = filename, width = width, height = height, units = units, res = res, type = \"cairo\"), args))")
      appendLine("      TRUE")
      appendLine("    }, error = function(e) FALSE)")
      appendLine("    if (isTRUE(ok_c)) return(invisible(NULL))")
      appendLine("  }")
      appendLine("  .pb_open_png_device(filename, w_px, h_px, dpi = if (is.na(res)) 144 else res)")
      appendLine("}")
      appendLine("if (!(\"pbrain:headless_devices\" %in% search())) attach(.pb_dev_env, name = \"pbrain:headless_devices\", warn.conflicts = FALSE)")
      appendLine("options(device = function(width = 7, height = 5, ...) {")
      appendLine("  .pb_custom_dev_seq <<- .pb_custom_dev_seq + 1L")
      appendLine("  w_in <- suppressWarnings(as.numeric(width)); if (is.na(w_in) || w_in <= 0) w_in <- 7")
      appendLine("  h_in <- suppressWarnings(as.numeric(height)); if (is.na(h_in) || h_in <= 0) h_in <- 5")
      appendLine("  w_px <- max(360L, min(2000L, as.integer(round(w_in * 144))))")
      appendLine("  h_px <- max(280L, min(1600L, as.integer(round(h_in * 144))))")
      appendLine("  pat <- file.path(.pb_plot_dir, sprintf(\"pb_dev_%03d_%%03d.png\", .pb_custom_dev_seq))")
      appendLine("  .pb_open_png_device(pat, w_px, h_px, dpi = 144)")
      appendLine("})")
      if (ggplotCompatBlock.isNotEmpty()) {
        appendLine(ggplotCompatBlock)
      }
      appendLine(".pb_user_b64 <- \"$userCodeBase64\"")
      appendLine(".pb_user_src <- rawToChar(.pb_b64_decode(.pb_user_b64))")
      appendLine("Encoding(.pb_user_src) <- \"UTF-8\"")
      appendLine(".pb_eval_err <- NULL")
      appendLine("tryCatch({")
      appendLine("  .pb_exprs <- parse(text = .pb_user_src, keep.source = TRUE)")
      appendLine("  for (.pb_i in seq_along(.pb_exprs)) {")
      appendLine("    .pb_res <- withVisible(eval(.pb_exprs[[.pb_i]], envir = .GlobalEnv))")
      appendLine("    if (isTRUE(.pb_res${'$'}visible)) {")
      appendLine("      .pb_val <- .pb_res${'$'}value")
      appendLine("      if (inherits(.pb_val, c(\"ggplot\", \"gg\", \"pb_gg\", \"trellis\", \"gtable\", \"grob\"))) {")
      appendLine("        if (inherits(.pb_val, \"trellis\")) .pb_push_title(.pb_val${'$'}main)")
      appendLine("        if (inherits(.pb_val, c(\"ggplot\", \"gg\", \"pb_gg\")) && !is.null(.pb_val${'$'}labels${'$'}title)) .pb_push_title(.pb_val${'$'}labels${'$'}title)")
      appendLine("        print(.pb_val)")
      appendLine("      } else {")
      appendLine("        print(.pb_val)")
      appendLine("      }")
      appendLine("    }")
      appendLine("  }")
      appendLine("}, error = function(e) {")
      appendLine("  .pb_eval_err <<- e")
      appendLine("})")
      appendLine("while (grDevices::dev.cur() > 1L) {")
      appendLine("  try(grDevices::dev.off(), silent = TRUE)")
      appendLine("}")
      appendLine("if (\"pbrain:headless_devices\" %in% search()) try(detach(\"pbrain:headless_devices\"), silent = TRUE)")
      appendLine(".pb_internal_pngs <- sort(list.files(.pb_plot_dir, pattern = \"\\\\.png$\", full.names = TRUE))")
      appendLine(".pb_wd_pngs_after <- setdiff(list.files(getwd(), pattern = \"\\\\.png$\", full.names = TRUE, ignore.case = TRUE), .pb_wd_pngs_before)")
      appendLine(".pb_tmp_pngs_after <- setdiff(list.files(tempdir(), pattern = \"\\\\.png$\", full.names = TRUE, ignore.case = TRUE), .pb_tmp_pngs_before)")
      appendLine(".pb_all_pngs <- unique(c(.pb_internal_pngs, sort(.pb_wd_pngs_after), sort(.pb_tmp_pngs_after)))")
      appendLine(".pb_all_pngs <- .pb_all_pngs[file.exists(.pb_all_pngs)]")
      appendLine(".pb_emitted <- 0L")
      appendLine(".pb_png_sig <- as.raw(c(0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a))")
      appendLine(".pb_read_uint32_be <- function(raw4) {")
      appendLine("  vals <- as.numeric(raw4)")
      appendLine("  as.integer(((vals[1] * 256 + vals[2]) * 256 + vals[3]) * 256 + vals[4])")
      appendLine("}")
      appendLine("for (.pb_f in .pb_all_pngs) {")
      appendLine("  if (.pb_emitted >= ${MAX_CAPTURED_PLOTS}L) break")
      appendLine("  .pb_sz <- file.info(.pb_f)${'$'}size")
      appendLine("  if (is.na(.pb_sz) || .pb_sz < 64 || .pb_sz > 1400000) next")
      appendLine("  .pb_raw <- tryCatch(readBin(.pb_f, what = \"raw\", n = .pb_sz), error = function(e) raw(0))")
      appendLine("  if (length(.pb_raw) < 24L || !identical(.pb_raw[1:8], .pb_png_sig)) next")
      appendLine("  .pb_w <- .pb_read_uint32_be(.pb_raw[17:20])")
      appendLine("  .pb_h <- .pb_read_uint32_be(.pb_raw[21:24])")
      appendLine("  .pb_emitted <- .pb_emitted + 1L")
      appendLine("  .pb_title <- if (.pb_emitted <= length(.pb_plot_titles) && nzchar(.pb_plot_titles[.pb_emitted])) .pb_plot_titles[.pb_emitted] else paste(\"R Figure\", .pb_emitted)")
      appendLine("  .pb_t_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_title)))")
      appendLine("  .pb_p_b64 <- .pb_b64_encode(.pb_raw)")
      appendLine("  flush(stdout())")
      appendLine("  cat(sprintf(\"${PLOT_MARKER_PREFIX}%d:%dx%d:%s:%s\\n\", .pb_emitted, .pb_w, .pb_h, .pb_t_b64, .pb_p_b64))")
      appendLine("  flush(stdout())")
      appendLine("}")
      appendLine(".pb_fallback_pdfs <- sort(list.files(.pb_plot_dir, pattern = \"^pb_fallback_.*\\\\.pdf$\", full.names = TRUE))")
      appendLine("for (.pb_pf in .pb_fallback_pdfs) {")
      appendLine("  if (.pb_emitted >= ${MAX_CAPTURED_PLOTS}L) break")
      appendLine("  .pb_sz <- file.info(.pb_pf)${'$'}size")
      appendLine("  if (is.na(.pb_sz) || .pb_sz < 64 || .pb_sz > 2000000) next")
      appendLine("  .pb_raw <- tryCatch(readBin(.pb_pf, what = \"raw\", n = .pb_sz), error = function(e) raw(0))")
      appendLine("  if (length(.pb_raw) < 16L) next")
      appendLine("  .pb_emitted <- .pb_emitted + 1L")
      appendLine("  .pb_m <- regmatches(basename(.pb_pf), regexec(\"pb_fallback_[0-9]+_([0-9]+)x([0-9]+)\\\\.pdf$\", basename(.pb_pf)))[[1L]]")
      appendLine("  .pb_w <- if (length(.pb_m) >= 3L) as.integer(.pb_m[2L]) else 1008L")
      appendLine("  .pb_h <- if (length(.pb_m) >= 3L) as.integer(.pb_m[3L]) else 720L")
      appendLine("  .pb_title <- if (.pb_emitted <= length(.pb_plot_titles) && nzchar(.pb_plot_titles[.pb_emitted])) .pb_plot_titles[.pb_emitted] else paste(\"R Figure\", .pb_emitted)")
      appendLine("  .pb_t_b64 <- .pb_b64_encode(charToRaw(enc2utf8(.pb_title)))")
      appendLine("  .pb_p_b64 <- .pb_b64_encode(.pb_raw)")
      appendLine("  flush(stdout())")
      appendLine("  cat(sprintf(\"${PLOT_PDF_MARKER_PREFIX}%d:%dx%d:%s:%s\\n\", .pb_emitted, .pb_w, .pb_h, .pb_t_b64, .pb_p_b64))")
      appendLine("  flush(stdout())")
      appendLine("}")
      appendLine("unlink(.pb_plot_dir, recursive = TRUE, force = TRUE)")
      appendLine("if (!is.null(.pb_eval_err)) {")
      appendLine("  message(\"Error: \", conditionMessage(.pb_eval_err))")
      appendLine("  quit(save = \"no\", status = 1)")
      appendLine("}")
    }
  }

  fun extractPlotsFromStdout(rawStdout: String): ExtractedPlotOutput {
    return UniversalGraphRenderingEngine.extractVisualOutput(
      language = com.example.model.CompilerLanguage.R,
      rawStdout = rawStdout
    )
  }

  fun formatRError(
    rawError: String,
    code: String,
    statusDescription: String = ""
  ): String {
    val trimmed = rawError.trim()
    val hints = mutableListOf<String>()

    val missingPkgMatch = Regex("""there is no package called ['"]([A-Za-z0-9_.]+)['"]""").find(trimmed)
    if (missingPkgMatch != null) {
      val pkg = missingPkgMatch.groupValues[1]
      hints += when (pkg.lowercase()) {
        "plotly" -> "Package Unavailable: 'plotly' is not installed in the Judge0 CE R 4.0.0 sandbox and interactive HTML widgets require a browser. Use Base R persp(), filled.contour(), or lattice::wireframe() / lattice::cloud() for 3D and contour plots."
        "corrplot" -> "Package Unavailable: 'corrplot' is not installed in the Judge0 CE R 4.0.0 sandbox. Use Base R heatmap(cor(df)), image(), or lattice::levelplot(cor(df)) to render correlation matrices."
        "tidyverse", "dplyr", "tidyr" -> "Package Unavailable: '$pkg' is not installed in Judge0 CE R 4.0.0. Use Base R data.frame helpers (subset(), aggregate(), merge(), tapply(), order()) and tibble (which is installed)."
        else -> "Missing R Package: '$pkg' is not installed in the Judge0 CE R 4.0.0 sandbox. Available graphics/stats packages include: graphics, grDevices, lattice, MASS, KernSmooth, mgcv, stats, and Pbrain's ggplot2 layer."
      }
    } else if (trimmed.contains("unable to open connection to X11", ignoreCase = true) ||
      trimmed.contains("unable to start device PNG", ignoreCase = true)
    ) {
      hints += "Graphics Device Hint: Headless Linux sandboxes have no X11 display. Pass type = \"cairo\" in png(..., type = \"cairo\") or omit png() so Pbrain captures plots automatically."
    } else if (trimmed.contains("figure margins too large", ignoreCase = true)) {
      hints += "Layout Hint: Plot margins exceeded canvas size. Reduce par(mar = c(4, 4, 2, 1)) or use fewer panels in par(mfrow = ...)."
    } else if (trimmed.contains("lengths differ", ignoreCase = true)) {
      hints += "Data Dimension Hint: X and Y vectors must have the exact same length before calling plot(), lines(), or barplot()."
    } else if (trimmed.contains("need finite 'xlim'", ignoreCase = true) ||
      trimmed.contains("need finite 'ylim'", ignoreCase = true)
    ) {
      hints += "Data Range Hint: Input vector contains only NA/NaN/Inf or is empty. Filter NAs with na.omit(x) before plotting."
    } else if (statusDescription.contains("Time Limit Exceeded", ignoreCase = true) ||
      trimmed.contains("Time Limit Exceeded", ignoreCase = true)
    ) {
      hints += "Execution Timeout Hint: Reduce dataset size, grid resolution (e.g. length.out = 35 for 3D/contour), or loop iterations to stay within the 5-second sandbox CPU limit."
    }

    if (hints.isEmpty()) return trimmed
    return buildString {
      if (trimmed.isNotEmpty()) {
        append(trimmed)
        append("\n\n")
      }
      append(hints.joinToString("\n"))
    }
  }

  private fun stripRCommentsAndStrings(code: String): String {
    val out = StringBuilder(code.length)
    var i = 0
    val n = code.length
    while (i < n) {
      val ch = code[i]
      when {
        ch == '#' -> {
          while (i < n && code[i] != '\n') {
            out.append(' ')
            i++
          }
        }
        ch == '"' || ch == '\'' -> {
          val q = ch
          out.append(' ')
          i++
          while (i < n) {
            if (code[i] == '\\' && i + 1 < n) {
              out.append("  ")
              i += 2
              continue
            }
            val c = code[i]
            out.append(if (c == '\n') '\n' else ' ')
            i++
            if (c == q) break
          }
        }
        else -> {
          out.append(ch)
          i++
        }
      }
    }
    return out.toString()
  }

  /**
   * Pure-R Grammar-of-Graphics compatibility layer activated ONLY when `ggplot2` is not
   * natively installed on the R runtime, so `library(ggplot2)` + `ggplot(...) + geom_*()`
   * executes real R calculations and renders genuine Cairo PNG figures on Judge0 CE.
   */
  private val GGPLOT2_COMPAT_R_CODE = """
if (!requireNamespace("ggplot2", quietly = TRUE)) {
  .pb_orig_library <- base::library
  .pb_orig_require <- base::require

  .pb_gg_env <- new.env(parent = globalenv())
  .pb_gg_state <- new.env(parent = emptyenv())
  .pb_gg_state${'$'}last_plot <- NULL

  .pb_gg_palette <- c(
    "#2563EB", "#10B981", "#F59E0B", "#EF4444",
    "#8B5CF6", "#06B6D4", "#EC4899", "#84CC16"
  )

  .pb_gg_brewer_palettes <- list(
    Set1 = c("#E41A1C", "#377EB8", "#4DAF4A", "#984EA3", "#FF7F00", "#A65628", "#F781BF"),
    Set2 = c("#66C2A5", "#FC8D62", "#8DA0CB", "#E78AC3", "#A6D854", "#FFD92F", "#E5C494"),
    Dark2 = c("#1B9E77", "#D95F02", "#7570B3", "#E7298A", "#66A61E", "#E6AB02", "#A6761D"),
    Paired = c("#A6CEE3", "#1F78B4", "#B2DF8A", "#33A02C", "#FB9A99", "#E31A1C", "#FDBF6F")
  )

  .pb_gg_eval_aes <- function(mapping, df) {
    out <- list()
    if (is.null(mapping) || length(mapping) == 0L) return(out)
    for (nm in names(mapping)) {
      expr <- mapping[[nm]]
      out[[nm]] <- tryCatch(
        eval(expr, envir = df, enclos = .GlobalEnv),
        error = function(e) stop(paste0("ggplot2 aes(", nm, ") error: ", conditionMessage(e)))
      )
    }
    out
  }

  .pb_gg_aes_label <- function(mapping, nm) {
    if (is.null(mapping) || is.null(mapping[[nm]])) return(NULL)
    paste(deparse(mapping[[nm]]), collapse = " ")
  }

  .pb_gg_merge_mapping <- function(base_map, layer_map) {
    res <- if (is.null(base_map)) list() else base_map
    if (!is.null(layer_map)) {
      for (nm in names(layer_map)) res[[nm]] <- layer_map[[nm]]
    }
    structure(res, class = "pb_aes")
  }

  .pb_gg_assign_colors <- function(vals, manual_vals = NULL, pal_name = NULL) {
    f <- factor(vals)
    lvls <- levels(f)
    n <- length(lvls)
    pal <- if (!is.null(manual_vals)) {
      if (!is.null(names(manual_vals)) && all(lvls %in% names(manual_vals))) {
        unname(manual_vals[lvls])
      } else {
        rep(manual_vals, length.out = n)
      }
    } else if (!is.null(pal_name) && pal_name %in% names(.pb_gg_brewer_palettes)) {
      rep(.pb_gg_brewer_palettes[[pal_name]], length.out = n)
    } else {
      rep(.pb_gg_palette, length.out = n)
    }
    list(cols = pal[as.integer(f)], levels = lvls, palette = pal)
  }

  .pb_gg_theme_spec <- function(name = "minimal") {
    switch(name,
      dark = list(
        name = "dark", plot_bg = "#0F172A", panel_bg = "#1E293B",
        text_col = "#F8FAFC", axis_col = "#94A3B8", grid_col = "#334155",
        show_grid = TRUE, box_border = TRUE
      ),
      bw = list(
        name = "bw", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF",
        text_col = "#0F172A", axis_col = "#334155", grid_col = "#CBD5E1",
        show_grid = TRUE, box_border = TRUE
      ),
      classic = list(
        name = "classic", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF",
        text_col = "#0F172A", axis_col = "#0F172A", grid_col = NA,
        show_grid = FALSE, box_border = FALSE
      ),
      light = list(
        name = "light", plot_bg = "#FFFFFF", panel_bg = "#F8FAFC",
        text_col = "#0F172A", axis_col = "#475569", grid_col = "#E2E8F0",
        show_grid = TRUE, box_border = TRUE
      ),
      gray = , grey = list(
        name = "gray", plot_bg = "#FFFFFF", panel_bg = "#EBEBEB",
        text_col = "#0F172A", axis_col = "#334155", grid_col = "#FFFFFF",
        show_grid = TRUE, box_border = FALSE
      ),
      void = list(
        name = "void", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF",
        text_col = "#0F172A", axis_col = NA, grid_col = NA,
        show_grid = FALSE, box_border = FALSE
      ),
      list(
        name = "minimal", plot_bg = "#FFFFFF", panel_bg = "#FFFFFF",
        text_col = "#0F172A", axis_col = "#475569", grid_col = "#E2E8F0",
        show_grid = TRUE, box_border = FALSE
      )
    )
  }

  .pb_gg_render_panel <- function(p, panel_df, panel_title = NULL, xlim_ov = NULL, ylim_ov = NULL) {
    th <- p${'$'}theme
    layers <- p${'$'}layers
    if (length(layers) == 0L) {
      plot.new()
      return(invisible(NULL))
    }

    first_layer <- layers[[1L]]
    df0 <- if (!is.null(first_layer${'$'}data)) first_layer${'$'}data else panel_df
    if (is.null(df0)) df0 <- data.frame(row.names = 1L)
    map0 <- .pb_gg_merge_mapping(p${'$'}mapping, first_layer${'$'}mapping)
    aes0 <- .pb_gg_eval_aes(map0, df0)

    x_title <- p${'$'}labels${'$'}x %||% .pb_gg_aes_label(map0, "x") %||% ""
    y_title <- p${'$'}labels${'$'}y %||% .pb_gg_aes_label(map0, "y") %||% ""
    main_title <- panel_title %||% p${'$'}labels${'$'}title %||% ""

    col_key <- aes0${'$'}colour %||% aes0${'$'}color
    fill_key <- aes0${'$'}fill
    legend_title <- p${'$'}labels${'$'}colour %||% p${'$'}labels${'$'}color %||% p${'$'}labels${'$'}fill %||%
      .pb_gg_aes_label(map0, "colour") %||% .pb_gg_aes_label(map0, "color") %||% .pb_gg_aes_label(map0, "fill")

    legend_info <- NULL
    if (!is.null(col_key)) {
      legend_info <- .pb_gg_assign_colors(col_key, p${'$'}scales${'$'}color_manual, p${'$'}scales${'$'}color_brewer)
    } else if (!is.null(fill_key)) {
      legend_info <- .pb_gg_assign_colors(fill_key, p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}fill_brewer)
    }

    draw_legend_inside <- !is.null(legend_info) && !identical(p${'$'}theme_mods${'$'}legend.position, "none")

    g_type <- first_layer${'$'}geom

    # Bar / Col charts
    if (g_type %in% c("bar", "col")) {
      xv <- aes0${'$'}x
      if (is.null(xv)) stop(paste0("geom_", g_type, "() requires x aesthetic."))
      if (g_type == "col" || identical(first_layer${'$'}params${'$'}stat, "identity")) {
        yv <- as.numeric(aes0${'$'}y)
        if (is.null(yv)) stop("geom_col() requires y aesthetic.")
        if (!is.null(fill_key) && !identical(as.character(fill_key), as.character(xv))) {
          tab <- tapply(yv, list(factor(fill_key), factor(xv)), sum, default = 0)
          beside_flag <- identical(first_layer${'$'}params${'$'}position, "dodge")
          bar_cols <- .pb_gg_assign_colors(rownames(tab), p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}fill_brewer)${'$'}palette
          ylim_use <- ylim_ov %||% c(0, max(if (beside_flag) tab else colSums(tab), na.rm = TRUE) * 1.15)
          bp <- barplot(
            tab, beside = beside_flag, col = adjustcolor(bar_cols, alpha.f = first_layer${'$'}params${'$'}alpha %||% 0.9),
            border = first_layer${'$'}params${'$'}color %||% NA,
            main = main_title, xlab = if (p${'$'}coord_flip) y_title else x_title,
            ylab = if (p${'$'}coord_flip) x_title else y_title,
            horiz = isTRUE(p${'$'}coord_flip),
            ylim = if (!p${'$'}coord_flip) ylim_use else NULL,
            xlim = if (p${'$'}coord_flip) ylim_use else NULL,
            col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
          )
          if (th${'$'}show_grid) grid(nx = NA, ny = NULL, col = th${'$'}grid_col, lty = "dotted")
          if (draw_legend_inside) {
            legend("topright", legend = rownames(tab), fill = bar_cols, bty = "n", cex = 0.8, text.col = th${'$'}text_col)
          }
        } else {
          agg <- aggregate(yv ~ factor(xv, levels = unique(as.character(xv))), FUN = sum)
          bar_cols <- if (!is.null(fill_key)) {
            .pb_gg_assign_colors(agg[[1L]], p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}fill_brewer)${'$'}cols
          } else {
            rep(first_layer${'$'}params${'$'}fill %||% "#2563EB", nrow(agg))
          }
          ylim_use <- ylim_ov %||% c(0, max(agg[[2L]], na.rm = TRUE) * 1.15)
          barplot(
            agg[[2L]], names.arg = as.character(agg[[1L]]),
            col = adjustcolor(bar_cols, alpha.f = first_layer${'$'}params${'$'}alpha %||% 0.9),
            border = first_layer${'$'}params${'$'}color %||% NA,
            main = main_title,
            xlab = if (p${'$'}coord_flip) y_title else x_title,
            ylab = if (p${'$'}coord_flip) x_title else y_title,
            horiz = isTRUE(p${'$'}coord_flip),
            ylim = if (!p${'$'}coord_flip) ylim_use else NULL,
            xlim = if (p${'$'}coord_flip) ylim_use else NULL,
            col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
          )
          if (th${'$'}show_grid) grid(nx = NA, ny = NULL, col = th${'$'}grid_col, lty = "dotted")
        }
      } else {
        if (!is.null(fill_key) && !identical(as.character(fill_key), as.character(xv))) {
          tab <- table(factor(fill_key), factor(xv))
          beside_flag <- identical(first_layer${'$'}params${'$'}position, "dodge")
          bar_cols <- .pb_gg_assign_colors(rownames(tab), p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}fill_brewer)${'$'}palette
          barplot(
            tab, beside = beside_flag, col = adjustcolor(bar_cols, alpha.f = first_layer${'$'}params${'$'}alpha %||% 0.9),
            border = first_layer${'$'}params${'$'}color %||% NA,
            main = main_title, xlab = if (p${'$'}coord_flip) "Count" else x_title,
            ylab = if (p${'$'}coord_flip) x_title else "Count",
            horiz = isTRUE(p${'$'}coord_flip),
            col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
          )
          if (draw_legend_inside) {
            legend("topright", legend = rownames(tab), fill = bar_cols, bty = "n", cex = 0.8, text.col = th${'$'}text_col)
          }
        } else {
          tab <- table(factor(xv))
          bar_cols <- if (!is.null(fill_key)) {
            .pb_gg_assign_colors(names(tab), p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}fill_brewer)${'$'}cols
          } else {
            rep(first_layer${'$'}params${'$'}fill %||% "#2563EB", length(tab))
          }
          barplot(
            tab, col = adjustcolor(bar_cols, alpha.f = first_layer${'$'}params${'$'}alpha %||% 0.9),
            border = first_layer${'$'}params${'$'}color %||% NA,
            main = main_title, xlab = if (p${'$'}coord_flip) "Count" else x_title,
            ylab = if (p${'$'}coord_flip) x_title else "Count",
            horiz = isTRUE(p${'$'}coord_flip),
            ylim = if (!p${'$'}coord_flip) (ylim_ov %||% c(0, max(tab) * 1.15)) else NULL,
            col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
          )
          if (th${'$'}show_grid) grid(nx = NA, ny = NULL, col = th${'$'}grid_col, lty = "dotted")
        }
      }
      return(invisible(NULL))
    }

    # Histogram
    if (g_type == "histogram") {
      xv <- as.numeric(aes0${'$'}x)
      xv <- xv[is.finite(xv)]
      if (length(xv) == 0L) stop("geom_histogram() requires finite x values.")
      bins <- first_layer${'$'}params${'$'}bins %||% 15L
      bw <- first_layer${'$'}params${'$'}binwidth
      brks <- if (!is.null(bw) && is.numeric(bw) && bw > 0) {
        seq(floor(min(xv)), ceiling(max(xv)) + bw, by = bw)
      } else {
        bins
      }
      hist(
        xv, breaks = brks,
        col = adjustcolor(first_layer${'$'}params${'$'}fill %||% "#2563EB", alpha.f = first_layer${'$'}params${'$'}alpha %||% 0.8),
        border = first_layer${'$'}params${'$'}color %||% "#FFFFFF",
        main = main_title, xlab = x_title, ylab = if (nzchar(y_title)) y_title else "Count",
        xlim = xlim_ov, ylim = ylim_ov,
        col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
      )
      if (th${'$'}show_grid) grid(col = th${'$'}grid_col, lty = "dotted")
      return(invisible(NULL))
    }

    # Density plot
    if (g_type == "density") {
      xv <- as.numeric(aes0${'$'}x)
      grp <- col_key %||% fill_key
      adj <- first_layer${'$'}params${'$'}adjust %||% 1
      alp <- first_layer${'$'}params${'$'}alpha %||% 0.35
      if (!is.null(grp)) {
        lvls <- levels(factor(grp))
        pal <- .pb_gg_assign_colors(lvls, p${'$'}scales${'$'}color_manual %||% p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}color_brewer)${'$'}palette
        dens_list <- lapply(lvls, function(lv) {
          sub_x <- xv[as.character(grp) == lv]
          sub_x <- sub_x[is.finite(sub_x)]
          if (length(sub_x) >= 2L) density(sub_x, adjust = adj) else NULL
        })
        dens_valid <- Filter(Negate(is.null), dens_list)
        xr <- xlim_ov %||% range(unlist(lapply(dens_valid, function(d) d${'$'}x)))
        yr <- ylim_ov %||% c(0, max(unlist(lapply(dens_valid, function(d) d${'$'}y))) * 1.12)
        plot(xr, yr, type = "n", main = main_title, xlab = x_title,
             ylab = if (nzchar(y_title)) y_title else "Density",
             col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1)
        if (th${'$'}show_grid) grid(col = th${'$'}grid_col, lty = "dotted")
        for (i in seq_along(dens_list)) {
          d <- dens_list[[i]]
          if (!is.null(d)) {
            polygon(c(d${'$'}x, rev(d${'$'}x)), c(d${'$'}y, rep(0, length(d${'$'}y))),
                    col = adjustcolor(pal[i], alpha.f = alp), border = NA)
            lines(d, col = pal[i], lwd = first_layer${'$'}params${'$'}linewidth %||% 2.2)
          }
        }
        if (draw_legend_inside) {
          legend("topright", legend = lvls, fill = adjustcolor(pal, alpha.f = alp), border = pal,
                 title = legend_title, bty = "n", cex = 0.8, text.col = th${'$'}text_col)
        }
      } else {
        xv <- xv[is.finite(xv)]
        d <- density(xv, adjust = adj)
        fcol <- first_layer${'$'}params${'$'}fill %||% "#2563EB"
        ccol <- first_layer${'$'}params${'$'}color %||% "#1D4ED8"
        plot(d, main = main_title, xlab = x_title,
             ylab = if (nzchar(y_title)) y_title else "Density",
             xlim = xlim_ov, ylim = ylim_ov, col = ccol, lwd = first_layer${'$'}params${'$'}linewidth %||% 2.4,
             col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1)
        if (th${'$'}show_grid) grid(col = th${'$'}grid_col, lty = "dotted")
        polygon(c(d${'$'}x, rev(d${'$'}x)), c(d${'$'}y, rep(0, length(d${'$'}y))),
                col = adjustcolor(fcol, alpha.f = alp), border = ccol)
      }
      return(invisible(NULL))
    }

    # Boxplot
    if (g_type == "boxplot") {
      yv <- as.numeric(aes0${'$'}y %||% aes0${'$'}x)
      xv <- if (!is.null(aes0${'$'}y) && !is.null(aes0${'$'}x)) factor(aes0${'$'}x) else NULL
      alp <- first_layer${'$'}params${'$'}alpha %||% 0.8
      if (!is.null(xv)) {
        bcols <- if (!is.null(fill_key)) {
          .pb_gg_assign_colors(levels(xv), p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}fill_brewer)${'$'}palette
        } else {
          rep(first_layer${'$'}params${'$'}fill %||% "#60A5FA", length(levels(xv)))
        }
        boxplot(
          yv ~ xv, col = adjustcolor(bcols, alpha.f = alp),
          border = first_layer${'$'}params${'$'}color %||% th${'$'}text_col,
          main = main_title, xlab = x_title, ylab = y_title,
          ylim = ylim_ov, horizontal = isTRUE(p${'$'}coord_flip),
          col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
        )
      } else {
        boxplot(
          yv, col = adjustcolor(first_layer${'$'}params${'$'}fill %||% "#60A5FA", alpha.f = alp),
          border = first_layer${'$'}params${'$'}color %||% th${'$'}text_col,
          main = main_title, ylab = y_title,
          ylim = ylim_ov, horizontal = isTRUE(p${'$'}coord_flip),
          col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
        )
      }
      if (th${'$'}show_grid) grid(nx = NA, ny = NULL, col = th${'$'}grid_col, lty = "dotted")
      return(invisible(NULL))
    }

    # Continuous / multi-layer XY canvas (point, line, area, smooth, hline, vline, abline, text)
    all_x <- numeric(0)
    all_y <- numeric(0)
    x_levels <- NULL
    for (ly in layers) {
      dfl <- if (!is.null(ly${'$'}data)) ly${'$'}data else panel_df
      if (is.null(dfl)) next
      mpl <- .pb_gg_merge_mapping(p${'$'}mapping, ly${'$'}mapping)
      ael <- .pb_gg_eval_aes(mpl, dfl)
      if (!is.null(ael${'$'}x)) {
        if (is.factor(ael${'$'}x) || is.character(ael${'$'}x)) {
          x_levels <- unique(c(x_levels, as.character(ael${'$'}x)))
          all_x <- c(all_x, seq_along(x_levels))
        } else {
          all_x <- c(all_x, as.numeric(ael${'$'}x))
        }
      }
      if (!is.null(ael${'$'}y)) all_y <- c(all_y, as.numeric(ael${'$'}y))
    }
    all_x <- all_x[is.finite(all_x)]
    all_y <- all_y[is.finite(all_y)]
    xr <- xlim_ov %||% if (length(all_x)) range(all_x) else c(0, 1)
    yr <- ylim_ov %||% if (length(all_y)) range(all_y) else c(0, 1)
    if (diff(xr) == 0) xr <- xr + c(-0.5, 0.5)
    if (diff(yr) == 0) yr <- yr + c(-0.5, 0.5)

    plot(
      xr, yr, type = "n",
      main = main_title, xlab = x_title, ylab = y_title,
      xaxt = if (!is.null(x_levels)) "n" else "s",
      bty = if (th${'$'}box_border) "o" else "l",
      col.main = th${'$'}text_col, col.lab = th${'$'}text_col, col.axis = th${'$'}axis_col, las = 1
    )
    rect(par("usr")[1], par("usr")[3], par("usr")[2], par("usr")[4], col = th${'$'}panel_bg, border = NA)
    if (th${'$'}box_border) box(col = th${'$'}axis_col)
    if (!is.null(x_levels)) axis(1, at = seq_along(x_levels), labels = x_levels, col.axis = th${'$'}axis_col)
    if (th${'$'}show_grid) grid(col = th${'$'}grid_col, lty = "dotted")

    for (ly in layers) {
      dfl <- if (!is.null(ly${'$'}data)) ly${'$'}data else panel_df
      mpl <- .pb_gg_merge_mapping(p${'$'}mapping, ly${'$'}mapping)
      ael <- if (!is.null(dfl)) .pb_gg_eval_aes(mpl, dfl) else list()
      xv_raw <- ael${'$'}x
      xv <- if (!is.null(x_levels) && !is.null(xv_raw)) match(as.character(xv_raw), x_levels) else as.numeric(xv_raw)
      yv <- as.numeric(ael${'$'}y)
      ck <- ael${'$'}colour %||% ael${'$'}color %||% ael${'$'}fill
      cols <- if (!is.null(ck)) {
        .pb_gg_assign_colors(ck, p${'$'}scales${'$'}color_manual %||% p${'$'}scales${'$'}fill_manual, p${'$'}scales${'$'}color_brewer)${'$'}cols
      } else {
        rep(ly${'$'}params${'$'}color %||% ly${'$'}params${'$'}colour %||% ly${'$'}params${'$'}fill %||% "#2563EB", length(xv))
      }
      alp <- ly${'$'}params${'$'}alpha %||% 0.9

      if (ly${'$'}geom == "point") {
        pch_val <- ly${'$'}params${'$'}shape %||% 19
        cex_val <- (ly${'$'}params${'$'}size %||% 2.5) * 0.55
        points(xv, yv, col = adjustcolor(cols, alpha.f = alp), pch = pch_val, cex = cex_val)
      } else if (ly${'$'}geom == "line") {
        grp <- ael${'$'}group %||% ck
        lwd_val <- ly${'$'}params${'$'}linewidth %||% ly${'$'}params${'$'}size %||% 2.2
        lty_val <- ly${'$'}params${'$'}linetype %||% 1
        if (!is.null(grp)) {
          lvls <- levels(factor(grp))
          pal <- .pb_gg_assign_colors(lvls, p${'$'}scales${'$'}color_manual, p${'$'}scales${'$'}color_brewer)${'$'}palette
          for (i in seq_along(lvls)) {
            idx <- which(as.character(grp) == lvls[i])
            ord <- idx[order(xv[idx])]
            lines(xv[ord], yv[ord], col = adjustcolor(pal[i], alpha.f = alp), lwd = lwd_val, lty = lty_val)
          }
        } else {
          ord <- order(xv)
          lines(xv[ord], yv[ord], col = adjustcolor(cols[1L], alpha.f = alp), lwd = lwd_val, lty = lty_val)
        }
      } else if (ly${'$'}geom == "area") {
        ord <- order(xv)
        xo <- xv[ord]; yo <- yv[ord]
        fcol <- ly${'$'}params${'$'}fill %||% cols[1L]
        ccol <- ly${'$'}params${'$'}color %||% fcol
        polygon(c(xo, rev(xo)), c(yo, rep(0, length(yo))), col = adjustcolor(fcol, alpha.f = ly${'$'}params${'$'}alpha %||% 0.4), border = NA)
        lines(xo, yo, col = ccol, lwd = 2)
      } else if (ly${'$'}geom == "smooth") {
        ok <- is.finite(xv) & is.finite(yv)
        if (sum(ok) >= 2L) {
          xs <- xv[ok]; ys <- yv[ok]
          grp <- ck
          if (!is.null(grp)) {
            lvls <- levels(factor(grp[ok]))
            pal <- .pb_gg_assign_colors(lvls, p${'$'}scales${'$'}color_manual, p${'$'}scales${'$'}color_brewer)${'$'}palette
            for (i in seq_along(lvls)) {
              sel <- as.character(grp[ok]) == lvls[i]
              if (sum(sel) >= 2L) {
                fit <- lm(ys[sel] ~ xs[sel])
                xseq <- seq(min(xs[sel]), max(xs[sel]), length.out = 50)
                lines(xseq, predict(fit, newdata = list(xs = xseq)), col = pal[i], lwd = 2.2)
              }
            }
          } else {
            fit <- lm(ys ~ xs)
            xseq <- seq(min(xs), max(xs), length.out = 60)
            lines(xseq, coef(fit)[1] + coef(fit)[2] * xseq, col = ly${'$'}params${'$'}color %||% "#DC2626", lwd = 2.4)
          }
        }
      } else if (ly${'$'}geom == "hline") {
        abline(h = ly${'$'}params${'$'}yintercept, col = ly${'$'}params${'$'}color %||% "#475569", lty = ly${'$'}params${'$'}linetype %||% 2, lwd = ly${'$'}params${'$'}linewidth %||% 1.5)
      } else if (ly${'$'}geom == "vline") {
        abline(v = ly${'$'}params${'$'}xintercept, col = ly${'$'}params${'$'}color %||% "#475569", lty = ly${'$'}params${'$'}linetype %||% 2, lwd = ly${'$'}params${'$'}linewidth %||% 1.5)
      } else if (ly${'$'}geom == "abline") {
        abline(a = ly${'$'}params${'$'}intercept %||% 0, b = ly${'$'}params${'$'}slope %||% 1, col = ly${'$'}params${'$'}color %||% "#475569", lty = ly${'$'}params${'$'}linetype %||% 2, lwd = ly${'$'}params${'$'}linewidth %||% 1.5)
      } else if (ly${'$'}geom == "text") {
        lbls <- as.character(ael${'$'}label)
        if (!is.null(lbls)) text(xv, yv, labels = lbls, col = cols, cex = (ly${'$'}params${'$'}size %||% 3.5) / 3.5)
      }
    }

    if (draw_legend_inside) {
      legend("topright", legend = legend_info${'$'}levels, col = legend_info${'$'}palette, pch = 19,
             title = legend_title, bty = "n", cex = 0.85, text.col = th${'$'}text_col)
    }
  }

  `%||%` <- function(a, b) if (!is.null(a)) a else b

  .pb_gg_env${'$'}ggplot <- function(data = NULL, mapping = NULL) {
    obj <- list(
      data = data,
      mapping = mapping,
      layers = list(),
      labels = list(title = NULL, subtitle = NULL, x = NULL, y = NULL, color = NULL, colour = NULL, fill = NULL),
      facet = NULL,
      theme = .pb_gg_theme_spec("minimal"),
      theme_mods = list(),
      scales = list(color_manual = NULL, fill_manual = NULL, color_brewer = NULL, fill_brewer = NULL),
      coord_flip = FALSE,
      xlim = NULL,
      ylim = NULL
    )
    class(obj) <- c("pb_gg", "ggplot")
    .pb_gg_state${'$'}last_plot <- obj
    obj
  }

  .pb_gg_env${'$'}qplot <- function(x, y = NULL, data = NULL, geom = NULL, main = NULL, xlab = NULL, ylab = NULL, ...) {
    df <- if (!is.null(data)) data else if (!is.null(y)) data.frame(x = x, y = y) else data.frame(x = x)
    p <- if (!is.null(y) || (!is.null(data) && "y" %in% names(df))) {
      .pb_gg_env${'$'}ggplot(df, .pb_gg_env${'$'}aes(x = x, y = y))
    } else {
      .pb_gg_env${'$'}ggplot(df, .pb_gg_env${'$'}aes(x = x))
    }
    g <- if (!is.null(geom)) geom[1L] else if (!is.null(y)) "point" else "histogram"
    p <- p + switch(g, line = .pb_gg_env${'$'}geom_line(), bar = .pb_gg_env${'$'}geom_bar(), histogram = .pb_gg_env${'$'}geom_histogram(), .pb_gg_env${'$'}geom_point())
    if (!is.null(main) || !is.null(xlab) || !is.null(ylab)) p <- p + .pb_gg_env${'$'}labs(title = main, x = xlab, y = ylab)
    p
  }

  .pb_gg_env${'$'}aes <- function(...) {
    mc <- as.list(match.call())[-1L]
    nms <- names(mc)
    if (is.null(nms)) nms <- rep("", length(mc))
    pos_idx <- 1L
    for (i in seq_along(mc)) {
      if (!nzchar(nms[i])) {
        if (pos_idx == 1L && !("x" %in% nms)) {
          nms[i] <- "x"
        } else if (pos_idx == 2L && !("y" %in% nms)) {
          nms[i] <- "y"
        }
        pos_idx <- pos_idx + 1L
      }
    }
    names(mc) <- nms
    structure(mc, class = "pb_aes")
  }

  .pb_gg_env${'$'}vars <- function(...) {
    mc <- as.list(match.call())[-1L]
    vapply(mc, deparse, character(1L))
  }

  .pb_gg_make_layer <- function(geom_name, mapping = NULL, data = NULL, params = list()) {
    structure(list(geom = geom_name, mapping = mapping, data = data, params = params), class = "pb_gg_component")
  }

  .pb_gg_env${'$'}geom_bar <- function(mapping = NULL, data = NULL, stat = "count", position = "stack", fill = NULL, color = NULL, colour = NULL, width = 0.75, alpha = 0.9, ...) {
    .pb_gg_make_layer("bar", mapping, data, list(stat = stat, position = position, fill = fill, color = color %||% colour, width = width, alpha = alpha))
  }
  .pb_gg_env${'$'}geom_col <- function(mapping = NULL, data = NULL, position = "stack", fill = NULL, color = NULL, colour = NULL, width = 0.75, alpha = 0.9, ...) {
    .pb_gg_make_layer("col", mapping, data, list(stat = "identity", position = position, fill = fill, color = color %||% colour, width = width, alpha = alpha))
  }
  .pb_gg_env${'$'}geom_point <- function(mapping = NULL, data = NULL, color = NULL, colour = NULL, fill = NULL, size = 2.5, shape = 19, alpha = 0.85, ...) {
    .pb_gg_make_layer("point", mapping, data, list(color = color %||% colour, fill = fill, size = size, shape = shape, alpha = alpha))
  }
  .pb_gg_env${'$'}geom_line <- function(mapping = NULL, data = NULL, color = NULL, colour = NULL, linetype = 1, linewidth = 2.2, size = NULL, alpha = 1, ...) {
    .pb_gg_make_layer("line", mapping, data, list(color = color %||% colour, linetype = linetype, linewidth = linewidth, size = size, alpha = alpha))
  }
  .pb_gg_env${'$'}geom_area <- function(mapping = NULL, data = NULL, fill = NULL, color = NULL, colour = NULL, alpha = 0.4, ...) {
    .pb_gg_make_layer("area", mapping, data, list(fill = fill, color = color %||% colour, alpha = alpha))
  }
  .pb_gg_env${'$'}geom_histogram <- function(mapping = NULL, data = NULL, bins = 15, binwidth = NULL, fill = NULL, color = NULL, colour = NULL, alpha = 0.85, ...) {
    .pb_gg_make_layer("histogram", mapping, data, list(bins = bins, binwidth = binwidth, fill = fill, color = color %||% colour, alpha = alpha))
  }
  .pb_gg_env${'$'}geom_boxplot <- function(mapping = NULL, data = NULL, fill = NULL, color = NULL, colour = NULL, alpha = 0.8, ...) {
    .pb_gg_make_layer("boxplot", mapping, data, list(fill = fill, color = color %||% colour, alpha = alpha))
  }
  .pb_gg_env${'$'}geom_density <- function(mapping = NULL, data = NULL, fill = NULL, color = NULL, colour = NULL, adjust = 1, alpha = 0.35, linewidth = 2.2, ...) {
    .pb_gg_make_layer("density", mapping, data, list(fill = fill, color = color %||% colour, adjust = adjust, alpha = alpha, linewidth = linewidth))
  }
  .pb_gg_env${'$'}geom_smooth <- function(mapping = NULL, data = NULL, method = "lm", se = TRUE, color = NULL, colour = NULL, fill = NULL, ...) {
    .pb_gg_make_layer("smooth", mapping, data, list(method = method, se = se, color = color %||% colour, fill = fill))
  }
  .pb_gg_env${'$'}geom_hline <- function(yintercept, color = NULL, colour = NULL, linetype = 2, linewidth = 1.5, ...) {
    .pb_gg_make_layer("hline", NULL, NULL, list(yintercept = yintercept, color = color %||% colour, linetype = linetype, linewidth = linewidth))
  }
  .pb_gg_env${'$'}geom_vline <- function(xintercept, color = NULL, colour = NULL, linetype = 2, linewidth = 1.5, ...) {
    .pb_gg_make_layer("vline", NULL, NULL, list(xintercept = xintercept, color = color %||% colour, linetype = linetype, linewidth = linewidth))
  }
  .pb_gg_env${'$'}geom_abline <- function(slope = 1, intercept = 0, color = NULL, colour = NULL, linetype = 2, linewidth = 1.5, ...) {
    .pb_gg_make_layer("abline", NULL, NULL, list(slope = slope, intercept = intercept, color = color %||% colour, linetype = linetype, linewidth = linewidth))
  }
  .pb_gg_env${'$'}geom_text <- function(mapping = NULL, data = NULL, size = 3.5, color = NULL, colour = NULL, ...) {
    .pb_gg_make_layer("text", mapping, data, list(size = size, color = color %||% colour))
  }

  .pb_gg_env${'$'}labs <- function(...) {
    args <- list(...)
    structure(list(type = "labs", values = args), class = "pb_gg_component")
  }
  .pb_gg_env${'$'}ggtitle <- function(label, subtitle = NULL) {
    .pb_gg_env${'$'}labs(title = label, subtitle = subtitle)
  }
  .pb_gg_env${'$'}xlab <- function(label) .pb_gg_env${'$'}labs(x = label)
  .pb_gg_env${'$'}ylab <- function(label) .pb_gg_env${'$'}labs(y = label)

  .pb_gg_env${'$'}facet_wrap <- function(facets, nrow = NULL, ncol = NULL, scales = "fixed") {
    vars_chr <- if (inherits(facets, "formula")) all.vars(facets) else as.character(facets)
    structure(list(type = "facet_wrap", vars = vars_chr, nrow = nrow, ncol = ncol, scales = scales), class = "pb_gg_component")
  }
  .pb_gg_env${'$'}facet_grid <- function(rows = NULL, cols = NULL, scales = "fixed") {
    vars_chr <- if (inherits(rows, "formula")) all.vars(rows) else c(as.character(rows), as.character(cols))
    vars_chr <- vars_chr[vars_chr != "."]
    structure(list(type = "facet_grid", vars = vars_chr, scales = scales), class = "pb_gg_component")
  }

  .pb_gg_env${'$'}theme_minimal <- function(...) structure(list(type = "theme_preset", name = "minimal"), class = "pb_gg_component")
  .pb_gg_env${'$'}theme_bw <- function(...) structure(list(type = "theme_preset", name = "bw"), class = "pb_gg_component")
  .pb_gg_env${'$'}theme_classic <- function(...) structure(list(type = "theme_preset", name = "classic"), class = "pb_gg_component")
  .pb_gg_env${'$'}theme_dark <- function(...) structure(list(type = "theme_preset", name = "dark"), class = "pb_gg_component")
  .pb_gg_env${'$'}theme_light <- function(...) structure(list(type = "theme_preset", name = "light"), class = "pb_gg_component")
  .pb_gg_env${'$'}theme_gray <- function(...) structure(list(type = "theme_preset", name = "gray"), class = "pb_gg_component")
  .pb_gg_env${'$'}theme_grey <- .pb_gg_env${'$'}theme_gray
  .pb_gg_env${'$'}theme_void <- function(...) structure(list(type = "theme_preset", name = "void"), class = "pb_gg_component")
  .pb_gg_env${'$'}theme <- function(...) structure(list(type = "theme_mod", mods = list(...)), class = "pb_gg_component")
  .pb_gg_env${'$'}element_text <- function(...) list(...)
  .pb_gg_env${'$'}element_rect <- function(...) list(...)
  .pb_gg_env${'$'}element_line <- function(...) list(...)
  .pb_gg_env${'$'}element_blank <- function() "blank"

  .pb_gg_env${'$'}scale_color_manual <- function(values, ...) structure(list(type = "scale", target = "color_manual", values = values), class = "pb_gg_component")
  .pb_gg_env${'$'}scale_colour_manual <- .pb_gg_env${'$'}scale_color_manual
  .pb_gg_env${'$'}scale_fill_manual <- function(values, ...) structure(list(type = "scale", target = "fill_manual", values = values), class = "pb_gg_component")
  .pb_gg_env${'$'}scale_color_brewer <- function(palette = "Set1", ...) structure(list(type = "scale", target = "color_brewer", values = palette), class = "pb_gg_component")
  .pb_gg_env${'$'}scale_colour_brewer <- .pb_gg_env${'$'}scale_color_brewer
  .pb_gg_env${'$'}scale_fill_brewer <- function(palette = "Set1", ...) structure(list(type = "scale", target = "fill_brewer", values = palette), class = "pb_gg_component")
  .pb_gg_env${'$'}scale_color_discrete <- function(...) structure(list(type = "noop"), class = "pb_gg_component")
  .pb_gg_env${'$'}scale_fill_discrete <- function(...) structure(list(type = "noop"), class = "pb_gg_component")
  .pb_gg_env${'$'}coord_flip <- function() structure(list(type = "coord_flip"), class = "pb_gg_component")
  .pb_gg_env${'$'}coord_cartesian <- function(xlim = NULL, ylim = NULL) structure(list(type = "coord_lim", xlim = xlim, ylim = ylim), class = "pb_gg_component")
  .pb_gg_env${'$'}xlim <- function(...) structure(list(type = "coord_lim", xlim = c(...), ylim = NULL), class = "pb_gg_component")
  .pb_gg_env${'$'}ylim <- function(...) structure(list(type = "coord_lim", xlim = NULL, ylim = c(...)), class = "pb_gg_component")
  .pb_gg_env${'$'}guides <- function(...) structure(list(type = "noop"), class = "pb_gg_component")
  .pb_gg_env${'$'}last_plot <- function() .pb_gg_state${'$'}last_plot

  .pb_gg_env${'$'}ggsave <- function(filename, plot = .pb_gg_state${'$'}last_plot, width = 7, height = 5, dpi = 144, ...) {
    w_px <- max(360L, min(2000L, as.integer(round(width * dpi))))
    h_px <- max(280L, min(1600L, as.integer(round(height * dpi))))
    if (exists(".pb_open_png_device", mode = "function")) {
      .pb_open_png_device(filename, w_px, h_px, dpi = dpi)
    } else if (isTRUE(capabilities("cairo"))) {
      ok_c <- tryCatch({
        grDevices::png(filename = filename, width = w_px, height = h_px, res = dpi, type = "cairo")
        TRUE
      }, error = function(e) FALSE)
      if (!isTRUE(ok_c)) {
        grDevices::png(filename = filename, width = w_px, height = h_px, res = dpi)
      }
    } else {
      grDevices::png(filename = filename, width = w_px, height = h_px, res = dpi)
    }
    on.exit(grDevices::dev.off(), add = TRUE)
    print(plot)
    invisible(filename)
  }

  `+.pb_gg` <- function(e1, e2) {
    if (is.null(e2)) return(e1)
    if (!is.null(e2${'$'}geom)) {
      e1${'$'}layers <- c(e1${'$'}layers, list(e2))
    } else if (identical(e2${'$'}type, "labs")) {
      for (nm in names(e2${'$'}values)) e1${'$'}labels[[nm]] <- e2${'$'}values[[nm]]
    } else if (identical(e2${'$'}type, "theme_preset")) {
      e1${'$'}theme <- .pb_gg_theme_spec(e2${'$'}name)
    } else if (identical(e2${'$'}type, "theme_mod")) {
      for (nm in names(e2${'$'}mods)) e1${'$'}theme_mods[[nm]] <- e2${'$'}mods[[nm]]
    } else if (identical(e2${'$'}type, "scale")) {
      e1${'$'}scales[[e2${'$'}target]] <- e2${'$'}values
    } else if (identical(e2${'$'}type, "coord_flip")) {
      e1${'$'}coord_flip <- TRUE
    } else if (identical(e2${'$'}type, "coord_lim")) {
      if (!is.null(e2${'$'}xlim)) e1${'$'}xlim <- e2${'$'}xlim
      if (!is.null(e2${'$'}ylim)) e1${'$'}ylim <- e2${'$'}ylim
    } else if (identical(e2${'$'}type, "facet_wrap") || identical(e2${'$'}type, "facet_grid")) {
      e1${'$'}facet <- e2
    }
    .pb_gg_state${'$'}last_plot <- e1
    e1
  }

  print.pb_gg <- function(x, ...) {
    .pb_gg_state${'$'}last_plot <- x
    op <- par(no.readonly = TRUE)
    on.exit(par(op), add = TRUE)
    par(bg = x${'$'}theme${'$'}plot_bg, mar = c(4.2, 4.2, 3.2, 1.5))

    if (!is.null(x${'$'}facet) && length(x${'$'}facet${'$'}vars) > 0L && !is.null(x${'$'}data)) {
      fvar <- x${'$'}facet${'$'}vars[1L]
      if (!fvar %in% names(x${'$'}data)) stop(paste0("Facet variable '", fvar, "' not found in data."))
      f_col <- factor(x${'$'}data[[fvar]])
      lvls <- levels(f_col)
      n_pan <- length(lvls)
      nc <- x${'$'}facet${'$'}ncol %||% ceiling(sqrt(n_pan))
      nr <- x${'$'}facet${'$'}nrow %||% ceiling(n_pan / nc)
      par(mfrow = c(nr, nc), oma = c(0, 0, if (!is.null(x${'$'}labels${'$'}title)) 2.2 else 0, 0))
      for (lv in lvls) {
        sub_df <- x${'$'}data[as.character(f_col) == lv, , drop = FALSE]
        .pb_gg_render_panel(x, sub_df, panel_title = paste0(fvar, ": ", lv), xlim_ov = x${'$'}xlim, ylim_ov = x${'$'}ylim)
      }
      if (!is.null(x${'$'}labels${'$'}title)) {
        mtext(x${'$'}labels${'$'}title, outer = TRUE, cex = 1.15, font = 2, col = x${'$'}theme${'$'}text_col)
      }
    } else {
      .pb_gg_render_panel(x, x${'$'}data, panel_title = x${'$'}labels${'$'}title, xlim_ov = x${'$'}xlim, ylim_ov = x${'$'}ylim)
    }
    invisible(x)
  }

  plot.pb_gg <- print.pb_gg
  registerS3method("+", "pb_gg", `+.pb_gg`, envir = .GlobalEnv)
  registerS3method("print", "pb_gg", print.pb_gg, envir = .GlobalEnv)
  registerS3method("plot", "pb_gg", plot.pb_gg, envir = .GlobalEnv)

  library <- function(package, help, pos = 2, lib.loc = NULL, character.only = FALSE, ...) {
    pkg_name <- if (character.only) as.character(package) else as.character(substitute(package))
    if (identical(pkg_name, "ggplot2")) {
      if (!("pbrain:ggplot2" %in% search())) attach(.pb_gg_env, name = "pbrain:ggplot2", warn.conflicts = FALSE)
      return(invisible(search()))
    }
    do.call(.pb_orig_library, list(package = pkg_name, character.only = TRUE, lib.loc = lib.loc, ...))
  }

  require <- function(package, lib.loc = NULL, quietly = FALSE, warn.conflicts = TRUE, character.only = FALSE, ...) {
    pkg_name <- if (character.only) as.character(package) else as.character(substitute(package))
    if (identical(pkg_name, "ggplot2")) {
      if (!("pbrain:ggplot2" %in% search())) attach(.pb_gg_env, name = "pbrain:ggplot2", warn.conflicts = FALSE)
      return(invisible(TRUE))
    }
    do.call(.pb_orig_require, list(package = pkg_name, character.only = TRUE, lib.loc = lib.loc, quietly = quietly, warn.conflicts = warn.conflicts, ...))
  }

  if (!("pbrain:ggplot2" %in% search())) {
    attach(.pb_gg_env, name = "pbrain:ggplot2", warn.conflicts = FALSE)
  }
} else {
  suppressPackageStartupMessages(library(ggplot2))
}
"""
}
