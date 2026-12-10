package com.example.data

import com.example.model.HtmlCssLesson
import com.example.model.HtmlCssLessonMcq
import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssLineExplanation
import com.example.model.HtmlCssTech

object CssLessonsPart2Data {

  val lessons: List<HtmlCssLesson> = listOf(
    cssInt(20, "CSS Position Overview", "Positioning lets badges, sticky headers, and modals break out of normal top-to-bottom document flow.",
      "The CSS `position` property specifies how an element is positioned in a document using `top`, `right`, `bottom`, and `left` offsets.",
      "There are five CSS positioning schemes: `static`, `relative`, `absolute`, `fixed`, and `sticky`. Offsets (`top`/`left`) have zero effect on default `static` elements!",
      listOf("Static is default flow.", "Relative shifts without vacating its original space.", "Absolute/Fixed/Sticky detach or lock onto containing blocks/viewport."),
      ".badge {\n  position: absolute;\n  top: 8px;\n  right: 8px;\n}",
      "<div class=\"card\">Card Content<span class=\"corner\">NEW</span></div>",
      ".card { position: relative; background: #fff; padding: 24px 16px; border: 1px solid #fecdd3; border-radius: 12px; font-family: sans-serif; }\n.corner { position: absolute; top: 8px; right: 8px; background: #e11d48; color: #fff; font-size: 11px; padding: 3px 8px; border-radius: 999px; font-weight: bold; }",
      "Card with 'NEW' pill pinned cleanly inside the top-right corner.",
      "Trying to move an element with `top: 20px` while `position` is still `static`."
    ),
    cssInt(21, "Static, Relative, Absolute, Fixed & Sticky", "Each of the five position values solves a distinct real-world layout challenge.",
      "Relative offsets from itself; Absolute positions against nearest non-static ancestor; Fixed locks to viewport; Sticky scrolls normally until hitting a threshold.",
      "Classic combo: set `position: relative` on the parent card and `position: absolute` on its child badge/close button so the badge stays pinned inside that card rather than flying to the page corner.",
      listOf("`static`: ignores top/left/z-index.", "`relative`: acts as reference container for absolute children.", "`fixed`: stays pinned during scroll (floating chat button); `sticky`: sticks inside scrollable parent."),
      ".parent { position: relative; }\n.child { position: absolute; bottom: 10px; right: 10px; }\n.nav { position: sticky; top: 0; }",
      "<div class=\"scroll-box\">\n  <div class=\"sticky-bar\">Sticky Section Bar (top: 0)</div>\n  <p>Relative, Absolute, Fixed, and Sticky positioning compared cleanly inside a scrollable viewport.</p>\n</div>",
      ".scroll-box { height: 110px; overflow-y: auto; border: 1px solid #fda4af; border-radius: 10px; font-family: sans-serif; background: #fff; }\n.sticky-bar { position: sticky; top: 0; background: #881337; color: #fff; padding: 8px 12px; font-weight: bold; }\n.scroll-box p { padding: 12px 12px 60px; margin: 0; color: #334155; }",
      "Dark rose header locked smoothly at the top edge of its container.",
      "Forgetting `top: 0` on `position: sticky` or placing `overflow: hidden` on a sticky ancestor!"
    ),
    cssInt(22, "CSS Overflow", "When content grows taller or wider than its fixed box, overflow chooses whether to clip, scroll, or show it.",
      "CSS `overflow` (`overflow-x`, `overflow-y`) controls content exceeding container bounds using `visible`, `hidden`, `scroll`, or `auto`.",
      "Prefer `overflow: auto` over `overflow: scroll` so scrollbars only appear when content actually overflows. Use `overflow: hidden` on rounded cards to crop child images to `border-radius` corners.",
      listOf("`visible` (default) spills outside borders.", "`hidden` clips overflowing pixels cleanly.", "`auto` adds scrollbars solely when necessary."),
      ".code-panel {\n  max-height: 180px;\n  overflow-y: auto;\n}",
      "<div class=\"clip-box\">Overflow: auto shows scrollbars only when text exceeds container height neatly.</div>",
      ".clip-box { width: 220px; height: 54px; overflow: auto; background: #fff1f2; border: 1px solid #e11d48; padding: 8px; border-radius: 8px; font-family: sans-serif; font-size: 13px; }",
      "Fixed 54px box displaying smooth vertical scroll for extra lines.",
      "Using `overflow: hidden` blindly everywhere can accidentally chop off dropdown menus or sticky bars."
    ),
    cssInt(23, "CSS Z-Index", "When modals, dropdown menus, and headers overlap, stacking order decides which sits in front.",
      "`z-index` sets the vertical stacking order along the Z-axis for positioned elements (`relative`, `absolute`, `fixed`, `sticky`) or Flex/Grid children.",
      "Higher z-index layers paint on top of lower ones inside the same stacking context. Note: `z-index` has no effect on `position: static` elements!",
      listOf("Works on positioned elements and Flex/Grid items.", "Keep consistent tiers (dropdown: 10, sticky nav: 50, modal: 100).", "Rules like `transform` or `opacity < 1` create a new local stacking context."),
      ".modal { position: fixed; z-index: 100; }",
      "<div class=\"stack\">\n  <div class=\"layer back\">Back Layer (z: 1)</div>\n  <div class=\"layer front\">Front Card (z: 2)</div>\n</div>",
      ".stack { position: relative; height: 90px; font-family: sans-serif; }\n.layer { position: absolute; width: 190px; padding: 12px; border-radius: 10px; font-weight: bold; }\n.back { top: 0; left: 0; background: #ffe4e6; color: #9f1239; z-index: 1; }\n.front { top: 26px; left: 48px; background: #e11d48; color: #fff; z-index: 2; }",
      "Overlapping rose card sitting cleanly on top of the lighter pink card.",
      "Adding `z-index: 9999` on a `position: static` div and wondering why nothing moved."
    ),
    cssInt(24, "Float and Clear", "Before Flexbox/Grid arrived, floats built multi-column sites; today float remains ideal for wrapping article text around photos.",
      "`float: left | right` pulls an element aside so sibling inline text flows neatly around it; `clear: both` forces following blocks below floated elements.",
      "Modern best practice: use Flexbox or Grid for multi-column page layouts, and reserve `float` for newspaper-style text wrapping around thumbnails.",
      listOf("Floats remove boxes slightly from normal vertical height calculation.", "Parent containers prevent collapse using `display: flow-root` (modern clearfix).", "`clear: left | right | both` prevents elements from wrapping beside a float."),
      ".thumb { float: left; margin: 0 12px 6px 0; }\n.footer { clear: both; }",
      "<div class=\"article\">\n  <div class=\"float-badge\">IMG</div>\n  <p>Notice how text naturally wraps around a floated box on the left and flows cleanly below once cleared.</p>\n</div>",
      ".article { display: flow-root; font-family: sans-serif; background: #fff; padding: 12px; border-radius: 10px; border: 1px solid #fecdd3; }\n.float-badge { float: left; width: 54px; height: 54px; background: #e11d48; color: #fff; display: flex; align-items: center; justify-content: center; font-weight: bold; border-radius: 10px; margin-right: 12px; }",
      "Rose square box on left with paragraph sentences wrapping around its right and bottom edges.",
      "Building entire navbar or dashboard column layouts using floats instead of Flexbox/Grid."
    ),
    cssInt(25, "CSS Flexbox (`display: flex`)", "Flexbox solves single-axis alignment — navbars, button groups, and centered cards — in three lines of CSS.",
      "CSS Flexible Box Layout (`display: flex`) arranges children smoothly along a Main Axis (`row` or `column`) and Cross Axis with automatic space distribution.",
      "Key parent properties: `flex-direction`, `justify-content` (main axis), `align-items` (cross axis), `flex-wrap`, and `gap`. Key child shorthand: `flex: 1` expands items equally!",
      listOf("`justify-content: space-between` pushes logo left and links right.", "`align-items: center` centers vertically cleanly.", "`gap: 12px` spaces items uniformly without messy first/last margins."),
      ".navbar {\n  display: flex;\n  justify-content: space-between;\n  align-items: center;\n  gap: 12px;\n}",
      "<header class=\"nav\">\n  <strong>Pbrain</strong>\n  <div class=\"links\"><span>HTML</span><span>CSS</span></div>\n</header>",
      ".nav { display: flex; justify-content: space-between; align-items: center; background: #881337; color: #fff; padding: 12px 16px; border-radius: 10px; font-family: sans-serif; }\n.links { display: flex; gap: 10px; font-size: 13px; }",
      "Responsive rose navbar pinning brand logo on left and navigation links cleanly on right.",
      "Using `float` or negative margins inside a `display: flex` container."
    ),
    cssInt(26, "CSS Grid (`display: grid`)", "While Flexbox excels at 1D rows or columns, CSS Grid arranges 2D rows AND columns simultaneously.",
      "CSS Grid (`display: grid`) builds explicit multi-column and multi-row layouts using `grid-template-columns`, `grid-template-rows`, `fr` units, and `gap`.",
      "Responsive magic in one line: `grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));` reflows card counts automatically across phones, tablets, and desktops with zero media queries!",
      listOf("`1fr` takes one fraction of remaining free space.", "`gap: 12px` creates neat row and column gutters.", "Children can span columns via `grid-column: span 2;`."),
      ".cards {\n  display: grid;\n  grid-template-columns: repeat(3, 1fr);\n  gap: 12px;\n}",
      "<div class=\"grid\">\n  <div class=\"cell wide\">Header (span 2)</div>\n  <div class=\"cell\">Item A</div>\n  <div class=\"cell\">Item B</div>\n</div>",
      ".grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 8px; font-family: sans-serif; }\n.cell { background: #ffe4e6; color: #9f1239; padding: 12px; border-radius: 8px; text-align: center; font-weight: bold; }\n.wide { grid-column: span 2; background: #e11d48; color: #fff; }",
      "2-column grid with full-width rose header spanning both columns above Item A and Item B.",
      "Using fixed `px` tracks instead of `fr` or `minmax()` causes horizontal overflow on mobile."
    ),
    cssInt(27, "CSS Alignment (Flex & Grid)", "Centering anything horizontally and vertically takes just two CSS lines today.",
      "Box alignment uses `justify-content`, `align-items`, `align-content`, and Grid shorthand `place-items: center`.",
      "Memorize `display: grid; place-items: center;` to dead-center any element horizontally and vertically! Inside Flexbox, `justify-content` aligns along the main axis (`flex-direction`) and `align-items` along the perpendicular cross axis.",
      listOf("`place-items: center` combines `align-items` + `justify-items` in Grid.", "`align-self: flex-end` overrides alignment for one individual child.", "`margin-left: auto` inside flex pushes trailing items to the far end."),
      ".center-stage {\n  display: grid;\n  place-items: center;\n}",
      "<div class=\"stage\">\n  <div class=\"chip\">Perfectly Centered</div>\n</div>",
      ".stage { display: grid; place-items: center; height: 90px; background: #fff1f2; border: 1px dashed #e11d48; border-radius: 12px; font-family: sans-serif; }\n.chip { background: #e11d48; color: #fff; padding: 8px 16px; border-radius: 999px; font-weight: bold; }",
      "Rose pill centered identically horizontally and vertically inside dashed frame.",
      "Trying `vertical-align: middle` on normal `<div>` blocks — `vertical-align` only works on inline elements and table cells!"
    ),
    cssInt(28, "CSS Pseudo-classes (`:hover`, `:focus`, `:nth-child`)", "Pseudo-classes react dynamically to user interaction and structural position without extra JavaScript.",
      "A pseudo-class starts with a single colon (`:`) and matches an element's state (`:hover`, `:focus`, `:active`, `:disabled`, `:checked`) or tree position (`:first-child`, `:nth-child(even)`).",
      "For links, remember LVHA order (`:link`, `:visited`, `:hover`, `:active`). Use `:nth-child(even)` to effortlessly stripe data table rows with alternating subtle backgrounds.",
      listOf(":hover on mouseover, :active while pressed, :focus-visible on keyboard Tab.", "Structural selectors: :first-child, :last-child, :nth-child(2n).", "Modern relational selector `:has(> img)` matches parents containing an image!"),
      "button:hover { background: #be123c; }\ntr:nth-child(even) { background: #fff1f2; }",
      "<ul class=\"striped\">\n  <li>Row 1 (odd)</li>\n  <li>Row 2 (nth-child even)</li>\n  <li>Row 3 (odd)</li>\n  <li>Row 4 (nth-child even)</li>\n</ul>",
      ".striped { list-style: none; padding: 0; margin: 0; font-family: sans-serif; border: 1px solid #fecdd3; border-radius: 8px; overflow: hidden; }\n.striped li { padding: 8px 12px; background: #fff; }\n.striped li:nth-child(even) { background: #fff1f2; color: #9f1239; font-weight: 600; }",
      "4-row list automatically zebra-striped pink on rows 2 and 4.",
      "Confusing single colon `:hover` (pseudo-class) with double colon `::before` (pseudo-element)."
    ),
    cssInt(29, "CSS Pseudo-elements (`::before`, `::after`, `::first-letter`)", "Generate decorative icons, custom quotes, or drop-caps right from CSS without polluting HTML with extra spans.",
      "A pseudo-element starts with double colons (`::`) to style a specific sub-part (`::first-letter`, `::placeholder`) or insert virtual generated elements (`::before`, `::after`).",
      "`::before` and `::after` require the `content: \"\";` property even when drawing a blank decorative shape or divider badge.",
      listOf("Always include `content: \"\"` (or text) inside `::before`/`::after`.", "`::placeholder` styles dimmed input hints cleanly.", "`::selection` customizes highlight color when selecting text."),
      ".tag::before {\n  content: \"★ \";\n  color: #e11d48;\n}",
      "<p class=\"quote\">Clean CSS pseudo-elements keep HTML markup minimal.</p>",
      ".quote { font-family: sans-serif; background: #fff; padding: 12px; border-radius: 10px; border: 1px solid #fecdd3; }\n.quote::before { content: \"“\"; font-size: 24px; color: #e11d48; font-weight: bold; margin-right: 4px; }\n.quote::after { content: \"”\"; font-size: 24px; color: #e11d48; font-weight: bold; margin-left: 4px; }",
      "Paragraph automatically wrapped with oversized rose curly quotation marks without editing HTML.",
      "Omitting `content: \"\"` — nothing renders for `::before` or `::after` without it."
    ),
    cssInt(30, "Attribute Selectors", "Target inputs by type or links ending in '.pdf' directly without adding extra CSS classes.",
      "Attribute selectors use square brackets `[attr]` to match elements based on presence (`[required]`), exact value (`[type=\"email\"]`), prefix (`^=`), suffix (`$=`), or substring (`*=`).",
      "Extremely handy for forms (`input[type=\"text\"]`) and external links (`a[href^=\"https\"]`) where adding manual classes to every input gets tedious.",
      listOf("[href^=\"https\"] matches URLs starting with https.", "[href$=\".pdf\"] matches downloadable PDF links.", "[data-state=\"error\"] styles state-driven UI attributes cleanly."),
      "input[type=\"email\"] { border-color: #e11d48; }\na[href^=\"https\"]::after { content: \" ↗\"; }",
      "<form class=\"af\">\n  <input type=\"text\" placeholder=\"Plain text\">\n  <input type=\"email\" placeholder=\"Email matched via [type='email']\">\n</form>",
      ".af { display: grid; gap: 8px; }\ninput { padding: 8px; border-radius: 8px; border: 1px solid #cbd5e1; }\ninput[type=\"email\"] { border: 2px solid #e11d48; background: #fff1f2; }",
      "Standard text input above a rose-highlighted email input styled solely by [type=\"email\"].",
      "Forgetting quotes around attribute values that contain spaces or punctuation."
    ),
    cssInt(31, "CSS Combinators (Descendant, Child, Sibling)", "Combinators describe exact family relationships inside the HTML tree.",
      "CSS has four combinators: Descendant (`A B` any nested level), Direct Child (`A > B`), Next Sibling (`A + B` immediately following), and Subsequent Sibling (`A ~ B`).",
      "Using `nav > ul > li` (direct child `>`) stops nested dropdown sub-menus from accidentally inheriting top-level horizontal navbar margins!",
      listOf("`div p` matches any `<p>` deep inside `<div>`.", "`ul > li` matches ONLY direct `<li>` children.", "`h2 + p` styles only the intro `<p>` immediately after an `<h2>`."),
      ".card > h3 { color: #9f1239; }\nh3 + p { font-weight: bold; }",
      "<div class=\"parent\">\n  <h3>Title</h3>\n  <p>Immediate sibling after h3 (matched by h3 + p)</p>\n  <p>Second paragraph (standard styling)</p>\n</div>",
      ".parent { font-family: sans-serif; background: #fff; padding: 12px; border-radius: 10px; }\n.parent > h3 { color: #e11d48; margin: 0 0 4px; }\nh3 + p { color: #9f1239; font-weight: bold; margin: 4px 0; }\np { color: #475569; margin: 4px 0; }",
      "Rose heading followed by bold dark-rose first paragraph and muted second paragraph.",
      "Writing deep descendant chains like `.sidebar ul li div a span` hurts readability and specificity."
    ),
    cssInt(32, "CSS Transitions", "Instead of instant harsh color flips on hover, transitions animate changes smoothly over time.",
      "`transition` animates CSS property updates gracefully across a duration (`0.25s`), timing curve (`ease`, `cubic-bezier`), and optional delay.",
      "Place `transition` on the base element rule (NOT only inside `:hover`) so both hover-in AND hover-out animate smoothly! For silky 60fps performance, transition `transform` and `opacity` instead of width/left.",
      listOf("Shorthand: `transition: transform 0.25s ease, background-color 0.25s ease;`.", "Put `transition` on the default state so mouse-leave eases smoothly too.", "Supports easing functions: ease, linear, ease-in-out."),
      ".btn {\n  transition: background-color 0.2s ease, transform 0.2s ease;\n}\n.btn:hover { transform: translateY(-2px); }",
      "<button class=\"smooth-btn\">Transition-Ready Action Button</button>",
      ".smooth-btn { background: #e11d48; color: #fff; border: none; padding: 12px 18px; border-radius: 10px; font-weight: bold; transition: transform 0.25s ease, background-color 0.25s ease; }\n.smooth-btn:hover { background: #9f1239; transform: translateY(-2px); }",
      "Crisp rose pill button configured with smooth hover lift and color transition.",
      "Writing `transition: all 0.3s` indiscriminately can animate unintended properties unexpectedly."
    ),
    cssInt(33, "CSS Transforms (2D & 3D)", "Rotate badges, scale cards gently on hover, or nudge icons cleanly without shifting surrounding page layout.",
      "`transform` visually manipulates an element via `translate()`, `scale()`, `rotate()`, and `skew()` directly on the GPU compositor.",
      "Notice `transform: translateY(-4px)` lifts a card upward visually WITHOUT pushing surrounding Flexbox/Grid siblings — unlike changing `margin-top` or `top`!",
      listOf("Functions can combine in order: `transform: translateY(-4px) scale(1.03);`.", "`transform-origin` moves the pivot point (default center).", "Runs GPU-accelerated smoothly at 60fps."),
      ".tilt {\n  transform: rotate(-3deg) scale(1.02);\n}",
      "<div class=\"tf-row\">\n  <div class=\"pill rot\">Rotated -4deg</div>\n  <div class=\"pill scl\">Scaled 1.08x</div>\n</div>",
      ".tf-row { display: flex; gap: 16px; padding: 14px; font-family: sans-serif; }\n.pill { background: #e11d48; color: #fff; padding: 10px 14px; border-radius: 10px; font-weight: bold; }\n.rot { transform: rotate(-4deg); }\n.scl { transform: scale(1.08); background: #9f1239; }",
      "Two rose pills side-by-side: left one subtly tilted -4 degrees and right one zoomed slightly.",
      "Using `margin-left` animations for sliding drawers instead of smooth `transform: translateX()`."
    ),
    cssInt(34, "CSS Keyframe Animations", "While transitions require a state trigger like :hover, @keyframes run multi-step autonomous animations on load or loop.",
      "CSS `@keyframes` defines timed style milestones (`0%`, `50%`, `100%`) triggered via `animation: name duration iteration-count timing;`.",
      "Accessibility best practice: respect users with vestibular motion sensitivity by wrapping decorative motion inside `@media (prefers-reduced-motion: reduce)`!",
      listOf("Define stages with `@keyframes name { from { ... } to { ... } }` or percentages.", "Combine `animation-duration`, `animation-iteration-count: infinite`, and `animation-direction: alternate`.", "Always honor `prefers-reduced-motion` media query."),
      "@keyframes pulse {\n  0%, 100% { transform: scale(1); }\n  50% { transform: scale(1.05); }\n}",
      "<div class=\"pulse-badge\">● Live CSS Pulse Animation</div>",
      "@keyframes pulseGlow {\n  0%, 100% { box-shadow: 0 0 0 0 rgba(225,29,72,0.45); }\n  50% { box-shadow: 0 0 0 10px rgba(225,29,72,0); }\n}\n.pulse-badge { display: inline-block; font-family: sans-serif; background: #e11d48; color: #fff; padding: 10px 16px; border-radius: 999px; font-weight: bold; animation: pulseGlow 1.8s infinite; }",
      "Rose status pill emitting a gentle continuous pulse halo via @keyframes.",
      "Animating `height` or `left` in infinite loops causes mobile battery drain and jank."
    ),
    cssInt(35, "CSS Gradients", "Smooth multi-stop color blends replace bulky PNG background textures with zero extra downloads.",
      "CSS generates gradient images natively via `linear-gradient()`, `radial-gradient()`, and `conic-gradient()`.",
      "Combine angle + color stops: `linear-gradient(135deg, #881337 0%, #e11d48 100%)`. `conic-gradient` can even create pure-CSS pie charts and donut progress rings in 2 lines!",
      listOf("Gradients are actually CSS `background-image` values, not `background-color`.", "`linear-gradient` blends along an angle; `radial-gradient` radiates from center.", "`conic-gradient` sweeps around a clock circle (great for charts)."),
      ".hero {\n  background: linear-gradient(135deg, #881337, #e11d48);\n}",
      "<div class=\"grads\">\n  <div class=\"g lin\">Linear Gradient</div>\n  <div class=\"g rad\">Radial Gradient</div>\n</div>",
      ".grads { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; font-family: sans-serif; color: #fff; font-weight: bold; text-align: center; }\n.g { padding: 20px 10px; border-radius: 12px; }\n.lin { background: linear-gradient(135deg, #881337, #fb7185); }\n.rad { background: radial-gradient(circle, #fb7185, #881337); }",
      "Side-by-side linear diagonal gradient card and radial spotlight gradient card.",
      "Trying to pass `linear-gradient(...)` to `color:` directly — gradients only work on image slots (`background-image`)."
    ),
    cssInt(36, "CSS Shadows (`box-shadow` & `text-shadow`)", "Subtle elevation shadows separate elevated cards, buttons, and floating modals from flat backgrounds.",
      "`box-shadow: offsetX offsetY blur spread color` casts depth behind containers; `text-shadow` softens text contrast on hero banners.",
      "Modern elevation looks clean and soft using low alpha opacity (`rgba(15, 23, 42, 0.08)`) with larger blur rather than harsh pure black `#000` shadows.",
      listOf("Syntax: `box-shadow: 0 8px 20px rgba(15, 23, 42, 0.08)`.", "Add `inset` keyword for recessed inner borders or pressed depth.", "Combine multiple comma-separated shadows for ultra-crisp Material elevation."),
      ".card {\n  box-shadow: 0 6px 18px rgba(15, 23, 42, 0.08);\n}",
      "<div class=\"elevated\">Elevated Soft Shadow Card</div>",
      ".elevated { font-family: sans-serif; font-weight: bold; color: #9f1239; background: #fff; padding: 18px; border-radius: 14px; border: 1px solid #ffe4e6; box-shadow: 0 10px 24px rgba(225, 29, 72, 0.14); text-align: center; }",
      "Crisp white floating card lifting softly off the background with a rose-tinted shadow.",
      "Heavy `rgba(0,0,0,0.8)` drop shadows make modern interfaces look dated."
    ),
    cssInt(37, "CSS Border Radius", "Rounded corners give UI cards, avatars, and pill badges a friendly, tactile modern silhouette.",
      "`border-radius` rounds the outer corners of an element's border and background cleanly.",
      "Use `border-radius: 12px` for cards, `border-radius: 999px` for full pill buttons regardless of width, and `border-radius: 50%` on equal width/height squares to create perfect circles!",
      listOf("`border-radius: 50%` turns squares into circles and rectangles into ovals.", "Pass 4 values (`16px 16px 0 0`) to round only top corners of a modal header.", "`overflow: hidden` clips child images inside rounded corners."),
      ".avatar { width: 64px; height: 64px; border-radius: 50%; }\n.pill { border-radius: 999px; }",
      "<div class=\"shapes\">\n  <div class=\"sq\">14px Card</div>\n  <div class=\"pill\">999px Pill</div>\n  <div class=\"circle\">50%</div>\n</div>",
      ".shapes { display: flex; gap: 10px; align-items: center; font-family: sans-serif; color: #fff; font-weight: bold; font-size: 12px; }\n.sq { background: #881337; padding: 14px; border-radius: 14px; }\n.pill { background: #e11d48; padding: 10px 18px; border-radius: 999px; }\n.circle { width: 52px; height: 52px; background: #be123c; border-radius: 50%; display: grid; place-items: center; }",
      "Three rounded shapes side-by-side: rounded card, capsule pill, and true circle.",
      "Expecting `border-radius: 50%` on a `200px x 80px` rectangle to produce a circle (it makes an ellipse!)."
    ),
    cssInt(38, "CSS Opacity", "Fade disabled buttons or create glass backdrops using numeric alpha transparency.",
      "CSS `opacity` sets overall transparency of an entire element and ALL its children from `0` (completely invisible) to `1` (fully opaque).",
      "Crucial distinction: `opacity: 0.5` fades text AND borders inside the whole box; if you only want a translucent background while keeping text 100% crisp black/white, use `background: rgba(..., 0.5)` instead!",
      listOf("Values run smoothly from `0.0` to `1.0`.", "Applies uniformly to child elements inside.", "Use `rgba()`/`hsla()` when only the backdrop should be transparent."),
      ".disabled-card { opacity: 0.5; }\n.glass-bg { background: rgba(255, 255, 255, 0.85); }",
      "<div class=\"op-row\">\n  <div class=\"card full\">1.0 Full</div>\n  <div class=\"card dim\">0.45 Opacity</div>\n</div>",
      ".op-row { display: flex; gap: 10px; font-family: sans-serif; }\n.card { flex: 1; background: #e11d48; color: #fff; padding: 12px; border-radius: 10px; text-align: center; font-weight: bold; }\n.dim { opacity: 0.45; }",
      "Vibrant solid rose card beside a faded translucent duplicate card.",
      "Using `opacity: 0.6` on a modal container when you only wanted the background slightly transparent — child text becomes hard to read!"
    ),
    cssInt(39, "CSS Object-fit", "Photos from users have different aspect ratios — object-fit crops thumbnails neatly without squishing faces.",
      "The `object-fit` property defines how an `<img>` or `<video>` resizes inside its fixed dimensions (`cover`, `contain`, `fill`, `none`).",
      "Pair `object-fit: cover; object-position: center;` on avatar circles and product cards so wide or tall photos fill the square cleanly with zero stretching distortion.",
      listOf("`object-fit: cover`: fills frame completely and crops edges cleanly.", "`object-fit: contain`: shows full image uncropped with letterbox space.", "`object-position: top` keeps heads visible in portrait avatars."),
      ".avatar {\n  width: 80px;\n  height: 80px;\n  object-fit: cover;\n  border-radius: 50%;\n}",
      "<div class=\"fit-demo\">\n  <img class=\"cover-img\" alt=\"Gradient banner\" src=\"data:image/svg+xml;utf8,<svg xmlns='http://www.w3.org/2000/svg' width='300' height='120'><rect width='300' height='120' fill='%239f1239'/><circle cx='150' cy='60' r='44' fill='%23fda4af'/></svg>\">\n  <span>object-fit: cover preserves crisp circle proportions inside 96x96 frame</span>\n</div>",
      ".fit-demo { display: flex; align-items: center; gap: 12px; font-family: sans-serif; background: #fff; padding: 10px; border-radius: 10px; }\n.cover-img { width: 84px; height: 84px; object-fit: cover; border-radius: 12px; }",
      "Wide banner cleanly cropped into an 84x84 rounded square without squishing the center circle.",
      "Setting `width: 100px; height: 100px` on a landscape `<img>` without `object-fit: cover` squishes proportions awkwardly."
    ),
    cssInt(40, "CSS Media Queries (`@media`)", "Media queries let one stylesheet adapt breakpoints, columns, and font scales across phones, tablets, and laptops.",
      "A `@media` rule applies CSS blocks conditionally based on device viewport width, orientation, dark mode preference, or print output.",
      "Mobile-first pattern: write compact single-column styles as your default, then layer wider layouts inside `@media (min-width: 768px) { ... }` as screens grow!",
      listOf("`min-width` triggers mobile-first progressive upgrades.", "`prefers-color-scheme: dark` adapts cleanly to OS dark themes.", "Always keep `<meta name=\"viewport\">` inside `<head>` so mobile browsers match CSS widths accurately."),
      "@media (min-width: 768px) {\n  .layout { grid-template-columns: 2fr 1fr; }\n}",
      "<div class=\"mq-grid\">\n  <div class=\"mq-item\">Panel A</div>\n  <div class=\"mq-item\">Panel B</div>\n</div>",
      ".mq-grid { display: grid; grid-template-columns: 1fr; gap: 8px; font-family: sans-serif; }\n.mq-item { background: #ffe4e6; color: #9f1239; padding: 12px; border-radius: 8px; font-weight: bold; text-align: center; }\n@media (min-width: 520px) {\n  .mq-grid { grid-template-columns: 1fr 1fr; }\n}",
      "Single stacked column on mobile (360px), snapping to 2 columns side-by-side in Tablet/Desktop preview!",
      "Putting media queries BEFORE base rules so base rules override them unexpectedly."
    ),
    cssInt(41, "Responsive Web Design Principles", "Great responsive design feels effortless whether a visitor opens your site on a compact phone or an ultrawide monitor.",
      "Responsive Web Design (RWD) combines fluid grids, flexible images, relative units (`rem`, `%`, `clamp()`), and mobile-first breakpoints so one codebase serves every viewport.",
      "Core checklist: Mobile-first base styles, `max-width: 100%` images, touch targets >= 44-48px, readable 16px+ body copy, and responsive Flexbox/Grid wrapping (`auto-fit`).",
      listOf("Design for narrow 360px phones first, then scale outward.", "Avoid fixed pixel widths (`width: 900px`) that trigger horizontal scrollbars.", "Test both Mobile and Tablet/Desktop viewports inside Pbrain's Live Preview switcher!"),
      ".grid {\n  display: grid;\n  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));\n  gap: 12px;\n}",
      "<section class=\"rwd\">\n  <div class=\"box\">Fluid Box 1</div>\n  <div class=\"box\">Fluid Box 2</div>\n  <div class=\"box\">Fluid Box 3</div>\n</section>",
      ".rwd { display: grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 8px; font-family: sans-serif; }\n.box { background: #e11d48; color: #fff; padding: 14px; border-radius: 10px; text-align: center; font-weight: bold; }",
      "Auto-wrapping 3 cards that adjust column count seamlessly across Mobile, Tablet, and Desktop toggle.",
      "Testing websites solely on a wide desktop monitor and shipping broken overlapping phone views."
    )
  )

