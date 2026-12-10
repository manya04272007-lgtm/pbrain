package com.example.data.cyber

import com.example.model.CyberPracticeDifficulty
import com.example.model.CyberPracticeDomain

object CyberSecurityPracticeDomainsData {

  val domains: List<CyberPracticeDomain> = listOf(
    CyberPracticeDomain(
      id = "dom_01_network",
      number = 1,
      title = "Network Security",
      difficulty = CyberPracticeDifficulty.EASY,
      introduction = "Network security protects data in transit across local segments and public internet boundaries using segmentation, encrypted transport (TLS 1.3), and least-privilege port exposure.",
      concepts = listOf(
        "OSI & TCP/IP transport layers (TCP vs UDP, SYN-ACK handshake)",
        "Private RFC1918 vs public CIDR addressing and DMZ isolation",
        "Zero-trust internal segmentation and TLS certificate validation"
      ),
      practicalExample = "Validate incoming IP inputs before firewall allowlisting so loopback (`127.0.0.1`) and link-local metadata (`169.254.169.254`) cannot be abused.",
      sampleCodeId = "cs_code_py_ip",
      exerciseQuestion = "Which CIDR subnet represents private internal addresses restricted from public internet routing (RFC1918)?",
      exerciseOptions = listOf("10.0.0.0/8", "8.8.8.0/24", "1.1.1.0/24", "172.0.0.0/8"),
      correctOptionIndex = 0,
      expectedResult = "Verified RFC1918 range 10.0.0.0/8 (alongside 172.16.0.0/12 and 192.168.0.0/16).",
      detailedExplanation = "`10.0.0.0/8` is reserved exclusively for private networks under RFC1918. Blocking RFC1918 targets in outbound server fetchers also prevents SSRF probing."
    ),
    CyberPracticeDomain(
      id = "dom_02_ethical_hacking",
      number = 2,
      title = "Ethical Hacking Fundamentals",
      difficulty = CyberPracticeDifficulty.EASY,
      introduction = "Ethical hacking applies structured reconnaissance, configuration auditing, and authorized defensive testing to discover weaknesses before adversaries exploit them.",
      concepts = listOf(
        "Written authorization scope, Rules of Engagement (RoE), and non-destructive testing",
        "Asset inventory & attack-surface mapping on offline lab snapshots",
        "Responsible disclosure and actionable remediation verification"
      ),
      practicalExample = "Analyze a provided service-banner inventory file to flag legacy unencrypted services like Telnet (23) or FTP (21) safely without touching external hosts.",
      sampleCodeId = "cs_code_py_ports",
      exerciseQuestion = "What is the mandatory first step before running any security audit or penetration test?",
      exerciseOptions = listOf(
        "Scan random public IP ranges immediately",
        "Obtain signed written authorization and explicit scope boundaries",
        "Disable logging on the target host",
        "Publish findings on social media first"
      ),
      correctOptionIndex = 1,
      expectedResult = "Authorization & Rules of Engagement verified before testing.",
      detailedExplanation = "Authorized testing requires explicit written permission defining permitted IP ranges, windows, and safe stop conditions."
    ),
    CyberPracticeDomain(
      id = "dom_03_vuln_assessment",
      number = 3,
      title = "Vulnerability Assessment",
      difficulty = CyberPracticeDifficulty.MEDIUM,
      introduction = "Vulnerability assessment systematically catalogs known CVEs, weak configurations, and insecure software defaults using CVSS severity scoring to prioritize patching.",
      concepts = listOf(
        "CVE identification and CVSS v3 base metrics (Attack Vector, Privileges, Impact)",
        "Dependency lockfile auditing & SBOM (Software Bill of Materials)",
        "Risk-based patch prioritization (Exploitability x Asset Criticality)"
      ),
      practicalExample = "Audit sample software inventory & port snapshots offline to prioritize High/Critical exposures first.",
      sampleCodeId = "cs_code_py_ports",
      exerciseQuestion = "Why does a CVSS 9.8 network-reachable unauthenticated flaw take priority over a local-only CVSS 4.2 bug?",
      exerciseOptions = listOf(
        "Network-reachable unauthenticated flaws require zero prior access and can be automated remotely",
        "Lower CVSS numbers are syntax errors",
        "Local bugs never exist on Linux",
        "Patches only apply to network drivers"
      ),
      correctOptionIndex = 0,
      expectedResult = "Prioritized Critical network-facing RCE (CVSS 9.8) for immediate patching.",
      detailedExplanation = "Internet-exposed vulnerabilities with low complexity and no authentication present immediate exploitation risk and must be mitigated or compensated with WAF/firewall rules first."
    ),
    CyberPracticeDomain(
      id = "dom_04_threat_detection",
      number = 4,
      title = "Threat Detection",
      difficulty = CyberPracticeDifficulty.MEDIUM,
      introduction = "Threat detection correlates telemetry indicators such as anomalous login rates, suspicious outbound payloads, and file tampering to uncover active threats early.",
      concepts = listOf(
        "Indicators of Compromise (IoC) vs Indicators of Attack (IoA)",
        "Rule-based signatures vs statistical anomaly thresholds",
        "False-positive tuning and severity classification"
      ),
      practicalExample = "Classify synthetic threat telemetry records into Low/Medium/High/Critical alert tiers based on packet rate, failed auth bursts, and reputation flags.",
      sampleCodeId = "cs_code_py_threat",
      exerciseQuestion = "Which signal is an Indicator of Attack (behavioral IoA) rather than a static file hash IoC?",
      exerciseOptions = listOf(
        "A known MD5 hash string",
        "A web server process spawning an interactive `/bin/sh` outbound shell",
        "A TLS certificate serial number",
        "An outdated README timestamp"
      ),
      correctOptionIndex = 1,
      expectedResult = "Behavioral IoA detected: unexpected process lineage (`httpd -> /bin/sh`).",
      detailedExplanation = "Behavioral IoAs catch novel or obfuscated threats because they inspect what a process actually does rather than relying only on known static hashes."
    ),
    CyberPracticeDomain(
      id = "dom_05_firewall",
      number = 5,
      title = "Firewall Management",
      difficulty = CyberPracticeDifficulty.EASY,
      introduction = "Host and perimeter firewalls enforce stateful packet filtering with default-deny inbound policies, exposing strictly required application ports.",
      concepts = listOf(
        "Stateful inspection (`ESTABLISHED,RELATED`) vs stateless ACLs",
        "Default-deny inbound + explicit allowlist (`ufw` / `nftables`)",
        "Egress filtering to block unauthorized reverse shells & C2 channels"
      ),
      practicalExample = "Audit simulated host listening ports and network flows to decide which connections should be ALLOWED vs BLOCKED.",
      sampleCodeId = "cs_code_py_traffic",
      exerciseQuestion = "Which host firewall baseline posture minimizes exposure when a new internal service starts accidentally?",
      exerciseOptions = listOf(
        "Default allow incoming, block only telnet",
        "Default deny incoming, explicitly allow only verified ports like 443",
        "Disable the firewall and rely on obscure port numbers",
        "Allow `0.0.0.0/0` to TCP port 5432"
      ),
      correctOptionIndex = 1,
      expectedResult = "Default-deny inbound policy verified (only TCP 443 open publicly).",
      detailedExplanation = "Default-deny (`ufw default deny incoming`) ensures unapproved daemons are never reachable remotely until an explicit firewall rule is reviewed and added."
    ),
    CyberPracticeDomain(
      id = "dom_06_malware",
      number = 6,
      title = "Malware Analysis Fundamentals",
      difficulty = CyberPracticeDifficulty.HARD,
      introduction = "Malware analysis classifies suspicious binaries safely inside isolated sandboxes using cryptographic hashes, Shannon entropy, and behavioral indicators—without executing live samples.",
      concepts = listOf(
        "Static analysis (hashes, strings, section entropy > 7.2 indicating packing)",
        "Dynamic behavioral telemetry in isolated snapshots",
        "Common families: Trojan, Ransomware, Spyware, Adware/PUA"
      ),
      practicalExample = "Run a Python SHA-256 integrity verifier and sample feature classifier on synthetic non-executable feature vectors.",
      sampleCodeId = "cs_code_py_threat",
      exerciseQuestion = "Why does unusually high Shannon entropy (e.g., > 7.4/8.0) in a sample binary warrant deeper review?",
      exerciseOptions = listOf(
        "High entropy suggests encrypted or packed payloads hiding readable strings",
        "High entropy proves the file is an empty text file",
        "Entropy measures CPU clock speed",
        "It means the file uses UTF-8 comments"
      ),
      correctOptionIndex = 0,
      expectedResult = "Flagged packed/encrypted candidate for sandbox triage.",
      detailedExplanation = "Legitimate plain scripts and compiled code have moderate entropy; packers and encrypted droppers approach maximum randomness (~7.5-8.0 bits/byte)."
    ),
    CyberPracticeDomain(
      id = "dom_07_password",
      number = 7,
      title = "Password Security",
      difficulty = CyberPracticeDifficulty.EASY,
      introduction = "Strong credential defense pairs high-entropy passphrases and breached-password screening with salted memory-hard key derivation functions (Argon2id/bcrypt).",
      concepts = listOf(
        "Password length & character-class entropy vs predictable dictionary patterns",
        "Why fast hashes (MD5/SHA-1) fail for password storage",
        "Salted Argon2id / PBKDF2 / bcrypt verification"
      ),
      practicalExample = "Evaluate sample passphrases for length, character diversity, common sequences, and estimated brute-force bits.",
      sampleCodeId = "cs_code_py_password",
      exerciseQuestion = "Which storage approach protects stored passwords best if a database backup is leaked?",
      exerciseOptions = listOf(
        "Plaintext encrypted with a single static Base64 pass",
        "Unsalted SHA-256 digest",
        "Argon2id hash with a unique cryptographically random salt per user",
        "CRC32 checksum"
      ),
      correctOptionIndex = 2,
      expectedResult = "Salted memory-hard KDF (Argon2id) selected.",
      detailedExplanation = "Unique salts neutralize rainbow tables, and Argon2id's tunable memory/time cost slows GPU cracking orders of magnitude compared to raw SHA-256."
    ),
    CyberPracticeDomain(
      id = "dom_08_auth",
      number = 8,
      title = "Authentication and Authorization",
      difficulty = CyberPracticeDifficulty.MEDIUM,
      introduction = "Authentication verifies caller identity (who you are) while authorization enforces least-privilege access rules (what resources you own or may modify).",
      concepts = listOf(
        "Multi-Factor Authentication (WebAuthn/TOTP) & constant-time checks",
        "RBAC/ABAC and preventing Broken Object Level Authorization (IDOR)",
        "Secure short-lived sessions (`HttpOnly`, `Secure`, `SameSite`)"
      ),
      practicalExample = "Detect suspicious login bursts in sample auth datasets and review safe constant-time credential verification in C/Java.",
      sampleCodeId = "cs_code_py_login",
      exerciseQuestion = "A signed-in student changes `/api/grades/102` to `/api/grades/103` and sees another student's grade. What flaw is this?",
      exerciseOptions = listOf(
        "Broken Object Level Authorization (IDOR)",
        "DNS Cache Poisoning",
        "Buffer Underflow",
        "Valid MFA"
      ),
      correctOptionIndex = 0,
      expectedResult = "Identified BOLA/IDOR — fix by scoping query to authenticated `session.userId`.",
      detailedExplanation = "Having a valid login token does NOT prove ownership of every record ID. Every controller must verify resource ownership server-side."
    ),
    CyberPracticeDomain(
      id = "dom_09_crypto",
      number = 9,
      title = "Cryptography",
      difficulty = CyberPracticeDifficulty.MEDIUM,
      introduction = "Applied cryptography guarantees confidentiality (AES-GCM), integrity (SHA-256, HMAC), and authenticity (Ed25519/ECDSA) without inventing custom ciphers.",
      concepts = listOf(
        "Symmetric AEAD (AES-GCM / ChaCha20-Poly1305) & unique nonces",
        "Cryptographic hashing (SHA-256) vs HMAC message authentication",
        "Asymmetric key exchange (ECDHE Forward Secrecy) & digital signatures"
      ),
      practicalExample = "Verify file integrity digests using SHA-256 in Python & Java and inspect tamper mismatches cleanly.",
      sampleCodeId = "cs_code_java_hash",
      exerciseQuestion = "What happens if an AES-GCM key and nonce pair is reused across two different messages?",
      exerciseOptions = listOf(
        "Nothing—nonce reuse improves compression",
        "XOR of ciphertexts leaks plaintext differences and breaks authentication tag forgery protection",
        "The key automatically upgrades to RSA-4096",
        "Decryption becomes 10x faster"
      ),
      correctOptionIndex = 1,
      expectedResult = "Identified catastrophic AES-GCM nonce-reuse vulnerability.",
      detailedExplanation = "AES-GCM relies on CTR stream encryption + GHASH auth; repeating a (key, nonce) leaks keystream XOR and allows tag recovery."
    ),
    CyberPracticeDomain(
      id = "dom_10_monitoring",
      number = 10,
      title = "Security Monitoring",
      difficulty = CyberPracticeDifficulty.MEDIUM,
      introduction = "Continuous security monitoring aggregates host metrics, firewall drops, and application telemetry into actionable SIEM dashboards and alert thresholds.",
      concepts = listOf(
        "Telemetry pipelines: Metrics, Audit Logs, and Network Flow Summaries",
        "Baseline behavior profiling to spot sudden ingress/egress spikes",
        "Alert fatigue reduction via correlation rules"
      ),
      practicalExample = "Analyze synthetic network traffic records to compute inbound/outbound totals, burst windows, and top talkers.",
      sampleCodeId = "cs_code_py_traffic",
      exerciseQuestion = "Why do SOC teams correlate firewall blocks alongside authentication failures rather than alerting on single events?",
      exerciseOptions = listOf(
        "Single failed logins happen to normal users; correlated multi-signal spikes identify true brute-force scans with minimal noise",
        "Correlation deletes older logs automatically",
        "SIEM tools cannot read single lines",
        "Firewalls do not log IP addresses"
      ),
      correctOptionIndex = 0,
      expectedResult = "Correlated detection rule reduces false positives while surfacing multi-stage probes.",
      detailedExplanation = "Multi-signal correlation links recon, failed logins, and blocked egress into high-confidence alerts."
    ),
    CyberPracticeDomain(
      id = "dom_11_log_analysis",
      number = 11,
      title = "Log Analysis",
      difficulty = CyberPracticeDifficulty.EASY,
      introduction = "Structured log analysis parses authentication logs, web access logs, and kernel audit trails to reconstruct timelines and count error/attack patterns.",
      concepts = listOf(
        "Syslog/auth.log & HTTP access log formats (status codes, timestamps, source IPs)",
        "Frequency counting & sliding time-window aggregation",
        "Preserving read-only append-only logs"
      ),
      practicalExample = "Parse multi-line sample logs in Python and Bash (`awk`/`grep`) to surface HTTP 4xx/5xx bursts and repeat failed-login IPs.",
      sampleCodeId = "cs_code_py_logs",
      exerciseQuestion = "Which Bash pipeline extracts and counts unique offending IPs from sample failed-login lines?",
      exerciseOptions = listOf(
        "`grep 'FAILED' sample.log | awk '{print \$NF}' | sort | uniq -c | sort -nr`",
        "`rm -rf sample.log`",
        "`chmod 777 sample.log`",
        "`echo hello`"
      ),
      correctOptionIndex = 0,
      expectedResult = "Sorted descending count of unique IPs tied to `FAILED` events.",
      detailedExplanation = "Filtering with `grep`, isolating the IP column via `awk`, then running `sort | uniq -c | sort -nr` quickly ranks top noisy sources."
    ),
    CyberPracticeDomain(
      id = "dom_12_incident_response",
      number = 12,
      title = "Incident Detection and Response",
      difficulty = CyberPracticeDifficulty.HARD,
      introduction = "Structured Incident Response (NIST PICERL: Preparation, Identification, Containment, Eradication, Recovery, Lessons Learned) limits blast radius while preserving forensic truth.",
      concepts = listOf(
        "Containment first (network isolation, token revocation) without wiping evidence",
        "Root-cause eradication (patch flaw, rotate secrets, rebuild clean images)",
        "Blameless postmortems and updated detection rules"
      ),
      practicalExample = "Walk through triaging a simulated credential exposure & malicious outbound probe scenario step-by-step.",
      sampleCodeId = "cs_code_bash_sysinfo",
      exerciseQuestion = "During Containment of a compromised cloud container, why should you snapshot/isolate instead of immediately running `rm` or rebooting?",
      exerciseOptions = listOf(
        "Volatile memory, open sockets, and tmp artifacts vanish on wipe/reboot, erasing root-cause evidence",
        "Rebooting installs security patches automatically",
        "Containers cannot be isolated via network policies",
        "Snapshots delete attacker malware automatically"
      ),
      correctOptionIndex = 0,
      expectedResult = "Forensic state preserved prior to eradication/rebuild.",
      detailedExplanation = "Quarantining network egress and capturing volatile evidence ensures defenders understand how the intruder entered so the patched host isn't immediately re-compromised."
    ),
    CyberPracticeDomain(
      id = "dom_13_web_appsec",
      number = 13,
      title = "Web Application Security",
      difficulty = CyberPracticeDifficulty.MEDIUM,
      introduction = "Web AppSec hardens HTTP APIs and browser apps against OWASP Top 10 flaws including SQL Injection, XSS, CSRF, SSRF, and unsafe input parsing.",
      concepts = listOf(
        "Strict allowlist input validation & bounds checking (Python, C, Java)",
        "Parameterized SQL queries + context-aware HTML escaping + CSP",
        "Anti-CSRF `SameSite` cookies & SSRF metadata blocking"
      ),
      practicalExample = "Run C and Java secure string/input validators rejecting control characters, null bytes, and oversized payloads.",
      sampleCodeId = "cs_code_java_input",
      exerciseQuestion = "Which validation strategy is safest when accepting a username or identifier in an API?",
      exerciseOptions = listOf(
        "Strict allowlist pattern (`^[a-zA-Z0-9_-]{3,24}$`) plus length cap",
        "Blocking only `<script>` tags with `.replace(\"<script>\", \"\")`",
        "Skipping validation because client JS already checked it",
        "Passing raw input straight to `eval()`"
      ),
      correctOptionIndex = 0,
      expectedResult = "Strict allowlist + bounded length validation applied server-side.",
      detailedExplanation = "Blocklists are trivially bypassed via case changes or alternate encodings; allowlists define the exact safe character grammar."
    ),
    CyberPracticeDomain(
      id = "dom_14_linux_security",
      number = 14,
      title = "Linux Security",
      difficulty = CyberPracticeDifficulty.MEDIUM,
      introduction = "Linux hardening enforces least-privilege permissions (`0600`/`0750`), SSH key authentication, `sudo` scoping, kernel `sysctl` protections, and MAC profiles (AppArmor/SELinux).",
      concepts = listOf(
        "File permission auditing (world-writable files, SUID checks, `~/.ssh` 0600/0700)",
        "SSH hardening (`PermitRootLogin no`, `PasswordAuthentication no`)",
        "Kernel controls (`tcp_syncookies`, `unprivileged_bpf_disabled`, AppArmor)"
      ),
      practicalExample = "Execute the Bash File Permission Auditing script on sample file metadata to flag risky `777` or exposed private keys.",
      sampleCodeId = "cs_code_bash_perms",
      exerciseQuestion = "Why are `0777` permissions on an executable script or config file considered a critical local security risk?",
      exerciseOptions = listOf(
        "Any local user or compromised low-privilege service account can overwrite the script and inject arbitrary code",
        "777 disables file timestamps",
        "777 encrypts the file with root's password",
        "Linux refuses to store files with mode 777"
      ),
      correctOptionIndex = 0,
      expectedResult = "Flagged `0777` permission as world-writable tamper risk; remediate to `0750`/`0600`.",
      detailedExplanation = "World-writable scripts executed by cron or higher-privileged users enable instant local privilege escalation."
    ),
    CyberPracticeDomain(
      id = "dom_15_forensics",
      number = 15,
      title = "Digital Forensics Fundamentals",
      difficulty = CyberPracticeDifficulty.HARD,
      introduction = "Digital forensics establishes verifiable chain-of-custody, mounts evidence read-only, computes cryptographic hashes (`SHA-256`), and correlates MACB timestamps to reconstruct events.",
      concepts = listOf(
        "Cryptographic hashing (SHA-256) to prove bit-for-bit evidence integrity",
        "Order of volatility (RAM -> network sockets -> running processes -> disk logs)",
        "Timeline reconstruction & read-only analysis copies"
      ),
      practicalExample = "Compute and verify SHA-256 baseline manifests in Python and C to detect single-byte file tampering immediately.",
      sampleCodeId = "cs_code_py_integrity",
      exerciseQuestion = "Why does a forensic examiner compute and sign a SHA-256 hash immediately upon acquiring a disk image?",
      exerciseOptions = listOf(
        "To compress the disk image by 50%",
        "To mathematically prove throughout investigation or legal review that the evidence was never altered",
        "To unlock encrypted drives",
        "To delete temporary browser files"
      ),
      correctOptionIndex = 1,
      expectedResult = "SHA-256 chain-of-custody verification matches baseline hash.",
      detailedExplanation = "Even a 1-bit modification completely changes the SHA-256 digest (avalanche effect), guaranteeing tamper detection."
    )
  )
}
