package com.example.data.cyber

import com.example.model.CyberLevel
import com.example.model.CyberQaItem
import com.example.model.CyberQuizQuestion

object CyberSecurityAssessmentsData {

  val quizQuestions: List<CyberQuizQuestion> = listOf(
    CyberQuizQuestion(
      id = "cs_q_01",
      number = 1,
      level = CyberLevel.BEGINNER,
      topicTag = "CIA Triad",
      question = "Which security property ensures that sensitive records cannot be secretly modified during storage or network transit?",
      options = listOf(
        "Availability",
        "Integrity",
        "Obfuscation",
        "Port forwarding"
      ),
      correctIndex = 1,
      explanation = "Integrity protects data against unauthorized modification or tampering (using SHA-256 digests, HMACs, or digital signatures). Availability covers uptime; Confidentiality covers secrecy; Obfuscation is not a CIA pillar."
    ),
    CyberQuizQuestion(
      id = "cs_q_02",
      number = 2,
      level = CyberLevel.BEGINNER,
      topicTag = "Identity",
      question = "Which mechanism verifies WHAT resources an already signed-in user is permitted to access?",
      options = listOf(
        "Authentication",
        "Authorization",
        "DNS resolution",
        "Checksum hashing"
      ),
      correctIndex = 1,
      explanation = "Authentication proves identity ('who are you?'), while Authorization evaluates permissions/roles ('what can you access?'). Confusing the two leads to broken access control."
    ),
    CyberQuizQuestion(
      id = "cs_q_03",
      number = 3,
      level = CyberLevel.BEGINNER,
      topicTag = "Linux",
      question = "What octal permission should be set on a user's private SSH key (`~/.ssh/id_ed25519`)?",
      options = listOf(
        "777",
        "644",
        "600",
        "755"
      ),
      correctIndex = 2,
      explanation = "`chmod 600` grants read/write strictly to the file owner (`-rw-------`). 644, 755, and 777 allow group/others to read the private key, which OpenSSH rejects."
    ),
    CyberQuizQuestion(
      id = "cs_q_04",
      number = 4,
      level = CyberLevel.BEGINNER,
      topicTag = "Networking",
      question = "Which TCP port and protocol are reserved by default for encrypted HTTPS web traffic?",
      options = listOf(
        "TCP Port 22",
        "UDP Port 53",
        "TCP Port 443",
        "TCP Port 80"
      ),
      correctIndex = 2,
      explanation = "HTTPS operates over TCP 443. Port 80 is plaintext HTTP, port 22 is SSH, and UDP 53 is standard DNS."
    ),
    CyberQuizQuestion(
      id = "cs_q_05",
      number = 5,
      level = CyberLevel.BEGINNER,
      topicTag = "Cryptography",
      question = "Why is Base64 NOT considered encryption?",
      options = listOf(
        "Base64 requires a 256-bit RSA key",
        "Base64 only changes binary representation using a public reversible alphabet with zero secret key",
        "Base64 is slower than AES-GCM",
        "Base64 works exclusively on numbers"
      ),
      correctIndex = 1,
      explanation = "Base64 is deterministic encoding meant for safe text transport (e.g., email/JSON). Anyone can decode Base64 immediately without needing a secret key."
    ),
    CyberQuizQuestion(
      id = "cs_q_06",
      number = 6,
      level = CyberLevel.BEGINNER,
      topicTag = "Python Security",
      question = "Which Python standard-library module should be used to generate password-reset tokens and session secrets?",
      options = listOf(
        "random",
        "secrets",
        "math",
        "time"
      ),
      correctIndex = 1,
      explanation = "`secrets` wraps the OS cryptographically secure PRNG (`os.urandom`), unlike `random` (Mersenne Twister), whose outputs can be predicted."
    ),
    CyberQuizQuestion(
      id = "cs_q_07",
      number = 7,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "Password Storage",
      question = "What is the primary purpose of adding a unique cryptographic salt before hashing each user's password?",
      options = listOf(
        "To shorten passwords to 8 bytes",
        "To ensure identical passwords produce different hashes and defeat precomputed rainbow tables",
        "To allow admins to decrypt user passwords on request",
        "To bypass HTTPS requirements"
      ),
      correctIndex = 1,
      explanation = "Unique salts force an attacker to crack every single account individually rather than reusing precomputed tables or cracking identical passwords simultaneously. Password hashing remains one-way."
    ),
    CyberQuizQuestion(
      id = "cs_q_08",
      number = 8,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "AppSec",
      question = "Which defense completely stops SQL Injection in application database queries?",
      options = listOf(
        "Disabling database indexes",
        "Using parameterized queries / prepared statements for all untrusted values",
        "Removing spaces from user input with `.replace(\" \", \"\")`",
        "Encoding SQL queries with Base64"
      ),
      correctIndex = 1,
      explanation = "Prepared statements send SQL structure separately from bound data parameters so untrusted strings can never alter SQL syntax. String blocklists/stripping are easily bypassed."
    ),
    CyberQuizQuestion(
      id = "cs_q_09",
      number = 9,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "Linux Hardening",
      question = "Which `ufw` baseline policy implements secure default-deny posture for inbound traffic on a host?",
      options = listOf(
        "`ufw default allow incoming`",
        "`ufw default deny incoming` with explicit rules only for required ports",
        "`ufw disable`",
        "`ufw allow 1:65535/tcp`"
      ),
      correctIndex = 1,
      explanation = "Default-deny incoming blocks every port unless explicitly allowed, minimizing exposure if a new test daemon accidentally starts."
    ),
    CyberQuizQuestion(
      id = "cs_q_10",
      number = 10,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "Cryptography",
      question = "Why does AES-GCM provide stronger protection than plain AES-CBC?",
      options = listOf(
        "AES-GCM uses a 32-bit key",
        "AES-GCM is Authenticated Encryption (AEAD), delivering both confidentiality AND ciphertext tamper detection",
        "AES-GCM reuses the same nonce safely forever",
        "AES-GCM does not need a shared key"
      ),
      correctIndex = 1,
      explanation = "AEAD ciphers like AES-GCM produce an authentication tag verifying integrity and authenticity, preventing ciphertext malleability and padding-oracle attacks. Note: nonces must STILL never be reused."
    ),
    CyberQuizQuestion(
      id = "cs_q_11",
      number = 11,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "Networking",
      question = "In a TLS handshake, what proves that a server's public key genuinely belongs to `api.example.com`?",
      options = listOf(
        "The server's reverse DNS PTR record",
        "A valid X.509 certificate chain signed by a trusted Certificate Authority matching the domain SAN",
        "The client's MAC address",
        "HTTP `User-Agent` header"
      ),
      correctIndex = 1,
      explanation = "Clients validate the server's X.509 certificate chain back to a trusted root CA, check expiry, verify Subject Alternative Name (SAN), and check signature proof of private key possession."
    ),
    CyberQuizQuestion(
      id = "cs_q_12",
      number = 12,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "Web Security",
      question = "Which HTTP response header instructs browsers which script, style, and image origins are trusted to execute, curbing XSS impact?",
      options = listOf(
        "`Content-Security-Policy`",
        "`Cache-Control`",
        "`Accept-Encoding`",
        "`ETag`"
      ),
      correctIndex = 0,
      explanation = "Content Security Policy (CSP) restricts script sources and blocks unauthorized inline JavaScript, dramatically reducing impact even if an injection bug exists."
    ),
    CyberQuizQuestion(
      id = "cs_q_13",
      number = 13,
      level = CyberLevel.ADVANCED,
      topicTag = "Side Channels",
      question = "Why should HMAC signatures be verified with `hmac.compare_digest()` instead of `==`?",
      options = listOf(
        "`==` throws syntax errors on hex strings",
        "`compare_digest` executes in constant time regardless of mismatch position, preventing timing attacks",
        "`compare_digest` encrypts the HTTP response body",
        "`==` converts strings to UTF-16"
      ),
      correctIndex = 1,
      explanation = "Standard string `==` returns immediately at the first differing character, creating measurable microsecond timing differences across repeated requests."
    ),
    CyberQuizQuestion(
      id = "cs_q_14",
      number = 14,
      level = CyberLevel.ADVANCED,
      topicTag = "Architecture",
      question = "What core principle separates Zero Trust Networking from legacy perimeter security?",
      options = listOf(
        "Every internal office IP is automatically trusted forever",
        "Never trust based on network location alone; continuously verify identity, device posture, and least privilege per request",
        "Disable TLS inside corporate LANs",
        "Put all microservices in one flat subnet"
      ),
      correctIndex = 1,
      explanation = "Zero Trust assumes the internal network can be breached, enforcing mTLS, identity verification, and micro-segmentation on every service call."
    ),
    CyberQuizQuestion(
      id = "cs_q_15",
      number = 15,
      level = CyberLevel.ADVANCED,
      topicTag = "Linux Internals",
      question = "Which Linux kernel mechanism lets administrators confine an Nginx or custom service binary to strict allowed paths regardless of standard UNIX owner permissions?",
      options = listOf(
        "`cron`",
        "Mandatory Access Control (AppArmor / SELinux)",
        "`alias` in `.bashrc`",
        "`ping`"
      ),
      correctIndex = 1,
      explanation = "AppArmor and SELinux enforce kernel-level Mandatory Access Control policies per program profile, containing compromised daemons even if they run with elevated UIDs."
    ),
    CyberQuizQuestion(
      id = "cs_q_16",
      number = 16,
      level = CyberLevel.ADVANCED,
      topicTag = "Cloud & SSRF",
      question = "What makes SSRF (Server-Side Request Forgery) especially dangerous on cloud virtual machines?",
      options = listOf(
        "It increases CSS bundle size",
        "A vulnerable server can be tricked into fetching internal cloud metadata endpoints (`169.254.169.254`) or private admin APIs",
        "It disables local keyboard shortcuts",
        "It formats server SSDs immediately"
      ),
      correctIndex = 1,
      explanation = "Cloud metadata services expose temporary IAM credentials to processes running inside the VM. Enforcing URL allowlists, blocking link-local IPs, and enabling IMDSv2 mitigate SSRF."
    ),
    CyberQuizQuestion(
      id = "cs_q_17",
      number = 17,
      level = CyberLevel.ADVANCED,
      topicTag = "Incident Response",
      question = "During the Containment phase of an active security incident, why is isolating a host or snapshotting disk/memory preferred over immediately formatting it?",
      options = listOf(
        "Formatting is slower than backups",
        "Preserving volatile memory and logs maintains forensic evidence needed to find root cause and full blast radius",
        "Snaps automatically patch the codebase",
        "Antivirus works better after deleting logs"
      ),
      correctIndex = 1,
      explanation = "Wiping a system before forensic capture destroys logs, timelines, and entry indicators, leaving teams blind to whether other hosts remain affected."
    ),
    CyberQuizQuestion(
      id = "cs_q_18",
      number = 18,
      level = CyberLevel.ADVANCED,
      topicTag = "Supply Chain",
      question = "Which practice best protects a build pipeline against dependency confusion or tampered third-party packages?",
      options = listOf(
        "Running `pip install --upgrade *` blindly inside production containers",
        "Pinning exact dependency versions with cryptographic lockfile hashes, generating an SBOM, and auditing CVEs in CI",
        "Disabling TLS verification in package managers",
        "Copying vendor libraries via HTTP links"
      ),
      correctIndex = 1,
      explanation = "Hash-pinned lockfiles, private scoped registries, SBOM visibility, and CI vulnerability scanners (`pip-audit`, `trivy`) prevent unverified dependency substitutions."
    ),
    CyberQuizQuestion(
      id = "cs_q_19",
      number = 19,
      level = CyberLevel.BEGINNER,
      topicTag = "Malware",
      question = "Which static indicator helps analysts flag a potentially packed or obfuscated sample without executing it?",
      options = listOf(
        "Unusually high Shannon entropy near 7.5–8.0 paired with few readable strings",
        "A valid UTF-8 license header comment",
        "Small file permissions set to 0644",
        "Presence of standard newline characters"
      ),
      correctIndex = 0,
      explanation = "Encrypted or packed droppers approach maximum byte randomness (high Shannon entropy), whereas normal compiled code or plain scripts contain structured patterns."
    ),
    CyberQuizQuestion(
      id = "cs_q_20",
      number = 20,
      level = CyberLevel.BEGINNER,
      topicTag = "Firewall",
      question = "In stateful firewall management, what does an `ESTABLISHED,RELATED` rule allow?",
      options = listOf(
        "Any unsolicited inbound internet connection to all ports",
        "Return traffic belonging to already approved outbound or active sessions without opening static inbound ports",
        "Unauthenticated SSH root logins",
        "Bypassing TLS certificate verification"
      ),
      correctIndex = 1,
      explanation = "Stateful firewalls track active connection tables so legitimate response packets return safely while unsolicited inbound probes remain blocked."
    ),
    CyberQuizQuestion(
      id = "cs_q_21",
      number = 21,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "SIEM & Logs",
      question = "What primary advantage does a SIEM platform provide over reading isolated host log files manually?",
      options = listOf(
        "It replaces the operating system kernel",
        "Centralized log normalization, tamper-resistant retention, and cross-source alert correlation",
        "It disables user authentication",
        "It automatically fixes SQL Injection in source code"
      ),
      correctIndex = 1,
      explanation = "SIEMs aggregate logs from firewalls, identity providers, endpoints, and apps so analysts can correlate multi-stage attacks on one timeline."
    ),
    CyberQuizQuestion(
      id = "cs_q_22",
      number = 22,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "Ethical Hacking",
      question = "What separates authorized ethical security testing from illegal unauthorized intrusion?",
      options = listOf(
        "Using Python instead of Bash",
        "Explicit signed Rules of Engagement defining authorized targets, windows, and safe limits",
        "Running scans only after midnight",
        "Testing only IPv6 addresses"
      ),
      correctIndex = 1,
      explanation = "Written scope authorization from the asset owner is legally and ethically mandatory before performing security assessments."
    ),
    CyberQuizQuestion(
      id = "cs_q_23",
      number = 23,
      level = CyberLevel.INTERMEDIATE,
      topicTag = "Vulnerabilities",
      question = "When prioritizing patching using CVSS scores, which vulnerability demands the fastest emergency response?",
      options = listOf(
        "CVSS 9.8 Network-reachable unauthenticated Remote Code Execution on a public gateway",
        "CVSS 3.1 Physical-access-only info disclosure on an isolated test printer",
        "Informational TLS cipher recommendation with zero known exploit",
        "A cosmetic CSS alignment bug"
      ),
      correctIndex = 0,
      explanation = "Remote, unauthenticated, high-impact flaws exposed to the internet carry critical exploitation likelihood and highest business risk."
    ),
    CyberQuizQuestion(
      id = "cs_q_24",
      number = 24,
      level = CyberLevel.ADVANCED,
      topicTag = "Forensics",
      question = "According to the Digital Forensics Order of Volatility, which evidence source should be captured first during live triage?",
      options = listOf(
        "Offline archival tape backups",
        "CPU registers, volatile RAM, and active network socket tables before disk images",
        "Printed physical manuals",
        "Static PDF documentation"
      ),
      correctIndex = 1,
      explanation = "Memory-resident processes, decrypted keys, and open socket tables disappear immediately on power loss or reboot, so most-volatile state is captured first."
    )
  )

