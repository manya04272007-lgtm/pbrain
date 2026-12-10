package com.example.ai

enum class ThreeDExplanationLang(val code: String, val label: String) {
  ENGLISH("en", "English"),
  KANNADA("kn", "ಕನ್ನಡ")
}

enum class ThreeDSceneId(val jsKey: String) {
  COMPUTER_LAB("computer_lab"),
  PROGRAMMING_VIZ("programming_viz"),
  AI_ML("ai_ml"),
  CYBER_SECURITY("cyber_security"),
  NETWORKING("networking"),
  DSA_VIZ("dsa_viz")
}

data class ThreeDCameraPreset(
  val index: Int,
  val labelEn: String,
  val labelKn: String
)

data class ThreeDSceneAction(
  val id: String,
  val labelEn: String,
  val labelKn: String
)

data class ThreeDSceneSpec(
  val id: ThreeDSceneId,
  val number: Int,
  val titleEn: String,
  val titleKn: String,
  val categoryBadge: String,
  val accentHex: Long,
  val shortDescEn: String,
  val shortDescKn: String,
  val simpleExplanationEn: String,
  val simpleExplanationKn: String,
  val takeawaysEn: List<String>,
  val takeawaysKn: List<String>,
  val cameraPresets: List<ThreeDCameraPreset>,
  val interactiveActions: List<ThreeDSceneAction>
)

