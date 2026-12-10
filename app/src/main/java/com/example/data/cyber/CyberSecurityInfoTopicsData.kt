package com.example.data.cyber

import com.example.model.CyberInfoTopicDetail

object CyberSecurityInfoTopicsData {

  val topics: List<CyberInfoTopicDetail> = listOf(
    CyberInfoTopicDetail(
      id = "info_01_intro",
      number = 1,
      title = "Introduction to Cyber Security",
      definition = "Cyber security is the practice of defending computers, servers, mobile devices, networks, and data from malicious attacks, unauthorized access, and accidental disruption.",
      explanation = "Every digital system processes identity, network traffic, and persistent data. Cyber security combines secure software engineering, network hardening, cryptography, and continuous monitoring so systems behave safely even under adversarial pressure.",
      features = listOf("Confidentiality, Integrity, and Availability protection", "Layered network and host controls", "Preventive, detective, and corrective defenses"),
      advantages = listOf("Protects sensitive user privacy and business data", "Prevents costly downtime and service outages", "Builds customer trust and regulatory compliance"),
      applications = listOf("Cloud infrastructure and SaaS platforms", "Mobile banking and payment gateways", "Healthcare records and university portals"),
      realWorldExamples = listOf("Enabling HTTPS TLS 1.3 and Multi-Factor Authentication (MFA) on a student portal to stop credential leaks."),
      importantConcepts = listOf("Attack Surface", "Threat Actor", "Vulnerability", "Risk = Threat x Vulnerability x Impact")
    ),
    CyberInfoTopicDetail(
      id = "info_02_fundamentals",
      number = 2,
      title = "Fundamentals of Cyber Security",
      definition = "Core engineering principles—CIA Triad, AAA, Least Privilege, and Defense in Depth—that guide secure design across every computing layer.",
      explanation = "Rather than trusting one barrier, foundational security stacks independent defenses across identity, network, host, and application tiers while logging actions for accountability.",
      features = listOf("CIA Triad (Confidentiality, Integrity, Availability)", "AAA (Authentication, Authorization, Accounting)", "Least Privilege and Zero Trust defaults"),
      advantages = listOf("Limits blast radius when any single layer fails", "Makes security decisions measurable and repeatable", "Reduces human misconfiguration errors"),
      applications = listOf("Role-Based Access Control (RBAC) in enterprise apps", "Microservice authorization checks", "Backup and disaster recovery engineering"),
      realWorldExamples = listOf("Giving a reporting service read-only database permissions so a bug in reporting cannot delete production records."),
      importantConcepts = listOf("CIA Triad", "Principle of Least Privilege", "Defense in Depth", "Fail-Safe Defaults")
    ),
    CyberInfoTopicDetail(
      id = "info_03_network",
      number = 3,
      title = "Network Security",
      definition = "Network security encompasses hardware, software, and protocol controls designed to protect data in transit and restrict unauthorized network communication.",
      explanation = "Understanding TCP/IP handshakes, CIDR subnetting, DNS integrity, and encrypted transport (TLS/VPN) enables engineers to isolate private subnets and filter dangerous inbound or outbound flows.",
      features = listOf("Subnet segmentation (DMZ vs internal private tiers)", "Encrypted TLS 1.3 and IPSec/WireGuard tunnels", "Packet inspection and port exposure minimization"),
      advantages = listOf("Blocks lateral movement across internal servers", "Prevents eavesdropping on public Wi-Fi", "Stops volumetric abuse with edge rate limiting"),
      applications = listOf("Corporate Zero Trust remote access", "Cloud VPC routing and security groups", "DNSSEC and HTTPS web API gateways"),
      realWorldExamples = listOf("Placing a PostgreSQL database inside a private subnet (`10.0.2.0/24`) reachable only from backend API servers."),
      importantConcepts = listOf("RFC1918 Private Subnets", "TCP 3-Way Handshake", "TLS 1.3", "DMZ & Micro-Segmentation")
    ),
    CyberInfoTopicDetail(
      id = "info_04_ethical_hacking",
      number = 4,
      title = "Ethical Hacking Concepts",
      definition = "Ethical hacking is authorized, non-destructive security testing conducted with written owner consent to discover and remediate weaknesses proactively.",
      explanation = "Unlike malicious intrusion, ethical assessments follow strict Rules of Engagement (RoE), scope limits, safe proof verification, and detailed remediation reporting.",
      features = listOf("Signed written authorization & legal scope", "Structured reconnaissance, enumeration, and validation", "Clear remediation verification reporting"),
      advantages = listOf("Finds real security gaps before adversaries do", "Validates whether firewall and WAF rules work as configured", "Improves developer awareness of secure coding"),
      applications = listOf("Scheduled penetration testing", "Bug bounty programs", "Purple-team defensive readiness exercises"),
      realWorldExamples = listOf("Auditing a staging web server against a test checklist to identify exposed debug headers before release."),
      importantConcepts = listOf("Rules of Engagement (RoE)", "Responsible Disclosure", "Scope Boundaries", "Safe Verification")
    ),
    CyberInfoTopicDetail(
      id = "info_05_vuln_assessment",
      number = 5,
      title = "Vulnerability Assessment",
      definition = "A systematic process of identifying, classifying, and prioritizing software CVEs and misconfigurations using severity metrics such as CVSS.",
      explanation = "Teams scan dependency lockfiles, container images, and service configurations, then rank fixes by exploitability and asset criticality so high-risk flaws are patched first.",
      features = listOf("CVE tracking and CVSS v3 severity scoring", "Software Bill of Materials (SBOM) dependency audits", "Configuration compliance baselines"),
      advantages = listOf("Focuses engineering time on highest-impact risks", "Prevents known CVEs from reaching production via CI checks", "Maintains accurate asset and patch visibility"),
      applications = listOf("CI/CD Gradle, npm, and pip dependency scanning", "Cloud posture management", "Server configuration auditing"),
      realWorldExamples = listOf("Running `pip-audit` or `trivy` in CI to flag an outdated HTTP library with a Critical CVE before deployment."),
      importantConcepts = listOf("CVE / CWE", "CVSS Score", "SBOM", "Risk-Based Patch Management")
    ),
    CyberInfoTopicDetail(
      id = "info_06_threat_detection",
      number = 6,
      title = "Threat Detection",
      definition = "Threat detection continuously inspects logs, network flows, and endpoint signals to spot malicious behavior and trigger timely defensive alerts.",
      explanation = "Detection combines signature matching (known bad hashes/patterns) with behavioral anomaly thresholds (brute-force login spikes, unexpected outbound traffic) to minimize blind spots.",
      features = listOf("Signature-based IOC matching", "Behavioral & statistical anomaly alerts", "MITRE ATT&CK technique mapping"),
      advantages = listOf("Shrinks Mean Time to Detect (MTTD)", "Catches multi-stage intrusions early", "Reduces false alarms through signal correlation"),
      applications = listOf("SOC alerting pipelines", "Endpoint Detection & Response (EDR)", "API abuse and bot mitigation"),
      realWorldExamples = listOf("Alerting when an account records 15 failed logins from three countries within 5 minutes followed by a sudden token creation."),
      importantConcepts = listOf("IOC vs IOA", "True vs False Positives", "MITRE ATT&CK", "Correlation Rules")
    ),
    CyberInfoTopicDetail(
      id = "info_07_firewall",
      number = 7,
      title = "Firewall Security",
      definition = "A firewall enforces stateful or application-layer policy rules deciding which network packets or connections are allowed or dropped.",
      explanation = "Modern host and perimeter firewalls adopt a default-deny posture—blocking all unsolicited inbound ports while permitting explicit required ports like HTTPS (443) and rate-limited SSH (22).",
      features = listOf("Default-deny inbound policy", "Stateful connection tracking (`ESTABLISHED,RELATED`)", "Rate limiting (`ufw limit`) and egress filtering"),
      advantages = listOf("Eliminates accidental exposure of internal admin ports", "Throttles automated SSH/port scanning noise", "Protects unpatched internal services"),
      applications = listOf("Linux host defense via `ufw` / `nftables`", "Cloud VPC Security Groups", "Web Application Firewalls (WAF)"),
      realWorldExamples = listOf("Blocking external access to Redis (port 6379) and MySQL (port 3306) while allowing `443/tcp` on the public web tier."),
      importantConcepts = listOf("Default Deny", "Stateful vs Stateless Filtering", "Ingress & Egress Rules", "WAF")
    ),
    CyberInfoTopicDetail(
      id = "info_08_malware",
      number = 8,
      title = "Malware Analysis Fundamentals",
      definition = "Malware analysis safely examines suspicious binaries or scripts in isolated environments to understand indicators, capabilities, and defensive signatures.",
      explanation = "Beginners learn non-executing static triage first: computing cryptographic hashes (SHA-256), measuring Shannon byte entropy (packing indicator), and inspecting ASCII strings inside safe offline datasets.",
      features = listOf("Static file hashing and string extraction", "Shannon entropy measurement for obfuscation/packing", "Isolated sandbox behavioral inspection"),
      advantages = listOf("Extracts reliable IoCs to block threats across endpoints", "Determines exact scope during incident response", "Avoids executing untrusted code on live hosts"),
      applications = listOf("Email attachment scanning", "SOC triage of suspicious downloads", "Antivirus & YARA signature engineering"),
      realWorldExamples = listOf("Flagging an unknown sample whose SHA-256 matches a threat feed or whose byte entropy exceeds 7.5 bits/byte."),
      importantConcepts = listOf("Static vs Dynamic Analysis", "SHA-256 Hashes", "Shannon Entropy", "YARA Signatures")
    ),
    CyberInfoTopicDetail(
      id = "info_09_password",
      number = 9,
      title = "Password Security",
      definition = "Password security ensures human secrets are strong enough to resist guessing attacks and stored server-side using slow salted hashing.",
      explanation = "Effective password defense balances user usability (long 12–16+ character passphrases, password managers, MFA) with server-side Argon2id/bcrypt hashing so leaked hashes cannot be cracked rapidly.",
      features = listOf("Entropy estimation from length & character pool size", "Common-password denylist filtering", "Slow salted key-derivation hashing (Argon2id / bcrypt)"),
      advantages = listOf("Stops credential stuffing and dictionary attacks", "Protects users even if a database backup leaks", "Eliminates weak predictable passwords"),
      applications = listOf("User registration & reset portals", "Enterprise identity providers", "CLI & API secret rotation policies"),
      realWorldExamples = listOf("Rejecting `'Winter2025'` or leaked dictionary passwords and guiding users toward 4-word random passphrases + MFA."),
      importantConcepts = listOf("Password Entropy", "Per-User Random Salt", "Argon2id / bcrypt", "Credential Stuffing")
    ),
    CyberInfoTopicDetail(
      id = "info_10_cryptography",
      number = 10,
      title = "Cryptography",
      definition = "Cryptography uses mathematical algorithms to guarantee confidentiality (encryption), integrity (hashes/HMAC), and authenticity (digital signatures).",
      explanation = "Understanding when to use symmetric encryption (AES-GCM), asymmetric key exchange (RSA/ECDH/Ed25519), and one-way cryptographic hashes (SHA-256) prevents catastrophic design flaws like using Base64 as encryption.",
      features = listOf("Authenticated symmetric encryption (AES-GCM / ChaCha20-Poly1305)", "Public-key exchange and digital signatures", "One-way collision-resistant SHA-256 digests"),
      advantages = listOf("Protects stored and transmitted data mathematically", "Verifies software publisher authenticity", "Detects single-bit tampering immediately"),
      applications = listOf("HTTPS / TLS 1.3 certificates", "Signed JWT & webhook HMAC validation", "Encrypted Android Keystore & disk volumes"),
      realWorldExamples = listOf("Verifying a webhook payload with `hmac.compare_digest()` using SHA-256 before trusting incoming payment notifications."),
      importantConcepts = listOf("Symmetric vs Asymmetric", "Hashing vs Encoding", "AEAD", "Constant-Time Comparison")
    ),
    CyberInfoTopicDetail(
      id = "info_11_auth",
      number = 11,
      title = "Authentication and Authorization",
      definition = "Authentication verifies WHO a caller is, while Authorization enforces WHAT resources and actions that verified caller may access.",
      explanation = "Every backend request after login must re-verify session tokens, RBAC/ABAC roles, and record ownership on the server to prevent Broken Access Control and IDOR flaws.",
      features = listOf("Phishing-resistant MFA & FIDO2 Passkeys", "Short-lived OAuth2/OIDC & JWT tokens", "Server-side ownership & RBAC enforcement"),
      advantages = listOf("Prevents horizontal privilege escalation (IDOR)", "Secures admin endpoints even against API tampering", "Reduces risk of stolen session cookies"),
      applications = listOf("Multi-tenant SaaS backends", "REST & GraphQL API gateways", "Mobile app login & biometric vaults"),
      realWorldExamples = listOf("Checking `invoice.ownerId == authenticatedUser.id` in Java/Python backend handlers before returning PDF data."),
      importantConcepts = listOf("AuthN vs AuthZ", "MFA / Passkeys", "RBAC vs ABAC", "IDOR Mitigation")
    ),
    CyberInfoTopicDetail(
      id = "info_12_linux",
      number = 12,
      title = "Linux Security",
      definition = "Linux security hardens POSIX permissions, SSH daemon settings, systemd services, and Mandatory Access Control policies on servers and containers.",
      explanation = "Most cloud workloads run on Linux. Simple practices—`0600` private keys, disabling `PermitRootLogin`, auditing SUID binaries, and isolating services via AppArmor—drastically shrink host attack surface.",
      features = listOf("POSIX `chmod`/`chown` & umask hardening", "OpenSSH key-only authentication", "AppArmor / SELinux Mandatory Access Control"),
      advantages = listOf("Prevents local privilege escalation", "Protects `.env` secrets and SSH private keys", "Contains daemon compromises at kernel level"),
      applications = listOf("Cloud VM & Docker container hardening", "CI/CD build runner isolation", "Production Kubernetes worker nodes"),
      realWorldExamples = listOf("Auditing file modes to detect `777` scripts or world-readable `644` `.env` files and fixing them to `750` / `600`."),
      importantConcepts = listOf("chmod 600 vs 755", "SUID / SGID", "SSH PermitRootLogin no", "AppArmor / SELinux")
    ),
    CyberInfoTopicDetail(
      id = "info_13_web_app",
      number = 13,
      title = "Web Application Security",
      definition = "Web application security protects browsers and backend APIs against OWASP Top 10 risks including Injection, XSS, CSRF, and SSRF.",
      explanation = "Safe web engineering separates untrusted user strings from SQL/HTML/shell interpreters using bound parameters, strict allowlist validation, CSP headers, and SameSite cookies.",
      features = listOf("Parameterized SQL queries & strict input validation", "Output encoding & Content-Security-Policy (CSP)", "SSRF private-IP blocking & CSRF protection"),
      advantages = listOf("Neutralizes SQL injection and cross-site scripting", "Protects user sessions and cloud IAM metadata", "Maintains strict data validation boundaries"),
      applications = listOf("REST APIs & web dashboards", "E-commerce & authentication portals", "Webhook fetchers and file upload services"),
      realWorldExamples = listOf("Validating usernames against `^[a-zA-Z0-9_-]{3,24}\$` and using `PreparedStatement` to defeat SQLi attempts."),
      importantConcepts = listOf("OWASP Top 10", "Parameterized Queries", "XSS & CSP", "SSRF Defense")
    ),
    CyberInfoTopicDetail(
      id = "info_14_forensics",
      number = 14,
      title = "Digital Forensics",
      definition = "Digital forensics preserves, hashes, and analyzes volatile memory, disk artifacts, and logs systematically so evidence stays verifiable and intact.",
      explanation = "Following order of volatility and recording SHA-256 chain-of-custody hashes before investigating ensures incident timelines remain accurate and untampered.",
      features = listOf("Cryptographic SHA-256 evidence hashing", "Order-of-volatility capture (RAM before disk)", "Timeline reconstruction across syslog & file metadata"),
      advantages = listOf("Establishes exact root cause and blast radius", "Prevents accidental evidence alteration", "Supports legal and compliance audits"),
      applications = listOf("Post-incident server investigation", "Integrity auditing of production configs", "Audit trail verification"),
      realWorldExamples = listOf("Computing SHA-256 digests of `/etc/ssh/sshd_config` and comparing them against a signed golden baseline."),
      importantConcepts = listOf("Chain of Custody", "File Integrity Monitoring", "Order of Volatility", "Forensic Timeline")
    ),
    CyberInfoTopicDetail(
      id = "info_15_monitoring",
      number = 15,
      title = "Security Monitoring",
      definition = "Security monitoring collects, normalizes, and analyzes real-time telemetry across endpoints, authentication providers, and firewalls inside a SIEM.",
      explanation = "Continuous monitoring transforms raw logs into actionable metrics: failed-login spikes, outbound traffic anomalies, firewall blocks, and elevated HTTP 401/403 bursts.",
      features = listOf("Centralized append-only SIEM log collection", "Automated correlation & alert thresholds", "Interactive dashboards for KPIs and trends"),
      advantages = listOf("Detects attacks that bypass preventive controls", "Gives SOC analysts real-time operational visibility", "Retains tamper-resistant audit logs"),
      applications = listOf("24/7 Security Operations Centers (SOC)", "Cloud audit trail monitoring", "API & authentication health tracking"),
      realWorldExamples = listOf("Aggregating Nginx 401/403 errors and SSH auth failures in Python/Bash to surface abusive source IPs."),
      importantConcepts = listOf("SIEM", "Log Normalization", "Telemetry KPIs", "Alert Tuning")
    ),
    CyberInfoTopicDetail(
      id = "info_16_incident_response",
      number = 16,
      title = "Incident Response",
      definition = "Incident response is the structured six-phase operational lifecycle (Preparation, Identification, Containment, Eradication, Recovery, Lessons Learned) for handling security events.",
      explanation = "Teams prepare backups and runbooks beforehand, contain affected hosts or revoke compromised tokens rapidly without destroying logs, verify clean recovery, and automate permanent safeguards.",
      features = listOf("NIST PICERL 6-phase runbook", "Evidence-preserving containment & token revocation", "Blameless post-mortem engineering fixes"),
      advantages = listOf("Minimizes business disruption and data exposure", "Eliminates panic through rehearsed playbooks", "Prevents the same incident from recurring"),
      applications = listOf("Compromised credential response", "Outage & DDoS mitigation", "Ransomware readiness drills"),
      realWorldExamples = listOf("Rotating a leaked API token within 60 seconds, auditing logs for prior misuse, and enabling pre-commit secret scanning."),
      importantConcepts = listOf("PICERL Phases", "Containment vs Eradication", "Credential Rotation", "Post-Incident Review")
    )
  )
}
