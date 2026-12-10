package com.example.data

import com.example.model.CssInclusionTypeInfo
import com.example.model.HtmlCssInfoTopic
import com.example.model.HtmlCssOverviewInfo
import com.example.model.HtmlCssVersionEntry
import com.example.model.WebTrioComparisonRow

object HtmlCssOverviewData {

  val info = HtmlCssOverviewInfo(
    htmlHistoryTopics = listOf(
      HtmlCssInfoTopic(
        id = "html_what",
        title = "What is HTML & Full Form",
        summary = "HTML stands for HyperText Markup Language. It is the standard markup language used to structure content on the World Wide Web.",
        bulletPoints = listOf(
          "HyperText means text that contains clickable links (hyperlinks) connecting one web document to another.",
          "Markup Language means you wrap plain text inside angle-bracket tags like <h1> or <p> to give meaning and structure.",
          "HTML is NOT a programming language (it does not have loops or if-statements); it is a declarative document structure language."
        )
      ),
      HtmlCssInfoTopic(
        id = "html_creator",
        title = "Tim Berners-Lee & Why HTML Was Created (CERN, 1989-1991)",
        summary = "British computer scientist Sir Tim Berners-Lee created HTML at CERN (European Organization for Nuclear Research) in Switzerland.",
        bulletPoints = listOf(
          "Problem in 1989: Scientists at CERN worked on incompatible computers and needed an easy way to share research papers across networks.",
          "Solution: Tim Berners-Lee invented three pillars of the Web — HTTP (transfer protocol), URL (web addresses), and HTML (document markup).",
          "In late 1991, he published the first public specification 'HTML Tags' containing just 18 simple tags like <title>, <p>, <h1>..<h6>, and <a>."
        )
      ),
      HtmlCssInfoTopic(
        id = "html_whatwg",
        title = "Current HTML Standard (WHATWG Living Standard) & HTML vs HTML5",
        summary = "Since May 2019, W3C and WHATWG agreed on a single continually updated 'HTML Living Standard' maintained by WHATWG.",
        bulletPoints = listOf(
          "WHATWG stands for Web Hypertext Application Technology Working Group (founded by browser makers Apple, Mozilla, and Opera in 2004).",
          "HTML vs HTML5: Classic HTML (up to HTML 4.01) lacked native audio/video, relied on plugins like Flash, used verbose DOCTYPEs, and overused <div> tags.",
          "HTML5 introduced <!DOCTYPE html>, native <video>/<audio>/<canvas>/<svg>, semantic tags (<header>, <nav>, <main>, <article>, <footer>), smart form types, and web storage.",
          "Importance: Every website, web app, email template, and hybrid mobile view depends on HTML as its foundational skeleton."
        )
      )
    ),
    htmlVersionsTimeline = listOf(
      HtmlCssVersionEntry("HTML 1.0", "1991-1993", "Tim Berners-Lee", "First informal draft of 18 tags supporting headings, paragraphs, lists, and hypertext links."),
      HtmlCssVersionEntry("HTML 2.0", "1995", "IETF", "First official standard (RFC 1866); added interactive forms (<form>, <input>) and image embedding."),
      HtmlCssVersionEntry("HTML 3.2", "1997", "W3C", "Standardized tables, applets, text flow around images, and early font styling tags (later deprecated)."),
      HtmlCssVersionEntry("HTML 4.01", "1999", "W3C", "Separated presentation into CSS, added Strict/Transitional/Frameset modes, and dominated the 2000s."),
      HtmlCssVersionEntry("XHTML 1.0", "2000", "W3C", "Reformulated HTML 4.01 using strict XML syntax rules (all lowercase tags, mandatory closing tags and quoted attributes)."),
      HtmlCssVersionEntry("HTML5", "2014", "W3C & WHATWG", "Landmark release adding semantic tags, native <audio>/<video>, <canvas>, <svg>, localStorage, and simple <!DOCTYPE html>."),
      HtmlCssVersionEntry("HTML Living Standard", "Present", "WHATWG", "Continuously evolved standard (no version numbers like HTML6); browsers ship modern features like <dialog>, popover, and loading='lazy'.")
    ),
    htmlIntroTopics = listOf(
      HtmlCssInfoTopic(
        id = "html_browser_page_site",
        title = "How HTML Works: Browser, Web Page, Website & Document",
        summary = "Your browser downloads an .html file, parses its tags into a tree called the DOM (Document Object Model), and paints visual UI on screen.",
        bulletPoints = listOf(
          "Web Browser: Software like Chrome, Firefox, Safari, or Edge that reads HTML/CSS/JS and renders visual web pages.",
          "Web Page: A single HTML document (such as about.html) displayed in a browser tab.",
          "Website: A collection of connected web pages hosted under one domain name (such as pbrain.edu/index.html, /courses.html).",
          "HTML Document: Plain text saved with .html or .htm extension starting with <!DOCTYPE html>."
        )
      ),
      HtmlCssInfoTopic(
        id = "html_elements_tags_attrs",
        title = "Elements, Opening/Closing Tags, Attributes & Empty Elements",
        summary = "Every piece of content on a page is built from HTML elements written with tags and optional attributes.",
        bulletPoints = listOf(
          "Opening & Closing Tags: Most elements wrap content, e.g. <p>Hello</p>, where <p> opens and </p> closes.",
          "HTML Element = Opening Tag + Content + Closing Tag (for example, <a href=\"https://example.com\">Visit</a>).",
          "HTML Attributes: Extra name=\"value\" settings inside the opening tag, like href, src, alt, id, class, title, and lang.",
          "Empty (Void) Elements: Elements with no content or closing tag, such as <br>, <hr>, <img>, <input>, <meta>, and <link>."
        )
      ),
      HtmlCssInfoTopic(
        id = "html_nesting_block_semantic",
        title = "Nesting, Comments, Block vs Inline & Semantic Elements",
        summary = "Properly nested and semantic HTML makes websites easier to style, accessible for screen readers, and better ranked by search engines.",
        bulletPoints = listOf(
          "Nesting Elements: Tags opened inside another tag must close in reverse order: <p><strong>Bold</strong></p> (never overlapping).",
          "HTML Comments: Written as <!-- note for developers -->; browsers ignore comments when rendering.",
          "Block-Level Elements (<p>, <h1>, <div>, <section>, <ul>): Start on a new line and stretch the full available width.",
          "Inline Elements (<span>, <a>, <strong>, <em>, <img>): Sit side-by-side inside text lines and only take the width of their content.",
          "Semantic Elements (<header>, <nav>, <main>, <article>, <aside>, <footer>) clearly describe meaning; Non-Semantic (<div>, <span>) have no inherent meaning."
        )
      )
    ),
    cssHistoryTopics = listOf(
      HtmlCssInfoTopic(
        id = "css_what",
        title = "What is CSS, Full Form & Who Created It",
        summary = "CSS stands for Cascading Style Sheets. It controls colors, fonts, spacing, responsive grids, animations, and visual presentation.",
        bulletPoints = listOf(
          "Proposed on October 10, 1994 by Håkon Wium Lie while working at CERN alongside Tim Berners-Lee.",
          "Bert Bos later co-authored the CSS1 specification with Håkon Wium Lie at W3C.",
          "Why Created: Early HTML authors mixed design tags (<font>, bgcolor) directly inside HTML, making sites messy and impossible to maintain consistently."
        )
      ),
      HtmlCssInfoTopic(
        id = "css_evolution",
        title = "Evolution: CSS1, CSS2, CSS2.1, CSS3 & Modern Leveled CSS",
        summary = "After CSS2.1, CSS split into independent level-based modules so Grid, Flexbox, Color, and Animations could evolve rapidly.",
        bulletPoints = listOf(
          "Cascading means when multiple rules target the same element, the browser resolves priority using Importance, Specificity, and Source Order.",
          "CSS3 introduced rounded corners, shadows, transitions, keyframe animations, media queries, Flexbox, and CSS Grid.",
          "Modern CSS (Level 4/5 modules): No single 'CSS4' release — instead modern features like @container queries, CSS nesting, :has(), and clamp() ship per module."
        )
      )
    ),
    cssVersionsTimeline = listOf(
      HtmlCssVersionEntry("CSS Proposal", "1994", "Håkon Wium Lie", "First draft proposing style sheets to separate web visual presentation from HTML markup."),
      HtmlCssVersionEntry("CSS Level 1 (CSS1)", "1996", "W3C", "Introduced font families, colors, backgrounds, margins, padding, borders, and simple alignment."),
      HtmlCssVersionEntry("CSS Level 2 (CSS2)", "1998", "W3C", "Added absolute/relative/fixed positioning, z-index, media types, and bidirectional text."),
      HtmlCssVersionEntry("CSS 2.1", "2011", "W3C", "Refined CSS2 specification, fixed browser inconsistencies, and formed the stable baseline of classic web design."),
      HtmlCssVersionEntry("CSS3 Modules", "2011+", "W3C CSSWG", "Split CSS into modular specs: Selectors Level 3, Media Queries, Flexbox, Grid, Transitions, Animations, and Variables."),
      HtmlCssVersionEntry("Modern CSS Snapshots", "Present", "W3C CSSWG", "Includes Subgrid, Container Queries (@container), Native CSS Nesting, :has(), clamp(), and @layer.")
    ),
    cssIntroTopics = listOf(
      HtmlCssInfoTopic(
        id = "css_how_it_works",
        title = "Why CSS is Used, How CSS Works & HTML vs CSS",
        summary = "While parsing HTML into the DOM, the browser also parses CSS into the CSSOM (CSS Object Model) and merges both to paint pixels.",
        bulletPoints = listOf(
          "Separation of Concerns: One external style.css file can restyle hundreds of HTML pages instantly.",
          "HTML vs CSS: HTML defines WHAT the content is (headings, buttons, lists); CSS defines HOW it looks (palette, layout, hover animation, mobile responsiveness).",
          "CSS Syntax: selector { property: value; } — e.g. h1 { color: #e11d48; font-size: 28px; }.",
          "CSS Comments: Written inside /* comment text */ anywhere in stylesheets."
        )
      )
    ),
    cssTypes = listOf(
      CssInclusionTypeInfo(
        id = "css_inline",
        title = "1. Inline CSS",
        summary = "Written directly inside an HTML tag using the style=\"...\" attribute.",
        codeExample = """<p style="color: #e11d48; font-weight: bold;">Highlighted text</p>""",
        pros = listOf(
          "Highest priority among non-!important author styles.",
          "Handy for quick one-off testing or HTML email clients."
        ),
        cons = listOf(
          "Hard to maintain across multiple elements or pages.",
          "Cannot style pseudo-classes like :hover or @media queries."
        ),
        whenToUse = "Only for dynamic JS style overrides or restricted HTML email templates."
      ),
      CssInclusionTypeInfo(
        id = "css_internal",
        title = "2. Internal (Embedded) CSS",
        summary = "Placed inside a <style> tag within the <head> section of a single HTML document.",
        codeExample = """<head>
  <style>
    body { background: #fff1f2; }
    h1 { color: #9f1239; }
  </style>
</head>""",
        pros = listOf(
          "Zero extra HTTP requests; works cleanly in single-file templates.",
          "Supports full selectors, :hover states, and @media queries."
        ),
        cons = listOf(
          "Styles cannot be shared or browser-cached across other HTML pages.",
          "Increases individual HTML file size on large sites."
        ),
        whenToUse = "Single-page prototypes, isolated landing demos, or page-specific critical CSS."
      ),
      CssInclusionTypeInfo(
        id = "css_external",
        title = "3. External CSS (Recommended)",
        summary = "Saved in a separate .css file and linked into HTML pages using <link rel=\"stylesheet\" href=\"style.css\">.",
        codeExample = """<!-- Inside index.html <head> -->
<link rel="stylesheet" href="style.css">

/* Inside style.css */
body { font-family: system-ui, sans-serif; }""",
        pros = listOf(
          "Clean separation of HTML structure and CSS design.",
          "One stylesheet powers an entire multi-page website and browsers cache it for fast loads."
        ),
        cons = listOf(
          "Requires managing an extra .css file and correct relative file path."
        ),
        whenToUse = "Standard choice for 99% of real websites and web applications."
      )
    ),
    webTrioComparison = listOf(
      WebTrioComparisonRow("Primary Role", "Structure & meaning of content", "Visual design, layout & animations", "Interactivity, logic & dynamic data"),
      WebTrioComparisonRow("Real-World Analogy", "Human skeleton & walls of a house", "Paint, clothing, interior layout", "Electricity, switches & moving doors"),
      WebTrioComparisonRow("Language Type", "Markup language (tags & attributes)", "Style sheet language (rules & selectors)", "Full programming language (variables, functions)"),
      WebTrioComparisonRow("File Extension", ".html / .htm", ".css", ".js"),
      WebTrioComparisonRow("Browser Tree Built", "DOM (Document Object Model)", "CSSOM (CSS Object Model)", "Manipulates DOM & handles events")
    ),
    browserWorkflowSteps = listOf(
      "Step 1: HTML Defines Structure" to "You create headings, nav bars, sections, cards, forms, and buttons inside index.html.",
      "Step 2: CSS Styles & Layouts" to "Browser matches CSS selectors (classes, IDs, media queries) to HTML elements to compute positions, colors, and Flexbox/Grid boxes.",
      "Step 3: Render Tree & Painting" to "DOM + CSSOM combine into the Render Tree, laying out exact pixel geometry and painting text/borders/shadows.",
      "Step 4: JavaScript Adds Behavior" to "When needed in full websites, JS listens to clicks/forms, updates DOM nodes, validates data, or fetches APIs."
    ),
    combinedTrioHtml = """<section class="profile-card">
  <span class="tag">Student Card</span>
  <h2>Ananya Rao</h2>
  <p>Building responsive pages with clean HTML semantics and CSS Grid.</p>
  <div class="stats">
    <div><strong>47</strong><span>HTML</span></div>
    <div><strong>59</strong><span>CSS</span></div>
    <div><strong>10</strong><span>Projects</span></div>
  </div>
</section>""",
    combinedTrioCss = """.profile-card {
  max-width: 340px;
  padding: 18px;
  border-radius: 16px;
  background: linear-gradient(145deg, #ffffff, #fff1f2);
  border: 1px solid #fecdd3;
  font-family: system-ui, sans-serif;
}
.tag {
  background: #e11d48;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: 999px;
}
.profile-card h2 { margin: 10px 0 4px; color: #0f172a; }
.profile-card p { margin: 0 0 14px; font-size: 13px; color: #475569; }
.stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 8px;
  text-align: center;
  background: #ffffff;
  padding: 10px;
  border-radius: 10px;
}
.stats strong { display: block; color: #be123c; font-size: 16px; }
.stats span { font-size: 11px; color: #64748b; }""",
    combinedTrioExplanation = "HTML supplies <section>, <h2>, <p>, and stats <div> structure. CSS transforms that plain tree into a styled gradient card with a pill badge and 3-column grid. In interactive web apps, JavaScript attaches click handlers to dynamically update stats."
  )
}
