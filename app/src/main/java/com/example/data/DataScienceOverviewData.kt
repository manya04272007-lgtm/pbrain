package com.example.data

import com.example.model.DsInfoTopic
import com.example.model.DsOverviewInfo
import com.example.model.DsStackComparisonRow
import com.example.model.DsTimelineEntry

object DataScienceOverviewData {

  val info = DsOverviewInfo(
    introHighlights = listOf(
      DsInfoTopic(
        id = "ds_ov_1",
        title = "What is Data Science?",
        summary = "Data Science is an interdisciplinary field combining statistics, computer programming (Python and R), mathematics, and business domain expertise to extract reliable insights and build predictive systems from raw data.",
        bulletPoints = listOf(
          "Answers 4 levels of questions: Descriptive (What happened?), Diagnostic (Why?), Predictive (What will happen?), and Prescriptive (What should we do?).",
          "Works equally on structured tabular DataFrames and unstructured text, logs, images, and audio.",
          "Bridges raw data pipelines with decision-ready dashboards and machine learning models."
        )
      ),
      DsInfoTopic(
        id = "ds_ov_2",
        title = "Why Learn Data Science Today?",
        summary = "Every modern company logs millions of events daily—from clicks and transactions to hospital vitals and logistics GPS routes. Raw records create value only when cleaned, analyzed, and modeled properly.",
        bulletPoints = listOf(
          "High impact across healthcare, e-commerce, banking fraud detection, climate modeling, and software products.",
          "Strong career demand for Data Analysts, Data Scientists, ML Engineers, Analytics Engineers, and AI Specialists."
        )
      )
    ),
    historyTimeline = listOf(
      DsTimelineEntry(
        era = "1962 – 1974",
        milestone = "John Tukey & Peter Naur Coined Early Terms",
        details = "John Tukey wrote 'The Future of Data Analysis' advocating exploratory data inspection alongside mathematical statistics; Peter Naur proposed 'Datalogy / Data Science'."
      ),
      DsTimelineEntry(
        era = "1996 – 2001",
        milestone = "William S. Cleveland Formalized Data Science",
        details = "Cleveland published an action plan establishing Data Science as an applied discipline combining computing with data analysis."
      ),
      DsTimelineEntry(
        era = "2008 – 2012",
        milestone = "Modern Tech Role & Open-Source Ecosystem",
        details = "D.J. Patil and Jeff Hammerbacher popularized 'Data Scientist'; NumPy, Pandas (2008), Scikit-Learn, and Hadoop exploded adoption."
      ),
      DsTimelineEntry(
        era = "2015 – Present",
        milestone = "Cloud Warehouses, Deep Learning & Foundation Models",
        details = "Spark, BigQuery, PyTorch, Transformers, and AI-assisted analytics unified classical BI, Big Data, and Generative AI."
      )
    ),
    lifecycleStages = listOf(
      "1. Business Understanding" to "Define the measurable question, KPI metric, cost of errors, and delivery format before writing code.",
      "2. Data Collection" to "Gather records via REST APIs, CSV logs, Parquet files, sensors, or web events with clear schema tracking.",
      "3. Data Cleaning & Preprocessing" to "Resolve missing values, deduplicate rows, standardize timestamps/units, and handle outliers cleanly.",
      "4. Exploratory Data Analysis (EDA)" to "Compute summary stats, correlations, and charts to discover patterns, bias, and anomalies.",
      "5. Feature Engineering & Modeling" to "Create informative features and train classification, regression, or clustering algorithms.",
      "6. Evaluation & Deployment" to "Validate on unseen test sets using proper metrics, monitor drift, and communicate results clearly."
    ),
    roleResponsibilities = listOf(
      DsInfoTopic(
        id = "ds_role_analyst",
        title = "Data Analyst vs Data Scientist vs Data Engineer",
        summary = "Real teams collaborate across specialized data roles so pipelines, analysis, and models stay reliable in production.",
        bulletPoints = listOf(
          "Data Engineer: Builds ETL/ELT pipelines, cloud data lakes, streaming ingestion, and ensures reliable data storage.",
          "Data Analyst: Analyzes tabular metrics, builds dashboards, runs A/B report summaries, and answers business KPI questions.",
          "Data Scientist: Performs deep EDA, designs statistical tests/experiments, builds ML predictive models, and tells the quantitative story."
        )
      )
    ),
    stackComparison = listOf(
      DsStackComparisonRow(
        tool = "Python (NumPy/Pandas/Sklearn)",
        primaryRole = "General Programming, ETL & ML Modeling",
        strength = "Huge open-source ecosystem from CSV wrangling to Deep Learning",
        idealUseCase = "Production ML pipelines, automation, NLP, notebooks"
      ),
      DsStackComparisonRow(
        tool = "R (dplyr / ggplot2 / tidyr)",
        primaryRole = "Statistical Inference & Publication Plots",
        strength = "Built-in vectorized stats formulas and expressive data frames",
        idealUseCase = "Bio-statistics, A/B testing, academic research, econometrics"
      ),
      DsStackComparisonRow(
        tool = "Parquet & Polar DataFrames (PyArrow / Polars)",
        primaryRole = "High-Speed Columnar Analytics & ETL",
        strength = "Zero-copy SIMD vectorized filtering, joins, and grouping on millions of rows",
        idealUseCase = "Extracting cohorts, transforming large tabular files, feature prep"
      )
    ),
    samplePipelinePython = """# Quick End-to-End Mini Analytics Pipeline (Standard Python)
orders = [
    {"city": "Bengaluru", "amount": 1200},
    {"city": "Mumbai", "amount": 850},
    {"city": "Bengaluru", "amount": 1500},
    {"city": "Delhi", "amount": None}
]
valid = [row for row in orders if row["amount"] is not None]
avg_order = sum(r["amount"] for r in valid) / len(valid)
blr_total = sum(r["amount"] for r in valid if r["city"] == "Bengaluru")
print(f"Valid Orders: {len(valid)} | Avg: {avg_order:.2f} | Bengaluru Total: {blr_total}")""",
    samplePipelineOutput = "Valid Orders: 3 | Avg: 1183.33 | Bengaluru Total: 2700"
  )
}