object ThreeDLearningCatalog {
  val scenes: List<ThreeDSceneSpec> = listOf(
    ThreeDSceneSpec(
      id = ThreeDSceneId.COMPUTER_LAB,
      number = 1,
      titleEn = "3D Computer Lab",
      titleKn = "3D ಕಂಪ್ಯೂಟರ್ ಲ್ಯಾಬ್",
      categoryBadge = "Hardware & System",
      accentHex = 0xFF2563EB,
      shortDescEn = "Explore CPU cooler, RAM, GPU, NVMe SSD, monitor & live data bus inside a cutaway workstation.",
      shortDescKn = "ಕಟ್-ಅವೇ ಕಂಪ್ಯೂಟರ್ ಒಳಗಿನ CPU ಫ್ಯಾನ್, RAM, GPU, SSD ಮತ್ತು ಮಾನಿಟರ್ ಡೇಟಾ ಹರಿವನ್ನು ನೋಡಿ.",
      simpleExplanationEn = "A computer works like a fast team: the CPU solves instructions, RAM holds active workspace data, the GPU draws graphics, and glowing bus cables carry signals between hardware parts and the monitor.",
      simpleExplanationKn = "ಕಂಪ್ಯೂಟರ್ ಒಂದು ವೇಗದ ತಂಡದಂತೆ ಕೆಲಸ ಮಾಡುತ್ತದೆ: CPU ಸೂಚನೆಗಳನ್ನು ಲೆಕ್ಕಹಾಕುತ್ತದೆ, RAM ತಾತ್ಕಾಲಿಕ ಡೇಟಾವನ್ನು ಹಿಡಿದಿಡುತ್ತದೆ, GPU ಚಿತ್ರಗಳನ್ನು ರಚಿಸುತ್ತದೆ ಮತ್ತು ಹೊಳೆಯುವ ಬಸ್ ಕೇಬಲ್‌ಗಳು ಮಾಹಿತಿಯನ್ನು ಮಾನಿಟರ್‌ಗೆ ತಲುಪಿಸುತ್ತವೆ.",
      takeawaysEn = listOf(
        "Spinning CPU & GPU fans remove heat while processing instructions.",
        "RAM sits close to the CPU for ultra-fast temporary read/write access.",
        "Use 'Exploded Cutaway' to separate internal hardware layers cleanly."
      ),
      takeawaysKn = listOf(
        "ತಿರುಗುವ CPU ಮತ್ತು GPU ಫ್ಯಾನ್‌ಗಳು ಯಂತ್ರವನ್ನು ತಂಪಾಗಿರಿಸುತ್ತವೆ.",
        "ವೇಗದ ಡೇಟಾ ಪ್ರವೇಶಕ್ಕಾಗಿ RAM ಯಾವಾಗಲೂ CPU ಹತ್ತಿರವಿರುತ್ತದೆ.",
        "'Exploded Cutaway' ಒತ್ತಿ ಒಳಗಿನ ಭಾಗಗಳನ್ನು ಬೇರ್ಪಡಿಸಿ ನೋಡಿ."
      ),
      cameraPresets = listOf(
        ThreeDCameraPreset(0, "Full Lab", "ಸಂಪೂರ್ಣ ಲ್ಯಾಬ್"),
        ThreeDCameraPreset(1, "CPU & RAM", "CPU ಮತ್ತು RAM"),
        ThreeDCameraPreset(2, "Monitor & Keys", "ಮಾನಿಟರ್")
      ),
      interactiveActions = listOf(
        ThreeDSceneAction("toggle_exploded", "Exploded Cutaway", "ಭಾಗಗಳನ್ನು ಬೇರ್ಪಡಿಸಿ"),
        ThreeDSceneAction("pulse_bus", "Boost Bus Speed", "ಬಸ್ ವೇಗ ಹೆಚ್ಚಿಸಿ")
      )
    ),
    ThreeDSceneSpec(
      id = ThreeDSceneId.PROGRAMMING_VIZ,
      number = 2,
      titleEn = "3D Programming Visualization",
      titleKn = "3D ಪ್ರೋಗ್ರಾಮಿಂಗ್ ದೃಶ್ಯೀಕರಣ",
      categoryBadge = "Compiler & Stack",
      accentHex = 0xFF7C3AED,
      shortDescEn = "Watch source code compile through AST gears into animated Call Stack frames & CPU ALU execution.",
      shortDescKn = "ಸೋರ್ಸ್ ಕೋಡ್ ಕಂಪೈಲರ್ ಗೇರ್‌ಗಳ ಮೂಲಕ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್ ಮತ್ತು CPU ALU ನಲ್ಲಿ ಹೇಗೆ ರನ್ ಆಗುತ್ತದೆ ನೋಡಿ.",
      simpleExplanationEn = "When you run a program, the compiler checks your source code (spinning AST gears), creates memory frames on the Call Stack for each loop or function, and sends instructions to the CPU ALU core to compute the answer.",
      simpleExplanationKn = "ನೀವು ಪ್ರೋಗ್ರಾಂ ರನ್ ಮಾಡಿದಾಗ, ಕಂಪೈಲರ್ ಕೋಡ್ ಅನ್ನು ಪರಿಶೀಲಿಸುತ್ತದೆ (ತಿರುಗುವ ಗೇರ್‌ಗಳು), ಪ್ರತಿ ಫಂಕ್ಷನ್‌ಗೆ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್‌ನಲ್ಲಿ ಮೆಮೊರಿ ಬ್ಲಾಕ್ ರಚಿಸುತ್ತದೆ ಮತ್ತು ಅಂತಿಮ ಉತ್ತರಕ್ಕಾಗಿ CPU ALU ಕೋರ್‌ಗೆ ಕಳುಹಿಸುತ್ತದೆ.",
      takeawaysEn = listOf(
        "Source code is parsed into tokens and syntax trees before execution.",
        "Stack frames push upward as functions/variables become active.",
        "The ALU core executes arithmetic and logic operations step by step."
      ),
      takeawaysKn = listOf(
        "ರನ್ ಆಗುವ ಮೊದಲು ಕೋಡ್ ಅನ್ನು ಟೋಕನ್ ಮತ್ತು ಸಿಂಟ್ಯಾಕ್ಸ್ ಟ್ರೀ ಆಗಿ ಪರಿವರ್ತಿಸಲಾಗುತ್ತದೆ.",
        "ಫಂಕ್ಷನ್ ಚಾಲನೆಯಲ್ಲಿದ್ದಾಗ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್ ಬ್ಲಾಕ್‌ಗಳು ಮೇಲಕ್ಕೆ ಸೇರುತ್ತವೆ.",
        "ALU ಕೋರ್ ಗಣಿತ ಮತ್ತು ತರ್ಕದ ಲೆಕ್ಕಾಚಾರಗಳನ್ನು ಹಂತ ಹಂತವಾಗಿ ಮಾಡುತ್ತದೆ."
      ),
      cameraPresets = listOf(
        ThreeDCameraPreset(0, "Full Pipeline", "ಸಂಪೂರ್ಣ ಹರಿವು"),
        ThreeDCameraPreset(1, "Call Stack", "ಕಾಲ್ ಸ್ಟ್ಯಾಕ್"),
        ThreeDCameraPreset(2, "CPU ALU Core", "CPU ALU ಕೋರ್")
      ),
      interactiveActions = listOf(
        ThreeDSceneAction("step_speed", "Execution Speed", "ವೇಗ ಬದಲಿಸಿ"),
        ThreeDSceneAction("pulse_stack", "Expand Stack", "ಸ್ಟ್ಯಾಕ್ ವಿಸ್ತರಿಸಿ")
      )
    ),
    ThreeDSceneSpec(
      id = ThreeDSceneId.AI_ML,
      number = 3,
      titleEn = "3D AI & Machine Learning",
      titleKn = "3D AI ಮತ್ತು ಮೆಷಿನ್ ಲರ್ನಿಂಗ್",
      categoryBadge = "Neural Nets & Loss",
      accentHex = 0xFF4F46E5,
      shortDescEn = "Interactive 4-layer Neural Network with forward/backprop signals & 3D Gradient Descent valley.",
      shortDescKn = "ನ್ಯೂರಲ್ ನೆಟ್‌ವರ್ಕ್ ಪದರಗಳು, ಸಿಗ್ನಲ್ ಹರಿವು ಮತ್ತು 3D ಗ್ರೇಡಿಯಂಟ್ ಡಿಸೆಂಟ್ ಇಳಿಜಾರನ್ನು ಅನುಭವಿಸಿ.",
      simpleExplanationEn = "A neural network learns in layers: Input neurons receive features, Hidden layers detect patterns through weighted connections, and Output neurons predict an answer. Meanwhile, Gradient Descent rolls downhill on the loss surface to reduce errors.",
      simpleExplanationKn = "ನ್ಯೂರಲ್ ನೆಟ್‌ವರ್ಕ್ ಪದರಗಳಲ್ಲಿ ಕಲಿಯುತ್ತದೆ: ಇನ್‌ಪುಟ್ ಪದರ ಮಾಹಿತಿಯನ್ನು ಪಡೆಯುತ್ತದೆ, ಹಿಡನ್ ಪದರಗಳು ಮಾದರಿಗಳನ್ನು ಗುರುತಿಸುತ್ತವೆ ಮತ್ತು ಔಟ್‌ಪುಟ್ ಪದರ ಉತ್ತರ ನೀಡುತ್ತದೆ. ಕೆಳಗಿನ ಬಾಲ್ ತಪ್ಪುಗಳನ್ನು ಕಡಿಮೆ ಮಾಡಲು ಇಳಿಜಾರಿನ ಕಡೆಗೆ ಉರುಳುತ್ತದೆ.",
      takeawaysEn = listOf(
        "Forward pass sends signals left-to-right from Input to Output.",
        "Backpropagation sends error corrections right-to-left to update weights.",
        "The red sphere illustrates Gradient Descent finding minimum loss."
      ),
      takeawaysKn = listOf(
        "ಫಾರ್ವರ್ಡ್ ಪಾಸ್ ಸಿಗ್ನಲ್‌ಗಳನ್ನು ಎಡದಿಂದ ಬಲಕ್ಕೆ ಕಳುಹಿಸುತ್ತದೆ.",
        "ಬ್ಯಾಕ್‌ಪ್ರೊಪಗೇಷನ್ ತಪ್ಪುಗಳನ್ನು ಸರಿಪಡಿಸಲು ಬಲದಿಂದ ಎಡಕ್ಕೆ ಸಿಗ್ನಲ್ ಕಳುಹಿಸುತ್ತದೆ.",
        "ಕೆಂಪು ಚೆಂಡು ಕನಿಷ್ಠ ದೋಷ (Minimum Loss) ಹುಡುಕುವ ವಿಧಾನವನ್ನು ತೋರಿಸುತ್ತದೆ."
      ),
      cameraPresets = listOf(
        ThreeDCameraPreset(0, "Full Network", "ಸಂಪೂರ್ಣ ನೆಟ್‌ವರ್ಕ್"),
        ThreeDCameraPreset(1, "Hidden Layers", "ಹಿಡನ್ ಪದರಗಳು"),
        ThreeDCameraPreset(2, "Loss Terrain", "ಲಾಸ್ ಭೂಪ್ರದೇಶ")
      ),
      interactiveActions = listOf(
        ThreeDSceneAction("toggle_backprop", "Toggle Backprop", "ಬ್ಯಾಕ್‌ಪ್ರೊಪ್ ಬದಲಿಸಿ")
      )
    ),
    ThreeDSceneSpec(
      id = ThreeDSceneId.CYBER_SECURITY,
      number = 4,
      titleEn = "3D Cyber Security",
      titleKn = "3D ಸೈಬರ್ ಸೆಕ್ಯುರಿಟಿ",
      categoryBadge = "Firewall & AES Vault",
      accentHex = 0xFF059669,
      shortDescEn = "Watch the Zero-Trust Firewall block red threat packets while AES-256 cipher rings protect safe data.",
      shortDescKn = "ಫೈರ್‌ವಾಲ್ ಕೆಂಪು ದಾಳಿ ಪ್ಯಾಕೆಟ್‌ಗಳನ್ನು ತಡೆಯುವುದನ್ನು ಮತ್ತು AES-256 ಎನ್‌ಕ್ರಿಪ್ಶನ್ ಸುರಕ್ಷಿತ ಡೇಟಾವನ್ನು ರಕ್ಷಿಸುವುದನ್ನು ನೋಡಿ.",
      simpleExplanationEn = "Incoming internet traffic contains both safe requests (green cubes) and malicious threats (red spikes). The Firewall scanner inspects and deflects attacks, while rotating AES-256 cipher rings encrypt valid data before it reaches the protected server.",
      simpleExplanationKn = "ಇಂಟರ್ನೆಟ್‌ನಿಂದ ಬರುವ ಟ್ರಾಫಿಕ್‌ನಲ್ಲಿ ಸುರಕ್ಷಿತ ಡೇಟಾ (ಹಸಿರು) ಮತ್ತು ಅಪಾಯಕಾರಿ ದಾಳಿಗಳು (ಕೆಂಪು) ಇರುತ್ತವೆ. ಫೈರ್‌ವಾಲ್ ದಾಳಿಗಳನ್ನು ತಡೆಯುತ್ತದೆ ಮತ್ತು AES-256 ಎನ್‌ಕ್ರಿಪ್ಶನ್ ಉಂಗುರಗಳು ಸುರಕ್ಷಿತ ಡೇಟಾವನ್ನು ಸರ್ವರ್‌ಗೆ ರಕ್ಷಿಸಿ ಕಳುಹಿಸುತ್ತವೆ.",
      takeawaysEn = listOf(
        "Firewalls filter traffic by rules before packets enter private networks.",
        "Red threat packets are deflected at the scanning barrier.",
        "AES-256 encryption scrambles valid data in transit to prevent snooping."
      ),
      takeawaysKn = listOf(
        "ಫೈರ್‌ವಾಲ್ ನಿಯಮಗಳ ಆಧಾರದ ಮೇಲೆ ಅಪಾಯಕಾರಿ ಟ್ರಾಫಿಕ್ ಅನ್ನು ಒಳಗೆ ಬಿಡುವುದಿಲ್ಲ.",
        "ಕೆಂಪು ದಾಳಿ ಪ್ಯಾಕೆಟ್‌ಗಳು ಶೀಲ್ಡ್ ಬಳಿ ತಡೆಯಲ್ಪಡುತ್ತವೆ.",
        "AES-256 ಎನ್‌ಕ್ರಿಪ್ಶನ್ ಡೇಟಾವನ್ನು ಗೌಪ್ಯ ಕೋಡ್ ಆಗಿ ಪರಿವರ್ತಿಸುತ್ತದೆ."
      ),
      cameraPresets = listOf(
        ThreeDCameraPreset(0, "Full Perimeter", "ಸಂಪೂರ್ಣ ಭದ್ರತೆ"),
        ThreeDCameraPreset(1, "Firewall Shield", "ಫೈರ್‌ವಾಲ್ ಶೀಲ್ಡ್"),
        ThreeDCameraPreset(2, "AES & Server", "AES ಮತ್ತು ಸರ್ವರ್")
      ),
      interactiveActions = listOf(
        ThreeDSceneAction("toggle_attack", "Simulate Threat Surge", "ದಾಳಿ ಪರೀಕ್ಷಿಸಿ")
      )
    ),
    ThreeDSceneSpec(
      id = ThreeDSceneId.NETWORKING,
      number = 5,
      titleEn = "3D Networking",
      titleKn = "3D ನೆಟ್‌ವರ್ಕಿಂಗ್",
      categoryBadge = "Routing & TCP/IP",
      accentHex = 0xFF0284C7,
      shortDescEn = "Visualize Client requests, DNS lookup, Core Router switching, and Cloud Server packet delivery.",
      shortDescKn = "ಕ್ಲೈಂಟ್ ವಿನಂತಿ, DNS ಹುಡುಕಾಟ, ಕೋರ್ ರೂಟರ್ ಮತ್ತು ಕ್ಲೌಡ್ ಸರ್ವರ್ ನಡುವಿನ ಪ್ಯಾಕೆಟ್ ಸಂಚಾರವನ್ನು ನೋಡಿ.",
      simpleExplanationEn = "Every website visit travels in tiny packets. Your Client laptop asks the DNS tower to translate the domain name into an IP address, then the Core Router forwards encrypted packets across fiber links to the Cloud Server and returns the response.",
      simpleExplanationKn = "ನೀವು ವೆಬ್‌ಸೈಟ್ ತೆರೆದಾಗ ಡೇಟಾ ಸಣ್ಣ ಪ್ಯಾಕೆಟ್‌ಗಳಾಗಿ ಚಲಿಸುತ್ತದೆ. ಕ್ಲೈಂಟ್ ಲ್ಯಾಪ್‌ಟಾಪ್ DNS ಟವರ್‌ನಿಂದ ವಿಳಾಸ ಪಡೆಯುತ್ತದೆ ಮತ್ತು ಕೋರ್ ರೂಟರ್ ಫೈಬರ್ ಕೇಬಲ್ ಮೂಲಕ ಕ್ಲೌಡ್ ಸರ್ವರ್‌ಗೆ ಪ್ಯಾಕೆಟ್‌ಗಳನ್ನು ತಲುಪಿಸುತ್ತದೆ.",
      takeawaysEn = listOf(
        "DNS translates human domain names into machine IP addresses.",
        "Routers choose optimal paths between client subnets and servers.",
        "Bidirectional packets represent TCP requests and acknowledgments."
      ),
      takeawaysKn = listOf(
        "DNS ಡೊಮೇನ್ ಹೆಸರನ್ನು IP ವಿಳಾಸವಾಗಿ ಅನುವಾದಿಸುತ್ತದೆ.",
        "ರೂಟರ್ ಪ್ಯಾಕೆಟ್‌ಗಳಿಗೆ ಸರಿಯಾದ ನೆಟ್‌ವರ್ಕ್ ದಾರಿಯನ್ನು ತೋರಿಸುತ್ತದೆ.",
        "ಎರಡೂ ದಿಕ್ಕಿನಲ್ಲಿ ಚಲಿಸುವ ಪ್ಯಾಕೆಟ್‌ಗಳು TCP ವಿನಂತಿ ಮತ್ತು ಉತ್ತರವನ್ನು ತೋರಿಸುತ್ತವೆ."
      ),
      cameraPresets = listOf(
        ThreeDCameraPreset(0, "Full Topology", "ಸಂಪೂರ್ಣ ಜಾಲ"),
        ThreeDCameraPreset(1, "Core Router", "ಕೋರ್ ರೂಟರ್"),
        ThreeDCameraPreset(2, "Cloud Cluster", "ಕ್ಲೌಡ್ ಸರ್ವರ್")
      ),
      interactiveActions = listOf(
        ThreeDSceneAction("toggle_handshake", "Boost TCP Flow", "TCP ವೇಗ ಹೆಚ್ಚಿಸಿ")
      )
    ),
    ThreeDSceneSpec(
      id = ThreeDSceneId.DSA_VIZ,
      number = 6,
      titleEn = "3D DSA Visualization",
      titleKn = "3D DSA ದೃಶ್ಯೀಕರಣ",
      categoryBadge = "Trees & Sorting",
      accentHex = 0xFFD97706,
      shortDescEn = "Follow an In-Order traversal beacon across a 3D Binary Search Tree alongside animated sorting bars.",
      shortDescKn = "3D ಬೈನರಿ ಸರ್ಚ್ ಟ್ರೀ ಟ್ರಾವರ್ಸಲ್ ಮತ್ತು ಅನಿಮೇಟೆಡ್ ಸಾರ್ಟಿಂಗ್ ಬಾರ್‌ಗಳನ್ನು ನೇರವಾಗಿ ಗಮನಿಸಿ.",
      simpleExplanationEn = "In a Binary Search Tree, smaller values go left and larger values go right (e.g., 30 < 50 < 70). The glowing beacon performs In-Order traversal (20 → 30 → 40 → 50 → 60 → 70 → 80) while the sorting bars compare and swap heights.",
      simpleExplanationKn = "ಬೈನರಿ ಸರ್ಚ್ ಟ್ರೀಯಲ್ಲಿ ಚಿಕ್ಕ ಸಂಖ್ಯೆಗಳು ಎಡಕ್ಕೆ ಮತ್ತು ದೊಡ್ಡ ಸಂಖ್ಯೆಗಳು ಬಲಕ್ಕೆ ಇರುತ್ತವೆ (30 < 50 < 70). ಹೊಳೆಯುವ ಬೀಕನ್ In-Order ಕ್ರಮದಲ್ಲಿ (20 ರಿಂದ 80) ಭೇಟಿ ನೀಡುತ್ತದೆ ಮತ್ತು ಬಲಭಾಗದ ಬಾರ್‌ಗಳು ಸಾರ್ಟಿಂಗ್ ಪ್ರಕ್ರಿಯೆಯನ್ನು ತೋರಿಸುತ್ತವೆ.",
      takeawaysEn = listOf(
        "BST In-Order traversal (Left → Root → Right) visits values sorted.",
        "Tree lookup runs in O(log n) height steps on balanced trees.",
        "Adjacent emerald bars show active element comparison during sorting."
      ),
      takeawaysKn = listOf(
        "In-Order ಕ್ರಮ (ಎಡ → ಮೂಲ → ಬಲ) ಸಂಖ್ಯೆಗಳನ್ನು ಏರಿಕೆ ಕ್ರಮದಲ್ಲಿ ನೀಡುತ್ತದೆ.",
        "ಸಮತೋಲಿತ ಟ್ರೀಯಲ್ಲಿ ಹುಡುಕಾಟ O(log n) ಸಮಯದಲ್ಲಿ ನಡೆಯುತ್ತದೆ.",
        "ಹಸಿರು ಬಣ್ಣದ ಬಾರ್‌ಗಳು ಸಾರ್ಟಿಂಗ್ ಸಮಯದಲ್ಲಿ ನಡೆಯುವ ಹೋಲಿಕೆಯನ್ನು ತೋರಿಸುತ್ತವೆ."
      ),
      cameraPresets = listOf(
        ThreeDCameraPreset(0, "Full DSA Arena", "ಸಂಪೂರ್ಣ DSA"),
        ThreeDCameraPreset(1, "Binary Search Tree", "ಬೈನರಿ ಟ್ರೀ"),
        ThreeDCameraPreset(2, "Sorting Bars", "ಸಾರ್ಟಿಂಗ್ ಬಾರ್ಸ್")
      ),
      interactiveActions = listOf(
        ThreeDSceneAction("toggle_speed", "Traversal Speed", "ಟ್ರಾವರ್ಸಲ್ ವೇಗ")
      )
    )
  )

  fun findById(id: ThreeDSceneId): ThreeDSceneSpec = scenes.first { it.id == id }
}
