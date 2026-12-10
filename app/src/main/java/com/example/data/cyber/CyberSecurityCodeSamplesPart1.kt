package com.example.data.cyber

import com.example.model.CompilerLanguage
import com.example.model.CyberCodeSample
import com.example.model.CyberPracticeDifficulty

object CyberSecurityCodeSamplesPart1 {

  val pythonSamples: List<CyberCodeSample> = listOf(
    CyberCodeSample(
      id = "cs_code_py_password",
      title = "1. Password Strength Checker",
      domainCategory = "Password Security",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Compute bit entropy from character-pool diversity and classify passwords safely against common weak lists.",
      problemDescription = "Read candidate passwords from stdin, compute alphabet pool size and Shannon entropy (`L * log2(pool)`), reject weak dictionary terms, and print a classification verdict.",
      starterSkeleton = """import math
import sys

passwords = [p.strip() for p in sys.stdin.read().splitlines() if p.strip()]
# TODO: Calculate character pool size, entropy bits, and print Weak / Moderate / Strong
for pw in passwords:
    print(f"{pw}: TODO")
""",
      sourceCode = """import math
import sys

raw = sys.stdin.read().strip()
passwords = [p.strip() for p in raw.splitlines() if p.strip()] if raw else [
    "123456", "Winter2025", "Cedar-Orbit-94-Signal!"
]
common = {"123456", "password", "qwerty", "admin123", "letmein"}

for pw in passwords:
    pool = 0
    if any(c.islower() for c in pw): pool += 26
    if any(c.isupper() for c in pw): pool += 26
    if any(c.isdigit() for c in pw): pool += 10
    if any(not c.isalnum() for c in pw): pool += 32
    entropy = round(len(pw) * math.log2(max(pool, 1)), 1)
    if pw.lower() in common or entropy < 40:
        verdict = "Weak"
    elif entropy < 65:
        verdict = "Moderate"
    else:
        verdict = "Strong"
    print(f"Length={len(pw):2d} | Pool={pool:2d} | Entropy={entropy:5.1f} bits | Verdict={verdict}")
""",
      sampleInput = "123456\nWinter2025\nCedar-Orbit-94-Signal!",
      expectedOutput = """Length= 6 | Pool=10 | Entropy= 19.9 bits | Verdict=Weak
Length=10 | Pool=62 | Entropy= 59.5 bits | Verdict=Moderate
Length=22 | Pool=94 | Entropy=144.2 bits | Verdict=Strong""",
      explanation = "Entropy grows logarithmically with alphabet size and linearly with length (`L * log2(N)`). Combining a breached-password denylist with 12+ character length creates strong resistance against guessing."
    ),
    CyberCodeSample(
      id = "cs_code_py_ip",
      title = "2. IP Address Validator",
      domainCategory = "Network Security",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Use Python's `ipaddress` module to validate IPv4/IPv6 syntax and block internal SSRF targets cleanly.",
      problemDescription = "Validate IPv4/IPv6 strings from stdin and block private, loopback, or cloud metadata addresses (`127.0.0.1`, `169.254.169.254`, `10.x.x.x`) before outbound requests.",
      starterSkeleton = """import ipaddress
import sys

candidates = [x.strip() for x in sys.stdin.read().splitlines() if x.strip()]
# TODO: Parse with ipaddress.ip_address() and label ALLOWED, BLOCKED, or INVALID
for ip_str in candidates:
    print(ip_str)
""",
      sourceCode = """import ipaddress
import sys

raw = sys.stdin.read().strip()
candidates = [x.strip() for x in raw.splitlines() if x.strip()] if raw else [
    "203.0.113.42", "127.0.0.1", "169.254.169.254", "10.20.1.5", "999.10.2.1"
]

allowed_count = 0
for ip_str in candidates:
    try:
        ip = ipaddress.ip_address(ip_str)
        if ip.is_private or ip.is_loopback or ip.is_link_local or ip.is_multicast or ip.is_reserved:
            print(f"BLOCKED  | {ip_str:20s} | Non-public/restricted IPv{ip.version}")
        else:
            allowed_count += 1
            print(f"ALLOWED  | {ip_str:20s} | Global routable IPv{ip.version}")
    except ValueError:
        print(f"INVALID  | {ip_str:20s} | Malformed IP syntax")

print(f"Summary: {allowed_count}/{len(candidates)} addresses passed outbound allowlist")
""",
      sampleInput = "203.0.113.42\n127.0.0.1\n169.254.169.254\n10.20.1.5\n999.10.2.1",
      expectedOutput = """ALLOWED  | 203.0.113.42         | Global routable IPv4
BLOCKED  | 127.0.0.1            | Non-public/restricted IPv4
BLOCKED  | 169.254.169.254      | Non-public/restricted IPv4
BLOCKED  | 10.20.1.5            | Non-public/restricted IPv4
INVALID  | 999.10.2.1           | Malformed IP syntax
Summary: 1/5 addresses passed outbound allowlist""",
      explanation = "Using `ipaddress.ip_address()` avoids brittle regex bugs and reliably catches loopback, RFC1918 private, and link-local cloud metadata IP ranges to mitigate SSRF."
    ),
    CyberCodeSample(
      id = "cs_code_py_integrity",
      title = "3. File Integrity Checker",
      domainCategory = "Digital Forensics",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Generate a SHA-256 baseline manifest and verify sample configuration entries for unauthorized modification.",
      problemDescription = "Read `<filename>|<content>` pairs from stdin, compute baseline SHA-256 hashes, simulate checking current content, and flag `MATCH` vs `TAMPERED`.",
      starterSkeleton = """import hashlib
import sys

lines = [line for line in sys.stdin.read().splitlines() if "|" in line]
# TODO: Compute SHA-256 baseline digests and detect tampered entries
print(f"Loaded {len(lines)} records")
""",
      sourceCode = """import hashlib
import sys

raw = sys.stdin.read().strip()
lines = [line for line in raw.splitlines() if "|" in line] if raw else [
    "sshd_config|PermitRootLogin no",
    "ufw.rules|default deny incoming"
]

baseline = {}
for row in lines:
    name, content = row.split("|", 1)
    digest = hashlib.sha256(content.encode("utf-8")).hexdigest()
    baseline[name.strip()] = digest
    print(f"BASELINE | {name.strip():14s} | sha256={digest[:16]}...")

for name, orig_hash in baseline.items():
    simulated_content = "PermitRootLogin yes" if "sshd" in name else lines[-1].split("|", 1)[1]
    current_hash = hashlib.sha256(simulated_content.encode("utf-8")).hexdigest()
    status = "MATCH" if current_hash == orig_hash else "TAMPERED"
    print(f"AUDIT    | {name:14s} | status={status}")
""",
      sampleInput = "sshd_config|PermitRootLogin no\nufw.rules|default deny incoming",
      expectedOutput = """BASELINE | sshd_config    | sha256=...
BASELINE | ufw.rules      | sha256=...
AUDIT    | sshd_config    | status=TAMPERED
AUDIT    | ufw.rules      | status=MATCH""",
      explanation = "Cryptographic SHA-256 exhibits an avalanche effect: changing `no` to `yes` alters roughly half the output bits, enabling reliable File Integrity Monitoring (FIM)."
    ),
    CyberCodeSample(
      id = "cs_code_py_hash_gen",
      title = "4. Hash Generator",
      domainCategory = "Cryptography",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Produce deterministic SHA-256, SHA-512, and HMAC-SHA256 digests using Python `hashlib` and `hmac`.",
      problemDescription = "Generate SHA-256, SHA-512, and salted HMAC-SHA256 digests for input text and verify signature integrity with `hmac.compare_digest()`.",
      starterSkeleton = """import hashlib
import hmac
import sys

text = sys.stdin.read().strip() or "PBrain-Integrity-Check"
# TODO: Compute SHA-256, SHA-512, and HMAC-SHA256 digests
print("Input:", text)
""",
      sourceCode = """import hashlib
import hmac
import sys

text = sys.stdin.read().strip() or "PBrain-Integrity-Check"
data = text.encode("utf-8")
key = b"pbrain-demo-signing-key"

sha256_hex = hashlib.sha256(data).hexdigest()
sha512_hex = hashlib.sha512(data).hexdigest()
mac_hex = hmac.new(key, data, hashlib.sha256).hexdigest()
verified = hmac.compare_digest(mac_hex, hmac.new(key, data, hashlib.sha256).hexdigest())

print(f"Input   : {text}")
print(f"SHA-256 : {sha256_hex}")
print(f"SHA-512 : {sha512_hex[:48]}...")
print(f"HMAC-256: {mac_hex}")
print(f"Verified: {verified}")
""",
      sampleInput = "PBrain-Integrity-Check",
      expectedOutput = """Input   : PBrain-Integrity-Check
SHA-256 : ...
SHA-512 : ...
HMAC-256: ...
Verified: True""",
      explanation = "Hashes verify integrity, while HMAC binds both the message and a shared secret key so unauthenticated callers cannot forge valid digests. Always verify HMACs using constant-time `hmac.compare_digest()`."
    ),
    CyberCodeSample(
      id = "cs_code_py_logs",
      title = "5. Log File Analyzer",
      domainCategory = "Security Monitoring",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Parse multi-line access/syslog entries using `Counter` to group HTTP 401/403/500 errors by source IP.",
      problemDescription = "Process log records formatted as `<LEVEL> <IP> <METHOD> <PATH> <STATUS>`, summarize severity totals, and rank top alert-generating IPs.",
      starterSkeleton = """from collections import Counter
import sys

logs = [l for l in sys.stdin.read().splitlines() if l.strip()]
# TODO: Tally severity counts and risky HTTP 401/403/500 IPs
print("Lines:", len(logs))
""",
      sourceCode = """from collections import Counter
import sys

raw = sys.stdin.read().strip()
logs = raw.splitlines() if raw else [
    "INFO 203.0.113.5 GET /health 200",
    "WARN 198.51.100.77 POST /login 401",
    "ERROR 198.51.100.77 POST /login 401",
    "ERROR 198.51.100.77 POST /admin 403"
]

sev_counts = Counter()
ip_alerts = Counter()
for line in logs:
    parts = line.split()
    if len(parts) < 5:
        continue
    sev, ip, _, _, status = parts[0], parts[1], parts[2], parts[3], parts[4]
    sev_counts[sev] += 1
    if status in {"401", "403", "500"} or sev in {"WARN", "ERROR"}:
        ip_alerts[ip] += 1

print("Severity Counts:", dict(sev_counts))
for ip, hits in ip_alerts.most_common():
    print(f"Alert Source: {ip} -> {hits} risky events")
""",
      sampleInput = "INFO 203.0.113.5 GET /health 200\nWARN 198.51.100.77 POST /login 401\nERROR 198.51.100.77 POST /login 401\nERROR 198.51.100.77 POST /admin 403",
      expectedOutput = """Severity Counts: {'INFO': 1, 'WARN': 1, 'ERROR': 2}
Alert Source: 198.51.100.77 -> 3 risky events""",
      explanation = "Automated log aggregation converts noisy raw lines into actionable counts of failed authentication (401) and forbidden access probing (403) per client IP."
    ),
    CyberCodeSample(
      id = "cs_code_py_login",
      title = "6. Failed Login Detection",
      domainCategory = "Authentication and Authorization",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Detect credential stuffing bursts (`>= 3` failures) and multi-IP account access anomalies from sample login logs.",
      problemDescription = "Read `<username>,<ip>,<SUCCESS|FAIL>` rows from stdin and report any `(user, ip)` brute-force bursts or accounts accessed from multiple distinct IPs.",
      starterSkeleton = """from collections import defaultdict
import sys

events = [l.split(",") for l in sys.stdin.read().splitlines() if "," in l]
# TODO: Group failed attempts by (user, ip) and distinct IPs per user
print("Events:", len(events))
""",
      sourceCode = """from collections import defaultdict
import sys

raw = sys.stdin.read().strip()
events = [line.split(",") for line in raw.splitlines() if "," in line] if raw else [
    ["alice", "198.51.100.10", "FAIL"],
    ["alice", "198.51.100.10", "FAIL"],
    ["alice", "198.51.100.10", "FAIL"],
    ["alice", "203.0.113.9", "SUCCESS"]
]

fails_by_pair = defaultdict(int)
ips_per_user = defaultdict(set)
for user, ip, status in events:
    u, i, s = user.strip(), ip.strip(), status.strip().upper()
    ips_per_user[u].add(i)
    if s == "FAIL":
        fails_by_pair[(u, i)] += 1

for (u, i), cnt in fails_by_pair.items():
    if cnt >= 3:
        print(f"BRUTE_FORCE_ALERT | user={u} ip={i} failures={cnt}")
for u, ips in ips_per_user.items():
    if len(ips) > 1:
        print(f"MULTI_IP_REVIEW   | user={u} distinct_ips={sorted(ips)}")
""",
      sampleInput = "alice,198.51.100.10,FAIL\nalice,198.51.100.10,FAIL\nalice,198.51.100.10,FAIL\nalice,203.0.113.9,SUCCESS",
      expectedOutput = """BRUTE_FORCE_ALERT | user=alice ip=198.51.100.10 failures=3
MULTI_IP_REVIEW   | user=alice distinct_ips=['198.51.100.10', '203.0.113.9']""",
      explanation = "Correlating failed login frequency per `(user, ip)` alongside distinct IP transitions highlights both brute-force attempts and potential account takeover."
    ),
    CyberCodeSample(
      id = "cs_code_py_traffic",
      title = "7. Network Traffic Data Analyzer",
      domainCategory = "Network Security",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Calculate ingress/egress network bandwidth totals and flag abnormal outbound egress ratios.",
      problemDescription = "Read `<window>,<incoming_mb>,<outgoing_mb>` CSV rows, calculate totals, and raise `ANOMALY (High Egress)` whenever outgoing MB exceeds 1.5x incoming MB.",
      starterSkeleton = """import sys

rows = [r.split(",") for r in sys.stdin.read().splitlines() if "," in r]
# TODO: Sum incoming & outgoing MB and detect high egress anomalies
print("Rows:", len(rows))
""",
      sourceCode = """import sys

raw = sys.stdin.read().strip()
rows = [r.split(",") for r in raw.splitlines() if "," in r] if raw else [
    ["08h", "230", "170"],
    ["12h", "320", "240"],
    ["16h", "180", "510"]
]

total_in = 0.0
total_out = 0.0
for slot, inc_s, out_s in rows:
    inc, out = float(inc_s.strip()), float(out_s.strip())
    total_in += inc
    total_out += out
    flag = "ANOMALY (High Egress)" if out > inc * 1.5 else "NORMAL"
    print(f"{slot.strip():4s} | In={inc:6.1f} MB | Out={out:6.1f} MB | Status={flag}")

print(f"Total Traffic: In={total_in:.1f} MB | Out={total_out:.1f} MB | Combined={total_in + total_out:.1f} MB")
""",
      sampleInput = "08h,230,170\n12h,320,240\n16h,180,510",
      expectedOutput = """08h  | In= 230.0 MB | Out= 170.0 MB | Status=NORMAL
12h  | In= 320.0 MB | Out= 240.0 MB | Status=NORMAL
16h  | In= 180.0 MB | Out= 510.0 MB | Status=ANOMALY (High Egress)
Total Traffic: In=730.0 MB | Out=920.0 MB | Combined=1650.0 MB""",
      explanation = "Monitoring egress-to-ingress ratios surfaces unexpected bulk data transfers, misconfigured backups, or potential data exfiltration channels."
    ),
    CyberCodeSample(
      id = "cs_code_py_suspicious",
      title = "8. Suspicious Activity Detection",
      domainCategory = "Threat Detection",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Correlate rule-based heuristics across sample user/session telemetry to flag suspicious behavioral patterns.",
      problemDescription = "Evaluate `<actor>,<off_hours_0or1>,<new_device_0or1>,<privileged_action_0or1>,<failed_mfa>` records and trigger alerts for combined risk indicators.",
      starterSkeleton = """import sys

rows = [r.split(",") for r in sys.stdin.read().splitlines() if "," in r]
# TODO: Score behavioral indicators and print CLEAR, REVIEW, or ESCALATE
print("Records:", len(rows))
""",
      sourceCode = """import sys

raw = sys.stdin.read().strip()
rows = [r.split(",") for r in raw.splitlines() if "," in r] if raw else [
    ["dev_alice", "0", "0", "0", "0"],
    ["svc_deploy", "1", "1", "1", "0"],
    ["admin_ops", "1", "1", "1", "3"]
]

for actor, off_hr, new_dev, priv, mfa_fail in rows:
    signals = []
    if int(off_hr.strip()): signals.append("OffHours")
    if int(new_dev.strip()): signals.append("NewDevice")
    if int(priv.strip()): signals.append("PrivilegedAction")
    mfa = int(mfa_fail.strip())
    if mfa > 0: signals.append(f"MFA_Fail x{mfa}")
    score = len(signals) * 20 + min(mfa * 10, 30)
    action = "ESCALATE_SOC" if score >= 60 else "REVIEW" if score >= 35 else "NORMAL"
    print(f"{actor.strip():12s} | Score={score:3d} | Action={action:12s} | Signals={signals}")
""",
      sampleInput = "dev_alice,0,0,0,0\nsvc_deploy,1,1,1,0\nadmin_ops,1,1,1,3",
      expectedOutput = """dev_alice    | Score=  0 | Action=NORMAL       | Signals=[]
svc_deploy   | Score= 60 | Action=ESCALATE_SOC | Signals=['OffHours', 'NewDevice', 'PrivilegedAction']
admin_ops    | Score=110 | Action=ESCALATE_SOC | Signals=['OffHours', 'NewDevice', 'PrivilegedAction', 'MFA_Fail x3']""",
      explanation = "Combining weak individual signals (off-hours + unseen device + privilege change + MFA failures) reduces alert fatigue while catching genuine account compromises."
    ),
    CyberCodeSample(
      id = "cs_code_py_crypto",
      title = "9. Basic Encryption & Decryption Demo",
      domainCategory = "Cryptography",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Demonstrate symmetric key-stream encryption, Base64 transport encoding, and exact decryption round-trip cleanly.",
      problemDescription = "Encrypt a plaintext input with a repeating keystream (for educational demonstration of XOR confidentiality + Base64 encoding), then decrypt it back to verify lossless recovery.",
      starterSkeleton = """import base64
import sys

plaintext = sys.stdin.read().strip() or "ZeroTrust-Secret-Msg"
key = "PBRAIN_KEY"
# TODO: Implement xor_bytes(), Base64 encode ciphertext, and decrypt back
print("Plaintext:", plaintext)
""",
      sourceCode = """import base64
import sys

def xor_cipher(data: bytes, key: bytes) -> bytes:
    return bytes(b ^ key[i % len(key)] for i, b in enumerate(data))

plaintext = sys.stdin.read().strip() or "ZeroTrust-Secret-Msg"
key = b"PBRAIN_LAB_KEY_2025"

cipher_bytes = xor_cipher(plaintext.encode("utf-8"), key)
encoded_b64 = base64.b64encode(cipher_bytes).decode("ascii")
recovered = xor_cipher(base64.b64decode(encoded_b64), key).decode("utf-8")

print("Plaintext :", plaintext)
print("Cipher B64:", encoded_b64)
print("Decrypted :", recovered)
print("Roundtrip :", "PASS" if recovered == plaintext else "FAIL")
""",
      sampleInput = "ZeroTrust-Secret-Msg",
      expectedOutput = """Plaintext : ZeroTrust-Secret-Msg
Cipher B64: CxcBAQ4k...
Decrypted : ZeroTrust-Secret-Msg
Roundtrip : PASS""",
      explanation = "This educational stream cipher shows symmetric key symmetry (the same secret encrypts and decrypts). In production software, always use standard authenticated encryption like AES-GCM or ChaCha20-Poly1305."
    ),
    CyberCodeSample(
      id = "cs_code_py_risk",
      title = "10. Security Risk Classification",
      domainCategory = "Vulnerability Assessment",
      language = CompilerLanguage.PYTHON,
      difficulty = CyberPracticeDifficulty.HARD,
      learningObjective = "Classify synthetic asset/malware telemetry vectors `(entropy, failed_auths, suspicious_apis)` into Low, Medium, High, and Critical risk tiers.",
      problemDescription = "Read `<asset>,<entropy>,<failed_auths>,<suspicious_apis>` CSV rows, compute weighted risk scores out of 100, and classify each asset's risk tier.",
      starterSkeleton = """import sys

samples = [line.split(",") for line in sys.stdin.read().splitlines() if "," in line]
# TODO: Compute risk score and print LOW / MEDIUM / HIGH / CRITICAL
print("Samples:", len(samples))
""",
      sourceCode = """import sys

raw = sys.stdin.read().strip()
samples = [line.split(",") for line in raw.splitlines() if "," in line] if raw else [
    ["report.pdf", "4.8", "0", "0"],
    ["login_probe", "5.2", "18", "1"],
    ["packed_dropper", "7.8", "2", "4"]
]

for name, ent_s, fail_s, api_s in samples:
    ent = float(ent_s.strip())
    fails = int(fail_s.strip())
    apis = int(api_s.strip())
    score = (35 if ent >= 7.2 else 10) + min(fails * 2, 35) + min(apis * 10, 30)
    tier = "CRITICAL" if score >= 75 else "HIGH" if score >= 50 else "MEDIUM" if score >= 25 else "LOW"
    print(f"{name.strip():16s} | RiskScore={score:3d}/100 | Tier={tier}")
""",
      sampleInput = "report.pdf,4.8,0,0\nlogin_probe,5.2,18,1\npacked_dropper,7.8,2,4",
      expectedOutput = """report.pdf       | RiskScore= 10/100 | Tier=LOW
login_probe      | RiskScore= 55/100 | Tier=HIGH
packed_dropper   | RiskScore= 79/100 | Tier=CRITICAL""",
      explanation = "Combining static indicators (high Shannon entropy >= 7.2) with behavioral signals (failed auths and risky API usage) produces transparent risk triage scores."
    )
  )
}
