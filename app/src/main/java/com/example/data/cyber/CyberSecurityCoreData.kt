package com.example.data.cyber

import com.example.model.CyberCareerRole
import com.example.model.CyberConceptModule
import com.example.model.CyberInformationZone
import com.example.model.CyberLevel
import com.example.model.CyberOverviewPillar
import com.example.model.CyberRoadmapStage
import com.example.model.CyberSecurityToolGuide

object CyberSecurityCoreData {

  val informationZone = CyberInformationZone(
    headline = "Defensive Cyber Security Engineering",
    introduction = "Cyber security focuses on protecting software systems, networks, identities, and data from unauthorized access, tampering, or disruption. This curriculum progresses from foundational security principles to Linux hardening, network defense, applied cryptography, and defensive Python automation.",
    safetyCharter = "Educational & Defensive Scope: All commands, scripts, and labs in PBrain focus strictly on authorized system auditing, secure coding, defense-in-depth, and safe local simulations.",
    pillars = listOf(
      CyberOverviewPillar(
        title = "Confidentiality",
        subtitle = "Keep sensitive data private",
        description = "Prevent unauthorized disclosure using strong encryption (TLS 1.3, AES-GCM), least-privilege IAM, and strict access boundaries."
      ),
      CyberOverviewPillar(
        title = "Integrity",
        subtitle = "Detect & prevent tampering",
        description = "Ensure files, configurations, and network messages cannot be altered silently via SHA-256 checksums, HMACs, and digital signatures."
      ),
      CyberOverviewPillar(
        title = "Availability",
        subtitle = "Keep services resilient",
        description = "Maintain uptime against outages and abuse through rate limiting, redundancy, backups, health checks, and firewall rules."
      ),
      CyberOverviewPillar(
        title = "AAA & Non-Repudiation",
        subtitle = "Verify every action cleanly",
        description = "Authenticate users (MFA), Authorize least-privilege permissions, and record immutable Audit logs for forensic accountability."
      )
    ),
    roadmapStages = listOf(
      CyberRoadmapStage(
        stageNumber = 1,
        level = CyberLevel.BEGINNER,
        title = "Stage 1: Foundations & Hygiene",
        focusTopics = listOf("CIA Triad & Threat Modeling", "Ports & TCP/IP Basics", "Linux Permissions", "Cryptographic Hashing & Passwords"),
        outcome = "Understand how systems authenticate, encrypt data, and avoid common misconfigurations."
      ),
      CyberRoadmapStage(
        stageNumber = 2,
        level = CyberLevel.INTERMEDIATE,
        title = "Stage 2: Hardening & Monitoring",
        focusTopics = listOf("SSH & UFW Firewall Hardening", "TLS Certificates & PKI", "Log Auditing with Python", "OWASP Input & Auth Defenses"),
        outcome = "Configure secure Linux servers, validate network traffic, and write defensive Python verification tools."
      ),
      CyberRoadmapStage(
        stageNumber = 3,
        level = CyberLevel.ADVANCED,
        title = "Stage 3: Architecture & Incident Readiness",
        focusTopics = listOf("Zero Trust Segmentation", "AppArmor/MAC & Sysctl", "PICERL Incident Response", "Supply Chain & Dependency Auditing"),
        outcome = "Design resilient multi-layer architectures and respond systematically to security events."
      )
    ),
    careerRoles = listOf(
      CyberCareerRole("SOC / Security Analyst", "Monitoring & Triage", "SIEM log analysis, TCP/IP packet inspection, incident containment"),
      CyberCareerRole("Application Security Engineer", "Secure SDLC & Code Review", "OWASP Top 10 remediation, auth flows, dependency scanning"),
      CyberCareerRole("Cloud & Linux Hardening Engineer", "Infrastructure Defense", "IAM least privilege, TLS/PKI, firewall rules, container isolation"),
      CyberCareerRole("Cryptography & Identity Engineer", "Data Protection", "Key rotation, OAuth2/OIDC, Argon2id, envelope encryption")
    ),
    defensiveRules = listOf(
      "Always verify written authorization before scanning or auditing any network or host.",
      "Prefer parameterized queries, safe parsers, and allowlists over ad-hoc blacklists.",
      "Store secrets in environment vaults or hardware keystores—never inside source repositories.",
      "Test backups regularly; an untested backup does not guarantee availability."
    ),
    topics = CyberSecurityInfoTopicsData.topics
  )

