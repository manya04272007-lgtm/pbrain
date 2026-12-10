package com.example.data

import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssPracticeExercise
import com.example.model.HtmlCssPracticeType
import com.example.model.HtmlCssTech

object HtmlCssPracticeData {

  val exercises: List<HtmlCssPracticeExercise> = listOf(
    // Topic-Wise Practice Exercises
    HtmlCssPracticeExercise(
      id = "hc_pr_01",
      number = 1,
      title = "Accessible Hero Banner Card",
      type = HtmlCssPracticeType.TOPIC_EXERCISE,
      tech = HtmlCssTech.HTML,
      level = HtmlCssLevel.BEGINNER,
      topicTag = "Semantic HTML & Headings",
      prompt = "Build a semantic <header> containing a single <h1> headline, an intro <p>, and an <a> button styled with padding and border-radius.",
      instructions = listOf(
        "Use <header>, <h1>, <p>, and <a href=\"...\"> inside HTML.",
        "Style `.hero` with background color/gradient and `.btn` with `border-radius` & `padding`."
      ),
      starterHtml = "<header class=\"hero\">\n  <h1><!-- Add Headline --></h1>\n  <p>Start building websites today.</p>\n</header>",
      starterCss = ".hero {\n  background: #881337;\n  color: #fff;\n  padding: 18px;\n}\n.btn {\n  /* Add padding & border-radius */\n}",
      requiredHtmlTokens = listOf("<header", "<h1", "<p", "<a"),
      requiredCssTokens = listOf("padding", "border-radius"),
      hint = "Add `<a class=\"btn\" href=\"#start\">Get Started</a>` inside `<header>` and give `.btn` `padding: 10px 16px; border-radius: 8px;`.",
      solutionHtml = "<header class=\"hero\">\n  <h1>Master HTML5 &amp; CSS3</h1>\n  <p>Start building responsive websites today.</p>\n  <a class=\"btn\" href=\"#start\">Get Started</a>\n</header>",
      solutionCss = ".hero { background: linear-gradient(135deg, #881337, #e11d48); color: #fff; padding: 18px; border-radius: 14px; font-family: sans-serif; }\n.btn { display: inline-block; background: #fff; color: #9f1239; padding: 9px 16px; border-radius: 8px; text-decoration: none; font-weight: bold; }"
    ),
    HtmlCssPracticeExercise(
      id = "hc_pr_02",
      number = 2,
      title = "Box Model & Border-Box Card",
      type = HtmlCssPracticeType.TOPIC_EXERCISE,
      tech = HtmlCssTech.CSS,
      level = HtmlCssLevel.BEGINNER,
      topicTag = "CSS Box Model",
      prompt = "Style a fixed-width `.profile` card using `box-sizing: border-box`, `padding`, `border`, and `margin` so dimensions never exceed 100%.",
      instructions = listOf(
        "Include `<div class=\"profile\">` with an `<h2>` and `<p>`.",
        "Apply `box-sizing: border-box`, `padding`, `border`, and `margin` in CSS."
      ),
      starterHtml = "<div class=\"profile\">\n  <h2>Box Model Check</h2>\n  <p>Padding &amp; border stay neatly inside width.</p>\n</div>",
      starterCss = ".profile {\n  width: 100%;\n  background: #fff;\n  /* Add box-sizing, padding, border, margin */\n}",
      requiredHtmlTokens = listOf("class=\"profile\"", "<h2", "<p"),
      requiredCssTokens = listOf("box-sizing", "border-box", "padding", "border", "margin"),
      hint = "Inside `.profile`, write `box-sizing: border-box; padding: 16px; border: 2px solid #e11d48; margin: 8px auto;`.",
      solutionHtml = "<div class=\"profile\">\n  <h2>Box Model Check</h2>\n  <p>Padding &amp; border stay neatly inside declared width.</p>\n</div>",
      solutionCss = ".profile { box-sizing: border-box; width: 100%; max-width: 320px; padding: 16px; border: 2px solid #e11d48; margin: 8px auto; border-radius: 12px; background: #fff; font-family: sans-serif; }"
    ),
    HtmlCssPracticeExercise(
      id = "hc_pr_03",
      number = 3,
      title = "Flexbox Navbar Alignment",
      type = HtmlCssPracticeType.TOPIC_EXERCISE,
      tech = HtmlCssTech.CSS,
      level = HtmlCssLevel.INTERMEDIATE,
      topicTag = "Flexbox Layout",
      prompt = "Create a horizontal `<nav>` bar aligning brand logo left and links right with Flexbox.",
      instructions = listOf(
        "Use `<nav>` containing at least two `<a>` links.",
        "Style `<nav>` with `display: flex`, `justify-content: space-between`, and `align-items: center`."
      ),
      starterHtml = "<nav class=\"topbar\">\n  <strong>Pbrain</strong>\n  <div class=\"links\">\n    <!-- Add 2 anchor links -->\n  </div>\n</nav>",
      starterCss = ".topbar {\n  background: #881337;\n  color: #fff;\n  padding: 12px;\n}",
      requiredHtmlTokens = listOf("<nav", "<a", "</a>"),
      requiredCssTokens = listOf("display", "flex", "justify-content", "align-items"),
      hint = "Add `<a href=\"#\">Lessons</a><a href=\"#\">Editor</a>` inside `.links` and apply `display: flex; justify-content: space-between; align-items: center;` on `.topbar`.",
      solutionHtml = "<nav class=\"topbar\">\n  <strong>Pbrain</strong>\n  <div class=\"links\">\n    <a href=\"#lessons\">Lessons</a>\n    <a href=\"#editor\">Editor</a>\n  </div>\n</nav>",
      solutionCss = ".topbar { display: flex; justify-content: space-between; align-items: center; background: #881337; color: #fff; padding: 12px 16px; border-radius: 12px; font-family: sans-serif; }\n.links { display: flex; gap: 12px; }\n.links a { color: #ffe4e6; text-decoration: none; font-weight: bold; }"
    ),
    HtmlCssPracticeExercise(
      id = "hc_pr_04",
      number = 4,
      title = "Accessible Registration Input Pair",
      type = HtmlCssPracticeType.TOPIC_EXERCISE,
      tech = HtmlCssTech.HTML,
      level = HtmlCssLevel.INTERMEDIATE,
      topicTag = "Forms & Validation",
      prompt = "Build a form containing an accessible `<label for=\"...\">` matched to a `required` `<input type=\"email\">` plus submit `<button>`.",
      instructions = listOf(
        "Pair `<label for=\"user-email\">` with `<input id=\"user-email\" type=\"email\" required>`.",
        "Add a `<button type=\"submit\">` and style borders cleanly in CSS."
      ),
      starterHtml = "<form class=\"f\">\n  <!-- Add label, required email input, and submit button -->\n</form>",
      starterCss = ".f { display: grid; gap: 8px; font-family: sans-serif; }\ninput { padding: 8px; border: 1px solid #cbd5e1; border-radius: 8px; }",
      requiredHtmlTokens = listOf("<form", "<label", "for=", "type=\"email\"", "required", "<button"),
      requiredCssTokens = listOf("padding", "border"),
      hint = "Ensure `for` on `<label>` matches `id` on `<input type=\"email\" required>`.",
      solutionHtml = "<form class=\"f\">\n  <label for=\"user-email\">Campus Email</label>\n  <input id=\"user-email\" type=\"email\" required placeholder=\"alex@pbrain.edu\">\n  <button type=\"submit\">Join Now</button>\n</form>",
      solutionCss = ".f { display: grid; gap: 8px; font-family: sans-serif; background: #fff; padding: 14px; border-radius: 12px; }\ninput { padding: 9px; border: 1px solid #fda4af; border-radius: 8px; }\nbutton { background: #e11d48; color: #fff; border: none; padding: 10px; border-radius: 8px; font-weight: bold; }"
    ),
    // Daily Challenges
    HtmlCssPracticeExercise(
      id = "hc_daily_01",
      number = 5,
      title = "Daily Challenge: Responsive 3-Card Grid",
      type = HtmlCssPracticeType.DAILY_CHALLENGE,
      tech = HtmlCssTech.CSS,
      level = HtmlCssLevel.INTERMEDIATE,
      topicTag = "Daily CSS Grid",
      prompt = "Build a 3-card Grid that expands automatically across screens using `display: grid`, `grid-template-columns`, `minmax`, and `gap`.",
      instructions = listOf(
        "Keep 3 `<article>` cards inside `.deck`.",
        "Style `.deck` using `display: grid`, `grid-template-columns`, `minmax(...)`, and `gap`."
      ),
      starterHtml = "<section class=\"deck\">\n  <article class=\"card\">HTML5</article>\n  <article class=\"card\">CSS3</article>\n  <article class=\"card\">A11y</article>\n</section>",
      starterCss = ".deck {\n  /* Add display: grid, grid-template-columns, gap */\n}\n.card { background: #fff; border: 1px solid #fecdd3; padding: 14px; border-radius: 10px; text-align: center; font-weight: bold; }",
      requiredHtmlTokens = listOf("class=\"deck\"", "<article"),
      requiredCssTokens = listOf("display", "grid", "grid-template-columns", "minmax", "gap"),
      hint = "Use `display: grid; grid-template-columns: repeat(auto-fit, minmax(110px, 1fr)); gap: 10px;`.",
      solutionHtml = "<section class=\"deck\">\n  <article class=\"card\">HTML5</article>\n  <article class=\"card\">CSS3</article>\n  <article class=\"card\">A11y</article>\n</section>",
      solutionCss = ".deck { display: grid; grid-template-columns: repeat(auto-fit, minmax(110px, 1fr)); gap: 10px; font-family: sans-serif; }\n.card { background: #fff; border: 1px solid #fecdd3; padding: 16px; border-radius: 12px; text-align: center; font-weight: bold; color: #9f1239; }"
    ),
    HtmlCssPracticeExercise(
      id = "hc_daily_02",
      number = 6,
      title = "Daily Challenge: Tokenized Theme Badge",
      type = HtmlCssPracticeType.DAILY_CHALLENGE,
      tech = HtmlCssTech.CSS,
      level = HtmlCssLevel.ADVANCED,
      topicTag = "Daily Variables & clamp()",
      prompt = "Use CSS custom variables inside `:root` with `var()` plus `clamp()` fluid font sizing on a highlight badge card.",
      instructions = listOf(
        "Declare a custom property inside `:root` (e.g. `--brand: #e11d48;`).",
        "Use `var(--...)` and `clamp(...)` in CSS rules."
      ),
      starterHtml = "<div class=\"spot\">\n  <h2>Tokenized Title</h2>\n  <p>Powered by CSS Custom Properties &amp; clamp().</p>\n</div>",
      starterCss = ":root {\n  /* Define --brand */\n}\n.spot { padding: 14px; background: #fff1f2; border-radius: 12px; font-family: sans-serif; }",
      requiredHtmlTokens = listOf("class=\"spot\"", "<h2"),
      requiredCssTokens = listOf(":root", "--", "var(", "clamp("),
      hint = "Declare `--brand: #e11d48;` in `:root`, then set `color: var(--brand); font-size: clamp(1.1rem, 3vw, 1.8rem);` on `.spot h2`.",
      solutionHtml = "<div class=\"spot\">\n  <h2>Tokenized Title</h2>\n  <p>Powered by CSS Custom Properties &amp; clamp().</p>\n</div>",
      solutionCss = ":root { --brand: #e11d48; }\n.spot { padding: 16px; background: #fff1f2; border: 2px solid var(--brand); border-radius: 12px; font-family: sans-serif; }\n.spot h2 { margin: 0 0 6px; color: var(--brand); font-size: clamp(1.1rem, 3vw, 1.8rem); }"
    ),
    // Mini Assignments
    HtmlCssPracticeExercise(
      id = "hc_assign_01",
      number = 7,
      title = "Mini Assignment: Pinned Corner Discount Tag",
      type = HtmlCssPracticeType.MINI_ASSIGNMENT,
      tech = HtmlCssTech.CSS,
      level = HtmlCssLevel.INTERMEDIATE,
      topicTag = "Position Relative & Absolute",
      prompt = "Pin a `.badge` pill strictly inside the top-right corner of `.product` card using `position: relative` and `position: absolute`.",
      instructions = listOf(
        "Apply `position: relative` on `.product`.",
        "Apply `position: absolute`, `top`, and `right` on `.badge`."
      ),
      starterHtml = "<article class=\"product\">\n  <span class=\"badge\">NEW</span>\n  <h3>Web Design Kit</h3>\n  <p>Complete semantic UI starter templates.</p>\n</article>",
      starterCss = ".product { background: #fff; padding: 16px; border: 1px solid #fecdd3; border-radius: 12px; font-family: sans-serif; }\n.badge { background: #e11d48; color: #fff; padding: 3px 8px; border-radius: 999px; font-size: 11px; font-weight: bold; }",
      requiredHtmlTokens = listOf("class=\"product\"", "class=\"badge\""),
      requiredCssTokens = listOf("position", "relative", "absolute", "top", "right"),
      hint = "Give `.product` `position: relative;` and `.badge` `position: absolute; top: 10px; right: 10px;`.",
      solutionHtml = "<article class=\"product\">\n  <span class=\"badge\">NEW</span>\n  <h3>Web Design Kit</h3>\n  <p>Complete semantic UI starter templates.</p>\n</article>",
      solutionCss = ".product { position: relative; background: #fff; padding: 18px; border: 1px solid #fecdd3; border-radius: 14px; font-family: sans-serif; }\n.badge { position: absolute; top: 12px; right: 12px; background: #e11d48; color: #fff; padding: 3px 9px; border-radius: 999px; font-size: 11px; font-weight: bold; }"
    ),
    HtmlCssPracticeExercise(
      id = "hc_assign_02",
      number = 8,
      title = "Mini Assignment: Semantic Marks Table",
      type = HtmlCssPracticeType.MINI_ASSIGNMENT,
      tech = HtmlCssTech.HTML,
      level = HtmlCssLevel.BEGINNER,
      topicTag = "Tables & Border Collapse",
      prompt = "Construct a clean academic marks `<table>` with `<thead>`, `<tbody>`, `<th>`, and `<td>` styled using `border-collapse: collapse`.",
      instructions = listOf(
        "Include `<table>`, `<thead>`, `<tbody>`, `<tr>`, `<th>`, and `<td>`.",
        "Apply `border-collapse: collapse` and cell `padding` in CSS."
      ),
      starterHtml = "<table class=\"marks\">\n  <!-- Add thead & tbody rows -->\n</table>",
      starterCss = ".marks { width: 100%; background: #fff; font-family: sans-serif; }",
      requiredHtmlTokens = listOf("<table", "<thead", "<tbody", "<th", "<td"),
      requiredCssTokens = listOf("border-collapse", "collapse", "padding"),
      hint = "Add `<thead><tr><th>Subject</th><th>Score</th></tr></thead>` and `border-collapse: collapse;` on `.marks`.",
      solutionHtml = "<table class=\"marks\">\n  <thead><tr><th>Subject</th><th>Score</th></tr></thead>\n  <tbody><tr><td>HTML5</td><td>98</td></tr><tr><td>CSS3</td><td>95</td></tr></tbody>\n</table>",
      solutionCss = ".marks { width: 100%; border-collapse: collapse; background: #fff; font-family: sans-serif; }\nth, td { border: 1px solid #fecdd3; padding: 8px; text-align: left; }\nthead { background: #ffe4e6; color: #9f1239; }"
    ),
    HtmlCssPracticeExercise(
      id = "hc_assign_03",
      number = 9,
      title = "Mini Assignment: Accessible Image Figure",
      type = HtmlCssPracticeType.MINI_ASSIGNMENT,
      tech = HtmlCssTech.HTML,
      level = HtmlCssLevel.INTERMEDIATE,
      topicTag = "Media & Accessibility",
      prompt = "Wrap a responsive `<img alt=\"...\">` inside `<figure>` with a descriptive `<figcaption>` and `max-width: 100%` CSS.",
      instructions = listOf(
        "Use `<figure>`, `<img src=\"...\" alt=\"...\">`, and `<figcaption>`.",
        "Style image with `max-width: 100%` and `border-radius`."
      ),
      starterHtml = "<figure class=\"fig\">\n  <!-- Add img with alt + figcaption -->\n</figure>",
      starterCss = ".fig { margin: 0; font-family: sans-serif; }",
      requiredHtmlTokens = listOf("<figure", "<img", "alt=", "<figcaption"),
      requiredCssTokens = listOf("max-width", "100%", "border-radius"),
      hint = "Use inline SVG data URI or placeholder image with `alt=\"Diagram\"` and set `img { max-width: 100%; border-radius: 12px; }`.",
      solutionHtml = "<figure class=\"fig\">\n  <img alt=\"Rose vector illustration\" src=\"data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='300' height='110'><rect width='300' height='110' rx='12' fill='%23e11d48'/><text x='50%25' y='52%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-size='18' font-family='sans-serif'>Figure + Alt</text></svg>\">\n  <figcaption>Accessible responsive image wrapped inside figure.</figcaption>\n</figure>",
      solutionCss = ".fig { margin: 0; font-family: sans-serif; background: #fff; padding: 10px; border-radius: 12px; }\nimg { max-width: 100%; height: auto; border-radius: 10px; display: block; }\nfigcaption { margin-top: 6px; font-size: 12.5px; color: #475569; }"
    ),
    HtmlCssPracticeExercise(
      id = "hc_assign_04",
      number = 10,
      title = "Mini Assignment: Media Query Mobile-First Card",
      type = HtmlCssPracticeType.MINI_ASSIGNMENT,
      tech = HtmlCssTech.CSS,
      level = HtmlCssLevel.ADVANCED,
      topicTag = "Responsive Web Design",
      prompt = "Write a single-column layout by default that expands into 2 columns inside `@media (min-width: 500px)`.",
      instructions = listOf(
        "Create a `.layout` container with 2 child `.pane` boxes.",
        "Write `@media (min-width: 500px)` switching `grid-template-columns` to 2 columns."
      ),
      starterHtml = "<div class=\"layout\">\n  <div class=\"pane\">Pane 1</div>\n  <div class=\"pane\">Pane 2</div>\n</div>",
      starterCss = ".layout { display: grid; grid-template-columns: 1fr; gap: 8px; }\n.pane { background: #ffe4e6; padding: 14px; border-radius: 10px; text-align: center; font-weight: bold; }",
      requiredHtmlTokens = listOf("class=\"layout\"", "class=\"pane\""),
      requiredCssTokens = listOf("@media", "min-width", "grid-template-columns"),
      hint = "Append `@media (min-width: 500px) { .layout { grid-template-columns: 1fr 1fr; } }` at the bottom of CSS.",
      solutionHtml = "<div class=\"layout\">\n  <div class=\"pane\">Pane 1</div>\n  <div class=\"pane\">Pane 2</div>\n</div>",
      solutionCss = ".layout { display: grid; grid-template-columns: 1fr; gap: 8px; font-family: sans-serif; }\n.pane { background: #ffe4e6; color: #9f1239; padding: 14px; border-radius: 10px; text-align: center; font-weight: bold; }\n@media (min-width: 500px) { .layout { grid-template-columns: 1fr 1fr; } .pane { background: #e11d48; color: #fff; } }"
    )
  )
}
