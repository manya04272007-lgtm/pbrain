package com.example.data

import com.example.model.HtmlCssLesson
import com.example.model.HtmlCssLessonMcq
import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssLineExplanation
import com.example.model.HtmlCssTech

object HtmlLessonsPart1Data {

  val lessons: List<HtmlCssLesson> = listOf(
    HtmlCssLesson(
      id = "html_b_01",
      tech = HtmlCssTech.HTML,
      number = 1,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Foundations",
      topicName = "HTML Document Structure",
      introduction = "Every web page starts with a predictable skeleton so browsers can read metadata before drawing visible content.",
      definition = "HTML document structure is the ordered hierarchy of DOCTYPE, root <html> element, <head> metadata container, and <body> visible container.",
      detailedExplanation = "When a browser loads an .html file, it reads top-to-bottom. First it verifies the document mode via <!DOCTYPE html>, then enters <html>. Everything inside <head> configures the tab title, character encoding, and CSS links without appearing on the canvas. Everything inside <body> is rendered to the user.",
      importantPoints = listOf(
        "Always save web pages with lowercase names like index.html.",
        "Only one <html>, one <head>, and one <body> should exist per page.",
        "Indentation (2 or 4 spaces) makes nested structure readable."
      ),
      syntax = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Page Title</title>
</head>
<body>
  <!-- Visible content -->
</body>
</html>""",
      htmlCode = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>My First HTML Structure</title>
</head>
<body>
  <h1>Hello, Web!</h1>
  <p>This text lives inside the body element.</p>
</body>
</html>""",
      cssCode = """body { font-family: system-ui, sans-serif; padding: 16px; background: #fff1f2; }
h1 { color: #9f1239; margin-bottom: 6px; }
p { color: #334155; }""",
      expectedBrowserPreview = "Heading 'Hello, Web!' in dark rose followed by paragraph 'This text lives inside the body element.'",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<!DOCTYPE html>", "Tells the browser to use modern HTML5 Standards Mode."),
        HtmlCssLineExplanation("<html lang=\"en\">", "Root container; lang='en' helps screen readers pronounce English correctly."),
        HtmlCssLineExplanation("<head> ... </head>", "Holds non-visual page settings like encoding and tab title."),
        HtmlCssLineExplanation("<body> ... </body>", "Holds all headings, text, images, and links rendered on screen.")
      ),
      realWorldApplications = listOf("Every homepage (index.html)", "Landing pages", "Documentation portals"),
      commonErrors = listOf("Writing visible text inside <head> instead of <body>.", "Forgetting to close </html> or </body>."),
      practiceQuestions = listOf("Create a basic HTML5 skeleton titled 'Student Hub' with one heading and two paragraphs."),
      mcq = HtmlCssLessonMcq(
        question = "Which section of an HTML document holds content visible inside the browser viewport?",
        options = listOf("<head>", "<meta>", "<body>", "<title>"),
        correctIndex = 2,
        explanation = "Visible page elements belong inside <body>; <head> contains metadata."
      )
    ),
    HtmlCssLesson(
      id = "html_b_02",
      tech = HtmlCssTech.HTML,
      number = 2,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Foundations",
      topicName = "DOCTYPE Declaration",
      introduction = "The very first line of an HTML file prevents browsers from falling back to outdated 1990s rendering rules.",
      definition = "<!DOCTYPE html> is a document type declaration instructing browsers to parse the file in HTML5 Standards Mode rather than Quirks Mode.",
      detailedExplanation = "Without <!DOCTYPE html>, browsers trigger 'Quirks Mode' to stay compatible with broken legacy websites from the 1990s, causing inconsistent CSS box sizing and layout bugs. Unlike older HTML 4.01 DTD URLs, the HTML5 DOCTYPE is short, case-insensitive, and has no closing tag.",
      importantPoints = listOf(
        "<!DOCTYPE html> is a declaration, NOT an HTML tag.",
        "It must be placed at the very top (line 1) before <html>.",
        "It is case-insensitive, though <!DOCTYPE html> is convention."
      ),
      syntax = "<!DOCTYPE html>",
      htmlCode = """<!DOCTYPE html>
<html lang="en">
<head><title>Standards Mode</title></head>
<body>
  <div class="box">Consistent HTML5 Box Sizing</div>
</body>
</html>""",
      cssCode = ".box { width: 220px; padding: 14px; border: 2px solid #e11d48; border-radius: 10px; background: #fff; font-family: sans-serif; }",
      expectedBrowserPreview = "A clean bordered box labeled 'Consistent HTML5 Box Sizing' rendered using modern box sizing.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<!DOCTYPE html>", "Activates HTML5 Standards Mode on line 1."),
        HtmlCssLineExplanation("<div class=\"box\">", "Renders accurately with standard padding and border dimensions.")
      ),
      realWorldApplications = listOf("Preventing CSS layout shifts across Chrome/Firefox/Safari", "Starter boilerplate"),
      commonErrors = listOf("Placing comments or spaces or HTML tags before <!DOCTYPE html>.", "Using old HTML4 long URL DOCTYPEs needlessly."),
      practiceQuestions = listOf("Verify why removing <!DOCTYPE html> changes table/box behavior in browsers."),
      mcq = HtmlCssLessonMcq(
        question = "What happens if <!DOCTYPE html> is omitted from an HTML document?",
        options = listOf("The file will not open at all", "Browsers may render in Quirks Mode", "CSS stops loading completely", "HTML tags become case-sensitive"),
        correctIndex = 1,
        explanation = "Omitting DOCTYPE can switch browsers into Quirks Mode, distorting older box-model and CSS layouts."
      )
    ),
    HtmlCssLesson(
      id = "html_b_03",
      tech = HtmlCssTech.HTML,
      number = 3,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Core Shell",
      topicName = "html, head, title, and body",
      introduction = "These four core structural tags divide a document into root container, page configuration, tab name, and visible page.",
      definition = "<html> wraps the entire page, <head> stores metadata, <title> sets the browser tab and bookmark name, and <body> holds visible UI.",
      detailedExplanation = "Think of <html> as the envelope, <head> as the shipping label and instructions, <title> as the headline on the browser tab & Google search result, and <body> as the actual letter inside.",
      importantPoints = listOf(
        "<title> appears on browser tabs, history, and SEO search results — not inside the page canvas.",
        "<html lang=\"en\"> improves translation tools and screen reader pronunciation.",
        "Scripts, <meta>, and CSS <link> tags belong in <head>."
      ),
      syntax = """<html lang="en">
  <head>
    <title>Tab Name</title>
  </head>
  <body>
    <main>Visible UI</main>
  </body>
</html>""",
      htmlCode = """<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Pbrain Portal</title>
</head>
<body>
  <header><h2>Pbrain Learning Portal</h2></header>
  <p>The tab title above says 'Pbrain Portal', while this text renders inside body.</p>
</body>
</html>""",
      cssCode = "body { font-family: sans-serif; padding: 16px; } h2 { color: #be123c; }",
      expectedBrowserPreview = "Bold heading 'Pbrain Learning Portal' and explanatory paragraph explaining <title> vs <body>.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<meta charset=\"UTF-8\">", "Supports emojis, math symbols, and international languages."),
        HtmlCssLineExplanation("<title>Pbrain Portal</title>", "Names the page for browser tabs and search engines."),
        HtmlCssLineExplanation("<body>", "Starts the renderable document region.")
      ),
      realWorldApplications = listOf("SEO search snippets", "Multi-language accessibility with lang attribute"),
      commonErrors = listOf("Omitting <title> which fails HTML validation.", "Putting <h1> inside <head>."),
      practiceQuestions = listOf("Write a valid page setting lang=\"en\" and UTF-8 charset."),
      mcq = HtmlCssLessonMcq(
        question = "Where does the text inside <title>...</title> normally appear in a browser?",
        options = listOf("As the largest heading on the page", "In the browser tab and search result title", "In the page footer", "Only inside developer console"),
        correctIndex = 1,
        explanation = "<title> defines the browser tab caption, bookmark name, and search engine result title."
      )
    ),
    HtmlCssLesson(
      id = "html_b_04",
      tech = HtmlCssTech.HTML,
      number = 4,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Typography",
      topicName = "Headings (h1 to h6)",
      introduction = "Headings organize content into a clear outline from main page title down to minor subsections.",
      definition = "HTML provides six heading levels from <h1> (most important/largest) to <h6> (least important/smallest).",
      detailedExplanation = "Search engines and screen readers scan <h1>–<h6> to understand your page hierarchy. Best practice uses a single main <h1> per page, followed sequentially by <h2> for major sections and <h3> for subsections without skipping levels.",
      importantPoints = listOf(
        "Use headings for document outline, never just to make random text big (use CSS font-size for that).",
        "Avoid skipping from <h1> straight to <h4>.",
        "Each <h1>–<h6> element is a block-level element by default."
      ),
      syntax = "<h1>Main Title</h1>\n<h2>Section</h2>\n<h3>Sub-section</h3>",
      htmlCode = """<h1>Course Syllabus</h1>
<h2>Unit 1: HTML Basics</h2>
<h3>Lesson 1.1: Tags</h3>
<h4>Quick Tip</h4>
<h5>Footnote</h5>
<h6>Archive Note</h6>""",
      cssCode = "body { font-family: sans-serif; padding: 12px; color: #0f172a; } h1 { color: #e11d48; margin: 4px 0; } h2,h3,h4,h5,h6 { margin: 6px 0; }",
      expectedBrowserPreview = "Six descending heading sizes from large rose 'Course Syllabus' down to tiny 'Archive Note'.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<h1>Course Syllabus</h1>", "Top-level document heading."),
        HtmlCssLineExplanation("<h2>Unit 1: HTML Basics</h2>", "Major chapter inside the syllabus."),
        HtmlCssLineExplanation("<h6>Archive Note</h6>", "Smallest built-in HTML heading level.")
      ),
      realWorldApplications = listOf("Blog article outlines", "Documentation sidebar tables of contents", "Accessibility landmarks"),
      commonErrors = listOf("Using <h3> just for small bold labels instead of CSS.", "Having five <h1> tags on one article."),
      practiceQuestions = listOf("Create a resume outline using <h1> for name, <h2> for Education/Skills, and <h3> for degrees."),
      mcq = HtmlCssLessonMcq(
        question = "Which heading tag represents the highest importance and largest default size?",
        options = listOf("<h6>", "<header>", "<h1>", "<head>"),
        correctIndex = 2,
        explanation = "<h1> is the primary top-level heading; <h6> is the smallest."
      )
    ),
    HtmlCssLesson(
      id = "html_b_05",
      tech = HtmlCssTech.HTML,
      number = 5,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Typography",
      topicName = "Paragraphs (<p>)",
      introduction = "Paragraph tags group readable sentences into blocks separated automatically with vertical whitespace.",
      definition = "The <p> element represents a paragraph of text and renders as a block element with top and bottom default margins.",
      detailedExplanation = "HTML collapses multiple spaces, tabs, and plain keyboard Enter newlines inside source code into a single space when rendered. Using separate <p> elements is the proper semantic way to separate paragraphs rather than pressing Enter in source code.",
      importantPoints = listOf(
        "Browsers collapse extra spaces and newlines in HTML text (whitespace collapsing).",
        "Each <p> automatically starts on a new line.",
        "Never place block elements like <div> or <ul> inside a <p> tag."
      ),
      syntax = "<p>First paragraph.</p>\n<p>Second paragraph.</p>",
      htmlCode = """<article>
  <h2>Why Learn HTML?</h2>
  <p>HTML forms the backbone of every page you visit online.</p>
  <p>Extra   spaces    and line breaks inside code collapse to one space here.</p>
</article>""",
      cssCode = "article { font-family: sans-serif; background: #fff; padding: 14px; border-radius: 12px; border: 1px solid #e2e8f0; } p { line-height: 1.6; color: #334155; }",
      expectedBrowserPreview = "Card with heading and two neatly spaced paragraphs where extra code spaces collapse cleanly.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<p>...</p>", "Creates a block paragraph with comfortable top/bottom margin."),
        HtmlCssLineExplanation("Extra   spaces", "Normalized by browser into single spaces.")
      ),
      realWorldApplications = listOf("News articles", "Product descriptions", "FAQ answers"),
      commonErrors = listOf("Nesting <p> inside <p>.", "Expecting plain Enter keystrokes inside source code to create new lines."),
      practiceQuestions = listOf("Write three <p> blocks describing your favorite hobby and style line-height to 1.6."),
      mcq = HtmlCssLessonMcq(
        question = "How do browsers handle 5 consecutive spaces typed inside a <p> tag?",
        options = listOf("Display all 5 spaces literally", "Show an HTML syntax error", "Collapse them into a single space", "Convert them into a tab"),
        correctIndex = 2,
        explanation = "HTML whitespace collapsing converts consecutive spaces and newlines into a single space."
      )
    ),
    HtmlCssLesson(
      id = "html_b_06",
      tech = HtmlCssTech.HTML,
      number = 6,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Typography",
      topicName = "Line Breaks (<br>)",
      introduction = "Sometimes you want to move to the next line without starting a brand-new spaced paragraph — like in poems or postal addresses.",
      definition = "The <br> (Break) void element inserts a single line break inside text without creating a new block margin.",
      detailedExplanation = "Use <br> sparingly only where line breaks are genuinely part of the content (poetry stanzas, street addresses). Never stack <br><br><br> just to push elements apart vertically — use CSS margin or padding instead.",
      importantPoints = listOf(
        "<br> is an empty (void) element with NO closing </br> tag.",
        "Ideal for postal addresses and poetry lines.",
        "Avoid using multiple <br> tags as spacing hacks."
      ),
      syntax = "Line One<br>\nLine Two",
      htmlCode = """<address class="card">
  <strong>Pbrain Campus Lab</strong><br>
  42 Innovation Street,<br>
  Bengaluru 560001<br>
  India
</address>""",
      cssCode = ".card { font-style: normal; font-family: sans-serif; padding: 14px; border-left: 4px solid #e11d48; background: #fff1f2; border-radius: 8px; line-height: 1.7; }",
      expectedBrowserPreview = "Rose-tinted address block displaying 4 stacked lines cleanly without big paragraph gaps.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<address>", "Semantic container for contact/location details."),
        HtmlCssLineExplanation("<br>", "Forces the city, PIN code, and country onto separate lines.")
      ),
      realWorldApplications = listOf("Footer mailing addresses", "Song lyrics and poetry formatting"),
      commonErrors = listOf("Writing </br> closing tag.", "Using <br><br> instead of proper <p> or CSS margin."),
      practiceQuestions = listOf("Format a 4-line haiku poem inside a single <p> using <br> tags."),
      mcq = HtmlCssLessonMcq(
        question = "Which statement about <br> in HTML5 is true?",
        options = listOf("It requires a closing </br> tag", "It is a void element that needs no closing tag", "It draws a visible horizontal line", "It only works inside <h1>"),
        correctIndex = 1,
        explanation = "<br> is an empty/void element for single line breaks and does not use a closing tag."
      )
    ),
    HtmlCssLesson(
      id = "html_b_07",
      tech = HtmlCssTech.HTML,
      number = 7,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Typography",
      topicName = "Horizontal Lines (<hr>)",
      introduction = "Long articles often shift from one topic or scene to another and benefit from a visual divider.",
      definition = "The <hr> (Horizontal Rule) void element represents a thematic break between paragraph-level sections and renders a horizontal divider line.",
      detailedExplanation = "In modern HTML5, <hr> is not merely decorative — it signals a thematic shift in content (such as switching scenes in a story or topics in a guide). You can style <hr> with CSS border/height/gradient rules.",
      importantPoints = listOf(
        "<hr> is a self-contained void element (no closing tag).",
        "Default browser rule can be restyled via CSS border: none; height: 2px;.",
        "Represents a thematic break, not merely a box border."
      ),
      syntax = "<p>Topic A</p>\n<hr>\n<p>Topic B</p>",
      htmlCode = """<section class="panel">
  <h3>Morning Agenda</h3>
  <p>HTML Structure & Semantic Tags</p>
  <hr class="divider">
  <h3>Afternoon Lab</h3>
  <p>Styling Cards with CSS Flexbox</p>
</section>""",
      cssCode = ".panel { font-family: sans-serif; padding: 14px; background: #fff; border-radius: 12px; } .divider { border: none; height: 2px; background: linear-gradient(to right, #e11d48, #fbcfe8); margin: 12px 0; }",
      expectedBrowserPreview = "Morning Agenda text separated by a gradient rose divider bar from Afternoon Lab.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<hr class=\"divider\">", "Marks the thematic switch between Morning and Afternoon sessions."),
        HtmlCssLineExplanation("border: none; height: 2px;", "Replaces the default 3D gray browser border with a crisp modern line.")
      ),
      realWorldApplications = listOf("Article section dividers", "Login form separators ('or continue with')", "Receipt summaries"),
      commonErrors = listOf("Writing <hr></hr>.", "Forgetting border: none when customizing <hr> background color."),
      practiceQuestions = listOf("Build a profile card with a custom dashed <hr> separating bio from skills."),
      mcq = HtmlCssLessonMcq(
        question = "What semantic meaning does <hr> carry in HTML5?",
        options = listOf("Header row", "Hyperlink reference", "Thematic break between content sections", "Highlight region"),
        correctIndex = 2,
        explanation = "<hr> stands for Horizontal Rule and signifies a thematic break or topic shift."
      )
    ),
    HtmlCssLesson(
      id = "html_b_08",
      tech = HtmlCssTech.HTML,
      number = 8,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Typography",
      topicName = "Text Formatting Tags",
      introduction = "Inline formatting tags highlight importance, emphasis, code snippets, deleted prices, and chemical formulas.",
      definition = "HTML text formatting tags wrap inline phrases to communicate semantic emphasis (<strong>, <em>, <mark>) or typographic notation (<code>, <sub>, <sup>, <del>).",
      detailedExplanation = "Prefer <strong> over <b> when content is genuinely important (screen readers stress it). Prefer <em> over <i> for vocal emphasis. Use <sup> for exponents like x² and <sub> for chemical formulas like H₂O.",
      importantPoints = listOf(
        "<strong> = strong importance (bold); <b> = stylistic bold without extra importance.",
        "<em> = stressed emphasis (italic); <i> = technical term / voice / icon.",
        "<mark> highlights search matches in yellow; <del> shows strikethrough edits; <small> holds copyright/fine print."
      ),
      syntax = "<strong>Important</strong> <em>Emphasized</em> <mark>Note</mark> H<sub>2</sub>O x<sup>2</sup>",
      htmlCode = """<div class="box">
  <p><strong>Deadline:</strong> Submit before <mark>Friday 5 PM</mark>.</p>
  <p>Water formula is H<sub>2</sub>O and area formula uses r<sup>2</sup>.</p>
  <p>Old price: <del>$99</del> <strong>Now $49</strong> | Command: <code>npm run build</code></p>
</div>""",
      cssCode = ".box { font-family: sans-serif; line-height: 1.7; padding: 14px; background: #fff; border-radius: 12px; } code { background: #f1f5f9; padding: 2px 6px; border-radius: 4px; color: #be123c; }",
      expectedBrowserPreview = "Bold deadline with yellow highlighted time, H2O subscript, r2 superscript, crossed-out $99, and styled code pill.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<mark>Friday 5 PM</mark>", "Draws highlighted marker attention."),
        HtmlCssLineExplanation("H<sub>2</sub>O", "Lowers '2' slightly below baseline."),
        HtmlCssLineExplanation("r<sup>2</sup>", "Raises '2' as an exponent.")
      ),
      realWorldApplications = listOf("E-commerce discount tags (<del>)", "Scientific papers (<sub>/<sup>)", "Developer docs (<code>)"),
      commonErrors = listOf("Using <b>/<i> everywhere when <strong>/<em> improve screen-reader clarity."),
      practiceQuestions = listOf("Display Einstein's formula E = mc² and glucose C₆H₁₂O₆ using proper formatting tags."),
      mcq = HtmlCssLessonMcq(
        question = "Which HTML tag produces subscript text such as the '2' in CO₂?",
        options = listOf("<sup>", "<subt>", "<sub>", "<small>"),
        correctIndex = 2,
        explanation = "<sub> renders subscript text below the baseline; <sup> renders superscript above."
      )
    ),
    HtmlCssLesson(
      id = "html_b_09",
      tech = HtmlCssTech.HTML,
      number = 9,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Clean Markup",
      topicName = "HTML Comments",
      introduction = "Developer notes inside source code help teams understand sections without cluttering the user's screen.",
      definition = "HTML comments are wrapped between <!-- and --> and are completely ignored when the browser renders visible content.",
      detailedExplanation = "Comments work across single or multiple lines. You can also temporarily wrap markup in <!-- ... --> to hide a section during debugging. Warning: anyone can click 'View Page Source', so never place passwords or secrets inside HTML comments!",
      importantPoints = listOf(
        "Starts with <!-- and ends with -->.",
        "Comments cannot be nested inside another comment.",
        "Visible to anyone viewing page source — never store secrets there."
      ),
      syntax = "<!-- Single-line comment -->\n<!--\n  Multi-line comment\n-->",
      htmlCode = """<!-- Hero section begins -->
<div class="banner">
  <h2>Clean, Readable Code</h2>
  <!-- <p>Hidden draft note not shown to visitors</p> -->
  <p>Only active elements appear in the live preview.</p>
</div>""",
      cssCode = ".banner { font-family: sans-serif; padding: 14px; background: #fff1f2; border-radius: 10px; } h2 { margin-top: 0; color: #9f1239; }",
      expectedBrowserPreview = "Banner showing 'Clean, Readable Code' and 'Only active elements appear...'; commented line is invisible.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<!-- Hero section begins -->", "Documents markup boundaries for teammates."),
        HtmlCssLineExplanation("<!-- <p>Hidden draft...</p> -->", "Temporarily disables an element without deleting it.")
      ),
      realWorldApplications = listOf("Section markers in templates", "Debugging broken sections", "TODO reminders"),
      commonErrors = listOf("Placing '--' inside comment text.", "Nesting <!-- a <!-- b --> --> which breaks early."),
      practiceQuestions = listOf("Add section comments around Header, Main, and Footer blocks in a template."),
      mcq = HtmlCssLessonMcq(
        question = "What is the correct syntax for an HTML comment?",
        options = listOf("// comment", "/* comment */", "<!-- comment -->", "# comment"),
        correctIndex = 2,
        explanation = "HTML uses <!-- ... -->; // and /* */ belong to CSS/JS, and # to Python/shell."
      )
    ),
    HtmlCssLesson(
      id = "html_b_10",
      tech = HtmlCssTech.HTML,
      number = 10,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Navigation",
      topicName = "Links (<a> Anchor Tag)",
      introduction = "Links are what turn isolated files into the interconnected 'World Wide Web'.",
      definition = "The <a> (Anchor) element creates hyperlinks to external URLs, internal pages, page sections (#id), email (mailto:), or phone numbers (tel:).",
      detailedExplanation = "The mandatory href (Hypertext Reference) attribute sets the destination. Add target=\"_blank\" with rel=\"noopener noreferrer\" when opening external sites in a new tab to protect against tab-nabbing security risks.",
      importantPoints = listOf(
        "Absolute URLs include https://...; Relative URLs point locally like about.html or #contact.",
        "Always pair target=\"_blank\" with rel=\"noopener noreferrer\".",
        "Make link text descriptive ('Read Java Guide') instead of vague ('Click here')."
      ),
      syntax = "<a href=\"https://example.com\" target=\"_blank\" rel=\"noopener noreferrer\">Visit Site</a>",
      htmlCode = """<nav class="links">
  <a href="#features">Jump to Features</a>
  <a href="mailto:hello@pbrain.edu">Email Support</a>
  <a class="btn-link" href="#syllabus">Browse Syllabus</a>
</nav>
<section id="features" style="margin-top:16px;">
  <h3>Features Section</h3>
  <p>Anchor links with #id scroll directly here.</p>
</section>""",
      cssCode = ".links { display: flex; gap: 10px; flex-wrap: wrap; font-family: sans-serif; } a { color: #e11d48; font-weight: 600; } .btn-link { background: #e11d48; color: #fff; padding: 6px 12px; border-radius: 8px; text-decoration: none; }",
      expectedBrowserPreview = "Row containing two underlined rose links and a styled solid rose pill button link above a Features block.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("href=\"#features\"", "Scrolls to the element having id='features'."),
        HtmlCssLineExplanation("href=\"mailto:...\"", "Opens the user's default mail composer.")
      ),
      realWorldApplications = listOf("Top navbars", "Call-to-action buttons", "Table of contents jump links"),
      commonErrors = listOf("Using 'src' instead of 'href' on <a>.", "Omitting https:// on external website links."),
      practiceQuestions = listOf("Create a mini navbar with Home, About, Contact (#contact), and an email link."),
      mcq = HtmlCssLessonMcq(
        question = "Which attribute specifies the destination URL of an <a> hyperlink?",
        options = listOf("src", "link", "href", "url"),
        correctIndex = 2,
        explanation = "Anchor tags require href (Hypertext Reference) to point to a destination."
      )
    ),
    HtmlCssLesson(
      id = "html_b_11",
      tech = HtmlCssTech.HTML,
      number = 11,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Media",
      topicName = "Images (<img>)",
      introduction = "Visuals communicate faster than text alone, and HTML embeds images natively with the void <img> tag.",
      definition = "The <img> element embeds an image using src (source path/URL) and alt (alternative text description).",
      detailedExplanation = "Always provide meaningful alt text so visually impaired users on screen readers and browsers when images fail to load know what the image depicts. Set width/height or CSS aspect-ratio to prevent page layout jump while images load.",
      importantPoints = listOf(
        "<img> is a void element (no closing </img> tag).",
        "alt attribute is essential for accessibility, SEO, and fallback display.",
        "Use loading=\"lazy\" on below-the-fold images to boost page speed."
      ),
      syntax = "<img src=\"photo.jpg\" alt=\"Sunset over lake\" width=\"320\" height=\"200\" loading=\"lazy\">",
      htmlCode = """<div class="gallery-item">
  <img src="data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='300' height='140'><rect width='300' height='140' rx='14' fill='%23e11d48'/><text x='50%25' y='52%25' dominant-baseline='middle' text-anchor='middle' fill='white' font-size='20' font-family='sans-serif'>HTML5 Visual Card</text></svg>"
       alt="Rose banner displaying HTML5 Visual Card">
  <p>Every image should carry descriptive <code>alt</code> text.</p>
</div>""",
      cssCode = ".gallery-item { font-family: sans-serif; max-width: 320px; } .gallery-item img { width: 100%; height: auto; border-radius: 12px; display: block; }",
      expectedBrowserPreview = "Rounded rose SVG banner image labeled 'HTML5 Visual Card' with a caption below.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("src=\"data:image/svg+xml...\"", "Provides the image file or inline data URI."),
        HtmlCssLineExplanation("alt=\"Rose banner...\"", "Accessible fallback text read by screen readers.")
      ),
      realWorldApplications = listOf("Profile avatars", "E-commerce product thumbnails", "Hero banners"),
      commonErrors = listOf("Using 'href' instead of 'src' on <img>.", "Leaving out the alt attribute."),
      practiceQuestions = listOf("Render a circular profile avatar using <img> + border-radius: 50%."),
      mcq = HtmlCssLessonMcq(
        question = "Why is the 'alt' attribute important on an <img> element?",
        options = listOf("It sets image animation speed", "It describes the image for screen readers and broken-image fallback", "It makes the image clickable", "It compresses the image file"),
        correctIndex = 1,
        explanation = "Alternative text provides accessibility for screen readers, SEO context, and fallback text if the image fails to load."
      )
    ),
    HtmlCssLesson(
      id = "html_b_12",
      tech = HtmlCssTech.HTML,
      number = 12,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Grouping",
      topicName = "Lists (<ul>, <ol>, <dl>)",
      introduction = "Navigation menus, recipe steps, bullet points, and glossaries all rely on semantic HTML lists.",
      definition = "HTML supports Unordered Lists (<ul> bullets), Ordered Lists (<ol> numbers/letters), and Description Lists (<dl> term/definition pairs).",
      detailedExplanation = "Inside <ul> and <ol>, direct children must be <li> (List Item) tags. You can nest lists inside an <li> to create submenus or multi-level outlines. Description lists pair <dt> (term) with <dd> (description).",
      importantPoints = listOf(
        "<ul> shows bullet points; ideal for navbars and feature bullets.",
        "<ol> supports type='1|A|a|I|i' and start='5' attributes for numbered steps.",
        "Only place <li> elements directly inside <ul> or <ol>."
      ),
      syntax = "<ul><li>Bullet</li></ul>\n<ol><li>Step 1</li></ol>\n<dl><dt>HTML</dt><dd>Markup</dd></dl>",
      htmlCode = """<div class="lists">
  <h4>Frontend Stack (Unordered)</h4>
  <ul>
    <li>HTML5 Semantics</li>
    <li>CSS Flexbox & Grid</li>
  </ul>
  <h4>Steps to Build (Ordered)</h4>
  <ol>
    <li>Draft structure</li>
    <li>Style layout</li>
  </ol>
  <dl>
    <dt><strong>DOM</strong></dt>
    <dd>Document Object Model tree created by the browser.</dd>
  </dl>
</div>""",
      cssCode = ".lists { font-family: sans-serif; background: #fff; padding: 14px; border-radius: 12px; } ul, ol { padding-left: 20px; } h4 { color: #9f1239; margin: 8px 0 4px; }",
      expectedBrowserPreview = "Bulleted Frontend Stack list, numbered Steps list, and bold DOM term with indented definition.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<ul> / <li>", "Creates a bulleted unordered list."),
        HtmlCssLineExplanation("<ol> / <li>", "Auto-numbers sequence items cleanly."),
        HtmlCssLineExplanation("<dl> / <dt> / <dd>", "Renders term-and-definition glossary pairs.")
      ),
      realWorldApplications = listOf("Navigation bars", "Step-by-step instructions", "FAQ glossaries"),
      commonErrors = listOf("Putting <h3> or <p> directly inside <ul> without wrapping in <li>."),
      practiceQuestions = listOf("Create a nested <ul> showing 2 main subjects and 2 subtopics each."),
      mcq = HtmlCssLessonMcq(
        question = "Which HTML tag pair creates a numbered list by default?",
        options = listOf("<ul> and <li>", "<ol> and <li>", "<dl> and <dt>", "<list> and <item>"),
        correctIndex = 1,
        explanation = "<ol> stands for Ordered List and renders numbered items using <li>."
      )
    ),
    HtmlCssLesson(
      id = "html_b_13",
      tech = HtmlCssTech.HTML,
      number = 13,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Structured Data",
      topicName = "Tables (<table>)",
      introduction = "Schedules, price matrices, and scoreboards belong inside semantic HTML tables — never use tables for whole page layout.",
      definition = "HTML tables arrange tabular data into rows (<tr>), header cells (<th>), and data cells (<td>) inside <table>.",
      detailedExplanation = "Organize large tables semantically with <caption> (title), <thead> (column headings), <tbody> (main records), and <tfoot> (totals). Use colspan and rowspan attributes when a cell stretches across multiple columns or rows.",
      importantPoints = listOf(
        "Use <th> with scope='col' or scope='row' for screen-reader navigation.",
        "Style crisp single lines using CSS border-collapse: collapse;.",
        "Use Flexbox/Grid for page layouts — keep <table> strictly for tabular data."
      ),
      syntax = """<table>
  <thead><tr><th>Item</th><th>Score</th></tr></thead>
  <tbody><tr><td>HTML</td><td>98%</td></tr></tbody>
</table>""",
      htmlCode = """<table>
  <caption>Student Marks Summary</caption>
  <thead>
    <tr><th>Subject</th><th>Grade</th><th>Score</th></tr>
  </thead>
  <tbody>
    <tr><td>HTML5</td><td>A+</td><td>96</td></tr>
    <tr><td>CSS3</td><td>A</td><td>92</td></tr>
  </tbody>
  <tfoot>
    <tr><td colspan="2"><strong>Average</strong></td><td><strong>94</strong></td></tr>
  </tfoot>
</table>""",
      cssCode = "table { width: 100%; border-collapse: collapse; font-family: sans-serif; background: #fff; } caption { font-weight: bold; margin-bottom: 8px; color: #9f1239; } th, td { border: 1px solid #fecdd3; padding: 8px; text-align: left; } thead { background: #ffe4e6; }",
      expectedBrowserPreview = "Clean bordered 3-column grade table with rose header row and merged 'Average: 94' footer.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("<thead> / <tbody> / <tfoot>", "Groups header, body rows, and summary footer semantically."),
        HtmlCssLineExplanation("<td colspan=\"2\">", "Merges Subject and Grade columns for the Average label.")
      ),
      realWorldApplications = listOf("Timetables", "Pricing plans", "Analytics reports"),
      commonErrors = listOf("Forgetting border-collapse: collapse leaving ugly double borders.", "Miscounting colspan widths."),
      practiceQuestions = listOf("Build a weekly class schedule table using rowspan for a 2-hour lab session."),
      mcq = HtmlCssLessonMcq(
        question = "Which attribute merges a table cell horizontally across multiple columns?",
        options = listOf("rowspan", "colspan", "mergecols", "cellspan"),
        correctIndex = 1,
        explanation = "colspan spans a cell horizontally across columns; rowspan spans vertically across rows."
      )
    ),
    HtmlCssLesson(
      id = "html_b_14",
      tech = HtmlCssTech.HTML,
      number = 14,
      level = HtmlCssLevel.BEGINNER,
      sectionTag = "HTML Beginner • Core Mechanics",
      topicName = "HTML Attributes",
      introduction = "Attributes act like configuration switches attached to opening tags to define IDs, classes, links, tooltips, and accessibility hints.",
      definition = "HTML attributes provide extra metadata or behavior to elements using name=\"value\" pairs inside the opening tag.",
      detailedExplanation = "Global attributes (id, class, title, hidden, data-*, lang, tabindex) work on virtually any HTML tag. Element-specific attributes (href on <a>, src/alt on <img>, type/placeholder/required on <input>) customize specialized controls.",
      importantPoints = listOf(
        "id must be unique on the entire page; class can be reused across many elements.",
        "Boolean attributes like disabled, required, or checked work simply by being present.",
        "Always write attribute names in lowercase and wrap values in double quotes."
      ),
      syntax = "<button id=\"save-btn\" class=\"primary-btn\" title=\"Save changes\" type=\"button\">Save</button>",
      htmlCode = """<div class="box" data-module="html-basics">
  <h3 id="attr-title" title="Hover tooltip text">Global vs Specific Attributes</h3>
  <p class="note">Shared class styling applies cleanly to matching paragraphs.</p>
  <button type="button" disabled title="Example disabled button">Disabled Action</button>
</div>""",
      cssCode = ".box { font-family: sans-serif; padding: 14px; background: #fff; border-radius: 12px; } #attr-title { color: #e11d48; margin-top: 0; } .note { color: #475569; } button[disabled] { opacity: 0.55; padding: 8px 12px; border-radius: 8px; }",
      expectedBrowserPreview = "Card with rose heading, styled paragraph, and dimmed disabled button.",
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("data-module=\"html-basics\"", "Custom data-* attribute storing metadata cleanly."),
        HtmlCssLineExplanation("id=\"attr-title\"", "Unique identifier targeted by #attr-title in CSS or #attr-title links."),
        HtmlCssLineExplanation("disabled", "Boolean attribute disabling interaction.")
      ),
      realWorldApplications = listOf("Targeting styles with class", "Anchor jumps with id", "Accessibility aria-* metadata"),
      commonErrors = listOf("Giving two elements the same id.", "Placing attributes inside closing tags like </p class='a'>."),
      practiceQuestions = listOf("Create two buttons: one enabled primary action and one using the boolean disabled attribute."),
      mcq = HtmlCssLessonMcq(
        question = "Which attribute should stay unique to a single element on a web page?",
        options = listOf("class", "style", "id", "title"),
        correctIndex = 2,
        explanation = "An id uniquely identifies one element on a page, whereas class can be shared by many elements."
      )
    )
  )
}
