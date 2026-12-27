// PBrain 3D Learning Lab — Authentic Three.js WebGL Bridge + Exact Bilingual Catalog (EN / ಕನ್ನಡ)
const PBrain3D = (() => {
  const SCENES = [
    {
      id: "computer_lab",
      number: 1,
      badge: "Hardware & System",
      accent: "#2563EB",
      titleEn: "3D Computer Lab",
      titleKn: "3D ಕಂಪ್ಯೂಟರ್ ಲ್ಯಾಬ್",
      shortDescEn: "Explore CPU cooler, RAM, GPU, NVMe SSD, monitor & live data bus inside a cutaway workstation.",
      shortDescKn: "ಕಟ್-ಅವೇ ಕಂಪ್ಯೂಟರ್ ಒಳಗಿನ CPU ಫ್ಯಾನ್, RAM, GPU, SSD ಮತ್ತು ಮಾನಿಟರ್ ಡೇಟಾ ಹರಿವನ್ನು ನೋಡಿ.",
      explainEn: "A computer works like a fast team: the CPU solves instructions, RAM holds active workspace data, the GPU draws graphics, and glowing bus cables carry signals between hardware parts and the monitor.",
      explainKn: "ಕಂಪ್ಯೂಟರ್ ಒಂದು ವೇಗದ ತಂಡದಂತೆ ಕೆಲಸ ಮಾಡುತ್ತದೆ: CPU ಸೂಚನೆಗಳನ್ನು ಲೆಕ್ಕಹಾಕುತ್ತದೆ, RAM ತಾತ್ಕಾಲಿಕ ಡೇಟಾವನ್ನು ಹಿಡಿದಿಡುತ್ತದೆ, GPU ಚಿತ್ರಗಳನ್ನು ರಚಿಸುತ್ತದೆ ಮತ್ತು ಹೊಳೆಯುವ ಬಸ್ ಕೇಬಲ್‌ಗಳು ಮಾಹಿತಿಯನ್ನು ಮಾನಿಟರ್‌ಗೆ ತಲುಪಿಸುತ್ತವೆ.",
      takeawaysEn: [
        "Spinning CPU & GPU fans remove heat while processing instructions.",
        "RAM sits close to the CPU for ultra-fast temporary read/write access.",
        "Use 'Exploded Cutaway' to separate internal hardware layers cleanly."
      ],
      takeawaysKn: [
        "ತಿರುಗುವ CPU ಮತ್ತು GPU ಫ್ಯಾನ್‌ಗಳು ಯಂತ್ರವನ್ನು ತಂಪಾಗಿರಿಸುತ್ತವೆ.",
        "ವೇಗದ ಡೇಟಾ ಪ್ರವೇಶಕ್ಕಾಗಿ RAM ಯಾವಾಗೂ CPU ಹತ್ತಿರವಿರುತ್ತದೆ.",
        "'Exploded Cutaway' ಒತ್ತಿ ಒಳಗಿನ ಭಾಗಗಳನ್ನು ಬೇರ್ಪಡಿಸಿ ನೋಡಿ."
      ],
      presets: [
        { index: 0, labelEn: "Full Lab", labelKn: "ಸಂಪೂರ್ಣ ಲ್ಯಾಬ್" },
        { index: 1, labelEn: "CPU & RAM", labelKn: "CPU ಮತ್ತು RAM" },
        { index: 2, labelEn: "Monitor & Keys", labelKn: "ಮಾನಿಟರ್" }
      ],
      actions: [
        { id: "toggle_exploded", labelEn: "Exploded Cutaway", labelKn: "ಭಾಗಗಳನ್ನು ಬೇರ್ಪಡಿಸಿ" },
        { id: "pulse_bus", labelEn: "Boost Bus Speed", labelKn: "ಬಸ್ ವೇಗ ಹೆಚ್ಚಿಸಿ" }
      ]
    },
    {
      id: "programming_viz",
      number: 2,
      badge: "Compiler & Stack",
      accent: "#7C3AED",
      titleEn: "3D Programming Visualization",
      titleKn: "3D ಪ್ರೋಗ್ರಾಮಿಂಗ್ ದೃಶ್ಯೀಕರಣ",
      shortDescEn: "Watch source code compile through AST gears into animated Call Stack frames & CPU ALU execution.",
      shortDescKn: "ಸೋರ್ಸ್ ಕೋಡ್ ಕಂಪೈಲರ್ ಗೇರ್‌ಗಳ ಮೂಲಕ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್ ಮತ್ತು CPU ALU ನಲ್ಲಿ ಹೇಗೆ ರನ್ ಆಗುತ್ತದೆ ನೋಡಿ.",
      explainEn: "When you run a program, the compiler checks your source code (spinning AST gears), creates memory frames on the Call Stack for each loop or function, and sends instructions to the CPU ALU core to compute the answer.",
      explainKn: "ನೀವು ಪ್ರೋಗ್ರಾಂ ರನ್ ಮಾಡಿದಾಗ, ಕಂಪೈಲರ್ ಕೋಡ್ ಅನ್ನು ಪರಿಶೀಲಿಸುತ್ತದೆ (ತಿರುಗುವ ಗೇರ್‌ಗಳು), ಪ್ರತಿ ಫಂಕ್ಷನ್‌ಗೆ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್‌ನಲ್ಲಿ ಮೆಮೊರಿ ಬ್ಲಾಕ್ ರಚಿಸುತ್ತದೆ ಮತ್ತು ಅಂತಿಮ ಉತ್ತರಕ್ಕಾಗಿ CPU ALU ಕೋರ್‌ಗೆ ಕಳುಹಿಸುತ್ತದೆ.",
      takeawaysEn: [
        "Source code is parsed into tokens and syntax trees before execution.",
        "Stack frames push upward as functions/variables become active.",
        "The ALU core executes arithmetic and logic operations step by step."
      ],
      takeawaysKn: [
        "ರನ್ ಆಗುವ ಮೊದಲು ಕೋಡ್ ಅನ್ನು ಟೋಕನ್ ಮತ್ತು ಸಿಂಟ್ಯಾಕ್ಸ್ ಟ್ರೀ ಆಗಿ ಪರಿವರ್ತಿಸಲಾಗುತ್ತದೆ.",
        "ಫಂಕ್ಷನ್ ಚಾಲನೆಯಲ್ಲಿದ್ದಾಗ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್ ಬ್ಲಾಕ್‌ಗಳು ಮೇಲಕ್ಕೆ ಸೇರುತ್ತವೆ.",
        "ALU ಕೋರ್ ಗಣಿತ ಮತ್ತು ತರ್ಕದ ಲೆಕ್ಕಾಚಾರಗಳನ್ನು ಹಂತ ಹಂತವಾಗಿ ಮಾಡುತ್ತದೆ."
      ],
      presets: [
        { index: 0, labelEn: "Full Pipeline", labelKn: "ಸಂಪೂರ್ಣ ಹರಿವು" },
        { index: 1, labelEn: "Call Stack", labelKn: "ಕಾಲ್ ಸ್ಟ್ಯಾಕ್" },
        { index: 2, labelEn: "CPU ALU Core", labelKn: "CPU ALU ಕೋರ್" }
      ],
      actions: [
        { id: "step_speed", labelEn: "Execution Speed", labelKn: "ವೇಗ ಬದಲಿಸಿ" },
        { id: "pulse_stack", labelEn: "Expand Stack", labelKn: "ಸ್ಟ್ಯಾಕ್ ವಿಸ್ತರಿಸಿ" }
      ]
    },
    {
      id: "ai_ml",
      number: 3,
      badge: "Neural Nets & Loss",
      accent: "#4F46E5",
      titleEn: "3D AI & Machine Learning",
      titleKn: "3D AI ಮತ್ತು ಮೆಷಿನ್ ಲರ್ನಿಂಗ್",
      shortDescEn: "Interactive 4-layer Neural Network with forward/backprop signals & 3D Gradient Descent valley.",
      shortDescKn: "ನ್ಯೂರಲ್ ನೆಟ್‌ವರ್ಕ್ ಪದರಗಳು, ಸಿಗ್ನಲ್ ಹರಿವು ಮತ್ತು 3D ಗ್ರೇಡಿಯಂಟ್ ಡಿಸೆಂಟ್ ಇಳಿಜಾರನ್ನು ಅನುಭವಿಸಿ.",
      explainEn: "A neural network learns in layers: Input neurons receive features, Hidden layers detect patterns through weighted connections, and Output neurons predict an answer. Meanwhile, Gradient Descent rolls downhill on the loss surface to reduce errors.",
      explainKn: "ನ್ಯೂರಲ್ ನೆಟ್‌ವರ್ಕ್ ಪದರಗಳಲ್ಲಿ ಕಲಿಯುತ್ತದೆ: ಇನ್‌ಪುಟ್ ಪದರ ಮಾಹಿತಿಯನ್ನು ಪಡೆಯುತ್ತದೆ, ಹಿಡನ್ ಪದರಗಳು ಮಾದರಿಗಳನ್ನು ಗುರುತಿಸುತ್ತವೆ ಮತ್ತು ಔಟ್‌ಪುಟ್ ಪದರ ಉತ್ತರ ನೀಡುತ್ತದೆ. ಕೆಳಗಿನ ಬಾಲ್ ತಪ್ಪುಗಳನ್ನು ಕಡಿಮೆ ಮಾಡಲು ಇಳಿಜಾರಿನ ಕಡೆಗೆ ಉರುಳುತ್ತದೆ.",
      takeawaysEn: [
        "Forward pass sends signals left-to-right from Input to Output.",
        "Backpropagation sends error corrections right-to-left to update weights.",
        "The red sphere illustrates Gradient Descent finding minimum loss."
      ],
      takeawaysKn: [
        "ಫಾರ್ವರ್ಡ್ ಪಾಸ್ ಸಿಗ್ನಲ್‌ಗಳನ್ನು ಎಡದಿಂದ ಬಲಕ್ಕೆ ಕಳುಹಿಸುತ್ತದೆ.",
        "ಬ್ಯಾಕ್‌ಪ್ರೊಪಗೇಷನ್ ತಪ್ಪುಗಳನ್ನು ಸರಿಪಡಿಸಲು ಬಲದಿಂದ ಎಡಕ್ಕೆ ಸಿಗ್ನಲ್ ಕಳುಹಿಸುತ್ತದೆ.",
        "ಕೆಂಪು ಚೆಂಡು ಕನಿಷ್ಠ ದೋಷ (Minimum Loss) ಹುಡುಕುವ ವಿಧಾನವನ್ನು ತೋರಿಸುತ್ತದೆ."
      ],
      presets: [
        { index: 0, labelEn: "Full Network", labelKn: "ಸಂಪೂರ್ಣ ನೆಟ್‌ವರ್ಕ್" },
        { index: 1, labelEn: "Hidden Layers", labelKn: "ಹಿಡನ್ ಪದರಗಳು" },
        { index: 2, labelEn: "Loss Terrain", labelKn: "ಲಾಸ್ ಭೂಪ್ರದೇಶ" }
      ],
      actions: [
        { id: "toggle_backprop", labelEn: "Toggle Backprop", labelKn: "ಬ್ಯಾಕ್‌ಪ್ರೊಪ್ ಬದಲಿಸಿ" }
      ]
    },
    {
      id: "cyber_security",
      number: 4,
      badge: "Firewall & AES Vault",
      accent: "#059669",
      titleEn: "3D Cyber Security",
      titleKn: "3D ಸೈಬರ್ ಸೆಕ್ಯುರಿಟಿ",
      shortDescEn: "Watch the Zero-Trust Firewall block red threat packets while AES-256 cipher rings protect safe data.",
      shortDescKn: "ಫೈರ್‌ವಾಲ್ ಕೆಂಪು ದಾಳಿ ಪ್ಯಾಕೆಟ್‌ಗಳನ್ನು ತಡೆಯುವುದನ್ನು ಮತ್ತು AES-256 ಎನ್‌ಕ್ರಿಪ್ಶನ್ ಸುರಕ್ಷಿತ ಡೇಟಾವನ್ನು ರಕ್ಷಿಸುವುದನ್ನು ನೋಡಿ.",
      explainEn: "Incoming internet traffic contains both safe requests (green cubes) and malicious threats (red spikes). The Firewall scanner inspects and deflects attacks, while rotating AES-256 cipher rings encrypt valid data before it reaches the protected server.",
      explainKn: "ಇಂಟರ್ನೆಟ್‌ನಿಂದ ಬರುವ ಟ್ರಾಫಿಕ್‌ನಲ್ಲಿ ಸುರಕ್ಷಿತ ಡೇಟಾ (ಹಸಿರು) ಮತ್ತು ಅಪಾಯಕಾರಿ ದಾಳಿಗಳು (ಕೆಂಪು) ಇರುತ್ತವೆ. ಫೈರ್‌ವಾಲ್ ದಾಳಿಗಳನ್ನು ತಡೆಯುತ್ತದೆ ಮತ್ತು AES-256 ಎನ್‌ಕ್ರಿಪ್ಶನ್ ಉಂಗುರಗಳು ಸುರಕ್ಷಿತ ಡೇಟಾವನ್ನು ಸರ್ವರ್‌ಗೆ ರಕ್ಷಿಸಿ ಕಳುಹಿಸುತ್ತವೆ.",
      takeawaysEn: [
        "Firewalls filter traffic by rules before packets enter private networks.",
        "Red threat packets are deflected at the scanning barrier.",
        "AES-256 encryption scrambles valid data in transit to prevent snooping."
      ],
      takeawaysKn: [
        "ಫೈರ್‌ವಾಲ್ ನಿಯಮಗಳ ಆಧಾರದ ಮೇಲೆ ಅಪಾಯಕಾರಿ ಟ್ರಾಫಿಕ್ ಅನ್ನು ಒಳಗೆ ಬಿಡುವುದಿಲ್ಲ.",
        "ಕೆಂಪು ದಾಳಿ ಪ್ಯಾಕೆಟ್‌ಗಳು ಶೀಲ್ಡ್ ಬಳಿ ತಡೆಯಲ್ಪಡುತ್ತವೆ.",
        "AES-256 ಎನ್‌ಕ್ರಿಪ್ಶನ್ ಡೇಟಾವನ್ನು ಗೌಪ್ಯ ಕೋಡ್ ಆಗಿ ಪರಿವರ್ತಿಸುತ್ತದೆ."
      ],
      presets: [
        { index: 0, labelEn: "Full Perimeter", labelKn: "ಸಂಪೂರ್ಣ ಭದ್ರತೆ" },
        { index: 1, labelEn: "Firewall Shield", labelKn: "ಫೈರ್‌ವಾಲ್ ಶೀಲ್ಡ್" },
        { index: 2, labelEn: "AES & Server", labelKn: "AES ಮತ್ತು ಸರ್ವರ್" }
      ],
      actions: [
        { id: "toggle_attack", labelEn: "Simulate Threat Surge", labelKn: "ದಾಳಿ ಪರೀಕ್ಷಿಸಿ" }
      ]
    },
    {
      id: "networking",
      number: 5,
      badge: "Routing & TCP/IP",
      accent: "#0284C7",
      titleEn: "3D Networking",
      titleKn: "3D ನೆಟ್‌ವರ್ಕಿಂಗ್",
      shortDescEn: "Visualize Client requests, DNS lookup, Core Router switching, and Cloud Server packet delivery.",
      shortDescKn: "ಕ್ಲೈಂಟ್ ವಿನಂತಿ, DNS ಹುಡುಕಾಟ, ಕೋರ್ ರೂಟರ್ ಮತ್ತು ಕ್ಲೌಡ್ ಸರ್ವರ್ ನಡುವಿನ ಪ್ಯಾಕೆಟ್ ಸಂಚಾರವನ್ನು ನೋಡಿ.",
      explainEn: "Every website visit travels in tiny packets. Your Client laptop asks the DNS tower to translate the domain name into an IP address, then the Core Router forwards encrypted packets across fiber links to the Cloud Server and returns the response.",
      explainKn: "ನೀವು ವೆಬ್‌ಸೈಟ್ ತೆರೆದಾಗ ಡೇಟಾ ಸಣ್ಣ ಪ್ಯಾಕೆಟ್‌ಗಳಾಗಿ ಚಲಿಸುತ್ತದೆ. ಕ್ಲೈಂಟ್ ಲ್ಯಾಪ್‌ಟಾಪ್ DNS ಟವರ್‌ನಿಂದ ವಿಳಾಸ ಪಡೆಯುತ್ತದೆ ಮತ್ತು ಕೋರ್ ರೂಟರ್ ಫೈಬರ್ ಕೇಬಲ್ ಮೂಲಕ ಕ್ಲೌಡ್ ಸರ್ವರ್‌ಗೆ ಪ್ಯಾಕೆಟ್‌ಗಳನ್ನು ತಲುಪಿಸುತ್ತದೆ.",
      takeawaysEn: [
        "DNS translates human domain names into machine IP addresses.",
        "Routers choose optimal paths between client subnets and servers.",
        "Bidirectional packets represent TCP requests and acknowledgments."
      ],
      takeawaysKn: [
        "DNS ಡೊಮೇನ್ ಹೆಸರನ್ನು IP ವಿಳಾಸವಾಗಿ ಅನುವಾದಿಸುತ್ತದೆ.",
        "ರೂಟರ್ ಪ್ಯಾಕೆಟ್‌ಗಳಿಗೆ ಸರಿಯಾದ ನೆಟ್‌ವರ್ಕ್ ದಾರಿಯನ್ನು ತೋರಿಸುತ್ತದೆ.",
        "ಎರಡೂ ದಿಕ್ಕಿನಲ್ಲಿ ಚಲಿಸುವ ಪ್ಯಾಕೆಟ್‌ಗಳು TCP ವಿನಂತಿ ಮತ್ತು ಉತ್ತರವನ್ನು ತೋರಿಸುತ್ತವೆ."
      ],
      presets: [
        { index: 0, labelEn: "Full Topology", labelKn: "ಸಂಪೂರ್ಣ ಜಾಲ" },
        { index: 1, labelEn: "Core Router", labelKn: "ಕೋರ್ ರೂಟರ್" },
        { index: 2, labelEn: "Cloud Cluster", labelKn: "ಕ್ಲೌಡ್ ಸರ್ವರ್" }
      ],
      actions: [
        { id: "toggle_handshake", labelEn: "Boost TCP Flow", labelKn: "TCP ವೇಗ ಹೆಚ್ಚಿಸಿ" }
      ]
    },
    {
      id: "dsa_viz",
      number: 6,
      badge: "Trees & Sorting",
      accent: "#D97706",
      titleEn: "3D DSA Visualization",
      titleKn: "3D DSA ದೃಶ್ಯೀಕರಣ",
      shortDescEn: "Follow an In-Order traversal beacon across a 3D Binary Search Tree alongside animated sorting bars.",
      shortDescKn: "3D ಬೈನರಿ ಸರ್ಚ್ ಟ್ರೀ ಟ್ರಾವರ್ಸಲ್ ಮತ್ತು ಅನಿಮೇಟೆಡ್ ಸಾರ್ಟಿಂಗ್ ಬಾರ್‌ಗಳನ್ನು ನೇರವಾಗಿ ಗಮನಿಸಿ.",
      explainEn: "In a Binary Search Tree, smaller values go left and larger values go right (e.g., 30 < 50 < 70). The glowing beacon performs In-Order traversal (20 → 30 → 40 → 50 → 60 → 70 → 80) while the sorting bars compare and swap heights.",
      explainKn: "ಬೈನರಿ ಸರ್ಚ್ ಟ್ರೀಯಲ್ಲಿ ಚಿಕ್ಕ ಸಂಖ್ಯೆಗಳು ಎಡಕ್ಕೆ ಮತ್ತು ದೊಡ್ಡ ಸಂಖ್ಯೆಗಳು ಬಲಕ್ಕೆ ಇರುತ್ತವೆ (30 < 50 < 70). ಹೊಳೆಯುವ ಬೀಕನ್ In-Order ಕ್ರಮದಲ್ಲಿ (20 ರಿಂದ 80) ಭೇಟಿ ನೀಡುತ್ತದೆ ಮತ್ತು ಬಲಭಾಗದ ಬಾರ್‌ಗಳು ಸಾರ್ಟಿಂಗ್ ಪ್ರಕ್ರಿಯೆಯನ್ನು ತೋರಿಸುತ್ತವೆ.",
      takeawaysEn: [
        "BST In-Order traversal (Left → Root → Right) visits values sorted.",
        "Tree lookup runs in O(log n) height steps on balanced trees.",
        "Adjacent emerald bars show active element comparison during sorting."
      ],
      takeawaysKn: [
        "In-Order ಕ್ರಮ (ಎಡ → ಮೂಲ → ಬಲ) ಸಂಖ್ಯೆಗಳನ್ನು ಏರಿಕೆ ಕ್ರಮದಲ್ಲಿ ನೀಡುತ್ತದೆ.",
        "ಸಮತೋಲಿತ ಟ್ರೀಯಲ್ಲಿ ಹುಡುಕಾಟ O(log n) ಸಮಯದಲ್ಲಿ ನಡೆಯುತ್ತದೆ.",
        "ಹಸಿರು ಬಣ್ಣದ ಬಾರ್‌ಗಳು ಸಾರ್ಟಿಂಗ್ ಸಮಯದಲ್ಲಿ ನಡೆಯುವ ಹೋಲಿಕೆಯನ್ನು ತೋರಿಸುತ್ತವೆ."
      ],
      presets: [
        { index: 0, labelEn: "Full DSA Arena", labelKn: "ಸಂಪೂರ್ಣ DSA" },
        { index: 1, labelEn: "Binary Search Tree", labelKn: "ಬೈನರಿ ಟ್ರೀ" },
        { index: 2, labelEn: "Sorting Bars", labelKn: "ಸಾರ್ಟಿಂಗ್ ಬಾರ್ಸ್" }
      ],
      actions: [
        { id: "toggle_speed", labelEn: "Traversal Speed", labelKn: "ಟ್ರಾವರ್ಸಲ್ ವೇಗ" }
      ]
    }
  ];

  let activeSceneId = "computer_lab";
  let lang = "en";
  let autoRotate = true;
  let paused = false;
  let activeActions = {};
  let frameMounted = false;

  function getBridge() {
    const frame = document.getElementById("threeDFrame");
    try {
      return frame && frame.contentWindow && frame.contentWindow.Pbrain3D ? frame.contentWindow.Pbrain3D : null;
    } catch (_) {
      return null;
    }
  }

  function ensureFrameMounted(sceneId) {
    const frame = document.getElementById("threeDFrame");
    const errEl = document.getElementById("threeDErrorNotice");
    if (!frame) return;

    if (window.location.protocol === "file:") {
      if (errEl) {
        errEl.style.display = "block";
        errEl.textContent = "Three.js ES modules require an HTTP/HTTPS server (like GitHub Pages or localhost HTTP server). Opening index.html directly via file:// disables ES module scripts in browsers.";
      }
    } else if (errEl) {
      errEl.style.display = "none";
    }

    if (!frameMounted) {
      frameMounted = true;
      frame.onload = () => {
        const b = getBridge();
        const hud = document.getElementById("threeDHudBadge");
        if (b) {
          if (hud) hud.textContent = "Three.js WebGL Ready • Drag to Orbit";
          b.setAutoRotate(autoRotate);
          b.setPaused(paused);
        } else if (errEl) {
          errEl.style.display = "block";
          errEl.textContent = "Unable to access Three.js WebGL bridge. Verify WebGL is enabled and served over HTTP/HTTPS.";
        }
      };
      frame.src = `./threejs/index.html?scene=${encodeURIComponent(sceneId)}`;
    } else {
      const b = getBridge();
      if (b && b.getActiveScene && b.getActiveScene() !== sceneId) {
        b.loadScene(sceneId);
      } else if (!b) {
        frame.src = `./threejs/index.html?scene=${encodeURIComponent(sceneId)}`;
      }
    }
  }

  function renderUI() {
    const scene = SCENES.find(s => s.id === activeSceneId) || SCENES[0];
    const isKn = lang === "kn";

    const chips = document.getElementById("threeDSceneChips");
    if (chips) {
      chips.innerHTML = SCENES.map(s =>
        `<button class="chip ${s.id === activeSceneId ? "active" : ""}" onclick="PBrain3D.selectScene('${s.id}')" type="button">${s.number}. ${isKn ? s.titleKn : s.titleEn}</button>`
      ).join("");
    }

    const hud = document.getElementById("threeDHudBadge");
    if (hud) hud.textContent = `${scene.badge} • Three.js WebGL`;
    const tEl = document.getElementById("threeDTitle");
    if (tEl) tEl.textContent = isKn ? scene.titleKn : scene.titleEn;
    const dEl = document.getElementById("threeDDesc");
    if (dEl) dEl.textContent = isKn ? scene.shortDescKn : scene.shortDescEn;
    const eEl = document.getElementById("threeDExplain");
    if (eEl) eEl.textContent = isKn ? scene.explainKn : scene.explainEn;
    const lb = document.getElementById("threeDLangBtn");
    if (lb) lb.textContent = isKn ? "Switch to English" : "Switch to ಕನ್ನಡ";

    const tkEl = document.getElementById("threeDTakeawaysList");
    if (tkEl) {
      const list = isKn ? scene.takeawaysKn : scene.takeawaysEn;
      tkEl.innerHTML = list.map((item, idx) => `<li><strong>${idx + 1}.</strong> ${escapeHtml(item)}</li>`).join("");
    }

    const preEl = document.getElementById("threeDPresetChips");
    if (preEl) {
      preEl.innerHTML = scene.presets.map(p =>
        `<button class="chip" onclick="PBrain3D.applyPreset(${p.index})" type="button">📷 ${escapeHtml(isKn ? p.labelKn : p.labelEn)}</button>`
      ).join("");
    }

    const actEl = document.getElementById("threeDActionsRow");
    if (actEl) {
      actEl.innerHTML = scene.actions.map(a => {
        const key = `${scene.id}:${a.id}`;
        const on = !!activeActions[key];
        return `<button class="btn ${on ? "btn-emerald" : "btn-indigo"}" onclick="PBrain3D.triggerAction('${a.id}')" type="button">${escapeHtml(isKn ? a.labelKn : a.labelEn)}${on ? " ✓" : ""}</button>`;
      }).join("");
    }

    const rotBtn = document.getElementById("threeDRotateBtn");
    if (rotBtn) rotBtn.textContent = autoRotate ? "↻ Rotate: ON" : "↻ Rotate: OFF";
    const pauseBtn = document.getElementById("threeDPauseBtn");
    if (pauseBtn) pauseBtn.textContent = paused ? "▶ Resume" : "⏸ Pause";
  }

  return {
    SCENES,
    getState: () => ({ activeSceneId, lang }),
    init() {
      ensureFrameMounted(activeSceneId);
      renderUI();
    },
    selectScene(id) {
      if (!SCENES.some(s => s.id === id)) return;
      activeSceneId = id;
      ensureFrameMounted(id);
      const b = getBridge();
      if (b) b.loadScene(id);
      renderUI();
      if (typeof window !== "undefined") {
        if (typeof window.syncPBrainUrlHashPush === "function") window.syncPBrainUrlHashPush();
        else if (typeof window.syncPBrainUrlHash === "function") window.syncPBrainUrlHash();
      }
      if (typeof recordActivity === "function") recordActivity(`Explored 3D Scene: ${SCENES.find(s => s.id === id)?.titleEn || id}`);
    },
    applyPreset(idx) {
      const b = getBridge();
      if (b) b.setCameraPreset(idx);
    },
    triggerAction(actionId) {
      const b = getBridge();
      if (b) b.triggerAction(actionId);
      const key = `${activeSceneId}:${actionId}`;
      activeActions[key] = !activeActions[key];
      renderUI();
    },
    zoomIn() { const b = getBridge(); if (b) b.zoomIn(); },
    zoomOut() { const b = getBridge(); if (b) b.zoomOut(); },
    resetCamera() { const b = getBridge(); if (b) b.resetCamera(); },
    toggleAutoRotate() {
      autoRotate = !autoRotate;
      const b = getBridge();
      if (b) b.setAutoRotate(autoRotate);
      renderUI();
    },
    togglePause() {
      paused = !paused;
      const b = getBridge();
      if (b) b.setPaused(paused);
      renderUI();
    },
    toggleFullscreen() {
      const b = getBridge();
      if (b) b.toggleFullscreen();
    },
    toggleLang() { lang = lang === "en" ? "kn" : "en"; renderUI(); },
    askAiAboutScene() {
      const s = SCENES.find(x => x.id === activeSceneId);
      if (window.openAiWithPrompt && s) {
        window.openAiWithPrompt(`Explain how ${s.titleEn} works step by step.`);
      }
    }
  };
})();
