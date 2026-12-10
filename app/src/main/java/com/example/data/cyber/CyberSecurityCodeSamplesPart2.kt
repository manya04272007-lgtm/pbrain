package com.example.data.cyber

import com.example.model.CompilerLanguage
import com.example.model.CyberCodeSample
import com.example.model.CyberPracticeDifficulty

object CyberSecurityCodeSamplesPart2 {

  val multiLanguageSamples: List<CyberCodeSample> = listOf(
    // ---- C Security Samples (5) ----
    CyberCodeSample(
      id = "cs_code_c_password",
      title = "1. C Password Validation",
      domainCategory = "Password Security",
      language = CompilerLanguage.C,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Validate password length and character classes safely in C using bounded input and `<ctype.h>` helpers.",
      problemDescription = "Read a password safely via `fgets`, strip newline, verify minimum length (>= 12) and mixed uppercase/lowercase/digit/symbol classes.",
      starterSkeleton = """#include <ctype.h>
#include <stdio.h>
#include <string.h>

int main(void) {
    char pw[64] = {0};
    fgets(pw, sizeof(pw), stdin);
    // TODO: Check length >= 12 and character classes
    printf("Length=%zu\n", strlen(pw));
    return 0;
}
""",
      sourceCode = """#include <ctype.h>
#include <stdio.h>
#include <string.h>

int main(void) {
    char pw[64] = {0};
    if (fgets(pw, sizeof(pw), stdin) == NULL) {
        strcpy(pw, "Blue-Falcon-92!");
    }
    pw[strcspn(pw, "\r\n")] = '\0';
    size_t len = strlen(pw);
    int has_u = 0, has_l = 0, has_d = 0, has_s = 0;
    for (size_t i = 0; i < len; i++) {
        unsigned char c = (unsigned char)pw[i];
        if (isupper(c)) has_u = 1;
        else if (islower(c)) has_l = 1;
        else if (isdigit(c)) has_d = 1;
        else has_s = 1;
    }
    int classes = has_u + has_l + has_d + has_s;
    printf("Length=%zu | Classes=%d -> %s\n", len, classes,
           (len >= 12 && classes >= 3) ? "STRONG" : "WEAK_POLICY");
    return 0;
}
""",
      sampleInput = "Blue-Falcon-92!",
      expectedOutput = "Length=15 | Classes=4 -> STRONG",
      explanation = "Bounded `fgets` prevents buffer overflow while unsigned-char `<ctype.h>` checks verify password length and complexity cleanly."
    ),
    CyberCodeSample(
      id = "cs_code_c_validation",
      title = "2. C String Validation",
      domainCategory = "Web Application Security",
      language = CompilerLanguage.C,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Enforce strict alphanumeric allowlist validation and bounds checking on untrusted C strings.",
      problemDescription = "Validate a username safely in C using bounded `fgets`, length checks (3..20), and strict allowlist characters (`A-Za-z0-9_-`).",
      starterSkeleton = """#include <ctype.h>
#include <stdio.h>
#include <string.h>

int main(void) {
    char user[64] = {0};
    fgets(user, sizeof(user), stdin);
    // TODO: Reject chars outside [A-Za-z0-9_-]
    printf("Input=%s\n", user);
    return 0;
}
""",
      sourceCode = """#include <ctype.h>
#include <stdio.h>
#include <string.h>

int is_safe_username(const char *s) {
    size_t len = strlen(s);
    if (len < 3 || len > 20) return 0;
    for (size_t i = 0; i < len; i++) {
        unsigned char c = (unsigned char)s[i];
        if (!(isalnum(c) || c == '_' || c == '-')) return 0;
    }
    return 1;
}

int main(void) {
    char user[64] = {0};
    if (fgets(user, sizeof(user), stdin) == NULL) {
        strcpy(user, "sec_student01");
    }
    user[strcspn(user, "\r\n")] = '\0';
    printf("Input='%s' -> %s\n", user, is_safe_username(user) ? "VALID_ALLOWLIST" : "REJECTED_UNSAFE");
    return 0;
}
""",
      sampleInput = "sec_student01",
      expectedOutput = "Input='sec_student01' -> VALID_ALLOWLIST",
      explanation = "Bounded reads eliminate classic `gets`/`strcpy` stack overflows while allowlist character validation blocks command or SQL metacharacters."
    ),
    CyberCodeSample(
      id = "cs_code_c_auth",
      title = "3. C Basic Authentication Demo",
      domainCategory = "Authentication and Authorization",
      language = CompilerLanguage.C,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Implement constant-time XOR token comparison in C to avoid timing side-channel leaks.",
      problemDescription = "Compare an input credential against a target token in C without early exit so timing does not leak matching prefix bytes.",
      starterSkeleton = """#include <stdio.h>
#include <string.h>

int constant_time_equals(const char *a, const char *b) {
    // TODO: XOR all bytes without returning early on first mismatch
    return strcmp(a, b) == 0;
}

int main(void) {
    char input[64] = {0};
    fgets(input, sizeof(input), stdin);
    printf("Result=%d\n", constant_time_equals(input, "PBrain-Token-2025"));
    return 0;
}
""",
      sourceCode = """#include <stdio.h>
#include <string.h>

int constant_time_equals(const char *a, const char *b) {
    size_t len_a = strlen(a);
    size_t len_b = strlen(b);
    size_t max_len = len_a > len_b ? len_a : len_b;
    unsigned char diff = (len_a != len_b) ? 1 : 0;
    for (size_t i = 0; i < max_len; i++) {
        unsigned char ca = (i < len_a) ? (unsigned char)a[i] : 0;
        unsigned char cb = (i < len_b) ? (unsigned char)b[i] : 0;
        diff |= (ca ^ cb);
    }
    return diff == 0;
}

int main(void) {
    char input[64] = {0};
    if (fgets(input, sizeof(input), stdin) == NULL) {
        strcpy(input, "PBrain-Token-2025");
    }
    input[strcspn(input, "\r\n")] = '\0';
    const char *expected = "PBrain-Token-2025";
    if (constant_time_equals(input, expected)) {
        printf("AUTH_OK: Verified in constant time\n");
    } else {
        printf("AUTH_DENIED: Invalid credential\n");
    }
    return 0;
}
""",
      sampleInput = "PBrain-Token-2025",
      expectedOutput = "AUTH_OK: Verified in constant time",
      explanation = "Unlike `strcmp()` which stops at the first differing byte, accumulating XOR diffs across every index keeps comparison timing uniform."
    ),
    CyberCodeSample(
      id = "cs_code_c_files",
      title = "4. C File Handling Demonstration",
      domainCategory = "Linux Security",
      language = CompilerLanguage.C,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Safely write, flush, close, and read back an audit log entry inside a local temp file with strict null/error handling.",
      problemDescription = "Read an audit message from stdin, append it safely to `/tmp/pbrain_audit.log` checking `fopen` errors, then read back and count lines.",
      starterSkeleton = """#include <stdio.h>
#include <string.h>

int main(void) {
    FILE *fp = fopen("/tmp/pbrain_audit.log", "w");
    if (!fp) return 1;
    // TODO: Write sample audit line safely and read it back
    fclose(fp);
    return 0;
}
""",
      sourceCode = """#include <stdio.h>
#include <string.h>

int main(void) {
    const char *path = "/tmp/pbrain_audit.log";
    char event[128] = {0};
    if (fgets(event, sizeof(event), stdin) == NULL) {
        strcpy(event, "AUDIT: sshd PermitRootLogin=no verified");
    }
    event[strcspn(event, "\r\n")] = '\0';

    FILE *out = fopen(path, "w");
    if (out == NULL) {
        perror("fopen write failed");
        return 1;
    }
    fprintf(out, "%s\n", event);
    fclose(out);

    FILE *in = fopen(path, "r");
    if (in == NULL) {
        perror("fopen read failed");
        return 1;
    }
    char line[128] = {0};
    int count = 0;
    while (fgets(line, sizeof(line), in) != NULL) {
        line[strcspn(line, "\r\n")] = '\0';
        count++;
        printf("Readback[%d]: %s\n", count, line);
    }
    fclose(in);
    return 0;
}
""",
      sampleInput = "AUDIT: sshd PermitRootLogin=no verified",
      expectedOutput = "Readback[1]: AUDIT: sshd PermitRootLogin=no verified",
      explanation = "Checking `fopen` return pointers for `NULL`, closing handles explicitly, and bounding read buffers prevents resource leaks and file-handling crashes."
    ),
    CyberCodeSample(
      id = "cs_code_c_integrity",
      title = "5. C Hashing Concepts Demo",
      domainCategory = "Digital Forensics",
      language = CompilerLanguage.C,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Demonstrate avalanche sensitivity by computing an educational 32-bit FNV-1a checksum before and after a single-bit change.",
      problemDescription = "Compute an educational 32-bit FNV-1a checksum over input text in C, flip one bit in a copy, and show immediate mismatch.",
      starterSkeleton = """#include <stdint.h>
#include <stdio.h>

uint32_t fnv1a_32(const char *data) {
    uint32_t hash = 2166136261u;
    // TODO: Loop bytes, XOR and multiply by 16777619u
    return hash;
}

int main(void) {
    printf("0x%08X\n", fnv1a_32("PermitRootLogin no"));
    return 0;
}
""",
      sourceCode = """#include <stdint.h>
#include <stdio.h>
#include <string.h>

uint32_t fnv1a_32(const char *data) {
    uint32_t hash = 2166136261u;
    for (size_t i = 0; data[i] != '\0'; i++) {
        hash ^= (unsigned char)data[i];
        hash *= 16777619u;
    }
    return hash;
}

int main(void) {
    char buf[128] = {0};
    if (fgets(buf, sizeof(buf), stdin) == NULL) {
        strcpy(buf, "PermitRootLogin no");
    }
    buf[strcspn(buf, "\r\n")] = '\0';
    uint32_t orig = fnv1a_32(buf);
    printf("Original Checksum : 0x%08X\n", orig);
    char tampered[128];
    strncpy(tampered, buf, sizeof(tampered) - 1);
    tampered[sizeof(tampered) - 1] = '\0';
    if (strlen(tampered) > 0) tampered[0] ^= 0x01;
    uint32_t mod = fnv1a_32(tampered);
    printf("Tampered Checksum : 0x%08X (%s)\n", mod, orig == mod ? "MATCH" : "MISMATCH");
    return 0;
}
""",
      sampleInput = "PermitRootLogin no",
      expectedOutput = """Original Checksum : 0x...
Tampered Checksum : 0x... (MISMATCH)""",
      explanation = "Flipping a single bit changes the digest immediately. Production systems always use cryptographic hashes like SHA-256 instead of non-cryptographic checksums."
    ),

    // ---- Java Security Samples (4) ----
    CyberCodeSample(
      id = "cs_code_java_password",
      title = "1. Java Secure Password Validation",
      domainCategory = "Password Security",
      language = CompilerLanguage.JAVA,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Validate password length and character classes in Java using Character stream predicates.",
      problemDescription = "Read a password from stdin and enforce >= 12 characters with at least 3 distinct character classes (uppercase, lowercase, digit, symbol).",
      starterSkeleton = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String pw = sc.hasNextLine() ? sc.nextLine() : "";
        // TODO: Evaluate length and character diversity
        System.out.println("Len=" + pw.length());
    }
}
""",
      sourceCode = """import java.util.Scanner;

public class Main {
    static String checkPassword(String pw) {
        if (pw.length() < 12) return "WEAK (minimum 12 chars required)";
        boolean hasUpper = pw.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = pw.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = pw.chars().anyMatch(Character::isDigit);
        boolean hasSym = pw.chars().anyMatch(c -> !Character.isLetterOrDigit(c));
        int classes = (hasUpper ? 1 : 0) + (hasLower ? 1 : 0) + (hasDigit ? 1 : 0) + (hasSym ? 1 : 0);
        return classes >= 3 ? "STRONG (Policy Passed)" : "MODERATE (Add mixed classes)";
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String input = sc.hasNextLine() ? sc.nextLine().trim() : "Blue-Falcon-92!";
        if (input.isEmpty()) input = "Blue-Falcon-92!";
        System.out.println("Password Length=" + input.length() + " -> " + checkPassword(input));
    }
}
""",
      sampleInput = "Blue-Falcon-92!",
      expectedOutput = "Password Length=15 -> STRONG (Policy Passed)",
      explanation = "Enforcing a 12+ character minimum alongside multiple character classes dramatically resists dictionary and brute-force guessing."
    ),
    CyberCodeSample(
      id = "cs_code_java_input",
      title = "2. Java Input Validation",
      domainCategory = "Web Application Security",
      language = CompilerLanguage.JAVA,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Use strict anchored regular-expression allowlists in Java to neutralize SQLi/command injection payloads.",
      problemDescription = "Split comma-separated identifiers from stdin and test each against an allowlist `^[a-zA-Z0-9_-]{3,24}\$`, printing `ACCEPTED` or `BLOCKED_INVALID_CHARS`.",
      starterSkeleton = """import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {
    private static final Pattern SAFE_ID = Pattern.compile("^[a-zA-Z0-9_-]{3,24}${'$'}");

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";
        // TODO: Validate comma-separated tokens
        System.out.println("Input=" + line);
    }
}
""",
      sourceCode = """import java.util.Scanner;
