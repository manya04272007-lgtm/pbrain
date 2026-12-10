package com.example.data

import com.example.model.HtmlCssMiniProject

object HtmlCssMiniProjectsData {

  val projects: List<HtmlCssMiniProject> = listOf(
    HtmlCssMiniProject(
      id = "hc_proj_01",
      number = 1,
      title = "Personal Portfolio Website",
      difficulty = "Beginner - Intermediate",
      description = "A complete developer portfolio featuring sticky header navigation, gradient hero banner, featured project cards grid, skill tags, and footer.",
      requirements = listOf("Semantic <header>, <nav>, <main>, <section>, <footer>", "Responsive CSS Grid cards using auto-fit + minmax", "Mobile-first spacing and gradient hero CTA"),
      htmlCode = """<!DOCTYPE html>
<html lang="en">
<head><meta charset="UTF-8"><title>Portfolio • Aarav Mehta</title></head>
<body>
  <header class="top">
    <strong>Aarav.dev</strong>
    <nav><a href="#work">Work</a><a href="#skills">Skills</a><a href="#contact">Contact</a></nav>
  </header>
  <section class="hero">
    <span class="tag">Frontend Developer</span>
    <h1>Designing Fast, Accessible Web Apps</h1>
    <p>Crafting semantic HTML5 markup and modern CSS Grid layouts.</p>
    <a class="cta" href="#work">View Projects</a>
  </section>
  <main id="work" class="projects">
    <article class="card"><h3>TaskFlow UI</h3><p>Responsive Kanban workspace using CSS Grid.</p></article>
    <article class="card"><h3>EduPortal</h3><p>Accessible learning hub with WCAG AA contrast.</p></article>
  </main>
  <section id="skills" class="skills">
    <span>HTML5</span><span>CSS3 Grid</span><span>Flexbox</span><span>Accessibility</span>
  </section>
  <footer id="contact">&copy; 2026 Aarav Mehta &bull; aarav@pbrain.edu</footer>
</body>
</html>""",
      cssCode = """* { box-sizing: border-box; }
body { margin: 0; font-family: system-ui, sans-serif; background: #fff1f2; color: #0f172a; padding: 14px; }
.top { display: flex; justify-content: space-between; align-items: center; background: #fff; padding: 12px 16px; border-radius: 12px; margin-bottom: 12px; border: 1px solid #fecdd3; }
.top nav { display: flex; gap: 12px; }
.top a { color: #9f1239; text-decoration: none; font-weight: 600; font-size: 13px; }
.hero { background: linear-gradient(135deg, #881337, #e11d48); color: #fff; padding: 22px; border-radius: 16px; margin-bottom: 12px; }
.tag { background: rgba(255,255,255,0.22); padding: 4px 10px; border-radius: 999px; font-size: 11px; font-weight: 700; }
.hero h1 { margin: 10px 0 6px; font-size: 22px; }
.cta { display: inline-block; margin-top: 8px; background: #fff; color: #9f1239; padding: 8px 16px; border-radius: 8px; text-decoration: none; font-weight: 700; font-size: 13px; }
.projects { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 10px; margin-bottom: 12px; }
.card { background: #fff; padding: 14px; border-radius: 12px; border: 1px solid #fecdd3; }
.card h3 { margin: 0 0 6px; color: #e11d48; font-size: 15px; }
.card p { margin: 0; font-size: 12.5px; color: #475569; }
.skills { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 12px; }
.skills span { background: #ffe4e6; color: #9f1239; padding: 5px 12px; border-radius: 999px; font-size: 12px; font-weight: bold; }
footer { text-align: center; font-size: 12px; color: #64748b; padding: 8px; }""",
      expectedPreview = "Full mini-portfolio with white navbar, deep rose hero card, 2-column project cards, skill badges, and footer.",
      stepByStepExplanation = listOf(
        "Top navigation bar aligns brand and anchor links horizontally using Flexbox.",
        "Gradient hero card uses strong contrast and rounded white CTA button.",
        "Projects container auto-reflows between 1 and 2 columns cleanly using CSS Grid auto-fit.",
        "Skill pills wrap gracefully across narrow screens via flex-wrap."
      ),
      howToCustomize = listOf("Swap your own name, bio, and project links.", "Change gradient colors inside .hero.", "Add a 3rd featured project article inside <main>."),
      realWorldUsage = "Job applications, freelance developer showcases, and internship resumes."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_02",
      number = 2,
      title = "Student Profile Website",
      difficulty = "Beginner",
      description = "Academic profile showcasing student badge, college bio, semester grades table, and skill progress bars.",
      requirements = listOf("Monogram circular avatar badge", "Semantic academic grades table", "Native HTML5 <progress> meters"),
      htmlCode = """<div class="profile-page">
  <header class="p-head">
    <div class="av">DR</div>
    <div><h2>Divya Ramesh</h2><p>B.Tech CSE &bull; Semester 6 &bull; CGPA 9.2</p></div>
  </header>
  <section class="card">
    <h3>Academic Highlights</h3>
    <table>
      <tr><th>Course</th><th>Grade</th></tr>
      <tr><td>Web Technologies</td><td>O (98)</td></tr>
      <tr><td>Data Structures</td><td>A+ (94)</td></tr>
    </table>
  </section>
  <section class="card">
    <h3>Core Skills</h3>
    <label>HTML5 &amp; Semantics <progress value="95" max="100"></progress></label>
    <label>CSS3 Responsive Layouts <progress value="90" max="100"></progress></label>
  </section>
</div>""",
      cssCode = """.profile-page { font-family: system-ui, sans-serif; display: grid; gap: 12px; }
.p-head { display: flex; align-items: center; gap: 14px; background: linear-gradient(135deg, #9f1239, #e11d48); color: #fff; padding: 16px; border-radius: 14px; }
.av { width: 54px; height: 54px; border-radius: 50%; background: #fff; color: #9f1239; display: grid; place-items: center; font-weight: 900; font-size: 18px; flex-shrink: 0; }
.p-head h2 { margin: 0; font-size: 18px; }
.p-head p { margin: 4px 0 0; font-size: 12.5px; color: #ffe4e6; }
.card { background: #fff; padding: 14px; border-radius: 12px; border: 1px solid #fecdd3; display: grid; gap: 8px; }
.card h3 { margin: 0; color: #881337; font-size: 15px; }
table { width: 100%; border-collapse: collapse; font-size: 13px; }
th, td { border: 1px solid #fecdd3; padding: 7px; text-align: left; }
th { background: #fff1f2; color: #9f1239; }
label { display: grid; gap: 4px; font-size: 12.5px; font-weight: 600; }
progress { width: 100%; accent-color: #e11d48; }""",
      expectedPreview = "Gradient student profile header with circular initials, rose-bordered grades table, and skill progress meters.",
      stepByStepExplanation = listOf(
        "Flexbox header locks avatar size cleanly with flex-shrink: 0.",
        "Academic marks display inside a collapsed-border semantic table.",
        "Native <progress> elements tinted via accent-color visualize proficiency cleanly."
      ),
      howToCustomize = listOf("Update CGPA, subjects, and semester grades.", "Add GitHub/LinkedIn links below header."),
      realWorldUsage = "Campus placement portals and student digital portfolios."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_03",
      number = 3,
      title = "College Website",
      difficulty = "Intermediate",
      description = "Multi-section college portal with maroon campus header, navigation strip, admissions notice, department cards, and footer.",
      requirements = listOf("Semantic header, nav, main, footer landmarks", "3-column responsive departments grid", "Admissions announcement card"),
      htmlCode = """<div class="college">
  <header class="c-bar"><h2>Apex Institute of Technology</h2><span>NAAC A+ Accredited Campus</span></header>
  <nav class="c-nav"><a href="#">About</a><a href="#">Departments</a><a href="#">Admissions</a><a href="#">Campus</a></nav>
  <section class="notice"><strong>Admissions Open 2026:</strong> B.Tech CSE, AI &amp; Web Engineering tracks now open.</section>
  <main class="depts">
    <div class="dept"><h4>CSE</h4><p>Systems, AI &amp; Cloud</p></div>
    <div class="dept"><h4>ECE</h4><p>Embedded &amp; IoT</p></div>
    <div class="dept"><h4>IT</h4><p>Web &amp; Cyber Security</p></div>
  </main>
  <footer class="c-foot">Apex Campus &bull; Bengaluru &bull; info@apex.edu</footer>
</div>""",
      cssCode = """.college { font-family: system-ui, sans-serif; display: grid; gap: 10px; }
.c-bar { background: #881337; color: #fff; padding: 16px; border-radius: 14px; }
.c-bar h2 { margin: 0 0 4px; font-size: 18px; }
.c-bar span { font-size: 12px; color: #fecdd3; }
.c-nav { display: flex; flex-wrap: wrap; gap: 8px; background: #fff; padding: 10px 12px; border-radius: 10px; border: 1px solid #fecdd3; }
.c-nav a { text-decoration: none; color: #9f1239; font-weight: bold; font-size: 13px; padding: 4px 8px; border-radius: 6px; background: #fff1f2; }
.notice { background: #fffbeb; border-left: 4px solid #d97706; padding: 10px 12px; border-radius: 8px; font-size: 13px; color: #78350f; }
.depts { display: grid; grid-template-columns: repeat(auto-fit, minmax(100px, 1fr)); gap: 8px; }
.dept { background: #fff; padding: 12px; border-radius: 10px; border: 1px solid #fecdd3; text-align: center; }
.dept h4 { margin: 0 0 4px; color: #e11d48; }
.dept p { margin: 0; font-size: 12px; color: #475569; }
.c-foot { text-align: center; font-size: 12px; color: #64748b; padding: 6px; }""",
      expectedPreview = "Official campus banner, pink nav links, amber Admissions callout, 3 department tiles, and campus footer.",
      stepByStepExplanation = listOf(
        "Combines institution branding header with responsive wrapping nav bar.",
        "Highlighted amber announcement draws quick attention to 2026 admissions.",
        "Grid auto-fit displays department cards neatly side-by-side or stacked."
      ),
      howToCustomize = listOf("Replace college name and department summaries.", "Add an upcoming events table below departments."),
      realWorldUsage = "University homepages and school club microsites."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_04",
      number = 4,
      title = "Login Page",
      difficulty = "Beginner",
      description = "Modern centered authentication card featuring accessible labels, email/password inputs, show/remember toggle, and styled sign-in button.",
      requirements = listOf("Centered Flexbox/Grid stage", "HTML5 email & password minlength validation", "High-contrast accessible labels & button"),
      htmlCode = """<div class="auth-stage">
  <form class="auth-card">
    <div class="logo">PB</div>
    <h2>Welcome Back</h2>
    <p>Sign in to continue your HTML &amp; CSS track.</p>
    <label for="em">Email Address</label>
    <input id="em" type="email" required placeholder="alex@pbrain.edu">
    <label for="pw">Password</label>
    <input id="pw" type="password" minlength="6" required placeholder="Minimum 6 characters">
    <div class="meta-row">
      <label class="chk"><input type="checkbox" checked> Remember me</label>
      <a href="#reset">Forgot?</a>
    </div>
    <button type="submit">Sign In</button>
  </form>
</div>""",
      cssCode = """.auth-stage { min-height: 320px; display: grid; place-items: center; padding: 12px; background: #fff1f2; font-family: system-ui, sans-serif; border-radius: 14px; }
.auth-card { width: 100%; max-width: 310px; background: #fff; padding: 20px; border-radius: 16px; border: 1px solid #fecdd3; box-shadow: 0 12px 26px rgba(15,23,42,0.08); display: grid; gap: 8px; }
.logo { width: 42px; height: 42px; border-radius: 12px; background: #e11d48; color: #fff; display: grid; place-items: center; font-weight: 900; }
.auth-card h2 { margin: 4px 0 0; font-size: 20px; color: #0f172a; }
.auth-card p { margin: 0 0 6px; font-size: 12.5px; color: #64748b; }
label { font-size: 12.5px; font-weight: 700; color: #334155; }
input[type="email"], input[type="password"] { width: 100%; box-sizing: border-box; padding: 10px; border: 1px solid #cbd5e1; border-radius: 8px; }
.meta-row { display: flex; justify-content: space-between; align-items: center; font-size: 12px; }
.meta-row a { color: #e11d48; text-decoration: none; font-weight: bold; }
.chk { display: flex; align-items: center; gap: 5px; font-weight: 500; }
button { margin-top: 4px; background: linear-gradient(135deg, #e11d48, #9f1239); color: #fff; border: none; padding: 11px; border-radius: 10px; font-weight: bold; cursor: pointer; }""",
      expectedPreview = "Floating crisp white Login card centered on soft pink stage with rose PB monogram and gradient Sign In CTA.",
      stepByStepExplanation = listOf(
        "Outer stage centers the form card using Grid `place-items: center`.",
        "HTML5 validation checks email structure and 6-character minimum password.",
        "Flex meta row separates 'Remember me' checkbox and 'Forgot?' link cleanly."
      ),
      howToCustomize = listOf("Add a 'Create Account' footer link.", "Add `input:focus` rose border highlight."),
      realWorldUsage = "SaaS login modals, student portals, and dashboards."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_05",
      number = 5,
      title = "Registration Page",
      difficulty = "Intermediate",
      description = "Structured multi-field signup form featuring name, email, track dropdown, radio mode selector, terms checkbox, and validation.",
      requirements = listOf("Text, Email, Password, Select dropdown, Radio & Checkbox controls", "Paired <label for> on every input", "Responsive 2-column field row on tablet+ screens"),
      htmlCode = """<form class="reg-card">
  <h2>Create Pbrain Account</h2>
  <div class="two-col">
    <div><label for="fn">First Name</label><input id="fn" type="text" required placeholder="Ananya"></div>
    <div><label for="ln">Last Name</label><input id="ln" type="text" required placeholder="Sharma"></div>
  </div>
  <label for="re">Email</label>
  <input id="re" type="email" required placeholder="ananya@pbrain.edu">
  <label for="tr">Learning Track</label>
  <select id="tr"><option>HTML5 &amp; CSS3 Mastery</option><option>Java 25 LTS</option><option>Python</option></select>
  <fieldset class="grp">
    <legend>Experience Level</legend>
    <label><input type="radio" name="lvl" checked> Beginner</label>
    <label><input type="radio" name="lvl"> Intermediate</label>
  </fieldset>
  <label class="terms"><input type="checkbox" required> I accept Terms &amp; Privacy Policy</label>
  <button type="submit">Register Free</button>
</form>""",
      cssCode = """* { box-sizing: border-box; }
.reg-card { font-family: system-ui, sans-serif; background: #fff; padding: 18px; border-radius: 16px; border: 1px solid #fecdd3; display: grid; gap: 9px; }
h2 { margin: 0 0 4px; color: #9f1239; font-size: 19px; }
.two-col { display: grid; grid-template-columns: repeat(auto-fit, minmax(120px, 1fr)); gap: 8px; }
label { display: block; font-size: 12px; font-weight: 700; color: #334155; margin-bottom: 3px; }
input[type="text"], input[type="email"], select { width: 100%; padding: 9px; border: 1px solid #cbd5e1; border-radius: 8px; background: #fff; }
.grp { border: 1px solid #fecdd3; border-radius: 10px; padding: 8px 12px; display: flex; gap: 14px; }
.grp label, .terms { display: flex; align-items: center; gap: 6px; font-weight: 600; margin: 0; }
button { background: #e11d48; color: #fff; border: none; padding: 11px; border-radius: 10px; font-weight: bold; font-size: 14px; }""",
      expectedPreview = "Polished registration form with responsive First/Last Name split, dropdown, radio fieldset, terms check, and rose button.",
      stepByStepExplanation = listOf(
        "Responsive `.two-col` stacks names cleanly on narrow phones and splits side-by-side on wider widths.",
        "Fieldset + Legend group Beginner/Intermediate radio choices cleanly.",
        "Required checkbox ensures Terms acceptance."
      ),
      howToCustomize = listOf("Add a Password + Confirm Password pair.", "Style `:valid` / `:invalid` input borders."),
      realWorldUsage = "Course enrollments, event registrations, and app signups."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_06",
      number = 6,
      title = "Online Learning Website",
      difficulty = "Intermediate",
      description = "E-learning storefront featuring top navbar, active course progress banner, and structured course catalog cards with tags.",
      requirements = listOf("Course catalog grid", "Category filter pills", "Progress indicator bar"),
      htmlCode = """<div class="edu">
  <header class="eh"><strong>LearnHub</strong><span class="badge">Pro Track</span></header>
  <section class="continue">
    <h4>Continue: CSS Grid &amp; Flexbox</h4>
    <progress value="68" max="100"></progress>
    <small>68% completed &bull; 14 lessons remaining</small>
  </section>
  <main class="catalog">
    <article class="course"><span class="lvl">Beginner</span><h4>HTML5 Semantics</h4><p>47 structured lessons + quizzes</p></article>
    <article class="course"><span class="lvl">Intermediate</span><h4>CSS3 Layouts</h4><p>59 lessons + live browser preview</p></article>
  </main>
</div>""",
      cssCode = """.edu { font-family: system-ui, sans-serif; display: grid; gap: 12px; }
.eh { display: flex; justify-content: space-between; align-items: center; background: #0f172a; color: #fff; padding: 12px 16px; border-radius: 12px; }
.badge { background: #e11d48; padding: 3px 10px; border-radius: 999px; font-size: 11px; font-weight: bold; }
.continue { background: linear-gradient(135deg, #fff, #fff1f2); border: 1px solid #fecdd3; padding: 14px; border-radius: 12px; display: grid; gap: 6px; }
.continue h4 { margin: 0; color: #881337; }
progress { width: 100%; accent-color: #e11d48; height: 10px; }
.catalog { display: grid; grid-template-columns: repeat(auto-fit, minmax(140px, 1fr)); gap: 10px; }
.course { background: #fff; border: 1px solid #fecdd3; border-radius: 12px; padding: 14px; }
.lvl { background: #ffe4e6; color: #9f1239; font-size: 10.5px; font-weight: bold; padding: 3px 8px; border-radius: 999px; }
.course h4 { margin: 8px 0 4px; }
.course p { margin: 0; font-size: 12.5px; color: #475569; }""",
      expectedPreview = "Dark header, pink-tinted active course progress banner at 68%, and responsive HTML5/CSS3 course tiles.",
      stepByStepExplanation = listOf(
        "Combines dark top navigation header with warm pink progress dashboard card.",
        "Catalog grid auto-adapts cleanly across phones and tablets.",
        "Level badges highlight difficulty visually at a glance."
      ),
      howToCustomize = listOf("Add course pricing or star ratings.", "Add a 3rd Full-Stack Projects card."),
      realWorldUsage = "EdTech dashboards, MOOC catalogs, and training portals."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_07",
      number = 7,
      title = "Restaurant Website",
      difficulty = "Intermediate",
      description = "Warm editorial cafe & bistro menu page showcasing chef banner, signature dishes grid with prices, and reservation hours.",
      requirements = listOf("Editorial typography", "Signature menu pricing list", "Opening hours & location footer"),
      htmlCode = """<div class="bistro">
  <header class="b-hero">
    <span class="est">EST. 2018 &bull; ARTISAN BISTRO</span>
    <h1>Crimson Spoon Kitchen</h1>
    <p>Wood-fired bowls, fresh sourdough &amp; handcrafted desserts.</p>
  </header>
  <section class="menu">
    <h3>Today&apos;s Menu</h3>
    <div class="dish"><div><strong>Margherita Flatbread</strong><span>Tomato, basil, mozzarella</span></div><strong>&#8377;340</strong></div>
    <div class="dish"><div><strong>Truffle Mushroom Pasta</strong><span>Fresh herb cream sauce</span></div><strong>&#8377;460</strong></div>
    <div class="dish"><div><strong>Berry Panna Cotta</strong><span>Vanilla bean &amp; rose coulis</span></div><strong>&#8377;240</strong></div>
  </section>
  <footer class="hours">Open Daily: 11:00 AM – 10:30 PM &bull; Table Reservations: +91 80 4455 6677</footer>
</div>""",
      cssCode = """.bistro { font-family: Georgia, serif; display: grid; gap: 12px; }
.b-hero { background: linear-gradient(135deg, #4c0519, #9f1239); color: #fff; padding: 20px; border-radius: 16px; text-align: center; }
.est { font-family: sans-serif; font-size: 10.5px; letter-spacing: 1.5px; color: #fecdd3; font-weight: bold; }
.b-hero h1 { margin: 8px 0 4px; font-size: 23px; }
.b-hero p { margin: 0; font-family: sans-serif; font-size: 13px; color: #ffe4e6; }
.menu { background: #fff; padding: 16px; border-radius: 14px; border: 1px solid #fecdd3; font-family: sans-serif; display: grid; gap: 10px; }
.menu h3 { margin: 0; color: #881337; border-bottom: 2px solid #ffe4e6; padding-bottom: 6px; }
.dish { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
.dish span { display: block; font-size: 12px; color: #64748b; }
.hours { font-family: sans-serif; text-align: center; font-size: 12px; background: #fff1f2; padding: 10px; border-radius: 10px; color: #9f1239; font-weight: bold; }""",
      expectedPreview = "Maroon editorial bistro hero, menu list aligning dishes left and Rupee prices right, and opening hours strip.",
      stepByStepExplanation = listOf(
        "Combines warm Georgia serif headline with crisp sans-serif menu descriptions.",
        "Flexbox `.dish` row aligns item name/description left and price cleanly right.",
        "Border-bottom divider creates refined restaurant menu separation."
      ),
      howToCustomize = listOf("Add a 'Book a Table' form section.", "Split Starters and Desserts into separate sections."),
      realWorldUsage = "Cafes, bakeries, restaurants, and catering menus."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_08",
      number = 8,
      title = "Product Landing Page",
      difficulty = "Intermediate",
      description = "High-converting SaaS/hardware product landing page with hero value prop, 3 feature highlights, and customer quote.",
      requirements = listOf("Above-the-fold hero with dual badge & CTA", "3-column responsive feature cards", "Social proof testimonial strip"),
      htmlCode = """<div class="lp">
  <section class="hero">
    <span class="pill">NEW RELEASE v2.0</span>
    <h1>StudioKey Mechanical Pro</h1>
    <p>Ultra-tactile low-profile wireless keyboard built for fast developers.</p>
    <div class="actions"><a href="#buy" class="btn-buy">Order Now &bull; $89</a></div>
  </section>
  <section class="feats">
    <div class="f"><strong>60-Hr Battery</strong><span>USB-C rapid charge</span></div>
    <div class="f"><strong>Multi-Device</strong><span>3 Bluetooth hosts</span></div>
    <div class="f"><strong>Aluminum Body</strong><span>CNC precision frame</span></div>
  </section>
  <blockquote class="review">&ldquo;Best compact coding keyboard I have ever owned.&rdquo; — Karan V.</blockquote>
</div>""",
      cssCode = """.lp { font-family: system-ui, sans-serif; display: grid; gap: 12px; }
.hero { background: #0f172a; color: #fff; padding: 22px; border-radius: 16px; text-align: center; }
.pill { background: #e11d48; padding: 4px 10px; border-radius: 999px; font-size: 10.5px; font-weight: bold; }
.hero h1 { margin: 10px 0 6px; font-size: 22px; }
.hero p { margin: 0 0 14px; font-size: 13px; color: #cbd5e1; }
.btn-buy { display: inline-block; background: #e11d48; color: #fff; text-decoration: none; font-weight: bold; padding: 10px 20px; border-radius: 10px; }
.feats { display: grid; grid-template-columns: repeat(auto-fit, minmax(100px, 1fr)); gap: 8px; }
.f { background: #fff; border: 1px solid #fecdd3; border-radius: 12px; padding: 12px; text-align: center; }
.f strong { display: block; color: #9f1239; font-size: 13.5px; }
.f span { font-size: 11.5px; color: #64748b; }
.review { margin: 0; background: #fff1f2; color: #881337; padding: 12px; border-radius: 10px; text-align: center; font-style: italic; font-weight: 600; font-size: 13px; }""",
      expectedPreview = "Sleek dark hero banner with rose Order Now CTA, 3 feature grid tiles, and customer review strip.",
      stepByStepExplanation = listOf(
        "Dark high-contrast hero focuses attention cleanly on the primary CTA.",
        "Feature tiles wrap dynamically across narrow or wide preview viewports.",
        "Testimonial blockquote adds social trust cleanly at the bottom."
      ),
      howToCustomize = listOf("Swap product title, specs, and pricing tiers.", "Add a specification table below features."),
      realWorldUsage = "App launch microsites, hardware launches, and marketing campaigns."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_09",
      number = 9,
      title = "Image Gallery",
      difficulty = "Intermediate",
      description = "Responsive CSS Grid visual gallery showcasing crisp SVG graphic cards, aspect ratios, and captions.",
      requirements = listOf("Grid auto-fit gallery columns", "Consistent aspect-ratio frames", "Semantic <figure> + <figcaption> pairs"),
      htmlCode = """<section class="gal-wrap">
  <h3>Design Showcase Gallery</h3>
  <div class="gallery">
    <figure><div class="art a1">01 &bull; Typography</div><figcaption>Clean Hierarchy</figcaption></figure>
    <figure><div class="art a2">02 &bull; Flexbox</div><figcaption>Dynamic Navbars</figcaption></figure>
    <figure><div class="art a3">03 &bull; CSS Grid</div><figcaption>2D Dashboards</figcaption></figure>
    <figure><div class="art a4">04 &bull; Variables</div><figcaption>Theme Tokens</figcaption></figure>
  </div>
</section>""",
      cssCode = """.gal-wrap { font-family: system-ui, sans-serif; }
.gal-wrap h3 { margin: 0 0 10px; color: #881337; }
.gallery { display: grid; grid-template-columns: repeat(auto-fit, minmax(130px, 1fr)); gap: 10px; }
figure { margin: 0; background: #fff; border: 1px solid #fecdd3; border-radius: 12px; overflow: hidden; box-shadow: 0 4px 12px rgba(15,23,42,0.06); }
.art { aspect-ratio: 16 / 10; display: grid; place-items: center; color: #fff; font-weight: bold; font-size: 13px; }
.a1 { background: linear-gradient(135deg, #881337, #e11d48); }
.a2 { background: linear-gradient(135deg, #9f1239, #fb7185); }
.a3 { background: linear-gradient(135deg, #0f172a, #be123c); }
.a4 { background: linear-gradient(135deg, #be123c, #f59e0b); }
figcaption { padding: 8px 10px; font-size: 12.5px; font-weight: 600; color: #334155; }""",
      expectedPreview = "4-card gradient visual showcase gallery reflowing smoothly across Mobile, Tablet, and Desktop viewport toggles.",
      stepByStepExplanation = listOf(
        "CSS Grid `repeat(auto-fit, minmax(130px, 1fr))` handles responsive multi-column reflow automatically.",
        "Each `<figure>` uses `overflow: hidden` so gradients respect rounded borders cleanly.",
        "Aspect ratio locks every artwork box uniformly."
      ),
      howToCustomize = listOf("Replace gradient `.art` boxes with `<img alt src>` photos.", "Add `:hover` image zoom inside `.art`."),
      realWorldUsage = "Photography portfolios, Dribbble-style galleries, and store catalogs."
    ),
    HtmlCssMiniProject(
      id = "hc_proj_10",
      number = 10,
      title = "Responsive Personal Website",
      difficulty = "Advanced",
      description = "Full fluid personal hub utilizing CSS custom variables, clamp() typography, @media query split layout, and sticky header.",
      requirements = listOf("CSS `:root` custom variables & `clamp()` fluid type", "Mobile-first `@media (min-width: 520px)` 2-column switch", "Sticky navigation & accessible footer"),
      htmlCode = """<div class="site">
  <header class="st-head"><strong>Meera.design</strong><nav><a href="#about">About</a><a href="#work">Work</a></nav></header>
  <main class="grid-main">
    <section id="about" class="card bio">
      <span class="chip">Open for Roles</span>
      <h1>Creative Web Builder</h1>
      <p>Writing fast semantic HTML5 and adaptive modern CSS for phones, tablets, and desktops.</p>
    </section>
    <aside id="work" class="card stats">
      <h3>Highlights</h3>
      <ul><li>100+ UI Components</li><li>WCAG AA Certified</li><li>Mobile-First CSS</li></ul>
    </aside>
  </main>
  <footer class="st-foot">Built with Modern HTML5 &amp; CSS3 &bull; Resize Preview!</footer>
</div>""",
      cssCode = """:root { --rose: #e11d48; --deep: #881337; }
.site { font-family: system-ui, sans-serif; display: grid; gap: 10px; }
.st-head { position: sticky; top: 0; display: flex; justify-content: space-between; align-items: center; background: #fff; padding: 10px 14px; border-radius: 12px; border: 1px solid #fecdd3; }
.st-head strong { color: var(--deep); }
.st-head nav { display: flex; gap: 10px; }
.st-head a { color: var(--rose); text-decoration: none; font-weight: bold; font-size: 13px; }
.grid-main { display: grid; grid-template-columns: 1fr; gap: 10px; }
.card { background: #fff; padding: 16px; border-radius: 14px; border: 1px solid #fecdd3; }
.chip { background: #ffe4e6; color: var(--deep); font-size: 11px; font-weight: bold; padding: 3px 9px; border-radius: 999px; }
.bio h1 { font-size: clamp(1.2rem, 3.5vw, 1.7rem); margin: 8px 0 4px; color: #0f172a; }
.stats ul { padding-left: 18px; margin: 6px 0 0; font-size: 13px; color: #334155; }
.st-foot { text-align: center; font-size: 12px; color: #64748b; }
@media (min-width: 520px) { .grid-main { grid-template-columns: 1.5fr 1fr; } }""",
      expectedPreview = "Single-column stacked bio + highlights on Mobile, automatically shifting to 1.5:1 split layout in Tablet/Desktop mode!",
      stepByStepExplanation = listOf(
        "Global `--rose` and `--deep` custom tokens ensure unified brand styling.",
        "Heading scales smoothly between 1.2rem and 1.7rem using `clamp()`.",
        "Above 520px width, `@media` splits `<section>` bio and `<aside>` highlights side-by-side!"
      ),
      howToCustomize = listOf("Toggle Mobile -> Tablet inside Live Preview to watch `@media` switch columns!", "Add a contact form section below."),
      realWorldUsage = "Personal developer sites, consultant pages, and digital resumes."
    )
  )
}
