package com.example.data.cyber

import com.example.model.CyberLabQa
import com.example.model.CyberLevel
import com.example.model.CyberPythonLab

object CyberSecurityPythonLabsCoreData {

  val labs: List<CyberPythonLab> = listOf(
    // LAB 1: Password Strength Analyzer + Password Strength Graph & Bar Graph
    CyberPythonLab(
      id = "cs_py_01",
      number = 1,
      title = "Password Strength & Entropy Analyzer",
      level = CyberLevel.BEGINNER,
      defenseGoal = "Calculate NIST-aligned Shannon entropy, character pool size, crack-time resistance, and policy compliance locally without transmitting secrets.",
      aim = "To evaluate candidate passwords quantitatively using character-pool entropy, sequence/repetition penalties, and crack-time estimation, and visualize password strength scores.",
      theory = "Password strength depends on unpredictability (entropy in bits = L * log2(N), where L is length and N is the effective character pool). Pure length often outperforms short passwords with predictable substitutions (e.g., 'P@ss1'). Effective auditors combine pool entropy with checks against weak patterns, sequential characters, and short lengths per NIST SP 800-63B.",
      algorithm = listOf(
        "Read newline-separated candidate passwords from stdin (fallback to baseline samples if empty).",
        "For each password, inspect lowercase, uppercase, digit, and punctuation presence to determine pool size N.",
        "Compute raw entropy = len(pw) * log2(N), then subtract penalties for short length (<12), repeated characters, or common weak patterns.",
        "Classify verdict (Critical, Weak, Moderate, Strong) and estimate offline GPU guesses (10^10 guesses/sec).",
        "Plot a color-coded horizontal Password Strength Graph (Bar Graph) with policy threshold markers."
      ),
      sourceCode = """import math
import string
import sys
import matplotlib.pyplot as plt

DEFAULT_PASSWORDS = '''admin123
Winter2025!
qwerty99
BlueRiver#842
Cedar-Orbit-94-Signal!'''

raw_stdin = sys.stdin.read().strip()
candidates = [line.strip() for line in (raw_stdin or DEFAULT_PASSWORDS).splitlines() if line.strip()]

COMMON_WEAK = {"password", "admin", "qwerty", "letmein", "123456", "welcome"}

def evaluate_password(pw: str):
    pool = 0
    if any(c.islower() for c in pw): pool += 26
    if any(c.isupper() for c in pw): pool += 26
    if any(c.isdigit() for c in pw): pool += 10
    if any(c in string.punctuation for c in pw): pool += 32

    raw_bits = len(pw) * math.log2(pool) if pool > 0 else 0.0
    penalty = 0.0
    low = pw.lower()
    if any(w in low for w in COMMON_WEAK):
        penalty += 22.0
    if len(set(pw)) <= max(1, len(pw) // 2):
        penalty += 12.0
    if len(pw) < 12:
        penalty += (12 - len(pw)) * 2.0

    effective_bits = max(0.0, round(raw_bits - penalty, 1))
    if len(pw) < 8 or effective_bits < 35:
        verdict = "Critical"
    elif len(pw) < 12 or effective_bits < 58:
        verdict = "Weak"
    elif effective_bits < 80:
        verdict = "Moderate"
    else:
        verdict = "Strong"
    score_100 = min(100, int(round((effective_bits / 110.0) * 100)))
    return len(pw), pool, round(raw_bits, 1), effective_bits, score_100, verdict

results = []
print(f"{'Candidate':24s} | {'Len':>3s} | {'Pool':>4s} | {'Effective':>9s} | {'Score':>5s} | Verdict")
print("-" * 76)
for pw in candidates:
    length, pool, raw_b, eff_b, score, verdict = evaluate_password(pw)
    masked = pw if len(pw) <= 4 else (pw[:2] + "*" * (len(pw) - 4) + pw[-2:])
    results.append((masked, eff_b, score, verdict))
    print(f"{masked:24s} | {length:3d} | {pool:4d} | {eff_b:6.1f} b | {score:3d}/100 | {verdict}")

labels = [r[0] for r in results]
entropies = [r[1] for r in results]
colors = [
    "#DC2626" if r[3] == "Critical" else
    "#D97706" if r[3] == "Weak" else
    "#2563EB" if r[3] == "Moderate" else "#059669"
    for r in results
]

fig, ax = plt.subplots(figsize=(7.0, 4.2))
bars = ax.barh(labels, entropies, color=colors, edgecolor="#0F172A", linewidth=0.6)
ax.axvline(58, color="#D97706", linestyle="--", linewidth=1.4, label="Minimum Acceptable (58 bits)")
ax.axvline(80, color="#059669", linestyle=":", linewidth=1.6, label="Strong Passphrase Target (80 bits)")
for bar, (_, eff_b, _, verdict) in zip(bars, results):
    ax.text(bar.get_width() + 1.5, bar.get_y() + bar.get_height() / 2,
            f"{eff_b:.1f}b ({verdict})", va="center", fontsize=8.5, fontweight="bold")
ax.set_xlim(0, max(entropies + [95]) + 28)
ax.set_xlabel("Effective Entropy (bits)")
ax.set_title("Password Strength & Effective Entropy Analysis")
ax.grid(axis="x", linestyle="--", alpha=0.35)
ax.legend(loc="lower right", fontsize=8)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """admin123
Winter2025!
BlueRiver#842
Cedar-Orbit-94-Signal!""",
      sampleInputDescription = "Enter one password per line to analyze entropy and strength.",
      expectedOutput = """Candidate                | Len | Pool | Effective | Score | Verdict
----------------------------------------------------------------------------
ad****23                 |   8 |   36 |   11.4 b |  10/100 | Critical
Wi*******5!              |  11 |   94 |   69.0 b |  63/100 | Weak
Bl*********42            |  13 |   94 |   85.2 b |  77/100 | Strong
Ce******************l!   |  22 |   94 |  144.2 b | 100/100 | Strong""",
      explanationSteps = listOf(
        "Reads candidate passwords from stdin and masks middle characters in console/plot labels for privacy hygiene.",
        "Determines character alphabet size N dynamically across lowercase, uppercase, digits, and ASCII symbols.",
        "Applies dictionary substring, low-uniqueness, and short-length penalties so predictable strings like 'admin123' drop to Critical.",
        "Plots a horizontal Bar Graph color-coded by risk tier against 58-bit and 80-bit policy threshold lines."
      ),
      chartTypes = listOf("Bar Graph", "Password Strength Graph"),
      graphicalOutputSummary = "Horizontal color-coded Bar Graph plotting effective bit entropy per masked password against Weak (58-bit) and Strong (80-bit) policy thresholds.",
      advantages = listOf(
        "Never sends candidate passwords over external networks during auditing.",
        "Combines mathematical entropy with heuristic dictionary/repetition penalties.",
        "Color-coded visual chart makes policy gaps immediately clear to learners."
      ),
      realWorldApplications = listOf(
        "Client-side registration password strength meters (e.g., zxcvbn-style UX).",
        "Enterprise Active Directory password policy compliance audits.",
        "Security awareness workshops illustrating passphrase length benefits."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why does password length increase entropy faster than adding one symbol?",
          "Each added character multiplies the search space by the entire pool size N (exponential growth N^L), whereas adding a symbol class only increases the base N once."
        ),
        CyberLabQa(
          "Why subtract penalties from raw L*log2(N) entropy?",
          "Dictionary words and repeated characters are tested first by cracking tools (hashcat/John), making real guessability far lower than uniform random math assumes."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How should verified passwords be stored after passing a strength check?",
          "Hash with a memory-hard KDF such as Argon2id (or bcrypt/scrypt) using a unique cryptographic per-user salt, never plain SHA-256 or MD5."
        ),
        CyberLabQa(
          "What does NIST SP 800-63B recommend regarding periodic forced password rotation?",
          "Avoid arbitrary periodic rotation without evidence of compromise; instead check new passwords against breached password corpuses and enforce MFA."
        )
      ),
      securityTakeaways = listOf(
        "Length contributes more reliably to entropy than predictable character substitutions alone.",
        "Always screen passwords against known breached-credential corpora and store using Argon2id."
      )
    ),

    // LAB 2: File Integrity Checker (SHA-256)
    CyberPythonLab(
      id = "cs_py_02",
      number = 2,
      title = "File Integrity Checker (SHA-256 Monitor)",
      level = CyberLevel.BEGINNER,
      defenseGoal = "Detect unauthorized file tampering via cryptographic SHA-256 checksum comparison and bit-level avalanche measurement.",
      aim = "To verify baseline vs current file payloads using SHA-256 digests, compute bit/byte drift, and visualize file integrity verification status.",
      theory = "File Integrity Monitoring (FIM) records cryptographic hashes (SHA-256) of critical system binaries and configuration files when in a known-good state. Because SHA-256 exhibits the avalanche effect (~50% output bit flip from a 1-bit input change), any unauthorized edit produces an unmistakable digest mismatch.",
      algorithm = listOf(
        "Read pipe-delimited records `filename|baseline_content|current_content` from stdin (or use baseline configs).",
        "Compute expected and actual SHA-256 digests for every file entry.",
        "Count Hamming bit distance between the 256-bit baseline and current digests.",
        "Classify each file as INTACT or TAMPERED and calculate integrity pass rate.",
        "Render a dual-panel Bar Graph showing integrity status and digest bit-change percentage."
      ),
      sourceCode = """import hashlib
import sys
import matplotlib.pyplot as plt

DEFAULT_RECORDS = '''sshd_config|PermitRootLogin no;PasswordAuth no|PermitRootLogin no;PasswordAuth no
tls_policy.conf|tls_min=1.3;ciphers=TLS_AES_256_GCM|tls_min=1.0;ciphers=TLS_AES_256_GCM
ufw_rules.v4|allow 443/tcp;deny 23/tcp|allow 443/tcp;deny 23/tcp
sudoers.d/app|deploy ALL=(ALL) NOPASSWD:/bin/systemctl|deploy ALL=(ALL) NOPASSWD:ALL'''

raw_stdin = sys.stdin.read().strip()
lines = [ln.strip() for ln in (raw_stdin or DEFAULT_RECORDS).splitlines() if "|" in ln]

def sha256_hex(text: str) -> str:
    return hashlib.sha256(text.encode("utf-8")).hexdigest()

def bit_diff_pct(hex_a: str, hex_b: str) -> float:
    xor_val = int(hex_a, 16) ^ int(hex_b, 16)
    return round((xor_val.bit_count() / 256.0) * 100.0, 1)

names, diff_pcts, statuses = [], [], []
print(f"{'File':18s} | {'Status':8s} | {'Bit Diff':8s} | {'Expected Prefix':16s} | Actual Prefix")
print("-" * 82)
for line in lines:
    parts = [p.strip() for p in line.split("|", 2)]
    if len(parts) < 3:
        continue
    fname, base_txt, cur_txt = parts
    h_base = sha256_hex(base_txt)
    h_cur = sha256_hex(cur_txt)
    matched = (h_base == h_cur)
    diff = bit_diff_pct(h_base, h_cur)
    status = "INTACT" if matched else "TAMPERED"
    names.append(fname)
    diff_pcts.append(diff)
    statuses.append(status)
    print(f"{fname:18s} | {status:8s} | {diff:6.1f}% | {h_base[:16]} | {h_cur[:16]}")

intact_count = statuses.count("INTACT")
tampered_count = statuses.count("TAMPERED")
print(f"\nSummary: {intact_count}/{len(statuses)} files verified intact, {tampered_count} tampered alert(s).")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(7.6, 3.8))
bar_colors = ["#059669" if s == "INTACT" else "#DC2626" for s in statuses]
bars = ax1.barh(names, diff_pcts, color=bar_colors, edgecolor="#0F172A", linewidth=0.6)
ax1.axvline(50.0, color="#64748B", linestyle="--", linewidth=1.2, label="Ideal Avalanche (50%)")
for bar, pct, st in zip(bars, diff_pcts, statuses):
    ax1.text(max(pct, 1.0) + 1.5, bar.get_y() + bar.get_height() / 2,
             f"{pct:.1f}% ({st})", va="center", fontsize=8)
ax1.set_xlim(0, 72)
ax1.set_xlabel("SHA-256 Bit Change (%)")
ax1.set_title("Per-File Digest Drift")
ax1.legend(loc="lower right", fontsize=7.5)
ax1.grid(axis="x", linestyle="--", alpha=0.35)

ax2.pie(
    [max(intact_count, 0), max(tampered_count, 0)],
    labels=[f"Intact ({intact_count})", f"Tampered ({tampered_count})"],
    colors=["#059669", "#DC2626"],
    autopct="%1.0f%%",
    startangle=90,
    wedgeprops={"edgecolor": "white", "linewidth": 1.5}
)
ax2.set_title("Integrity Audit Share")
plt.tight_layout()
plt.show()
""",
      sampleStdin = """sshd_config|PermitRootLogin no|PermitRootLogin no
tls_policy.conf|tls_min=1.3|tls_min=1.0
ufw_rules.v4|allow 443/tcp|allow 443/tcp
sudoers.d/app|NOPASSWD:/bin/systemctl|NOPASSWD:ALL""",
      sampleInputDescription = "Provide pipe-separated lines: filename|baseline_text|current_text",
      expectedOutput = """File               | Status   | Bit Diff | Expected Prefix  | Actual Prefix
----------------------------------------------------------------------------------
sshd_config        | INTACT   |    0.0% | 8db7a8cf59a16f71 | 8db7a8cf59a16f71
tls_policy.conf    | TAMPERED |   53.5% | 9e5c6270e5f2bb20 | d7a43ab1b00c5f5d
ufw_rules.v4       | INTACT   |    0.0% | 09583842f8317cb9 | 09583842f8317cb9
sudoers.d/app      | TAMPERED |   52.0% | 67498ea50f7f67c4 | 3cf1b09e12687230

Summary: 2/4 files verified intact, 2 tampered alert(s).""",
      explanationSteps = listOf(
        "Parses pipe-delimited baseline and observed file contents from stdin.",
        "Hashes both strings with `hashlib.sha256` and compares exact hex digests.",
        "Computes `xor.bit_count() / 256` to measure the real cryptographic avalanche percentage when a file is altered.",
        "Displays both a Bar Graph of bit-level digest drift and a Pie Chart of intact vs tampered share."
      ),
      chartTypes = listOf("Bar Graph", "Pie Chart"),
      graphicalOutputSummary = "Dual-chart view: left Bar Graph displays exact SHA-256 bit-change % per file (~50% avalanche on tamper), right Pie Chart summarizes intact vs tampered proportion.",
      advantages = listOf(
        "Catches even single-character configuration downgrades immediately.",
        "Quantifies avalanche bit diffusion directly from actual SHA-256 outputs.",
        "Requires no external dependencies beyond standard `hashlib` + Matplotlib."
      ),
      realWorldApplications = listOf(
        "Host-based File Integrity Monitoring tools (AIDE, OSSEC, Wazuh).",
        "Verifying downloaded software packages and container image digests.",
        "Detecting unauthorized edits to `/etc/ssh/sshd_config` or sudoers files."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why is SHA-256 preferred over MD5 or SHA-1 for file integrity?",
          "MD5 and SHA-1 have practical collision attacks allowing crafted malicious files to share the same hash as benign ones; SHA-256 remains collision-resistant."
        ),
        CyberLabQa(
          "What is the cryptographic avalanche effect?",
          "Changing a single input bit causes roughly 50% of output digest bits to flip unpredictably, preventing attackers from predicting hash deltas."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "Where should known-good baseline hashes be stored on a hardened server?",
          "Store baseline manifests off-host (append-only SIEM/object store) or signed with an offline private key so a root attacker cannot update the checksum database."
        )
      ),
      securityTakeaways = listOf(
        "Even a tiny change (`1.3` -> `1.0`) triggers ~50% bit flips across the 256-bit SHA-256 output.",
        "Always protect baseline integrity manifests with read-only or off-host storage."
      )
    ),

    // LAB 3: HMAC-SHA256 Webhook Tamper Detector
    CyberPythonLab(
      id = "cs_py_03",
      number = 3,
      title = "HMAC-SHA256 Webhook Tamper Detector",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Authenticate webhook messages with keyed HMAC-SHA256 and constant-time comparison (`hmac.compare_digest`).",
      aim = "To generate and verify keyed HMAC-SHA256 signatures, demonstrate resistance against unkeyed tampering, and plot digest bit differences across test scenarios.",
      theory = "A plain SHA-256 hash guarantees integrity only if the hash itself travels over a trusted channel. Keyed-Hash Message Authentication Code (HMAC) mixes a shared secret key into inner and outer SHA-256 pads (`H(K^opad || H(K^ipad || m))`), proving both integrity and sender authenticity. Verification must use `hmac.compare_digest` to prevent timing side-channel leaks.",
      algorithm = listOf(
        "Read `secret|authentic_payload|tampered_payload` from stdin (fallback to webhook JSON sample).",
        "Compute authentic HMAC-SHA256 tag using the shared secret.",
        "Recompute HMAC tags for authentic payload, tampered payload, and wrong-key payload.",
        "Verify all cases via `hmac.compare_digest` and measure Hamming bit distance from the authentic tag.",
        "Render a Bar Graph comparing HMAC verification bit divergence across the three scenarios."
      ),
      sourceCode = """import hashlib
import hmac
import sys
import matplotlib.pyplot as plt

DEFAULT_INPUT = '''pbrain-demo-signing-key-rotate-monthly
{"event":"invoice.paid","amount":4900,"currency":"USD"}
{"event":"invoice.paid","amount":1,"currency":"USD"}'''

raw = sys.stdin.read().strip()
lines = [ln.strip() for ln in (raw or DEFAULT_INPUT).splitlines() if ln.strip()]
secret = (lines[0] if len(lines) > 0 else "pbrain-secret-key").encode("utf-8")
authentic_payload = (lines[1] if len(lines) > 1 else '{"event":"ping","amount":100}').encode("utf-8")
tampered_payload = (lines[2] if len(lines) > 2 else '{"event":"ping","amount":1}').encode("utf-8")
wrong_secret = b"attacker-guessed-key"

expected_sig = hmac.new(secret, authentic_payload, hashlib.sha256).hexdigest()

scenarios = [
    ("Authentic + Valid Key", hmac.new(secret, authentic_payload, hashlib.sha256).hexdigest()),
    ("Tampered + Valid Key", hmac.new(secret, tampered_payload, hashlib.sha256).hexdigest()),
    ("Authentic + Wrong Key", hmac.new(wrong_secret, authentic_payload, hashlib.sha256).hexdigest()),
]

labels, diffs, verified_flags = [], [], []
print("Reference HMAC:", expected_sig)
print("-" * 74)
for name, candidate_sig in scenarios:
    ok = hmac.compare_digest(candidate_sig, expected_sig)
    diff_bits = (int(candidate_sig, 16) ^ int(expected_sig, 16)).bit_count()
    diff_pct = round((diff_bits / 256.0) * 100.0, 1)
    labels.append(name)
    diffs.append(diff_pct)
    verified_flags.append(ok)
    print(f"{name:22s} | verified={str(ok):5s} | bit_diff={diff_bits:3d}/256 ({diff_pct:4.1f}%)")

colors = ["#059669" if v else "#DC2626" for v in verified_flags]
fig, ax = plt.subplots(figsize=(7.0, 3.9))
bars = ax.bar(labels, diffs, color=colors, width=0.52, edgecolor="#0F172A")
ax.axhline(50.0, color="#64748B", linestyle="--", linewidth=1.2, label="Expected Tamper Divergence (~50%)")
for bar, pct, ok in zip(bars, diffs, verified_flags):
    tag = "VERIFIED" if ok else f"REJECTED ({pct:.1f}%)"
    ax.text(bar.get_x() + bar.get_width() / 2, bar.get_height() + 1.8,
            tag, ha="center", fontsize=8.5, fontweight="bold")
ax.set_ylim(0, 70)
ax.set_ylabel("Signature Bit Mismatch (%)")
ax.set_title("HMAC-SHA256 Webhook Authenticity Verification")
ax.legend(loc="upper left", fontsize=8)
ax.grid(axis="y", linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """pbrain-demo-signing-key-rotate-monthly
{"event":"invoice.paid","amount":4900,"currency":"USD"}
{"event":"invoice.paid","amount":1,"currency":"USD"}""",
      sampleInputDescription = "3 lines: line 1 = shared secret, line 2 = authentic JSON payload, line 3 = tampered payload.",
      expectedOutput = """Reference HMAC: a5c52fc3f1aa8e1637e3c536d53c569103f44ea6783bc76be72c12c086600d86
--------------------------------------------------------------------------
Authentic + Valid Key  | verified=True  | bit_diff=  0/256 ( 0.0%)
Tampered + Valid Key   | verified=False | bit_diff=116/256 (45.3%)
Authentic + Wrong Key  | verified=False | bit_diff=136/256 (53.1%)""",
      explanationSteps = listOf(
        "Reads secret key, authentic message, and tampered message from stdin.",
        "Computes 256-bit HMAC-SHA256 digests for valid, tampered-body, and wrong-key cases.",
        "Verifies signatures in constant time via `hmac.compare_digest` to block byte-by-byte timing attacks.",
        "Plots percentage of differing HMAC bits to illustrate why forged payloads cannot match."
      ),
      chartTypes = listOf("Bar Graph"),
      graphicalOutputSummary = "Vertical Bar Graph comparing signature bit mismatch (%) across Authentic, Tampered Payload, and Wrong Key scenarios.",
      advantages = listOf(
        "Proves both message integrity and key-holder authenticity simultaneously.",
        "Eliminates timing side-channel vulnerabilities using `hmac.compare_digest`.",
        "Visualizes why attackers without the signing key get ~50% random bit mismatch."
      ),
      realWorldApplications = listOf(
        "Verifying payment and CI/CD webhooks (Stripe, GitHub, Slack).",
        "Signed API request headers and microservice-to-microservice auth.",
        "Anti-replay timestamped signature envelopes."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why use `hmac.compare_digest(a, b)` instead of `a == b`?",
          "Standard `==` returns False immediately on the first mismatched byte, leaking timing clues attackers can exploit to forge HMACs byte-by-byte."
        ),
        CyberLabQa(
          "Why is HMAC better than `sha256(secret + message)`?",
          "Naive prefix hashing (`H(key || msg)`) is vulnerable to length-extension attacks on Merkle-Damgard hashes like SHA-256; HMAC's double nested construction prevents it."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How do you prevent replay attacks when using HMAC-signed webhooks?",
          "Include an `X-Timestamp` header inside the HMAC-signed string, reject requests older than a short window (e.g., 5 minutes), and cache seen nonces/event IDs."
        )
      ),
      securityTakeaways = listOf(
        "Plain hashes do not prove authenticity; HMAC binds a shared secret to the payload.",
        "Always pair HMAC verification with constant-time comparison and timestamp anti-replay checks."
      )
    ),

