package com.example.data.cyber

import com.example.model.CyberCryptoConcept
import com.example.model.CyberLevel
import com.example.model.CyberLinuxGuide
import com.example.model.CyberNetworkTopic

object CyberSecuritySystemsAndCryptoData {

  val linuxSecurityGuides: List<CyberLinuxGuide> = listOf(
    CyberLinuxGuide(
      id = "cs_lx_01",
      title = "File Permissions & SUID Auditing",
      area = "Filesystem Access",
      level = CyberLevel.BEGINNER,
      summary = "POSIX permissions (owner/group/others + rwx bits) prevent ordinary processes from reading secrets or modifying system binaries. Auditing SUID binaries ensures no unexpected program elevates privileges.",
      safeCommands = listOf(
        "chmod 600 ~/.ssh/id_ed25519",
        "chmod 700 ~/.ssh",
        "find /usr/bin -perm -4000 -ls 2>/dev/null"
      ),
      sampleOutput = """-rw------- 1 dev dev  411 May 10 09:14 /home/dev/.ssh/id_ed25519
drwx------ 2 dev dev 4096 May 10 09:14 /home/dev/.ssh""",
      hardeningChecklist = listOf(
        "Never use `chmod 777` on application directories or config files.",
        "Keep private keys `0600` and config secrets owned by dedicated service accounts.",
        "Audit world-writable directories (`find / -xdev -type d -perm -0002 ! -perm -1000`)."
      )
    ),
    CyberLinuxGuide(
      id = "cs_lx_02",
      title = "OpenSSH Server Hardening",
      area = "Remote Access",
      level = CyberLevel.BEGINNER,
      summary = "SSH is the primary remote management plane for Linux servers. Disabling root password logins and enforcing Ed25519 SSH keys drastically reduces brute-force risk.",
      safeCommands = listOf(
        "sudo sshd -T | grep -E 'permitrootlogin|passwordauthentication|pubkeyauthentication'",
        "ssh-keygen -t ed25519 -C \"admin@pbrain-lab\""
      ),
      sampleOutput = """permitrootlogin no
passwordauthentication no
pubkeyauthentication yes""",
      hardeningChecklist = listOf(
        "Set `PermitRootLogin no` and `PasswordAuthentication no` in `/etc/ssh/sshd_config`.",
        "Validate config syntax with `sudo sshd -t` before reloading sshd.",
        "Restrict allowed users via `AllowUsers deploy_user`."
      )
    ),
    CyberLinuxGuide(
      id = "cs_lx_03",
      title = "Host Firewalling with UFW & nftables",
      area = "Network Filtering",
      level = CyberLevel.INTERMEDIATE,
      summary = "Host firewalls enforce defense-in-depth directly on the Linux kernel Netfilter stack, dropping unexpected inbound connections even if a daemon binds `0.0.0.0`.",
      safeCommands = listOf(
        "sudo ufw default deny incoming",
        "sudo ufw default allow outgoing",
        "sudo ufw limit 22/tcp && sudo ufw allow 443/tcp",
        "sudo nft list ruleset"
      ),
      sampleOutput = """Rule added (v6)
Firewall is active and enabled on system startup""",
      hardeningChecklist = listOf(
        "Verify listening sockets via `ss -tulpn` and close unneeded daemons.",
        "Bind internal databases (`postgres`, `redis`) to `127.0.0.1` or private VPN interfaces."
      )
    ),
    CyberLinuxGuide(
      id = "cs_lx_04",
      title = "Sudo Least Privilege & Command Scoping",
      area = "Privilege Escalation Control",
      level = CyberLevel.INTERMEDIATE,
      summary = "Instead of granting unrestricted `ALL=(ALL) ALL` sudo access, scope automation users to exact binary paths and validate edits safely with `visudo`.",
      safeCommands = listOf(
        "sudo -l",
        "sudo visudo -cf /etc/sudoers"
      ),
      sampleOutput = """/etc/sudoers: parsed OK
User ci_deploy may run the following commands:
    (root) NOPASSWD: /bin/systemctl restart app.service""",
      hardeningChecklist = listOf(
        "Always edit sudoers with `visudo` so syntax errors cannot lock out admin recovery.",
        "Never grant `NOPASSWD` to editors (`vim`, `less`) or package managers without strict scoping."
      )
    ),
    CyberLinuxGuide(
      id = "cs_lx_05",
      title = "Systemd Service Sandboxing",
      area = "Process Isolation",
      level = CyberLevel.ADVANCED,
      summary = "Modern `systemd` units support kernel-enforced sandboxing directives that isolate daemons even if the application itself has a flaw.",
      safeCommands = listOf(
        "systemd-analyze security app.service",
        "systemctl show app.service -p ProtectSystem,PrivateTmp,NoNewPrivileges"
      ),
      sampleOutput = """ProtectSystem=strict
PrivateTmp=yes
NoNewPrivileges=yes
Overall exposure level for app.service: 1.8 SAFE""",
      hardeningChecklist = listOf(
        "Enable `NoNewPrivileges=yes`, `PrivateTmp=yes`, and `ProtectSystem=strict` on custom services.",
        "Verify non-root `User=` and `Group=` inside the `[Service]` section."
      )
    ),
    CyberLinuxGuide(
      id = "cs_lx_06",
      title = "Kernel Sysctl & MAC (AppArmor / SELinux)",
      area = "Kernel & MAC",
      level = CyberLevel.ADVANCED,
      summary = "Mandatory Access Control restricts what files and sockets each binary can touch, while `sysctl` hardens TCP/IP stack parameters like SYN cookies and ASLR.",
      safeCommands = listOf(
        "sysctl kernel.randomize_va_space net.ipv4.tcp_syncookies",
        "sudo aa-status"
      ),
      sampleOutput = """kernel.randomize_va_space = 2
net.ipv4.tcp_syncookies = 1
apparmor module is loaded. 24 profiles are in enforce mode.""",
      hardeningChecklist = listOf(
        "Keep ASLR (`kernel.randomize_va_space = 2`) and TCP SYN cookies enabled.",
        "Keep AppArmor/SELinux profiles in enforce mode rather than disabling MAC globally."
      )
    ),
    CyberLinuxGuide(
      id = "cs_lx_07",
      title = "Security Log Auditing & Automated Patching",
      area = "Monitoring & Patching",
      level = CyberLevel.INTERMEDIATE,
      summary = "Promptly applying security updates closes known vulnerabilities, while `journalctl` and `auditd` expose failed logins and privilege changes.",
      safeCommands = listOf(
        "journalctl -u ssh -n 20 --no-pager",
        "sudo unattended-upgrades --dry-run --debug"
      ),
      sampleOutput = """May 10 10:12:04 host sshd[2410]: Accepted publickey for admin from 198.51.100.12 port 51920 ssh2
May 10 10:15:11 host sshd[2501]: Connection closed by invalid user test 203.0.113.45 [preauth]""",
      hardeningChecklist = listOf(
        "Enable automatic unattended security upgrades for OS packages.",
        "Forward `/var/log/auth.log` and systemd journal events to central log retention."
      )
    )
  )