  val vivaQuestions: List<CyberQaItem> = listOf(
    CyberQaItem(
      id = "cs_viva_01",
      number = 1,
      level = CyberLevel.BEGINNER,
      category = "Fundamentals",
      question = "What is the CIA Triad? Give one technical control for each pillar.",
      answer = "Confidentiality keeps data private (AES-256 / TLS 1.3), Integrity prevents undetected alteration (SHA-256 checksums / HMAC), and Availability ensures authorized uptime (load balancers, rate limiting, and tested backups).",
      keyTakeaway = "Always connect each C-I-A pillar to a concrete engineering mechanism."
    ),
    CyberQaItem(
      id = "cs_viva_02",
      number = 2,
      level = CyberLevel.BEGINNER,
      category = "Identity",
      question = "Differentiate between Encoding, Hashing, and Encryption.",
      answer = "Encoding (Base64/URL-encode) transforms format without secrecy. Hashing (SHA-256/Argon2) produces a fixed one-way digest for integrity or password verification. Encryption (AES/RSA) transforms data reversibly using a secret key to protect confidentiality.",
      keyTakeaway = "Only Encryption is reversible secrecy; only Hashing is one-way."
    ),
    CyberQaItem(
      id = "cs_viva_03",
      number = 3,
      level = CyberLevel.BEGINNER,
      category = "Networking",
      question = "What happens during a TCP 3-way handshake, and what is a SYN flood?",
      answer = "The client sends SYN, the server replies SYN-ACK, and the client confirms ACK to allocate connection state. A SYN flood exhausts half-open connection queues with spoofed SYNs; SYN cookies mitigate this by deferring state allocation until the final ACK returns.",
      keyTakeaway = "Mention `net.ipv4.tcp_syncookies = 1` as the Linux defense."
    ),
    CyberQaItem(
      id = "cs_viva_04",
      number = 4,
      level = CyberLevel.BEGINNER,
      category = "Linux",
      question = "Explain `chmod 750 script.sh` vs `chmod 600 secret.key`.",
      answer = "`750` (`rwxr-x---`) gives the owner full read/write/execute, group read/execute, and others no access. `600` (`rw-------`) gives only the owner read/write, ideal for private keys and `.env` secrets.",
      keyTakeaway = "Never assign world-writable (`777`) permissions to production scripts or configs."
    ),
    CyberQaItem(
      id = "cs_viva_05",
      number = 5,
      level = CyberLevel.INTERMEDIATE,
      category = "Cryptography",
      question = "Why do TLS handshakes combine asymmetric and symmetric cryptography?",
      answer = "Asymmetric crypto (ECDHE/RSA/ECDSA) solves initial key exchange and identity verification without pre-shared secrets, then switches immediately to fast symmetric AEAD ciphers (AES-GCM/ChaCha20-Poly1305) for bulk payload encryption.",
      keyTakeaway = "Asymmetric = identity + session key agreement; Symmetric = bulk speed + Forward Secrecy via ECDHE."
    ),
    CyberQaItem(
      id = "cs_viva_06",
      number = 6,
      level = CyberLevel.INTERMEDIATE,
      category = "Application Security",
      question = "How does SQL Injection happen and how do parameterized queries stop it?",
      answer = "Concatenating raw user input into SQL lets quotes/keywords rewrite the query AST. Parameterized queries bind input values safely in separate protocol slots so the SQL engine treats them strictly as data.",
      keyTakeaway = "Sanitization/escaping alone is error-prone; bind parameters everywhere."
    ),
    CyberQaItem(
      id = "cs_viva_07",
      number = 7,
      level = CyberLevel.INTERMEDIATE,
      category = "Web Security",
      question = "What is the difference between XSS and CSRF?",
      answer = "XSS executes attacker-controlled JavaScript inside the victim's browser origin (bypassing Same-Origin Policy). CSRF abuses automatic browser cookies to forge unwanted state-changing requests on behalf of an authenticated user.",
      keyTakeaway = "Defend XSS with context-aware escaping + CSP; defend CSRF with `SameSite` cookies + anti-CSRF tokens."
    ),
    CyberQaItem(
      id = "cs_viva_08",
      number = 8,
      level = CyberLevel.INTERMEDIATE,
      category = "Linux",
      question = "Why is `PermitRootLogin no` paired with SSH keys in server hardening?",
      answer = "Disabling direct root SSH forces admins to log in with traceable individual accounts using Ed25519 keys, then escalate explicitly via scoped `sudo`—creating clear audit attribution and blocking automated root password guessing.",
      keyTakeaway = "Defense + accountability: individual SSH keys + `sudo` audit trails."
    ),
    CyberQaItem(
      id = "cs_viva_09",
      number = 9,
      level = CyberLevel.INTERMEDIATE,
      category = "Cryptography",
      question = "Why shouldn't SHA-256 alone be used to store user passwords?",
      answer = "SHA-256 is optimized for raw speed on GPUs, enabling billions of guesses per second, and unsalted hashes leak identical passwords. Use salted memory-hard KDFs like Argon2id or scrypt/bcrypt.",
      keyTakeaway = "Password KDFs intentionally maximize CPU/memory cost + per-user unique salt."
    ),
    CyberQaItem(
      id = "cs_viva_10",
      number = 10,
      level = CyberLevel.ADVANCED,
      category = "Operations",
      question = "Outline the 6 stages of the NIST/PICERL Incident Response lifecycle.",
      answer = "Preparation (playbooks, logging, backups), Identification (alert triage), Containment (isolate affected hosts/revoke tokens), Eradication (patch root cause), Recovery (verified restore & monitor), and Lessons Learned (postmortem improvements).",
      keyTakeaway = "Preserve evidence during Containment before wiping systems."
    ),
    CyberQaItem(
      id = "cs_viva_11",
      number = 11,
      level = CyberLevel.ADVANCED,
      category = "Linux Kernel",
      question = "What do Linux MAC systems like AppArmor/SELinux prevent that standard permissions miss?",
      answer = "Even if a web server process runs compromised as its service UID or root, MAC confines which exact paths, sockets, and kernel capabilities that binary is allowed to touch.",
      keyTakeaway = "DAC restricts users; MAC restricts individual processes/programs."
    ),
    CyberQaItem(
      id = "cs_viva_12",
      number = 12,
      level = CyberLevel.ADVANCED,
      category = "Python & DevSecOps",
      question = "Why are `eval()`, `pickle.loads()`, and `yaml.load()` dangerous on untrusted inputs?",
      answer = "They deserialize or evaluate arbitrary instructions embedded inside input streams, leading to Remote Code Execution (RCE). Use `json.loads()`, `ast.literal_eval()`, or `yaml.safe_load()` instead.",
      keyTakeaway = "Always parse untrusted payloads with data-only formats like JSON."
    )
  )