    // LAB 4: Security Log Analyzer (Auth Log Brute-Force Anomaly Triage - FIXED REGEX + Heatmap + Log Analysis Graph)
    CyberPythonLab(
      id = "cs_py_04",
      number = 4,
      title = "Security Log Analyzer & Brute-Force Detector",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Parse SSH authentication logs accurately with regex to detect credential-stuffing IPs, targeted accounts, and minute-by-minute attack heatmaps.",
      aim = "To parse authentication log streams, extract source IPs, targeted usernames, and timestamps, flag IPs exceeding failure thresholds, and generate a Log Analysis Graph & Heatmap.",
      theory = "Authentication logs (`/var/log/auth.log`) record every failed and accepted SSH login attempt. Rapid bursts of `Failed password` events from a single source IP targeting usernames like `root`, `admin`, or `oracle` indicate automated brute-force or dictionary spraying. Aggregating events by IP and time bucket enables Fail2ban/SIEM rule triggering.",
      algorithm = listOf(
        "Read raw auth log lines from stdin (fallback to realistic multi-IP SSH log dataset).",
        "Parse timestamp (HH:MM), outcome (Failed/Accepted), username, and IPv4 address using regex.",
        "Count failed vs accepted logins per IP and build an IP x Minute failure matrix.",
        "Flag any IP with failed attempts >= threshold (3) as `ALERT / BLOCK`.",
        "Generate a two-panel Log Analysis Graph: failed attempts Bar Graph + IP-by-Minute Heatmap."
      ),
      sourceCode = """import re
import sys
from collections import Counter, defaultdict
import numpy as np
import matplotlib.pyplot as plt

DEFAULT_LOGS = '''May 10 09:01:02 host sshd[101]: Failed password for invalid user admin from 198.51.100.24 port 51200 ssh2
May 10 09:01:15 host sshd[102]: Failed password for invalid user root from 198.51.100.24 port 51204 ssh2
May 10 09:02:09 host sshd[103]: Failed password for invalid user test from 198.51.100.24 port 51209 ssh2
May 10 09:02:12 host sshd[104]: Accepted publickey for deploy from 203.0.113.10 port 44120 ssh2
May 10 09:02:20 host sshd[105]: Failed password for invalid user oracle from 198.51.100.24 port 51233 ssh2
May 10 09:03:05 host sshd[106]: Failed password for invalid user admin from 192.0.2.55 port 40112 ssh2
May 10 09:03:22 host sshd[107]: Failed password for invalid user guest from 192.0.2.55 port 40120 ssh2
May 10 09:03:45 host sshd[108]: Failed password for root from 192.0.2.55 port 40144 ssh2
May 10 09:04:11 host sshd[109]: Failed password for deploy from 203.0.113.77 port 49100 ssh2
May 10 09:04:30 host sshd[110]: Accepted publickey for ops from 203.0.113.10 port 44180 ssh2'''

raw_logs = sys.stdin.read().strip() or DEFAULT_LOGS

fail_re = re.compile(r"(\d{2}:\d{2}):\d{2}.*Failed password for (?:invalid user )?(\S+) from (\d+\.\d+\.\d+\.\d+)")
ok_re = re.compile(r"(\d{2}:\d{2}):\d{2}.*Accepted \S+ for (\S+) from (\d+\.\d+\.\d+\.\d+)")

failures = Counter()
successes = Counter()
users_targeted = defaultdict(set)
ip_minute_counts = defaultdict(Counter)
minutes_seen = set()

for line in raw_logs.splitlines():
    m_fail = fail_re.search(line)
    if m_fail:
        hhmm, user, ip = m_fail.groups()
        failures[ip] += 1
        users_targeted[ip].add(user)
        ip_minute_counts[ip][hhmm] += 1
        minutes_seen.add(hhmm)
        continue
    m_ok = ok_re.search(line)
    if m_ok:
        hhmm, user, ip = m_ok.groups()
        successes[ip] += 1
        minutes_seen.add(hhmm)

THRESHOLD = 3
all_ips = sorted(set(failures.keys()) | set(successes.keys()), key=lambda x: (-failures[x], x))
print(f"{'Source IP':16s} | {'Failed':>6s} | {'Accepted':>8s} | {'Action':13s} | Targeted Users")
print("-" * 78)
for ip in all_ips:
    f_cnt = failures[ip]
    s_cnt = successes[ip]
    action = "ALERT / BLOCK" if f_cnt >= THRESHOLD else ("TRUSTED OK" if f_cnt == 0 else "MONITOR")
    u_list = ",".join(sorted(users_targeted[ip])) or "-"
    print(f"{ip:16s} | {f_cnt:6d} | {s_cnt:8d} | {action:13s} | {u_list}")

fail_ips = [ip for ip, _ in failures.most_common()] or ["None"]
fail_vals = [failures[ip] for ip in fail_ips]
mins = sorted(minutes_seen) or ["09:00"]
heat = np.array([[ip_minute_counts[ip][m] for m in mins] for ip in fail_ips], dtype=float)

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 4.0))
bar_colors = ["#DC2626" if v >= THRESHOLD else "#F59E0B" for v in fail_vals]
ax1.bar(fail_ips, fail_vals, color=bar_colors, edgecolor="#0F172A")
ax1.axhline(THRESHOLD, color="#991B1B", linestyle="--", linewidth=1.3, label=f"Block Threshold ({THRESHOLD})")
for idx, val in enumerate(fail_vals):
    ax1.text(idx, val + 0.12, str(val), ha="center", fontweight="bold", fontsize=9)
ax1.set_ylim(0, max(fail_vals + [THRESHOLD]) + 1)
ax1.set_ylabel("Failed Attempts")
ax1.set_title("Log Analysis: Brute-Force Failures")
ax1.tick_params(axis="x", rotation=20, labelsize=8)
ax1.legend(loc="upper right", fontsize=8)
ax1.grid(axis="y", linestyle="--", alpha=0.35)

im = ax2.imshow(heat, cmap="YlOrRd", aspect="auto", vmin=0)
ax2.set_xticks(range(len(mins)))
ax2.set_xticklabels(mins, fontsize=8)
ax2.set_yticks(range(len(fail_ips)))
ax2.set_yticklabels(fail_ips, fontsize=8)
for i in range(len(fail_ips)):
    for j in range(len(mins)):
        val = int(heat[i, j])
        ax2.text(j, i, str(val), ha="center", va="center",
                 color="white" if val >= 2 else "#0F172A", fontsize=8.5, fontweight="bold")
ax2.set_xlabel("Minute Window")
ax2.set_title("Auth Failure Heatmap (IP vs Time)")
fig.colorbar(im, ax=ax2, fraction=0.046, pad=0.04, label="Failures")
plt.tight_layout()
plt.show()
""",
      sampleStdin = """May 10 09:01:02 host sshd[101]: Failed password for invalid user admin from 198.51.100.24 port 51200 ssh2
May 10 09:01:15 host sshd[102]: Failed password for invalid user root from 198.51.100.24 port 51204 ssh2
May 10 09:02:09 host sshd[103]: Failed password for invalid user test from 198.51.100.24 port 51209 ssh2
May 10 09:02:12 host sshd[104]: Accepted publickey for deploy from 203.0.113.10 port 44120 ssh2
May 10 09:02:20 host sshd[105]: Failed password for invalid user oracle from 198.51.100.24 port 51233 ssh2
May 10 09:03:05 host sshd[106]: Failed password for invalid user admin from 192.0.2.55 port 40112 ssh2
May 10 09:03:22 host sshd[107]: Failed password for invalid user guest from 192.0.2.55 port 40120 ssh2
May 10 09:03:45 host sshd[108]: Failed password for root from 192.0.2.55 port 40144 ssh2
May 10 09:04:11 host sshd[109]: Failed password for deploy from 203.0.113.77 port 49100 ssh2""",
      sampleInputDescription = "Paste SSH/auth.log lines to triage failed password bursts and generate IP/time heatmaps.",
      expectedOutput = """Source IP        | Failed | Accepted | Action        | Targeted Users
------------------------------------------------------------------------------
198.51.100.24    |      4 |        0 | ALERT / BLOCK | admin,oracle,root,test
192.0.2.55       |      3 |        0 | ALERT / BLOCK | admin,guest,root
203.0.113.77     |      1 |        0 | MONITOR       | deploy
203.0.113.10     |      0 |        1 | TRUSTED OK    | -""",
      explanationSteps = listOf(
        "Fixes regex pattern (`\\d+` in Python regex without double-escaping inside Kotlin raw strings) so real IPv4 addresses and HH:MM timestamps match accurately.",
        "Separates `Failed password` and `Accepted` authentication events into counters and unique user sets.",
        "Builds a 2D NumPy matrix of failure counts indexed by `[IP][minute]`.",
        "Generates both a Log Analysis Bar Graph against the block threshold and a Heatmap showing attack timing."
      ),
      chartTypes = listOf("Log Analysis Graph", "Heatmap", "Bar Graph"),
      graphicalOutputSummary = "Side-by-side Log Analysis Bar Graph (failures per IP vs block threshold) and Attack Timing Heatmap (Source IP vs Minute window).",
      advantages = listOf(
        "Instant correlation between offending source IPs and burst time windows.",
        "Distinguishes trusted key-authenticated IPs from brute-force scanners.",
        "Accepts arbitrary custom SSH auth logs via stdin for live SOC practice."
      ),
      realWorldApplications = listOf(
        "Fail2ban and CrowdSec automated intrusion blocking pipelines.",
        "SIEM correlation rules (Splunk, Elastic Security, Wazuh) for SSH spraying.",
        "Incident response post-mortem timeline reconstruction."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why check for `Accepted` logins alongside `Failed password` bursts?",
          "A series of failures followed immediately by `Accepted` from the same external IP signals a likely successful compromise requiring urgent containment."
        ),
        CyberLabQa(
          "What risk arises if an automated blocker bans IPs blindly without an allowlist?",
          "An attacker spoofing or triggering failures from a corporate NAT/VPN IP could cause a self-inflicted Denial of Service locking out legitimate engineers."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How can defenders eliminate SSH password brute-forcing noise altogether?",
          "Disable password auth (`PasswordAuthentication no`), disable direct root login (`PermitRootLogin no`), enforce Ed25519 keys or SSH certificates, and restrict port 22 to VPN/Zero-Trust bastions."
        )
      ),
      securityTakeaways = listOf(
        "Automating log aggregation surfaces distributed credential-stuffing sources rapidly.",
        "Always check allowlisted bastion/VPN IPs before triggering automated firewall blocks."
      )
    ),

    // LAB 5: HTTP Security Headers Baseline Auditor
    CyberPythonLab(
      id = "cs_py_05",
      number = 5,
      title = "HTTP Security Headers Baseline Auditor",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Audit HTTP response headers case-insensitively to verify HSTS, CSP, X-Content-Type-Options, Frame guards, and Referrer controls.",
      aim = "To evaluate simulated HTTP response headers using weighted defensive scoring and visualize compliance vs missing controls.",
      theory = "Modern browsers rely on HTTP response headers to enforce client-side security boundaries. Missing `Content-Security-Policy` leaves XSS blasts unconstrained; missing `Strict-Transport-Security` allows SSL stripping; missing `X-Frame-Options` exposes apps to clickjacking; and verbose `Server` headers aid attacker fingerprinting.",
      algorithm = listOf(
        "Read `Header: Value` lines from stdin (fallback to sample nginx response).",
        "Normalize header names to lowercase for RFC-compliant case-insensitive lookup.",
        "Evaluate each required security header with weighted importance points (total = 100).",
        "Check for risky information-disclosure headers such as `Server` or `X-Powered-By`.",
        "Plot a horizontal weighted Bar Graph and Pie Chart of header compliance score."
      ),
      sourceCode = """import sys
import matplotlib.pyplot as plt

DEFAULT_HEADERS = '''Strict-Transport-Security: max-age=31536000; includeSubDomains
X-Content-Type-Options: nosniff
Referrer-Policy: strict-origin-when-cross-origin
Server: nginx/1.24.0'''

raw = sys.stdin.read().strip() or DEFAULT_HEADERS
observed = {}
for line in raw.splitlines():
    if ":" in line:
        k, v = line.split(":", 1)
        observed[k.strip().lower()] = v.strip()

POLICY = [
    ("content-security-policy", 30, "Mitigates XSS & inline script injection"),
    ("strict-transport-security", 25, "Enforces HTTPS & prevents downgrade"),
    ("x-frame-options", 20, "Blocks clickjacking via iframe embedding"),
    ("x-content-type-options", 15, "Prevents MIME-type sniffing"),
    ("referrer-policy", 10, "Controls sensitive URL referrer leakage"),
]

earned = 0
names, weights, statuses = [], [], []
print("HTTP Security Header Audit Report")
print("-" * 72)
for hdr, weight, risk in POLICY:
    names.append(hdr)
    if hdr in observed and observed[hdr]:
        earned += weight
        weights.append(weight)
        statuses.append("PASS")
        print(f"[PASS +{weight:2d}] {hdr:27s} -> {observed[hdr]}")
    else:
        weights.append(0)
        statuses.append("MISS")
        print(f"[MISS  0/{weight:2d}] {hdr:27s} -> Risk: {risk}")

for leaky in ("server", "x-powered-by"):
    if leaky in observed:
        print(f"[WARN] Information disclosure header present: {leaky}: {observed[leaky]}")

print(f"\nWeighted Header Hygiene Score: {earned}/100")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.0, 3.8))
bar_colors = ["#059669" if s == "PASS" else "#DC2626" for s in statuses]
max_weights = [p[1] for p in POLICY]
ax1.barh(names, max_weights, color="#E2E8F0", edgecolor="#CBD5E1", label="Max Weight")
ax1.barh(names, weights, color=bar_colors, edgecolor="#0F172A", label="Earned Score")
for idx, (st, w, mw) in enumerate(zip(statuses, weights, max_weights)):
    ax1.text(mw + 0.8, idx, f"{w}/{mw} ({st})", va="center", fontsize=8, fontweight="bold")
ax1.set_xlim(0, 44)
ax1.set_xlabel("Policy Weight Points")
ax1.set_title("Control Compliance Breakdown")
ax1.legend(loc="lower right", fontsize=7.5)
ax1.grid(axis="x", linestyle="--", alpha=0.3)

ax2.pie(
    [earned, max(0, 100 - earned)],
    labels=[f"Compliant ({earned}%)", f"Gap ({100 - earned}%)"],
    colors=["#059669", "#EF4444"],
    autopct="%1.0f%%",
    startangle=90,
    wedgeprops={"edgecolor": "white", "linewidth": 1.5}
)
ax2.set_title("Overall Header Score")
plt.tight_layout()
plt.show()
""",
      sampleStdin = """Strict-Transport-Security: max-age=31536000; includeSubDomains
X-Content-Type-Options: nosniff
Referrer-Policy: strict-origin-when-cross-origin
Server: nginx/1.24.0""",
      sampleInputDescription = "Enter HTTP response headers in `Header-Name: value` format, one per line.",
      expectedOutput = """HTTP Security Header Audit Report
------------------------------------------------------------------------
[MISS  0/30] content-security-policy     -> Risk: Mitigates XSS & inline script injection
[PASS +25] strict-transport-security   -> max-age=31536000; includeSubDomains
[MISS  0/20] x-frame-options             -> Risk: Blocks clickjacking via iframe embedding
[PASS +15] x-content-type-options      -> nosniff
[PASS +10] referrer-policy             -> strict-origin-when-cross-origin
[WARN] Information disclosure header present: server: nginx/1.24.0

Weighted Header Hygiene Score: 50/100""",
      explanationSteps = listOf(
        "Splits stdin lines on the first colon and normalizes all header keys to lowercase.",
        "Scores five core browser security headers using security-impact weights totaling 100 points.",
        "Flags banner leakage headers like `Server` and `X-Powered-By` as warnings.",
        "Renders an earned-vs-max Bar Graph alongside a compliance Pie Chart."
      ),
      chartTypes = listOf("Bar Graph", "Pie Chart"),
      graphicalOutputSummary = "Dual chart showing per-header weighted points earned vs target (Bar Graph) and total 0-100 compliance share (Pie Chart).",
      advantages = listOf(
        "Weights high-impact controls like CSP and HSTS appropriately.",
        "Runs cleanly without needing live outbound network requests.",
        "Case-insensitive comparison avoids false negatives across reverse proxies."
      ),
      realWorldApplications = listOf(
        "Automated CI/CD security smoke gates after reverse-proxy updates.",
        "OWASP Web Security Testing Guide (WSTG) configuration audits.",
        "Hardening Nginx, Envoy, or Cloudflare edge response policies."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why does `X-Content-Type-Options: nosniff` matter?",
          "It stops browsers from MIME-sniffing an uploaded text/image file and executing it as JavaScript or HTML."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How can `Content-Security-Policy` break an existing web app if misconfigured, and how do you roll it out safely?",
          "Overly strict CSP blocks legitimate scripts/styles. Deploy `Content-Security-Policy-Report-Only` first to collect violation telemetry before enforcing."
        )
      ),
      securityTakeaways = listOf(
        "Compare HTTP header keys case-insensitively per RFC 9110.",
        "Defense headers serve as critical containment when input validation or sanitization slips."
      )
    ),

    // LAB 6: CSPRNG Session & Key-Space Strength Demo
    CyberPythonLab(
      id = "cs_py_06",
      number = 6,
      title = "CSPRNG Token & Byte Uniformity Verifier",
      level = CyberLevel.BEGINNER,
      defenseGoal = "Generate cryptographically secure tokens via Python `secrets`, store only salted/hashed DB digests, and verify byte distribution uniformity.",
      aim = "To generate OS-backed CSPRNG session/CSRF tokens and OTPs using `secrets`, compute their DB storage digests, and plot byte frequency uniformity.",
      theory = "Python's `random` module uses Mersenne Twister, whose internal state can be reconstructed after observing 624 consecutive 32-bit outputs—making it fatal for session tokens or password reset links. The `secrets` module queries the OS CSPRNG (`/dev/urandom` / `getrandom()`), producing statistically uniform, unpredictable bytes.",
      algorithm = listOf(
        "Read optional `token_count,byte_sample_size` integers from stdin (default: `3,512`).",
        "Generate URL-safe session tokens, hex CSRF tokens, and 6-digit OTPs using `secrets`.",
        "Compute SHA-256 digests representing safe server-side DB storage.",
        "Sample random bytes via `secrets.token_bytes` and compute Shannon byte entropy (ideal ~8.0 bits/byte).",
        "Plot a Histogram of byte distribution and a Line Graph of brute-force keyspace growth."
      ),
      sourceCode = """import hashlib
import math
import secrets
import sys
import matplotlib.pyplot as plt

raw = sys.stdin.read().strip()
parts = [p.strip() for p in raw.split(",") if p.strip()]
token_count = max(1, min(8, int(parts[0]))) if len(parts) >= 1 and parts[0].isdigit() else 3
sample_bytes_len = max(128, min(4096, int(parts[1]))) if len(parts) >= 2 and parts[1].isdigit() else 512

print(f"Generating {token_count} CSPRNG credential set(s) & sampling {sample_bytes_len} OS random bytes:")
print("-" * 76)
for idx in range(1, token_count + 1):
    session_tok = secrets.token_urlsafe(32)
    csrf_tok = secrets.token_hex(16)
    otp = f"{secrets.randbelow(1_000_000):06d}"
    db_digest = hashlib.sha256(session_tok.encode("utf-8")).hexdigest()
    print(f"Set #{idx}: Session={session_tok[:20]}.. (len={len(session_tok)}) | CSRF={csrf_tok[:16]}.. | OTP={otp}")
    print(f"       DB SHA-256 Digest={db_digest}")

rand_bytes = list(secrets.token_bytes(sample_bytes_len))
counts = [0] * 256
for b in rand_bytes:
    counts[b] += 1
entropy_per_byte = -sum((c / sample_bytes_len) * math.log2(c / sample_bytes_len) for c in counts if c > 0)
print(f"\nSampled Byte Shannon Entropy: {entropy_per_byte:.3f} / 8.000 bits per byte")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.0, 3.8))
ax1.hist(rand_bytes, bins=16, color="#2563EB", edgecolor="white", alpha=0.88)
expected_per_bin = sample_bytes_len / 16.0
ax1.axhline(expected_per_bin, color="#DC2626", linestyle="--", linewidth=1.3, label=f"Uniform Mean ({expected_per_bin:.1f})")
ax1.set_xlabel("Byte Value Bucket (0-255)")
ax1.set_ylabel("Frequency")
ax1.set_title(f"CSPRNG Byte Uniformity ({entropy_per_byte:.2f} b/B)")
ax1.legend(loc="lower right", fontsize=7.5)
ax1.grid(axis="y", linestyle="--", alpha=0.35)

bit_lengths = [32, 64, 96, 128, 192, 256]
log10_guesses = [round(b * math.log10(2), 1) for b in bit_lengths]
ax2.plot(bit_lengths, log10_guesses, marker="o", color="#0F766E", linewidth=2.2)
for b, lg in zip(bit_lengths, log10_guesses):
    ax2.annotate(f"10^{lg:.0f}", (b, lg), textcoords="offset points", xytext=(0, 7), ha="center", fontsize=8)
ax2.set_xlabel("Token Entropy (bits)")
ax2.set_ylabel("Search Space (log10 guesses)")
ax2.set_title("Key-Space Brute-Force Scaling")
ax2.grid(True, linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = "3,512",
      sampleInputDescription = "Optional comma-separated values: token_sets_count,byte_sample_size (e.g. 3,512).",
      expectedOutput = """Generating 3 CSPRNG credential set(s) & sampling 512 OS random bytes:
----------------------------------------------------------------------------
Set #1: Session=<43-char-urlsafe-token> | CSRF=<32-hex-chars> | OTP=<6-digits>
       DB SHA-256 Digest=<64-hex-chars>
Sampled Byte Shannon Entropy: ~7.600-7.900 / 8.000 bits per byte (varies dynamically per CSPRNG run)""",
      explanationSteps = listOf(
        "Parses desired token set count and byte sample size safely with bounded limits.",
        "Creates 256-bit session tokens (`token_urlsafe(32)`), 128-bit CSRF hex tokens, and unbiased 6-digit OTPs (`randbelow`).",
        "Demonstrates hashing session/reset tokens with SHA-256 before DB persistence.",
        "Plots a 16-bin Histogram of OS random byte uniformity plus a Line Graph of exponential brute-force resistance."
      ),
      chartTypes = listOf("Histogram", "Line Graph"),
      graphicalOutputSummary = "Left Histogram verifies uniform byte distribution across 0-255; right Line Graph plots exponential log10 key-space scaling from 32 to 256 bits.",
      advantages = listOf(
        "Teaches both CSPRNG usage (`secrets`) and statistical verification (Shannon byte entropy).",
        "Reinforces why raw bearer tokens must be hashed before database storage."
      ),
      realWorldApplications = listOf(
        "Generating OAuth state, CSRF nonces, API bearer tokens, and password-reset links.",
        "Hardware/OS entropy health monitoring after VM boot."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why must `secrets` replace `random` for session tokens?",
          "`random` uses a deterministic Mersenne Twister PRNG that can be predicted once several outputs are observed; `secrets` uses the kernel CSPRNG."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "Why hash API keys with SHA-256 in the DB rather than storing plaintext or Argon2?",
          "Unlike user passwords, high-entropy 256-bit API keys cannot be dictionary-guessed, so fast SHA-256 lookups prevent DB read leaks while keeping API auth latency sub-millisecond."
        )
      ),
      securityTakeaways = listOf(
        "Never use Python's `random` for tokens, OTPs, or reset links—always use `secrets`.",
        "Hash long-lived API or reset tokens with SHA-256 before writing to persistent storage."
      )
    ),

    // LAB 7: Parameterized SQLite Query vs Unsafe Concatenation
    CyberPythonLab(
      id = "cs_py_07",
      number = 7,
      title = "SQL Injection Defense: Parameterized Queries",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Prove in-memory with `sqlite3` how bound `?` parameters neutralize SQL injection payloads compared to unsafe string interpolation.",
      aim = "To execute candidate lookup payloads against an in-memory SQLite table via parameterized queries, detect injection signatures, and graph query safety comparison.",
      theory = "SQL injection occurs when untrusted input is concatenated directly into a SQL statement, allowing syntax characters (`'`, `--`, `OR 1=1`) to alter the query's AST. Parameterized queries (prepared statements) transmit the SQL template and bound parameter values separately, ensuring the database engine treats all user strings strictly as inert literal data.",
      algorithm = listOf(
        "Create an in-memory SQLite `users` table with `(alice, student)`, `(bob, analyst)`, and `(admin, administrator)`.",
        "Read candidate username test strings from stdin (including benign usernames and SQLi payloads).",
        "Execute a safe parameterized `SELECT ... WHERE username = ?` query for every test string.",
        "Compute an injection-pattern risk score (quotes, comments, boolean tautologies, UNION keywords) for each input.",
        "Plot a Bar Graph comparing rows leaked under unsafe query logic simulation vs safe parameterized lookup (0 rows leaked)."
      ),
      sourceCode = """import re
import sqlite3
import sys
import matplotlib.pyplot as plt

DEFAULT_INPUTS = '''alice
alice' OR '1'='1
admin'--
' UNION SELECT 1,2--
bob'''

raw = sys.stdin.read().strip() or DEFAULT_INPUTS
inputs = [ln.strip() for ln in raw.splitlines() if ln.strip()]

conn = sqlite3.connect(":memory:")
cur = conn.cursor()
cur.execute("CREATE TABLE users (id INTEGER PRIMARY KEY, username TEXT, role TEXT)")
cur.executemany(
    "INSERT INTO users (username, role) VALUES (?, ?)",
    [("alice", "student"), ("bob", "analyst"), ("admin", "administrator")]
)

sqli_sig = re.compile(r"('|--|;|\bOR\b|\bUNION\b|\bSELECT\b|=)", re.IGNORECASE)

labels, param_rows, sqli_risks = [], [], []
print(f"{'Input Payload':26s} | {'Param Rows':10s} | {'SQLi Signals':12s} | Result")
print("-" * 78)
for idx, user_in in enumerate(inputs, 1):
    cur.execute("SELECT username, role FROM users WHERE username = ?", (user_in,))
    fetched = cur.fetchall()
    signals = len(sqli_sig.findall(user_in))
    short_lbl = f"#{idx} " + (user_in[:14] + ".." if len(user_in) > 14 else user_in)
    labels.append(short_lbl)
    param_rows.append(len(fetched))
    sqli_risks.append(min(100, signals * 22))
    print(f"{user_in[:26]:26s} | {len(fetched):10d} | {signals:12d} | {fetched}")

fig, ax = plt.subplots(figsize=(7.2, 4.0))
x = list(range(len(labels)))
w = 0.36
ax.bar([i - w / 2 for i in x], sqli_risks, width=w, color="#DC2626", label="Payload SQLi Pattern Risk (%)")
ax.bar([i + w / 2 for i in x], [r * 30 for r in param_rows], width=w, color="#059669", label="Param Query Exposure (0=Blocked)")
ax.set_xticks(x)
ax.set_xticklabels(labels, rotation=18, ha="right", fontsize=8)
ax.set_ylabel("Risk / Matched Row Scale")
ax.set_title("Parameterized Query Neutralization vs SQLi Risk")
ax.legend(loc="upper right", fontsize=8)
ax.grid(axis="y", linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """alice
alice' OR '1'='1
admin'--
' UNION SELECT 1,2--
bob""",
      sampleInputDescription = "Enter candidate username strings or SQLi test payloads, one per line.",
      expectedOutput = """Input Payload              | Param Rows | SQLi Signals | Result
------------------------------------------------------------------------------
alice                      |          1 |            0 | [('alice', 'student')]
alice' OR '1'='1           |          0 |            7 | []
admin'--                   |          0 |            2 | []
' UNION SELECT 1,2--       |          0 |            4 | []
bob                        |          1 |            0 | [('bob', 'analyst')]""",
      explanationSteps = listOf(
        "Initializes an isolated in-memory SQLite table containing sample accounts.",
        "Runs `cur.execute(..., (user_in,))` so every metacharacter is treated strictly as literal username text.",
        "Scores SQL injection tokens (`'`, `--`, `OR`, `UNION`, `SELECT`, `=`) to highlight malicious inputs.",
        "Graphs payload injection risk alongside parameterized query exposure (zero unauthorized rows returned)."
      ),
      chartTypes = listOf("Bar Graph"),
      graphicalOutputSummary = "Grouped Bar Graph contrasting SQLi signature risk (%) of each payload against actual exposure under parameterized SQLite binding.",
      advantages = listOf(
        "Demonstrates SQLi defense live in an isolated `:memory:` database.",
        "Shows both safe matches (`alice`, `bob`) and neutralized injection payloads (`[]`)."
      ),
      realWorldApplications = listOf(
        "Backend API authentication and search endpoints in Python/Kotlin/Go.",
        "ORM parameterized filters (SQLAlchemy, Room `@Query`, Exposed)."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Is escaping single quotes enough to stop SQL injection?",
          "No. Character-set mismatches, numeric parameters without quotes, and second-order contexts can bypass manual escaping; bound parameters are structurally safe."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How do you safely handle dynamic `ORDER BY` column names since parameters cannot bind identifiers?",
          "Validate the requested sort column and direction (`ASC`/`DESC`) against an explicit strict allowlist dictionary mapping user tokens to known column names."
        )
      ),
      securityTakeaways = listOf(
        "Never construct SQL commands using Python f-strings or string concatenation.",
        "Use bound parameters for values and strict allowlists for dynamic table/column identifiers."
      )
    ),

    // LAB 8: SSRF URL Allowlist & Private IP Blocker
    CyberPythonLab(
      id = "cs_py_08",
      number = 8,
      title = "SSRF URL Allowlist & Private IP Blocker",
      level = CyberLevel.ADVANCED,
      defenseGoal = "Validate outbound webhook URLs against HTTPS-only, port-443, IP-range blocks (loopback/private/IMDS), and explicit domain allowlists.",
      aim = "To classify outbound URL requests using `urllib.parse` and `ipaddress`, block Server-Side Request Forgery (SSRF) targets, and plot decision outcomes.",
      theory = "Server-Side Request Forgery (SSRF) tricks a backend server into fetching internal endpoints such as `127.0.0.1`, VPC services (`10.0.0.0/8`), or cloud Instance Metadata Services (`169.254.169.254`) to steal IAM credentials. Robust SSRF defense combines scheme/port pinning, private/link-local IP rejection after DNS resolution, and an explicit host allowlist.",
      algorithm = listOf(
        "Read candidate webhook URLs from stdin (fallback to benign + metadata/localhost SSRF tests).",
        "Parse URL scheme, hostname, and port using `urllib.parse.urlparse`.",
        "Reject non-HTTPS schemes, non-443 ports, missing hosts, and private/loopback/link-local IP literals.",
        "Enforce explicit domain membership in `ALLOWED_HOSTS`.",
        "Plot a Pie Chart and Bar Graph summarizing Allowed vs Blocked SSRF categories."
      ),
      sourceCode = """import ipaddress
import sys
from collections import Counter
from urllib.parse import urlparse
import matplotlib.pyplot as plt

ALLOWED_HOSTS = {"hooks.example.org", "api.trusted-partner.com"}

DEFAULT_URLS = '''http://169.254.169.254/latest/meta-data/
https://127.0.0.1:8080/admin
https://10.20.0.15/internal-metrics
https://evil-webhook.attacker.test/collect
https://hooks.example.org/events
https://api.trusted-partner.com/v2/notify'''

raw = sys.stdin.read().strip() or DEFAULT_URLS
urls = [ln.strip() for ln in raw.splitlines() if ln.strip()]

def validate_webhook_url(raw_url: str):
    parsed = urlparse(raw_url)
    if parsed.scheme != "https":
        return "Blocked: Non-HTTPS Scheme", f"REJECTED: Only HTTPS allowed ({parsed.scheme or 'none'})"
    if parsed.port not in (None, 443):
        return "Blocked: Non-443 Port", f"REJECTED: Non-standard port {parsed.port}"
    host = (parsed.hostname or "").lower()
    if not host:
        return "Blocked: Malformed URL", "REJECTED: Missing hostname"
    try:
        ip = ipaddress.ip_address(host)
        if ip.is_private or ip.is_loopback or ip.is_link_local or ip.is_reserved:
            return "Blocked: Private/IMDS IP", f"REJECTED: Internal/metadata IP blocked ({ip})"
    except ValueError:
        pass
    if host not in ALLOWED_HOSTS:
        return "Blocked: Unlisted Domain", f"REJECTED: Host '{host}' not in allowlist"
    return "Allowed: Verified Endpoint", f"ALLOWED: Verified external endpoint -> {host}"

categories = Counter()
print("SSRF Egress Policy Verification Results")
print("-" * 82)
for url in urls:
    cat, msg = validate_webhook_url(url)
    categories[cat] += 1
    print(f"{url:44s} => {msg}")

labels = list(categories.keys())
counts = [categories[k] for k in labels]
colors = ["#059669" if l.startswith("Allowed") else "#DC2626" if "IP" in l else "#F59E0B" for l in labels]

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.8))
ax1.barh(labels, counts, color=colors, edgecolor="#0F172A")
for i, c in enumerate(counts):
    ax1.text(c + 0.08, i, str(c), va="center", fontweight="bold", fontsize=9)
ax1.set_xlim(0, max(counts) + 1)
ax1.set_xlabel("URL Count")
ax1.set_title("SSRF Decision Breakdown")
ax1.grid(axis="x", linestyle="--", alpha=0.35)

allowed_n = categories.get("Allowed: Verified Endpoint", 0)
blocked_n = sum(counts) - allowed_n
ax2.pie(
    [allowed_n, blocked_n],
    labels=[f"Allowed ({allowed_n})", f"Blocked ({blocked_n})"],
    colors=["#059669", "#DC2626"],
    autopct="%1.0f%%",
    startangle=90,
    wedgeprops={"edgecolor": "white", "linewidth": 1.5}
)
ax2.set_title("Webhook Allow vs Block Rate")
plt.tight_layout()
plt.show()
""",
      sampleStdin = """http://169.254.169.254/latest/meta-data/
https://127.0.0.1:8080/admin
https://10.20.0.15/internal-metrics
https://evil-webhook.attacker.test/collect
https://hooks.example.org/events
https://api.trusted-partner.com/v2/notify""",
      sampleInputDescription = "Enter webhook URLs (one per line) to validate against SSRF allowlist and CIDR guards.",
      expectedOutput = """SSRF Egress Policy Verification Results
----------------------------------------------------------------------------------
http://169.254.169.254/latest/meta-data/     => REJECTED: Only HTTPS allowed (http)
https://127.0.0.1:8080/admin                 => REJECTED: Non-standard port 8080
https://10.20.0.15/internal-metrics          => REJECTED: Internal/metadata IP blocked (10.20.0.15)
https://evil-webhook.attacker.test/collect   => REJECTED: Host 'evil-webhook.attacker.test' not in allowlist
https://hooks.example.org/events             => ALLOWED: Verified external endpoint -> hooks.example.org
https://api.trusted-partner.com/v2/notify    => ALLOWED: Verified external endpoint -> api.trusted-partner.com""",
      explanationSteps = listOf(
        "Parses scheme, port, and hostname cleanly via `urlparse`.",
        "Uses Python's `ipaddress` module to detect RFC1918 private, loopback, and link-local `169.254.0.0/16` addresses.",
        "Applies explicit allowlist validation so arbitrary external callback domains are also rejected.",
        "Plots decision categories in a horizontal Bar Graph and an overall Allow vs Block Pie Chart."
      ),
      chartTypes = listOf("Bar Graph", "Pie Chart"),
      graphicalOutputSummary = "Horizontal Bar Graph of SSRF rejection reasons vs allowed calls, paired with an Allow/Block Pie Chart.",
      advantages = listOf(
        "Blocks multiple SSRF bypass paths (schemes, custom ports, private CIDRs, unlisted hosts).",
        "Operates purely on URL parsing without firing unsafe outbound HTTP calls."
      ),
      realWorldApplications = listOf(
        "SaaS webhook delivery workers and PDF/link-preview generators.",
        "Cloud egress proxies protecting AWS/GCP metadata services."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "Why is `169.254.169.254` a prime SSRF target?",
          "Cloud providers serve VM instance metadata and temporary IAM role credentials on link-local `169.254.169.254`."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "What is DNS rebinding in SSRF and how do you defeat it?",
          "An attacker's domain first resolves to a public IP during validation, then switches its DNS record to `127.0.0.1` right before the HTTP client connects. Defeat it by pinning the validated IP in the socket/transport layer and disabling HTTP redirects."
        )
      ),
      securityTakeaways = listOf(
        "Resolve and verify destination IPs at connect time and disable auto-redirects for untrusted URLs.",
        "Require IMDSv2 (`HttpTokens: required`) on cloud compute instances for defense in depth."
      )
    ),

    // LAB 9: Network Traffic Analyzer (Line Graph + Network Traffic Graph + Port Bar Graph)
    CyberPythonLab(
      id = "cs_py_09",
      number = 9,
      title = "Network Traffic Analyzer & Spike Detector",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Analyze flow telemetry (`minute,src_ip,dst_port,kilobytes,packets`) to compute bandwidth utilization, identify top talkers, and flag traffic bursts.",
      aim = "To aggregate network flow logs into per-minute throughput curves and port distributions, detect statistical spikes (mean + 1.5*std), and generate a Network Traffic Graph.",
      theory = "Network Traffic Analysis baselines normal throughput across time intervals and service ports (HTTPS 443, DNS 53, SSH 22, SMB 445). Sudden egress spikes or anomalous high-volume flows to uncommon ports often indicate data exfiltration, DDoS floods, or unauthorized backup transfers.",
      algorithm = listOf(
        "Read CSV flow records `minute,src_ip,dst_port,kb,packets` from stdin (fallback to realistic 10-minute SOC flow capture).",
        "Aggregate total kilobytes and packets per minute window and per destination port.",
        "Compute mean and sample standard deviation across time windows to establish a dynamic anomaly threshold (`mean + 1.5 * std`).",
        "Report flagged burst windows and top-talking source hosts.",
        "Plot a Line Graph (Network Traffic Graph) with spike markers + a Bar Graph of traffic by service port."
      ),
      sourceCode = """import statistics
import sys
from collections import defaultdict
import matplotlib.pyplot as plt

DEFAULT_FLOWS = '''01,10.0.1.12,443,420,380
01,10.0.1.18,53,45,90
02,10.0.1.12,443,490,410
02,10.0.1.25,22,120,160
03,10.0.1.14,443,510,430
04,10.0.1.12,443,460,395
05,10.0.1.99,4444,2450,1980
05,10.0.1.18,53,55,110
06,10.0.1.99,4444,2890,2310
07,10.0.1.12,443,520,440
08,10.0.1.25,22,180,210
09,10.0.1.14,443,480,405
10,10.0.1.12,443,505,425'''

raw = sys.stdin.read().strip() or DEFAULT_FLOWS
minute_kb = defaultdict(float)
port_kb = defaultdict(float)
host_kb = defaultdict(float)
total_packets = 0

for line in raw.splitlines():
    parts = [p.strip() for p in line.split(",")]
    if len(parts) != 5:
        continue
    minute, src_ip, dst_port, kb_str, pkt_str = parts
    try:
        kb = float(kb_str)
        pkts = int(pkt_str)
    except ValueError:
        continue
    minute_kb[minute] += kb
    port_kb[f"Port {dst_port}"] += kb
    host_kb[src_ip] += kb
    total_packets += pkts

mins = sorted(minute_kb.keys())
vals = [minute_kb[m] for m in mins]
mean_kb = statistics.mean(vals)
std_kb = statistics.pstdev(vals) if len(vals) > 1 else 0.0
threshold = round(mean_kb + 1.5 * std_kb, 1)

print(f"Analyzed {len(mins)} time windows | Total Packets={total_packets} | Mean={mean_kb:.1f} KB/min | Threshold={threshold:.1f} KB/min")
print("-" * 76)
anomalies = []
for m, v in zip(mins, vals):
    flag = "SPIKE ALERT" if v > threshold else "NORMAL"
    if v > threshold:
        anomalies.append((m, v))
    print(f"Minute {m} | Volume={v:7.1f} KB | Status={flag}")

top_host, top_host_kb = max(host_kb.items(), key=lambda kv: kv[1])
print(f"\nTop Talker: {top_host} ({top_host_kb:.1f} KB total)")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
ax1.plot(mins, vals, marker="o", color="#2563EB", linewidth=2.2, label="Traffic (KB/min)")
ax1.axhline(threshold, color="#DC2626", linestyle="--", linewidth=1.4, label=f"Spike Threshold ({threshold} KB)")
if anomalies:
    ax1.scatter([a[0] for a in anomalies], [a[1] for a in anomalies], color="#DC2626", s=75, zorder=5, label="Anomaly Burst")
ax1.fill_between(mins, vals, alpha=0.14, color="#2563EB")
ax1.set_xlabel("Minute Bucket")
ax1.set_ylabel("Traffic Volume (KB)")
ax1.set_title("Network Traffic Graph (Time Series)")
ax1.legend(loc="upper right", fontsize=7.5)
ax1.grid(True, linestyle="--", alpha=0.35)

sorted_ports = sorted(port_kb.items(), key=lambda kv: kv[1], reverse=True)
p_labels = [k for k, _ in sorted_ports]
p_vals = [v for _, v in sorted_ports]
p_colors = ["#DC2626" if "4444" in lbl else "#0F766E" for lbl in p_labels]
ax2.bar(p_labels, p_vals, color=p_colors, edgecolor="#0F172A")
for idx, pv in enumerate(p_vals):
    ax2.text(idx, pv + max(p_vals) * 0.02, f"{pv:.0f}", ha="center", fontsize=8, fontweight="bold")
ax2.set_ylabel("Total Volume (KB)")
ax2.set_title("Volume by Destination Port")
ax2.grid(axis="y", linestyle="--", alpha=0.35)
plt.tight_layout()
plt.show()
""",
      sampleStdin = """01,10.0.1.12,443,420,380
02,10.0.1.12,443,490,410
03,10.0.1.14,443,510,430
04,10.0.1.12,443,460,395
05,10.0.1.99,4444,2450,1980
06,10.0.1.99,4444,2890,2310
07,10.0.1.12,443,520,440
08,10.0.1.25,22,180,210
09,10.0.1.14,443,480,405
10,10.0.1.12,443,505,425""",
      sampleInputDescription = "Enter comma-separated flow records: minute,src_ip,dst_port,kilobytes,packets",
      expectedOutput = """Analyzed 10 time windows | Total Packets=7145 | Mean=890.5 KB/min | Threshold=2254.0 KB/min
----------------------------------------------------------------------------
Minute 01 | Volume=  420.0 KB | Status=NORMAL
Minute 02 | Volume=  490.0 KB | Status=NORMAL
Minute 03 | Volume=  510.0 KB | Status=NORMAL
Minute 04 | Volume=  460.0 KB | Status=NORMAL
Minute 05 | Volume= 2450.0 KB | Status=SPIKE ALERT
Minute 06 | Volume= 2890.0 KB | Status=SPIKE ALERT
Minute 07 | Volume=  520.0 KB | Status=NORMAL
Minute 08 | Volume=  180.0 KB | Status=NORMAL
Minute 09 | Volume=  480.0 KB | Status=NORMAL
Minute 10 | Volume=  505.0 KB | Status=NORMAL

Top Talker: 10.0.1.99 (5340.0 KB total)""",
      explanationSteps = listOf(
        "Aggregates flow records across minute windows, destination ports, and source hosts.",
        "Computes baseline mean and standard deviation (`mean + 1.5*std`) to flag burst windows dynamically.",
        "Identifies top-talking source IP (`10.0.1.99`) sending high volume to suspicious port 4444.",
        "Plots a Network Traffic Time-Series Line Graph with red anomaly markers alongside a destination-port Bar Graph."
      ),
      chartTypes = listOf("Line Graph", "Network Traffic Graph", "Bar Graph"),
      graphicalOutputSummary = "Dual figure: Network Traffic Line Graph highlighting anomalous spikes above the statistical threshold, plus Bar Graph ranking traffic volume by port.",
      advantages = listOf(
        "Adaptive statistical threshold adjusts automatically to any traffic dataset.",
        "Combines temporal spike visibility with port-level attribution."
      ),
      realWorldApplications = listOf(
        "NetFlow / IPFIX / Zeek traffic anomaly monitoring in enterprise SOCs.",
        "Detecting unauthorized reverse shells or large data staging transfers."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "What is NetFlow telemetry vs full packet capture (PCAP)?",
          "NetFlow summarizes session metadata (IPs, ports, byte/packet counts, duration) at low storage cost, whereas PCAP stores entire packet payloads for deep forensics."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "How do you investigate a traffic burst targeting an uncommon high port like 4444?",
          "Correlate the source IP with host process telemetry (EDR / `ss -tulpn`), inspect DNS logs prior to the flow, and isolate the host if an unauthorized binary initiated outbound traffic."
        )
      ),
      securityTakeaways = listOf(
        "Baseline both temporal traffic volume and destination port profiles to spot C2 or exfiltration.",
        "Unexpected high-volume egress on non-standard ports warrants immediate process-level inspection."
      )
    ),

    // LAB 10: Phishing Email Detection Simulator (Phishing Detection Graph + Pie Chart)
    CyberPythonLab(
      id = "cs_py_10",
      number = 10,
      title = "Phishing Email Detection Simulator",
      level = CyberLevel.INTERMEDIATE,
      defenseGoal = "Score suspicious email text across weighted social-engineering and technical indicators to classify Phishing vs Legitimate messages safely.",
      aim = "To inspect an email's sender, subject, links, and body cues using weighted heuristic scoring and plot a Phishing Detection Graph & Risk Pie Chart.",
      theory = "Phishing emails exploit urgency ('account suspended within 24h'), sender domain lookalikes (`paypa1-support.com` vs `paypal.com`), raw IP or unencrypted `http://` links, credential-harvesting language, and risky executable/macro attachments (`.xlsm`, `.html`, `.zip`). Weighted scoring transparently explains why an email was quarantined.",
      algorithm = listOf(
        "Read `From|Subject|Body` (or free-form email text) from stdin (fallback to realistic spoofed sample).",
        "Evaluate 6 weighted risk features: Urgent Action Language, Lookalike/Mismatched Sender, Raw IP/HTTP Link, Credential Request, Suspicious Attachment Mention, and Generic Greeting.",
        "Sum active feature weights into a 0-100 Phishing Risk Score and classify verdict (`Safe`, `Suspicious`, `High-Risk Phishing`).",
        "Render a Phishing Detection Graph (horizontal Bar of Feature Risk Contributions) and a Risk Breakdown Pie Chart."
      ),
      sourceCode = """import re
import sys
import matplotlib.pyplot as plt

DEFAULT_EMAIL = '''From: security@micros0ft-verify-alert.com
Subject: URGENT: Your mailbox will be suspended in 2 hours!
Body: Dear User, Verify your password immediately at http://198.51.100.88/login.html or open attachment invoice_update.xlsm to prevent account lock.'''

raw_email = sys.stdin.read().strip() or DEFAULT_EMAIL
low = raw_email.lower()

checks = [
    ("Urgency / Threat Lure", 22, bool(re.search(r"\b(urgent|suspended|immediately|24 hours|2 hours|locked|expire)\b", low))),
    ("Suspicious / Spoofed Sender", 20, bool(re.search(r"(micros0ft|paypa1|verify-alert|support-secure|\.xyz|\.top)", low))),
    ("Raw IP or HTTP Link", 24, bool(re.search(r"http://|https?://\d+\.\d+\.\d+\.\d+", low))),
    ("Credential / OTP Request", 18, bool(re.search(r"\b(verify your password|confirm password|login|reset pin|ssn)\b", low))),
    ("Risky Attachment Cue", 10, bool(re.search(r"\.(xlsm|exe|scr|html|zip|iso)\b", low))),
    ("Generic Greeting", 6, bool(re.search(r"\bdear (user|customer|member)\b", low))),
]

total_score = 0
feat_names, feat_scores = [], []
print("Phishing Email Detection Analysis")
print("-" * 74)
for name, weight, hit in checks:
    val = weight if hit else 0
    total_score += val
    feat_names.append(name)
    feat_scores.append(val)
    state = f"TRIGGERED (+{weight})" if hit else "Clear (+0)"
    print(f"{name:28s} | {state}")

verdict = "HIGH-RISK PHISHING" if total_score >= 60 else ("SUSPICIOUS" if total_score >= 30 else "LIKELY SAFE")
print(f"\nTotal Phishing Risk Score: {total_score}/100 | Verdict: {verdict}")

fig, (ax1, ax2) = plt.subplots(1, 2, figsize=(8.2, 3.9))
colors = ["#DC2626" if s >= 20 else ("#F59E0B" if s > 0 else "#CBD5E1") for s in feat_scores]
bars = ax1.barh(feat_names, feat_scores, color=colors, edgecolor="#0F172A")
for bar, val in zip(bars, feat_scores):
    ax1.text(bar.get_width() + 0.6, bar.get_y() + bar.get_height() / 2,
             f"{val} pts", va="center", fontsize=8, fontweight="bold")
ax1.set_xlim(0, 32)
ax1.set_xlabel("Risk Contribution (pts)")
ax1.set_title("Phishing Detection Graph (Signals)")
ax1.grid(axis="x", linestyle="--", alpha=0.35)

ax2.pie(
    [total_score, max(0, 100 - total_score)],
    labels=[f"Risk Score ({total_score})", f"Safety Margin ({100 - total_score})"],
    colors=["#DC2626" if total_score >= 60 else "#F59E0B", "#059669"],
    autopct="%1.0f%%",
    startangle=90,
    wedgeprops={"edgecolor": "white", "linewidth": 1.5}
)
ax2.set_title(f"Verdict: {verdict}")
plt.tight_layout()
plt.show()
""",
      sampleStdin = """From: security@micros0ft-verify-alert.com
Subject: URGENT: Your mailbox will be suspended in 2 hours!
Body: Dear User, Verify your password immediately at http://198.51.100.88/login.html or open attachment invoice_update.xlsm to prevent account lock.""",
      sampleInputDescription = "Paste an email header/body sample to inspect phishing risk cues and calculate score.",
      expectedOutput = """Phishing Email Detection Analysis
--------------------------------------------------------------------------
Urgency / Threat Lure        | TRIGGERED (+22)
Suspicious / Spoofed Sender  | TRIGGERED (+20)
Raw IP or HTTP Link          | TRIGGERED (+24)
Credential / OTP Request     | TRIGGERED (+18)
Risky Attachment Cue         | TRIGGERED (+10)
Generic Greeting             | TRIGGERED (+6)

Total Phishing Risk Score: 100/100 | Verdict: HIGH-RISK PHISHING""",
      explanationSteps = listOf(
        "Scans email text case-insensitively across 6 orthogonal phishing indicator detectors.",
        "Assigns calibrated weights so multiple indicators compound into a 0-100 risk score.",
        "Outputs transparent per-signal triggers so analysts understand why a message was flagged.",
        "Renders a Phishing Detection Graph (horizontal Bar) and overall Risk vs Safety Margin Pie Chart."
      ),
      chartTypes = listOf("Phishing Detection Graph", "Bar Graph", "Pie Chart"),
      graphicalOutputSummary = "Horizontal Phishing Detection Bar Graph showing points contributed by each indicator alongside a Risk Score Pie Chart.",
      advantages = listOf(
        "Explainable rule weights help users verify false positives vs true phishing.",
        "Zero external link fetching—safe offline inspection."
      ),
      realWorldApplications = listOf(
        "Secure Email Gateways (SEGs) and SOC phishing triage playbooks.",
        "Employee anti-phishing awareness training simulators."
      ),
      vivaQuestions = listOf(
        CyberLabQa(
          "How do SPF, DKIM, and DMARC reduce sender-domain spoofing?",
          "SPF lists authorized sending IPs, DKIM cryptographically signs headers/body, and DMARC aligns both with the visible From domain and defines quarantine/reject policies."
        )
      ),
      interviewQuestions = listOf(
        CyberLabQa(
          "Why is regex/keyword filtering alone insufficient against modern spear phishing?",
          "Attackers compromise legitimate domains or send clean, zero-link pretext emails; modern gateways combine DMARC, domain-age telemetry, link sandboxing, and behavioral baselines."
        )
      ),
      securityTakeaways = listOf(
        "Inspect actual destination domains and protocol safety (`https://` vs raw IP `http://`), not display names.",
        "Verify urgent credential or wire requests out-of-band before clicking."
      )
    )
  )
}