  private fun cssInt(
    number: Int,
    title: String,
    intro: String,
    def: String,
    detail: String,
    points: List<String>,
    syntax: String,
    html: String,
    css: String,
    preview: String,
    err: String
  ): HtmlCssLesson {
    val mcq = when (number) {
      20 -> HtmlCssLessonMcq("Which offset properties work on `position: relative`, `absolute`, `fixed`, and `sticky`?", listOf("margin-top only", "top, right, bottom, left", "padding-x", "float-x"), 1, "Positioned elements respond to `top`, `right`, `bottom`, and `left` offsets.")
      21 -> HtmlCssLessonMcq("To pin a badge cleanly inside a card's corner, what position should the parent card typically have?", listOf("static", "relative", "hidden", "inline"), 1, "Setting `position: relative` on the parent establishes the containing block for `position: absolute` children.")
      22 -> HtmlCssLessonMcq("Which `overflow` value adds scrollbars ONLY when content actually exceeds container dimensions?", listOf("hidden", "visible", "auto", "clip"), 2, "`overflow: auto` displays scrollbars solely when needed.")
      23 -> HtmlCssLessonMcq("Which condition must be true for `z-index` to control stacking on a normal block element?", listOf("It has a border", "It has `position` other than `static` (or is a Flex/Grid item)", "It uses % width", "It has a background color"), 1, "`z-index` does not affect plain `position: static` boxes outside Flex/Grid.")
      24 -> HtmlCssLessonMcq("Which property forces a following element to move cleanly below any preceding floated elements?", listOf("float: none", "clear: both", "overflow: visible", "display: block"), 1, "`clear: both` places the element below left and right floats.")
      25 -> HtmlCssLessonMcq("Which Flexbox property aligns items along the main axis (horizontally in `row`)?", listOf("align-items", "justify-content", "grid-gap", "vertical-align"), 1, "`justify-content` controls spacing/alignment along Flexbox's main axis.")
      26 -> HtmlCssLessonMcq("In CSS Grid, what does `1fr` represent?", listOf("1 fixed pixel frame", "1% of screen width", "1 fraction of available free space in the grid container", "1 font root height"), 2, "`fr` distributes remaining available space proportionally among tracks.")
      27 -> HtmlCssLessonMcq("Which 2-line Grid snippet centers a child both horizontally and vertically?", listOf("display: block; text-align: center;", "display: grid; place-items: center;", "display: inline; align-items: center;", "display: flex; float: center;"), 1, "`display: grid; place-items: center;` centers along both axes cleanly.")
      28 -> HtmlCssLessonMcq("Which CSS selector styles every second (even) table row?", listOf("tr:every(2)", "tr:nth-child(even)", "tr::even", "tr.second"), 1, "`:nth-child(even)` or `:nth-child(2n)` matches even-indexed rows.")
      29 -> HtmlCssLessonMcq("Which CSS property MUST be defined for `::before` or `::after` pseudo-elements to appear?", listOf("display", "position", "content", "title"), 2, "Pseudo-elements `::before` and `::after` will not generate unless `content` is specified.")
      30 -> HtmlCssLessonMcq("Which attribute selector matches links whose href begins with 'https'?", listOf("a[href*='https']", "a[href^='https']", "a[href$='https']", "a[href='https']"), 1, "`^=` matches prefix starts-with; `$=` matches suffix; `*=` matches anywhere.")
      31 -> HtmlCssLessonMcq("What does the combinator `div > p` select?", listOf("Every <p> anywhere inside <div>", "Only <p> elements that are direct children of <div>", "Only the first <p> after <div>", "Any sibling <p>"), 1, "`>` selects direct children only, ignoring deeper nested descendants.")
      32 -> HtmlCssLessonMcq("Where should `transition` be declared so both hover-in AND hover-out animate smoothly?", listOf("Only inside :hover", "On the base selector rule before :hover", "Inside <html>", "Inside @keyframes"), 1, "Declaring `transition` on the base rule enables smooth animation in both directions.")
      33 -> HtmlCssLessonMcq("Why is `transform: translateX(40px)` preferred over `left: 40px` for animations?", listOf("It disables colors", "It runs GPU-accelerated without triggering expensive page layout reflows", "It changes DOM order", "It works without CSS"), 1, "Transforms run on the compositor thread without recalculating layout geometry.")
      34 -> HtmlCssLessonMcq("Which `@` rule defines multi-step animation frames in CSS?", listOf("@animate", "@keyframes", "@motion", "@timeline"), 1, "`@keyframes name { ... }` defines timeline steps referenced by `animation`.")
      35 -> HtmlCssLessonMcq("Which CSS function creates a rainbow or progress ring radiating clockwise around a center point?", listOf("linear-gradient()", "radial-gradient()", "conic-gradient()", "circle-gradient()"), 2, "`conic-gradient()` sweeps color stops around a central point like a clock dial.")
      36 -> HtmlCssLessonMcq("In `box-shadow: 0 8px 16px rgba(0,0,0,0.1);`, what does `16px` control?", listOf("Shadow X offset", "Shadow Y offset", "Blur radius softness", "Border thickness"), 2, "The third length parameter controls shadow blur softness radius.")
      37 -> HtmlCssLessonMcq("On a `100px x 100px` square box, which `border-radius` creates a perfect circle?", listOf("100px or 50%", "25px", "10%", "90deg"), 0, "`border-radius: 50%` on equal width and height produces a true circle.")
      38 -> HtmlCssLessonMcq("What is the valid range for CSS `opacity`?", listOf("0 to 100", "0.0 to 1.0", "1 to 10", "-1 to 1"), 1, "`opacity` runs from `0` (fully transparent) to `1` (fully opaque).")
      39 -> HtmlCssLessonMcq("Which `object-fit` value fills an avatar container cleanly without squishing aspect ratio?", listOf("stretch", "fill", "cover", "scale"), 2, "`object-fit: cover` scales cleanly and crops excess edges without distortion.")
      40 -> HtmlCssLessonMcq("In mobile-first responsive CSS, which media query condition activates styles on tablets and larger screens?", listOf("(max-width: 768px)", "(min-width: 768px)", "(screen-width = 768)", "(device: tablet)"), 1, "Mobile-first stylesheets build compact defaults and add `(min-width: ...)` enhancements upward.")
      else -> HtmlCssLessonMcq("Why is `minmax(160px, 1fr)` with `auto-fit` so popular in Responsive Web Design?", listOf("It turns Grid into floats", "Cards automatically wrap into responsive columns across screens without extra media queries", "It removes margins", "It forces fixed pixel width"), 1, "`repeat(auto-fit, minmax(160px, 1fr))` dynamically adapts column count to available width.")
    }
    return HtmlCssLesson(
      id = "css_i_${number.toString().padStart(2, '0')}",
      tech = HtmlCssTech.CSS,
      number = number,
      level = HtmlCssLevel.INTERMEDIATE,
      sectionTag = "CSS Intermediate • Layout, Effects & RWD",
      topicName = title,
      introduction = intro,
      definition = def,
      detailedExplanation = detail,
      importantPoints = points,
      syntax = syntax,
      htmlCode = html,
      cssCode = css,
      expectedBrowserPreview = preview,
      lineByLineExplanation = listOf(
        HtmlCssLineExplanation("Layout/Visual Rule", "Demonstrates core intermediate CSS layout or visual transformation."),
        HtmlCssLineExplanation("Responsive Behavior", "Keeps content crisp and adaptive inside containers.")
      ),
      realWorldApplications = listOf("Modern web layouts", "Interactive UI components", "Responsive landing sections"),
      commonErrors = listOf(err),
      practiceQuestions = listOf("Run in Live Editor and test toggling between Mobile, Tablet, and Desktop preview widths!"),
      mcq = mcq
    )
  }
}