  val interviewQuestions: List<CyberQaItem> = listOf(
    CyberQaItem(
      id = "cs_int_01",
      number = 1,
      level = CyberLevel.BEGINNER,
      category = "AppSec Design",
      question = "Walk me through what happens securely when a user logs into a modern web app.",
      answer = "Over TLS 1.3, credentials hit a rate-limited endpoint. The backend verifies the password against an Argon2id salted hash, checks MFA/WebAuthn, issues a short-lived signed session cookie (`HttpOnly`, `Secure`, `SameSite=Lax`) or access/refresh tokens, and logs the event.",
      keyTakeaway = "Cover transport (TLS), verification (Argon2id + MFA), session flags, and audit logging."
    ),
    CyberQaItem(
      id = "cs_int_02",
      number = 2,
      level = CyberLevel.BEGINNER,
      category = "Threat Modeling",
      question = "If you could add only 3 controls to protect a brand-new Linux cloud VM, what would you pick?",
      answer = "1) Disable root password SSH and enforce Ed25519 keys, 2) Configure default-deny host firewall (UFW) allowing only necessary ports, 3) Enable automated security updates + centralized log/alert monitoring.",
      keyTakeaway = "Access control + minimal attack surface + patching/visibility."
    ),
    CyberQaItem(
      id = "cs_int_03",
      number = 3,
      level = CyberLevel.INTERMEDIATE,
      category = "Architecture",
      question = "Explain Defense-in-Depth with a real software engineering example.",
      answer = "Even if one layer fails, subsequent layers block damage: e.g., an API Gateway applies rate limits & WAF rules, the service verifies JWT auth & object ownership (IDOR check), SQL uses parameterized queries, and the database runs as a least-privilege role.",
      keyTakeaway = "Avoid single points of failure in security design."
    ),
    CyberQaItem(
      id = "cs_int_04",
      number = 4,
      level = CyberLevel.INTERMEDIATE,
      category = "Access Control",
      question = "What is IDOR (Broken Object Level Authorization) and how do you audit an entire codebase for it?",
      answer = "IDOR occurs when an API takes a resource ID (e.g., `/orders/912`) without verifying whether the caller owns it. Audit every controller endpoint by ensuring queries filter by `WHERE id = ? AND tenant_id = ?` and writing negative integration tests across two user accounts.",
      keyTakeaway = "Scope every database query by authenticated `user_id`/`tenant_id`."
    ),
    CyberQaItem(
      id = "cs_int_05",
      number = 5,
      level = CyberLevel.INTERMEDIATE,
      category = "Cryptography",
      question = "How does HMAC prevent tampering on webhooks, and what mistakes do developers make when verifying them?",
      answer = "The sender signs `HMAC-SHA256(secret, timestamp + \".\" + raw_body)`. Common mistakes include validating against re-serialized JSON instead of raw bytes, using `==` instead of constant-time `compare_digest`, and ignoring replay timestamps.",
      keyTakeaway = "Verify raw bytes, constant-time compare, AND enforce a strict timestamp window."
    ),
    CyberQaItem(
      id = "cs_int_06",
      number = 6,
      level = CyberLevel.INTERMEDIATE,
      category = "Network Defense",
      question = "A service works inside staging but fails TLS certificate verification in production. How do you debug safely?",
      answer = "Use `openssl s_client -connect host:443 -servername host -showcerts` to check missing intermediate CA certificates, expired dates, SNI mismatch, or hostname SAN mismatches rather than turning off certificate verification.",
      keyTakeaway = "Never bypass verification with `verify=False`—diagnose the chain with OpenSSL."
    ),
    CyberQaItem(
      id = "cs_int_07",
      number = 7,
      level = CyberLevel.INTERMEDIATE,
      category = "Web Security",
      question = "Why isn't `HttpOnly` alone enough against XSS, and why do we still enable it?",
      answer = "`HttpOnly` stops JavaScript from reading session cookies (`document.cookie`), protecting credentials from theft, though XSS can still trigger authenticated actions inside the victim tab. Combined with output encoding and strict CSP, cookie theft is greatly hardened.",
      keyTakeaway = "Explain both the strength (`document.cookie` blocked) and boundary (needs CSP + encoding)."
    ),
    CyberQaItem(
      id = "cs_int_08",
      number = 8,
      level = CyberLevel.ADVANCED,
      category = "Cloud & SSRF",
      question = "How would you design a URL preview / webhook fetcher service safely against SSRF?",
      answer = "Allow only HTTPS on port 443, disable HTTP redirects (or re-validate each hop), resolve DNS once and reject RFC1918/loopback/link-local (`169.254.169.254`) IPs, pin the socket to the validated IP, and run the fetcher in an egress-firewalled sandbox.",
      keyTakeaway = "Address DNS rebinding, redirects, metadata IPs, and network-level egress filtering."
    ),
    CyberQaItem(
      id = "cs_int_09",
      number = 9,
      level = CyberLevel.ADVANCED,
      category = "DevSecOps",
      question = "An AWS or Stripe API key was accidentally pushed to a public repo 3 minutes ago. Walk through your response.",
      answer = "First, immediately revoke/rotate the exposed key and audit provider access logs for unauthorized usage. Second, purge the secret from Git history (`git filter-repo`) and force-push. Third, add CI/pre-commit secret scanning and migrate secrets into managed secret stores.",
      keyTakeaway = "Revoke FIRST (minutes matter), then scrub history and prevent recurrence."
    ),
    CyberQaItem(
      id = "cs_int_10",
      number = 10,
      level = CyberLevel.ADVANCED,
      category = "SOC / Incident Response",
      question = "You notice unexpected outbound connections on port 4444 from a production container. What is your triage workflow?",
      answer = "Contain network egress or quarantine the pod (preserving state), capture process tree (`ps auxef`), open sockets (`ss -tpn`), container image digest, and entry logs. Identify the initial vulnerability, rebuild from a clean verified image with rotated credentials, and add egress policies.",
      keyTakeaway = "Do not mutate/restart compromised containers blindly before capturing forensic evidence."
    ),
    CyberQaItem(
      id = "cs_int_11",
      number = 11,
      level = CyberLevel.ADVANCED,
      category = "Supply Chain",
      question = "How do you secure CI/CD pipelines so compromised PRs cannot steal production deploy keys?",
      answer = "Restrict secret access on untrusted fork PRs, use short-lived OIDC federation instead of static long-lived cloud keys, pin third-party GitHub Actions to immutable commit SHAs, enforce branch protection + code owners, and generate signed build provenance.",
      keyTakeaway = "OIDC short-lived credentials + SHA-pinned CI steps eliminate static secret sprawl."
    ),
    CyberQaItem(
      id = "cs_int_12",
      number = 12,
      level = CyberLevel.ADVANCED,
      category = "Cryptography",
      question = "Explain Key Rotation and Envelope Encryption in cloud-scale systems.",
      answer = "Data is encrypted with fast Data Encryption Keys (DEKs), while those DEKs are wrapped by a Customer Master Key (KEK) inside Cloud KMS/HSM. Rotating the master KEK or re-wrapping DEKs protects against key compromise and cryptoperiod aging without re-encrypting petabytes at once.",
      keyTakeaway = "DEK encrypts data; KMS-backed KEK wraps DEK cleanly."
    ),
    CyberQaItem(
      id = "cs_int_13",
      number = 13,
      level = CyberLevel.BEGINNER,
      category = "Firewall",
      question = "Compare stateless packet filters against stateful firewalls and Next-Gen Application Firewalls.",
      answer = "Stateless ACLs inspect each packet header independently (source/dest IP & port). Stateful firewalls track TCP/UDP session tables to permit return traffic automatically. Application/NGFW firewalls inspect Layer-7 protocols and TLS metadata.",
      keyTakeaway = "Explain per-packet ACL vs session-table tracking vs L7 awareness."
    ),
    CyberQaItem(
      id = "cs_int_14",
      number = 14,
      level = CyberLevel.INTERMEDIATE,
      category = "Malware",
      question = "Differentiate Static vs Dynamic Malware Analysis in an isolated lab.",
      answer = "Static analysis inspects file hashes, PE/ELF headers, strings, and section entropy without running code. Dynamic analysis observes system calls, file writes, registry changes, and DNS/network requests inside an isolated snapshot VM.",
      keyTakeaway = "Static is fast and non-executing; Dynamic reveals runtime behavior safely."
    ),
    CyberQaItem(
      id = "cs_int_15",
      number = 15,
      level = CyberLevel.INTERMEDIATE,
      category = "SIEM",
      question = "How do you reduce false-positive alert fatigue in a SIEM correlation pipeline?",
      answer = "Normalize log schemas first, baseline normal business-hour volumes, correlate multiple weak signals (e.g. failed logins + impossible geo + blocked egress), maintain allowlists for scheduled scanners, and periodically tune noisy rules.",
      keyTakeaway = "Multi-signal correlation + baselining beats single-event threshold alerts."
    ),
    CyberQaItem(
      id = "cs_int_16",
      number = 16,
      level = CyberLevel.INTERMEDIATE,
      category = "Threat Detection",
      question = "Explain the difference between an Indicator of Compromise (IoC) and an Indicator of Attack (IoA).",
      answer = "An IoC is forensic evidence that an intrusion already occurred (malicious hash, C2 IP, suspicious registry key). An IoA focuses on live attacker intent and behavior chains (e.g., web worker spawning interactive shell).",
      keyTakeaway = "IoCs detect known artifacts; IoAs catch live attack behaviors."
    ),
    CyberQaItem(
      id = "cs_int_17",
      number = 17,
      level = CyberLevel.BEGINNER,
      category = "Linux Security",
      question = "How do `chmod 600`, `sudo` least privilege, and `AppArmor` complement one another on Linux servers?",
      answer = "`chmod 600` restricts sensitive files like SSH keys to the owner, scoped `sudo` logs and limits elevated admin commands per user, and AppArmor enforces Mandatory Access Control paths on running service daemons.",
      keyTakeaway = "Combine DAC file permissions, audited `sudo`, and MAC process confinement."
    ),
    CyberQaItem(
      id = "cs_int_18",
      number = 18,
      level = CyberLevel.INTERMEDIATE,
      category = "Ethical Hacking",
      question = "Walk through the standard phases of an authorized penetration test.",
      answer = "1) Pre-engagement & Rules of Engagement, 2) Passive/active reconnaissance within scope, 3) Vulnerability identification, 4) Controlled proof-of-concept validation without disruption, 5) Executive & technical remediation reporting + retest.",
      keyTakeaway = "Always emphasize scope authorization and actionable remediation validation."
    ),
    CyberQaItem(
      id = "cs_int_19",
      number = 19,
      level = CyberLevel.INTERMEDIATE,
      category = "Vulnerabilities",
      question = "What is the difference between a CVE, CVSS score, and CWE?",
      answer = "CWE classifies the underlying software weakness class (e.g. CWE-89 SQL Injection), CVE assigns a unique public ID to a specific disclosed flaw in a product, and CVSS quantifies its severity on a 0.0–10.0 scale.",
      keyTakeaway = "CWE = flaw class; CVE = specific tracked vulnerability; CVSS = severity metric."
    ),
    CyberQaItem(
      id = "cs_int_20",
      number = 20,
      level = CyberLevel.INTERMEDIATE,
      category = "Encryption",
      question = "Why is Perfect Forward Secrecy (ECDHE) critical for modern HTTPS traffic?",
      answer = "With static RSA key exchange, recording encrypted traffic today allows decryption later if the server's private key ever leaks. Ephemeral ECDHE generates unique per-session keys discarded after the connection closes.",
      keyTakeaway = "Past traffic stays safe even if the long-term server certificate key is compromised later."
    ),
    CyberQaItem(
      id = "cs_int_21",
      number = 21,
      level = CyberLevel.BEGINNER,
      category = "Authentication",
      question = "Compare MFA factors and explain why FIDO2/WebAuthn resists phishing better than SMS OTP.",
      answer = "SMS codes can be intercepted via SIM-swapping or typed into lookalike phishing pages. FIDO2/WebAuthn hardware/passkey assertions cryptographically bind the signature to the exact TLS origin domain.",
      keyTakeaway = "Origin-bound cryptographic passkeys prevent adversary-in-the-middle phishing."
    )
  )
}
