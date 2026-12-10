package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM10M11Data {
  val lessons: List<AiLesson> = listOf(
    // ==================== MODULE 10: COMPUTER VISION (151-160) ====================
    AiLesson(
      id = "ai_t_151", number = 151, module = AiModule.MODULE_10, level = AiLevel.ADVANCED,
      topicName = "Introduction to Computer Vision",
      introduction = "Computer Vision (CV) empowers machines to interpret, understand, and act upon visual information from digital images, depth sensors, and live video streams.",
      definition = "Computer Vision is an interdisciplinary field of Artificial Intelligence that trains algorithms to extract high-level semantic meaning—objects, geometry, text, and motion—from raw pixel arrays.",
      detailedExplanation = "Human sight effortlessly turns photons into recognized faces and distances. A computer sees only a grid of integers (typically 0–255). Modern CV bridges this semantic gap using Convolutional Neural Networks (CNNs) and Vision Transformers (ViTs) trained on millions of annotated frames, turning raw RGB grids into bounding boxes, pixel masks, 3D pose estimates, and OCR text.",
      completeConceptInfo = "Core CV Hierarchy: Low-Level (filtering, edges) -> Mid-Level (keypoints, optical flow, depth) -> High-Level (classification, detection, segmentation, 3D scene understanding).",
      importantTerminology = listOf(
        AiTermItem("Semantic Gap", "The challenge of mapping raw numeric pixel intensities to abstract concepts like 'pedestrian' or 'stop sign'."),
        AiTermItem("Visual Backbone", "Pretrained CNN or ViT feature extractor (e.g., ResNet, ConvNeXt, DINOv2) feeding downstream heads.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classical CV", "Handcrafted math filters, thresholding, SIFT keypoints, and Hough transforms."),
        AiClassificationItem("Deep Learning CV", "End-to-end CNNs, YOLO detectors, SAM segmentation, and Vision-Language Models.")
      ),
      workingPrinciples = "Capture Sensor Frame -> Normalize Pixels -> Spatial Feature Hierarchy (Backbone) -> Task Head (Box/Mask/Class) -> Post-Process.",
      architectureComponents = "Camera Sensor -> Preprocessing Pipeline -> Feature Backbone -> Task Decoder -> Non-Max Suppression / Output.",
      syntax = """# Computer Vision pipeline skeleton
image = load_rgb("scene.jpg")
features = backbone(normalize(image))
predictions = detection_head(features)""",
      exampleSummary = "Inspect a tiny grayscale 4x4 pixel patch and compute image brightness and contrast statistics.",
      workingProgram = """# Digital Visual Patch Inspection (Brightness & Contrast)
patch = [
    [20, 30, 200, 210],
    [25, 35, 205, 220],
    [15, 40, 195, 215],
    [30, 25, 210, 225]
]
flat = [px for row in patch for px in row]
mean_b = sum(flat) / len(flat)
min_p, max_p = min(flat), max(flat)
print(f"Grid: {len(patch)}x{len(patch[0])}, Mean Brightness: {mean_b:.2f}, Range: {min_p}-{max_p}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`OpenCV`/`PyTorch` for production)"),
      executionInstructions = "Run `python cv_intro.py` to compute intensity stats from a 4x4 pixel grid.",
      sampleInput = "4x4 dark-left, bright-right grayscale patch",
      expectedOutput = "Grid: 4x4, Mean Brightness: 118.12, Range: 15-225",
      lineByLineExplanation = listOf(
        AiLineExplanation("[px for row in patch for px in row]", "Flattens the 2D spatial matrix into 1D pixel intensities."),
        AiLineExplanation("mean_b = sum(flat) / len(flat)", "Measures average luminance; huge jumps across columns indicate an edge.")
      ),
      realWorldApplications = listOf("Autonomous driving perception", "Radiology MRI/CT tumor screening", "Factory PCB defect inspection"),
      advantages = listOf("24/7 fatigue-free visual inspection faster than human eye speed"),
      disadvantages = listOf("Vulnerable to glare, occlusion, fog, and adversarial stickers"),
      practicalUseCases = listOf("Warehouse barcode/package scanning", "Automated sports analytics"),
      importantNotes = listOf("Always inspect dataset lighting and camera angle bias—models trained only on sunny images fail in rain!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why did Deep Learning replace handcrafted CV filters for most recognition tasks?", "Real-world variations in lighting, scale, and occlusion defeat rigid filters, whereas CNNs/ViTs learn invariant features directly from labeled data.")
      ),
      practiceQuestions = listOf("Compute average brightness separately for the left 2 columns and right 2 columns."),
      mcqs = listOf(
        AiLessonMcq("How does a digital computer initially perceive an RGB photograph?", listOf("As a 3D numeric array of pixel intensities", "As vector SVG text tags", "As semantic object names", "As audio frequency bins"), 0, "Images are stored as Width x Height x 3 channel matrices."),
        AiLessonMcq("Which challenge refers to mapping raw pixel numbers to human concepts like 'bicycle'?", listOf("Semantic Gap", "Gradient Clipping", "Vanishing Token", "Cold Start"), 0, "Bridging low-level pixels and high-level meaning is the Semantic Gap.")
      )
    ),
    AiLesson(
      id = "ai_t_152", number = 152, module = AiModule.MODULE_10, level = AiLevel.BEGINNER,
      topicName = "Digital Image Representation & Color Spaces",
      introduction = "Before applying filters or neural networks, every AI engineer must understand how pixels, channels, bit-depth, and color spaces store visual information.",
      definition = "A digital image is a discrete 2D or 3D tensor `(Height, Width, Channels)` whose color space (RGB, BGR, Grayscale, HSV, LAB) defines what each channel axis represents.",
      detailedExplanation = "RGB stores Red, Green, and Blue light intensities (`uint8` 0–255 or `float32` 0.0–1.0). Note that OpenCV loads images in **BGR** order by default, a notorious source of bugs when feeding PyTorch RGB models! HSV separates Hue (color type) from Saturation and Value (brightness), making color tracking far more resilient under changing shadows than RGB.",
      completeConceptInfo = "Key Shape Convention: NumPy/OpenCV uses `H x W x C` (channels last); PyTorch uses `B x C x H x W` (channels first).",
      importantTerminology = listOf(
        AiTermItem("HSV Color Space", "Hue (0–179/360°), Saturation (color purity), and Value (brightness intensity)."),
        AiTermItem("Channel Ordering (RGB vs BGR)", "Memory byte sequence of color channels; mismatching causes blue/red channel swaps.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Grayscale (1-Channel)", "Single luminance matrix (ITU-R BT.601: `0.299R + 0.587G + 0.114B`)."),
        AiClassificationItem("RGB / RGBA", "3 color channels plus optional Alpha transparency channel.")
      ),
      workingPrinciples = "Sample Spatial Grid -> Quantize Intensities (8-bit/16-bit) -> Convert Color Space via Linear/Nonlinear Transform.",
      architectureComponents = "Color Space Converter -> Normalization (`[0,1]` or ImageNet mean/std) -> Tensor Transpose (`HWC -> CHW`).",
      syntax = """# BGR to RGB & HWC to CHW conversion
rgb = bgr[:, :, ::-1]
chw = np.transpose(rgb / 255.0, (2, 0, 1))""",
      exampleSummary = "Convert an RGB pixel to ITU-R Grayscale and inspect its normalized float tensor values.",
      workingProgram = """# RGB -> Grayscale & Normalized Float32 Tensor Conversion
rgb_pixels = [(255, 0, 0), (0, 255, 0), (120, 180, 240)]

for r, g, b in rgb_pixels:
    gray = round(0.299 * r + 0.587 * g + 0.114 * b, 2)
    norm = (round(r / 255.0, 3), round(g / 255.0, 3), round(b / 255.0, 3))
    print(f"RGB({r},{g},{b}) -> Gray={gray}, Norm={norm}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`cv2` / `PIL` for file I/O)"),
      executionInstructions = "Run `python color_spaces.py` to convert sample RGB tuples to luminance and [0,1] floats.",
      sampleInput = "3 sample RGB pixels: pure Red, pure Green, sky Blue",
      expectedOutput = """RGB(255,0,0) -> Gray=76.25, Norm=(1.0, 0.0, 0.0)
RGB(0,255,0) -> Gray=149.68, Norm=(0.0, 1.0, 0.0)
RGB(120,180,240) -> Gray=168.9, Norm=(0.471, 0.706, 0.941)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("0.299 * r + 0.587 * g + 0.114 * b", "Weights green heaviest because human retina photoreceptors are most sensitive to green light."),
        AiLineExplanation("r / 255.0", "Rescales uint8 values to `[0.0, 1.0]` for stable gradient descent.")
      ),
      realWorldApplications = listOf("Traffic cone color masking in HSV", "Medical grayscale X-ray DICOM preprocessing"),
      advantages = listOf("Choosing HSV or Grayscale dramatically cuts lighting sensitivity and memory"),
      disadvantages = listOf("RGB-to-Grayscale permanently discards hue distinctions (e.g., red vs green lights)"),
      practicalUseCases = listOf("Converting OpenCV BGR frames before calling PyTorch Vision models"),
      importantNotes = listOf("Never forget `cv2.cvtColor(img, cv2.COLOR_BGR2RGB)` before sending OpenCV frames into PyTorch/TensorFlow RGB pretrained models!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do Vision engineers often switch from RGB to HSV for color-based object tracking?", "In RGB, brightness changes alter all 3 coordinates simultaneously; in HSV, Hue stays stable across shadows and spotlights.")
      ),
      practiceQuestions = listOf("Implement a helper reversing `(B, G, R)` tuples to `(R, G, B)` for a 2x2 image matrix."),
      mcqs = listOf(
        AiLessonMcq("Which color channel order does OpenCV `cv2.imread()` return by default?", listOf("BGR", "RGB", "HSV", "CMYK"), 0, "OpenCV historically defaults to Blue-Green-Red ordering."),
        AiLessonMcq("Which formula weight gives the largest contribution in human perceptual grayscale conversion?", listOf("Green (0.587)", "Red (0.299)", "Blue (0.114)", "Alpha (1.0)"), 0, "Human eyes are maximally sensitive to green wavelengths.")
      )
    ),
    AiLesson(
      id = "ai_t_153", number = 153, module = AiModule.MODULE_10, level = AiLevel.INTERMEDIATE,
      topicName = "Image Filtering, Edge Detection & Morphology",
      introduction = "Spatial kernels slide across images to blur noise, sharpen details, trace boundaries, and clean binary masks—forming the mathematical ancestor of CNN convolutions.",
      definition = "Spatial filtering computes each output pixel as a weighted linear combination (convolution/cross-correlation) or morphological set operation over its local pixel neighborhood.",
      detailedExplanation = "Gaussian blur smooths sensor noise by averaging neighbors with bell-curve weights. Sobel and Canny edge detectors compute spatial derivatives (`dI/dx`, `dI/dy`) to reveal sharp intensity boundaries. Morphological operations (Erosion shrinks white blobs; Dilation expands them; Opening removes isolated speckle noise; Closing fills tiny pinholes inside masks).",
      completeConceptInfo = "Morphological Identities: Opening = Erosion -> Dilation (removes white salt noise); Closing = Dilation -> Erosion (fills black holes).",
      importantTerminology = listOf(
        AiTermItem("Convolution Kernel", "Small odd-sized matrix (e.g., 3x3, 5x5) slid across every pixel neighborhood."),
        AiTermItem("Sobel Gradient", "Approximates horizontal (`Gx`) and vertical (`Gy`) intensity slopes to measure edge magnitude.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Smoothing & Denoising", "Box Blur, Gaussian Filter, Median Filter (best for salt-and-pepper noise)."),
        AiClassificationItem("Gradient & Binary Morphology", "Sobel, Laplacian, Canny Edges, Erosion, Dilation.")
      ),
      workingPrinciples = "Pad Image Borders -> Slide Kernel Window -> Elementwise Multiply & Sum -> Threshold/Clamp Output.",
      architectureComponents = "Noise Reduction Blur -> Gradient Magnitude (`sqrt(Gx^2 + Gy^2)`) -> Non-Max Suppression -> Hysteresis Edges.",
      syntax = """# 3x3 Horizontal Sobel-like edge filter
kernel = [[-1, 0, 1],
          [-2, 0, 2],
          [-1, 0, 1]]""",
      exampleSummary = "Apply a 3x3 vertical-edge Sobel kernel across a 5x5 binary step image to detect the exact edge column.",
      workingProgram = """# 2D Valid Convolution with Vertical-Edge Sobel Kernel
img = [
    [10, 10, 10, 200, 200],
    [10, 10, 10, 200, 200],
    [10, 10, 10, 200, 200],
    [10, 10, 10, 200, 200],
    [10, 10, 10, 200, 200],
]
sobel_x = [[-1, 0, 1], [-2, 0, 2], [-1, 0, 1]]
out = []
for r in range(1, len(img) - 1):
    row = []
    for c in range(1, len(img[0]) - 1):
        val = sum(img[r + dr][c + dc] * sobel_x[dr + 1][dc + 1]
                  for dr in (-1, 0, 1) for dc in (-1, 0, 1))
        row.append(val)
    out.append(row)
print("Sobel X Edge Map:")
for row in out:
    print(row)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python sobel_edge.py` to observe peak edge response along the intensity jump.",
      sampleInput = "5x5 step matrix jumping from 10 to 200 at column 3",
      expectedOutput = """Sobel X Edge Map:
[0, 760, 760]
[0, 760, 760]
[0, 760, 760]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("sobel_x = [[-1, 0, 1], [-2, 0, 2], [-1, 0, 1]]", "Subtracts left pixels from right pixels while weighting the center row double for stability."),
        AiLineExplanation("range(1, len(img) - 1)", "Performs valid convolution on interior pixels without out-of-bounds indexing.")
      ),
      realWorldApplications = listOf("Lane marking edge extraction", "Document scanner page border detection", "Cleaning noisy segmentation masks"),
      advantages = listOf("Zero training required, deterministic, sub-millisecond on CPU"),
      disadvantages = listOf("Sensitive to threshold tuning across unseen lighting contrasts"),
      practicalUseCases = listOf("Morphological Closing to solidify imperfect deep segmentation masks"),
      importantNotes = listOf("Always apply mild Gaussian smoothing before finite-difference edge operators—otherwise single noisy pixels create false edge spikes!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When should you prefer a Median Filter over a Gaussian Blur?", "When removing impulsive 'salt-and-pepper' dead pixel noise—Gaussian smears the outlier into neighbors while Median eliminates it completely.")
      ),
      practiceQuestions = listOf("Add a `sobel_y` kernel and compute gradient magnitude `int((gx**2 + gy**2) ** 0.5)`."),
      mcqs = listOf(
        AiLessonMcq("Which morphological sequence removes tiny white noise specks while keeping larger foreground shapes intact?", listOf("Opening (Erosion then Dilation)", "Closing (Dilation then Erosion)", "Double Dilation", "Transpose"), 0, "Erosion erases small specks, then Dilation restores surviving large objects."),
        AiLessonMcq("What does a Sobel kernel compute on an image?", listOf("First-order spatial intensity gradient (edges)", "Global color histogram", "JPEG Huffman tree", "Softmax class probabilities"), 0, "Sobel masks approximate directional derivatives `dI/dx` or `dI/dy`.")
      )
    ),
    AiLesson(
      id = "ai_t_154", number = 154, module = AiModule.MODULE_10, level = AiLevel.INTERMEDIATE,
      topicName = "Feature Extraction & Keypoints (SIFT, ORB)",
      introduction = "How do panoramas stitch cleanly or drones track landmarks even when the camera rotates and zooms? Keypoint descriptors pinpoint distinctive corners that survive viewpoint changes.",
      definition = "Local keypoint extraction detects repeatable salient visual locations (corners, blobs) and encodes each surrounding patch into a compact descriptor vector invariant to rotation and scale.",
      detailedExplanation = "Flat walls and straight edges fail to uniquely match across frames (the aperture problem), whereas corners stand out in two directions. SIFT detects blobs across Difference-of-Gaussians scale pyramids and builds orientation-normalized gradient histograms (128-D float). ORB uses FAST corners + rotated BRIEF binary strings—running orders of magnitude faster on mobile CPUs without patent limits.",
      completeConceptInfo = "Keypoint Pipeline: Detect (Harris/FAST/DoG) -> Orient (dominant gradient angle) -> Describe (SIFT float / ORB binary) -> Match (L2 / Hamming + RANSAC).",
      importantTerminology = listOf(
        AiTermItem("Scale & Rotation Invariance", "Recognizing the exact same corner point whether close-up, distant, or tilted."),
        AiTermItem("RANSAC", "Random Sample Consensus filters out outlier false keypoint matches when fitting camera homography.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("SIFT / SURF", "High-accuracy floating-point gradient descriptors (L2 distance matching)."),
        AiClassificationItem("ORB / SuperPoint", "Fast binary ORB for embedded robotics; learned SuperPoint/LightGlue for challenging lighting.")
      ),
      workingPrinciples = "Build Scale Pyramid -> Locate Keypoint Extrema -> Assign Dominant Orientation -> Extract Descriptor -> Ratio Test + RANSAC.",
      architectureComponents = "Scale-Space Pyramid -> Corner Detector -> Descriptor Vectorizer -> Nearest-Neighbor Matcher -> Homography Estimator.",
      syntax = """# Classic ORB matching workflow
kp1, des1 = orb.detectAndCompute(img1, None)
kp2, des2 = orb.detectAndCompute(img2, None)
matches = bf_matcher.knnMatch(des1, des2, k=2)""",
      exampleSummary = "Implement a Harris-style cornerness check and binary Hamming descriptor matcher between two keypoint vectors.",
      workingProgram = """# Binary Descriptor Matching (ORB Hamming Distance Concept)
frame1_kps = {"corner_A": 0b10110011, "corner_B": 0b01001100}
frame2_kps = {"cand_1": 0b01001101, "cand_2": 0b10110010, "cand_3": 0b11111111}

def hamming_distance(a, b):
    return bin(a ^ b).count("1")

for name, desc1 in frame1_kps.items():
    scored = sorted((hamming_distance(desc1, desc2), cand) for cand, desc2 in frame2_kps.items())
    best_dist, best_match = scored[0]
    ratio = best_dist / max(1, scored[1][0])
    print(f"{name} -> best={best_match} (hamming={best_dist}, Lowe_ratio={ratio:.2f})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`cv2.ORB_create()` in practice)"),
      executionInstructions = "Run `python keypoint_matching.py` to match binary ORB descriptors via XOR bit-counts and Lowe's ratio test.",
      sampleInput = "2 reference 8-bit binary descriptors vs 3 candidate points",
      expectedOutput = """corner_A -> best=cand_2 (hamming=1, Lowe_ratio=0.25)
corner_B -> best=cand_1 (hamming=1, Lowe_ratio=0.17)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("bin(a ^ b).count('1')", "Counts differing bits using CPU-friendly XOR—why ORB matches are ultra-fast."),
        AiLineExplanation("best_dist / scored[1][0]", "Lowe's ratio test rejects ambiguous matches where the second-best match is nearly as close.")
      ),
      realWorldApplications = listOf("Smartphone panorama stitching", "Visual SLAM drone localization", "AR markerless tracking"),
      advantages = listOf("Works on geometric structure without massive labeled object datasets"),
      disadvantages = listOf("Fails on textureless white walls, motion blur, or extreme day-to-night shifts"),
      practicalUseCases = listOf("Aligning scanned receipts before OCR reading"),
      importantNotes = listOf("Always pair raw descriptor matching with **Lowe's Ratio Test (< 0.75)** and **RANSAC**—raw nearest-neighbor matches always contain false positives."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why are corners preferred over flat regions or straight edges as keypoints?", "Flat patches look identical everywhere and straight edges slide indistinguishably along the edge (aperture problem); only corners localize uniquely in both X and Y.")
      ),
      practiceQuestions = listOf("Add a threshold filter rejecting any match whose `ratio > 0.75`."),
      mcqs = listOf(
        AiLessonMcq("Which distance metric compares ORB binary feature descriptors fastest?", listOf("Hamming distance (XOR bit count)", "Cosine of float embeddings", "Earth Mover's Distance", "KL Divergence"), 0, "Counting XOR 1-bits takes a single hardware `popcnt` instruction."),
        AiLessonMcq("Why is RANSAC run after matching keypoints across two camera views?", listOf("To ignore outlier mismatches and fit a clean geometric transform", "To sharpen JPEG compression", "To convert RGB to HSV", "To increase image resolution"), 0, "RANSAC iteratively fits transforms from minimal random subsets to tolerate noisy outlier matches.")
      )
    ),
    AiLesson(
      id = "ai_t_155", number = 155, module = AiModule.MODULE_10, level = AiLevel.ADVANCED,
      topicName = "Image Classification (ResNet & Vision Transformer)",
      introduction = "Image classification assigns a whole image to one or more categories and serves as the foundational visual backbone for nearly all modern Vision AI.",
      definition = "Image Classification maps a fixed visual tensor `(C, H, W)` through hierarchical spatial feature extractors into a probability distribution over semantic labels.",
      detailedExplanation = "ResNet (2015) solved deep degradation via residual skip connections (`y = F(x) + x`), enabling 50 to 152+ convolutional layers. Vision Transformers (ViT, 2020) slice images into non-overlapping `16x16` pixel patches, flatten them into linear patch tokens, add positional embeddings, and apply pure self-attention—outscaling CNNs on huge pretraining corpora like ImageNet-21k.",
      completeConceptInfo = "ResNet Inductive Bias: Built-in translation equivariance & locality (data-efficient on small sets). ViT Inductive Bias: Global self-attention across all patches from Layer 1 (excels at scale & multimodal LLM fusion).",
      importantTerminology = listOf(
        AiTermItem("Residual Skip Connection", "Adds layer input directly to its output (`F(x) + x`), keeping gradient highways open."),
        AiTermItem("Patch Embedding (ViT)", "Projects flattened `P x P x 3` image tiles into `D`-dimensional Transformer tokens.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("CNN Backbones", "ResNet, EfficientNet, ConvNeXt (strong local inductive bias, fast edge latency)."),
        AiClassificationItem("Transformer Backbones", "ViT, Swin Transformer, SigLIP (global receptive field, native LLM compatibility).")
      ),
      workingPrinciples = "Resize & CenterCrop -> Patch/Conv Stem -> Deep Residual or Attention Blocks -> Global Pool / [CLS] Token -> Linear Softmax.",
      architectureComponents = "Input Augmentation -> Backbone Encoder -> Global Average Pool -> Dropout -> Classification Linear Head.",
      syntax = """# ViT Patchify math
num_patches = (image_h // patch_size) * (image_w // patch_size)
token_dim = patch_size * patch_size * channels""",
      exampleSummary = "Compute patch token counts and sequence dimensions for a Vision Transformer alongside a ResNet residual block forward pass.",
      workingProgram = """# ViT Patch Token Calculator + Residual Skip Block Demo
img_size, patch_size, channels, embed_dim = 224, 16, 3, 768
num_patches = (img_size // patch_size) ** 2
patch_raw_dim = patch_size * patch_size * channels
print(f"ViT-Base({img_size}x{img_size}, P={patch_size}): {num_patches} image tokens + 1 [CLS] = {num_patches + 1} tokens, raw_dim={patch_raw_dim} -> {embed_dim}")

# Residual connection: y = relu(F(x) + x)
x = [1.2, -0.5, 0.8]
f_x = [-0.4, 0.2, 0.5]  # learned conv residual
y = [round(max(0.0, a + b), 3) for a, b in zip(x, f_x)]
print(f"Residual Skip Output: {y}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`torchvision` / `timm` in production)"),
      executionInstructions = "Run `python vit_resnet_basics.py` to compute ViT sequence length and verify a residual skip step.",
      sampleInput = "224x224 image sliced with 16x16 patches + 3D skip vector",
      expectedOutput = """ViT-Base(224x224, P=16): 196 image tokens + 1 [CLS] = 197 tokens, raw_dim=768 -> 768
Residual Skip Output: [0.8, 0.0, 1.3]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("(img_size // patch_size) ** 2", "`(224/16)^2 = 14^2 = 196` patches—the exact sequence length used by standard ViT-Base."),
        AiLineExplanation("max(0.0, a + b)", "Adds identity `x` directly to residual correction `F(x)` before ReLU.")
      ),
      realWorldApplications = listOf("Plant disease mobile scanner", "Medical skin-lesion triage", "E-commerce product categorization"),
      advantages = listOf("Pretrained ImageNet backbones fine-tune smoothly on tiny domain datasets"),
      disadvantages = listOf("Assumes a single dominant object unless paired with multi-label or detection heads"),
      practicalUseCases = listOf("Transfer learning by freezing backbone weights and training the final `nn.Linear` layer"),
      importantNotes = listOf("Use `timm` + Test-Time Augmentation / MixUp / RandAugment when fine-tuning classifiers on small image sets."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does a Vision Transformer handle images without 2D convolutions?", "It chops the image into `16x16` patches, linearly embeds each patch + positional vector, and runs standard Transformer self-attention with a `[CLS]` token.")
      ),
      practiceQuestions = listOf("Calculate how many tokens ViT produces when `patch_size = 14` on a `336x336` image."),
      mcqs = listOf(
        AiLessonMcq("How many image patch tokens (excluding [CLS]) are produced by slicing a 224x224 image into 16x16 patches?", listOf("196", "14", "256", "768"), 0, "`(224 / 16) * (224 / 16) = 14 * 14 = 196` tokens."),
        AiLessonMcq("What core architectural innovation allowed ResNet to train 100+ layers effectively?", listOf("Identity skip connections `F(x) + x`", "Dropping activation functions", "Training without backpropagation", "Fixed random weights"), 0, "Skip connections prevent vanishing gradients across deep stacks.")
      )
    ),
    AiLesson(
      id = "ai_t_156", number = 156, module = AiModule.MODULE_10, level = AiLevel.ADVANCED,
      topicName = "Object Detection (YOLO & Faster R-CNN)",
      introduction = "Real scenes rarely contain just one centered item—autonomous cars and checkout kiosks must locate and label *every* object simultaneously with bounding boxes.",
      definition = "Object Detection jointly predicts bounding-box spatial coordinates `(x, y, w, h)` and semantic class probabilities for multiple objects within a single image.",
      detailedExplanation = "Two-stage detectors (Faster R-CNN) generate Region Proposals first via an RPN and classify each RoI separately—high precision, slower FPS. One-stage detectors (**YOLO**, RT-DETR) regress boxes and class scores densely across multi-scale feature pyramids (FPN) in one single forward pass for 60+ FPS real-time inference. Evaluation relies on **IoU** (Intersection over Union) and **mAP** (mean Average Precision); duplicates are cleaned using **Non-Maximum Suppression (NMS)**.",
      completeConceptInfo = "Key Metric Formula: `IoU = Area(BoxA ∩ BoxB) / Area(BoxA ∪ BoxB)`. Standard COCO mAP averages precision across IoU thresholds `0.50:0.95`.",
      importantTerminology = listOf(
        AiTermItem("Intersection over Union (IoU)", "Ratio of overlap area to union area between predicted and ground-truth boxes (0 to 1)."),
        AiTermItem("Non-Maximum Suppression (NMS)", "Greedy post-processing keeping highest-confidence box and suppressing overlapping duplicates.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("One-Stage (YOLO / SSD)", "Single-pass dense grid/anchor-free prediction optimized for real-time edge speed."),
        AiClassificationItem("Two-Stage / DETR", "Region-proposal R-CNN or end-to-end Transformer bipartite matching (no NMS needed in DETR).")
      ),
      workingPrinciples = "Multi-Scale Backbone (FPN) -> Regress Box Offsets + Class Logits -> Filter by Confidence -> Apply NMS via IoU.",
      architectureComponents = "Backbone -> Neck (FPN/PAN) -> Decoupled Box/Class Head -> Confidence Threshold -> NMS Filter.",
      syntax = """# Bounding box post-processing concept
boxes = filter_by_confidence(raw_preds, conf=0.25)
final_detections = nms(boxes, iou_thresh=0.45)""",
      exampleSummary = "Implement exact bounding-box IoU calculation and Non-Maximum Suppression (NMS) from scratch in pure Python.",
      workingProgram = """# Bounding Box IoU & Non-Maximum Suppression (NMS)
def iou(a, b):
    # box format: (x1, y1, x2, y2)
    ix1, iy1 = max(a[0], b[0]), max(a[1], b[1])
    ix2, iy2 = min(a[2], b[2]), min(a[3], b[3])
    inter = max(0, ix2 - ix1) * max(0, iy2 - iy1)
    area_a = (a[2] - a[0]) * (a[3] - a[1])
    area_b = (b[2] - b[0]) * (b[3] - b[1])
    return inter / max(1e-9, area_a + area_b - inter)

# (label, score, box)
preds = [("car", 0.92, (10, 10, 50, 50)), ("car", 0.78, (12, 12, 48, 49)), ("person", 0.85, (70, 10, 90, 60))]
preds.sort(key=lambda x: x[1], reverse=True)
kept = []
for p in preds:
    if all(not (p[0] == k[0] and iou(p[2], k[2]) > 0.5) for k in kept):
        kept.append(p)
print("Overlap IoU(car1, car2):", round(iou(preds[0][2], preds[1][2]), 3))
print("Kept after NMS:", [(label, score) for label, score, _ in kept])""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`ultralytics` YOLO in production)"),
      executionInstructions = "Run `python iou_nms.py` to compute box overlap IoU and suppress duplicate detections.",
      sampleInput = "3 raw detections (2 overlapping cars + 1 person)",
      expectedOutput = """Overlap IoU(car1, car2): 0.832
Kept after NMS: [('car', 0.92), ('person', 0.85)]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("inter / (area_a + area_b - inter)", "Exact set-theoretic Intersection over Union across `[x1, y1, x2, y2]` rectangles."),
        AiLineExplanation("preds.sort(key=lambda x: x[1], reverse=True)", "NMS always keeps the highest-confidence box before suppressing high-IoU same-class neighbors.")
      ),
      realWorldApplications = listOf("Self-driving pedestrian/sign detection", "Retail cashierless shelf monitoring", "Wildlife camera trap counting"),
      advantages = listOf("Locates *multiple* instances with pixel-coordinate boxes in milliseconds (YOLO)"),
      disadvantages = listOf("Small distant objects (<16px) remain challenging without high-res tiling"),
      practicalUseCases = listOf("Counting safety helmets & vests on construction CCTV"),
      importantNotes = listOf("Verify box label ordering carefully: YOLO uses normalized `(cx, cy, w, h)` while Pascal VOC uses pixel `(x1, y1, x2, y2)`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What happens if you omit Non-Maximum Suppression after YOLO inference?", "Nearby grid cells around the same object all predict slightly shifted boxes, cluttering every true object with 5–20 duplicate rectangles.")
      ),
      practiceQuestions = listOf("Test NMS when two objects of *different* classes (`'rider'` and `'bike'`) overlap by IoU `0.85`."),
      mcqs = listOf(
        AiLessonMcq("What is the purpose of Non-Maximum Suppression (NMS) in object detectors?", listOf("Removing duplicate overlapping boxes for the same object", "Blurring background faces", "Increasing input camera FPS", "Training ResNet weights faster"), 0, "NMS suppresses lower-scoring boxes that have high IoU with a top box."),
        AiLessonMcq("Two identical bounding boxes overlap completely. What is their IoU?", listOf("1.0", "0.5", "0.0", "2.0"), 0, "Intersection equals Union when boxes match identically.")
      )
    ),
    AiLesson(
      id = "ai_t_157", number = 157, module = AiModule.MODULE_10, level = AiLevel.ADVANCED,
      topicName = "Face Detection & Face Recognition",
      introduction = "Detecting *that* a face exists in a frame is a completely different problem from recognizing *whose* identity that face belongs to.",
      definition = "Face Detection localizes face boxes and 5+ facial landmarks (eyes, nose, mouth), whereas Face Recognition maps aligned facial crops into compact metric embeddings (e.g., ArcFace 512-D) compared via cosine similarity.",
      detailedExplanation = "Instead of training a softmax classifier with fixed people classes (which breaks whenever a new employee joins!), modern Face Recognition uses **Metric Learning** (FaceNet Triplet Loss or **ArcFace** Angular Margin Loss). Every aligned face maps to a unit vector on a 512-D hypersphere; verifying identity means checking if cosine similarity exceeds a tuned threshold (e.g., `> 0.45`).",
      completeConceptInfo = "End-to-End Flow: Detect Face (RetinaFace/MTCNN) -> Landmark Alignment (affine warp eyes level) -> Embed (ArcFace) -> Cosine Compare -> Anti-Spoof Liveness Check.",
      importantTerminology = listOf(
        AiTermItem("Metric Embedding (ArcFace)", "Fixed-length vector where angular separation encodes identity similarity—no retraining needed to enroll new users."),
        AiTermItem("Liveness Detection", "Verifying depth, micro-blink, or texture cues so a printed photo or phone screen cannot spoof access.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("1:1 Face Verification", "Does live selfie match ID card photo? (Phone unlock, KYC banking)."),
        AiClassificationItem("1:N Face Identification", "Who is this person among 50,000 enrolled database vectors? (Vector search).")
      ),
      workingPrinciples = "Detect Face Box -> Align 5 Landmarks -> Extract Unit-Norm Embedding -> Compute Cosine Dot Product -> Threshold & Anti-Spoof.",
      architectureComponents = "Face & Landmark Detector -> Affine Cropper -> ArcFace Backbone -> Normalized Vector Store.",
      syntax = """# Cosine similarity identity match
sim = dot(emb_live, emb_enrolled)  # unit vectors
is_same_person = sim >= threshold""",
      exampleSummary = "Verify facial embeddings against enrolled templates using unit-normalized cosine similarity.",
      workingProgram = """# Metric Face Verification via Unit-Normalized Cosine Similarity
import math

def normalize(v):
    norm = math.sqrt(sum(x * x for x in v))
    return [x / norm for x in v]

def cosine_sim(a, b):
    return sum(x * y for x, y in zip(a, b))

db = {
    "Aarav": normalize([0.82, 0.41, -0.35, 0.19]),
    "Meera": normalize([-0.25, 0.88, 0.39, -0.10])
}
live_probe = normalize([0.80, 0.43, -0.33, 0.21])

for name, emb in db.items():
    score = cosine_sim(live_probe, emb)
    verdict = "MATCH" if score >= 0.85 else "NO MATCH"
    print(f"Compare vs {name}: Cosine={score:.4f} -> {verdict}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`insightface` / `facenet-pytorch` in production)"),
      executionInstructions = "Run `python face_verify.py` to compare a live probe embedding against enrolled users.",
      sampleInput = "4-D synthetic probe vs 2 enrolled templates",
      expectedOutput = """Compare vs Aarav: Cosine=0.9992 -> MATCH
Compare vs Meera: Cosine=0.0156 -> NO MATCH""",
      lineByLineExplanation = listOf(
        AiLineExplanation("normalize(v)", "Projects embeddings onto a unit hypersphere so dot product equals exact cosine angle similarity."),
        AiLineExplanation("score >= 0.85", "Verification threshold trading False Accept Rate (FAR) against False Reject Rate (FRR).")
      ),
      realWorldApplications = listOf("Smartphone biometric unlock", "Airport automated passport e-gates", "Privacy auto-blurring in street imagery"),
      advantages = listOf("Enrolling new individuals requires saving a single embedding—zero model retraining"),
      disadvantages = listOf("Severe privacy risks and demographic accuracy disparities if uncalibrated"),
      practicalUseCases = listOf("1:1 bank KYC identity verification paired with liveness checks"),
      importantNotes = listOf("Never store raw biometric photos unnecessarily; always encrypt face embeddings and add anti-spoofing + explicit user consent."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do Face Recognition systems use Metric Embeddings (ArcFace/FaceNet) instead of a Softmax layer over person IDs?", "A Softmax head locks classes at compile time; embeddings let you add or delete users instantaneously by updating a vector database.")
      ),
      practiceQuestions = listOf("Lower the noise on `live_probe` or add a third impostor template and test threshold `0.90`."),
      mcqs = listOf(
        AiLessonMcq("Why is Face Alignment (warping eye/mouth landmarks) performed before running an embedding network?", listOf("To standardize head tilt and scale so embeddings focus purely on facial identity", "To reduce color depth to 1-bit", "To blur background trees", "To enlarge JPEG size"), 0, "Canonical geometric alignment dramatically boosts embedding match stability."),
        AiLessonMcq("What security attack does Liveness Detection defend against?", listOf("Presenting a printed photo or video replay instead of a real person", "SQL injection", "Slow SSD disk reads", "Overfitting AdamW"), 0, "Anti-spoofing verifies a living 3D human presence.")
      )
    ),
    AiLesson(
      id = "ai_t_158", number = 158, module = AiModule.MODULE_10, level = AiLevel.ADVANCED,
      topicName = "Semantic & Instance Segmentation",
      introduction = "Bounding boxes include chunky corners of background sky or road; medical surgery and self-driving planners need exact pixel-by-pixel outlines of every object.",
      definition = "Image Segmentation classifies every single pixel in an image—either by category alone (**Semantic Segmentation**) or by distinct individual object masks (**Instance / Panoptic Segmentation**).",
      detailedExplanation = "U-Net and DeepLabv3+ output pixel-wise class probability maps using encoder-decoder skip connections preserving fine edge geometry. Mask R-CNN and Mask2Former separate touching objects of the same class (`car_1` vs `car_2`). Foundation models like **SAM (Segment Anything Model)** accept interactive click/box prompts to segment arbitrary unseen objects zero-shot.",
      completeConceptInfo = "Three Segmentation Modes: Semantic (all 'cars' share one mask color), Instance (each car gets its own ID; ignores sky/road), Panoptic (unified per-pixel stuff + distinct thing IDs).",
      importantTerminology = listOf(
        AiTermItem("Dice / Jaccard Loss", "Overlap-based segmentation loss excelling when foreground tumors/lanes occupy <5% of pixels."),
        AiTermItem("Encoder-Decoder Skip Connections (U-Net)", "Pass high-resolution spatial boundaries directly from encoder stages to upsampling decoder layers.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Semantic Segmentation (U-Net, SegFormer)", "Label every pixel by class ID."),
        AiClassificationItem("Instance & Promptable (Mask R-CNN, SAM)", "Distinct mask per object instance or prompt click.")
      ),
      workingPrinciples = "Downsample Spatial Encoder -> Bottleneck Context -> Upsample Decoder + Skip Fusion -> Pixel Argmax + Dice Score.",
      architectureComponents = "Backbone Encoder -> Skip Bridges -> Decoder Upsampler -> Per-Pixel Class/Mask Head.",
      syntax = """# Dice Coefficient (2 * |A ∩ B|) / (|A| + |B|)
dice = (2.0 * intersection) / (pred_area + true_area)""",
      exampleSummary = "Compute Semantic Segmentation pixel-wise **mIoU** and **Dice Score** over a binary foreground mask.",
      workingProgram = """# Semantic Segmentation Evaluation: Pixel Accuracy, IoU & Dice Score
gt_mask = [
    [0, 1, 1, 0],
    [0, 1, 1, 0],
    [0, 0, 0, 0]
]
pred_mask = [
    [0, 1, 1, 1],
    [0, 1, 0, 0],
    [0, 0, 0, 0]
]
flat_gt = [p for r in gt_mask for p in r]
flat_pr = [p for r in pred_mask for p in r]
tp = sum(g == 1 and p == 1 for g, p in zip(flat_gt, flat_pr))
fp = sum(g == 0 and p == 1 for g, p in zip(flat_gt, flat_pr))
fn = sum(g == 1 and p == 0 for g, p in zip(flat_gt, flat_pr))
iou = tp / max(1, tp + fp + fn)
dice = (2 * tp) / max(1, 2 * tp + fp + fn)
print(f"TP={tp}, FP={fp}, FN={fn} | Foreground IoU={iou:.3f}, Dice={dice:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`segmentation_models_pytorch` / `SAM` in production)"),
      executionInstructions = "Run `python seg_metrics.py` to evaluate predicted pixel masks via IoU and Dice.",
      sampleInput = "3x4 ground-truth vs predicted binary pixel masks",
      expectedOutput = "TP=3, FP=1, FN=1 | Foreground IoU=0.600, Dice=0.750",
      lineByLineExplanation = listOf(
        AiLineExplanation("tp / (tp + fp + fn)", "Foreground Intersection-over-Union ignores easy true-negative background pixels."),
        AiLineExplanation("(2 * tp) / (2 * tp + fp + fn)", "Dice coefficient (F1 over pixels) heavily guides medical boundary models.")
      ),
      realWorldApplications = listOf("Brain tumor MRI volumetric measurement", "Satellite deforestation mapping", "Video portrait background bokeh"),
      advantages = listOf("Exact pixel-level area and contour precision unreachable by boxes"),
      disadvantages = listOf("Pixel polygon labeling costs 10x–30x more human annotation effort than boxes"),
      practicalUseCases = listOf("Interactive auto-labeling workflows combining SAM with human clicks"),
      importantNotes = listOf("Never report overall Pixel Accuracy alone on imbalanced masks—if a road crack is 1% of pixels, predicting all-zero hits 99% accuracy with 0.00 IoU!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the difference between Semantic Segmentation and Instance Segmentation?", "Semantic labels all pixels of all 'people' identically; Instance separates Person 1, Person 2, and Person 3 into distinct masks.")
      ),
      practiceQuestions = listOf("Verify why overall pixel accuracy stays high (`10/12 = 83.3%`) even though `IoU` is only `0.600`."),
      mcqs = listOf(
        AiLessonMcq("Why is simple Pixel Accuracy misleading for segmenting tiny tumors in large MRI scans?", listOf("Background pixels dominate, rewarding models that ignore the tumor", "Accuracy cannot handle integers", "Pixel Accuracy requires 3D meshes", "Dice uses more RAM"), 0, "Severe foreground-background imbalance inflates accuracy even when recall is zero."),
        AiLessonMcq("Which segmentation type assigns unique masks to overlapping apples in a basket *and* also segments the table/wall?", listOf("Panoptic Segmentation", "Binary Thresholding", "Color Histogramming", "Edge Canny"), 0, "Panoptic unifies instance masks ('things') with semantic background ('stuff').")
      )
    ),
    AiLesson(
      id = "ai_t_159", number = 159, module = AiModule.MODULE_10, level = AiLevel.ADVANCED,
      topicName = "Optical Character Recognition (OCR)",
      introduction = "From digitized invoices and license plates to extracting tables inside PDFs for RAG systems, OCR turns photographic text back into searchable machine strings.",
      definition = "Optical Character Recognition (OCR) is a two-stage visual pipeline that first detects text line regions inside images (**Text Detection**) and then transcribes each cropped strip into Unicode sequences (**Text Recognition**).",
      detailedExplanation = "Classical Tesseract relies on binarized connected-components and LSTM line recognition—clean on flat scans, fragile on tilted store signs. Modern neural OCR engines (PaddleOCR, TrOCR, EasyOCR, Donut/Qwen-VL) pair differentiable text detectors (DBNet) with Vision-to-Text Transformer decoders trained with CTC or Cross-Entropy loss to handle curved, blurry, multilingual, and handwritten text.",
      completeConceptInfo = "Modern OCR Stack: Skew Deskew -> Text Box Detection (DBNet/CRAFT) -> Crop & Perspective Rectify -> Sequence Recognizer (CRNN+CTC / TrOCR) -> Layout Reading Order.",
      importantTerminology = listOf(
        AiTermItem("CTC Loss (Connectionist Temporal Classification)", "Aligns variable-length character sequences across horizontal CNN/RNN frames without per-letter box annotations."),
        AiTermItem("CER / WER", "Character Error Rate and Word Error Rate measuring Levenshtein edit distance against ground-truth text.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Pipeline OCR (PaddleOCR / Tesseract)", "Explicit detector -> recognizer -> table layout parser."),
        AiClassificationItem("End-to-End VLM OCR (TrOCR / Donut)", "Encoder-decoder Vision-Language Transformer emitting JSON/Markdown directly.")
      ),
      workingPrinciples = "Preprocess & Deskew -> Localize Word/Line Quads -> Transcribe Characters -> Merge Blank-Collapsed CTC Tokens -> Compute CER.",
      architectureComponents = "Binarizer/Rectifier -> Scene Text Detector -> Sequence Transformer -> Post-Correction Dictionary.",
      syntax = """# CTC blank('-') collapse rule
raw_frames = ['A', 'A', '-', 'I', 'I']
decoded = ctc_collapse(raw_frames)  # -> 'AI'""",
      exampleSummary = "Implement exact CTC blank-collapse decoding and Character Error Rate (CER) edit distance for OCR evaluation.",
      workingProgram = """# CTC Text Decoding & Character Error Rate (CER)
def ctc_decode(frames, blank="-"):
    out, prev = [], None
    for ch in frames:
        if ch != blank and ch != prev:
            out.append(ch)
        prev = ch
    return "".join(out)

def edit_distance(a, b):
    dp = list(range(len(b) + 1))
    for i, ca in enumerate(a, 1):
        new_dp = [i]
        for j, cb in enumerate(b, 1):
            cost = 0 if ca == cb else 1
            new_dp.append(min(new_dp[-1] + 1, dp[j] + 1, dp[j - 1] + cost))
        dp = new_dp
    return dp[-1]

raw = list("HH-EE-LL-LL-OO")
pred = ctc_decode(raw)
truth = "HELLO"
cer = edit_distance(pred, truth) / len(truth)
print(f"CTC Frames -> '{pred}' vs Truth '{truth}' | CER={cer:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`paddleocr` / `pytesseract` in production)"),
      executionInstructions = "Run `python ocr_ctc_cer.py` to test CTC frame decoding and Levenshtein CER scoring.",
      sampleInput = "Raw CTC sequence 'HH-EE-LL-LL-OO' against truth 'HELLO'",
      expectedOutput = "CTC Frames -> 'HELLO' vs Truth 'HELLO' | CER=0.00",
      lineByLineExplanation = listOf(
        AiLineExplanation("if ch != blank and ch != prev:", "Collapses consecutive duplicate emissions while allowing real double letters like 'LL' separated by a `-` blank!"),
        AiLineExplanation("edit_distance(pred, truth) / len(truth)", "Normalizes insertions, deletions, and substitutions per reference character.")
      ),
      realWorldApplications = listOf("Automated receipt & invoice parsing", "Traffic toll ANPR license plates", "Digitizing archives for LLM RAG search"),
      advantages = listOf("Automates high-volume document entry and unlocks scanned PDFs for search"),
      disadvantages = listOf("Handwriting scrawl, warped glossy reflections, and complex multi-column tables degrade accuracy"),
      practicalUseCases = listOf("Extracting structured totals from expense receipts via PaddleOCR + LLM JSON formatting"),
      importantNotes = listOf("Notice why CTC needs a `blank` symbol (`-`): without a blank separator between consecutive frames, `'LL'` would collapse into `'L'` instead of `'LL'`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does CTC need a special blank token between repeated characters?", "Because CTC collapses identical adjacent frames (`HH -> H`), inserting a blank lets the model distinguish a single stretched `'L'` from double `'LL'` in `'HELLO'`.")
      ),
      practiceQuestions = listOf("Test `ctc_decode(list('HH-EE-L-LL-O'))` vs `'HELLO'` and print the non-zero CER."),
      mcqs = listOf(
        AiLessonMcq("In CTC OCR decoding, what is the predicted word for frames `['C','C','-','A','T','T']`?", listOf("CAT", "CCATT", "C-AT", "CA"), 0, "Adjacent duplicates collapse and blank `-` tokens are stripped."),
        AiLessonMcq("Which standard metric evaluates OCR transcription accuracy at the character level?", listOf("Character Error Rate (CER via edit distance)", "IoU", "BLEU-4", "Silhouette Score"), 0, "CER measures substitutions + insertions + deletions divided by ground-truth length.")
      )
    ),
    AiLesson(
      id = "ai_t_160", number = 160, module = AiModule.MODULE_10, level = AiLevel.ADVANCED,
      topicName = "Video Analytics & Object Tracking",
      introduction = "Video adds time: instead of re-identifying a car from scratch on every frame, tracking preserves persistent IDs (`Track #7`) across motion, blinks, and brief occlusions.",
      definition = "Multi-Object Tracking (MOT) associates frame-by-frame object detections across time into continuous trajectories using motion prediction (Kalman Filters) and visual appearance matching (Re-ID embeddings).",
      detailedExplanation = "Running YOLO independently on 30 FPS video loses identity whenever two pedestrians cross or flicker for 1 frame. Trackers like **SORT** and **ByteTrack** predict each track's next position using a Kalman velocity filter and solve optimal frame-to-frame assignment via the Hungarian Algorithm + IoU (and DeepSORT adds cosine appearance Re-ID features). Key metric: **MOTA / IDF1**.",
      completeConceptInfo = "Tracking Loop: Detect Boxes (Frame `t`) -> Kalman Predict Existing Tracks -> Cost Matrix (IoU + Re-ID) -> Match Pairs -> Update States & Age Missed Tracks.",
      importantTerminology = listOf(
        AiTermItem("Kalman Filter", "Bayesian linear estimator updating position & velocity (`x, y, vx, vy`) smoothly across noisy frame detections."),
        AiTermItem("ID Switch", "Failure when Tracker swaps `ID #4` onto another crossing object—penalized heavily in IDF1.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Motion-Only Trackers (SORT / ByteTrack)", "Ultra-fast Kalman + IoU matching; ByteTrack cleverly recovers low-confidence occluded boxes."),
        AiClassificationItem("Appearance + Motion (DeepSORT / BoT-SORT)", "Adds CNN Re-ID vectors to maintain IDs after longer camera occlusions.")
      ),
      workingPrinciples = "Detect Objects -> Extrapolate Track Boxes -> Compute Frame Cost Matrix -> Associate Best Pairs -> Spawn New / Retire Lost IDs.",
      architectureComponents = "Per-Frame Detector -> Velocity Kalman Predictor -> Association Matcher -> Active Track Registry.",
      syntax = """# Conceptual per-frame tracker step
tracks = kalman_predict(active_tracks)
matched, unmatched_dets = associate(tracks, detections, iou_thresh=0.3)""",
      exampleSummary = "Simulate constant-velocity prediction and nearest-center frame-to-frame track ID association across 3 video frames.",
      workingProgram = """# Simple Motion-Predicted Multi-Object Tracker (3 Frames)
frames = [
    [(10, 10), (80, 50)],
    [(15, 10), (84, 52)],
    [(20, 10), (88, 54)]
]
tracks = {}  # id -> (x, y, vx, vy)
next_id = 1

for f_idx, dets in enumerate(frames):
    # Predict next positions
    preds = {tid: (x + vx, y + vy) for tid, (x, y, vx, vy) in tracks.items()}
    assigned = []
    for dx, dy in dets:
        best_tid, best_d = None, 9999.0
        for tid, (px, py) in preds.items():
            if tid in assigned: continue
            d = ((dx - px)**2 + (dy - py)**2) ** 0.5
            if d < best_d and d < 15.0:
                best_tid, best_d = tid, d
        if best_tid is None:
            best_tid = next_id; next_id += 1
            tracks[best_tid] = (dx, dy, 0, 0)
        else:
            ox, oy, _, _ = tracks[best_tid]
            tracks[best_tid] = (dx, dy, dx - ox, dy - oy)
        assigned.append(best_tid)
    print(f"Frame {f_idx}: active tracks = {[(tid, tracks[tid][:2]) for tid in assigned]}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`supervision` / `ByteTrack` in production)"),
      executionInstructions = "Run `python video_tracker.py` to preserve consistent IDs across 3 moving frames.",
      sampleInput = "2 moving targets across 3 sequential frame detections",
      expectedOutput = """Frame 0: active tracks = [(1, (10, 10)), (2, (80, 50))]
Frame 1: active tracks = [(1, (15, 10)), (2, (84, 52))]
Frame 2: active tracks = [(1, (20, 10)), (2, (88, 54))]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("px, py = x + vx, y + vy", "Extrapolates where each object should arrive next frame based on past velocity."),
        AiLineExplanation("tracks[best_tid] = (dx, dy, dx - ox, dy - oy)", "Updates smooth position and measured velocity once matched.")
      ),
      realWorldApplications = listOf("Highway vehicle speed & line-crossing counts", "Sports player tactical heatmaps", "Retail foot-traffic analytics"),
      advantages = listOf("Smooths frame jitter, bridges brief 1–5 frame occlusions, enables trajectory counting"),
      disadvantages = listOf("Crowded intersections still suffer ID switches without strong Re-ID features"),
      practicalUseCases = listOf("Counting vehicles crossing a virtual highway line accurately without double counting"),
      importantNotes = listOf("Keep a `max_age` buffer (e.g., 30 frames) before deleting unmatched tracks so brief pillar occlusions keep the same ID."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What improvement made ByteTrack dramatically better than earlier SORT trackers?", "Instead of throwing away low-confidence YOLO boxes (often caused by partial occlusion), ByteTrack uses a second association pass to match them to active tracks.")
      ),
      practiceQuestions = listOf("Drop `(20, 10)` from Frame 2 temporarily to see how keeping predicted track state handles a missed frame."),
      mcqs = listOf(
        AiLessonMcq("Which filter predicts an object's position and velocity between consecutive video frames?", listOf("Kalman Filter", "Sobel Filter", "TF-IDF Filter", "JPEG Filter"), 0, "Kalman filters fuse linear motion predictions with noisy frame detections."),
        AiLessonMcq("What happens when two crossing pedestrians briefly trade tracking numbers?", listOf("An ID Switch error", "Gradient Explosion", "Token Overflow", "Color Inversion"), 0, "Track identity swaps degrade IDF1 and MOTA metrics.")
      )
    ),

    // ==================== MODULE 11: ROBOTICS AND INTELLIGENT SYSTEMS (161-168) ====================
    AiLesson(
      id = "ai_t_161", number = 161, module = AiModule.MODULE_11, level = AiLevel.INTERMEDIATE,
      topicName = "Introduction to AI Robotics",
      introduction = "Robotics gives Artificial Intelligence a physical body—closing the loop between digital perception and real-world mechanical motion under friction, gravity, and uncertainty.",
      definition = "AI Robotics combines mechatronic hardware (sensors, actuators, compute) with autonomous Sense–Plan–Act software loops so machines perceive environments and manipulate objects safely.",
      detailedExplanation = "Unlike chatbots operating in deterministic token text, robots face continuous physical laws, sensor noise, battery budgets, and strict real-time safety deadlines (10–1000 Hz control loops). Modern robotics layers deterministic low-level PID/torque safety controllers beneath AI perception, SLAM mapping, and Vision-Language-Action (VLA) high-level policies, coordinated through middleware like **ROS 2**.",
      completeConceptInfo = "The Embodied Loop: **Sense** (LiDAR, IMU, cameras) -> **Estimate** (pose, world map) -> **Plan** (path, grasp) -> **Act** (motor torque/velocity).",
      importantTerminology = listOf(
        AiTermItem("Sense–Plan–Act Loop", "Continuous feedback cycle reading physical sensors, updating plans, and commanding actuators."),
        AiTermItem("Sim-to-Real Gap", "Performance drop when policies trained in clean physics simulators meet real-world friction and lighting.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Wheeled & Mobile Robots", "Warehouse AMRs, autonomous delivery rovers, robot vacuums."),
        AiClassificationItem("Manipulators & Humanoids", "6-DOF factory robotic arms, surgical robots, bipedal generalists.")
      ),
      workingPrinciples = "Read Sensors -> Fuse World State -> Generate Collision-Free Trajectory -> Execute PID Motor Commands -> Repeat at Real-Time Hz.",
      architectureComponents = "Hardware Drivers (ROS 2) -> State Estimator -> Planner -> Low-Level Motor Controller -> Watchdog Safety E-Stop.",
      syntax = """# Classic Sense-Plan-Act Control Loop
while robot_active:
    sensor = read_sensors()
    cmd = planner.step(sensor, goal)
    send_motor_command(clamp_safe(cmd))""",
      exampleSummary = "Simulate a 1D robot cruising toward a target while stopping immediately via an obstacle safety reflex.",
      workingProgram = """# Autonomous Sense-Plan-Act Control Loop Simulation
pos, goal = 0.0, 10.0
obstacle_at = 6.0

for step in range(1, 12):
    lidar_dist = obstacle_at - pos if pos < obstacle_at else 99.0
    # Plan & Safety Clamp
    if lidar_dist <= 1.2:
        vel = 0.0
        status = "SAFETY_BRAKE"
    else:
        vel = min(1.5, goal - pos)
        status = "CRUISE"
    pos = round(pos + vel, 2)
    print(f"Step {step:02d} | Pos={pos:4.1f} | Lidar={lidar_dist:4.1f} | Vel={vel:3.1f} [{status}]")
    if status == "SAFETY_BRAKE":
        break""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`rclpy` / `ROS 2` on robot hardware)"),
      executionInstructions = "Run `python sense_plan_act.py` to observe reactive obstacle braking.",
      sampleInput = "Robot at 0.0 moving toward goal 10.0 with obstacle at 6.0",
      expectedOutput = """Step 01 | Pos= 1.5 | Lidar= 6.0 | Vel=1.5 [CRUISE]
Step 02 | Pos= 3.0 | Lidar= 4.5 | Vel=1.5 [CRUISE]
Step 03 | Pos= 4.5 | Lidar= 3.0 | Vel=1.5 [CRUISE]
Step 04 | Pos= 6.0 | Lidar= 1.5 | Vel=1.5 [CRUISE]
Step 05 | Pos= 6.0 | Lidar= 0.0 | Vel=0.0 [SAFETY_BRAKE]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if lidar_dist <= 1.2: vel = 0.0", "Safety reflex always overrides goal-seeking velocity when clearance drops below stopping distance."),
        AiLineExplanation("min(1.5, goal - pos)", "Proportional clamp prevents overshooting the target velocity.")
      ),
      realWorldApplications = listOf("Amazon/logistics warehouse tote robots", "Hospital surgical assistance arms", "Precision farm weeding drones"),
      advantages = listOf("Handles hazardous, repetitive, heavy, or microscopic precision tasks tirelessly"),
      disadvantages = listOf("High hardware cost, strict latency safety limits, brittle unstructured clutter handling"),
      practicalUseCases = listOf("Hardware watchdog timers halting motors if AI perception stops responding for >100 ms"),
      importantNotes = listOf("In physical robotics, always keep a deterministic, hardware-level safety stop independent of high-level neural models!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the Sim-to-Real gap and how do engineers close it?", "Physics engines oversimplify contact friction, motor backlash, and camera glare; engineers add **Domain Randomization** (randomizing lighting, mass, friction during simulation training) so policies generalize outdoors.")
      ),
      practiceQuestions = listOf("Notice Step 04 reached Pos 6.0 with Lidar 1.5; lower safe stopping threshold or deceleration so the robot halts *before* `pos == 6.0`."),
      mcqs = listOf(
        AiLessonMcq("What 3-step loop governs almost every autonomous physical robot?", listOf("Sense -> Plan -> Act", "Compile -> Link -> Zip", "Tokenize -> Embed -> Print", "Scrape -> Cache -> Drop"), 0, "Robots continuously sense physical state, plan safe motion, and actuate motors."),
        AiLessonMcq("How does Domain Randomization reduce the Sim-to-Real gap?", listOf("Varying friction, lighting, and mass during simulation training", "Turning off physics collisions", "Deleting sensor noise", "Locking a fixed random seed"), 0, "Randomizing simulator parameters prevents policies from memorizing idealized physics.")
      )
    ),
    AiLesson(
      id = "ai_t_162", number = 162, module = AiModule.MODULE_11, level = AiLevel.ADVANCED,
      topicName = "Robot Sensors & Perception Fusion",
      introduction = "Every single sensor lies differently: wheel encoders drift on slick floors, cameras blind in fog, and accelerometers wobble with electrical noise. Sensor fusion combines them into one trustworthy estimate.",
      definition = "Sensor Fusion statistically merges noisy, asynchronous readings from multiple physical modalities (LiDAR, RGB-D Cameras, IMU, GPS, Wheel Odometry) into a state estimate far more accurate than any sensor alone.",
      detailedExplanation = "An **IMU** measures fast high-rate acceleration/rotation (200+ Hz) but drifts slowly over minutes; **GPS / LiDAR** updates slower (1–20 Hz) with zero long-term drift. **Complementary Filters** and **Extended Kalman Filters (EKF)** weigh each sensor dynamically by inverse measurement variance (`1 / sigma^2`), giving smooth, zero-drift real-time localization.",
      completeConceptInfo = "Complementary Modalities: Camera (rich color/semantics, fails in darkness) + LiDAR (exact cm 3D geometry, fails in heavy fog) + Radar (penetrates rain/fog, coarse edges) + IMU (high-rate dead reckoning).",
      importantTerminology = listOf(
        AiTermItem("Inertial Measurement Unit (IMU)", "Combines gyroscopes (angular rate) and accelerometers (linear acceleration) for fast motion tracking."),
        AiTermItem("Kalman Gain", "Optimal weighting factor balancing trust between motion prediction and incoming noisy sensor measurements.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Early / Raw Fusion", "Project LiDAR 3D point clouds directly onto RGB pixels before neural inference."),
        AiClassificationItem("Late / State Fusion (EKF)", "Fuse filtered sensor pose estimates asynchronously via covariance weighting.")
      ),
      workingPrinciples = "Read Sensor A (`var_A`) & Sensor B (`var_B`) -> Compute Inverse-Variance Weights -> Fuse Minimum-Variance Estimate.",
      architectureComponents = "Time Synchronizer -> Coordinate Transform (TF) -> Covariance Weighting / EKF -> Fused State Vector.",
      syntax = """# Inverse-variance optimal fusion of 2 independent sensors
w1 = (1 / var1) / (1 / var1 + 1 / var2)
fused = w1 * z1 + (1 - w1) * z2""",
      exampleSummary = "Fuse a noisy Sonar reading and an accurate LiDAR reading via minimum-variance Kalman weighting.",
      workingProgram = """# Inverse-Variance Sensor Fusion (Sonar + LiDAR Distance)
def fuse_sensors(z_lidar, std_lidar, z_sonar, std_sonar):
    w_lidar = 1.0 / (std_lidar ** 2)
    w_sonar = 1.0 / (std_sonar ** 2)
    fused = (w_lidar * z_lidar + w_sonar * z_sonar) / (w_lidar + w_sonar)
    fused_std = (1.0 / (w_lidar + w_sonar)) ** 0.5
    return fused, fused_std, w_lidar / (w_lidar + w_sonar)

dist, err, lidar_weight = fuse_sensors(z_lidar=4.95, std_lidar=0.10, z_sonar=5.40, std_sonar=0.50)
print(f"Fused Distance={dist:.4f}m | Combined Std={err:.4f}m | LiDAR Trust={lidar_weight:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`robot_localization` / `filterpy` in production)"),
      executionInstructions = "Run `python sensor_fusion.py` to compute optimal inverse-variance fusion.",
      sampleInput = "LiDAR 4.95m (std 0.10m) + Sonar 5.40m (std 0.50m)",
      expectedOutput = "Fused Distance=4.9673m | Combined Std=0.0981m | LiDAR Trust=0.962",
      lineByLineExplanation = listOf(
        AiLineExplanation("1.0 / (std ** 2)", "Inverse variance (`precision`) assigns 25x higher trust to the 5x more accurate LiDAR."),
        AiLineExplanation("fused_std < min(std_lidar, std_sonar)", "Fusing two noisy measurements always reduces uncertainty below even the better sensor!")
      ),
      realWorldApplications = listOf("Waymo/Tesla camera + LiDAR + radar surround fusion", "Drone altitude fusion (Barometer + ToF + GPS)"),
      advantages = listOf("Eliminates single-sensor blind spots and dramatically lowers pose uncertainty"),
      disadvantages = listOf("Requires careful extrinsic calibration & hardware clock synchronization (PTP/PPS)"),
      practicalUseCases = listOf("Fusing noisy GPS with wheel encoders inside urban canyon tunnels"),
      importantNotes = listOf("Watch out for time skew! Fusing a 50ms-delayed camera frame with a fresh 0ms IMU packet at 60 mph creates over 1.3 meters of ghost misalignment."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do autonomous vehicles combine Cameras, LiDAR, and Radar instead of picking just one?", "Cameras read signs/colors cheaply, LiDAR gives exact 3D depth regardless of lighting, and Radar measures Doppler speed through rain/fog.")
      ),
      practiceQuestions = listOf("Simulate camera glare disabling LiDAR by boosting `std_lidar` to `2.0` and check how trust automatically shifts to Sonar."),
      mcqs = listOf(
        AiLessonMcq("In optimal linear sensor fusion, which sensor receives the higher weight?", listOf("The sensor with lower noise variance", "The sensor with the largest raw value", "The oldest timestamp", "Always the camera"), 0, "Optimal fusion weights each measurement inversely proportional to its noise variance."),
        AiLessonMcq("Which sensor directly penetrates thick fog and measures target relative velocity via Doppler shift?", listOf("Radar", "RGB Camera", "Ultrasonic mic", "Thermal paper"), 0, "Millimeter-wave Radar works reliably in adverse rain/fog weather.")
      )
    ),
    AiLesson(
      id = "ai_t_163", number = 163, module = AiModule.MODULE_11, level = AiLevel.ADVANCED,
      topicName = "Actuators & Kinematics Basics",
      introduction = "Once an AI arm decides *where* to pick up a coffee cup in 3D space, kinematics calculates the exact motor angles across elbows and wrists to place the gripper right there.",
      definition = "Actuators convert electrical/hydraulic commands into physical forces and motion, while Kinematics maps between joint motor angles (**Joint Space**) and physical gripper coordinates (**Cartesian Task Space**).",
      detailedExplanation = "**Forward Kinematics (FK)** is straightforward trigonometry: given joint angles `(theta1, theta2)`, where does the robotic fingertip sit? **Inverse Kinematics (IK)** solves the harder reverse puzzle: given a desired `(x, y, z)` cup target, what joint angles reach it cleanly without hitting singularities or joint stops? Closed-loop **PID controllers** then drive servo torque smoothly to reach those angles.",
      completeConceptInfo = "FK: `(theta_1, ..., theta_n) -> (x, y, z)` (Unique answer). IK: `(x, y, z) -> (theta_1, ..., theta_n)` (0, 1, or multiple solutions; solved via trigonometry or damped Jacobian iteration).",
      importantTerminology = listOf(
        AiTermItem("Degrees of Freedom (DOF)", "Number of independent controllable joints/axes (a full 3D pose arm typically needs >= 6 DOF)."),
        AiTermItem("PID Controller", "Feedback law blending Proportional (current error), Integral (steady-state drift), and Derivative (damping) terms.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Electric Servo / BLDC Motors", "Quiet, precise, high torque-to-weight joints for cobots and mobile wheels."),
        AiClassificationItem("Differential Drive vs Articulated Arm", "2-wheel `(v, omega)` mobile base vs multi-link serial arm chains.")
      ),
      workingPrinciples = "Target Pose -> Inverse Kinematics (Angles) -> Trajectory Smoother -> Joint PID Motor Torque Loop.",
      architectureComponents = "IK Solver -> Joint Limit Checker -> PID Servo Controller -> Encoder Feedback.",
      syntax = """# 2-Link Planar Forward Kinematics
x = L1 * cos(t1) + L2 * cos(t1 + t2)
y = L1 * sin(t1) + L2 * sin(t1 + t2)""",
      exampleSummary = "Compute 2-link robotic arm Forward Kinematics and a closed-form Inverse Kinematics check.",
      workingProgram = """# 2-Link Planar Robot Arm Forward & Inverse Kinematics
import math

L1, L2 = 1.0, 0.8
t1_deg, t2_deg = 30.0, 45.0
t1, t2 = math.radians(t1_deg), math.radians(t2_deg)

# Forward Kinematics: joint angles -> gripper (x, y)
x = L1 * math.cos(t1) + L2 * math.cos(t1 + t2)
y = L1 * math.sin(t1) + L2 * math.sin(t1 + t2)
print(f"FK ({t1_deg} deg, {t2_deg} deg) -> Gripper (x={x:.3f}, y={y:.3f})")

# Inverse Kinematics check using Law of Cosines
cos_t2 = (x**2 + y**2 - L1**2 - L2**2) / (2 * L1 * L2)
ik_t2 = math.acos(max(-1.0, min(1.0, cos_t2)))
ik_t1 = math.atan2(y, x) - math.atan2(L2 * math.sin(ik_t2), L1 + L2 * math.cos(ik_t2))
print(f"IK Recovered -> t1={math.degrees(ik_t1):.2f} deg, t2={math.degrees(ik_t2):.2f} deg")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python arm_kinematics.py` to verify FK-to-IK round-trip trigonometry.",
      sampleInput = "Link lengths L1=1.0, L2=0.8 at angles 30 deg & 45 deg",
      expectedOutput = """FK (30.0 deg, 45.0 deg) -> Gripper (x=1.073, y=1.273)
IK Recovered -> t1=30.00 deg, t2=45.00 deg""",
      lineByLineExplanation = listOf(
        AiLineExplanation("L1 * math.cos(t1) + L2 * math.cos(t1 + t2)", "Sums link vectors sequentially using cumulative world joint angle `(t1 + t2)`."),
        AiLineExplanation("Law of Cosines cos_t2", "Analytically solves elbow angle from radial target distance `r = sqrt(x^2 + y^2)`.")
      ),
      realWorldApplications = listOf("Pick-and-place factory assembly", "3D printer / CNC gantry motion", "Quadruped robot leg stepping"),
      advantages = listOf("Deterministic millisecond joint tracking when physical geometry is calibrated"),
      disadvantages = listOf("Kinematic singularities (fully outstretched arm) blow up Jacobian velocities"),
      practicalUseCases = listOf("Checking target distance `sqrt(x^2 + y^2) <= L1 + L2` before commanding an impossible grab"),
      importantNotes = listOf("Always verify target reachability (`|L1 - L2| <= r <= L1 + L2`) before solving IK so `acos` never crashes on out-of-reach goals!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the core difference between Forward Kinematics and Inverse Kinematics?", "Forward Kinematics maps known joint angles to a single end-effector position; Inverse Kinematics searches for joint angles that achieve a target position—which may have multiple, one, or zero valid solutions.")
      ),
      practiceQuestions = listOf("Try `(t1_deg=10, t2_deg=-40)` and note why an elbow-down vs elbow-up sign choice appears in IK."),
      mcqs = listOf(
        AiLessonMcq("What are the inputs and outputs of Inverse Kinematics (IK)?", listOf("Input: desired gripper pose -> Output: required joint angles", "Input: joint angles -> Output: battery voltage", "Input: camera pixels -> Output: class label", "Input: text prompt -> Output: JSON"), 0, "IK converts Cartesian workspace targets back into actuator joint angles."),
        AiLessonMcq("Which term in a PID motor controller suppresses overshoot and oscillation as the joint approaches its goal?", listOf("Derivative (D) term", "Integral windup", "Bias offset", "Step dropout"), 0, "The Derivative term reacts to error rate of change, acting like a virtual damper.")
      )
    ),
    AiLesson(
      id = "ai_t_164", number = 164, module = AiModule.MODULE_11, level = AiLevel.ADVANCED,
      topicName = "Localization & SLAM",
      introduction = "Put a rescue robot inside an unmapped collapsed building with zero GPS—it must somehow chart walls while simultaneously tracking its own coordinates on that brand-new map.",
      definition = "Simultaneous Localization and Mapping (**SLAM**) enables a mobile robot to construct a geometric map of an unknown environment while concurrently tracking its pose `(x, y, heading)` inside it.",
      detailedExplanation = "Pure wheel odometry accumulates compounding drift—after driving around a warehouse loop, the robot thinks it is 3 meters shifted! SLAM resolves drift via **Loop Closure**: recognizing a previously seen landmark/room corner and running global **Pose Graph Optimization** (or Particle Filtering) to snap the entire map trajectory cleanly into alignment.",
      completeConceptInfo = "Chicken-and-Egg Problem: Need a map to localize accurately, need accurate pose to build an unblurred map -> solved jointly via Factor Graphs or EKF/Particle SLAM.",
      importantTerminology = listOf(
        AiTermItem("Loop Closure", "Detecting a previously visited place so accumulated odometry drift can be corrected retroactively."),
        AiTermItem("Occupancy Grid", "2D/3D rasterized floorplan storing cell probabilities `P(occupied)` from 0.0 (free) to 1.0 (wall).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("LiDAR SLAM (Cartographer / LOAM)", "Centimeter-accurate 2D/3D occupancy maps immune to darkness."),
        AiClassificationItem("Visual / VI-SLAM (ORB-SLAM3)", "Lightweight camera + IMU tracking suitable for AR glasses and small drones.")
      ),
      workingPrinciples = "Predict Pose (Odometry/IMU) -> Scan Landmarks -> Match Existing Map Features -> Loop Closure Graph Optimization -> Update Occupancy Grid.",
      architectureComponents = "Front-End Feature Tracker -> Local Map Builder -> Loop Closure Detector -> Back-End Graph Optimizer.",
      syntax = """# Occupancy Grid Log-Odds Bayes Update
log_odds[cell] += log(p_hit / (1 - p_hit)) - prior_log_odds""",
      exampleSummary = "Track robot pose estimation drift from odometry and trigger a loop-closure correction upon re-observing a landmark.",
      workingProgram = """# Simplified Odometry Drift + Landmark Loop-Closure Correction
true_loop = [(0.0, 0.0), (5.0, 0.0), (5.0, 5.0), (0.0, 5.0), (0.0, 0.0)]
odom_steps = [(5.2, 0.1), (-0.1, 5.1), (-4.9, -0.2), (0.1, -5.1)]  # noisy wheel encoders

est_x, est_y = 0.0, 0.0
traj = [(est_x, est_y)]
for dx, dy in odom_steps:
    est_x += dx; est_y += dy
    traj.append((round(est_x, 2), round(est_y, 2)))

print("Drifted Odom Path:", traj)
# Loop closure: Landmark at origin observed directly -> distribute residual evenly!
err_x, err_y = traj[-1][0] - 0.0, traj[-1][1] - 0.0
corrected = [(round(p[0] - err_x * (i / 4), 2), round(p[1] - err_y * (i / 4), 2))
             for i, p in enumerate(traj)]
print(f"Loop-Closure Residual=({err_x:.2f}, {err_y:.2f}) -> Corrected End={corrected[-1]}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`slam_toolbox` / `ORB-SLAM3` on hardware)"),
      executionInstructions = "Run `python slam_loop_closure.py` to observe drift accumulation and loop-closure correction.",
      sampleInput = "Square loop trajectory with noisy wheel odometry",
      expectedOutput = """Drifted Odom Path: [(0.0, 0.0), (5.2, 0.1), (5.1, 5.2), (0.2, 5.0), (0.3, -0.1)]
Loop-Closure Residual=(0.30, -0.10) -> Corrected End=(0.0, 0.0)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("err_x, err_y = traj[-1] - origin", "Measures accumulated closed-loop drift once the robot revisits its start landmark."),
        AiLineExplanation("p[0] - err_x * (i / 4)", "Distributes pose graph residual smoothly backward along historical waypoints.")
      ),
      realWorldApplications = listOf("Robot vacuum home floorplan mapping", "Underground mine/tunnel drone inspection", "VR/AR headset 6-DOF inside-out tracking"),
      advantages = listOf("Operates fully autonomously indoors without GPS or external beacons"),
      disadvantages = listOf("Long featureless corridors confuse laser/visual scan matching"),
      practicalUseCases = listOf("Persisting serialized maps for AMCL fast localization on subsequent factory runs"),
      importantNotes = listOf("Once a warehouse map is built, switch from heavy SLAM to lightweight **AMCL localization** unless furniture shifts constantly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why can't a mobile robot rely on wheel encoders alone for indoor navigation?", "Even tiny 1% tire slip or wheel radius errors compound exponentially into meters of heading and position drift.")
      ),
      practiceQuestions = listOf("Print the intermediate corrected waypoints `[1..3]` to inspect how the rectangle closes cleanly."),
      mcqs = listOf(
        AiLessonMcq("What does the 'Loop Closure' step accomplish in SLAM?", listOf("Recognizes a revisited landmark to snap away accumulated drift errors", "Turns motors off permanently", "Encrypts LiDAR frames", "Increases camera exposure"), 0, "Loop closure enforces global trajectory consistency when returning to a mapped spot."),
        AiLessonMcq("What grid structure stores cell-by-cell free vs obstacle probabilities in 2D robot navigation?", listOf("Occupancy Grid", "Attention Matrix", "Confusion Matrix", "Token Trie"), 0, "Occupancy grids discretize space into occupied, free, and unknown cells.")
      )
    ),
    AiLesson(
      id = "ai_t_165", number = 165, module = AiModule.MODULE_11, level = AiLevel.ADVANCED,
      topicName = "Path & Motion Planning (A*, RRT)",
      introduction = "Knowing your map and coordinates is only half the battle—how does a robot chart the shortest obstacle-free route from kitchen to charger without getting trapped in U-shaped cul-de-sacs?",
      definition = "Path and Motion Planning computes a collision-free geometric route (or dynamically feasible trajectory) connecting a robot's current state to a goal state through configuration space.",
      detailedExplanation = "**A* (A-Star)** guarantees the optimal shortest discrete grid path by expanding nodes prioritized by `f(n) = g(n) + h(n)` (actual cost so far + admissible heuristic estimate to goal). For high-dimensional robotic arms (6–7 DOF) where grids explode exponentially, **RRT / RRT*** (Rapidly-exploring Random Trees) randomly samples configuration space and wires feasible collision-free branches.",
      completeConceptInfo = "Heuristics Rule: If `h(n) <= true_remaining_cost` (**admissible**), A* is mathematically guaranteed to find the shortest possible path!",
      importantTerminology = listOf(
        AiTermItem("Configuration Space (C-Space)", "Space of all robot joint angles/poses partitioned into free space `C_free` and obstacle collisions `C_obs`."),
        AiTermItem("Admissible Heuristic", "Optimistic distance estimate (e.g., Manhattan/Euclidean) that never overestimates true goal cost.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Graph Search (Dijkstra, A*, D*)", "Optimal shortest path on 2D/3D occupancy grids."),
        AiClassificationItem("Sampling-Based (RRT, RRT*, PRM)", "Scales smoothly to 6-DOF robot arms and non-holonomic car steering.")
      ),
      workingPrinciples = "Push Start to Min-Heap -> Pop Lowest `f = g + h` -> Expand Valid Free Neighbors -> Reconstruct Goal Parent Chain.",
      architectureComponents = "Obstacle Inflator (Robot Radius) -> Global Planner (A*/RRT*) -> Local Trajectory Smoother (DWA/MPC).",
      syntax = """# A* Priority Score
f_score = g_cost[neighbor] + heuristic(neighbor, goal)
heapq.heappush(open_set, (f_score, neighbor))""",
      exampleSummary = "Implement complete optimal A* shortest-path search around a wall barrier on a 2D occupancy grid.",
      workingProgram = """# A* Shortest Path Search on 2D Robot Occupancy Grid
import heapq

grid = [
    [0, 0, 1, 0, 0],
    [0, 0, 1, 0, 0],
    [0, 0, 1, 0, 0],
    [0, 0, 0, 0, 0],
]
start, goal = (0, 0), (0, 4)
R, C = len(grid), len(grid[0])

def h(a, b): return abs(a[0] - b[0]) + abs(a[1] - b[1])

pq = [(h(start, goal), 0, start)]
came_from, g_score = {start: None}, {start: 0}

while pq:
    _, g, cur = heapq.heappop(pq)
    if cur == goal:
        break
    for dr, dc in [(1,0), (-1,0), (0,1), (0,-1)]:
        nr, nc = cur[0] + dr, cur[1] + dc
        nxt = (nr, nc)
        if 0 <= nr < R and 0 <= nc < C and grid[nr][nc] == 0:
            ng = g + 1
            if ng < g_score.get(nxt, 9999):
                g_score[nxt] = ng
                came_from[nxt] = cur
                heapq.heappush(pq, (ng + h(nxt, goal), ng, nxt))

path, p = [], goal
while p is not None:
    path.append(p); p = came_from.get(p)
print("Optimal A* Path:", list(reversed(path)), "| Steps:", g_score[goal])""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`heapq`)"),
      executionInstructions = "Run `python astar_planner.py` to navigate cleanly beneath the vertical wall.",
      sampleInput = "4x5 grid with vertical obstacle wall at col 2 (rows 0..2)",
      expectedOutput = "Optimal A* Path: [(0, 0), (1, 0), (2, 0), (3, 0), (3, 1), (3, 2), (3, 3), (3, 4), (2, 4), (1, 4), (0, 4)] | Steps: 10",
      lineByLineExplanation = listOf(
        AiLineExplanation("h(a, b) = abs(...) + abs(...)", "Manhattan distance never overestimates 4-directional grid moves, guaranteeing optimality."),
        AiLineExplanation("heapq.heappop(pq)", "Always expands the lowest estimated total-cost `g + h` frontier cell next.")
      ),
      realWorldApplications = listOf("Warehouse AGV routing fleets", "6-DOF surgical & welding arm collision-free paths", "Video game NPC navigation meshes"),
      advantages = listOf("A* guarantees optimal grid paths; RRT scales gracefully into high dimensions"),
      disadvantages = listOf("Raw grid A* paths have sharp 90-degree corners requiring spline smoothing before wheel execution"),
      practicalUseCases = listOf("Inflating obstacle grids by `robot_radius + margin` before running A* so corners don't clip walls"),
      importantNotes = listOf("Always treat your robot as a point *only after* inflating walls in the costmap by the robot's physical half-width!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When would you choose RRT* over A* for robot motion planning?", "For a 7-DOF robotic arm (7 continuous joint dimensions), a uniform grid explodes to trillions of cells, making RRT* random sampling essential.")
      ),
      practiceQuestions = listOf("Allow 8-directional diagonal movement with step cost `1.414` and Euclidean `h(a,b)` to see a shorter natural route."),
      mcqs = listOf(
        AiLessonMcq("What condition must A*'s heuristic `h(n)` satisfy to guarantee finding the shortest possible path?", listOf("It must never overestimate the true remaining distance (admissible)", "It must always equal zero", "It must be negative", "It must exceed edge costs by 10x"), 0, "An admissible heuristic keeps optimal paths prioritized ahead of suboptimal branches."),
        AiLessonMcq("Which planner excels in 6-DOF or 7-DOF continuous robotic arm configuration spaces?", listOf("RRT / RRT*", "2D Bubble Sort", "BPE Tokenizer", "TF-IDF"), 0, "Sampling-based planners avoid the curse of dimensionality in high-DOF joints.")
      )
    ),
    AiLesson(
      id = "ai_t_166", number = 166, module = AiModule.MODULE_11, level = AiLevel.ADVANCED,
      topicName = "Autonomous Navigation Systems",
      introduction = "A static A* route isn't enough when a coworker steps directly into the hallway—true autonomous navigation unites global routing with reactive millisecond obstacle dodging.",
      definition = "Autonomous Navigation is an end-to-end software stack combining Localization, Global Costmaps, Local Planners (DWA / MPC / TEB), Recovery Behaviors, and Motion Control to navigate dynamic spaces safely.",
      detailedExplanation = "Industry stacks like **ROS 2 Nav2** separate planning into two timescales: a **Global Planner** updates the macro room-to-room path every ~1 Hz, while a **Local Controller** (like Dynamic Window Approach or Model Predictive Control) runs at 20 Hz considering live LiDAR hits, wheel turning radius, and braking momentum to dodge moving people smoothly.",
      completeConceptInfo = "Navigation Hierarchy: Mission Manager (Behavior Tree) -> Global Planner (A*/Smac) -> Local Controller (DWA/MPC) -> Smooth Twist `(v, omega)` -> Watchdog Safety.",
      importantTerminology = listOf(
        AiTermItem("Behavior Tree (BT)", "Modular reactive state tree coordinating Navigate -> Clear Costmap -> Spin Recovery -> Alert Operator."),
        AiTermItem("Dynamic Window Approach (DWA)", "Scores candidate short velocity arcs `(v, omega)` by goal heading, obstacle clearance, and forward speed.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classical Modular (Nav2)", "Explicit SLAM + Costmap + Planner + MPC Controller (transparent, verifiable)."),
        AiClassificationItem("End-to-End VLA / Neural Nav", "Direct camera/vision transformers predicting waypoints or steering actions.")
      ),
      workingPrinciples = "Update Costmap -> Compute Global Waypoint -> Sample Kinodynamic Trajectories -> Score Clearance & Goal Alignment -> Command Velocity.",
      architectureComponents = "Behavior Tree Engine -> Layered Costmaps -> Global/Local Planners -> Recovery Stack.",
      syntax = """# Local Controller Velocity Candidate Scoring
score = w_goal * heading_align + w_clear * min_obstacle_dist + w_speed * forward_vel""",
      exampleSummary = "Simulate a Dynamic Window Approach (DWA) local planner choosing the safest feasible velocity arc `(v, omega)` around a sudden obstacle.",
      workingProgram = """# Dynamic Window Approach (DWA) Local Velocity Scorer
import math

# Candidate (linear_vel v, angular_vel omega) trajectories
candidates = [(0.8, 0.0), (0.6, 0.6), (0.6, -0.6), (0.2, 0.0)]
obstacle = (1.2, 0.0)  # sudden box straight ahead!
goal = (4.0, 0.0)
dt = 1.0

best = None
for v, w in candidates:
    px, py = v * math.cos(w * dt), v * math.sin(w * dt)
    obs_dist = math.hypot(obstacle[0] - px, obstacle[1] - py)
    if obs_dist < 0.55:  # collision!
        print(f"Arc (v={v}, w={w:4.1f}) -> REJECTED (obs_dist={obs_dist:.2f}m)")
        continue
    goal_dist = math.hypot(goal[0] - px, goal[1] - py)
    score = 2.0 * obs_dist - 1.5 * goal_dist + 0.5 * v
    print(f"Arc (v={v}, w={w:4.1f}) -> End=({px:.2f},{py:.2f}) Clear={obs_dist:.2f}m Score={score:.2f}")
    if best is None or score > best[0]:
        best = (score, v, w)

print(f"Selected Safe Command: linear={best[1]} m/s, angular={best[2]} rad/s")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python dwa_local_planner.py` to observe how DWA steers smoothly around a centered obstacle.",
      sampleInput = "4 `(v, omega)` velocity candidates avoiding obstacle at `(1.2, 0.0)`",
      expectedOutput = """Arc (v=0.8, w= 0.0) -> REJECTED (obs_dist=0.40m)
Arc (v=0.6, w= 0.6) -> End=(0.50,0.34) Clear=0.78m Score=-3.40
Arc (v=0.6, w=-0.6) -> End=(0.50,-0.34) Clear=0.78m Score=-3.40
Arc (v=0.2, w= 0.0) -> End=(0.20,0.00) Clear=1.00m Score=-3.60
Selected Safe Command: linear=0.6 m/s, angular=0.6 rad/s""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if obs_dist < 0.55: continue", "Hard collision filter rejects straight-ahead `(v=0.8, w=0.0)` because it enters the safety bubble."),
        AiLineExplanation("score = 2.0 * obs_dist - 1.5 * goal_dist + 0.5 * v", "Balances detour safety margin against rapid forward progress toward the goal.")
      ),
      realWorldApplications = listOf("Hospital linen & medicine couriers", "Autonomous forklifts in mixed human warehouses", "Last-mile sidewalk delivery bots"),
      advantages = listOf("Combines long-horizon map optimality with nimble reactive collision avoidance"),
      disadvantages = listOf("Dynamic crowds ('freezing robot problem') require predictive human-motion modeling"),
      practicalUseCases = listOf("Configuring ROS 2 Behavior Trees to wait, back up, or clear stale costmap blobs when boxed in"),
      importantNotes = listOf("Always distinguish static map walls from transient dynamic costmap hits—otherwise a pedestrian walking past permanently seals the hallway map!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do navigation stacks split into a Global Planner and a Local Planner?", "Global planning handles macro mazes across whole buildings slowly (~1 Hz), while the Local Planner obeys motor acceleration limits and dodges sudden moving obstacles at 20+ Hz.")
      ),
      practiceQuestions = listOf("Shift the obstacle slightly left to `(1.2, 0.3)` and observe how DWA automatically prefers negative `w=-0.6` right-turn evasion."),
      mcqs = listOf(
        AiLessonMcq("What physical constraints do Local Planners like DWA/MPC obey that basic grid A* ignores?", listOf("Motor acceleration limits, turning radius, and braking momentum", "HTTP headers", "Token vocabulary size", "Loss precision in FP8"), 0, "Kinodynamic planners sample physically achievable velocity commands `(v, omega)`."),
        AiLessonMcq("In autonomous navigation, which structure coordinates wait/recover/reroute logic cleanly?", listOf("Behavior Tree", "Naive Bayes", "BPE Table", "Sobel Filter"), 0, "Behavior Trees compose modular fallback and sequence nodes cleanly for edge-case recoveries.")
      )
    ),
    AiLesson(
      id = "ai_t_167", number = 167, module = AiModule.MODULE_11, level = AiLevel.ADVANCED,
      topicName = "Reinforcement Learning in Robotics Control",
      introduction = "Programming 12 leg motors manually to walk up icy stairs or catch a spinning ball is nearly impossible—Reinforcement Learning lets robots discover agile, dynamic whole-body reflexes automatically in simulation.",
      definition = "RL in Robotics optimizes a continuous motor policy `pi(action | state)` via trial-and-error reward maximization (commonly PPO or SAC) inside high-speed parallel GPU physics simulators before zero-shot deployment.",
      detailedExplanation = "Instead of fragile hand-tuned gaits, Isaac Gym / MuJoCo simulates 4,096 quadruped robots simultaneously, rewarding forward speed while penalizing energy waste, jerky motor changes, and body falls. Domain randomization varies floor friction and payload weight across episodes so the exported lightweight MLP runs cleanly at 500 Hz onboard a real robot.",
      completeConceptInfo = "Sim-to-Real Recipe: Parallel Physics Engine (4096 envs) -> Reward Shaping (Task + Smoothness + Survival) -> Domain Randomization -> Action Filter -> 50–500 Hz Real Deployment.",
      importantTerminology = listOf(
        AiTermItem("Reward Shaping", "Designing balanced bonus/penalty terms so agents achieve goals gracefully without exploiting weird glitch movements."),
        AiTermItem("Teacher–Student Distillation", "Training an oracle teacher with privileged simulator terrain info, then distilling it into a camera/proprioception student.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("On-Policy Continuous RL (PPO)", "Massive parallel GPU rollouts for quadruped & humanoid locomotion."),
        AiClassificationItem("Off-Policy / Imitation + RL (SAC / ACT)", "Sample-efficient dexterous manipulation learning from real teleoperation demos.")
      ),
      workingPrinciples = "Observe Proprioception -> Sample Continuous Torque/Target Angles -> Physics Step -> Accumulate Shaped Reward -> Update Policy.",
      architectureComponents = "Proprioceptive Vector (Joints/IMU) -> Compact Actor MLP -> Action Clamp & Low-Pass Filter -> Joint PD Controller.",
      syntax = """# Reward shaping balance for locomotion
reward = r_forward - 0.01 * sum(tau**2) - 0.1 * tilt_penalty""",
      exampleSummary = "Train a tabular/linear bandit-style policy search with reward shaping balancing speed against energy smoothness on a 1D cart.",
      workingProgram = """# Simple Policy Search with Robotics Reward Shaping (Speed vs Energy & Safety)
target_x = 10.0

def evaluate_gain(k_p):
    x, total_reward = 0.0, 0.0
    for _ in range(8):
        err = target_x - x
        u = max(-3.0, min(3.0, k_p * err))  # actuator torque limit
        x += u
        dist_pen = 0.2 * abs(target_x - x)
        energy_pen = 0.05 * (u ** 2)        # penalize violent jitter!
        total_reward += (1.0 - dist_pen - energy_pen)
    return round(total_reward, 3), round(x, 2)

for k in [0.1, 0.4, 0.8, 1.5]:
    rew, final_x = evaluate_gain(k)
    print(f"Policy Gain kp={k} -> Shaped Reward={rew:6.3f}, Final Pos={final_x}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`isaaclab` / `stable-baselines3` in production)"),
      executionInstructions = "Run `python rl_robotics_reward.py` to compare aggressive vs smooth policy gains.",
      sampleInput = "4 proportional gain candidates reaching target 10.0",
      expectedOutput = """Policy Gain kp=0.1 -> Shaped Reward=-3.790, Final Pos=5.70
Policy Gain kp=0.4 -> Shaped Reward= 0.720, Final Pos=9.83
Policy Gain kp=0.8 -> Shaped Reward= 1.158, Final Pos=10.00
Policy Gain kp=1.5 -> Shaped Reward= 0.858, Final Pos=10.00""",
      lineByLineExplanation = listOf(
        AiLineExplanation("energy_pen = 0.05 * (u ** 2)", "Prevents aggressive bang-bang motor slamming; notice `kp=0.8` beats `kp=1.5` on shaped reward!"),
        AiLineExplanation("max(-3.0, min(3.0, ...))", "Enforces realistic physical actuator saturation bounds.")
      ),
      realWorldApplications = listOf("Quadruped robots climbing rubble & stairs (ANYmal/Spot)", "Dexterous in-hand Rubik's cube manipulation", "Drone racing champions"),
      advantages = listOf("Discovers fluid dynamic recovery behaviors impossible to hand-code"),
      disadvantages = listOf("Mis-specified reward terms lead to unintended 'reward hacking' exploits"),
      practicalUseCases = listOf("Penalizing rapid torque derivatives `|tau_t - tau_{t-1}|` to avoid overheating physical servos"),
      importantNotes = listOf("Never reward distance progress alone in physical robotics RL—without energy & smoothness penalties, policies oscillate violently at motor limits!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is 'Reward Hacking' in robotics RL, and give an example?", "The agent discovers an unintended loophole maximizing numeric score without doing the intended task—for example, flipping upside down immediately to end an episode early when every living step carries a negative penalty.")
      ),
      practiceQuestions = listOf("Increase `energy_pen` coefficient from `0.05` to `0.25` and check which `kp` wins when energy conservation dominates."),
      mcqs = listOf(
        AiLessonMcq("Why do robotics RL rewards include an energy/torque penalty like `-0.05 * u^2`?", listOf("To stop policies from vibrating or slamming physical motors aggressively", "To intentionally fail convergence", "To reduce GPU VRAM usage", "To sort sensor arrays"), 0, "Smoothness and energy penalties protect real actuators from destructive jitter."),
        AiLessonMcq("In Teacher–Student RL distillation for walking robots, what does the Teacher model see during simulation that the real Student lacks?", listOf("Privileged ground-truth terrain height and exact friction coefficients", "Random passwords", "Only future timestamps", "Raw audio clips"), 0, "Teachers exploit exact simulator ground truth, teaching a student that relies purely on onboard cameras/IMUs.")
      )
    ),
    AiLesson(
      id = "ai_t_168", number = 168, module = AiModule.MODULE_11, level = AiLevel.INTERMEDIATE,
      topicName = "Human-Robot Interaction (HRI)",
      introduction = "Robots no longer stay locked behind yellow factory cages—cobots, hospital assistants, and home bots now share hallways and worktables directly alongside humans.",
      definition = "Human-Robot Interaction (HRI) designs perceptual, conversational, spatial, and physical safety mechanisms enabling intuitive, predictable, and safe collaboration between people and machines.",
      detailedExplanation = "Effective HRI blends **Proxemics** (respecting personal space zones), **Intent Communication** (turn-signal LEDs, gaze, voice alerts before moving), **Shared Autonomy** (voice/gesture task instructions parsed by LLMs/VLAs), and strict force-limiting ISO/TS 15066 cobot standards so accidental contact stays gentle and harmless.",
      completeConceptInfo = "HRI Trust Formula: Predictable Trajectory + Clear Status Feedback (Audio/Visual) + Force-Limited Compliance + Instant Human Override.",
      importantTerminology = listOf(
        AiTermItem("Collaborative Robot (Cobot)", "Force- and torque-limited robot engineered to pause or yield gently on human contact without safety fences."),
        AiTermItem("Social Proxemics", "Adapting robot speed and passing distance across Intimate (<0.45m), Personal (<1.2m), and Social (>1.2m) zones.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Verbal & Multimodal HRI", "Speech, hand gestures, and gaze tracking for natural commanding."),
        AiClassificationItem("Physical & Social HRI", "Haptic hand-over collaboration and socially polite corridor yielding.")
      ),
      workingPrinciples = "Detect Human Proximity & Gaze -> Adjust Speed/Distance Zone -> Signal Next Intent -> Confirm Command Safely -> Hand Off / Navigate.",
      architectureComponents = "Person & Pose Tracker -> Proxemic Zone Speed Governor -> Multimodal LLM Command Parser -> Audio/LED Intent Display.",
      syntax = """# Proxemic Zone Speed Governor
if human_dist < 0.8: max_speed = 0.0   # Intimate pause
elif human_dist < 2.0: max_speed = 0.4 # Polite slow pass""",
      exampleSummary = "Implement a socially aware HRI speed & safety-cue governor adjusting robot motion across human proximity zones.",
      workingProgram = """# HRI Proxemics Speed & Intent Governor
def hri_policy(human_dist_m, human_gaze_towards_bot):
    if human_dist_m < 0.6:
        return 0.0, "PAUSE_AND_CHIME", "Yielding intimate space"
    elif human_dist_m < 1.8:
        speed = 0.35 if human_gaze_towards_bot else 0.20
        return speed, "LED_AMBER_SLOW", "Passing in personal zone"
    return 1.2, "LED_GREEN_CRUISE", "Clear social corridor"

for dist, gaze in [(3.5, False), (1.4, False), (1.4, True), (0.4, True)]:
    spd, signal, msg = hri_policy(dist, gaze)
    print(f"Dist={dist}m, Gaze={str(gaze):5} -> Speed={spd:3.2f}m/s | {signal} ({msg})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python hri_proxemics.py` to test gaze- and distance-aware speed control.",
      sampleInput = "4 human proximity and eye-gaze states",
      expectedOutput = """Dist=3.5m, Gaze=False -> Speed=1.20m/s | LED_GREEN_CRUISE (Clear social corridor)
Dist=1.4m, Gaze=False -> Speed=0.20m/s | LED_AMBER_SLOW (Passing in personal zone)
Dist=1.4m, Gaze=True  -> Speed=0.35m/s | LED_AMBER_SLOW (Passing in personal zone)
Dist=0.4m, Gaze=True  -> Speed=0.00m/s | PAUSE_AND_CHIME (Yielding intimate space)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("speed = 0.35 if human_gaze_towards_bot else 0.20", "Cuts passing speed nearly in half when approaching a pedestrian who hasn't spotted the robot yet."),
        AiLineExplanation("signal", "Explicit LED/audio indicators eliminate surprise and increase human comfort.")
      ),
      realWorldApplications = listOf("Factory cobot arm handoffs", "Restaurant & hotel room-service runners", "Rehabilitation exoskeleton assistance"),
      advantages = listOf("Builds user trust, reduces workplace anxiety, and enables seamless mixed teams"),
      disadvantages = listOf("False human-voice triggers or unpredictable child movements complicate corridor pacing"),
      practicalUseCases = listOf("Adding gentle spatial audio chimes and turn-blinker LEDs before autonomous deliveries turn corners"),
      importantNotes = listOf("Notice why gaze/attention awareness matters: walking behind someone who has their back turned requires extra clearance and an audible soft chime."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does a Cobot differ safety-wise from a traditional heavy industrial robot?", "Traditional robots require locked physical safety cages and run blind; cobots integrate joint torque/current sensing and compliant padding to halt cleanly on soft human contact.")
      ),
      practiceQuestions = listOf("Add a voice confirmation rule requiring `confirm == True` before delivering a fragile payload inside `0.6m`."),
      mcqs = listOf(
        AiLessonMcq("Why should a corridor delivery robot slow down more when passing someone facing *away* from it?", listOf("The person may step sideways unexpectedly without seeing the robot", "Cameras cannot detect backs of heads", "Motors overheat faster facing forward", "Wi-Fi weakens behind humans"), 0, "Unaware bystanders can shift unpredictably into the robot's path."),
        AiLessonMcq("What defines a Collaborative Robot (Cobot)?", listOf("Force-limited design with contact sensing enabling safe close work beside humans", "A cloud chatbot without arms", "A high-voltage caged welding arm", "An offline CSV parser"), 0, "Cobots regulate force and speed for direct human coexistence.")
      )
    )
  )
}