  val networkingTopics: List<CyberNetworkTopic> = listOf(
    CyberNetworkTopic(
      id = "cs_net_01",
      title = "OSI vs TCP/IP Layers & Security Mapping",
      protocolOrLayer = "Layers 1–7 Architecture",
      keyPorts = "L3 IP • L4 TCP/UDP • L7 HTTP/DNS",
      level = CyberLevel.BEGINNER,
      explanation = "Understanding protocol layers tells you where each defense operates: L3 routers/ACLs filter IPs, L4 stateful firewalls inspect TCP/UDP ports, and L7 WAFs inspect HTTP payloads.",
      inspectionExample = "L3 IP Header (Src/Dst IP) -> L4 TCP Header (Src/Dst Port, SYN/ACK) -> L7 TLS + HTTP Request.",
      defensiveControls = listOf(
        "Enforce L3/L4 security groups before traffic ever reaches L7 application servers.",
        "Terminate TLS securely at L7 proxies while keeping backend hops encrypted."
      )
    ),
    CyberNetworkTopic(
      id = "cs_net_02",
      title = "Ports, Protocols & Attack Surface Reduction",
      protocolOrLayer = "TCP / UDP Service Ports",
      keyPorts = "22 SSH • 53 DNS • 443 HTTPS • 5432 PG",
      level = CyberLevel.BEGINNER,
      explanation = "Every listening TCP/UDP port represents an active parser exposed to the network. Closing unused ports and recognizing standard vs dangerous legacy ports (21 FTP, 23 Telnet) prevents trivial exposure.",
      inspectionExample = "ss -tulpn  # Lists every listening TCP/UDP socket and owning PID.",
      defensiveControls = listOf(
        "Replace unencrypted Telnet (23), FTP (21), and HTTP (80) with SSH (22), SFTP, and HTTPS (443).",
        "Never expose database ports (3306, 5432, 6379, 27017) directly to the public internet."
      )
    ),
    CyberNetworkTopic(
      id = "cs_net_03",
      title = "TCP 3-Way Handshake & SYN Flood Defense",
      protocolOrLayer = "Transport Layer (TCP)",
      keyPorts = "SYN -> SYN-ACK -> ACK",
      level = CyberLevel.BEGINNER,
      explanation = "TCP establishes reliable sessions via SYN, SYN-ACK, ACK. Exhausting half-open connection queues is mitigated at scale with kernel SYN cookies and edge rate limiting.",
      inspectionExample = "Client [SYN seq=100] -> Server [SYN-ACK seq=500 ack=101] -> Client [ACK ack=501].",
      defensiveControls = listOf(
        "Enable `net.ipv4.tcp_syncookies = 1` on Linux servers.",
        "Apply stateful connection limits and anycast edge scrubbing for volumetric traffic."
      )
    ),
    CyberNetworkTopic(
      id = "cs_net_04",
      title = "HTTPS & TLS 1.3 Handshake Security",
      protocolOrLayer = "Transport Security (TLS 1.3)",
      keyPorts = "443 HTTPS • AEAD Ciphers",
      level = CyberLevel.INTERMEDIATE,
      explanation = "TLS 1.3 provides confidentiality, server authenticity via X.509 certificates, and integrity in a fast 1-RTT handshake while guaranteeing forward secrecy (ephemeral ECDHE keys).",
      inspectionExample = "ClientHello (KeyShare) -> ServerHello + Encrypted Certificate + Verify -> Application Data (AES-GCM/ChaCha20).",
      defensiveControls = listOf(
        "Disable TLS 1.0/1.1 and enforce TLS 1.2+ with AEAD suites only.",
        "Enable HSTS (`Strict-Transport-Security: max-age=31536000; includeSubDomains`)."
      )
    ),
    CyberNetworkTopic(
      id = "cs_net_05",
      title = "DNS Security, DNSSEC & Split-Horizon",
      protocolOrLayer = "Application / Name Resolution",
      keyPorts = "53 UDP/TCP • 853 DoT • 443 DoH",
      level = CyberLevel.INTERMEDIATE,
      explanation = "DNS translates domains to IP addresses. Because classic DNS is unencrypted, DNSSEC adds cryptographic signatures to records while DoH/DoT encrypts resolver transport.",
      inspectionExample = "dig +dnssec example.org A  # Verifies RRSIG cryptographic signature chain.",
      defensiveControls = listOf(
        "Enable DNSSEC on authoritative domains and enable DNS query logging for threat hunting.",
        "Lock down registrar accounts with hardware MFA and registrar lock."
      )
    ),
    CyberNetworkTopic(
      id = "cs_net_06",
      title = "CIDR Subnetting & VPC Segmentation",
      protocolOrLayer = "Network Layer (IPv4/IPv6 CIDR)",
      keyPorts = "Public DMZ vs Private App/DB Subnets",
      level = CyberLevel.INTERMEDIATE,
      explanation = "CIDR masks (`/24` = 256 addresses, `/28` = 16 addresses) partition networks into isolated trust zones so public load balancers cannot bypass security groups into private databases.",
      inspectionExample = "10.0.1.0/24 (Public Edge) -> 10.0.2.0/24 (App Tier) -> 10.0.3.0/24 (Private DB Tier, no public route).",
      defensiveControls = listOf(
        "Place databases in private subnets with no Internet Gateway route.",
        "Enforce explicit ingress/egress allowlists between subnet tiers."
      )
    ),
    CyberNetworkTopic(
      id = "cs_net_07",
      title = "Firewalls, IDS/IPS & Lateral Movement Control",
      protocolOrLayer = "Perimeter & East-West Defense",
      keyPorts = "Stateful Inspection + Signatures",
      level = CyberLevel.ADVANCED,
      explanation = "Stateful firewalls track connection state, IDS raises alerts on suspicious signatures/anomalies, and IPS actively blocks matched traffic inline.",
      inspectionExample = "Suricata alert: `[ET POLICY] Suspicious Outbound Connection to Unapproved Egress Port`.",
      defensiveControls = listOf(
        "Restrict outbound egress traffic too—blocking unapproved outbound ports limits data exfiltration.",
        "Monitor east-west server traffic to detect lateral movement early."
      )
    )
  )