  val concepts: List<CyberConceptModule> = listOf(
    CyberConceptModule(
      id = "cs_con_01",
      number = 1,
      title = "CIA Triad & Security Trade-Offs",
      level = CyberLevel.BEGINNER,
      domainTag = "Foundations",
      definition = "Confidentiality, Integrity, and Availability form the core model for evaluating every security control and architectural risk.",
      explanation = "Every defense maps to one or more CIA goals. Encrypting a database protects Confidentiality, cryptographic checksums protect Integrity, and automated failover protects Availability. Real engineering balances these three with usability and latency.",
      keyPrinciples = listOf(
        "Confidentiality: Encryption at rest (AES-256) and in transit (TLS 1.3).",
        "Integrity: SHA-256 digests, signed releases, and database constraints.",
        "Availability: Load balancing, rate limiting, and tested disaster backups."
      ),
      defensiveExample = "An e-commerce checkout encrypts card tokens (Confidentiality), signs webhook payloads with HMAC-SHA256 (Integrity), and deploys multi-zone replicas (Availability).",
      commonMistakes = listOf(
        "Focusing only on encryption while ignoring unauthenticated APIs or missing backups.",
        "Storing encryption keys next to the encrypted data."
      )
    ),
    CyberConceptModule(
      id = "cs_con_02",
      number = 2,
      title = "Authentication, Authorization & MFA",
      level = CyberLevel.BEGINNER,
      domainTag = "Identity",
      definition = "Authentication verifies WHO a caller is; Authorization determines WHAT authenticated callers are allowed to do.",
      explanation = "Conflating AuthN and AuthZ causes broken access control vulnerabilities. Even after verifying a valid login token, every backend endpoint must verify resource ownership and role permissions on the server.",
      keyPrinciples = listOf(
        "Prefer phishing-resistant MFA (WebAuthn/FIDO2 passkeys or TOTP apps) over SMS.",
        "Hash user passwords with Argon2id or bcrypt plus unique per-user salts.",
        "Enforce authorization checks server-side on every object ID request (prevent IDOR)."
      ),
      defensiveExample = "Check `if (order.ownerId != sessionUser.id) return 403 Forbidden` before returning invoice details.",
      commonMistakes = listOf(
        "Hiding admin buttons only in the UI while leaving API endpoints open.",
        "Using fast un-salted SHA-256 directly for password storage."
      )
    ),
    CyberConceptModule(
      id = "cs_con_03",
      number = 3,
      title = "Principle of Least Privilege (PoLP)",
      level = CyberLevel.BEGINNER,
      domainTag = "Access Control",
      definition = "Grant every user, process, microservice, and script only the minimum permissions strictly required for its intended task.",
      explanation = "Least privilege limits blast radius if a component malfunctions or credentials leak. Services should never run as root when an unprivileged dedicated account suffices.",
      keyPrinciples = listOf(
        "Run containers and daemons as non-root UIDs with read-only root filesystems.",
        "Scope database credentials per service (e.g., analytics user gets SELECT only).",
        "Audit and revoke stale API tokens and unused IAM roles periodically."
      ),
      defensiveExample = "A backup worker needs read-only access to the source bucket and write-only access to archive storage—never delete privileges.",
      commonMistakes = listOf(
        "Using wildcard permissions (`*:*`) in cloud IAM policies for convenience.",
        "Leaving default root SSH login enabled on production Linux hosts."
      )
    ),
    CyberConceptModule(
      id = "cs_con_04",
      number = 4,
      title = "Defense in Depth",
      level = CyberLevel.BEGINNER,
      domainTag = "Architecture",
      definition = "Layer independent security controls so that if one control fails or is bypassed, subsequent layers still contain the risk.",
      explanation = "Relying on a single perimeter firewall leaves internal workloads exposed. Strong engineering combines network segmentation, host firewalls, application validation, database permissions, and alerting.",
      keyPrinciples = listOf(
        "Perimeter: WAF, TLS termination, DDoS rate limiting.",
        "Host: UFW/nftables, patched packages, minimal open ports.",
        "Application & Data: Input validation, parameterized SQL, column encryption, audit logs."
      ),
      defensiveExample = "Even if a misconfigured proxy forwards an unexpected header, backend validation and strict database roles prevent unauthorized writes.",
      commonMistakes = listOf(
        "Treating internal LAN traffic as automatically trustworthy.",
        "Skipping application input validation because a frontend form already validates inputs."
      )
    ),
    CyberConceptModule(
      id = "cs_con_05",
      number = 5,
      title = "Input Validation & Injection Defense",
      level = CyberLevel.INTERMEDIATE,
      domainTag = "AppSec",
      definition = "Separate untrusted user data from executable code interpreters (SQL engines, OS shells, HTML DOM).",
      explanation = "Injection flaws arise when untrusted strings are concatenated directly into commands or queries. Parameterized APIs ensure the interpreter treats input strictly as data, never syntax.",
      keyPrinciples = listOf(
        "Use parameterized SQL (`PreparedStatement` / bound parameters) instead of string concatenation.",
        "Use `subprocess.run([cmd, arg], shell=False)` in Python rather than `shell=True`.",
        "Validate schema types, lengths, and character allowlists at API boundaries."
      ),
      defensiveExample = "Parameterized `cursor.execute(\"SELECT id FROM users WHERE email = ?\", (email,))` neutralizes SQL syntax characters safely.",
      commonMistakes = listOf(
        "Attempting custom regex blacklists to strip keywords like `SELECT`.",
        "Escaping HTML manually instead of using context-aware template auto-escaping."
      )
    ),
    CyberConceptModule(
      id = "cs_con_06",
      number = 6,
      title = "OWASP Top 10 Web Defense Overview",
      level = CyberLevel.INTERMEDIATE,
      domainTag = "Web Security",
      definition = "The OWASP Top 10 catalogs the most critical web application security risks and standard engineering defenses.",
      explanation = "Understanding Broken Access Control, Cryptographic Failures, Injection, Insecure Design, Security Misconfiguration, and SSRF guides code reviews and architecture checklists.",
      keyPrinciples = listOf(
        "Broken Access Control: Default-deny policies and server-side ownership verification.",
        "SSRF Mitigation: Block private RFC1918/metadata IPs (`169.254.169.254`) in server fetchers.",
        "Security Headers: Enforce `Content-Security-Policy`, `HSTS`, and `X-Content-Type-Options: nosniff`."
      ),
      defensiveExample = "Before fetching a user-supplied webhook URL, resolve DNS and reject loopback, link-local, and internal CIDR ranges.",
      commonMistakes = listOf(
        "Storing session JWTs in insecure scripts or ignoring `HttpOnly; Secure; SameSite=Strict` cookie flags.",
        "Exposing stack traces and debug endpoints in production builds."
      )
    ),
    CyberConceptModule(
      id = "cs_con_07",
      number = 7,
      title = "Threat Modeling with STRIDE",
      level = CyberLevel.INTERMEDIATE,
      domainTag = "Design",
      definition = "STRIDE systematically uncovers design flaws early across Spoofing, Tampering, Repudiation, Information Disclosure, DoS, and Elevation of Privilege.",
      explanation = "Running threat modeling on data-flow diagrams before writing code costs a fraction of patching vulnerabilities after release.",
      keyPrinciples = listOf(
        "Spoofing -> Counter with strong mutual TLS / signed identity tokens.",
        "Tampering -> Counter with HMAC, digital signatures, and immutable logs.",
        "Elevation of Privilege -> Counter with strict RBAC and sandboxed execution."
      ),
      defensiveExample = "During design of a file-upload service, STRIDE identifies polyglot files -> solved by re-encoding images, random UUID filenames, and non-executable object storage.",
      commonMistakes = listOf(
        "Skipping threat modeling until penetration testing right before launch."
      )
    ),
    CyberConceptModule(
      id = "cs_con_08",
      number = 8,
      title = "Security Logging, SIEM & Alerting",
      level = CyberLevel.INTERMEDIATE,
      domainTag = "Detection",
      definition = "Structured, tamper-resistant security telemetry enables rapid detection and investigation of anomalous activity.",
      explanation = "Logs must capture security-relevant events (failed logins, privilege changes, firewall drops, API key creation) without accidentally leaking secrets, tokens, or PII.",
      keyPrinciples = listOf(
        "Include UTC timestamp, correlation ID, actor ID, source IP, target resource, and outcome.",
        "Redact passwords, bearer tokens, and credit card fields at the logger layer.",
        "Ship logs off-host to centralized append-only storage (SIEM) to preserve forensic evidence."
      ),
      defensiveExample = "Trigger a rate alert when a single source IP exceeds 20 failed SSH/auth attempts within 2 minutes.",
      commonMistakes = listOf(
        "Logging full HTTP `Authorization` headers or raw request passwords during debugging."
      )
    ),
    CyberConceptModule(
      id = "cs_con_09",
      number = 9,
      title = "Zero Trust Architecture",
      level = CyberLevel.ADVANCED,
      domainTag = "Architecture",
      definition = "Never trust implicitly based on network location; explicitly verify identity, device posture, and least privilege on every request.",
      explanation = "Modern distributed clouds dissolve traditional office perimeters. Zero Trust replaces flat internal trust with mTLS service identities, short-lived tokens, and micro-segmentation.",
      keyPrinciples = listOf(
        "Verify explicitly: Identity + device health + contextual risk score per request.",
        "Micro-segment workloads so service A can only reach the specific port of service B.",
        "Assume breach: Minimize token lifetimes (minutes, not months) and encrypt east-west traffic."
      ),
      defensiveExample = "Two microservices authenticate each other via SPIFFE/mTLS certificates rotated automatically every hour.",
      commonMistakes = listOf(
        "Buying a VPN alone and calling it Zero Trust without service-level authorization."
      )
    ),
    CyberConceptModule(
      id = "cs_con_10",
      number = 10,
      title = "Incident Response Lifecycle (PICERL)",
      level = CyberLevel.ADVANCED,
      domainTag = "Operations",
      definition = "A structured 6-phase engineering playbook: Preparation, Identification, Containment, Eradication, Recovery, and Lessons Learned.",
      explanation = "Clear runbooks prevent panic and preserve evidence during security incidents. Containment stops ongoing impact before wiping or rebooting ephemeral state.",
      keyPrinciples = listOf(
        "Preparation: Backups, on-call contacts, pre-built log queries, rotated break-glass credentials.",
        "Containment: Isolate compromised hosts/revoke tokens while snapshotting logs/memory.",
        "Lessons Learned: Blameless post-mortem producing concrete automated guardrails."
      ),
      defensiveExample = "Upon detecting an exposed API key, revoke/rotate the key immediately (Containment), audit access logs for misuse (Identification), and enable pre-commit secret scanning (Lessons Learned).",
      commonMistakes = listOf(
        "Immediately deleting compromised containers without capturing forensic logs first."
      )
    ),
    CyberConceptModule(
      id = "cs_con_11",
      number = 11,
      title = "Software Supply Chain & SBOM Defense",
      level = CyberLevel.ADVANCED,
      domainTag = "DevSecOps",
      definition = "Secure the entire build and dependency pipeline from source commits to signed container/APK artifacts.",
      explanation = "Modern apps inherit hundreds of transitive third-party packages. Pinning versions, verifying checksums, generating SBOMs, and scanning dependencies mitigate upstream compromise.",
      keyPrinciples = listOf(
        "Pin dependency versions with lockfiles and verify SHA-256 artifact hashes.",
        "Sign builds and release tags (Sigstore / GPG / Android release keys).",
        "Run automated SCA checks (`pip-audit`, Gradle verification, Dependabot) in CI."
      ),
      defensiveExample = "Configure CI to fail builds if a newly introduced dependency contains a Critical known CVE or lacks hash verification.",
      commonMistakes = listOf(
        "Installing unverified third-party binaries via `curl | bash` in production pipelines."
      )
    )
  )

