package com.example.data.cyber

import com.example.model.CyberLabQa
import com.example.model.CyberLevel
import com.example.model.CyberPythonLab

object CyberSecurityPythonLabsAdvancedData {

  val labs: List<CyberPythonLab> = listOf(
    // LAB 11: CPU Usage Monitoring & Cryptojacking Anomaly Detector
    CyberPythonLab(
      id = "cs_py_11",
      number = 11,
      title = "CPU Usage Monitoring & Cryptojacking Detector",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Monitor time-series CPU utilization samples to detect sustained cryptojacking spikes and anomalous compute bursts.",
      aim = "To compute rolling baseline CPU statistics (mean, peak, sustained threshold breaches, Z-scores) from telemetry samples and generate a CPU Usage Graph & Histogram.",
      theory = "Unauthorized cryptominers (cryptojacking) and runaway fork-bombs manifest as sustained high CPU utilization (>80%) outside scheduled batch windows. Tracking Z-scores and consecutive minutes above threshold separates brief legitimate compilation bursts from persistent unauthorized compute abuse.",
      algorithm = listOf(
        "Read comma-separated CPU% telemetry values from stdin (fallback to realistic 16-minute host trace).",
        "Compute sample mean, standard deviation, peak utilization, and Z-score per interval.",
        "Flag sustained high-CPU runs (3+ consecutive intervals >= 80%) as potential cryptojacking/runaway alerts.",
        "Plot a CPU Usage Line Graph with alert zone shading alongside a Utilization Histogram."
      ),
      sourceCode = """import statistics
import sys
import matplotlib.pyplot as plt

DEFAULT_CPU = "18,22,20,24,19,84,89,93,95,91,88,32,25,21,23,20"

raw = sys.stdin.read().strip() or DEFAULT_CPU
samples = []
for tok in raw.replace("\n", ",").split(","):
    tok = tok.strip()
    if tok:
        try:
            samples.append(max(0.0, min(100.0, float(tok))))
        except ValueError:
            pass
if not samples:
    samples = [20.0, 24.0, 86.0, 91.0, 89.0, 22.0]

minutes = [f"T{i+1}" for i in range(len(samples))]
mean_cpu = statistics.mean(samples)
std_cpu = statistics.pstdev(samples) if len(samples) > 1 else 0.0
peak_cpu = max(samples)

ALERT_LIMIT = 80.0
high_indices = [i for i, v in enumerate(samples) if v >= ALERT_LIMIT]
streak, max_streak = 0, 0
for v in samples:
    streak = streak + 1 if v >= ALERT_LIMIT else 0
    max_streak = max(max_streak, streak)

verdict = "SUSTAINED CPU ANOMALY (Check Cryptominer/Runaway Process)" if max_streak >= 3 else (
    "TRANSIENT SPIKE" if high_indices else "HEALTHY BASELINE"
)
print(f"Samples={len(samples)} | Mean={mean_cpu:.1f}% | Std={std_cpu:.1f}% | Peak={peak_cpu:.1f}% | Max>=80% Streak={max_streak}")
print(f"Diagnostic Verdict: {verdict}")
for lbl, val in zip(minutes, samples):
    z = (val - mean_cpu) / std_cpu if std_cpu > 0 else 0.0
    tag = "ALERT" if val >= ALERT_LIMIT else "OK"
    print(f"  {lbl:3s} | CPU={val:5.1f}% | Z={z:+5.2f} | {tag}")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
ax1.plot(minutes, samples, marker="o", color="#2563EB", linewidth=2.2, label="Host CPU %")
ax1.axhspan(ALERT_LIMIT, 102, color="#FCA5A5", alpha=0.25, label="Alert Zone (>=80%)")
ax1.axhline(ALERT_LIMIT, color="#DC2626", linestyle="--", linewidth=1.3)
if high_indices:
    ax1.scatter([minutes[i] for i in high_indices], [samples[i] for i in high_indices],
                color="#DC2626", s=70, zorder=5, label="Threshold Breach")
ax1.set_ylim(0, 105)
ax1.set_xlabel("Telemetry Interval")
ax1.set_ylabel("CPU Utilization (%)")
ax1.set_title("CPU Usage Graph (Time Series)")
ax1.tick_params(axis="x", rotation=35, labelsize=7.5)
ax1.legend(loc="upper right", fontsize=7.5)
ax1.grid(True, linestyle="--", alpha=0.35)

ax2.hist(samples, bins=[0, 20, 40, 60, 80, 100], color="#0F766E", edgecolor="white", alpha=0.88)
ax2.axvline(mean_cpu, color="#D97706", linestyle="--", linewidth=1.6, label=f"Mean ({mean_cpu:.1f}%)")
ax2.set_xlabel("CPU Usage Bucket (%)")
ax2.set_ylabel("Interval Count")
ax2.set_title("CPU Utilization Distribution")
ax2.legend(loc="upper center", fontsize=8)
ax2.grid(axis="y", linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = "18,22,20,24,19,84,89,93,95,91,88,32,25,21,23,20",
      sampleInputDescription = "Comma-separated CPU utilization percentages (0-100) across sequential minutes.",
      expectedOutput = """Samples=16 | Mean=47.5% | Std=32.8% | Peak=95.0% | Max>=80% Streak=6
Diagnostic Verdict: SUSTAINED CPU ANOMALY (Check Cryptominer/Runaway Process)""",
      explanationSteps = listOf(
        "Sanitizes comma- or newline-separated numeric CPU telemetry safely between 0% and 100%.",
        "Computes population mean, standard deviation, and Z-score per observation.",
        "Tracks consecutive breaches above 80% to distinguish sustained cryptojacking from single-minute spikes.",
        "Plots a CPU Usage Line Graph with shaded red alert band plus a distribution Histogram."
      ),
      chartTypes = listOf("CPU Usage Graph", "Line Graph", "Histogram"),
      graphicalOutputSummary = "CPU Usage Line Graph highlighting >=80% alert zone breaches alongside a bucketed Histogram of utilization frequency.",
      advantages = listOf(
        "Avoids alert fatigue from one-off spikes by requiring streak analysis.",
        "Provides both temporal behavior and utilization distribution in one view."
      ),
      realWorldApplications = listOf(
        "Cloud VM & Kubernetes pod cryptojacking detection (Prometheus + Alertmanager).",
        "Host endpoint anomaly monitoring and resource-exhaustion DoS triage."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why is sustained high CPU duration more informative than a single peak sample?",
          "Legitimate cron jobs, backups, or JIT builds create brief spikes, whereas unauthorized cryptominers pin CPU threads continuously."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "If a compromised Linux host shows 95% CPU usage, what commands verify the culprit process?",
          "Inspect `top`/`htop`, check `ps -ef --sort=-%cpu`, inspect `/proc/<pid>/exe` and command line, and check outbound Stratum mining connections (`ss -tunap`)."
        )
      ),
      securityTakeaways = listOf(
        "Correlate sustained CPU saturation with unexpected outbound network connections.",
        "Enforce container CPU limits and alert on prolonged high-utilization streaks."
      )
    ),

    // LAB 12: Threat Detection Simulator (Scatter Plot + Threat Detection Graph + Heatmap)
    CyberPythonLab(
      id = "cs_py_12",
      number = 12,
      title = "Threat Detection & Risk Matrix Simulator",
      level = CyberLevel.ADVANCED,
      defenseGoal = "Prioritize multi-source security alerts by computing likelihood-vs-impact composite threat scores and asset risk heatmaps.",
      aim = "To evaluate simulated SOC alerts (`alert_id,vector,confidence,impact,asset_tier`) using quantitative risk scoring and render a Threat Detection Scatter Plot & Heatmap.",
      theory = "Security Operations Centers receive thousands of alerts daily. Effective Threat Detection combines detection confidence (0-100%), business impact severity (1-10), and asset criticality tier (1-3) into an actionable triage priority score so analysts contain Critical threats first.",
      algorithm = listOf(
        "Read alert rows `alert_id,vector,confidence_pct,impact_1_10,asset_tier_1_3` from stdin.",
        "Calculate composite threat risk score = `(confidence / 100) * impact * (0.7 + 0.15 * asset_tier) * 10` (capped 0-100).",
        "Assign triage SLA (`P1 CRITICAL`, `P2 HIGH`, `P3 MEDIUM`, `P4 LOW`).",
        "Build a Threat Vector x Asset Tier risk heatmap matrix.",
        "Plot a Threat Detection Scatter Plot (Confidence vs Impact sized by risk) alongside the Risk Heatmap."
      ),
      sourceCode = """import sys
from collections import defaultdict
import numpy as np
import matplotlib.pyplot as plt

DEFAULT_ALERTS = '''ALT-101,CredentialAccess,92,9,3
ALT-102,PhishingLink,78,7,2
ALT-103,LateralMovement,88,10,3
ALT-104,PortScan,65,3,1
ALT-105,PrivilegeEscalation,95,9,3
ALT-106,PolicyViolation,40,4,1
ALT-107,DataExfiltration,84,10,2
ALT-108,BruteForce,72,5,2'''

raw = sys.stdin.read().strip() or DEFAULT_ALERTS
alerts = []
for line in raw.splitlines():
    parts = [p.strip() for p in line.split(",")]
    if len(parts) != 5:
        continue
    aid, vec, conf_s, imp_s, tier_s = parts
    try:
        conf = max(0.0, min(100.0, float(conf_s)))
        imp = max(1.0, min(10.0, float(imp_s)))
        tier = max(1, min(3, int(tier_s)))
    except ValueError:
        continue
    risk = round(min(100.0, (conf / 100.0) * imp * (0.7 + 0.15 * tier) * 9.0), 1)
    prio = "P1 CRITICAL" if risk >= 75 else ("P2 HIGH" if risk >= 50 else ("P3 MEDIUM" if risk >= 28 else "P4 LOW"))
    alerts.append((aid, vec, conf, imp, tier, risk, prio))

alerts.sort(key=lambda x: x[5], reverse=True)
print(f"{'Alert':8s} | {'Vector':19s} | {'Conf':>5s} | {'Imp':>4s} | {'Tier':>4s} | {'Risk':>5s} | Priority")
print("-" * 78)
for aid, vec, conf, imp, tier, risk, prio in alerts:
    print(f"{aid:8s} | {vec:19s} | {conf:4.0f}% | {imp:4.1f} | T{tier:3d} | {risk:5.1f} | {prio}")

vectors = sorted(list({a[1] for a in alerts}))
tiers = [1, 2, 3]
vec_tier = defaultdict(list)
for _, vec, _, _, tier, risk, _ in alerts:
    vec_tier[(vec, tier)].append(risk)
heat = np.array([[max(vec_tier[(v, t)]) if vec_tier[(v, t)] else 0.0 for t in tiers] for v in vectors])

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.4, 4.1))
confs = [a[2] for a in alerts]
imps = [a[3] for a in alerts]
risks = [a[5] for a in alerts]
colors = ["#DC2626" if r >= 75 else ("#D97706" if r >= 50 else ("#2563EB" if r >= 28 else "#64748B")) for r in risks]
ax1.scatter(confs, imps, s=[max(60, r * 3.2) for r in risks], c=colors, alpha=0.82, edgecolors="#0F172A", linewidth=0.9)
for aid, _, c, imp_v, _, r, _ in alerts:
    ax1.annotate(aid, (c, imp_v), textcoords="offset points", xytext=(5, 4), fontsize=7.5, fontweight="bold")
ax1.axvline(70, color="#64748B", linestyle="--", linewidth=1.0)
ax1.axhline(7, color="#64748B", linestyle="--", linewidth=1.0)
ax1.set_xlim(25, 105)
ax1.set_ylim(1, 11.2)
ax1.set_xlabel("Detection Confidence (%)")
ax1.set_ylabel("Business Impact (1-10)")
ax1.set_title("Threat Detection Scatter Plot")
ax1.grid(True, linestyle="--", alpha=0.35)

im = ax2.imshow(heat, cmap="Reds", aspect="auto", vmin=0, vmax=100)
ax2.set_xticks(range(len(tiers)))
ax2.set_xticklabels([f"Tier {t}" for t in tiers], fontsize=8.5)
ax2.set_yticks(range(len(vectors)))
ax2.set_yticklabels(vectors, fontsize=7.5)
for i in range(len(vectors)):
    for j in range(len(tiers)):
        val = heat[i, j]
        if val > 0:
            ax2.text(j, i, f"{val:.0f}", ha="center", va="center",
                     color="white" if val >= 55 else "#0F172A", fontsize=8, fontweight="bold")
ax2.set_title("Vector x Asset Tier Heatmap")
fig.colorbar(im, ax=ax2, fraction=0.046, pad=0.04, label="Max Risk")
plt.tight_layout()
plt.show()
""",
      sampleStdin = """ALT-101,CredentialAccess,92,9,3
ALT-102,PhishingLink,78,7,2
ALT-103,LateralMovement,88,10,3
ALT-104,PortScan,65,3,1
ALT-105,PrivilegeEscalation,95,9,3
ALT-106,PolicyViolation,40,4,1
ALT-107,DataExfiltration,84,10,2""",
      sampleInputDescription = "Enter alert rows: alert_id,threat_vector,confidence_pct,impact_1_to_10,asset_tier_1_to_3",
      expectedOutput = """Alert    | Vector              |  Conf |  Imp | Tier |  Risk | Priority
------------------------------------------------------------------------------
ALT-105  | PrivilegeEscalation |   95% |  9.0 | T  3 |  88.5 | P1 CRITICAL
ALT-103  | LateralMovement     |   88% | 10.0 | T  3 |  91.1 | P1 CRITICAL (sorted first)""",
      explanationSteps = listOf(
        "Combines detection confidence, impact rating, and asset criticality tier into an objective 0-100 risk score.",
        "Sorts incident queue in descending priority order so P1 alerts always surface at the top.",
        "Plots a Threat Detection Scatter Plot (Confidence vs Impact) with marker size proportional to score.",
        "Builds a Vector x Asset Tier Heatmap highlighting which critical systems face highest risk."
      ),
      chartTypes = listOf("Threat Detection Graph", "Scatter Plot", "Heatmap"),
      graphicalOutputSummary = "Threat Detection Scatter Plot mapping Confidence vs Impact (bubble size = risk) paired with a Vector x Asset Tier Risk Heatmap.",
      advantages = listOf(
        "Reduces SOC alert fatigue by separating noisy low-tier scans from critical Tier-3 lateral movement.",
        "Visual quadrant separates high-confidence/high-impact emergencies instantly."
      ),
      realWorldApplications = listOf(
        "SOAR (Security Orchestration, Automation & Response) alert prioritization engines.",
        "MITRE ATT&CK-mapped SIEM risk dashboards."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why factor asset tier into alert priority?",
          "A medium-confidence alert on a Tier-3 domain controller or payment DB carries far greater blast radius than an alert on a disposable sandbox VM."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How do SOC teams tune detections that cause too many false positives?",
          "Measure precision per rule, enrich with asset/user context allowlists, correlate multi-stage MITRE tactics rather than single noisy events, and adjust thresholds."
        )
      ),
      securityTakeaways = listOf(
        "Prioritize threat queues by Risk = Confidence x Impact x Asset Criticality.",
        "High-confidence privilege escalation or lateral movement on Tier-3 assets warrants immediate containment."
      )
    ),

    // LAB 13: Intrusion Detection Simulator (Security Activity Graph + Histogram)
    CyberPythonLab(
      id = "cs_py_13",
      number = 13,
      title = "Intrusion Detection Simulator (NIDS Monitor)",
      level = CyberLevel.ADVANCED,
      defenseGoal = "Simulate signature + anomaly NIDS inspection across packet bursts to detect SYN floods, vertical port scans, and unusual payload sizes.",
      aim = "To inspect synthetic packet telemetry (`minute,src_ip,dst_port,flags,bytes`) for port sweeps and SYN floods, and plot a Security Activity Graph & Packet Size Histogram.",
      theory = "Network Intrusion Detection Systems (NIDS) like Snort and Suricata combine signature rules (e.g., high SYN-to-ACK ratio, access to honeypot ports) with statistical anomaly detection (distinct destination ports contacted per source IP per minute) to identify reconnaissance scans and denial-of-service floods.",
      algorithm = listOf(
        "Read simulated packet summaries `minute,src_ip,dst_port,tcp_flags,bytes` from stdin.",
        "Track per-minute total packets, SYN-only packets, unique ports probed per IP, and payload sizes.",
        "Flag vertical port scans (>=4 unique ports from one IP) and SYN flood bursts (>=6 SYN packets in a minute).",
        "Plot a Security Activity Graph (Normal vs Alert packets per minute) and a Packet Payload Histogram."
      ),
      sourceCode = """import sys
from collections import Counter, defaultdict
import matplotlib.pyplot as plt

DEFAULT_PACKETS = '''01,10.0.2.15,443,ACK,520
01,10.0.2.16,80,ACK,480
02,10.0.2.15,443,ACK,540
02,198.51.100.40,21,SYN,64
02,198.51.100.40,22,SYN,64
02,198.51.100.40,23,SYN,64
02,198.51.100.40,445,SYN,64
02,198.51.100.40,3389,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,10.0.2.15,443,ACK,610
04,10.0.2.18,53,UDP,110
04,10.0.2.15,443,ACK,590'''

raw = sys.stdin.read().strip() or DEFAULT_PACKETS
min_normal = Counter()
min_alert = Counter()
ip_ports = defaultdict(set)
min_ip_syn = Counter()
sizes = []

records = []
for line in raw.splitlines():
    parts = [p.strip() for p in line.split(",")]
    if len(parts) != 5:
        continue
    m, src, dport, flags, b_str = parts
    try:
        sz = int(b_str)
    except ValueError:
        continue
    records.append((m, src, dport, flags.upper(), sz))
    sizes.append(sz)
    ip_ports[src].add(dport)
    if flags.upper() == "SYN":
        min_ip_syn[(m, src)] += 1

scan_ips = {ip for ip, ports in ip_ports.items() if len(ports) >= 4}
flood_keys = {k for k, cnt in min_ip_syn.items() if cnt >= 5}

for m, src, dport, flags, sz in records:
    is_suspicious = (src in scan_ips) or ((m, src) in flood_keys)
    if is_suspicious:
        min_alert[m] += 1
    else:
        min_normal[m] += 1

print("NIDS Intrusion Detection Report")
print("-" * 74)
for ip in sorted(scan_ips):
    print(f"[IDS ALERT - PORT SCAN] Source={ip} touched {len(ip_ports[ip])} unique ports: {sorted(ip_ports[ip])}")
for (m, ip), cnt in sorted(min_ip_syn.items()):
    if cnt >= 5:
        print(f"[IDS ALERT - SYN BURST] Minute={m} | Source={ip} | SYN count={cnt}")
print(f"Total Packets={len(records)} | Alert Packets={sum(min_alert.values())} | Benign={sum(min_normal.values())}")

mins = sorted(set(min_normal.keys()) | set(min_alert.keys()))
norm_vals = [min_normal[m] for m in mins]
alert_vals = [min_alert[m] for m in mins]

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
ax1.bar(mins, norm_vals, color="#059669", label="Normal Packets")
ax1.bar(mins, alert_vals, bottom=norm_vals, color="#DC2626", label="Intrusion Alert Packets")
ax1.set_xlabel("Minute Window")
ax1.set_ylabel("Packet Count")
ax1.set_title("Security Activity Graph (IDS Alerts)")
ax1.legend(loc="upper left", fontsize=8)
ax1.grid(axis="y", linestyle="--", alpha=0.35)

ax2.hist(sizes, bins=8, color="#6D28D9", edgecolor="white", alpha=0.88)
ax2.set_xlabel("Packet Payload Size (bytes)")
ax2.set_ylabel("Frequency")
ax2.set_title("Packet Size Histogram")
ax2.grid(axis="y", linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """01,10.0.2.15,443,ACK,520
02,198.51.100.40,21,SYN,64
02,198.51.100.40,22,SYN,64
02,198.51.100.40,23,SYN,64
02,198.51.100.40,445,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
03,198.51.100.40,80,SYN,64
04,10.0.2.15,443,ACK,590""",
      sampleInputDescription = "Enter packet summaries: minute,src_ip,dst_port,flags,bytes",
      expectedOutput = """NIDS Intrusion Detection Report
--------------------------------------------------------------------------
[IDS ALERT - PORT SCAN] Source=198.51.100.40 touched 5 unique ports: ['21', '22', '23', '445', '80']
[IDS ALERT - SYN BURST] Minute=03 | Source=198.51.100.40 | SYN count=5
Total Packets=11 | Alert Packets=9 | Benign=2""",
      explanationSteps = listOf(
        "Parses synthetic packet metadata safely from stdin without touching raw network sockets.",
        "Detects vertical port scans by counting unique destination ports per source IP.",
        "Detects SYN flood bursts by counting SYN-only packets per `(minute, src_ip)` bucket.",
        "Generates a stacked Security Activity Graph (Normal vs Intrusion Alert packets) and a Packet Size Histogram."
      ),
      chartTypes = listOf("Security Activity Graph", "Histogram", "Bar Graph"),
      graphicalOutputSummary = "Stacked Security Activity Bar Graph separating benign vs intrusion alert packets per minute, paired with a Packet Size Histogram.",
      advantages = listOf(
        "Combines both port-sweep statefulness and SYN-rate flood rules.",
        "Highlights characteristic 64-byte SYN flood clusters in the size histogram."
      ),
      realWorldApplications = listOf(
        "Suricata / Snort signature + threshold rules on perimeter SPAN ports.",
        "DDoS SYN-cookie activation monitoring."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "What is the difference between an IDS and an IPS?",
          "An IDS passively inspects mirrored traffic and raises alerts; an IPS sits inline in the traffic path and can actively drop malicious packets."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How do SYN cookies defend servers during a SYN flood?",
          "Instead of allocating state in the half-open SYN backlog queue, the server encodes connection parameters into the initial TCP sequence number and allocates memory only when the client returns the valid ACK."
        )
      ),
      securityTakeaways = listOf(
        "Correlate unique port fan-out and half-open SYN ratios to catch reconnaissance early.",
        "Always protect public TCP listeners with SYN cookies and upstream rate limiting."
      )
    ),

    // LAB 14: Malware Classification using Safe Sample Dataset (scikit-learn)
    CyberPythonLab(
      id = "cs_py_14",
      number = 14,
      title = "Malware Classification (Safe ML Dataset)",
      level = CyberLevel.ADVANCED,
      defenseGoal = "Train a supervised Random Forest classifier on safe synthetic PE-header statistics to separate Benign vs Malicious feature vectors without handling real binaries.",
      aim = "To train a `scikit-learn` RandomForestClassifier on a safe simulated numeric telemetry dataset, score a user-supplied feature vector, and plot a Confusion Matrix Heatmap & Feature Importance Bar Graph.",
      theory = "Static machine-learning malware classifiers do not execute dangerous files; instead they inspect benign statistical metadata extracted from headers—such as section Shannon entropy (packed/obfuscated binaries approach 7.5-8.0), suspicious API import count, code-to-data section ratio, string obfuscation score, and unsigned binary flag.",
      algorithm = listOf(
        "Generate a balanced 160-row synthetic numeric dataset of benign vs suspicious binary metadata (`entropy,suspicious_apis,section_ratio,obf_strings,unsigned`).",
        "Split data 75/25 into stratified train/test sets and train `RandomForestClassifier(n_estimators=40, random_state=42)`.",
        "Parse a user-supplied 5-feature vector from stdin (or use a default test sample) and predict Benign vs Malicious probability.",
        "Plot a Confusion Matrix Heatmap and Feature Importance Bar Graph."
      ),
      sourceCode = """import sys
import numpy as np
import matplotlib.pyplot as plt
from sklearn.ensemble import RandomForestClassifier
from sklearn.model_selection import train_test_split
from sklearn.metrics import accuracy_score, precision_score, recall_score, confusion_matrix

rng = np.random.default_rng(42)
n_per_class = 80

# Safe synthetic numeric telemetry: [entropy(0-8), susp_apis, section_ratio, obf_score, unsigned(0/1)]
benign = np.column_stack([
    rng.normal(5.3, 0.55, n_per_class).clip(2.0, 7.2),
    rng.integers(0, 5, n_per_class),
    rng.normal(1.2, 0.35, n_per_class).clip(0.3, 2.5),
    rng.normal(0.18, 0.12, n_per_class).clip(0.0, 0.7),
    rng.binomial(1, 0.15, n_per_class),
])
malicious = np.column_stack([
    rng.normal(7.4, 0.38, n_per_class).clip(5.8, 8.0),
    rng.integers(6, 18, n_per_class),
    rng.normal(3.4, 0.85, n_per_class).clip(1.4, 6.0),
    rng.normal(0.76, 0.15, n_per_class).clip(0.3, 1.0),
    rng.binomial(1, 0.90, n_per_class),
])

X = np.vstack([benign, malicious])
y = np.array([0] * n_per_class + [1] * n_per_class)
feature_names = ["Entropy", "Suspicious APIs", "Section Ratio", "Obfuscation", "Unsigned"]

X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.25, stratify=y, random_state=42)
clf = RandomForestClassifier(n_estimators=40, max_depth=6, random_state=42)
clf.fit(X_train, y_train)
y_pred = clf.predict(X_test)

acc = accuracy_score(y_test, y_pred)
prec = precision_score(y_test, y_pred)
rec = recall_score(y_test, y_pred)
cm = confusion_matrix(y_test, y_pred)

raw = sys.stdin.read().strip() or "7.6,12,3.8,0.82,1"
try:
    vals = [float(v.strip()) for v in raw.split(",")]
    if len(vals) != 5:
        raise ValueError
    sample = np.array([vals])
except ValueError:
    sample = np.array([[7.6, 12.0, 3.8, 0.82, 1.0]])

prob_mal = float(clf.predict_proba(sample)[0][1]) * 100.0
pred_lbl = "MALICIOUS (Quarantine)" if prob_mal >= 50.0 else "BENIGN"

print(f"Safe Dataset Evaluation (n_test={len(y_test)}): Accuracy={acc:.3f} | Precision={prec:.3f} | Recall={rec:.3f}")
print(f"Confusion Matrix -> TN={cm[0,0]}, FP={cm[0,1]}, FN={cm[1,0]}, TP={cm[1,1]}")
print(f"Custom Feature Vector {sample.tolist()[0]} => {pred_lbl} ({prob_mal:.1f}% risk probability)")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
im = ax1.imshow(cm, cmap="Blues", aspect="auto")
ax1.set_xticks([0, 1])
ax1.set_xticklabels(["Pred Benign", "Pred Malicious"], fontsize=8.5)
ax1.set_yticks([0, 1])
ax1.set_yticklabels(["Actual Benign", "Actual Malicious"], fontsize=8.5)
for i in range(2):
    for j in range(2):
        ax1.text(j, i, str(cm[i, j]), ha="center", va="center",
                 color="white" if cm[i, j] > cm.max() * 0.5 else "#0F172A", fontsize=12, fontweight="bold")
ax1.set_title("Malware Classifier Confusion Matrix")
fig.colorbar(im, ax=ax1, fraction=0.046, pad=0.04)

imps = clf.feature_importances_ * 100.0
order = np.argsort(imps)
ax2.barh([feature_names[i] for i in order], imps[order], color="#0F766E", edgecolor="#0F172A")
for idx, pos in enumerate(order):
    ax2.text(imps[pos] + 0.7, idx, f"{imps[pos]:.1f}%", va="center", fontsize=8, fontweight="bold")
ax2.set_xlim(0, max(imps) + 10)
ax2.set_xlabel("Feature Importance (%)")
ax2.set_title("Random Forest Signal Weights")
ax2.grid(axis="x", linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = "7.6,12,3.8,0.82,1",
      sampleInputDescription = "Enter 5 comma-separated features: entropy(0-8),suspicious_apis,section_ratio,obfuscation(0-1),unsigned(0/1)",
      expectedOutput = """Safe Dataset Evaluation (n_test=40): Accuracy=1.000 | Precision=1.000 | Recall=1.000
Confusion Matrix -> TN=20, FP=0, FN=0, TP=20
Custom Feature Vector [7.6, 12.0, 3.8, 0.82, 1.0] => MALICIOUS (Quarantine) (100.0% risk probability)""",
      explanationSteps = listOf(
        "Creates a completely synthetic, safe numerical feature matrix representing static binary characteristics.",
        "Trains a deterministic `RandomForestClassifier` on a stratified 75/25 split.",
        "Scores any custom 5-feature test sample provided via stdin with probability calibration.",
        "Plots a Confusion Matrix Heatmap and Feature Importance Bar Graph."
      ),
      chartTypes = listOf("Heatmap", "Bar Graph"),
      graphicalOutputSummary = "Confusion Matrix Heatmap on the left paired with Random Forest Feature Importance horizontal Bar Graph on the right.",
      advantages = listOf(
        "Zero real malware files or unsafe execution required to learn ML threat classification.",
        "Visualizes both classification errors (FP/FN) and model explainability (feature importance)."
      ),
      realWorldApplications = listOf(
        "Next-Gen Antivirus (NGAV) and EDR static PE pre-execution classifiers.",
        "Automated SOC binary triage scoring (e.g., EMBER dataset features)."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why does high section Shannon entropy (~7.5-8.0) correlate with packed or encrypted malware?",
          "Encrypted or compressed payloads have nearly uniform byte distributions approaching 8 bits/byte, whereas normal compiled code has lower entropy (~5-6)."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "Why is Recall especially important alongside Precision in malware detection?",
          "False Negatives (low recall) allow actual malware to execute undetected, whereas excessive False Positives (low precision) break legitimate software and erode analyst trust."
        )
      ),
      securityTakeaways = listOf(
        "Always evaluate ML detectors on stratified holdout splits and track FP/FN tradeoffs.",
        "Pair static ML probability scores with behavioral sandbox/EDR telemetry before auto-deleting files."
      )
    ),

    // LAB 15: Cryptography Demonstration (Avalanche Bar Graph + Key Strength Line Graph)
    CyberPythonLab(
      id = "cs_py_15",
      number = 15,
      title = "Cryptography Demo: Symmetric Diffusion & RSA Math",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Demonstrate symmetric stream/block avalanche sensitivity and asymmetric RSA modular exponentiation using clean mathematical principles.",
      aim = "To illustrate keyed XOR-HMAC stream encryption/decryption round-trip, RSA modular exponentiation (`pow(m, e, n)`), and key-strength scaling via Bar and Line Graphs.",
      theory = "Modern cryptography pairs fast symmetric authenticated encryption (AES-GCM / ChaCha20) for bulk data with asymmetric public-key math (RSA / ECDH) for key exchange. In RSA, public exponent `e` encrypts `c = m^e mod n` and private exponent `d` recovers `m = c^d mod n`. Comparing symmetric vs asymmetric key sizes shows why 128-bit AES roughly equals 3072-bit RSA security.",
      algorithm = listOf(
        "Read optional plaintext message from stdin (fallback to `'PBrain-Crypto-Lab-2025'`).",
        "Demonstrate a toy educational RSA keypair (`p=61, q=53, n=3233, e=17, d=2753`) encrypting and decrypting integer bytes cleanly.",
        "Derive a SHA-256 CTR-mode keystream from a secret key + random 16-byte nonce, encrypt plaintext, verify decryption, and measure 1-bit flip avalanche on the tag.",
        "Plot a Bar Graph of RSA vs AES equivalent security bits and a Line Graph of brute-force work factor scaling."
      ),
      sourceCode = """import hashlib
import math
import secrets
import sys
import matplotlib.pyplot as plt

plaintext = (sys.stdin.read().strip() or "PBrain-Crypto-Lab").encode("utf-8")

# 1. Keyed SHA-256 CTR stream encryption (educational symmetric demo)
key = secrets.token_bytes(32)
nonce = secrets.token_bytes(16)

def keystream_xor(data: bytes, k: bytes, iv: bytes) -> bytes:
    out = bytearray()
    counter = 0
    while len(out) < len(data):
        block = hashlib.sha256(k + iv + counter.to_bytes(4, "big")).digest()
        for b in block:
            if len(out) < len(data):
                out.append(data[len(out)] ^ b)
        counter += 1
    return bytes(out)

ciphertext = keystream_xor(plaintext, key, nonce)
recovered = keystream_xor(ciphertext, key, nonce)

# 2. Educational small-prime RSA modular math (teaching only; real RSA uses >=2048-bit primes)
p, q = 61, 53
n = p * q          # 3233
phi = (p - 1) * (q - 1)  # 3120
e = 17
d = pow(e, -1, phi)      # 2753
sample_bytes = list(plaintext[:6])
rsa_cipher = [pow(m, e, n) for m in sample_bytes]
rsa_plain = [pow(c, d, n) for c in rsa_cipher]

print(f"Plaintext ({len(plaintext)} bytes): {plaintext.decode('utf-8', errors='replace')}")
print(f"Symmetric Stream Ciphertext (hex): {ciphertext.hex()[:48]}...")
print(f"Symmetric Round-Trip Verified: {recovered == plaintext}")
print(f"Educational RSA (n={n}, e={e}, d={d}) first bytes: {sample_bytes} -> {rsa_cipher} -> {rsa_plain}")

# 3. Avalanche check when flipping 1 bit of plaintext in SHA-256 digest
h1 = int(hashlib.sha256(plaintext).hexdigest(), 16)
flipped = bytes([plaintext[0] ^ 1]) + plaintext[1:]
h2 = int(hashlib.sha256(flipped).hexdigest(), 16)
avalanche_pct = round(((h1 ^ h2).bit_count() / 256.0) * 100.0, 1)
print(f"1-Bit Plaintext Flip SHA-256 Avalanche: {avalanche_pct}% bits changed")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
schemes = ["AES-128\n(Sym)", "RSA-3072\n(Asym)", "AES-256\n(Sym)", "ECC P-256\n(Asym)"]
sec_bits = [128, 128, 256, 128]
raw_key_bits = [128, 3072, 256, 256]
ax1.bar(schemes, sec_bits, color=["#059669", "#2563EB", "#0F766E", "#6D28D9"], edgecolor="#0F172A")
for i, (sb, rb) in enumerate(zip(sec_bits, raw_key_bits)):
    ax1.text(i, sb + 6, f"{sb}-bit sec\n({rb}b key)", ha="center", fontsize=7.5, fontweight="bold")
ax1.set_ylim(0, 305)
ax1.set_ylabel("Effective Security Level (bits)")
ax1.set_title("NIST Equivalent Key Strength")
ax1.grid(axis="y", linestyle="--", alpha=0.35)

rsa_sizes = [1024, 2048, 3072, 4096]
nist_bits = [80, 112, 128, 152]
ax2.plot(rsa_sizes, nist_bits, marker="s", color="#DC2626", linewidth=2.2, label="RSA Security Bits")
ax2.axhline(112, color="#059669", linestyle="--", linewidth=1.3, label="Min Recommended (112b)")
for x_v, y_v in zip(rsa_sizes, nist_bits):
    ax2.annotate(f"{y_v}b", (x_v, y_v), textcoords="offset points", xytext=(0, 7), ha="center", fontsize=8)
ax2.set_xlabel("RSA Modulus Size (bits)")
ax2.set_ylabel("Effective Security (bits)")
ax2.set_title("RSA Key Size vs Security Scaling")
ax2.legend(loc="lower right", fontsize=7.5)
ax2.grid(True, linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = "PBrain-Crypto-Lab",
      sampleInputDescription = "Enter any plaintext string to run keyed stream round-trip, educational RSA math, and avalanche verification.",
      expectedOutput = """Plaintext (17 bytes): PBrain-Crypto-Lab
Symmetric Stream Ciphertext (hex): <dynamic-hex>...
Symmetric Round-Trip Verified: True
Educational RSA (n=3233, e=17, d=2753) first bytes: [80, 66, 114, 97, 105, 110] -> [1741, 1465, 2925, 1632, 3199, 2989] -> [80, 66, 114, 97, 105, 110]
1-Bit Plaintext Flip SHA-256 Avalanche: 48.0% bits changed""",
      explanationSteps = listOf(
        "Demonstrates stream keystream generation from a random 256-bit key + 128-bit nonce and verifies exact decryption.",
        "Computes modular multiplicative inverse `d = pow(e, -1, phi)` natively in Python 3.12 to prove RSA round-trip decryption.",
        "Measures real SHA-256 avalanche percentage from flipping just the lowest bit of byte 0.",
        "Plots NIST equivalent security levels (Bar Graph) and RSA key-size scaling (Line Graph)."
      ),
      chartTypes = listOf("Bar Graph", "Line Graph"),
      graphicalOutputSummary = "Bar Graph comparing NIST effective security bits across AES/RSA/ECC key sizes + Line Graph of RSA modulus scaling.",
      advantages = listOf(
        "Demonstrates both symmetric and asymmetric primitives in pure Python stdlib without insecure ECB patterns.",
        "Clarifies the critical difference between key length (3072-bit RSA) and effective security (128-bit)."
      ),
      realWorldApplications = listOf(
        "TLS 1.3 hybrid key exchange (ECDHE + AES-256-GCM / ChaCha20-Poly1305).",
        "Envelope encryption in cloud KMS systems."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why must a symmetric stream or CTR nonce NEVER be reused with the same key?",
          "Reusing a keystream (`C1 = P1 ^ K`, `C2 = P2 ^ K`) lets an attacker XOR ciphertexts (`C1 ^ C2 = P1 ^ P2`) and recover both plaintexts."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "Why does TLS encrypt bulk traffic with AES-GCM instead of RSA?",
          "RSA modular exponentiation is orders of magnitude slower than hardware-accelerated AES and only operates on small bounded blocks, so RSA/ECDHE handles handshake auth/key exchange while AEAD ciphers encrypt data."
        )
      ),
      securityTakeaways = listOf(
        "In production, always use vetted AEAD ciphers (AES-GCM, ChaCha20-Poly1305), never custom crypto.",
        "RSA keys below 2048 bits are deprecated; prefer 2048/3072+ RSA or Curve25519/P-256 ECC."
      )
    ),

    // LAB 16: Firewall Log Analysis (Log Analysis Graph + Pie Chart + Heatmap)
    CyberPythonLab(
      id = "cs_py_16",
      number = 16,
      title = "Firewall Log Analysis & Port Heatmap",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Audit host/perimeter firewall ACL logs (`action,proto,src_subnet,dst_port,packets`) to pinpoint dropped attack probes and exposed ports.",
      aim = "To parse firewall decision logs, summarize ALLOW vs DROP counts by protocol and destination port, and render a Log Analysis Pie Chart & Subnet-Port Heatmap.",
      theory = "Perimeter and host firewalls (UFW, nftables, AWS Security Groups) log permitted (`ALLOW`) and blocked (`DENY`/`DROP`) flows. Analyzing firewall drops exposes internet-wide scanning targeting administrative ports (22 SSH, 23 Telnet, 445 SMB, 3389 RDP) and verifies whether unintended ALLOW rules exist.",
      algorithm = listOf(
        "Read firewall records `action,proto,src_subnet,dst_port,packets` from stdin.",
        "Aggregate total ALLOW vs DROP packets and per-port hit counts.",
        "Build a 2D `Subnet x Destination Port` blocked packet heatmap matrix.",
        "Plot a Pie Chart of Allow vs Drop traffic alongside the Subnet-by-Port Firewall Log Heatmap."
      ),
      sourceCode = """import sys
from collections import Counter, defaultdict
import numpy as np
import matplotlib.pyplot as plt

DEFAULT_FW = '''ALLOW,TCP,10.10.0.0/24,443,180
ALLOW,UDP,10.10.0.0/24,53,95
DENY,TCP,198.51.100.0/24,22,140
DENY,TCP,198.51.100.0/24,23,210
DENY,TCP,198.51.100.0/24,3389,165
DENY,TCP,203.0.113.0/24,445,190
DENY,TCP,203.0.113.0/24,22,120
DENY,TCP,192.0.2.0/24,3389,145
ALLOW,TCP,10.20.0.0/24,443,150
DENY,TCP,192.0.2.0/24,23,80'''

raw = sys.stdin.read().strip() or DEFAULT_FW
action_pkts = Counter()
port_deny = Counter()
matrix_counts = defaultdict(int)
subnets_set, ports_set = set(), set()

for line in raw.splitlines():
    parts = [p.strip() for p in line.split(",")]
    if len(parts) != 5:
        continue
    act, proto, subnet, dport, pkts_s = parts
    act = act.upper()
    try:
        pkts = int(pkts_s)
    except ValueError:
        continue
    action_pkts[act] += pkts
    subnets_set.add(subnet)
    ports_set.add(dport)
    if act != "ALLOW":
        port_deny[dport] += pkts
        matrix_counts[(subnet, dport)] += pkts

allow_total = action_pkts["ALLOW"]
deny_total = sum(v for k, v in action_pkts.items() if k != "ALLOW")
print(f"Firewall Summary: ALLOW={allow_total} pkts | DENY/DROP={deny_total} pkts")
print("Top Blocked Ports:")
for port, cnt in port_deny.most_common():
    print(f"  Port {port:5s} -> {cnt:4d} blocked packets")

subnets = sorted(subnets_set)
ports = sorted(ports_set, key=lambda x: int(x) if x.isdigit() else 99999)
heat = np.array([[matrix_counts[(s, p)] for p in ports] for s in subnets], dtype=float)

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.4, 4.0))
ax1.pie(
    [allow_total, deny_total],
    labels=[f"ALLOW ({allow_total})", f"DENY/DROP ({deny_total})"],
    colors=["#059669", "#DC2626"],
    autopct="%1.1f%%",
    startangle=90,
    wedgeprops={"edgecolor": "white", "linewidth": 1.5}
)
ax1.set_title("Log Analysis: Firewall Decisions")

im = ax2.imshow(heat, cmap="OrRd", aspect="auto")
ax2.set_xticks(range(len(ports)))
ax2.set_xticklabels([f":{p}" for p in ports], fontsize=8)
ax2.set_yticks(range(len(subnets)))
ax2.set_yticklabels(subnets, fontsize=7.5)
for i in range(len(subnets)):
    for j in range(len(ports)):
        val = int(heat[i, j])
        if val > 0:
            ax2.text(j, i, str(val), ha="center", va="center",
                     color="white" if val > heat.max() * 0.55 else "#0F172A", fontsize=8, fontweight="bold")
ax2.set_xlabel("Destination Port")
ax2.set_title("Blocked Packets Heatmap (Subnet x Port)")
fig.colorbar(im, ax=ax2, fraction=0.046, pad=0.04)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """ALLOW,TCP,10.10.0.0/24,443,180
ALLOW,UDP,10.10.0.0/24,53,95
DENY,TCP,198.51.100.0/24,22,140
DENY,TCP,198.51.100.0/24,23,210
DENY,TCP,198.51.100.0/24,3389,165
DENY,TCP,203.0.113.0/24,445,190
DENY,TCP,192.0.2.0/24,3389,145""",
      sampleInputDescription = "Enter firewall CSV log entries: action,protocol,src_subnet,dst_port,packets",
      expectedOutput = """Firewall Summary: ALLOW=275 pkts | DENY/DROP=850 pkts
Top Blocked Ports:
  Port 3389  ->  310 blocked packets
  Port 23    ->  210 blocked packets
  Port 445   ->  190 blocked packets
  Port 22    ->  140 blocked packets""",
      explanationSteps = listOf(
        "Parses firewall ACL log actions cleanly and separates `ALLOW` from `DENY`/`DROP` counts.",
        "Ranks most-probed destination ports so defenders know which services attackers enumerate most.",
        "Constructs a Subnet x Destination Port matrix and plots both a Decision Pie Chart and Log Analysis Heatmap."
      ),
      chartTypes = listOf("Log Analysis Graph", "Pie Chart", "Heatmap"),
      graphicalOutputSummary = "Log Analysis Pie Chart of ALLOW vs DENY share paired with a Subnet x Port Blocked Packets Heatmap.",
      advantages = listOf(
        "Reveals both blocked threat hotspots and any unexpected `ALLOW` exposures immediately."
      ),
      realWorldApplications = listOf(
        "AWS VPC Flow Logs, Azure NSG, and Linux `ufw`/`nftables` log analytics."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why is Default-Deny (`ufw default deny incoming`) critical on internet-facing servers?",
          "Explicit allowlisting ensures newly installed services cannot accidentally expose administrative ports to the public internet."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "Why does a high volume of `DENY` logs on port 23 (Telnet) or 445 (SMB) still matter?",
          "Even when blocked, monitoring probes shows active botnet scanning; if an unpatched rule change ever opens those ports, compromise happens within minutes."
        )
      ),
      securityTakeaways = listOf(
        "Enforce default-deny ingress and never expose SSH (22), SMB (445), or RDP (3389) directly to 0.0.0.0/0."
      )
    ),

    // LAB 17: Network Protocol Analysis (Histogram + Scatter Plot)
    CyberPythonLab(
      id = "cs_py_17",
      number = 17,
      title = "Network Protocol & Latency Analyzer",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Inspect simulated packet telemetry (`proto,dst_port,size_bytes,rtt_ms,flags`) to verify TCP handshake hygiene, protocol share, and latency anomalies.",
      aim = "To summarize protocol distributions, check TCP SYN/SYN-ACK/ACK proportions, and render a Packet Size Histogram & Size-vs-RTT Scatter Plot.",
      theory = "Protocol analysis inspects Layer 3/4/7 traffic characteristics: DNS (`UDP/53`) uses small packets and low RTT; TLS (`TCP/443`) completes clean 3-way handshakes with larger encrypted payloads; abnormal ICMP floods or stalled TCP `SYN` timeouts with high RTT indicate network congestion, MITM rerouting, or firewall drops.",
      algorithm = listOf(
        "Read simulated packet metadata `protocol,dst_port,size_bytes,rtt_ms,flags` from stdin.",
        "Compute mean packet size and mean RTT latency per protocol (`TLS`, `DNS`, `SSH`, `ICMP`).",
        "Check TCP handshake balance across `SYN`, `SYN-ACK`, and `ACK` flags.",
        "Plot a Packet Size Histogram alongside a Size-vs-RTT Scatter Plot colored by protocol."
      ),
      sourceCode = """import statistics
import sys
from collections import Counter, defaultdict
import matplotlib.pyplot as plt

DEFAULT_PROTO = '''TLS,443,1280,22.4,ACK
TLS,443,1420,25.1,ACK
TLS,443,64,19.8,SYN
TLS,443,64,20.4,SYN-ACK
TLS,443,1360,24.2,ACK
DNS,53,78,9.4,QUERY
DNS,53,192,10.1,RESP
DNS,53,84,8.9,QUERY
SSH,22,64,14.5,SYN
SSH,22,310,16.2,ACK
SSH,22,280,15.8,ACK
ICMP,0,96,42.5,ECHO
ICMP,0,96,45.0,ECHO'''

raw = sys.stdin.read().strip() or DEFAULT_PROTO
by_proto = defaultdict(list)
tcp_flags = Counter()
all_sizes = []

for line in raw.splitlines():
    parts = [p.strip() for p in line.split(",")]
    if len(parts) != 5:
        continue
    proto, dport, sz_s, rtt_s, flags = parts
    try:
        sz = int(sz_s)
        rtt = float(rtt_s)
    except ValueError:
        continue
    proto_u = proto.upper()
    by_proto[proto_u].append((sz, rtt))
    all_sizes.append(sz)
    if proto_u in ("TLS", "SSH", "TCP"):
        tcp_flags[flags.upper()] += 1

print(f"{'Protocol':8s} | {'Packets':>7s} | {'Avg Size':>10s} | {'Avg RTT':>9s}")
print("-" * 46)
for p in sorted(by_proto.keys()):
    pts = by_proto[p]
    avg_sz = statistics.mean(x[0] for x in pts)
    avg_rtt = statistics.mean(x[1] for x in pts)
    print(f"{p:8s} | {len(pts):7d} | {avg_sz:8.1f} B | {avg_rtt:7.1f} ms")
print(f"TCP Handshake Flag Counts: {dict(tcp_flags)}")

palette = {"TLS": "#2563EB", "DNS": "#059669", "SSH": "#6D28D9", "ICMP": "#D97706"}
fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
ax1.hist(all_sizes, bins=8, color="#0F766E", edgecolor="white", alpha=0.88)
ax1.set_xlabel("Packet Size (bytes)")
ax1.set_ylabel("Packet Count")
ax1.set_title("Protocol Packet Size Histogram")
ax1.grid(axis="y", linestyle="--", alpha=0.35)

for p, pts in sorted(by_proto.items()):
    ax2.scatter([x[0] for x in pts], [x[1] for x in pts],
                color=palette.get(p, "#64748B"), s=72, alpha=0.85, edgecolors="#0F172A", label=p)
ax2.set_xlabel("Packet Size (bytes)")
ax2.set_ylabel("Round-Trip Latency (ms)")
ax2.set_title("Packet Size vs RTT by Protocol")
ax2.legend(loc="upper right", fontsize=8)
ax2.grid(True, linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """TLS,443,1280,22.4,ACK
TLS,443,1420,25.1,ACK
TLS,443,64,19.8,SYN
TLS,443,64,20.4,SYN-ACK
DNS,53,78,9.4,QUERY
DNS,53,192,10.1,RESP
SSH,22,310,16.2,ACK
ICMP,0,96,42.5,ECHO""",
      sampleInputDescription = "Enter packet protocol rows: protocol,dst_port,size_bytes,rtt_ms,flags",
      expectedOutput = """Protocol | Packets |   Avg Size |   Avg RTT
----------------------------------------------
DNS      |       2 |    135.0 B |     9.8 ms
ICMP     |       1 |     96.0 B |    42.5 ms
SSH      |       1 |    310.0 B |    16.2 ms
TLS      |       4 |    707.0 B |    21.9 ms
TCP Handshake Flag Counts: {'ACK': 3, 'SYN': 1, 'SYN-ACK': 1}""",
      explanationSteps = listOf(
        "Groups packets by application/transport protocol and averages size and RTT latency.",
        "Summarizes TCP handshake flags (`SYN`, `SYN-ACK`, `ACK`) to spot incomplete connections.",
        "Plots a Packet Size Histogram and a protocol-colored Size-vs-RTT Scatter Plot."
      ),
      chartTypes = listOf("Histogram", "Scatter Plot"),
      graphicalOutputSummary = "Packet Size Histogram alongside a multi-protocol Scatter Plot comparing Packet Size (bytes) vs Round-Trip Latency (ms).",
      advantages = listOf(
        "Separates encrypted bulk TLS flows cleanly from small control/DNS packets.",
        "Makes high-latency ICMP/SYN anomalies immediately visible."
      ),
      realWorldApplications = listOf(
        "Wireshark / `tshark` / Zeek protocol forensics and SLA debugging."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why does encrypted DNS over HTTPS (DoH) or large DNS TXT payloads warrant monitoring?",
          "Unusually large or frequent DNS packets can indicate DNS tunneling used to exfiltrate data past restrictive firewalls."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "What does a burst of `SYN` packets without matching `SYN-ACK` or `ACK` replies tell you during protocol triage?",
          "Either the target port is firewalled/dropping packets (`SYN` scan), or a source is launching a half-open SYN flood."
        )
      ),
      securityTakeaways = listOf(
        "Monitor protocol size distributions to detect covert tunneling over DNS or ICMP.",
        "Track TCP handshake ratios to distinguish normal TLS flows from scanning noise."
      )
    ),

    // LAB 18: Security Activity & Impossible-Travel Monitor (Security Activity Graph + Heatmap)
    CyberPythonLab(
      id = "cs_py_18",
      number = 18,
      title = "Security Activity & Impossible-Travel Monitor",
      level = CyberLevel.ADVANCED,
      defenseGoal = "Correlate identity sign-in hours, geographic distance deltas, and failure status to catch compromised user sessions.",
      aim = "To detect off-hours anomalies and impossible-travel velocity jumps from simulated SSO events, and plot a Security Activity Graph & User-Hour Risk Heatmap.",
      theory = "Modern Zero-Trust Identity Threat Detection and Response (ITDR) tracks when and where users authenticate. Sign-ins occurring at 02:00-04:00 UTC combined with large geographic hops (>800 km/hr) or multiple failed MFA challenges indicate token replay or stolen credentials.",
      algorithm = listOf(
        "Read SSO telemetry `hour_0_23,user,status,geo_delta_km` from stdin.",
        "Score each event's risk based on failed auth, off-hours timing (00:00-05:00), and impossible travel (`geo_delta_km > 800`).",
        "Aggregate benign vs high-risk events by hour and build a `User x Hour` risk heatmap.",
        "Plot a stacked Security Activity Line/Bar Graph alongside the User-by-Hour Anomaly Heatmap."
      ),
      sourceCode = """import sys
from collections import Counter, defaultdict
import numpy as np
import matplotlib.pyplot as plt

DEFAULT_SSO = '''02,alice,FAIL,1200
02,alice,SUCCESS,1200
03,bob,FAIL,950
09,alice,SUCCESS,5
09,carol,SUCCESS,10
10,bob,SUCCESS,12
11,carol,SUCCESS,8
14,alice,SUCCESS,15
14,bob,FAIL,40
23,dave,FAIL,1800
23,dave,SUCCESS,1800'''

raw = sys.stdin.read().strip() or DEFAULT_SSO
hour_normal = Counter()
hour_risky = Counter()
user_hour_risk = defaultdict(float)
users_set, hours_set = set(), set()

print("Identity Security Activity Triage")
print("-" * 72)
for line in raw.splitlines():
    parts = [p.strip() for p in line.split(",")]
    if len(parts) != 4:
        continue
    hr_s, user, status, geo_s = parts
    try:
        hr = max(0, min(23, int(hr_s)))
        geo = max(0.0, float(geo_s))
    except ValueError:
        continue
    hr_lbl = f"{hr:02d}:00"
    users_set.add(user)
    hours_set.add(hr_lbl)
    risk = 0.0
    reasons = []
    if status.upper() != "SUCCESS":
        risk += 35
        reasons.append("AuthFailure")
    if hr <= 5 or hr >= 23:
        risk += 30
        reasons.append("OffHours")
    if geo > 800:
        risk += 45
        reasons.append(f"ImpossibleTravel({geo:.0f}km)")
    risk = min(100.0, risk)
    user_hour_risk[(user, hr_lbl)] = max(user_hour_risk[(user, hr_lbl)], risk)
    if risk >= 50:
        hour_risky[hr_lbl] += 1
        print(f"[ALERT risk={risk:3.0f}] {hr_lbl} | user={user:6s} | status={status:7s} | {','.join(reasons)}")
    else:
        hour_normal[hr_lbl] += 1

hours = sorted(hours_set)
users = sorted(users_set)
heat = np.array([[user_hour_risk[(u, h)] for h in hours] for u in users])

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.4, 3.9))
norm_v = [hour_normal[h] for h in hours]
risk_v = [hour_risky[h] for h in hours]
ax1.bar(hours, norm_v, color="#059669", label="Normal Sign-ins")
ax1.bar(hours, risk_v, bottom=norm_v, color="#DC2626", label="Anomalous Sign-ins")
ax1.set_xlabel("UTC Hour")
ax1.set_ylabel("Event Count")
ax1.set_title("Security Activity Graph (SSO Timeline)")
ax1.tick_params(axis="x", rotation=25, labelsize=8)
ax1.legend(loc="upper right", fontsize=8)
ax1.grid(axis="y", linestyle="--", alpha=0.35)

im = ax2.imshow(heat, cmap="YlOrRd", aspect="auto", vmin=0, vmax=100)
ax2.set_xticks(range(len(hours)))
ax2.set_xticklabels(hours, rotation=25, fontsize=8)
ax2.set_yticks(range(len(users)))
ax2.set_yticklabels(users, fontsize=8.5)
for i in range(len(users)):
    for j in range(len(hours)):
        val = int(heat[i, j])
        if val > 0:
            ax2.text(j, i, str(val), ha="center", va="center",
                     color="white" if val >= 60 else "#0F172A", fontsize=8, fontweight="bold")
ax2.set_title("User x Hour Risk Heatmap")
fig.colorbar(im, ax=ax2, fraction=0.046, pad=0.04)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """02,alice,FAIL,1200
02,alice,SUCCESS,1200
03,bob,FAIL,950
09,alice,SUCCESS,5
10,bob,SUCCESS,12
23,dave,FAIL,1800
23,dave,SUCCESS,1800""",
      sampleInputDescription = "Enter SSO login events: hour(0-23),username,SUCCESS/FAIL,geo_jump_km",
      expectedOutput = """Identity Security Activity Triage
------------------------------------------------------------------------
[ALERT risk=100] 02:00 | user=alice  | status=FAIL    | AuthFailure,OffHours,ImpossibleTravel(1200km)
[ALERT risk= 75] 02:00 | user=alice  | status=SUCCESS | OffHours,ImpossibleTravel(1200km)
[ALERT risk=100] 03:00 | user=bob    | status=FAIL    | AuthFailure,OffHours,ImpossibleTravel(950km)
[ALERT risk=100] 23:00 | user=dave   | status=FAIL    | AuthFailure,OffHours,ImpossibleTravel(1800km)
[ALERT risk= 75] 23:00 | user=dave   | status=SUCCESS | OffHours,ImpossibleTravel(1800km)""",
      explanationSteps = listOf(
        "Scores SSO events across authentication failure, off-hours timing, and impossible geographic jump distance.",
        "Highlights high-risk compromises where a failed anomaly immediately precedes a successful sign-in.",
        "Renders a stacked Security Activity Graph over hours and a User x Hour Risk Heatmap."
      ),
      chartTypes = listOf("Security Activity Graph", "Heatmap", "Bar Graph"),
      graphicalOutputSummary = "Hourly stacked Security Activity Graph (Normal vs Anomalous sign-ins) paired with a User x Hour Risk Heatmap.",
      advantages = listOf(
        "Pinpoints which accounts experienced off-hours impossible-travel compromises immediately."
      ),
      realWorldApplications = listOf(
        "Identity Protection in Okta, Microsoft Entra ID, and Google Workspace alerts."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "What can cause a false-positive impossible-travel alert?",
          "A legitimate user switching to or from a corporate VPN or mobile carrier proxy whose exit IP geolocates to another city."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "What immediate remediation steps follow a confirmed impossible-travel account compromise?",
          "Revoke active refresh/session tokens, reset credentials, re-enroll MFA/FIDO2 passkeys, and audit recent OAuth app grants or inbox forwarding rules."
        )
      ),
      securityTakeaways = listOf(
        "Protect identities with phishing-resistant FIDO2/WebAuthn MFA and session token revocation playbooks."
      )
    ),

    // LAB 19: Password Policy Compliance Scatter & Pie Comparator
    CyberPythonLab(
      id = "cs_py_19",
      number = 19,
      title = "Password Policy & Entropy Scatter Audit",
      level = CyberLevel.BEGINNER,
      defenseGoal = "Benchmark a batch of passwords against NIST length and entropy compliance rules using Scatter Plot and Pie Chart analytics.",
      aim = "To evaluate password sets for length vs Shannon entropy and render a Password Strength Scatter Plot & Policy Compliance Pie Chart.",
      theory = "Auditing organizational password hygiene across teams reveals whether policies over-focus on mandatory symbols on short 8-character strings instead of encouraging 14+ character passphrases. Plotting Length vs Entropy visually separates compliant passphrases into the upper-right green quadrant.",
      algorithm = listOf(
        "Read candidate passwords from stdin (fallback to 7 realistic organizational samples).",
        "Compute character pool entropy (`L * log2(N)`) and check minimum compliance (`len >= 12` and `entropy >= 65`).",
        "Count Pass vs Fail policy tallies.",
        "Render a Scatter Plot (Length vs Entropy with threshold lines) and a Compliance Pie Chart."
      ),
      sourceCode = """import math
import string
import sys
import matplotlib.pyplot as plt

DEFAULT_LIST = '''qwerty12
Spring24!
Alpha99#
Summer-Lake-29
Cloud!River88
Orbit-Pine-73-Signal!
Summit-Cedar-41-Harbor!'''

raw = sys.stdin.read().strip() or DEFAULT_LIST
passwords = [ln.strip() for ln in raw.splitlines() if ln.strip()]

records = []
for pw in passwords:
    pool = (26 if any(c.islower() for c in pw) else 0) + \
           (26 if any(c.isupper() for c in pw) else 0) + \
           (10 if any(c.isdigit() for c in pw) else 0) + \
           (32 if any(c in string.punctuation for c in pw) else 0)
    bits = round(len(pw) * math.log2(pool), 1) if pool > 0 else 0.0
    compliant = (len(pw) >= 12 and bits >= 65.0)
    masked = pw[:2] + "*" * max(1, len(pw) - 3) + pw[-1]
    records.append((masked, len(pw), bits, compliant))
    print(f"{masked:24s} | Len={len(pw):2d} | Entropy={bits:5.1f} bits | {'COMPLIANT' if compliant else 'NON-COMPLIANT'}")

passed = sum(1 for r in records if r[3])
failed = len(records) - passed
print(f"\nCompliance Summary: {passed} Passed / {failed} Failed")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
lens = [r[1] for r in records]
ents = [r[2] for r in records]
cols = ["#059669" if r[3] else "#DC2626" for r in records]
ax1.scatter(lens, ents, c=cols, s=95, edgecolors="#0F172A", alpha=0.88)
for lbl, l_v, e_v, _ in records:
    ax1.annotate(lbl[:10], (l_v, e_v), textcoords="offset points", xytext=(4, 4), fontsize=7.5)
ax1.axvline(12, color="#2563EB", linestyle="--", linewidth=1.2, label="Min Length (12)")
ax1.axhline(65, color="#D97706", linestyle="--", linewidth=1.2, label="Min Entropy (65b)")
ax1.set_xlabel("Password Length (chars)")
ax1.set_ylabel("Entropy (bits)")
ax1.set_title("Password Strength Scatter Plot")
ax1.legend(loc="lower right", fontsize=7.5)
ax1.grid(True, linestyle="--", alpha=0.35)

ax2.pie(
    [passed, failed],
    labels=[f"Compliant ({passed})", f"Weak/Fail ({failed})"],
    colors=["#059669", "#DC2626"],
    autopct="%1.0f%%",
    startangle=90,
    wedgeprops={"edgecolor": "white", "linewidth": 1.5}
)
ax2.set_title("Policy Pass Rate")
plt.tight_layout()
plt.show()
""",
      sampleStdin = """qwerty12
Spring24!
Summer-Lake-29
Cloud!River88
Orbit-Pine-73-Signal!""",
      sampleInputDescription = "Enter one password per line to evaluate batch policy compliance.",
      expectedOutput = """qw*****2                 | Len= 8 | Entropy= 41.4 bits | NON-COMPLIANT
Sp******!                | Len= 9 | Entropy= 58.1 bits | NON-COMPLIANT
Su***********9           | Len=14 | Entropy= 83.2 bits | COMPLIANT
Cl**********8            | Len=13 | Entropy= 85.2 bits | COMPLIANT
Or******************!    | Len=21 | Entropy=137.7 bits | COMPLIANT

Compliance Summary: 3 Passed / 2 Failed""",
      explanationSteps = listOf(
        "Computes character-pool entropy across every candidate password cleanly.",
        "Evaluates dual policy requirements (minimum 12 chars and 65 bits).",
        "Plots a Length-vs-Entropy Scatter Plot with threshold crosshairs and a Compliance Pie Chart."
      ),
      chartTypes = listOf("Password Strength Graph", "Scatter Plot", "Pie Chart"),
      graphicalOutputSummary = "Password Strength Scatter Plot (Length vs Entropy with threshold crosshairs) and Policy Compliance Pie Chart.",
      advantages = listOf(
        "Clearly illustrates how longer passphrases achieve higher entropy without awkward symbols."
      ),
      realWorldApplications = listOf(
        "IAM password policy migration audits and enterprise passphrase training."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why is an 8-character password with 1 uppercase and 1 symbol still non-compliant?",
          "Even with a large symbol pool, 8 characters yields ~41-52 bits and can be brute-forced rapidly on modern multi-GPU rigs."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How should an enterprise handle legacy accounts with weak passwords without locking users out immediately?",
          "Upgrade password hashing on next login, enforce breached-password checks at next password change, and mandate MFA immediately as a compensating control."
        )
      ),
      securityTakeaways = listOf(
        "Promote 14+ character random passphrases over short complex strings."
      )
    ),

    // LAB 20: Vulnerability & Open Port Exposure Heatmap
    CyberPythonLab(
      id = "cs_py_20",
      number = 20,
      title = "Host Port Exposure & CVSS Risk Heatmap",
      level = CyberLevel.ADVANCED,
      defenseGoal = "Audit simulated host service-port inventories (`host,port,service,cvss`) to eliminate unnecessary attack surface and prioritize patching.",
      aim = "To aggregate open service exposure and CVSS scores across hosts and render a Host-x-Service CVSS Heatmap & Cumulative Exposure Bar Graph.",
      theory = "Attack Surface Management minimizes exposed network ports and prioritizes patching based on CVSS severity and host exposure. Leaving legacy services (Telnet 23, unauthenticated Redis 6379, SMB 445) exposed dramatically increases initial-access risk.",
      algorithm = listOf(
        "Read host exposure records `hostname,port_service,cvss_score` from stdin.",
        "Build a `Host x Service` CVSS matrix and sum cumulative exposure per host.",
        "Flag critical exposures (`CVSS >= 8.0`) requiring immediate firewall/patch action.",
        "Plot a Host x Service CVSS Heatmap alongside a Cumulative Host Risk Bar Graph."
      ),
      sourceCode = """import sys
from collections import defaultdict
import numpy as np
import matplotlib.pyplot as plt

DEFAULT_SCAN = '''web-01,443/HTTPS,2.0
web-01,22/SSH,5.3
db-01,5432/Postgres,7.8
db-01,22/SSH,5.3
db-01,6379/Redis,9.8
legacy-01,23/Telnet,9.1
legacy-01,445/SMB,9.8
legacy-01,22/SSH,6.5
api-01,443/HTTPS,2.0'''

raw = sys.stdin.read().strip() or DEFAULT_SCAN
host_total = defaultdict(float)
cell_cvss = defaultdict(float)
hosts_set, svcs_set = set(), set()

print("Host Attack-Surface & CVSS Exposure Audit")
print("-" * 68)
for line in raw.splitlines():
    parts = [p.strip() for p in line.split(",")]
    if len(parts) != 3:
        continue
    host, svc, cvss_s = parts
    try:
        cvss = max(0.0, min(10.0, float(cvss_s)))
    except ValueError:
        continue
    hosts_set.add(host)
    svcs_set.add(svc)
    cell_cvss[(host, svc)] = max(cell_cvss[(host, svc)], cvss)
    host_total[host] += cvss
    tag = "CRITICAL PATCH/CLOSE" if cvss >= 8.0 else ("MEDIUM" if cvss >= 5.0 else "LOW")
    print(f"  {host:10s} | {svc:14s} | CVSS={cvss:4.1f} | {tag}")

hosts = sorted(hosts_set, key=lambda h: host_total[h], reverse=True)
svcs = sorted(svcs_set)
heat = np.array([[cell_cvss[(h, s)] for s in svcs] for h in hosts])
totals = [round(host_total[h], 1) for h in hosts]
print(f"\nHighest Exposure Host: {hosts[0]} (Cumulative CVSS={totals[0]:.1f})")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.4, 4.0))
im = ax1.imshow(heat, cmap="YlOrRd", aspect="auto", vmin=0, vmax=10)
ax1.set_xticks(range(len(svcs)))
ax1.set_xticklabels(svcs, rotation=28, ha="right", fontsize=7.5)
ax1.set_yticks(range(len(hosts)))
ax1.set_yticklabels(hosts, fontsize=8.5)
for i in range(len(hosts)):
    for j in range(len(svcs)):
        val = heat[i, j]
        if val > 0:
            ax1.text(j, i, f"{val:.1f}", ha="center", va="center",
                     color="white" if val >= 6.5 else "#0F172A", fontsize=8, fontweight="bold")