  val cryptoConcepts: List<CyberCryptoConcept> = listOf(
    CyberCryptoConcept(
      id = "cs_cry_01",
      title = "Cryptographic Hash Functions (SHA-256 / SHA-3)",
      category = "Hashing & Integrity",
      level = CyberLevel.BEGINNER,
      summary = "One-way deterministic mathematical digests producing a fixed-size output. Changing 1 bit flips ~50% of output bits (avalanche effect), making collision and preimage recovery infeasible.",
      strengths = listOf(
        "Deterministic integrity check for files, git commits, and software releases.",
        "SHA-256 and SHA-512 remain collision-resistant standards."
      ),
      pitfallsToAvoid = listOf(
        "Never use MD5 or SHA-1 for security integrity or digital signatures.",
        "Never use raw SHA-256 without unique per-user salts & slow work factors for passwords."
      ),
      sampleUsage = "sha256(\"pbrain\") = f38... (fixed 256-bit / 64 hex chars)"
    ),
    CyberCryptoConcept(
      id = "cs_cry_02",
      title = "Password Hashing: Argon2id & bcrypt",
      category = "Credential Storage",
      level = CyberLevel.BEGINNER,
      summary = "Passwords require intentionally slow, salted, memory-hard KDFs like Argon2id (or bcrypt) to defeat offline GPU brute-force guessing even if a database leaks.",
      strengths = listOf(
        "Unique random 16+ byte salt per user prevents rainbow-table precomputation.",
        "Memory-hard cost parameters make hardware-accelerated guessing costly."
      ),
      pitfallsToAvoid = listOf(
        "Storing plaintext passwords or reversible AES-encrypted passwords when hashing is required.",
        "Reusing a single static salt across all user accounts."
      ),
      sampleUsage = "\$argon2id\$v=19\$m=65536,t=3,p=4\$<random_salt>\$<derived_hash>"
    ),
    CyberCryptoConcept(
      id = "cs_cry_03",
      title = "Symmetric Encryption (AES-256-GCM & Nonces)",
      category = "Confidentiality + Integrity",
      level = CyberLevel.INTERMEDIATE,
      summary = "Symmetric AEAD ciphers use a shared secret key plus a unique nonce/IV to guarantee both confidentiality and ciphertext tamper detection in one fast primitive.",
      strengths = listOf(
        "AEAD (`AES-GCM`, `ChaCha20-Poly1305`) rejects modified ciphertexts automatically.",
        "Hardware AES-NI accelerates throughput to gigabytes per second."
      ),
      pitfallsToAvoid = listOf(
        "Never use AES-ECB mode (leaks visual data patterns).",
        "Never reuse a nonce/IV with the same AES-GCM key—catastrophically breaks confidentiality and auth tag."
      ),
      sampleUsage = "Ciphertext + 128-bit GCM Auth Tag encrypted under fresh 96-bit CSPRNG nonce."
    ),
    CyberCryptoConcept(
      id = "cs_cry_04",
      title = "Asymmetric Crypto: RSA, ECDSA & Ed25519",
      category = "Key Exchange & Signatures",
      level = CyberLevel.INTERMEDIATE,
      summary = "Public-key pairs separate a shareable public key (encrypt or verify) from a guarded private key (decrypt or sign), enabling trust across untrusted networks.",
      strengths = listOf(
        "Solves key distribution without prior shared secrets.",
        "Ed25519 offers compact 256-bit keys and fast, side-channel-resistant signatures."
      ),
      pitfallsToAvoid = listOf(
        "Avoid RSA keys below 2048 bits or textbook RSA without OAEP/PSS padding.",
        "Never reuse ECDSA nonces (`k`); deterministic RFC 6979 or Ed25519 prevents private key recovery."
      ),
      sampleUsage = "Hybrid encryption: ECDHE/RSA negotiates ephemeral AES-GCM session key."
    ),
    CyberCryptoConcept(
      id = "cs_cry_05",
      title = "HMAC & Digital Signatures vs Plain Hashes",
      category = "Message Authentication",
      level = CyberLevel.INTERMEDIATE,
      summary = "A plain SHA-256 digest can be recomputed by anyone; HMAC mixes a shared secret key (`hmac.compare_digest`) so only key holders can forge valid tags, while digital signatures add public verifiability.",
      strengths = listOf(
        "Standard for webhook verification (GitHub, Stripe) and API request signing.",
        "Constant-time comparison defeats timing side-channel attacks."
      ),
      pitfallsToAvoid = listOf(
        "Comparing HMAC signatures with `==` instead of `hmac.compare_digest` / `MessageDigest.isEqual`.",
        "Using `SHA256(secret + message)` directly (vulnerable to length-extension attacks vs HMAC)."
      ),
      sampleUsage = "hmac.new(secret_key, payload, hashlib.sha256).hexdigest()"
    ),
    CyberCryptoConcept(
      id = "cs_cry_06",
      title = "PKI, X.509 Trust Chains & Key Rotation",
      category = "Key Lifecycle",
      level = CyberLevel.ADVANCED,
      summary = "Public Key Infrastructure binds domain/service identities to public keys via signed Certificate Authority (CA) chains, OCSP/CRL revocation, and scheduled key rotation.",
      strengths = listOf(
        "Automates renewal cleanly via ACME (Let's Encrypt) to prevent expired-cert outages.",
        "Envelope encryption rotates data encryption keys (DEKs) under hardware KMS root keys."
      ),
      pitfallsToAvoid = listOf(
        "Disabling TLS hostname or certificate verification (`verify=False`) in client code.",
        "Keeping static encryption keys indefinitely without rotation metadata."
      ),
      sampleUsage = "Root CA (offline) -> Intermediate CA -> Leaf Server X.509 Cert (90-day lifetime)."
    )
  )
}
