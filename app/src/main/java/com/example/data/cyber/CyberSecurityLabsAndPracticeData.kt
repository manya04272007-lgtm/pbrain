package com.example.data.cyber

import com.example.model.CyberLevel
import com.example.model.CyberPracticeChallenge
import com.example.model.CyberPythonLab

object CyberSecurityLabsAndPracticeData {

  val pythonLabs: List<CyberPythonLab> =
    CyberSecurityPythonLabsCoreData.labs + CyberSecurityPythonLabsAdvancedData.labs

  val practiceChallenges: List<CyberPracticeChallenge> = listOf(
    CyberPracticeChallenge(
      id = "cs_prac_01",
      number = 1,
      title = "Spot the Root Cause in Auth Logs",
      level = CyberLevel.BEGINNER,
      scenarioType = "Log Triage Drill",
      scenarioPrompt = "You are reviewing `/var/log/auth.log` after alerts fired. What defensive action directly stops this noise without disrupting legitimate key-based deployers?",
      artifactSnippet = """May 12 03:12:01 web-01 sshd[8821]: Failed password for root from 198.51.100.77 port 41102 ssh2
May 12 03:12:03 web-01 sshd[8823]: Failed password for root from 198.51.100.77 port 41109 ssh2
May 12 03:12:18 web-01 sshd[8840]: Accepted publickey for ci-deploy from 203.0.113.5 port 50211 ssh2""",
      options = listOf(
        "Disable SSH completely on port 22",
        "Set `PermitRootLogin no` + `PasswordAuthentication no` and enable Fail2ban / UFW rate limiting",
        "Delete `/var/log/auth.log` to reduce disk I/O",
        "Add `root` user password to `/etc/environment`"
      ),
      correctIndex = 1,
      remediationExplanation = "Legitimate deployment uses `Accepted publickey` for `ci-deploy`. Enforcing key-only SSH and disabling root login stops password guessing immediately while keeping deploy access intact."
    ),
    CyberPracticeChallenge(
      id = "cs_prac_02",
      number = 2,
      title = "Harden Database Network Exposure",
      level = CyberLevel.BEGINNER,
      scenarioType = "Firewall & Binding Drill",
      scenarioPrompt = "Running `ss -tulpn` on an API server shows PostgreSQL listening on `0.0.0.0:5432` even though only the local Node API uses it. What is the best defensive fix?",
      artifactSnippet = """Netid State  Local Address:Port   Process
tcp   LISTEN 0.0.0.0:443        users:(("nginx",pid=912))
tcp   LISTEN 0.0.0.0:5432       users:(("postgres",pid=1140))""",
      options = listOf(
        "Bind PostgreSQL `listen_addresses` to `127.0.0.1` and block external port 5432 in UFW",
        "Change PostgreSQL port from 5432 to 5433 and leave `0.0.0.0`",
        "Allow incoming `0.0.0.0/0` in UFW on port 5432 for convenience",
        "Disable TLS inside PostgreSQL"
      ),
      correctIndex = 0,
      remediationExplanation = "Binding internal datastores to `127.0.0.1` (or a private VPC interface) AND blocking port 5432 at the host firewall enforces layered defense-in-depth."
    ),
    CyberPracticeChallenge(
      id = "cs_prac_03",
      number = 3,
      title = "Fix Unsafe Password Storage",
      level = CyberLevel.BEGINNER,
      scenarioType = "Code Review Drill",
      scenarioPrompt = "During a secure code review, you find the registration function below. What is the critical flaw and proper fix?",
      artifactSnippet = """fun storePassword(password: String): String {
    val digest = MessageDigest.getInstance("MD5").digest(password.toByteArray())
    return digest.joinToString("") { "%02x".format(it) }
}""",
      options = listOf(
        "Replace MD5 with Base64 encoding",
        "Use a slow memory-hard salted KDF like Argon2id (or bcrypt) with a unique per-user random salt",
        "Use AES-ECB with a static hardcoded key",
        "Truncate passwords to 8 characters before hashing"
      ),
      correctIndex = 1,
      remediationExplanation = "MD5 is fast, broken, and unsalted—identical passwords hash identically and crack at billions of guesses/sec. Argon2id with unique salts resists GPU/rainbow-table cracking."
    ),
    CyberPracticeChallenge(
      id = "cs_prac_04",
      number = 4,
      title = "Remediate Broken Object Level Authorization (IDOR)",
      level = CyberLevel.INTERMEDIATE,
      scenarioType = "AppSec Defense Drill",
      scenarioPrompt = "An endpoint fetches student grade reports via `/api/reports?studentId=1042` after verifying a valid JWT. Any logged-in user can change `studentId` to view peers' grades. How do you fix it?",
      artifactSnippet = """@GetMapping("/api/reports")
fun getReport(@RequestParam studentId: Long, auth: JwtAuth): Report {
    return reportRepo.findByStudentId(studentId)
}""",
      options = listOf(
        "Use base64-encoded student IDs in the URL instead of integers",
        "Enforce server-side ownership/role check (`studentId == auth.userId || auth.hasRole(\"FACULTY\")`) before returning data",
        "Move `studentId` from query string into a JSON POST body",
        "Hide the other student IDs in the Android client dropdown"
      ),
      correctIndex = 1,
      remediationExplanation = "Encoding IDs or changing HTTP methods is security by obscurity. Only server-side authorization validating the authenticated caller's ownership stops IDOR."
    ),
    CyberPracticeChallenge(
      id = "cs_prac_05",
      number = 5,
      title = "Repair Overly Permissive Private Key Permissions",
      level = CyberLevel.INTERMEDIATE,
      scenarioType = "Linux Hardening Drill",
      scenarioPrompt = "SSH refuses to use a backup deployment key with the warning `UNPROTECTED PRIVATE KEY FILE!`. Inspect the output below and pick the correct permission fix.",
      artifactSnippet = """-rwxrwxrwx 1 deploy deploy 464 May 14 11:02 /home/deploy/.ssh/id_ed25519""",
      options = listOf(
        "`chmod 755 /home/deploy/.ssh/id_ed25519`",
        "`chmod 600 /home/deploy/.ssh/id_ed25519` (owner read/write only)",
        "`chmod 644 /home/deploy/.ssh/id_ed25519`",
        "`chown nobody:nogroup /home/deploy/.ssh/id_ed25519`"
      ),
      correctIndex = 1,
      remediationExplanation = "Private SSH keys must never be readable by group or others. Setting `0600` (`-rw-------`) satisfies OpenSSH strict permission checks."
    ),
    CyberPracticeChallenge(
      id = "cs_prac_06",
      number = 6,
      title = "Eliminate Timing Side-Channel in Token Check",
      level = CyberLevel.INTERMEDIATE,
      scenarioType = "Cryptography Review Drill",
      scenarioPrompt = "An internal microservice validates an HMAC signature header using standard string equality `==`. Why is this dangerous and how should it be updated?",
      artifactSnippet = """if provided_sig == expected_sig:
    process_payout()""",
      options = listOf(
        "Standard `==` short-circuits on the first mismatched byte; replace with `hmac.compare_digest(provided_sig, expected_sig)`",
        "Convert both strings to lowercase before `==`",
        "Compute the MD5 hash of `expected_sig` and compare with `==`",
        "Add `time.sleep(0.01)` only when `provided_sig` is shorter"
      ),
      correctIndex = 0,
      remediationExplanation = "Constant-time comparison (`hmac.compare_digest` / `MessageDigest.isEqual`) compares all bytes in uniform time so attackers cannot statistically deduce signature prefixes byte-by-byte."
    ),
    CyberPracticeChallenge(
      id = "cs_prac_07",
      number = 7,
      title = "Prevent Secret Leakage in Git & CI Logs",
      level = CyberLevel.ADVANCED,
      scenarioType = "DevSecOps Drill",
      scenarioPrompt = "An engineer accidentally committed a live API token into a feature branch and pushed it to GitHub, then pushed a second commit deleting the key. Is the repository safe now?",
      artifactSnippet = """commit a81f30c: Remove API key from config.py
commit 39b1d4e: Add payment gateway key for quick test""",
      options = listOf(
        "Yes, because HEAD no longer contains the key",
        "No—Git history retains `39b1d4e`; immediately revoke & rotate the exposed key, purge history (`git filter-repo`), and enable secret scanning",
        "Yes, if the repository visibility is switched from private to public",
        "Just rename the variable in the next commit"
      ),
      correctIndex = 1,
      remediationExplanation = "Once pushed, assume any secret in Git history or CI logs is compromised. Rotation/revocation is mandatory first, followed by history rewrite and pre-commit secret scanning."
    ),
    CyberPracticeChallenge(
      id = "cs_prac_08",
      number = 8,
      title = "Harden TLS Termination Policy",
      level = CyberLevel.ADVANCED,
      scenarioType = "Network Defense Drill",
      scenarioPrompt = "A TLS scanner flags your reverse proxy for supporting TLS 1.0 and CBC cipher suites without forward secrecy. Which configuration achieves modern security?",
      artifactSnippet = """ssl_protocols TLSv1 TLSv1.1 TLSv1.2;
ssl_ciphers HIGH:!aNULL:!MD5;""",
      options = listOf(
        "Enable only `TLSv1.2` (with ECDHE + AES-GCM/ChaCha20) and `TLSv1.3`, add HSTS header",
        "Downgrade to SSLv3 for legacy browser compatibility",
        "Disable HTTPS and use HTTP with Base64 payload encoding",
        "Allow self-signed expired certificates for production users"
      ),
      correctIndex = 0,
      remediationExplanation = "TLS 1.0 and 1.1 are deprecated and vulnerable to protocol-level attacks (BEAST/POODLE). Enforcing TLS 1.2+ with AEAD + ECDHE (Forward Secrecy) and TLS 1.3 protects traffic confidentiality."
    )
  )
}