ax1.set_title("Host x Service CVSS Heatmap")
fig.colorbar(im, ax=ax1, fraction=0.046, pad=0.04)

colors = ["#DC2626" if t >= 20 else ("#D97706" if t >= 10 else "#059669") for t in totals]
bars = ax2.bar(hosts, totals, color=colors, edgecolor="#0F172A")
for bar, tot in zip(bars, totals):
    ax2.text(bar.get_x() + bar.get_width() / 2, tot + 0.5, f"{tot:.1f}", ha="center", fontsize=8.5, fontweight="bold")
ax2.set_ylim(0, max(totals) + 5)
ax2.set_ylabel("Cumulative CVSS Exposure")
ax2.set_title("Attack Surface Score by Host")
ax2.grid(axis="y", linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """web-01,443/HTTPS,2.0
web-01,22/SSH,5.3
db-01,5432/Postgres,7.8
db-01,6379/Redis,9.8
legacy-01,23/Telnet,9.1
legacy-01,445/SMB,9.8""",
      sampleInputDescription = "Enter host service inventory rows: hostname,port/service,cvss_score",
      expectedOutput = """Host Attack-Surface & CVSS Exposure Audit
--------------------------------------------------------------------
  web-01     | 443/HTTPS      | CVSS= 2.0 | LOW
  web-01     | 22/SSH         | CVSS= 5.3 | MEDIUM
  db-01      | 5432/Postgres  | CVSS= 7.8 | MEDIUM
  db-01      | 6379/Redis     | CVSS= 9.8 | CRITICAL PATCH/CLOSE
  legacy-01  | 23/Telnet      | CVSS= 9.1 | CRITICAL PATCH/CLOSE
  legacy-01  | 445/SMB        | CVSS= 9.8 | CRITICAL PATCH/CLOSE

Highest Exposure Host: legacy-01 (Cumulative CVSS=18.9)""",
      explanationSteps = listOf(
        "Parses simulated asset-service exposure records safely without performing live network scans.",
        "Maps host x service CVSS severities into a 2D heatmap matrix and totals per-host exposure.",
        "Highlights critical unencrypted/datastore ports (`Redis 6379`, `Telnet 23`, `SMB 445`).",
        "Generates a CVSS Heatmap paired with a Host Attack-Surface Bar Graph."
      ),
      chartTypes = listOf("Heatmap", "Bar Graph"),
      graphicalOutputSummary = "Host x Service CVSS Severity Heatmap alongside a Bar Graph ranking cumulative attack-surface score per host.",
      advantages = listOf(
        "Connects vulnerability scoring (CVSS) directly to unnecessary open-port remediation."
      ),
      realWorldApplications = listOf(
        "Cloud security posture management (CSPM) and authorized internal vulnerability reviews."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why close unused ports even if the underlying daemon is patched?",
          "Closing ports reduces blast radius against future zero-day bugs and eliminates credential/misconfiguration attack paths."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "Why is an exposed Redis port (6379) often rated Critical?",
          "Redis frequently runs without authentication by default and supports commands that can dump data or write SSH keys/cron jobs if misconfigured."
        )
      ),
      securityTakeaways = listOf(
        "Decommission legacy plaintext protocols (Telnet) and isolate datastores (Postgres/Redis) to localhost or private VPC subnets."
      )
    )
  )
}