  val tools: List<CyberSecurityToolGuide> = listOf(
    CyberSecurityToolGuide(
      id = "cs_tool_nmap",
      name = "Nmap (Authorized Port Audit)",
      category = "Asset & Port Auditing",
      level = CyberLevel.BEGINNER,
      purpose = "Verify which TCP/UDP ports and service versions are exposed on your own servers so unintended ports can be closed.",
      safeCommand = "nmap -sV -p 22,80,443 localhost",
      simulatedOutput = """Starting Nmap 7.94 ( https://nmap.org )
Nmap scan report for localhost (127.0.0.1)
PORT    STATE  SERVICE VERSION
22/tcp  open   ssh     OpenSSH 9.6p1 Ubuntu
80/tcp  closed http
443/tcp open   https   nginx 1.24.0 (TLS 1.3)
Service audit complete: 1 host up (0.42s).""",
      defensiveUseCases = listOf(
        "Confirming firewall rules actually blocked internal database ports (e.g., 5432, 6379).",
        "Detecting outdated service banners during authorized maintenance windows."
      ),
      safetyGuardrail = "Run only against localhost, lab VMs, or infrastructure with explicit written owner authorization."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_wireshark",
      name = "Wireshark / tshark",
      category = "Packet & Protocol Analysis",
      level = CyberLevel.INTERMEDIATE,
      purpose = "Inspect network packet headers and TLS handshakes in pcap traces to diagnose latency, DNS anomalies, or plaintext leaks.",
      safeCommand = "tshark -r lab_capture.pcap -Y \"tls.handshake.type == 1 || dns.qry.name\"",
      simulatedOutput = """  1  0.000112 10.0.0.15 -> 10.0.0.2   DNS Standard query A api.example.org
  4  0.018440 10.0.0.15 -> 93.184.216.34 TLSv1.3 Client Hello (SNI: api.example.org)
  6  0.036210 93.184.216.34 -> 10.0.0.15 TLSv1.3 Server Hello, Change Cipher Spec""",
      defensiveUseCases = listOf(
        "Verifying mobile/backend APIs do not transmit credentials over unencrypted HTTP.",
        "Investigating suspicious DNS lookups or unexpected outbound destinations in sandbox traces."
      ),
      safetyGuardrail = "Inspect only authorized packet captures and mask sensitive tokens before sharing traces."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_openssl",
      name = "OpenSSL (TLS & Cert Audit)",
      category = "Cryptography & PKI",
      level = CyberLevel.BEGINNER,
      purpose = "Inspect X.509 certificate chains, expiration dates, supported TLS versions, and compute cryptographic digests.",
      safeCommand = "openssl s_client -connect example.com:443 -tls1_3 </dev/null 2>/dev/null | openssl x509 -noout -dates -subject",
      simulatedOutput = """subject=CN = www.example.org
notBefore=Jan 15 00:00:00 2025 GMT
notAfter=Jan 15 23:59:59 2026 GMT
Cipher: TLS_AES_256_GCM_SHA384""",
      defensiveUseCases = listOf(
        "Validating certificate expiration dates in monitoring scripts to prevent outages.",
        "Confirming weak TLS 1.0/1.1 protocols and insecure ciphers are disabled."
      ),
      safetyGuardrail = "Always inspect certificate chains cleanly before pinning or rotating production TLS keys."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_ufw",
      name = "UFW (Uncomplicated Firewall)",
      category = "Host Firewalling",
      level = CyberLevel.BEGINNER,
      purpose = "Enforce a default-deny inbound firewall policy on Linux hosts while allowing strictly required services.",
      safeCommand = "sudo ufw status numbered",
      simulatedOutput = """Status: active
Default: deny (incoming), allow (outgoing), disabled (routed)
     To                         Action      From
[ 1] 22/tcp                     LIMIT IN    Anywhere
[ 2] 443/tcp                    ALLOW IN    Anywhere""",
      defensiveUseCases = listOf(
        "Using `ufw limit 22/tcp` to automatically throttle repeated SSH login bursts.",
        "Blocking accidental public access to local development databases."
      ),
      safetyGuardrail = "Always allow your SSH port BEFORE running `ufw enable` on a remote server to prevent lockout."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_fail2ban",
      name = "Fail2ban",
      category = "Intrusion Prevention",
      level = CyberLevel.INTERMEDIATE,
      purpose = "Monitor authentication logs in real time and temporarily ban source IPs showing repeated brute-force failures.",
      safeCommand = "sudo fail2ban-client status sshd",
      simulatedOutput = """Status for the jail: sshd
|- Filter
|  |- Currently failed: 2
|  |- Total failed:     47
|  `- File list:        /var/log/auth.log
`- Actions
   |- Currently banned: 1
   `- Total banned:     6""",
      defensiveUseCases = listOf(
        "Mitigating automated SSH, Nginx, and API login credential stuffing attempts.",
        "Integrating ban events with firewall rules and Slack/SIEM alerts."
      ),
      safetyGuardrail = "Whitelist corporate/admin jump-host IPs under `ignoreip` so legitimate admins aren't locked out."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_lynis",
      name = "Lynis Security Auditor",
      category = "System Hardening",
      level = CyberLevel.INTERMEDIATE,
      purpose = "Perform local non-destructive compliance and configuration audits across Linux kernel, SSH, permissions, and installed packages.",
      safeCommand = "sudo lynis audit system --quick",
      simulatedOutput = """[+] Boot and services: [DONE]
[+] Kernel hardening sysctl checks: 18 passed, 2 suggestions
[+] OpenSSH PermitRootLogin: [ NO - SECURE ]
Hardening index : 82 [################    ]""",
      defensiveUseCases = listOf(
        "Baselining newly provisioned Linux servers before deploying workloads.",
        "Generating prioritized hardening recommendations for audits."
      ),
      safetyGuardrail = "Review each suggestion carefully in staging before applying kernel or PAM changes in production."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_sha256",
      name = "sha256sum & GPG Verification",
      category = "Integrity Verification",
      level = CyberLevel.BEGINNER,
      purpose = "Verify cryptographic integrity and publisher authenticity of downloaded packages, backups, and release binaries.",
      safeCommand = "sha256sum -c SHA256SUMS --ignore-missing && gpg --verify app-release.apk.asc",
      simulatedOutput = """app-release.apk: OK
gpg: Good signature from "Release Signing Key <security@example.org>" [ultimate]""",
      defensiveUseCases = listOf(
        "Preventing corrupted or tampered installers from entering CI/CD pipelines.",
        "Validating database backup snapshots prior to archival."
      ),
      safetyGuardrail = "Verify checksum files over HTTPS or signed GPG keys—never trust unsigned hashes from untrusted mirrors."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_pip_audit",
      name = "pip-audit (Dependency Scanner)",
      category = "Supply Chain Security",
      level = CyberLevel.INTERMEDIATE,
      purpose = "Scan Python virtual environments and `requirements.txt` lockfiles against known OSV/CVE vulnerability advisories.",
      safeCommand = "pip-audit -r requirements.txt",
      simulatedOutput = """Name      Version ID             Fix Versions
--------- ------- -------------- ------------
urllib3   1.26.4  CVE-2023-43804 1.26.18
Found 1 known vulnerability in 1 package.""",
      defensiveUseCases = listOf(
        "Automating vulnerability gating inside GitHub Actions / CI build checks.",
        "Tracking outdated transitive dependencies across backend microservices."
      ),
      safetyGuardrail = "Test upgraded packages against your unit test suite before deploying dependency bumps."
    ),
    CyberSecurityToolGuide(
      id = "cs_tool_zap",
      name = "OWASP ZAP (Passive Baseline)",
      category = "AppSec Testing",
      level = CyberLevel.ADVANCED,
      purpose = "Passively inspect HTTP responses from your staging app for missing security headers, insecure cookies, and server banners.",
      safeCommand = "zap-baseline.py -t http://localhost:8080 -m 1",
      simulatedOutput = """PASS: Content Security Policy (CSP) Header Set
WARN-NEW: Strict-Transport-Security Header Not Set
FAIL-NEW: 0    WARN-NEW: 1    PASS: 58""",
      defensiveUseCases = listOf(
        "Catching missing CSP, HSTS, or SameSite cookie flags in staging pipelines.",
        "Auditing your own web APIs before external release."
      ),
      safetyGuardrail = "Run active web scanners exclusively against local or owned staging environments."
    )
  )
}