import java.util.regex.Pattern;

public class Main {
    private static final Pattern SAFE_ID = Pattern.compile("^[a-zA-Z0-9_-]{3,24}${'$'}");

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine().trim() : "analyst_01,admin'; DROP TABLE--";
        String[] inputs = line.isEmpty() ? new String[]{"analyst_01", "admin'; DROP TABLE--"} : line.split(",");
        for (String raw : inputs) {
            String item = raw.trim();
            boolean valid = SAFE_ID.matcher(item).matches();
            System.out.println(item + " -> " + (valid ? "ACCEPTED" : "BLOCKED_INVALID_CHARS"));
        }
    }
}
""",
      sampleInput = "analyst_01,admin'; DROP TABLE--",
      expectedOutput = """analyst_01 -> ACCEPTED
admin'; DROP TABLE-- -> BLOCKED_INVALID_CHARS""",
      explanation = "Strict allowlist patterns block quotes, spaces, semicolons, and comment sequences before untrusted strings reach SQL or shell interpreters."
    ),
    CyberCodeSample(
      id = "cs_code_java_auth",
      title = "3. Java Authentication Demo",
      domainCategory = "Authentication and Authorization",
      language = CompilerLanguage.JAVA,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Hash credentials with SHA-256 and compare digests in constant time using `MessageDigest.isEqual`.",
      problemDescription = "Compute a SHA-256 digest of a sample credential in Java and verify it against a stored expected digest using `MessageDigest.isEqual`.",
      starterSkeleton = """import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String msg = sc.hasNextLine() ? sc.nextLine() : "PBrain-ZeroTrust-2025";
        // TODO: Hash with SHA-256 and compare with MessageDigest.isEqual
        System.out.println(msg);
    }
}
""",
      sourceCode = """import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String msg = sc.hasNextLine() ? sc.nextLine().trim() : "PBrain-ZeroTrust-2025";
        if (msg.isEmpty()) msg = "PBrain-ZeroTrust-2025";
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] enteredDigest = md.digest(msg.getBytes(StandardCharsets.UTF_8));
        byte[] storedDigest = MessageDigest.getInstance("SHA-256")
            .digest("PBrain-ZeroTrust-2025".getBytes(StandardCharsets.UTF_8));
        StringBuilder hex = new StringBuilder();
        for (byte b : enteredDigest) hex.append(String.format("%02x", b));
        boolean ok = MessageDigest.isEqual(enteredDigest, storedDigest);
        System.out.println("Digest : " + hex);
        System.out.println("Auth   : " + (ok ? "AUTHENTICATED (Constant-Time)" : "DENIED"));
    }
}
""",
      sampleInput = "PBrain-ZeroTrust-2025",
      expectedOutput = """Digest : ...
Auth   : AUTHENTICATED (Constant-Time)""",
      explanation = "`MessageDigest.isEqual()` performs constant-time array comparison in Java, avoiding timing side channels when checking tokens or hashes."
    ),
    CyberCodeSample(
      id = "cs_code_java_encryption",
      title = "4. Java Basic Encryption Concepts",
      domainCategory = "Cryptography",
      language = CompilerLanguage.JAVA,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Use Java `javax.crypto.Cipher` with AES/GCM/NoPadding and a random 12-byte IV to encrypt and decrypt plaintext securely.",
      problemDescription = "Generate a fresh 128-bit AES key and random GCM nonce in Java, encrypt stdin plaintext into Base64, and decrypt it back to confirm authenticated encryption.",
      starterSkeleton = """import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String text = sc.hasNextLine() ? sc.nextLine() : "Confidential-Payload";
        // TODO: Generate AES key, encrypt with AES/GCM/NoPadding, then decrypt
        System.out.println("Input: " + text);
    }
}
""",
      sourceCode = """import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Scanner;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        String text = sc.hasNextLine() ? sc.nextLine().trim() : "Confidential-Payload";
        if (text.isEmpty()) text = "Confidential-Payload";

        KeyGenerator kg = KeyGenerator.getInstance("AES");
        kg.init(128);
        SecretKey key = kg.generateKey();

        byte[] iv = new byte[12];
        new SecureRandom().nextBytes(iv);

        Cipher enc = Cipher.getInstance("AES/GCM/NoPadding");
        enc.init(Cipher.ENCRYPT_MODE, key, new GCMParameterSpec(128, iv));
        byte[] cipherBytes = enc.doFinal(text.getBytes(StandardCharsets.UTF_8));

        Cipher dec = Cipher.getInstance("AES/GCM/NoPadding");
        dec.init(Cipher.DECRYPT_MODE, key, new GCMParameterSpec(128, iv));
        String plain = new String(dec.doFinal(cipherBytes), StandardCharsets.UTF_8);

        System.out.println("Plaintext : " + text);
        System.out.println("AES-GCM   : " + Base64.getEncoder().encodeToString(cipherBytes));
        System.out.println("Decrypted : " + plain);
    }
}
""",
      sampleInput = "Confidential-Payload",
      expectedOutput = """Plaintext : Confidential-Payload
AES-GCM   : ...
Decrypted : Confidential-Payload""",
      explanation = "AES-GCM provides Authenticated Encryption with Associated Data (AEAD), guaranteeing both secrecy and ciphertext tamper detection in Java."
    ),

    // ---- Bash Security Samples (4) ----
    CyberCodeSample(
      id = "cs_code_bash_secinfo",
      title = "1. Bash Linux Security Information",
      domainCategory = "Linux Security",
      language = CompilerLanguage.BASH,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Audit key Linux host security posture settings (`id`, `umask`, PATH dot-directory check, and `/etc/passwd` UID-0 accounts).",
      problemDescription = "Inspect the execution environment using safe read-only Bash checks: non-root privilege verification, file-creation `umask`, and unsafe current-directory `.` entries in `PATH`.",
      starterSkeleton = """#!/bin/bash
echo "=== Linux Security Posture ==="
# TODO: Check UID != 0, umask, and PATH safety
echo "User: $(whoami)"
""",
      sourceCode = """#!/bin/bash
echo "=== PBrain Linux Security Posture Check ==="
uid=${'$'}(id -u)
echo "Privilege Check : UID=${'$'}uid (${'$'}([ "${'$'}uid" -eq 0 ] && echo 'WARNING: Running as root' || echo 'OK: Non-root user'))"
echo "Default Umask   : ${'$'}(umask)"
if [[ ":${'$'}PATH:" == *":.:"* || ":${'$'}PATH:" == *"::"* ]]; then
  echo "PATH Safety     : WARNING (relative '.' directory in PATH)"
else
  echo "PATH Safety     : OK (no relative '.' entry)"
fi
echo "UID-0 Accounts  : ${'$'}(awk -F: '${'$'}3 == 0 {print ${'$'}1}' /etc/passwd 2>/dev/null | tr '\\n' ' ')"
""",
      sampleInput = "",
      expectedOutput = """=== PBrain Linux Security Posture Check ===
Privilege Check : UID=... (OK: Non-root user)
Default Umask   : ...
PATH Safety     : OK (no relative '.' entry)
UID-0 Accounts  : root """,
      explanation = "Quick security posture scripts catch overly permissive `umask`, unintended root execution, risky `.` entries in `PATH`, and unauthorized UID-0 accounts."
    ),
    CyberCodeSample(
      id = "cs_code_bash_perms",
      title = "2. Bash File Permission Checker",
      domainCategory = "Linux Security",
      language = CompilerLanguage.BASH,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Parse `<mode> <path>` permission manifests in Bash to catch `777` world-writable scripts and exposed secrets.",
      problemDescription = "Audit sample `<mode> <path>` lines from stdin to flag insecure `777` executables and `.ssh`/`.env` files not locked down to `600`.",
      starterSkeleton = """#!/bin/bash
while read -r mode path; do
  [ -z "${'$'}mode" ] && continue
  # TODO: Flag 777 scripts and non-600 secrets
  echo "${'$'}mode ${'$'}path"
done
""",
      sourceCode = """#!/bin/bash
rows="${'$'}(cat)"
if [ -z "${'$'}rows" ]; then
  rows="600 /home/student/.ssh/id_ed25519
777 /opt/deploy/backup.sh
644 /etc/app/.env
750 /usr/local/bin/audit.sh"
fi

while read -r mode path; do
  [ -z "${'$'}mode" ] && continue
  if [ "${'$'}mode" = "777" ]; then
    echo "CRITICAL | ${'$'}mode | ${'$'}path -> World-writable! Fix with chmod 750"
  elif [[ "${'$'}path" == *".ssh/"* || "${'$'}path" == *".env"* ]] && [ "${'$'}mode" != "600" ]; then
    echo "HIGH     | ${'$'}mode | ${'$'}path -> Secret file overly readable! Fix with chmod 600"
  else
    echo "OK       | ${'$'}mode | ${'$'}path"
  fi
done <<< "${'$'}rows"
""",
      sampleInput = "600 /home/student/.ssh/id_ed25519\n777 /opt/deploy/backup.sh\n644 /etc/app/.env\n750 /usr/local/bin/audit.sh",
      expectedOutput = """OK       | 600 | /home/student/.ssh/id_ed25519
CRITICAL | 777 | /opt/deploy/backup.sh -> World-writable! Fix with chmod 750
HIGH     | 644 | /etc/app/.env -> Secret file overly readable! Fix with chmod 600
OK       | 750 | /usr/local/bin/audit.sh""",
      explanation = "Automated permission auditing enforces `0600` on private keys and `.env` secrets while removing dangerous `0777` world-writable scripts."
    ),
    CyberCodeSample(
      id = "cs_code_bash_logs",
      title = "3. Bash Log File Analysis",
      domainCategory = "Log Analysis",
      language = CompilerLanguage.BASH,
      difficulty = CyberPracticeDifficulty.MEDIUM,
      learningObjective = "Use UNIX pipeline utilities (`grep`, `awk`, `sort`, `uniq -c`) to triage offending IPs in auth logs.",
      problemDescription = "Read sample auth log lines from stdin and tally repeat `FAILED` source IPs ranked highest-first.",
      starterSkeleton = """#!/bin/bash
input="${'$'}(cat)"
# TODO: Filter FAILED lines, extract last field IP, count and sort descending
echo "${'$'}input"
""",
      sourceCode = """#!/bin/bash
input="${'$'}(cat)"
if [ -z "${'$'}input" ]; then
  input="FAILED root from 198.51.100.77
FAILED root from 198.51.100.77
ACCEPTED deploy from 203.0.113.5
FAILED admin from 198.51.100.77"
fi

echo "=== Offending IPs (Sample Auth Log) ==="
echo "${'$'}input" | grep "FAILED" | awk '{print ${'$'}NF}' | sort | uniq -c | sort -nr
""",
      sampleInput = "FAILED root from 198.51.100.77\nFAILED root from 198.51.100.77\nACCEPTED deploy from 203.0.113.5",
      expectedOutput = """=== Offending IPs (Sample Auth Log) ===
      2 198.51.100.77""",
      explanation = "Chaining `grep | awk | sort | uniq -c | sort -nr` is a classic Linux SOC triage pipeline for surfacing noisy attacker IPs rapidly."
    ),
    CyberCodeSample(
      id = "cs_code_bash_sysinfo",
      title = "4. Bash System Info Reporting",
      domainCategory = "Incident Response",
      language = CompilerLanguage.BASH,
      difficulty = CyberPracticeDifficulty.EASY,
      learningObjective = "Generate a non-destructive system inventory report using `uname`, `whoami`, `uptime`, and `BASH_VERSION`.",
      problemDescription = "Collect basic read-only host kernel, architecture, user identity, and shell telemetry for baseline reporting.",
      starterSkeleton = """#!/bin/bash
echo "=== Host Baseline ==="
# TODO: Print uname, whoami, and shell version
""",
      sourceCode = """#!/bin/bash
echo "=== PBrain System Info Security Baseline ==="
echo "Kernel   : ${'$'}(uname -sr)"
echo "Arch     : ${'$'}(uname -m)"
echo "User     : ${'$'}(whoami) (UID=${'$'}(id -u))"
echo "Shell    : ${'$'}BASH_VERSION"
echo "Status   : Read-only inventory complete"
""",
      sampleInput = "",
      expectedOutput = """=== PBrain System Info Security Baseline ===
Kernel   : Linux ...
Arch     : ...
User     : ...
Shell    : ...
Status   : Read-only inventory complete""",
      explanation = "Baseline host reporting documents exact OS kernel version, CPU architecture, user identity, and execution shell cleanly during audits."
    )
  )

  val allSamples: List<CyberCodeSample> =
    CyberSecurityCodeSamplesPart1.pythonSamples + multiLanguageSamples
}
