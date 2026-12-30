// PBrain Universal Graph Visualization Engine, R Statistical Gallery (12 Examples),
// Resizable Plot Stage, Plotly + Pure-SVG Fallback Renderer, Data Table Cards & Fullscreen Inspector.
const PBrainVisuals = (() => {
  const DEFAULT_VIEW_PREFS = { scalePct: 100, fitWidth: true, canvasTheme: "white" };
  let viewPrefs = { ...DEFAULT_VIEW_PREFS };
  let plotlyPromise = null;

  // Fullscreen Modal State
  let modalState = {
    plots: [],
    activeIndex: 0,
    zoom: 1,
    rotation: 0,
    showGrid: false,
    bgMode: "white" // white | checker | slate
  };

  function escHtml(v) {
    if (typeof escapeHtml === "function") return escapeHtml(v);
    return String(v ?? "")
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/"/g, "&quot;")
      .replace(/'/g, "&#39;");
  }

  // ============================================================================
  // Complete 12 R Programming Visualizations (9 Required + 3 Advanced Android)
  // ============================================================================
  const R_GRAPH_EXAMPLES = [
    {
      id: "r_line_graph",
      order: 1,
      title: "Line Graph",
      presetName: "1. Line Graph",
      category: "Base R",
      packages: ["graphics", "grDevices"],
      sampleData: "months <- 1:12; rev <- c(18, 22, 25, 29, 34, 38, 42, 40, 47, 53, 58, 66); cost <- c(12, 14, 15, 16, 18, 20, 22, 21, 23, 25, 27, 30)",
      explanation: "Uses plot(..., type='o') with custom month.abb x-axis ticks, lines() for a second cost series, polygon() shading between curves for profit margin, and legend() with clear color/line styles.",
      learningOutcome: "Plot multi-series trends, customize tick labels with axis(), overlay secondary lines, and shade confidence/margin areas using polygon().",
      code: `# 1. Line Graph: Multi-Series Revenue vs Cost with Margin Area
months <- 1:12
rev <- c(18, 22, 25, 29, 34, 38, 42, 40, 47, 53, 58, 66)
cost <- c(12, 14, 15, 16, 18, 20, 22, 21, 23, 25, 27, 30)

par(bg = "#F8FAFC", mar = c(4.5, 4.5, 3.5, 1.5))
plot(
  months, rev,
  type = "o", pch = 19, lwd = 3, col = "#059669",
  ylim = c(0, 75), xaxt = "n",
  main = "Monthly Revenue vs Operating Cost",
  xlab = "Month", ylab = "USD (Thousands)", las = 1
)
axis(1, at = months, labels = month.abb)
grid(col = "#CBD5E1", lty = "dotted")
polygon(
  c(months, rev(months)), c(rev, rev(cost)),
  col = adjustcolor("#10B981", alpha.f = 0.22), border = NA
)
lines(months, cost, type = "o", pch = 17, lwd = 2.5, lty = 2, col = "#DC2626")
legend(
  "topleft",
  legend = c("Revenue", "Operating Cost", "Profit Margin"),
  col = c("#059669", "#DC2626", adjustcolor("#10B981", 0.35)),
  lty = c(1, 2, NA), lwd = c(3, 2.5, NA), pch = c(19, 17, 15),
  bty = "o", bg = "#FFFFFF", cex = 0.85
)
cat("Annual Revenue:", sum(rev), "K | Total Profit:", sum(rev - cost), "K\\n")`,
      stdin: ""
    },
    {
      id: "r_bar_chart",
      order: 2,
      title: "Bar Chart",
      presetName: "2. Bar Chart",
      category: "Base R",
      packages: ["graphics"],
      sampleData: 'langs <- c("R", "Python", "Go", "Julia", "Scala"); users <- c(68, 92, 81, 34, 45)',
      explanation: "Draws a vertical categorical barplot() with distinct colors, dotted horizontal grid lines, headroom ylim scaling, and direct numeric value labels positioned at bar centers returned by barplot().",
      learningOutcome: "Build publication-ready categorical bar charts, compute bar midpoints, and annotate exact metrics above each bar.",
      code: `# 2. Bar Chart: Customized Data Science Language Adoption
langs <- c("R", "Python", "Go", "Julia", "Scala")
users <- c(68, 92, 81, 34, 45)
cols <- c("#7C3AED", "#2563EB", "#059669", "#D97706", "#DB2777")

par(mar = c(4.5, 4.5, 3.5, 1.5))
bp <- barplot(
  users,
  names.arg = langs,
  col = cols,
  border = NA,
  ylim = c(0, 110),
  main = "Data Science Language Adoption (%)",
  xlab = "Language",
  ylab = "Adoption Score (%)",
  las = 1
)
grid(nx = NA, ny = NULL, col = "#CBD5E1", lty = "dotted")
text(bp, users + 4.5, labels = paste0(users, "%"), font = 2, cex = 0.95, col = "#0F172A")
legend("topright", legend = langs, fill = cols, bty = "n", cex = 0.85)
cat("Rendered bar chart for", length(langs), "languages; peak:", langs[which.max(users)], max(users), "%\\n")`,
      stdin: ""
    },
    {
      id: "r_histogram",
      order: 3,
      title: "Histogram",
      presetName: "3. Histogram",
      category: "Distribution",
      packages: ["graphics", "stats"],
      sampleData: "set.seed(42); scores <- c(rnorm(140, mean = 72, sd = 8), rnorm(60, mean = 88, sd = 5))",
      explanation: "Uses hist() on a bimodal score dataset (200 observations) with 16 bins, vertical mean and median reference lines via abline(), and a clear legend.",
      learningOutcome: "Visualize frequency distributions, choose bin resolution with breaks, and compare mean vs median skewness on a histogram.",
      code: `# 3. Histogram: Bimodal Exam Score Distribution
set.seed(42)
scores <- c(rnorm(140, mean = 72, sd = 8), rnorm(60, mean = 88, sd = 5))

par(mar = c(4.5, 4.5, 3.5, 1.5))
hist(
  scores,
  breaks = 16,
  col = adjustcolor("#38BDF8", alpha.f = 0.72),
  border = "#0284C7",
  main = "Exam Score Frequency Histogram (n = 200)",
  xlab = "Exam Score",
  ylab = "Student Frequency",
  las = 1
)
grid(nx = NA, ny = NULL, col = "#CBD5E1", lty = "dotted")
abline(v = mean(scores), col = "#DC2626", lwd = 2.5, lty = 2)
abline(v = median(scores), col = "#059669", lwd = 2.5, lty = 3)
legend(
  "topleft",
  legend = c(
    "Score Bins",
    paste0("Mean (", round(mean(scores), 1), ")"),
    paste0("Median (", round(median(scores), 1), ")")
  ),
  fill = c(adjustcolor("#38BDF8", 0.72), NA, NA),
  border = c("#0284C7", NA, NA),
  lty = c(NA, 2, 3), lwd = c(NA, 2.5, 2.5),
  col = c(NA, "#DC2626", "#059669"),
  bty = "n", cex = 0.85
)
cat("Mean:", round(mean(scores), 2), "| Median:", round(median(scores), 2), "| SD:", round(sd(scores), 2), "\\n")`,
      stdin: ""
    },
    {
      id: "r_scatter_plot",
      order: 4,
      title: "Scatter Plot",
      presetName: "4. Scatter Plot",
      category: "Base R",
      packages: ["graphics", "stats", "datasets"],
      sampleData: "Built-in mtcars dataset (32 cars): x = mtcars$wt (1000 lbs), y = mtcars$mpg, group = factor(mtcars$cyl)",
      explanation: "Maps cylinder count (4, 6, 8) to distinct colors and point symbols (pch), overlays an ordinary least-squares trend line via abline(lm(mpg ~ wt)), and adds a boxed legend.",
      learningOutcome: "Explore numeric correlations, encode categorical subgroups with color/shape, and fit linear regression trend lines.",
      code: `# 4. Scatter Plot: Car Weight vs Fuel Efficiency with Linear Regression
data(mtcars)
cyl_factor <- factor(mtcars$cyl)
cols <- c("#2563EB", "#10B981", "#EF4444")[cyl_factor]
pchs <- c(16, 17, 15)[cyl_factor]

par(mar = c(4.5, 4.5, 3.5, 1.5))
plot(
  mtcars$wt, mtcars$mpg,
  col = cols,
  pch = pchs,
  cex = 1.45,
  main = "Car Weight vs Fuel Efficiency (mtcars)",
  xlab = "Weight (1000 lbs)",
  ylab = "Miles Per Gallon (MPG)",
  las = 1
)
grid(col = "#E2E8F0", lty = "dotted")
fit <- lm(mpg ~ wt, data = mtcars)
abline(fit, col = "#0F172A", lwd = 2.5, lty = 2)
legend(
  "topright",
  legend = c("4 Cylinders", "6 Cylinders", "8 Cylinders", "Linear Trend"),
  col = c("#2563EB", "#10B981", "#EF4444", "#0F172A"),
  pch = c(16, 17, 15, NA), lty = c(NA, NA, NA, 2), lwd = c(NA, NA, NA, 2.5),
  bty = "o", bg = "#F8FAFC", cex = 0.85
)
cat("Pearson correlation r =", round(cor(mtcars$wt, mtcars$mpg), 3), "| R-squared =", round(summary(fit)$r.squared, 3), "\\n")`,
      stdin: ""
    },
    {
      id: "r_pie_chart",
      order: 5,
      title: "Pie Chart",
      presetName: "5. Pie Chart",
      category: "Base R",
      packages: ["graphics"],
      sampleData: 'slices <- c(38, 27, 20, 15); labels <- c("ML Models", "ETL Pipelines", "Visualization", "Reporting")',
      explanation: "Computes relative slice shares programmatically (round(100 * slices / sum(slices), 1)), renders a crisp pie() with white slice borders, percentage labels, and a color-coded legend.",
      learningOutcome: "Calculate proportional percentages in R, format dynamic labels with paste0(), and pair pie slices with legends.",
      code: `# 5. Pie Chart: Analytics Engineering Time Allocation
slices <- c(38, 27, 20, 15)
labels <- c("ML Models", "ETL Pipelines", "Visualization", "Reporting")
pct <- round(100 * slices / sum(slices), 1)
pal <- c("#2563EB", "#10B981", "#F59E0B", "#8B5CF6")

par(mar = c(2, 2, 3.5, 2))
pie(
  slices,
  labels = paste0(labels, "\\n(", pct, "%)"),
  col = pal,
  border = "white",
  radius = 0.82,
  main = "Data Science Team Time Allocation"
)
legend("bottomleft", legend = paste0(labels, ": ", pct, "%"), fill = pal, bty = "n", cex = 0.82)
cat("Total hours:", sum(slices), "| Top allocation:", labels[1], pct[1], "%\\n")`,
      stdin: ""
    },
    {
      id: "r_box_plot",
      order: 6,
      title: "Box Plot",
      presetName: "6. Box Plot",
      category: "Distribution",
      packages: ["graphics", "datasets"],
      sampleData: "Built-in mtcars dataset grouped by cylinder count (4, 6, 8 cylinders)",
      explanation: "Creates grouped box-and-whisker plots (boxplot(mpg ~ cyl)) showing median, interquartile range (IQR), whiskers, outliers, plus overlaid group mean diamonds using points().",
      learningOutcome: "Compare distributions, spread (IQR), medians, and outliers across multiple groups using R formula syntax (y ~ group).",
      code: `# 6. Box Plot: MPG Distribution by Engine Cylinders
data(mtcars)
cols <- c("#93C5FD", "#6EE7B7", "#FCA5A5")
borders <- c("#1D4ED8", "#047857", "#B91C1C")

par(mar = c(4.5, 4.5, 3.5, 1.5))
boxplot(
  mpg ~ cyl,
  data = mtcars,
  col = cols,
  border = borders,
  lwd = 1.8,
  pch = 19,
  main = "Fuel Efficiency Spread by Cylinders (mtcars)",
  xlab = "Number of Cylinders",
  ylab = "Miles Per Gallon (MPG)",
  las = 1
)
grid(nx = NA, ny = NULL, col = "#E2E8F0", lty = "dotted")
means <- tapply(mtcars$mpg, mtcars$cyl, mean)
points(seq_along(means), means, pch = 18, cex = 1.8, col = "#0F172A")
legend(
  "topright",
  legend = c("IQR Box (Q1–Q3)", "Median Line", "Group Mean"),
  fill = c("#93C5FD", NA, NA), border = c("#1D4ED8", NA, NA),
  lty = c(NA, 1, NA), lwd = c(NA, 3, NA), pch = c(NA, NA, 18),
  col = c(NA, "#0F172A", "#0F172A"), bty = "n", cex = 0.85
)
print(round(means, 2))`,
      stdin: ""
    },
    {
      id: "r_density_plot",
      order: 7,
      title: "Density Plot",
      presetName: "7. Density Plot",
      category: "Distribution",
      packages: ["stats", "graphics", "datasets"],
      sampleData: "Built-in iris dataset: Sepal.Length kernel density estimates across Setosa, Versicolor, Virginica",
      explanation: "Computes smooth kernel density curves with density() for three iris species, harmonizes shared x/y limits, fills each curve using translucent polygon() layers, and adds crisp outlines and a legend.",
      learningOutcome: "Estimate smooth probability density curves with density() and compare overlapping multi-group distributions cleanly.",
      code: `# 7. Density Plot: Multi-Species Kernel Density (iris Sepal.Length)
data(iris)
species <- levels(iris$Species)
pal <- c("#2563EB", "#059669", "#D97706")
dens_list <- lapply(species, function(sp) density(iris$Sepal.Length[iris$Species == sp]))

xr <- range(unlist(lapply(dens_list, function(d) d$x)))
yr <- c(0, max(unlist(lapply(dens_list, function(d) d$y))) * 1.12)

par(mar = c(4.5, 4.5, 3.5, 1.5))
plot(
  xr, yr, type = "n",
  main = "Kernel Density: Iris Sepal Length by Species",
  xlab = "Sepal Length (cm)", ylab = "Probability Density", las = 1
)
grid(col = "#E2E8F0", lty = "dotted")
for (i in seq_along(dens_list)) {
  d <- dens_list[[i]]
  polygon(c(d$x, rev(d$x)), c(d$y, rep(0, length(d$y))),
          col = adjustcolor(pal[i], alpha.f = 0.30), border = NA)
  lines(d, col = pal[i], lwd = 2.6)
}
legend("topright", legend = species, fill = adjustcolor(pal, 0.30),
       border = pal, col = pal, lwd = 2.6, bty = "n", cex = 0.88)
cat("Bandwidth (setosa):", round(dens_list[[1]]$bw, 3), "\\n")`,
      stdin: ""
    },
    {
      id: "r_heatmap",
      order: 8,
      title: "Heatmap",
      presetName: "8. Heatmap",
      category: "Correlation",
      packages: ["graphics", "stats", "datasets"],
      sampleData: "Correlation matrix of 6 numeric features from mtcars (mpg, cyl, disp, hp, drat, wt)",
      explanation: "Builds an annotated correlation matrix heatmap using image() with a blue-white-red diverging color ramp, custom axis labels, numeric correlation coefficients printed inside every tile, and color scale reference.",
      learningOutcome: "Compute feature correlation matrices with cor(), map numeric intensity to diverging color palettes, and annotate heatmap cells.",
      code: `# 8. Heatmap: Annotated Correlation Matrix Heatmap (mtcars)
data(mtcars)
corr_mat <- round(cor(mtcars[, c("mpg", "cyl", "disp", "hp", "drat", "wt")]), 2)
vars <- colnames(corr_mat)
n <- ncol(corr_mat)
pal <- colorRampPalette(c("#2563EB", "#F8FAFC", "#DC2626"))(64)

par(mar = c(5, 5, 4, 2))
image(
  1:n, 1:n, t(corr_mat[n:1, ]),
  col = pal, zlim = c(-1, 1),
  axes = FALSE, xlab = "", ylab = "",
  main = "mtcars Feature Correlation Heatmap"
)
axis(1, at = 1:n, labels = vars, las = 2, tick = FALSE)
axis(2, at = 1:n, labels = rev(vars), las = 1, tick = FALSE)
box(col = "#94A3B8")
for (r in 1:n) {
  for (c_idx in 1:n) {
    val <- corr_mat[n - r + 1, c_idx]
    txt_col <- if (abs(val) > 0.65) "#FFFFFF" else "#0F172A"
    text(c_idx, r, labels = sprintf("%.2f", val), col = txt_col, font = 2, cex = 0.85)
  }
}
cat("Strongest negative corr(mpg, wt):", corr_mat["mpg", "wt"], "\\n")`,
      stdin: ""
    },
    {
      id: "r_ggplot2_viz",
      order: 9,
      title: "ggplot2 Visualizations",
      presetName: "9. ggplot2 Visualizations",
      category: "ggplot2",
      packages: ["ggplot2"],
      sampleData: "Department benchmark scores (5 tracks) + mtcars weight vs MPG across cylinder facets",
      explanation: "Demonstrates Grammar of Graphics layered syntax in R: ggplot(data, aes(...)) + geom_col()/geom_point() + geom_smooth(method='lm') + facet_wrap() + labs() + theme_minimal()/theme_bw(). Runs natively or via PBrain's pure-R ggplot2 Cairo engine.",
      learningOutcome: "Construct multi-layered Grammar of Graphics plots with aesthetic mappings, smooth regression trends, themes, and faceting.",
      code: `# 9. ggplot2 Visualizations: Bar Chart + Faceted Regression Scatter (2 Figures)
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
  labs(title = "ggplot2: Faceted Weight vs MPG", x = "Weight (1000 lbs)", y = "MPG", color = "Cylinders") +
  theme_bw()
print(p2)
cat("Rendered 2 ggplot2 figures cleanly\\n")`,
      stdin: ""
    },
    {
      id: "r_multiplot_dashboard",
      order: 10,
      title: "Multi-Plot Dashboard",
      presetName: "10. Multi-Plot Dashboard",
      category: "Multivariate & 3D",
      packages: ["graphics", "datasets"],
      sampleData: "Combined mtcars, iris, and AirPassengers datasets in a 2x2 grid + standalone heatmap",
      explanation: "Arranges 4 distinct statistical graphics (boxplot, dotchart, jittered stripchart, and time-series line plot) inside a 2x2 par(mfrow=c(2,2)) dashboard, followed by a second standalone heatmap figure.",
      learningOutcome: "Design multi-panel figure grids with par(mfrow) and emit multiple figures in one R execution.",
      code: `# 10. Multi-Plot Dashboard (2 Figures: 2x2 Grid + Symmetric Heatmap)
par(mfrow = c(2, 2), mar = c(4, 4, 3, 1), bg = "#FFFFFF")
boxplot(mpg ~ cyl, data = mtcars, col = c("#93C5FD", "#6EE7B7", "#FCA5A5"),
        main = "MPG by Cylinders", xlab = "Cylinders", ylab = "MPG")
dotchart(head(mtcars$hp, 8), labels = head(rownames(mtcars), 8),
         col = "#7C3AED", pch = 19, main = "Top Cars Horsepower")
stripchart(Sepal.Length ~ Species, data = iris, vertical = TRUE, method = "jitter",
           pch = 16, col = c("#2563EB", "#059669", "#D97706"),
           main = "Iris Sepal Length")
plot(AirPassengers, col = "#0284C7", lwd = 2, main = "Airline Time Series")

par(mfrow = c(1, 1))
heatmap(cor(mtcars[, 1:6]), symm = TRUE, main = "mtcars Correlation Heatmap")
cat("Generated 2 figures (2x2 dashboard + heatmap)\\n")`,
      stdin: ""
    },
    {
      id: "r_contour_surface",
      order: 11,
      title: "Contour & 3D Surface",
      presetName: "11. Contour & 3D Surface",
      category: "Multivariate & 3D",
      packages: ["graphics"],
      sampleData: "36x36 grid evaluating f(x, y) = sin(r) / (r + 0.3) where r = sqrt(x^2 + y^2)",
      explanation: "Generates a 2D outer-product surface matrix z and visualizes it twice: once as a topographic filled.contour() map with color key, and once as a shaded 3D perspective mesh using persp().",
      learningOutcome: "Evaluate 3D mathematical surfaces with outer() and plot both filled contour maps and shaded 3D wireframes.",
      code: `# 11. Contour & 3D Surface Visualization (2 Figures)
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
cat("Rendered 2D filled contour + 3D surface mesh\\n")`,
      stdin: ""
    },
    {
      id: "r_lattice_cloud",
      order: 12,
      title: "Lattice 3D Cloud",
      presetName: "12. Lattice 3D Cloud",
      category: "Multivariate & 3D",
      packages: ["lattice", "datasets"],
      sampleData: "3D coordinates (wt, hp, mpg) conditioned by factor(cyl) in mtcars",
      explanation: "Uses Trellis graphics via lattice::cloud() to inspect three continuous variables simultaneously across conditioned cylinder panels.",
      learningOutcome: "Build conditioned multivariate 3D Trellis scatter plots using lattice::cloud() and formula conditioning (z ~ x * y | group).",
      code: `# 12. Lattice 3D Cloud Plot (Native lattice package)
library(lattice)
p <- cloud(
  mpg ~ wt * hp | factor(cyl),
  data = mtcars,
  pch = 19,
  col = "#7C3AED",
  main = "Lattice 3D Cloud: MPG ~ Weight * HP by Cylinders"
)
print(p)
cat("Lattice 3D plot rendered\\n")`,
      stdin: ""
    }
  ];

  // ============================================================================
  // Cross-Language Visual Presets Metadata (for Preset Guide Card)
  // ============================================================================
  const VISUAL_PRESET_GUIDES = {};
  R_GRAPH_EXAMPLES.forEach(ex => {
    VISUAL_PRESET_GUIDES[`r::${ex.presetName}`] = ex;
    VISUAL_PRESET_GUIDES[`r::${ex.title}`] = ex;
  });
  Object.assign(VISUAL_PRESET_GUIDES, {
    "python::Matplotlib Line & Trend": {
      title: "Matplotlib Line & Moving Average",
      category: "Matplotlib + NumPy",
      packages: ["numpy", "matplotlib"],
      sampleData: "Synthetic 12-week metric series with linear fit and 3-period moving average",
      explanation: "Runs Matplotlib with headless Agg backend, renders multiple styled curves, shaded spread, grid, and legend, and captures high-DPI PNG automatically.",
      learningOutcome: "Generate multi-series trend figures cleanly without X11 dependencies."
    },
    "python::Seaborn Multi-Plot": {
      title: "Seaborn & Matplotlib Subplots",
      category: "Seaborn + Pandas",
      packages: ["pandas", "seaborn", "matplotlib"],
      sampleData: "Department score distribution & study-hours vs output DataFrame",
      explanation: "Combines Seaborn box/regression charts with Pandas DataFrame table inspection.",
      learningOutcome: "Inspect both rendered Seaborn figures and structured DataFrames side-by-side."
    },
    "python::Plotly Interactive": {
      title: "Plotly Interactive Bar & Trend",
      category: "Plotly Interactive",
      packages: ["plotly"],
      sampleData: "Quarterly Revenue vs Engineering Velocity interactive series",
      explanation: "Captures Plotly figure JSON and renders interactive hover/zoom charts (with built-in pure SVG fallback when offline).",
      learningOutcome: "Build interactive Plotly charts directly inside PBrain."
    },
    "python::Pandas DataFrame": {
      title: "Pandas Summary & SQLite Table",
      category: "Pandas DataFrame",
      packages: ["pandas", "sqlite3"],
      sampleData: "In-memory SQLite student_scores table queried into Pandas DataFrame",
      explanation: "Executes SQL inside Python sqlite3, aggregates with Pandas groupby(), and streams structured DataFrame tables to the visual table panel.",
      learningOutcome: "Combine SQL queries and Pandas analytics with rich tabular rendering."
    },
    "javascript::SVG Bar Chart (JS)": {
      title: "JavaScript PBrainViz Bar Chart",
      category: "Browser Worker SVG",
      packages: ["PBrainViz"],
      sampleData: "Computed array metrics rendered cleanly to scalable SVG inside the Web Worker",
      explanation: "Runs real JS algorithms in the Browser Web Worker and invokes PBrainViz.barChart() + PBrainViz.table().",
      learningOutcome: "Visualize live JavaScript algorithm outputs cleanly with zero external network calls."
    },
    "html::SVG Analytics Chart": {
      title: "HTML5 & Inline SVG Analytics",
      category: "Live Browser Preview",
      packages: ["HTML5", "SVG", "CSS3"],
      sampleData: "Responsive KPI dashboard with gradient SVG sparkline & CSS bar gauges",
      explanation: "Renders interactive HTML5, CSS3, and inline SVG inside a sandboxed live iframe preview.",
      learningOutcome: "Build responsive web graphics and charts natively with SVG & CSS."
    }
  });

  // ============================================================================
  // Plotly CDN Loader + Android-Ported Pure SVG Fallback Renderer
  // ============================================================================
  function ensurePlotlyLoaded() {
    if (typeof window !== "undefined" && typeof window.Plotly !== "undefined") {
      return Promise.resolve(window.Plotly);
    }
    if (plotlyPromise) return plotlyPromise;
    plotlyPromise = new Promise((resolve) => {
      if (typeof document === "undefined") { resolve(null); return; }
      const s = document.createElement("script");
      s.src = "https://cdn.plot.ly/plotly-2.35.2.min.js";
      s.integrity = "sha384-cCVCZkAjYNxaYKbM8lsArLznDF/SvMFr1jcZrvOpSTCa0W40ZAdLzHCEulnUa5i7";
      s.crossOrigin = "anonymous";
      s.async = true;
      const done = () => resolve(typeof window.Plotly !== "undefined" ? window.Plotly : null);
      s.onload = done;
      s.onerror = () => resolve(null);
      setTimeout(done, 2600);
      document.head.appendChild(s);
    });
    return plotlyPromise;
  }

  function detectPlotKind(titleOrText, fallback = "default") {
    const s = String(titleOrText || "").toLowerCase();
    if (!s) return fallback;
    if (/\b(persp|3d|surface|wireframe|volcano)\b/.test(s)) return "surface3d";
    if (/\bcontour|filled\.contour|levelplot\b/.test(s)) return "contour";
    if (/\bheat\s*map|geom_tile|correlation\s*matrix|image\s*\(/.test(s)) return "heatmap";
    if (/\bpie\b|donut|coord_polar/.test(s)) return "pie";
    if (/\bbox\s*plot|whisker|geom_boxplot/.test(s)) return "box";
    if (/\bggplot|geom_/.test(s)) return "ggplot";
    if (/\bdensity|violin|geom_density|kde\b/.test(s)) return "density";
    if (/\bhist(?:ogram)?|geom_histogram/.test(s)) return "hist";
    if (/\bbar\s*(?:chart|plot|graph)?|geom_bar|geom_col/.test(s)) return "bar";
    if (/\bscatter|geom_point/.test(s)) return "scatter";
    if (/\bline\s*(?:chart|plot|graph)?|time\s*series|geom_line|sine|cosine|curve/.test(s)) return "line";
    return fallback;
  }

  function detectPlotlyKind(figOrTitle) {
    if (figOrTitle && typeof figOrTitle === "object") {
      const traces = Array.isArray(figOrTitle.data) ? figOrTitle.data : [];
      const firstType = traces.length ? String(traces[0].type || "").toLowerCase() : "";
      if (firstType === "pie") return "pie";
      if (firstType === "heatmap") return "heatmap";
      if (firstType === "contour") return "contour";
      if (firstType === "surface" || firstType === "scatter3d" || firstType === "mesh3d") return "surface3d";
      if (firstType === "box" || firstType === "violin") return "box";
      if (firstType === "histogram") return "hist";
      if (firstType === "bar") return "bar";
      const titleTxt = figOrTitle.layout && figOrTitle.layout.title
        ? String(figOrTitle.layout.title.text || figOrTitle.layout.title)
        : "";
      return detectPlotKind(titleTxt, firstType === "scatter" ? "scatter" : "default");
    }
    return detectPlotKind(figOrTitle, "default");
  }

  function getPlotlyTargetHeight(kind, width) {
    const narrow = width <= 480;
    if (narrow) {
      if (kind === "pie") return 400;
      if (kind === "heatmap" || kind === "contour" || kind === "surface3d") return 380;
      if (kind === "box" || kind === "ggplot") return 350;
      return 340;
    }
    if (kind === "pie") return 350;
    if (kind === "heatmap" || kind === "contour" || kind === "surface3d") return 360;
    return 330;
  }

  function wrapSvgTitle(text, maxChars) {
    const clean = String(text || "").replace(/\s+/g, " ").trim();
    if (!clean) return [""];
    if (clean.length <= maxChars) return [clean];
    const words = clean.split(" ");
    const lines = [];
    let current = "";
    for (const word of words) {
      const next = current ? `${current} ${word}` : word;
      if (next.length <= maxChars) {
        current = next;
      } else {
        if (current) lines.push(current);
        current = word.length > maxChars ? word.slice(0, maxChars - 1) + "…" : word;
        if (lines.length === 1) break;
      }
    }
    if (current && lines.length < 2) lines.push(current);
    return lines.length ? lines : [clean.slice(0, maxChars)];
  }

  function formatCompactNum(val) {
    if (!isFinite(val)) return "";
    const abs = Math.abs(val);
    if (abs >= 1e5 || (abs > 0 && abs < 0.001)) return val.toExponential(1);
    return Number(val.toFixed(abs < 10 ? 1 : 0)).toString();
  }

  function renderPlotlyFallbackSvg(container, fig, opts = {}) {
    container.innerHTML = "";
    const layout = fig && fig.layout ? fig.layout : {};
    const traces = Array.isArray(fig && fig.data) ? fig.data : [];
    const kind = detectPlotlyKind(fig);
    const measuredW = (opts && typeof opts.width === "number" && opts.width > 0)
      ? opts.width
      : (container && container.clientWidth > 0 ? container.clientWidth : 560);
    const W = Math.max(300, Math.min(1200, Math.round(measuredW)));
    const isNarrow = W <= 480;
    const isCompact = W <= 360;

    const titleTxt = (layout.title && (layout.title.text || layout.title))
      ? String(layout.title.text || layout.title).replace(/<[^>]+>/g, "")
      : "Interactive Chart";
    const titleFontSize = isCompact ? 12.5 : (isNarrow ? 13 : 14);
    const maxTitleChars = Math.max(22, Math.floor((W - 24) / (titleFontSize * 0.56)));
    const titleLines = wrapSvgTitle(titleTxt, maxTitleChars);

    const tickFontSize = isCompact ? 10.5 : (isNarrow ? 11 : 11);
    const labelFontSize = isCompact ? 10.5 : (isNarrow ? 11 : 11.5);
    const xAxisTitle = (layout.xaxis && layout.xaxis.title)
      ? String(layout.xaxis.title.text || layout.xaxis.title).replace(/<[^>]+>/g, "").trim()
      : "";
    const yAxisTitle = (layout.yaxis && layout.yaxis.title)
      ? String(layout.yaxis.title.text || layout.yaxis.title).replace(/<[^>]+>/g, "").trim()
      : "";

    const palette = ["#2563eb", "#7c3aed", "#059669", "#d97706", "#db2777", "#0891b2"];
    const firstType = traces.length ? String(traces[0].type || "scatter").toLowerCase() : "";

    const ns = "http://www.w3.org/2000/svg";
    const mk = (tag, attrs = {}) => {
      const el = document.createElementNS(ns, tag);
      Object.entries(attrs).forEach(([k, v]) => el.setAttribute(k, String(v)));
      return el;
    };

    const titleLineH = titleFontSize + 4;
    const padT = 14 + titleLines.length * titleLineH + 10;
    const hasMultiLegend = firstType !== "pie" && firstType !== "heatmap" && firstType !== "contour" && firstType !== "surface"
      && traces.length > 1 && traces.some(tr => tr && tr.name);
    const legendCols = isCompact ? 1 : (isNarrow ? 2 : Math.min(4, traces.length));
    const legendRows = hasMultiLegend ? Math.ceil(traces.length / Math.max(1, legendCols)) : 0;
    const legendH = hasMultiLegend ? (legendRows * 18 + 8) : 0;

    let H = (opts && typeof opts.height === "number" && opts.height > 0)
      ? Math.max(320, Math.round(opts.height))
      : getPlotlyTargetHeight(kind, W);

    const appendTitle = (svgEl) => {
      titleLines.forEach((line, li) => {
        const tEl = mk("text", {
          x: W / 2,
          y: 16 + (li + 0.8) * titleLineH,
          "text-anchor": "middle",
          "font-size": titleFontSize,
          "font-weight": "bold",
          fill: (layout.font && layout.font.color) || "#0f172a"
        });
        tEl.textContent = line;
        svgEl.appendChild(tEl);
      });
    };

    const makeSvg = (heightVal) => {
      const s = mk("svg", {
        viewBox: `0 0 ${W} ${heightVal}`,
        width: "100%",
        preserveAspectRatio: "xMidYMid meet",
        role: "img",
        "aria-label": titleTxt
      });
      s.style.background = layout.paper_bgcolor || "#ffffff";
      s.style.borderRadius = "8px";
      s.style.display = "block";
      s.style.width = "100%";
      s.style.height = "auto";
      appendTitle(s);
      return s;
    };

    // PIE fallback: stack legend cleanly below circle on narrow mobile screens so nothing clips
    if (firstType === "pie") {
      const vals = (traces[0].values || []).map(Number);
      const lbls = traces[0].labels || vals.map((_, i) => `Item ${i + 1}`);
      const cols = (traces[0].marker && Array.isArray(traces[0].marker.colors)) ? traces[0].marker.colors : palette;
      const sum = vals.reduce((a, b) => a + (isNaN(b) ? 0 : Math.max(0, b)), 0) || 1;
      const validItems = vals.map((v, i) => ({ v, i, lbl: String(lbls[i] ?? `Item ${i + 1}`).replace(/\s+/g, " ").trim() }))
        .filter(item => isFinite(item.v) && item.v > 0);

      const stackLegendBelow = W < 480;
      if (stackLegendBelow) {
        const lCols = validItems.length > 3 && W >= 310 ? 2 : 1;
        const lRows = Math.ceil(validItems.length / lCols);
        const legBlockH = lRows * 22 + 16;
        const pieAreaH = Math.max(200, Math.min(260, W * 0.68));
        H = Math.max(320, Math.round(padT + pieAreaH + legBlockH));
        const svg = makeSvg(H);
        const cx = W / 2;
        const cy = padT + pieAreaH / 2;
        const r = Math.max(58, Math.min(W * 0.34, pieAreaH * 0.43));
        let ang = -Math.PI / 2;
        validItems.forEach(({ v, i, lbl }) => {
          const da = (v / sum) * Math.PI * 2;
          const fill = cols[i % cols.length];
          const pathD = da >= Math.PI * 2 - 1e-4
            ? `M${cx},${cy - r} A${r},${r} 0 1,1 ${cx - 0.01},${cy - r} Z`
            : `M${cx},${cy} L${cx + r * Math.cos(ang)},${cy + r * Math.sin(ang)} A${r},${r} 0 ${da > Math.PI ? 1 : 0},1 ${cx + r * Math.cos(ang + da)},${cy + r * Math.sin(ang + da)} Z`;
          const p = mk("path", { d: pathD, fill, stroke: "#ffffff", "stroke-width": 1.6 });
          const tit = mk("title"); tit.textContent = `${lbl}: ${v} (${((v / sum) * 100).toFixed(1)}%)`;
          p.appendChild(tit);
          svg.appendChild(p);
          if (da > 0.38) {
            const mid = ang + da / 2;
            const lx = cx + r * 0.62 * Math.cos(mid);
            const ly = cy + r * 0.62 * Math.sin(mid) + 4;
            const pctTxt = mk("text", { x: lx, y: ly, "text-anchor": "middle", "font-size": 10.5, "font-weight": "bold", fill: "#ffffff" });
            pctTxt.textContent = `${((v / sum) * 100).toFixed(0)}%`;
            svg.appendChild(pctTxt);
          }
          ang += da;
        });

        const colW = (W - 24) / lCols;
        const maxLegChars = Math.max(10, Math.floor((colW - 22) / (labelFontSize * 0.57)));
        const legTop = padT + pieAreaH + 8;
        validItems.forEach(({ v, i, lbl }, idx) => {
          const col = idx % lCols;
          const row = Math.floor(idx / lCols);
          const lx = 14 + col * colW;
          const ly = legTop + row * 22 + 12;
          svg.appendChild(mk("rect", { x: lx, y: ly - 9, width: 11, height: 11, rx: 3, fill: cols[i % cols.length] }));
          const lt = mk("text", { x: lx + 16, y: ly, "font-size": labelFontSize, fill: "#1e293b" });
          const pct = `${((v / sum) * 100).toFixed(0)}%`;
          const trimLbl = lbl.length > maxLegChars - pct.length - 3 ? lbl.slice(0, Math.max(4, maxLegChars - pct.length - 4)) + "…" : lbl;
          lt.textContent = `${trimLbl} (${pct})`;
          svg.appendChild(lt);
        });
        container.appendChild(svg);
        return;
      }

      H = Math.max(320, H);
      const svg = makeSvg(H);
      const legW = Math.min(220, Math.max(150, W * 0.34));
      const availPieW = Math.max(160, W - legW - 24);
      const availPieH = Math.max(160, H - padT - 20);
      const r = Math.min(availPieW, availPieH) * 0.41;
      const cx = 16 + availPieW / 2;
      const cy = padT + availPieH / 2;
      let ang = -Math.PI / 2;
      validItems.forEach(({ v, i, lbl }, idx) => {
        const da = (v / sum) * Math.PI * 2;
        const fill = cols[i % cols.length];
        const pathD = da >= Math.PI * 2 - 1e-4
          ? `M${cx},${cy - r} A${r},${r} 0 1,1 ${cx - 0.01},${cy - r} Z`
          : `M${cx},${cy} L${cx + r * Math.cos(ang)},${cy + r * Math.sin(ang)} A${r},${r} 0 ${da > Math.PI ? 1 : 0},1 ${cx + r * Math.cos(ang + da)},${cy + r * Math.sin(ang + da)} Z`;
        const p = mk("path", { d: pathD, fill, stroke: "#ffffff", "stroke-width": 1.6 });
        const tit = mk("title"); tit.textContent = `${lbl}: ${v} (${((v / sum) * 100).toFixed(1)}%)`;
        p.appendChild(tit);
        svg.appendChild(p);
        const legX = W - legW + 6;
        const ly = padT + 20 + idx * 21;
        if (ly < H - 10) {
          svg.appendChild(mk("rect", { x: legX, y: ly - 9, width: 11, height: 11, rx: 3, fill }));
          const lt = mk("text", { x: legX + 16, y: ly, "font-size": labelFontSize, fill: "#1e293b" });
          const maxLbl = Math.max(10, Math.floor((legW - 36) / 6.2));
          const shortLbl = lbl.length > maxLbl ? lbl.slice(0, maxLbl - 1) + "…" : lbl;
          lt.textContent = `${shortLbl} (${((v / sum) * 100).toFixed(0)}%)`;
          svg.appendChild(lt);
        }
        ang += da;
      });
      container.appendChild(svg);
      return;
    }

    // HEATMAP / CONTOUR / 2D SURFACE fallback
    if ((firstType === "heatmap" || firstType === "contour" || firstType === "surface") && Array.isArray(traces[0].z) && traces[0].z.length) {
      const z = traces[0].z;
      const nr = z.length, nc = Math.max(...z.map(r => (Array.isArray(r) ? r.length : 0)));
      const flat = z.flat().map(Number).filter(isFinite);
      const zMin = typeof traces[0].zmin === "number" ? traces[0].zmin : (flat.length ? Math.min(...flat) : 0);
      const zMax = typeof traces[0].zmax === "number" ? traces[0].zmax : (flat.length ? Math.max(...flat) : 1);
      const span = zMax === zMin ? 1 : (zMax - zMin);
      const xLbls = (layout.xaxis && layout.xaxis.ticktext) || traces[0].x || [];
      const yLbls = (layout.yaxis && layout.yaxis.ticktext) || traces[0].y || [];
      const maxYLen = Math.min(10, yLbls.reduce((m, v) => Math.max(m, String(v).length), 2));
      const padL = Math.max(isCompact ? 40 : 48, Math.min(82, maxYLen * 6.8 + 14 + (yAxisTitle ? 14 : 0)));
      const padR = isCompact ? 12 : 20;
      const colorBarH = 34;
      const padB = 34 + (xAxisTitle ? 16 : 0) + colorBarH;
      const svg = makeSvg(H);
      const pw = Math.max(80, W - padL - padR);
      const ph = Math.max(120, H - padT - padB);
      const cw = pw / Math.max(1, nc), ch = ph / Math.max(1, nr);
      const colorFor = (val) => {
        const t = Math.max(0, Math.min(1, (val - zMin) / span));
        const r = t < 0.5 ? Math.round(37 + (248 - 37) * (t * 2)) : Math.round(248 + (220 - 248) * ((t - 0.5) * 2));
        const g = t < 0.5 ? Math.round(99 + (250 - 99) * (t * 2)) : Math.round(250 + (38 - 250) * ((t - 0.5) * 2));
        const b = t < 0.5 ? Math.round(235 + (252 - 235) * (t * 2)) : Math.round(252 + (38 - 252) * ((t - 0.5) * 2));
        return `rgb(${r},${g},${b})`;
      };
      for (let ri = 0; ri < nr; ri++) {
        for (let ci = 0; ci < nc; ci++) {
          const val = Number(z[ri] && z[ri][ci]);
          const rx = padL + ci * cw, ry = padT + (nr - 1 - ri) * ch;
          const cell = mk("rect", { x: rx, y: ry, width: cw, height: ch, fill: isFinite(val) ? colorFor(val) : "#f1f5f9", stroke: firstType === "heatmap" ? "#ffffff" : "none", "stroke-width": firstType === "heatmap" ? 0.8 : 0 });
          const tit = mk("title"); tit.textContent = `(${ri + 1}, ${ci + 1}): ${isFinite(val) ? val.toFixed(2) : "NA"}`;
          cell.appendChild(tit);
          svg.appendChild(cell);
        }
      }
      const xStep = Math.max(1, Math.ceil(nc / Math.max(2, Math.floor(pw / 44))));
      for (let ci = 0; ci < Math.min(nc, xLbls.length); ci += xStep) {
        const xl = mk("text", { x: padL + ci * cw + cw / 2, y: padT + ph + 16, "text-anchor": "middle", "font-size": tickFontSize, fill: "#334155" });
        xl.textContent = String(xLbls[ci]).slice(0, isCompact ? 6 : 8);
        svg.appendChild(xl);
      }
      const yStep = Math.max(1, Math.ceil(nr / Math.max(2, Math.floor(ph / 22))));
      for (let ri = 0; ri < Math.min(nr, yLbls.length); ri += yStep) {
        const yl = mk("text", { x: padL - 6, y: padT + (nr - 1 - ri) * ch + ch / 2 + 4, "text-anchor": "end", "font-size": tickFontSize, fill: "#334155" });
        yl.textContent = String(yLbls[ri]).slice(0, isCompact ? 6 : 9);
        svg.appendChild(yl);
      }
      if (xAxisTitle) {
        const xt = mk("text", { x: padL + pw / 2, y: padT + ph + 33, "text-anchor": "middle", "font-size": labelFontSize, "font-weight": "600", fill: "#334155" });
        xt.textContent = xAxisTitle.slice(0, 32);
        svg.appendChild(xt);
      }
      if (yAxisTitle) {
        const yt = mk("text", { x: 13, y: padT + ph / 2, "text-anchor": "middle", "font-size": labelFontSize, "font-weight": "600", fill: "#334155", transform: `rotate(-90 13 ${padT + ph / 2})` });
        yt.textContent = yAxisTitle.slice(0, 28);
        svg.appendChild(yt);
      }
      // Color scale bar
      const barY = H - 22;
      const barW = Math.min(200, pw);
      const barX = padL + (pw - barW) / 2;
      const gradId = `pb-hm-grad-${Math.random().toString(36).slice(2, 8)}`;
      const defs = mk("defs");
      const grad = mk("linearGradient", { id: gradId, x1: "0%", y1: "0%", x2: "100%", y2: "0%" });
      grad.appendChild(mk("stop", { offset: "0%", "stop-color": "rgb(37,99,235)" }));
      grad.appendChild(mk("stop", { offset: "50%", "stop-color": "rgb(248,250,252)" }));
      grad.appendChild(mk("stop", { offset: "100%", "stop-color": "rgb(220,38,38)" }));
      defs.appendChild(grad);
      svg.appendChild(defs);
      svg.appendChild(mk("rect", { x: barX, y: barY, width: barW, height: 10, rx: 4, fill: `url(#${gradId})`, stroke: "#cbd5e1", "stroke-width": 0.6 }));
      const minLbl = mk("text", { x: barX - 6, y: barY + 9, "text-anchor": "end", "font-size": 10, fill: "#475569" });
      minLbl.textContent = formatCompactNum(zMin);
      svg.appendChild(minLbl);
      const maxLbl = mk("text", { x: barX + barW + 6, y: barY + 9, "text-anchor": "start", "font-size": 10, fill: "#475569" });
      maxLbl.textContent = formatCompactNum(zMax);
      svg.appendChild(maxLbl);

      container.appendChild(svg);
      return;
    }

    // BOXPLOT fallback (supports precomputed q1/median/q3/lowerfence/upperfence)
    if (firstType === "box") {
      const boxTraces = traces.filter(tr => tr.type === "box");
      const allVals = [];
      boxTraces.forEach(tr => ["lowerfence", "q1", "median", "q3", "upperfence", "y"].forEach(k => {
        (Array.isArray(tr[k]) ? tr[k] : []).forEach(v => { const n = Number(v); if (isFinite(n)) allVals.push(n); });
      }));
      const minY = allVals.length ? Math.min(...allVals) : 0;
      let maxY = allVals.length ? Math.max(...allVals) : 1;
      if (maxY === minY) maxY = minY + 1;
      const padV = (maxY - minY) * 0.08;
      const lo = minY - padV, hi = maxY + padV;
      const yTickSample = [0, 0.5, 1].map(f => formatCompactNum(lo + f * (hi - lo)));
      const maxYChars = yTickSample.reduce((m, s) => Math.max(m, s.length), 2);
      const padL = Math.max(isCompact ? 42 : 48, Math.min(72, maxYChars * 7 + 16 + (yAxisTitle ? 14 : 0)));
      const padR = isCompact ? 12 : 20;
      const padB = 40 + (xAxisTitle ? 16 : 0) + legendH;
      const pw = Math.max(80, W - padL - padR), ph = Math.max(120, H - padT - padB);
      const svg = makeSvg(H);
      const yPos = v => padT + ph - ((v - lo) / (hi - lo)) * ph;
      for (let g = 0; g <= 4; g++) {
        const val = lo + (g / 4) * (hi - lo), gy = yPos(val);
        svg.appendChild(mk("line", { x1: padL, y1: gy, x2: padL + pw, y2: gy, stroke: "#e2e8f0" }));
        const yl = mk("text", { x: padL - 7, y: gy + 4, "text-anchor": "end", "font-size": tickFontSize, fill: "#475569" });
        yl.textContent = formatCompactNum(val);
        svg.appendChild(yl);
      }
      const step = pw / Math.max(1, boxTraces.length);
      const xEvery = Math.max(1, Math.ceil(boxTraces.length / Math.max(2, Math.floor(pw / 54))));
      boxTraces.forEach((tr, bi) => {
        const cx = padL + bi * step + step / 2;
        const bw = Math.min(48, Math.max(10, step * 0.56));
        const lf = Number((tr.lowerfence || [])[0]), q1 = Number((tr.q1 || [])[0]), med = Number((tr.median || [])[0]), q3 = Number((tr.q3 || [])[0]), uf = Number((tr.upperfence || [])[0]);
        if (![lf, q1, med, q3, uf].every(isFinite)) return;
        const stroke = (tr.line && tr.line.color) || palette[bi % palette.length];
        const fill = tr.fillcolor || stroke;
        svg.appendChild(mk("line", { x1: cx, y1: yPos(lf), x2: cx, y2: yPos(uf), stroke, "stroke-width": 1.8 }));
        svg.appendChild(mk("line", { x1: cx - bw * 0.35, y1: yPos(lf), x2: cx + bw * 0.35, y2: yPos(lf), stroke, "stroke-width": 1.8 }));
        svg.appendChild(mk("line", { x1: cx - bw * 0.35, y1: yPos(uf), x2: cx + bw * 0.35, y2: yPos(uf), stroke, "stroke-width": 1.8 }));
        const rect = mk("rect", { x: cx - bw / 2, y: yPos(q3), width: bw, height: Math.max(2, yPos(q1) - yPos(q3)), fill, "fill-opacity": 0.78, stroke, "stroke-width": 1.6, rx: 3 });
        const tit = mk("title"); tit.textContent = `${tr.name || bi + 1}: min=${lf.toFixed(1)}, Q1=${q1.toFixed(1)}, med=${med.toFixed(1)}, Q3=${q3.toFixed(1)}, max=${uf.toFixed(1)}`;
        rect.appendChild(tit);
        svg.appendChild(rect);
        svg.appendChild(mk("line", { x1: cx - bw / 2, y1: yPos(med), x2: cx + bw / 2, y2: yPos(med), stroke: "#0f172a", "stroke-width": 2.4 }));
        if (bi % xEvery === 0) {
          const xl = mk("text", { x: cx, y: padT + ph + 18, "text-anchor": "middle", "font-size": labelFontSize, fill: "#334155" });
          xl.textContent = String(tr.name || `G${bi + 1}`).slice(0, isCompact ? 8 : 12);
          svg.appendChild(xl);
        }
      });
      if (yAxisTitle) {
        const yt = mk("text", { x: 13, y: padT + ph / 2, "text-anchor": "middle", "font-size": labelFontSize, "font-weight": "600", fill: "#334155", transform: `rotate(-90 13 ${padT + ph / 2})` });
        yt.textContent = yAxisTitle.slice(0, 28);
        svg.appendChild(yt);
      }
      if (xAxisTitle) {
        const xt = mk("text", { x: padL + pw / 2, y: padT + ph + 34, "text-anchor": "middle", "font-size": labelFontSize, "font-weight": "600", fill: "#334155" });
        xt.textContent = xAxisTitle.slice(0, 32);
        svg.appendChild(xt);
      }
      container.appendChild(svg);
      return;
    }

    // Standard XY / BAR / LINE / SCATTER / HISTOGRAM / DENSITY fallback
    const allY = [];
    let xLabels = [];
    traces.forEach(tr => {
      (tr.y || []).forEach(v => { const n = Number(v); if (isFinite(n)) allY.push(n); });
      if (!xLabels.length && Array.isArray(tr.x)) xLabels = tr.x;
    });
    const minY = (layout.yaxis && Array.isArray(layout.yaxis.range)) ? Number(layout.yaxis.range[0]) : (allY.length ? Math.min(0, ...allY) : 0);
    let maxY = (layout.yaxis && Array.isArray(layout.yaxis.range)) ? Number(layout.yaxis.range[1]) : (allY.length ? Math.max(...allY) : 1);
    if (maxY === minY) maxY = minY + 1;

    const yTickSample = [0, 0.25, 0.5, 0.75, 1].map(f => formatCompactNum(minY + f * (maxY - minY)));
    const maxYChars = yTickSample.reduce((m, s) => Math.max(m, s.length), 2);
    const padL = Math.max(isCompact ? 40 : 46, Math.min(74, maxYChars * 6.8 + 14 + (yAxisTitle ? 14 : 0)));
    const padR = isCompact ? 12 : 20;
    const padB = 34 + (xAxisTitle ? 16 : 0) + legendH;
    const pw = Math.max(80, W - padL - padR), ph = Math.max(120, H - padT - padB);
    const svg = makeSvg(H);

    for (let g = 0; g <= 4; g++) {
      const gy = padT + ph - (g / 4) * ph;
      svg.appendChild(mk("line", { x1: padL, y1: gy, x2: padL + pw, y2: gy, stroke: "#e2e8f0" }));
      const yLbl = mk("text", { x: padL - 7, y: gy + 4, "text-anchor": "end", "font-size": tickFontSize, fill: "#475569" });
      yLbl.textContent = formatCompactNum(minY + (g / 4) * (maxY - minY));
      svg.appendChild(yLbl);
    }

    const barCount = Math.max(1, traces.filter(x => x.type === "bar").length);
    traces.forEach((tr, tIdx) => {
      const ys = tr.y || [];
      const xs = tr.x || ys.map((_, i) => i);
      const col = (tr.line && tr.line.color) || (tr.marker && typeof tr.marker.color === "string" ? tr.marker.color : "") || palette[tIdx % palette.length];
      if (tr.type === "bar") {
        const barColors = (tr.marker && Array.isArray(tr.marker.color)) ? tr.marker.color : null;
        const step = pw / Math.max(1, ys.length);
        const bw = Math.max(3, (step * (layout.bargap === 0 ? 0.96 : 0.7)) / barCount);
        ys.forEach((v, i) => {
          const num = Number(v);
          if (!isFinite(num)) return;
          const bh = Math.max(1, ((num - minY) / (maxY - minY)) * ph);
          const bx = padL + i * step + (step - bw) / 2;
          const by = padT + ph - bh;
          const rect = mk("rect", { x: bx, y: by, width: bw, height: bh, rx: layout.bargap === 0 ? 0 : 3, fill: barColors ? barColors[i % barColors.length] : col });
          const tit = mk("title"); tit.textContent = `${xs[i]}: ${num}`;
          rect.appendChild(tit);
          svg.appendChild(rect);
        });
      } else {
        const mode = String(tr.mode || "lines+markers");
        const pts = [];
        const ptColors = (tr.marker && Array.isArray(tr.marker.color)) ? tr.marker.color : null;
        ys.forEach((v, i) => {
          const num = Number(v);
          if (!isFinite(num)) return;
          const px = padL + (ys.length <= 1 ? pw / 2 : (i / (ys.length - 1)) * pw);
          const py = padT + ph - ((num - minY) / (maxY - minY)) * ph;
          pts.push(`${px},${py}`);
          if (mode.includes("markers")) {
            const c = mk("circle", { cx: px, cy: py, r: isNarrow ? 3.8 : 4.2, fill: ptColors ? ptColors[i % ptColors.length] : col });
            const tit = mk("title"); tit.textContent = `${xs[i]}: ${num}`;
            c.appendChild(tit);
            svg.appendChild(c);
          }
        });
        if (pts.length > 1 && tr.fill === "tozeroy") {
          const base = `${padL + pw},${padT + ph} ${padL},${padT + ph}`;
          svg.appendChild(mk("polygon", { points: `${pts.join(" ")} ${base}`, fill: tr.fillcolor || col, "fill-opacity": tr.fillcolor ? 1 : 0.25 }));
        }
        if (pts.length > 1 && mode.includes("lines")) {
          svg.appendChild(mk("polyline", { points: pts.join(" "), fill: "none", stroke: col, "stroke-width": isNarrow ? 2.4 : 2.2 }));
        }
      }
    });

    // Dynamic X tick thinning based on available pixel width & average label width
    const avgLabelLen = xLabels.length
      ? Math.max(2, Math.min(12, xLabels.reduce((s, v) => s + String(v).length, 0) / xLabels.length))
      : 4;
    const minTickPx = Math.max(38, avgLabelLen * (tickFontSize * 0.65) + 10);
    const maxXTick = Math.min(xLabels.length, Math.max(2, Math.floor(pw / minTickPx)));
    const maxXChars = Math.max(5, Math.min(12, Math.floor((pw / Math.max(1, maxXTick)) / 6.2)));
    for (let k = 0; k < maxXTick; k++) {
      const idx = maxXTick === 1 ? 0 : Math.round((k * (xLabels.length - 1)) / (maxXTick - 1));
      const tx = padL + (xLabels.length <= 1 ? pw / 2 : (idx / (xLabels.length - 1)) * pw);
      const anchor = maxXTick > 2 && k === 0 ? "start" : (maxXTick > 2 && k === maxXTick - 1 ? "end" : "middle");
      const xl = mk("text", { x: tx, y: padT + ph + 17, "text-anchor": anchor, "font-size": tickFontSize, fill: "#334155" });
      xl.textContent = String(xLabels[idx]).slice(0, maxXChars);
      svg.appendChild(xl);
    }

    if (xAxisTitle) {
      const xt = mk("text", { x: padL + pw / 2, y: padT + ph + 33, "text-anchor": "middle", "font-size": labelFontSize, "font-weight": "600", fill: "#334155" });
      xt.textContent = xAxisTitle.slice(0, 34);
      svg.appendChild(xt);
    }
    if (yAxisTitle) {
      const yt = mk("text", { x: 13, y: padT + ph / 2, "text-anchor": "middle", "font-size": labelFontSize, "font-weight": "600", fill: "#334155", transform: `rotate(-90 13 ${padT + ph / 2})` });
      yt.textContent = yAxisTitle.slice(0, 28);
      svg.appendChild(yt);
    }
    if (hasMultiLegend) {
      const colW = (W - 24) / Math.max(1, legendCols);
      const legTop = H - legendH + 14;
      traces.forEach((tr, ti) => {
        const col = (tr.line && tr.line.color) || (tr.marker && typeof tr.marker.color === "string" ? tr.marker.color : "") || palette[ti % palette.length];
        const lc = ti % legendCols;
        const lr = Math.floor(ti / legendCols);
        const lx = 14 + lc * colW;
        const ly = legTop + lr * 18;
        svg.appendChild(mk("rect", { x: lx, y: ly - 8, width: 10, height: 10, rx: 2, fill: col }));
        const lt = mk("text", { x: lx + 14, y: ly, "font-size": 10.5, fill: "#334155" });
        lt.textContent = String(tr.name || `Series ${ti + 1}`).slice(0, Math.max(10, Math.floor((colW - 22) / 6)));
        svg.appendChild(lt);
      });
    }

    container.appendChild(svg);
  }

  function buildPlotlyResponsiveLayout(parsedLayout, width, kind, explicitHeight) {
    const narrow = width <= 480;
    const h = explicitHeight || getPlotlyTargetHeight(kind, width);
    const base = {
      autosize: true,
      height: h,
      margin: narrow
        ? { l: kind === "heatmap" || kind === "contour" ? 48 : 42, r: 10, t: 46, b: kind === "pie" ? 80 : 54 }
        : { l: 52, r: 20, t: 46, b: 46 },
      paper_bgcolor: "#ffffff",
      plot_bgcolor: "#ffffff"
    };
    const merged = Object.assign({}, base, parsedLayout || {});
    merged.height = h;
    if (narrow) {
      merged.margin = Object.assign({}, base.margin, parsedLayout && parsedLayout.margin ? {
        l: Math.min(Number(parsedLayout.margin.l) || base.margin.l, 54),
        r: Math.min(Number(parsedLayout.margin.r) || base.margin.r, 14),
        t: Math.max(42, Number(parsedLayout.margin.t) || base.margin.t),
        b: Math.max(52, Number(parsedLayout.margin.b) || base.margin.b)
      } : base.margin);
      merged.legend = Object.assign({}, parsedLayout && parsedLayout.legend ? parsedLayout.legend : {}, {
        orientation: "h",
        x: 0.5,
        xanchor: "center",
        y: -0.22
      });
    }
    return merged;
  }

  function observePlotlyResize(target, PlotlyLib, parsed, kind) {
    if (typeof ResizeObserver === "undefined" || !target || target.dataset.pvResizeObserved === "1") return;
    target.dataset.pvResizeObserved = "1";
    let lastW = Math.round(target.clientWidth || 0);
    let timer = null;
    const ro = new ResizeObserver((entries) => {
      if (!document.body.contains(target)) {
        try { ro.disconnect(); } catch (_) {}
        return;
      }
      const rect = entries && entries[0] && entries[0].contentRect;
      const nextW = Math.round((rect && rect.width) || target.clientWidth || 0);
      if (nextW < 100 || Math.abs(nextW - lastW) < 12) return;
      lastW = nextW;
      clearTimeout(timer);
      timer = setTimeout(() => {
        if (!document.body.contains(target)) return;
        try {
          const lay = buildPlotlyResponsiveLayout(parsed.layout || {}, nextW, kind);
          PlotlyLib.relayout(target, { height: lay.height, margin: lay.margin, legend: lay.legend || {} });
          PlotlyLib.Plots.resize(target);
        } catch (_) {}
      }, 120);
    });
    try { ro.observe(target); } catch (_) {}
  }

  function hydratePlotlyHosts(rootEl, charts) {
    if (!rootEl || !charts || !charts.length) return;
    charts.forEach((ch, idx) => {
      const target = rootEl.querySelector(`[data-plotly-idx="${idx}"]`);
      if (!target) return;
      let parsed = null;
      try { parsed = JSON.parse(ch.figureJson); } catch (_) { parsed = { data: [], layout: {} }; }
      const kind = detectPlotlyKind(parsed);
      target.setAttribute("data-plot-kind", kind);
      renderPlotlyFallbackSvg(target, parsed);
      ensurePlotlyLoaded().then((PlotlyLib) => {
        if (!PlotlyLib || !document.body.contains(target)) return;
        try {
          target.innerHTML = "";
          const w = target.clientWidth || 360;
          const layout = buildPlotlyResponsiveLayout(parsed.layout || {}, w, kind);
          PlotlyLib.newPlot(target, parsed.data || [], layout, { responsive: true, displaylogo: false });
          observePlotlyResize(target, PlotlyLib, parsed, kind);
        } catch (_) {
          renderPlotlyFallbackSvg(target, parsed);
        }
      });
    });
  }

  // ============================================================================
  // Safe Plot URL Validator, Blob Download & Fullscreen Plot Viewer Modal
  // ============================================================================
  function isSafePlotDataUrl(dataUrl, kind) {
    if (typeof dataUrl !== "string") return false;
    const val = dataUrl.trim();
    if (!val || val.length > 6 * 1024 * 1024) return false;
    if (kind === "svg") {
      return /^data:image\/svg\+xml;base64,[A-Za-z0-9+/=]+$/.test(val);
    }
    if (kind === "png" || kind === "jpeg") {
      return /^data:image\/(png|jpeg);base64,[A-Za-z0-9+/=]+$/.test(val);
    }
    return /^data:image\/(png|jpeg|svg\+xml);base64,[A-Za-z0-9+/=]+$/.test(val);
  }

  function dataUrlToBlob(safeDataUrl) {
    const commaIdx = safeDataUrl.indexOf(",");
    if (commaIdx < 0) return null;
    const meta = safeDataUrl.slice(5, commaIdx);
    const mime = meta.split(";")[0] || "application/octet-stream";
    const b64 = safeDataUrl.slice(commaIdx + 1);
    const bin = atob(b64);
    const bytes = new Uint8Array(bin.length);
    for (let i = 0; i < bin.length; i++) bytes[i] = bin.charCodeAt(i);
    return new Blob([bytes], { type: mime });
  }

  function downloadPlot(plot) {
    if (!plot || !isSafePlotDataUrl(plot.dataUrl, plot.kind)) return;
    const ext = plot.kind === "svg" ? "svg" : (plot.kind === "jpeg" ? "jpg" : "png");
    const safeTitle = String(plot.title || `pbrain_figure_${plot.index || 1}`)
      .toLowerCase().replace(/[^a-z0-9_-]+/g, "_").replace(/^_|_$/g, "") || "pbrain_plot";
    let objectUrl = "";
    try {
      const blob = dataUrlToBlob(plot.dataUrl.trim());
      if (!blob || typeof URL === "undefined" || !URL.createObjectURL) return;
      objectUrl = URL.createObjectURL(blob);
      const a = document.createElement("a");
      a.href = objectUrl;
      a.download = `${safeTitle}.${ext}`;
      a.rel = "noopener noreferrer";
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
    } finally {
      if (objectUrl) {
        setTimeout(() => { try { URL.revokeObjectURL(objectUrl); } catch (_) {} }, 1500);
      }
    }
  }

  function ensureModalWired() {
    const modal = document.getElementById("plotViewerModal");
    if (!modal || modal.dataset.wired === "1") return;
    modal.dataset.wired = "1";
    modal.addEventListener("click", (e) => {
      if (e.target === modal) closePlotModal();
    });
    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape" && modal.classList.contains("open")) closePlotModal();
    });
  }

  function renderPlotModal() {
    const modal = document.getElementById("plotViewerModal");
    if (!modal) return;
    const titleEl = document.getElementById("pvModalTitle");
    const metaEl = document.getElementById("pvModalMeta");
    const figRow = document.getElementById("pvModalFigs");
    const zoomLbl = document.getElementById("pvZoomPct");
    const toolbar = document.getElementById("pvModalToolbar");
    const stage = document.getElementById("pvModalStage");
    const coordEl = document.getElementById("pvCoordReadout");
    const dlBtn = document.getElementById("pvDownloadBtn");

    if (modalState.mode === "plotly") {
      const charts = modalState.plotlyCharts || [];
      const ch = charts[modalState.activeIndex] || charts[0];
      if (!ch) return;
      let parsed = null;
      try { parsed = JSON.parse(ch.figureJson); } catch (_) { parsed = { data: [], layout: {} }; }
      const kind = detectPlotlyKind(parsed);

      if (titleEl) titleEl.textContent = ch.title || `Interactive Chart #${modalState.activeIndex + 1}`;
      if (metaEl) metaEl.textContent = `Interactive Chart • ~${ch.sizeKb || 1} KB`;
      if (zoomLbl) zoomLbl.textContent = "100%";
      if (toolbar) toolbar.style.display = "none";
      if (dlBtn) dlBtn.style.display = "none";
      if (figRow) {
        figRow.style.display = charts.length > 1 ? "flex" : "none";
        figRow.innerHTML = charts.map((c, idx) =>
          `<button class="chip ${idx === modalState.activeIndex ? "active" : ""}" onclick="PBrainVisuals.setModalFig(${idx})" type="button">#${idx + 1} ${escHtml(c.title || `Chart ${idx + 1}`)}</button>`
        ).join("");
      }
      if (stage) {
        stage.className = `pv-stage bg-${modalState.bgMode}`;
        stage.textContent = "";
        const host = document.createElement("div");
        host.className = "pv-plotly-modal-host";
        host.setAttribute("data-plot-kind", kind);
        stage.appendChild(host);
        const stageW = Math.max(300, Math.min(1100, (stage.clientWidth || (typeof window !== "undefined" ? window.innerWidth - 24 : 760))));
        const stageH = Math.max(340, Math.min(720, (stage.clientHeight || (typeof window !== "undefined" ? window.innerHeight - 140 : 480))));
        renderPlotlyFallbackSvg(host, parsed, { width: stageW, height: stageH });
        ensurePlotlyLoaded().then((PlotlyLib) => {
          if (!PlotlyLib || !document.body.contains(host)) return;
          try {
            host.innerHTML = "";
            const lay = buildPlotlyResponsiveLayout(parsed.layout || {}, stageW, kind, stageH);
            PlotlyLib.newPlot(host, parsed.data || [], lay, { responsive: true, displaylogo: false });
          } catch (_) {
            renderPlotlyFallbackSvg(host, parsed, { width: stageW, height: stageH });
          }
        });
      }
      return;
    }

    const list = modalState.plots;
    const plot = list[modalState.activeIndex] || list[0];
    if (!plot) return;

    if (toolbar) toolbar.style.display = "flex";
    if (dlBtn) dlBtn.style.display = "";
    if (titleEl) titleEl.textContent = plot.title || `Figure ${modalState.activeIndex + 1}`;
    if (metaEl) metaEl.textContent = `${plot.widthPx || 720} × ${plot.heightPx || 540} px • ~${plot.sizeKb || 1} KB • ${(plot.kind || "png").toUpperCase()}`;
    if (zoomLbl) zoomLbl.textContent = `${Math.round(modalState.zoom * 100)}%`;

    if (figRow) {
      figRow.style.display = list.length > 1 ? "flex" : "none";
      figRow.innerHTML = list.map((p, idx) =>
        `<button class="chip ${idx === modalState.activeIndex ? "active" : ""}" onclick="PBrainVisuals.setModalFig(${idx})" type="button">#${idx + 1} ${escHtml(p.title)}</button>`
      ).join("");
    }

    if (stage) {
      const isZoomed = modalState.zoom > 1.01;
      stage.className = `pv-stage bg-${modalState.bgMode}${isZoomed ? " is-zoomed" : ""}`;
      stage.textContent = "";
      if (!isSafePlotDataUrl(plot.dataUrl, plot.kind)) {
        const msg = document.createElement("div");
        msg.className = "section-sub";
        msg.textContent = "Preview blocked: invalid or unsafe figure payload.";
        stage.appendChild(msg);
      } else {
        const img = document.createElement("img");
        img.id = "pvModalImg";
        img.src = plot.dataUrl.trim();
        img.alt = String(plot.title || `Figure ${modalState.activeIndex + 1}`);
        img.className = "pv-modal-img";
        if (isZoomed) {
          img.style.width = `${Math.round(modalState.zoom * 100)}%`;
          img.style.height = "auto";
          img.style.transform = modalState.rotation ? `rotate(${modalState.rotation}deg)` : "none";
        } else {
          img.style.transform = `scale(${modalState.zoom}) rotate(${modalState.rotation}deg)`;
        }
        stage.appendChild(img);
        if (coordEl) {
          coordEl.textContent = "Tap or click graph to inspect coordinates";
          img.addEventListener("click", (ev) => {
            const rect = img.getBoundingClientRect();
            const nx = Math.max(0, Math.min(1, (ev.clientX - rect.left) / Math.max(1, rect.width)));
            const ny = Math.max(0, Math.min(1, (ev.clientY - rect.top) / Math.max(1, rect.height)));
            const px = Math.round(nx * (plot.widthPx || 720));
            const py = Math.round(ny * (plot.heightPx || 540));
            coordEl.textContent = `Inspector: (${px}, ${py}) px • norm (${(nx * 100).toFixed(1)}%, ${(ny * 100).toFixed(1)}%)`;
          });
        }
      }
      if (modalState.showGrid) {
        const grid = document.createElement("div");
        grid.className = "pv-grid-overlay";
        stage.appendChild(grid);
      }
    }
    if (dlBtn) dlBtn.onclick = () => downloadPlot(plot);
  }

  function openPlotModal(plots, index = 0) {
    if (!Array.isArray(plots) || !plots.length) return;
    ensureModalWired();
    modalState = {
      mode: "image",
      plots,
      plotlyCharts: [],
      activeIndex: Math.max(0, Math.min(plots.length - 1, index)),
      zoom: 1,
      rotation: 0,
      showGrid: false,
      bgMode: "white"
    };
    const modal = document.getElementById("plotViewerModal");
    if (modal) modal.classList.add("open");
    if (typeof document !== "undefined" && document.body && document.body.classList) {
      document.body.classList.add("pv-modal-open");
    }
    renderPlotModal();
  }

  function openPlotlyModal(charts, index = 0) {
    if (!Array.isArray(charts) || !charts.length) return;
    ensureModalWired();
    modalState = {
      mode: "plotly",
      plots: [],
      plotlyCharts: charts,
      activeIndex: Math.max(0, Math.min(charts.length - 1, index)),
      zoom: 1,
      rotation: 0,
      showGrid: false,
      bgMode: "white"
    };
    const modal = document.getElementById("plotViewerModal");
    if (modal) modal.classList.add("open");
    if (typeof document !== "undefined" && document.body && document.body.classList) {
      document.body.classList.add("pv-modal-open");
    }
    renderPlotModal();
  }

  function closePlotModal() {
    const modal = document.getElementById("plotViewerModal");
    if (modal) modal.classList.remove("open");
    if (typeof document !== "undefined" && document.body && document.body.classList) {
      document.body.classList.remove("pv-modal-open");
    }
  }

  // ============================================================================
  // Unified Visual Output Renderer (PNG / SVG / JPEG / Plotly / DataTables / Resize)
  // ============================================================================
  const hostRegistry = new WeakMap();

  function buildPlotSignature(res) {
    if (!res) return "";
    const plots = Array.isArray(res.plots) ? res.plots : [];
    const charts = Array.isArray(res.plotlyCharts) ? res.plotlyCharts : [];
    const tables = Array.isArray(res.dataTables) ? res.dataTables : [];
    const mdTables = Array.isArray(res.markdownTables) ? res.markdownTables : [];
    return [
      plots.map(p => p.id || `${p.index}:${p.kind}:${(p.dataUrl || "").length}`).join("|"),
      charts.map(c => c.id || `${c.index}:${(c.figureJson || "").length}`).join("|"),
      tables.length,
      mdTables.length,
      res.diagnosticHint || "",
      res.plotErrorMessage || "",
      viewPrefs.fitWidth ? "fit" : String(viewPrefs.scalePct),
      viewPrefs.canvasTheme
    ].join("::");
  }

  function renderPlotsSection(state) {
    const plots = state.plots || [];
    if (!plots.length) return "";
    const widthStyle = viewPrefs.fitWidth ? "width:100%;max-width:100%;" : `width:${viewPrefs.scalePct}%;max-width:none;`;
    const isMulti = plots.length > 1;
    const hostPrefix = state.hostInstanceId || "viz";

    return `
      <div class="visual-output-card" data-testid="generated_plots_preview_card">
        <div class="visual-output-head">
          <div class="visual-head-meta">
            <span class="visual-badge-pill">📊 ${isMulti ? `${plots.length} Generated Graphs` : "Generated Graph"}</span>
            <span class="section-sub">${isMulti ? "All graphs displayed inline in execution order" : "Displayed automatically"}</span>
          </div>
        </div>

        ${isMulti ? `
          <div class="chip-row" style="margin-top:2px;" aria-label="Jump to generated graph">
            ${plots.map((p, i) => `<button class="chip" data-viz-jump="${escHtml(`${hostPrefix}-fig-${i}`)}" type="button">#${i + 1} ${escHtml(p.title || `Figure ${i + 1}`)}</button>`).join("")}
          </div>
        ` : ""}

        <div class="visual-resize-toolbar" aria-label="Graph Resize and Contrast Controls">
          <span class="visual-toolbar-label">Resize Graph${isMulti ? "s" : ""}:</span>
          <button class="chip ${viewPrefs.fitWidth ? "active" : ""}" data-viz-fit="1" type="button">Fit Width</button>
          ${[75, 100, 125, 150, 200].map(pct =>
            `<button class="chip ${!viewPrefs.fitWidth && viewPrefs.scalePct === pct ? "active" : ""}" data-viz-scale="${pct}" type="button">${pct}%</button>`
          ).join("")}
          <input type="range" class="visual-zoom-slider" min="50" max="220" step="5" value="${viewPrefs.fitWidth ? 100 : viewPrefs.scalePct}" aria-label="Resize plot percentage slider" />
          <span class="visual-zoom-val">${viewPrefs.fitWidth ? "Auto Fit" : viewPrefs.scalePct + "%"}</span>
          <button class="chip" data-viz-bg="toggle" type="button" title="Toggle canvas contrast">${viewPrefs.canvasTheme === "slate" ? "Canvas: Slate" : "Canvas: White"}</button>
        </div>

        <div class="visual-plots-stack" data-testid="generated_plots_inline_stack">
          ${plots.map((plot, idx) => {
            const safeTitle = escHtml(plot.title || `R Figure ${idx + 1}`);
            const fmtLabel = escHtml((plot.kind || "png").toUpperCase());
            const dimsLabel = `${plot.widthPx || 720} × ${plot.heightPx || 540} px • ~${plot.sizeKb || 1} KB • ${fmtLabel}`;
            const cardId = escHtml(`${hostPrefix}-fig-${idx}`);
            const validPayload = isSafePlotDataUrl(plot.dataUrl, plot.kind);
            const plotKind = detectPlotKind(plot.title || plot.alt || "", "default");

            return `
              <figure class="visual-inline-item" id="${cardId}" data-plot-kind="${plotKind}" data-testid="generated_plot_item_${idx}">
                <figcaption class="visual-inline-head">
                  <div class="visual-head-meta">
                    ${isMulti ? `<span class="visual-fig-num">#${idx + 1}</span>` : ""}
                    <strong class="visual-fig-title">${safeTitle}</strong>
                    <span class="section-sub">${dimsLabel}</span>
                  </div>
                  ${validPayload ? `
                    <div class="visual-head-actions">
                      <button class="practice-tool-pill viz-action-btn" data-viz-download="${idx}" type="button" aria-label="Download figure ${idx + 1}">⬇ Download${isMulti ? ` #${idx + 1}` : ""}</button>
                      <button class="practice-tool-pill viz-action-btn viz-expand-btn" data-viz-fullscreen="${idx}" type="button" data-testid="graph_expand_btn_${idx}" aria-label="Expand figure ${idx + 1} to full screen">⤢ Full Screen</button>
                    </div>
                  ` : ""}
                </figcaption>
                <div class="visual-stage bg-${viewPrefs.canvasTheme} ${viewPrefs.fitWidth ? "is-fit-width" : "is-zoomed"}" data-viz-stage="${idx}" data-plot-kind="${plotKind}">
                  ${!validPayload
                    ? `<div class="visual-diagnostic-banner err" role="alert"><strong>Graph Render Error:</strong> Could not display figure #${idx + 1} (${safeTitle}) because the image payload was invalid or exceeded safe limits.</div>`
                    : `<img src="${escHtml(plot.dataUrl.trim())}" alt="${safeTitle}" class="visual-plot-img" style="${widthStyle}" loading="eager" decoding="async" data-viz-fullscreen="${idx}" data-viz-img-idx="${idx}" title="Graph displayed inline — tap for full screen view" />`
                  }
                </div>
              </figure>
            `;
          }).join("")}
        </div>
      </div>
    `;
  }

  function renderPlotlySection(charts) {
    if (!charts || !charts.length) return "";
    return charts.map((ch, idx) => {
      const kind = detectPlotlyKind(ch.title || "");
      return `
      <div class="visual-output-card" data-testid="plotly_chart_card_${idx}">
        <div class="visual-output-head">
          <div class="visual-head-meta">
            <span class="visual-badge-pill plotly">✨ Interactive Chart #${idx + 1}</span>
            <strong class="visual-fig-title">${escHtml(ch.title)}</strong>
          </div>
          <div class="visual-head-actions">
            <span class="section-sub">~${ch.sizeKb || 1} KB</span>
            <button class="practice-tool-pill viz-action-btn viz-expand-btn" data-plotly-fullscreen="${idx}" type="button" data-testid="plotly_expand_btn_${idx}" aria-label="Expand interactive chart ${idx + 1} to full screen">⤢ Full Screen</button>
          </div>
        </div>
        <div class="plotly-stage" data-plotly-idx="${idx}" data-plot-kind="${kind}">Loading interactive chart...</div>
      </div>
      `;
    }).join("");
  }

  function renderTablesSection(tables) {
    if (!tables || !tables.length) return "";
    return tables.map((tbl, idx) => {
      const cols = tbl.columns || tbl.headers || [];
      const rows = tbl.rows || [];
      return `
        <div class="practice-data-table-card" data-testid="generated_data_tables_card_${idx}">
          <div class="practice-data-table-head">
            <strong>📋 ${escHtml(tbl.title || `Table ${idx + 1}`)}</strong>
            <span class="diff-badge">${tbl.totalRows ?? rows.length} rows × ${tbl.totalCols ?? cols.length} cols${tbl.truncated ? " (showing top rows)" : ""}</span>
          </div>
          <div class="practice-table-scroll">
            <table class="practice-data-table">
              <thead><tr>${cols.map(c => `<th>${escHtml(c)}</th>`).join("")}</tr></thead>
              <tbody>${rows.map(r => `<tr>${r.map(cell => `<td>${escHtml(cell)}</td>`).join("")}</tr>`).join("")}</tbody>
            </table>
          </div>
        </div>
      `;
    }).join("");
  }

  let hostSeq = 0;

  function paintHost(hostEl, forceRepaint = false) {
    const state = hostRegistry.get(hostEl);
    if (!state) return;
    const res = state.res;
    if (!res) {
      hostEl.textContent = "";
      hostEl.style.display = "none";
      state.lastSig = "";
      return;
    }

    const sig = buildPlotSignature(res);
    if (!forceRepaint && state.lastSig === sig && hostEl.childNodes.length > 0) {
      return;
    }

    const plots = Array.isArray(res.plots) ? res.plots : [];
    const plotlyCharts = Array.isArray(res.plotlyCharts) ? res.plotlyCharts : [];
    const allTables = [
      ...(Array.isArray(res.dataTables) ? res.dataTables : []),
      ...(Array.isArray(res.markdownTables) ? res.markdownTables : [])
    ];
    const hasVisuals = plots.length || plotlyCharts.length || allTables.length || res.diagnosticHint || res.plotErrorMessage;

    if (!hasVisuals) {
      hostEl.textContent = "";
      hostEl.style.display = "none";
      state.lastSig = sig;
      return;
    }

    state.lastSig = sig;
    hostEl.style.display = "flex";
    const parts = [];
    if (res.diagnosticHint) {
      parts.push(`<div class="visual-diagnostic-banner warn" role="status"><strong>Graph Diagnostic:</strong> ${escHtml(res.diagnosticHint)}</div>`);
    }
    if (res.plotErrorMessage) {
      parts.push(`<div class="visual-diagnostic-banner err" role="alert"><strong>Graphics Pipeline Error:</strong> ${escHtml(res.plotErrorMessage)}</div>`);
    }
    parts.push(renderPlotsSection({ ...state, plots }));
    parts.push(renderPlotlySection(plotlyCharts));
    parts.push(renderTablesSection(allTables));

    hostEl.innerHTML = parts.filter(Boolean).join("");

    // Bind image decode error fallbacks so users always get clear feedback on corrupt plots.
    hostEl.querySelectorAll("img[data-viz-img-idx]").forEach(img => {
      img.addEventListener("error", () => {
        const idx = Number(img.dataset.vizImgIdx) || 0;
        const plot = plots[idx];
        const stage = img.closest(".visual-stage");
        if (!stage) return;
        stage.textContent = "";
        const errBox = document.createElement("div");
        errBox.className = "visual-diagnostic-banner err";
        errBox.setAttribute("role", "alert");
        errBox.style.width = "100%";
        const strong = document.createElement("strong");
        strong.textContent = "Graph Display Error: ";
        errBox.appendChild(strong);
        const msg = document.createElement("span");
        msg.textContent = `Browser could not render "${(plot && plot.title) || `Figure ${idx + 1}`}" (${(plot && plot.kind ? plot.kind.toUpperCase() : "IMAGE")}). You can still try downloading the raw file.`;
        errBox.appendChild(msg);
        stage.appendChild(errBox);
      }, { once: true });
    });

    // Quick-jump anchor pills when multiple graphs are shown inline.
    hostEl.querySelectorAll("[data-viz-jump]").forEach(btn => {
      btn.addEventListener("click", () => {
        const target = document.getElementById(btn.dataset.vizJump);
        if (target && typeof target.scrollIntoView === "function") {
          target.scrollIntoView({ behavior: "smooth", block: "nearest" });
        }
      });
    });

    // Resize & canvas contrast controls apply across all rendered inline graphs.
    hostEl.querySelectorAll("[data-viz-fit]").forEach(btn => {
      btn.addEventListener("click", () => {
        viewPrefs.fitWidth = true;
        paintHost(hostEl, true);
      });
    });
    hostEl.querySelectorAll("[data-viz-scale]").forEach(btn => {
      btn.addEventListener("click", () => {
        viewPrefs.fitWidth = false;
        viewPrefs.scalePct = Number(btn.dataset.vizScale) || 100;
        paintHost(hostEl, true);
      });
    });
    const slider = hostEl.querySelector(".visual-zoom-slider");
    if (slider) {
      slider.addEventListener("input", () => {
        viewPrefs.fitWidth = false;
        viewPrefs.scalePct = Number(slider.value) || 100;
        hostEl.querySelectorAll(".visual-plot-img").forEach(img => {
          img.style.width = `${viewPrefs.scalePct}%`;
          img.style.maxWidth = "none";
        });
        hostEl.querySelectorAll(".visual-stage").forEach(st => {
          st.classList.remove("is-fit-width");
          st.classList.add("is-zoomed");
        });
        const valEl = hostEl.querySelector(".visual-zoom-val");
        if (valEl) valEl.textContent = `${viewPrefs.scalePct}%`;
        hostEl.querySelectorAll("[data-viz-fit], [data-viz-scale]").forEach(c => c.classList.remove("active"));
      });
    }
    hostEl.querySelectorAll("[data-viz-bg]").forEach(btn => {
      btn.addEventListener("click", () => {
        viewPrefs.canvasTheme = viewPrefs.canvasTheme === "white" ? "slate" : "white";
        paintHost(hostEl, true);
      });
    });
    hostEl.querySelectorAll("[data-viz-download]").forEach(btn => {
      btn.addEventListener("click", () => {
        const idx = Number(btn.dataset.vizDownload) || 0;
        downloadPlot(plots[idx]);
      });
    });
    hostEl.querySelectorAll("[data-viz-fullscreen]").forEach(el => {
      el.addEventListener("click", () => {
        const idx = Number(el.dataset.vizFullscreen) || 0;
        openPlotModal(plots, idx);
      });
    });
    hostEl.querySelectorAll("[data-plotly-fullscreen]").forEach(el => {
      el.addEventListener("click", () => {
        const idx = Number(el.dataset.plotlyFullscreen) || 0;
        openPlotlyModal(plotlyCharts, idx);
      });
    });

    if (plotlyCharts.length) {
      hydratePlotlyHosts(hostEl, plotlyCharts);
    }
  }

  function renderExecutionVisuals(hostEl, res) {
    if (!hostEl) return;
    const prev = hostRegistry.get(hostEl);
    const hostInstanceId = prev && prev.hostInstanceId ? prev.hostInstanceId : `pb-viz-${++hostSeq}`;
    if (prev && prev.res === res && prev.lastSig === buildPlotSignature(res) && hostEl.childNodes.length > 0) {
      return;
    }
    hostRegistry.set(hostEl, { res, hostInstanceId, lastSig: "" });
    paintHost(hostEl, true);
  }

  function clearVisualHost(hostEl) {
    if (!hostEl) return;
    hostRegistry.delete(hostEl);
    hostEl.textContent = "";
    hostEl.style.display = "none";
  }

  function getPresetGuide(langId, presetName) {
    if (!langId || !presetName) return null;
    return VISUAL_PRESET_GUIDES[`${String(langId).toLowerCase()}::${presetName}`] || null;
  }

  function renderPresetGuideCard(hostEl, langId, presetName) {
    if (!hostEl) return;
    const guide = getPresetGuide(langId, presetName);
    if (!guide) {
      hostEl.innerHTML = "";
      hostEl.style.display = "none";
      return;
    }
    hostEl.style.display = "block";
    hostEl.innerHTML = `
      <div class="r-viz-guide-card">
        <div class="r-viz-guide-head">
          <div>
            <strong>${escHtml(guide.title)}</strong>
            <span class="diff-badge" style="margin-left:6px;">${escHtml(guide.category || "")}</span>
          </div>
          <div class="chip-row">
            ${(guide.packages || []).map(p => `<span class="diff-badge done">${escHtml(p)}</span>`).join("")}
          </div>
        </div>
        <div class="r-viz-meta-grid">
          <div class="r-viz-meta-item">
            <div class="r-viz-meta-label">Sample Data</div>
            <div class="r-viz-meta-val"><code>${escHtml(guide.sampleData)}</code></div>
          </div>
          <div class="r-viz-meta-item">
            <div class="r-viz-meta-label">How It Works</div>
            <div class="r-viz-meta-val">${escHtml(guide.explanation)}</div>
          </div>
          <div class="r-viz-meta-item">
            <div class="r-viz-meta-label">Expected Learning Outcome</div>
            <div class="r-viz-meta-val">${escHtml(guide.learningOutcome)}</div>
          </div>
        </div>
      </div>
    `;
  }

  return {
    R_GRAPH_EXAMPLES,
    renderExecutionVisuals,
    clearVisualHost,
    renderPresetGuideCard,
    getPresetGuide,
    openPlotModal,
    openPlotlyModal,
    closePlotModal,
    downloadPlot,
    isSafePlotDataUrl,
    detectPlotKind,
    detectPlotlyKind,
    getPlotlyTargetHeight,
    renderPlotlyFallbackSvg,
    setModalFig(idx) {
      const len = modalState.mode === "plotly" ? (modalState.plotlyCharts || []).length : (modalState.plots || []).length;
      modalState.activeIndex = Math.max(0, Math.min(Math.max(0, len - 1), idx));
      modalState.zoom = 1;
      modalState.rotation = 0;
      renderPlotModal();
    },
    zoomModal(delta) {
      modalState.zoom = Math.max(0.5, Math.min(3.5, Number((modalState.zoom + delta).toFixed(2))));
      renderPlotModal();
    },
    rotateModal() {
      modalState.rotation = (modalState.rotation + 90) % 360;
      renderPlotModal();
    },
    resetModal() {
      modalState.zoom = 1;
      modalState.rotation = 0;
      modalState.showGrid = false;
      renderPlotModal();
    },
    toggleModalGrid() {
      modalState.showGrid = !modalState.showGrid;
      renderPlotModal();
    },
    cycleModalBg() {
      const order = ["white", "checker", "slate"];
      modalState.bgMode = order[(order.indexOf(modalState.bgMode) + 1) % order.length];
      renderPlotModal();
    }
  };
})();
