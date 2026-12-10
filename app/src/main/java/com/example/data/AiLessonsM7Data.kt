package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM7Data {
  val lessons: List<AiLesson> = listOf(
    // ==================== MODULE 7: DEEP LEARNING & NEURAL NETWORKS (95-112) ====================
    AiLesson(
      id = "ai_t_095", number = 95, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Introduction to Deep Learning",
      introduction = "Deep Learning unlocked breakthroughs in vision, speech, translation, and Generative AI by letting stacked neural layers invent their own features directly from raw signals.",
      definition = "Deep Learning is a subfield of Machine Learning utilizing Artificial Neural Networks with multiple stacked hidden transformation layers (`depth >= 2`) trained end-to-end via gradient backpropagation.",
      detailedExplanation = "Instead of humans coding hand-tuned edge filters for images or grammar rules for English, Deep Learning stacks linear matrix projections with nonlinear activations. Early layers learn low-level edges/phonemes, middle layers compose shapes/phrases, and top layers classify concepts or generate fluent responses.",
      completeConceptInfo = "Modern Deep Learning Triad: Massive Data + Parallel GPU Compute + Scalable Residual/Attention Architectures.",
      importantTerminology = listOf(
        AiTermItem("Hierarchical Representation", "Layer-by-layer abstraction building edges -> textures -> objects."),
        AiTermItem("End-to-End Learning", "Optimizing feature extractors and final predictors jointly from one loss signal.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Feedforward & Convolutional (MLP, CNN)", "Tabular, images, spatial grid hierarchies."),
        AiClassificationItem("Sequence & Attention (RNN, LSTM, Transformer)", "Text, audio, video, multimodal context.")
      ),
      workingPrinciples = "Raw Tensor -> Stacked `Activation(W_l * h_{l-1} + b_l)` -> Loss -> Backpropagation via Chain Rule.",
      architectureComponents = "Input Embedding -> Hidden Representation Stack -> Task Output Head.",
      syntax = """# Stacking 2 hidden deep layers conceptually
h1 = relu(W1 @ x + b1)
h2 = relu(W2 @ h1 + b2)
out = W3 @ h2 + b3""",
      exampleSummary = "Propagate a feature input cleanly through a 3-layer Deep Neural Network forward pass in pure Python.",
      workingProgram = """# Hierarchical 3-Layer Neural Forward Pass
def relu(v): return [max(0.0, x) for x in v]
def dense(vec, weights, bias):
    return [sum(x * w for x, w in zip(vec, row)) + b for row, b in zip(weights, bias)]

x = [1.0, 2.0]
h1 = relu(dense(x, [[0.5, 0.3], [-0.4, 0.8]], [0.1, -0.2]))
h2 = relu(dense(h1, [[0.6, 0.4], [0.2, -0.5]], [0.0, 0.1]))
out = dense(h2, [[1.1, 0.7]], [0.05])[0]

print(f"Layer1={ [round(v,2) for v in h1] } -> Layer2={ [round(v,2) for v in h2] } -> Out={out:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python dl_intro.py` to trace layered hierarchical transformations.",
      sampleInput = "x=[1.0, 2.0]",
      sampleStdin = "",
      expectedOutput = "Layer1=[1.2, 1.0] -> Layer2=[1.12, 0.0] -> Out=1.282",
      lineByLineExplanation = listOf(
        AiLineExplanation("dense(vec, weights, bias)", "Computes affine linear projection `W * vec + b`."),
        AiLineExplanation("relu(...)", "Zeros negative channels, preserving nonlinear expressivity between hidden layers.")
      ),
      realWorldApplications = listOf("ChatGPT/Gemini LLMs", "Autonomous driving perception", "Whisper multilingual speech ASR"),
      advantages = listOf("Superhuman accuracy on raw images, audio, and natural language without manual feature rules"),
      disadvantages = listOf("Compute-intensive, data-hungry, less transparent without XAI tooling"),
      practicalUseCases = listOf("Selecting CNNs for images and Transformers for text"),
      importantNotes = listOf("Classical trees (XGBoost) still compete strongly on medium tabular tables; use Deep Learning when inputs have spatial, temporal, or linguistic structure."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What differentiates Deep Learning from classical ML feature engineering?", "Deep Learning discovers hierarchical intermediate features automatically via multi-layer training instead of relying solely on human-engineered attributes.")
      ),
      practiceQuestions = listOf("Test input `[-2.0, -1.0]` and inspect ReLU sparsity.", "Add a third hidden layer."),
      mcqs = listOf(
        AiLessonMcq("What defines a 'Deep' Neural Network compared to single-layer Logistic Regression?", listOf("Multiple stacked hidden representation layers", "Using CSV files", "Bigger fonts", "CPU clock speed"), 0, "Stacking multiple hidden layers learns hierarchical abstractions."),
        AiLessonMcq("Where does Deep Learning hold its decisive advantage?", listOf("10-row calculators", "Unstructured data: vision, audio, and language", "Sorting 50 numbers", "Static HTML"), 1, "Representation learning excels on dense unstructured signals.")
      )
    ),
    AiLesson(
      id = "ai_t_096", number = 96, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Biological vs Artificial Neurons",
      introduction = "Artificial neural networks drew early inspiration from brain synapses—yet modern Silicon architectures differ profoundly from biological wetware.",
      definition = "A Biological Neuron fires electrochemical action-potential spikes across branching dendrites and synapses when excitation passes threshold, whereas an Artificial Neuron computes weighted matrix sums `f(w^T x + b)` synchronously.",
      detailedExplanation = "Dendrites map loosely to weighted inputs `x_i * w_i`; synaptic strengths inspire learnable weights `w_i`; the cell soma threshold mirrors the activation function `f(z)`; and the axon maps to layer output. Crucial differences: human brains fire sparse asynchronous low-power spikes (~20 Watts total!) and learn continuously, while artificial ANNs run synchronous dense matrix math on 400W GPUs using backpropagation.",
      completeConceptInfo = "Analogy Guide: Dendrite = Inputs, Synapse = Weight `w`, Soma = Weighted Sum + Activation, Axon = Output Activation.",
      importantTerminology = listOf(
        AiTermItem("Synaptic Plasticity", "Biological strengthening/weakening of neuron connections analogous to weight updates."),
        AiTermItem("Action Potential vs Activation Float", "Biological all-or-nothing timing spikes vs continuous float32 neuron outputs.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Rate/Continuous Artificial Neurons (ANNs)", "Standard synchronous matrix float neurons."),
        AiClassificationItem("Spiking Neural Networks (SNNs)", "Neuromorphic research architectures mimicking biological spike timing.")
      ),
      workingPrinciples = "Compare weighted continuous sum `z = sum(w*x) + b` -> Activation vs biological spike threshold.",
      architectureComponents = "Input Signals (Dendrites) -> Synaptic Weights -> Soma Integrator -> Nonlinear Firing -> Axon Output.",
      syntax = """# Artificial neuron computing continuous firing response
response = activation(sum(w * x for w, x in zip(weights, inputs)) + bias)""",
      exampleSummary = "Model an artificial neuron side-by-side showing weighted input summation, bias offset, and threshold firing.",
      workingProgram = """# Artificial Neuron Simulation (Dendrites -> Weights -> Soma -> Axon)
import math

inputs = [0.9, 0.4, 0.2]          # Dendrite signals
synaptic_weights = [0.8, 0.5, -0.6] # Excitatory (+) and Inhibitory (-)
bias = -0.3

soma_sum = sum(x * w for x, w in zip(inputs, synaptic_weights)) + bias
axon_out = 1.0 / (1.0 + math.exp(-soma_sum))
print(f"Weighted Soma Potential={soma_sum:.2f} -> Firing Probability={axon_out:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python neuron_analogy.py` to compute excitatory vs inhibitory firing potential.",
      sampleInput = "3 inputs with positive & negative synaptic weights",
      sampleStdin = "",
      expectedOutput = "Weighted Soma Potential=0.50 -> Firing Probability=0.622",
      lineByLineExplanation = listOf(
        AiLineExplanation("synaptic_weights = [0.8, 0.5, -0.6]", "Positive weights excite neuron; negative weights inhibit firing."),
        AiLineExplanation("soma_sum = sum(...) + bias", "Integrates weighted signals plus baseline bias threshold.")
      ),
      realWorldApplications = listOf("Neuromorphic edge chips (Intel Loihi)", "All deep neural architectures"),
      advantages = listOf("Synchronous matrix batches exploit modern GPU parallel tensor hardware efficiently"),
      disadvantages = listOf("Consumes vastly more wattage than the 20-Watt human brain"),
      practicalUseCases = listOf("Understanding foundational neural network building blocks"),
      importantNotes = listOf("Do not over-literalize neuroscience metaphors—modern backpropagation has no direct confirmed equivalent in biological cortex!", "Think of artificial neurons simply as differentiable parameterized linear-plus-nonlinearity units."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Map biological neuron anatomy to artificial neural components.", "Dendrites -> Input features; Synapses -> Weights; Soma -> Weighted summation + bias + activation; Axon -> Layer output."),
        AiLessonInterviewQa("Name two major ways modern Deep Learning differs from the human brain.", "Brains operate asynchronously via low-power sparse spikes (~20W) with local plasticity, whereas GPUs run dense synchronous matrix float operations via global backpropagation.")
      ),
      practiceQuestions = listOf("Flip the inhibitory weight `-0.6` to `-3.0` and see firing drop.", "Replace Sigmoid with binary step threshold."),
      mcqs = listOf(
        AiLessonMcq("In the neuron analogy, what corresponds to biological synaptic strength?", listOf("Activation plot", "Learnable Weight `w`", "RAM clock", "Python version"), 1, "Synapses scale signal strength between neurons just as weights scale inputs."),
        AiLessonMcq("What do negative weights represent inside a neuron?", listOf("Memory leak", "Inhibitory suppression reducing firing probability", "Syntax warning", "Bias zeroing"), 1, "Negative weights pull pre-activation `z` downward, inhibiting neuron activation.")
      )
    ),
    AiLesson(
      id = "ai_t_097", number = 97, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "The Perceptron Model",
      introduction = "Invented by Frank Rosenblatt in 1957, the Perceptron was the very first trainable binary neural unit—establishing weight learning from mistakes.",
      definition = "The Perceptron is a single-layer linear binary classifier computing `y_hat = 1 if (w^T x + b >= 0) else 0` and updating weights strictly upon misclassified training points.",
      detailedExplanation = "When a Perceptron predicts correctly (`y - y_hat == 0`), weights stay untouched! Whenever it makes a mistake, the Perceptron learning rule shifts weights `w += lr * (y - y_hat) * x` toward the misclassified point. Rosenblatt proved the Perceptron Convergence Theorem: if classes ARE linearly separable, it finds a boundary in finite steps—but it famously stalls forever on `XOR`!",
      completeConceptInfo = "Perceptron Update Rule: `w_new = w_old + lr * (y_true - y_pred) * x`, `b_new = b_old + lr * (y_true - y_pred)`.",
      importantTerminology = listOf(
        AiTermItem("Step Activation", "Hard discontinuous threshold returning binary `0` or `1`."),
        AiTermItem("Perceptron Convergence Theorem", "Guarantees convergence whenever classes can be separated by one hyperplane.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Single-Layer Perceptron", "Linearly separable Boolean gates (AND, OR, NAND)."),
        AiClassificationItem("Multi-Layer Perceptron (MLP)", "Stacks differentiable layers to conquer non-linear boundaries (XOR).")
      ),
      workingPrinciples = "Forward step prediction -> Compute error `e = y - y_hat` -> Nudge `w += lr * e * x` only when `e != 0`.",
      architectureComponents = "Input Vector -> Weighted Dot Sum + Bias -> Hard Step Threshold -> Mistake-Driven Updater.",
      syntax = """# Classic Rosenblatt Perceptron update
error = y_true - y_pred
w = [wi + lr * error * xi for wi, xi in zip(w, x)]
b += lr * error""",
      exampleSummary = "Train a Rosenblatt Perceptron from scratch in Python to learn the logical `AND` gate in 5 epochs.",
      workingProgram = """# Training a Single-Layer Perceptron for the Logical AND Gate
data = [([0, 0], 0), ([0, 1], 0), ([1, 0], 0), ([1, 1], 1)]
w = [0.0, 0.0]
b, lr = 0.0, 0.2

for epoch in range(1, 7):
    mistakes = 0
    for x, y in data:
        pred = 1 if (w[0]*x[0] + w[1]*x[1] + b) >= 0 else 0
        err = y - pred
        if err != 0:
            w[0] += lr * err * x[0]
            w[1] += lr * err * x[1]
            b += lr * err
            mistakes += 1
    print(f"Epoch {epoch}: mistakes={mistakes}, w={[round(v,2) for v in w]}, b={b:.2f}")
    if mistakes == 0:
        break""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python perceptron.py` to watch the Perceptron converge to 0 mistakes.",
      sampleInput = "4 binary AND gate truth pairs",
      sampleStdin = "",
      expectedOutput = """Epoch 1: mistakes=2, w=[0.2, 0.2], b=-0.20
Epoch 2: mistakes=2, w=[0.4, 0.2], b=-0.20
Epoch 3: mistakes=1, w=[0.4, 0.4], b=-0.40
Epoch 4: mistakes=2, w=[0.4, 0.2], b=-0.40
Epoch 5: mistakes=1, w=[0.4, 0.4], b=-0.60
Epoch 6: mistakes=0, w=[0.4, 0.4], b=-0.60""",
      lineByLineExplanation = listOf(
        AiLineExplanation("pred = 1 if (w[0]*x[0] + w[1]*x[1] + b) >= 0 else 0", "Applies hard binary step threshold."),
        AiLineExplanation("if err != 0: w[0] += lr * err * x[0]", "Updates weights strictly upon misclassification.")
      ),
      realWorldApplications = listOf("Historical basis for modern neural nets", "Simple fast online linear binary thresholding"),
      advantages = listOf("Ultra-simple update rule guaranteed to converge on linearly separable classes"),
      disadvantages = listOf("Cannot solve non-linearly separable data (`XOR`) and cannot use gradient backpropagation because Step function derivative is zero everywhere"),
      practicalUseCases = listOf("Understanding why smooth differentiable activations replaced hard step functions"),
      importantNotes = listOf("Why couldn't backprop train original Perceptrons? Step functions have 0 derivative everywhere (and undefined jump at 0)—swapping Step for Sigmoid/ReLU made multi-layer backpropagation possible!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why can't a single-layer Perceptron solve the `XOR` problem?", "`XOR` classes `(0,0),(1,1)` vs `(0,1),(1,0)` cannot be separated by any single straight line."),
        AiLessonInterviewQa("Why did modern networks replace the Perceptron's hard Step function with Sigmoid and ReLU?", "Because gradient backpropagation requires smooth non-zero derivatives to assign credit across hidden layers.")
      ),
      practiceQuestions = listOf("Change labels to `OR` (`0,1,1,1`) and watch convergence.", "Test `XOR` (`0,1,1,0`) to observe why mistakes never settle to 0."),
      mcqs = listOf(
        AiLessonMcq("Under what condition does the Perceptron Convergence Theorem guarantee 0 training errors?", listOf("Always on every dataset", "Whenever training classes are linearly separable", "Only on RGB images", "Only when bias=0"), 1, "Linear separability guarantees finite convergence."),
        AiLessonMcq("Why does backpropagation fail on a hard Step threshold neuron?", listOf("Derivative is zero everywhere flat, stopping gradient flow", "Requires 100GB VRAM", "Python disallows `if`", "Weights double infinitely"), 0, "Zero slope provides no directional gradient signal.")
      )
    ),
    AiLesson(
      id = "ai_t_098", number = 98, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Multi-Layer Perceptron (MLP)",
      introduction = "Stacking hidden layers of differentiable nonlinear neurons turns simple linear hyperplanes into a Universal Function Approximator.",
      definition = "A Multi-Layer Perceptron (MLP) is a fully connected feedforward artificial neural network comprising an Input Layer, one or more Hidden Layers with nonlinear activations, and an Output Layer trained via backpropagation.",
      detailedExplanation = "Every unit in layer `l` connects to every unit in `l - 1` (`Dense` / `Linear` layer). According to the Universal Approximation Theorem, even one sufficiently wide nonlinear hidden layer can approximate any smooth continuous function! In practice, deeper narrower MLPs represent compositional features far more efficiently than shallow ultra-wide nets.",
      completeConceptInfo = "Parameter Count of a Dense Layer `(n_in -> n_out)`: `(n_in * n_out) + n_out` (weights plus biases).",
      importantTerminology = listOf(
        AiTermItem("Fully Connected (`Dense`/`Linear`) Layer", "Every neuron reads every activation from the preceding layer."),
        AiTermItem("Universal Approximation Theorem", "Theoretical guarantee that nonlinear MLPs can approximate continuous functions arbitrarily closely.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Tabular Classifier MLP", "Dense -> ReLU -> Dropout -> Softmax/Sigmoid."),
        AiClassificationItem("Transformer Feed-Forward Network (FFN)", "Two-layer MLP embedded inside every Transformer block!")
      ),
      workingPrinciples = "Input -> Hidden1 `ReLU(W1 x + b1)` -> ... -> Output Head -> Loss -> Backprop.",
      architectureComponents = "Input Layer -> Hidden Dense Stacks -> Output Head.",
      syntax = """# Total trainable parameter count across MLP layers
params = sum((d_in * d_out) + d_out for d_in, d_out in layer_dims)""",
      exampleSummary = "Compute exact trainable parameter counts and execute a 2-layer MLP forward pass classifying nonlinear coordinates.",
      workingProgram = """# MLP Architecture Parameter Calculator & Forward Inference
import math

layers = [(4, 16), (16, 8), (8, 3)]  # 4 inputs -> 16 -> 8 -> 3 classes
total_params = sum(in_d * out_d + out_d for in_d, out_d in layers)
print(f"MLP Architecture {layers} Total Trainable Params: {total_params}")

def relu(z): return max(0.0, z)
x = [0.5, -1.0, 2.0, 0.3]
# Simulated single hidden layer projection of size 2
h = [relu(sum(v * 0.25 for v in x) + 0.1), relu(sum(v * -0.1 for v in x) + 0.4)]
logits = [h[0]*1.2 + h[1]*0.3, h[0]*-0.2 + h[1]*1.5, 0.1]
exps = [math.exp(v) for v in logits]
probs = [round(e / sum(exps), 3) for e in exps]
print(f"Hidden={ [round(v,2) for v in h] } -> Softmax Probs={probs}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python mlp_demo.py` to inspect parameter calculations and layer forward flow.",
      sampleInput = "4-feature vector into [4 -> 16 -> 8 -> 3] spec",
      sampleStdin = "",
      expectedOutput = """MLP Architecture [(4, 16), (16, 8), (8, 3)] Total Trainable Params: 243
Hidden=[0.55, 0.22] -> Softmax Probs=[0.464, 0.281, 0.255]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("in_d * out_d + out_d", "Counts `weights + bias` parameters per layer: `(4*16+16) + (16*8+8) + (8*3+3) = 80 + 136 + 27 = 243`."),
        AiLineExplanation("exps = [math.exp(v) ...]", "Turns raw class logits cleanly into normalized probabilities summing to 1.")
      ),
      realWorldApplications = listOf("Transformer Feed-Forward Network (FFN) sublayers inside GPT/BERT", "Multi-modal fusion classification heads"),
      advantages = listOf("Learns arbitrary nonlinear decision manifolds end-to-end"),
      disadvantages = listOf("Dense connections ignore spatial translation symmetry on raw high-res images (blowing up parameter count vs CNNs)"),
      practicalUseCases = listOf("Classification heads atop pretrained embeddings"),
      importantNotes = listOf("Notice why dense MLPs shouldn't consume raw `1000x1000x3` images directly: just a single 100-neuron hidden layer would require `300,000,000` parameters!", "CNNs fix that via local weight sharing."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How many trainable parameters are in a Dense layer mapping 64 inputs to 32 outputs with bias?", "`64 * 32 + 32 = 2,080` parameters."),
        AiLessonInterviewQa("What happens if you build a 10-layer MLP with NO activation functions?", "Multiplying linear matrices `W10 * ... * W1 * x` mathematically collapses into a single linear matrix—unable to solve curved boundaries.")
      ),
      practiceQuestions = listOf("Verify the parameter formula manually on `[(4, 16), (16, 8), (8, 3)]`: `80 + 136 + 27 = 243`, and extend it with a `(3, 2)` output head."),
      mcqs = listOf(
        AiLessonMcq("How many parameters exist in a `Linear(10, 5)` layer with bias?", listOf("15", "50", "55", "60"), 2, "`10 * 5` weights + `5` biases = `55` parameters."),
        AiLessonMcq("Why must hidden MLP layers include nonlinear activations like ReLU?", listOf("Add color", "Otherwise stacked linear matrices collapse into one simple linear transformation", "Reduce disk bytes", "Disable biases"), 1, "Nonlinearity unlocks universal curved boundary approximation.")
      )
    ),
    AiLesson(
      id = "ai_t_099", number = 99, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Activation Functions",
      introduction = "Activation Functions inject nonlinearity into neural networks, governing gradient health, neuron sparsity, and probability calibration.",
      definition = "Activation Functions are nonlinear elementwise transformations (`ReLU`, `LeakyReLU`, `GELU`, `Tanh`, `Sigmoid`, `Softmax`) applied to neuron pre-activations `z = Wx + b`.",
      detailedExplanation = "`ReLU(z) = max(0, z)` solves vanishing gradients on positive inputs and yields sparse fast activations; `GELU` smoothes ReLU probabilistically and powers modern Transformers (GPT/BERT); `Tanh` centers outputs cleanly in `(-1, 1)` for RNN gates; `Sigmoid` and `Softmax` calibrate final binary/multi-class probabilities.",
      completeConceptInfo = "Default Choices: Hidden CNN/MLP -> `ReLU`; Hidden Transformer -> `GELU`/`SwiGLU`; Binary Output -> `Sigmoid`; Multi-class Output -> `Softmax`; Regression Output -> None (Linear).",
      importantTerminology = listOf(
        AiTermItem("`GELU` (Gaussian Error Linear Unit)", "Smooth probabilistic cousin of ReLU favored in GPT, BERT, and ViT."),
        AiTermItem("Dead Neuron", "ReLU unit stuck outputting 0 forever due to large negative bias.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Hidden Layer Activations", "`ReLU`, `LeakyReLU`, `GELU`, `SiLU/Swish`, `Tanh`."),
        AiClassificationItem("Output Head Activations", "`Sigmoid` (multi-label/binary), `Softmax` (mutually exclusive classes), Identity (regression).")
      ),
      workingPrinciples = "Transform raw affine score `z` smoothly or piecewise-linearly prior to downstream layers or loss.",
      architectureComponents = "Linear Projection `z` -> Nonlinear Activation `f(z)` -> Downstream Layer.",
      syntax = """relu = lambda z: max(0.0, z)
leaky_relu = lambda z, a=0.01: z if z > 0 else a * z
tanh = math.tanh""",
      exampleSummary = "Compare ReLU, LeakyReLU, Sigmoid, Tanh, and GELU outputs across positive and negative pre-activations.",
      workingProgram = """# Comparing Modern Neural Activation Functions
import math

def sigmoid(z): return 1.0 / (1.0 + math.exp(-z))
def relu(z): return max(0.0, z)
def leaky_relu(z, alpha=0.01): return z if z > 0 else alpha * z
def gelu(z): return 0.5 * z * (1.0 + math.erf(z / math.sqrt(2.0)))

for z in [-2.0, 0.0, 2.0]:
    print(f"z={z:4.1f} -> ReLU={relu(z):5.2f} | Leaky={leaky_relu(z):5.2f} | GELU={gelu(z):5.2f} | Sigmoid={sigmoid(z):5.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python activations.py` to compare curves across positive, zero, and negative inputs.",
      sampleInput = "z in [-2.0, 0.0, 2.0]",
      sampleStdin = "",
      expectedOutput = """z=-2.0 -> ReLU= 0.00 | Leaky=-0.02 | GELU=-0.05 | Sigmoid= 0.12
z= 0.0 -> ReLU= 0.00 | Leaky= 0.00 | GELU= 0.00 | Sigmoid= 0.50
z= 2.0 -> ReLU= 2.00 | Leaky= 2.00 | GELU= 1.95 | Sigmoid= 0.88""",
      lineByLineExplanation = listOf(
        AiLineExplanation("leaky_relu(z, alpha=0.01)", "Preserves tiny negative gradient slope so neurons recover from negative weights."),
        AiLineExplanation("gelu(z)", "Uses Gaussian CDF curve `erf()` for smooth differentiability around zero.")
      ),
      realWorldApplications = listOf("Transformers (GELU/SwiGLU)", "ResNets/CNNs (ReLU)", "LSTM gating (Sigmoid + Tanh)"),
      advantages = listOf("Choosing matching output activations yields calibrated predictions cleanly"),
      disadvantages = listOf("Placing Softmax inside PyTorch `CrossEntropyLoss` double-applies Softmax silently (common bug!)"),
      practicalUseCases = listOf("Wiring clean output layers for Binary vs Multi-class vs Multi-label tasks"),
      importantNotes = listOf("PyTorch Gotcha: `nn.CrossEntropyLoss()` ALREADY applies `LogSoftmax` internally—pass raw linear logits, NOT Softmax output!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compare Softmax vs Sigmoid for multi-label vs multi-class tasks.", "Softmax produces mutually exclusive class probabilities summing to 1 (single-label e.g., Dog OR Cat); Independent Sigmoids let an image hold multiple simultaneous tags (Beach AND Sunset)."),
        AiLessonInterviewQa("Why do GPT and BERT prefer GELU/SwiGLU over classic Sigmoid in hidden layers?", "Sigmoid suffers from severe vanishing gradients and non-zero centering, whereas GELU stays smooth around 0 without saturating positive signals.")
      ),
      practiceQuestions = listOf("Implement `swish(z) = z * sigmoid(z)` cleanly.", "Verify multi-class Softmax outputs sum to `1.0`."),
      mcqs = listOf(
        AiLessonMcq("Which output activation fits predicting 10 mutually exclusive digit classes `0..9`?", listOf("ReLU", "Softmax", "Linear Identity", "Tanh"), 1, "Softmax maps 10 raw logits into probabilities summing cleanly to 1.0."),
        AiLessonMcq("Which activation solves the Dying ReLU problem by keeping a small negative slope?", listOf("Step", "LeakyReLU", "Binary", "ZeroMask"), 1, "LeakyReLU keeps `alpha * z` for negative inputs so gradients survive.")
      )
    ),
    AiLesson(
      id = "ai_t_100", number = 100, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Loss Functions in Deep Learning",
      introduction = "A neural network optimizes strictly whatever scalar number its Loss Function assigns—pick the wrong loss and training stalls or optimizes the wrong goal.",
      definition = "A Loss Function (Cost Function) quantifies the differentiable scalar discrepancy between predicted outputs `y_hat` and ground truth `y`, guiding backpropagation updates.",
      detailedExplanation = "Regression uses **MSE** (penalizes large outlier errors quadratically), **MAE/L1** (robust median estimation), or **Huber Loss** (quadratic near zero, linear far away combining both!). Classification uses **Binary Cross-Entropy** or **Categorical Cross-Entropy** (`-log p_true`), heavily punishing overconfident mistakes. Language Models train via next-token Cross-Entropy (`exp(loss)` = Perplexity!).",
      completeConceptInfo = "Always guard `log(p)` with `max(p, 1e-12)` in manual code so `log(0)` never explodes to `-inf` / `NaN`.",
      importantTerminology = listOf(
        AiTermItem("Cross-Entropy Loss", "`-sum(y_true * log(y_pred))`, measuring surprise distance from true probability distribution."),
        AiTermItem("Huber Loss", "Smooth hybrid acting like MSE for tiny residuals and MAE for extreme outliers.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Regression Losses", "MSE (L2), MAE (L1), Huber / SmoothL1."),
        AiClassificationItem("Classification & Metric Losses", "Binary/Categorical Cross-Entropy, Focal Loss, Contrastive InfoNCE.")
      ),
      workingPrinciples = "Forward logits -> Compute scalar Loss `L(y, y_hat)` -> Differentiate `dL/dy_hat` cleanly.",
      architectureComponents = "Model Logits + Ground Truth -> Numerical Safe Loss Criterion -> Gradient Seed.",
      syntax = """# Safe binary cross entropy loss
loss = -(y * math.log(max(p, 1e-9)) + (1 - y) * math.log(max(1 - p, 1e-9)))""",
      exampleSummary = "Compare MSE vs MAE sensitivity on outlier spikes and calculate Cross-Entropy surprise penalty cleanly.",
      workingProgram = """# Loss Functions Comparison: MSE vs MAE & Cross-Entropy Penalty
import math

errors = [1.0, 1.0, 10.0]  # Last point is an outlier
mse = sum(e ** 2 for e in errors) / len(errors)
mae = sum(abs(e) for e in errors) / len(errors)

p_confident_right, p_confident_wrong = 0.95, 0.05
ce_good = -math.log(p_confident_right)
ce_bad = -math.log(p_confident_wrong)

print(f"Regression with Outlier: MSE={mse:.2f} vs Robust MAE={mae:.2f}")
print(f"Cross-Entropy: Confident Right={ce_good:.3f} vs Confident Wrong={ce_bad:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python loss_functions.py` to compare quadratic vs linear outlier penalties and log-loss spikes.",
      sampleInput = "errors=[1, 1, 10], p=0.95 vs 0.05",
      sampleStdin = "",
      expectedOutput = """Regression with Outlier: MSE=34.00 vs Robust MAE=4.00
Cross-Entropy: Confident Right=0.051 vs Confident Wrong=2.996""",
      lineByLineExplanation = listOf(
        AiLineExplanation("mse = sum(e ** 2 ...)", "Squares the `10.0` error to `100.0`, pulling MSE up sharply to `34.0`."),
        AiLineExplanation("-math.log(0.05)", "Assigns steep `2.996` penalty when true class was predicted with only 5% probability.")
      ),
      realWorldApplications = listOf("Object detection SmoothL1 box localization + Focal class loss", "LLM next-token cross-entropy pretraining"),
      advantages = listOf("Sharp `-log(p)` gradient cures slow sigmoid convergence on wrong predictions"),
      disadvantages = listOf("Cross-Entropy is vulnerable to mislabeled outliers unless regularized with Label Smoothing"),
      practicalUseCases = listOf("Selecting Huber Loss when target pricing logs have dirty outlier spikes"),
      importantNotes = listOf("Check label smoothing (`0.1`) and Focal Loss (`(1-p)^gamma * CE`) when training imbalanced object detectors!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Cross-Entropy outperform MSE for classification?", "Cross-Entropy cancels flat sigmoid gradient saturation via `dL/dz = p - y`, producing large corrective gradients when confidence is completely wrong."),
        AiLessonInterviewQa("When should you swap MSE for MAE or Huber Loss?", "When continuous targets contain extreme noisy outliers whose squared residuals would hijack regression slopes.")
      ),
      practiceQuestions = listOf("Implement Huber Loss with cutoff `delta = 2.0`.", "Compute Perplexity `math.exp(ce_loss)` for an LLM token."),
      mcqs = listOf(
        AiLessonMcq("Which regression loss reduces vulnerability to extreme target outliers while staying smooth near zero?", listOf("MSE", "Huber Loss", "Cross-Entropy", "Hinge"), 1, "Huber switches from quadratic MSE inside `delta` to linear MAE outside `delta`."),
        AiLessonMcq("As predicted probability for the true class drops toward `0.01`, Cross-Entropy Loss `-log(p)`:", listOf("Drops to 0", "Grows sharply large, driving strong corrective gradients", "Turns negative", "Becomes constant"), 1, "`-log(0.01) = 4.6` strongly penalizes confident errors.")
      )
    ),
    AiLesson(
      id = "ai_t_101", number = 101, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Forward Propagation",
      introduction = "During every training batch and live user request, inputs cascade layer-by-layer through Forward Propagation to produce predictions and intermediate cached activations.",
      definition = "Forward Propagation computes layer outputs sequentially from input `X` through intermediate hidden linear+activation steps `a^(l) = g(W^(l) a^(l-1) + b^(l))` to final output `y_hat` and loss `L`.",
      detailedExplanation = "During **Inference**, forward propagation immediately discards intermediate layer activations to keep RAM tiny. During **Training**, forward propagation caches intermediate `z^(l)` and `a^(l)` tensors cleanly in memory because Backpropagation requires those exact cached values to evaluate Chain-Rule derivatives backward!",
      completeConceptInfo = "RAM Trade-off: Activations cached during Forward Prop dominate GPU VRAM during large-batch LLM training (`Activation Checkpointing` recomputes them to save memory!).",
      importantTerminology = listOf(
        AiTermItem("Pre-Activation `z` & Activation `a`", "`z = Wx + b` before nonlinearity; `a = activation(z)` after nonlinearity."),
        AiTermItem("Activation Cache", "Intermediate forward tensors retained temporarily until `.backward()` finishes.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Training Forward Pass", "Caches intermediate `z` and `a` tensors for gradient computation."),
        AiClassificationItem("Inference Forward Pass (`no_grad`)", "Streams forward memory-light with no activation graph retained.")
      ),
      workingPrinciples = "`a0 = x` -> Loop layers `l=1..L`: `z_l = W_l @ a_{l-1} + b_l; a_l = g(z_l)` -> Compute Loss `L(a_L, y)`.",
      architectureComponents = "Input Tensor -> Affine Matrix Step -> Nonlinear Activation -> Activation Cache -> Loss.",
      syntax = """z1 = w1 * x + b1
a1 = relu(z1)
loss = 0.5 * (w2 * a1 + b2 - y) ** 2""",
      exampleSummary = "Trace Forward Propagation step-by-step storing exact intermediate `(z1, a1, y_hat, loss)` caches.",
      workingProgram = """# Tracing Forward Propagation with Explicit Activation Caching
x, y_true = 2.0, 10.0
w1, b1 = 1.5, -0.5
w2, b2 = 3.0, 1.0

z1 = w1 * x + b1
a1 = max(0.0, z1)             # ReLU activation cached for backprop
y_hat = w2 * a1 + b2          # Output linear prediction
loss = 0.5 * (y_hat - y_true) ** 2

cache = {"x": x, "z1": z1, "a1": a1, "y_hat": y_hat}
print("Forward Cache:", cache)
print(f"Predicted={y_hat:.2f}, Loss={loss:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python forward_prop.py` to inspect intermediate cached values before backprop.",
      sampleInput = "x=2.0, target=10.0",
      sampleStdin = "",
      expectedOutput = """Forward Cache: {'x': 2.0, 'z1': 2.5, 'a1': 2.5, 'y_hat': 8.5}
Predicted=8.50, Loss=1.125""",
      lineByLineExplanation = listOf(
        AiLineExplanation("z1 = w1 * x + b1; a1 = max(0.0, z1)", "Computes hidden layer pre-activation and ReLU output."),
        AiLineExplanation("cache = {...}", "Saves intermediate values required immediately afterward by Backpropagation.")
      ),
      realWorldApplications = listOf("Autograd graph recording inside PyTorch & TensorFlow", "Gradient Checkpointing in LLM training"),
      advantages = listOf("Predictable sequential matrix execution ideal for GPU Tensor Cores"),
      disadvantages = listOf("Retaining huge batch activation caches hits GPU Out-Of-Memory unless batch size or checkpointing tunes RAM"),
      practicalUseCases = listOf("Calculating exact forward shapes and memory usage per layer"),
      importantNotes = listOf("Notice why PyTorch `with torch.no_grad():` speeds up evaluation: it skips retaining the `cache` computation graph completely!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does neural training consume far more GPU VRAM than running inference on the exact same model weights?", "Training stores Optimizer states (Adam m/v) PLUS Forward Activation Caches across every layer until backward passes complete."),
        AiLessonInterviewQa("What is Activation / Gradient Checkpointing?", "Trading ~30% extra compute to drop intermediate forward caches and recompute them on-the-fly during `.backward()`, fitting larger batches in VRAM.")
      ),
      practiceQuestions = listOf("Verify why `z1 = -1.0` sets `a1 = 0.0` cleanly.", "Extend the forward trace with a second hidden unit."),
      mcqs = listOf(
        AiLessonMcq("Why must training forward passes cache intermediate activations `(z, a)`?", listOf("Print prettier charts", "Backpropagation needs them during Chain-Rule gradient calculation", "Save hard drive files", "Skip matrix multiplication"), 1, "Local layer derivatives depend directly on forward inputs and activations."),
        AiLessonMcq("What technique trades extra compute to shrink forward activation VRAM during large training runs?", listOf("Activation Checkpointing", "One-Hot Encoding", "PCA", "CSV Streaming"), 0, "Gradient checkpointing recomputes dropped forward activations during backward passes.")
      )
    ),
    AiLesson(
      id = "ai_t_102", number = 102, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Backpropagation Algorithm",
      introduction = "Backpropagation is the algorithmic cornerstone of modern Deep Learning—efficiently computing gradients for millions of weights in a single backward sweep.",
      definition = "Backpropagation (Backward-Mode Automatic Differentiation) applies the Calculus Chain Rule backward from final Loss `L` to input weights, reusing upstream error signals `dL/dz` cleanly without redundant computation.",
      detailedExplanation = "Without Backpropagation, estimating slopes for 1 billion parameters via finite differences would take 1 billion separate forward runs per training step! Reverse-mode autodiff flips that completely: ONE forward pass + ONE backward sweep computes exact gradients for ALL billion parameters simultaneously in `O(1)` forward-pass cost.",
      completeConceptInfo = "Chain-rule recurrence: `dL/dW_l = dL/dz_l @ a_{l-1}^T`; `dL/da_{l-1} = W_l^T @ dL/dz_l`.",
      importantTerminology = listOf(
        AiTermItem("Reverse-Mode Autodiff", "Computing scalar loss sensitivity backward across all operations in a single reverse pass."),
        AiTermItem("Upstream Gradient (`delta`)", "Incoming error sensitivity `dL/da_l` arriving from later layers.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Static Backprop", "Pre-compiled reverse graph (TensorFlow XLA)."),
        AiClassificationItem("Dynamic Autograd", "On-the-fly reverse tape (PyTorch Autograd).")
      ),
      workingPrinciples = "Start at `dL/dy_hat` -> Multiply local activation derivative -> Compute `dL/dW` and pass `dL/da_prev` upstream -> Update weights.",
      architectureComponents = "Scalar Loss -> Reverse Topological Sort -> Local VJP (Vector-Jacobian Products) -> `.grad` Buffers.",
      syntax = """# Exact backward chain-rule pass for 2-layer scalar chain
dL_dy = y_hat - y_true
dL_dw2 = dL_dy * a1
dL_da1 = dL_dy * w2
dL_dz1 = dL_da1 * (1.0 if z1 > 0 else 0.0)
dL_dw1 = dL_dz1 * x""",
      exampleSummary = "Continue Topic 101's forward pass by executing exact Backpropagation gradients and weight update in pure Python.",
      workingProgram = """# Complete Backpropagation Chain-Rule Step & Weight Update
x, y_true = 2.0, 10.0
w1, b1 = 1.5, -0.5
w2, b2 = 3.0, 1.0
lr = 0.05

# 1) Forward pass
z1 = w1 * x + b1
a1 = max(0.0, z1)
y_hat = w2 * a1 + b2
loss_before = 0.5 * (y_hat - y_true) ** 2

# 2) Backward pass (Chain Rule!)
dL_dy = y_hat - y_true
dL_dw2, dL_db2 = dL_dy * a1, dL_dy
dL_da1 = dL_dy * w2
dL_dz1 = dL_da1 * (1.0 if z1 > 0 else 0.0)
dL_dw1, dL_db1 = dL_dz1 * x, dL_dz1

# 3) Gradient Descent step
w1 -= lr * dL_dw1; b1 -= lr * dL_db1
w2 -= lr * dL_dw2; b2 -= lr * dL_db2
loss_after = 0.5 * (w2 * max(0.0, w1 * x + b1) + b2 - y_true) ** 2

print(f"Grads -> dL/dw2={dL_dw2:.2f}, dL/dw1={dL_dw1:.2f}")
print(f"Loss Before={loss_before:.3f} -> Loss After Backprop Update={loss_after:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python backprop.py` to watch Backpropagation immediately cut error from 1.125 -> 0.018.",
      sampleInput = "Single 2-layer example (x=2.0, y=10.0)",
      sampleStdin = "",
      expectedOutput = """Grads -> dL/dw2=-3.75, dL/dw1=-9.00
Loss Before=1.125 -> Loss After Backprop Update=0.018""",
      lineByLineExplanation = listOf(
        AiLineExplanation("dL_dy = y_hat - y_true", "Derivative of `0.5 * (y_hat - y)^2` seeds reverse chain rule."),
        AiLineExplanation("dL_dz1 = dL_da1 * (1.0 if z1 > 0 else 0.0)", "Multiplies upstream error by local ReLU derivative."),
        AiLineExplanation("w1 -= lr * dL_dw1", "Updates early input weight cleanly using propagated sensitivity.")
      ),
      realWorldApplications = listOf("Engine behind every trained neural network (CNNs, Transformers, Diffusion)"),
      advantages = listOf("Computes exact gradients for millions of weights in ~2x forward runtime"),
      disadvantages = listOf("Deep chains can vanish (`<1`) or explode (`>1`) without Residuals, LayerNorm/BatchNorm, and ReLU/GELU"),
      practicalUseCases = listOf("Diagnosing zero `.grad` bugs when detached tensors break the autograd chain"),
      importantNotes = listOf("Remember: `Backpropagation` is ONLY the gradient computation algorithm; `Gradient Descent / Adam` is the optimizer using those gradients to update weights!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the difference between Backpropagation and Gradient Descent?", "Backpropagation efficiently computes partial derivatives `dLoss/dw` using the Chain Rule; Gradient Descent (or Adam) uses those gradients to step weights downward."),
        AiLessonInterviewQa("Why does reverse-mode autodiff beat forward-mode for neural networks?", "Neural nets map millions of input parameters down to 1 scalar Loss—reverse-mode computes all millions of gradients in ONE backward sweep.")
      ),
      practiceQuestions = listOf("Verify numerical derivative `(loss(w1+h)-loss(w1-h))/(2h)` matches `-9.00`!", "Loop for 3 steps and inspect convergence."),
      mcqs = listOf(
        AiLessonMcq("How many backward passes does reverse-mode Backpropagation need to compute gradients for 10 million parameters toward 1 scalar loss?", listOf("10 million passes", "1 single backward sweep", "1,000 passes", "Cannot compute"), 1, "Reverse-mode autodiff calculates gradients for every parameter in one backward sweep."),
        AiLessonMcq("If `z1 = -2.0` passes through `ReLU`, what gradient reaches `w1` during backprop?", listOf("Double upstream gradient", "0.0 (gated off by ReLU derivative = 0)", "-1.0", "Infinite"), 1, "ReLU blocks negative paths cleanly with local derivative 0.")
      )
    ),
    AiLesson(
      id = "ai_t_103", number = 103, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Optimizers (SGD, Momentum, Adam)",
      introduction = "Choosing the right neural optimizer can halve training time and transform stuck flat curves into smooth rapid convergence.",
      definition = "Neural Optimizers update model weights from computed `.grad` vectors using momentum smoothing (`SGD+Momentum`), per-weight adaptive RMS scaling (`RMSProp`), or combined adaptive moments with decoupled weight decay (`Adam` / `AdamW`).",
      detailedExplanation = "`SGD + Momentum` converges tightly with great test generalization on vision ResNets when paired with Cosine Annealing schedules. `Adam` (`beta1=0.9, beta2=0.999`) adapts step scale per weight automatically, dominating NLP, Transformers, and sparse gradients. `AdamW` fixes L2 decay scaling inside Adam, making it today's default LLM optimizer.",
      completeConceptInfo = "Bias correction in Adam: early steps divide moments by `(1 - beta^t)` so zero-initialized averages don't bias early epochs near zero!",
      importantTerminology = listOf(
        AiTermItem("First & Second Moments (`m`, `v`)", "Exponential moving averages of gradient mean and uncentered variance per weight."),
        AiTermItem("Weight Decay (`AdamW`)", "Shrinking weights slightly (`w *= 1 - lr*wd`) independently of adaptive gradient normalization.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classic Momentum Family", "`SGD`, `SGD + Momentum`, `Nesterov`."),
        AiClassificationItem("Adaptive Moment Family", "`AdaGrad`, `RMSProp`, `Adam`, `AdamW`.")
      ),
      workingPrinciples = "Update `m = b1*m + (1-b1)*g`; `v = b2*v + (1-b2)*g^2`; bias-correct `(m_hat, v_hat)`; step `w -= lr * m_hat / (sqrt(v_hat) + eps)`.",
      architectureComponents = "`.grad` -> Moment Buffers `(m, v)` -> Bias Correction -> Decoupled Weight Update.",
      syntax = """# Core AdamW per-step formula
m = b1 * m + (1 - b1) * g
v = b2 * v + (1 - b2) * (g * g)
w -= lr * (m_hat / (math.sqrt(v_hat) + eps) + wd * w)""",
      exampleSummary = "Implement a complete bias-corrected AdamW optimizer step in pure Python converging smoothly.",
      workingProgram = """# Implementing Exact AdamW Optimizer Step in Pure Python
import math

w, m, v = 5.0, 0.0, 0.0
lr, b1, b2, eps, wd = 0.5, 0.9, 0.999, 1e-8, 0.01

for t in range(1, 6):
    g = 2.0 * (w - 1.0)  # Gradient of (w - 1)^2, minimum at w=1.0
    m = b1 * m + (1 - b1) * g
    v = b2 * v + (1 - b2) * (g * g)
    m_hat = m / (1 - b1 ** t)
    v_hat = v / (1 - b2 ** t)
    w = w * (1 - lr * wd) - lr * (m_hat / (math.sqrt(v_hat) + eps))
    print(f"Step {t}: grad={g:.3f} -> AdamW updated w={w:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python adamw_optimizer.py` to trace bias-corrected moment steps.",
      sampleInput = "Starting w=5.0 targeting minimum w=1.0",
      sampleStdin = "",
      expectedOutput = """Step 1: grad=8.000 -> AdamW updated w=4.475
Step 2: grad=6.950 -> AdamW updated w=3.956
Step 3: grad=5.912 -> AdamW updated w=3.446
Step 4: grad=4.892 -> AdamW updated w=2.950
Step 5: grad=3.900 -> AdamW updated w=2.473""",
      lineByLineExplanation = listOf(
        AiLineExplanation("m_hat = m / (1 - b1 ** t)", "Corrects startup bias when `m` initializes at zero."),
        AiLineExplanation("w = w * (1 - lr * wd) - ...", "Applies decoupled AdamW weight decay cleanly outside variance normalization.")
      ),
      realWorldApplications = listOf("Training virtually all LLMs, ViTs, and Diffusion models (`AdamW`)"),
      advantages = listOf("Needs far less learning-rate babying than raw SGD on complex deep landscapes"),
      disadvantages = listOf("Stores extra `m` and `v` FP32 state tensors per weight (`+8 bytes/param`), stressing large-LLM memory"),
      practicalUseCases = listOf("Using 8-bit AdamW (`bitsandbytes`) when fine-tuning LLMs on consumer GPUs"),
      importantNotes = listOf("Why did `Step 1` move by `~0.5 = lr` despite steep `grad = 8.0`? Look at the math: `m_hat / sqrt(v_hat)` cancels initial step scale to `~+/-1`, making Adam immune to sudden gradient explosions!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Adam need `(1 - beta1^t)` bias correction?", "At `t=1`, since `m0=0` and `beta1=0.9`, `m1 = 0.1*g` is 10x smaller than true gradient scale; dividing by `1 - 0.9 = 0.1` restores proper magnitude immediately."),
        AiLessonInterviewQa("Compare Adam vs AdamW.", "Original Adam folds L2 penalty inside the adaptive denominator (weakening regularization on large gradients); AdamW decouples weight decay directly onto weights.")
      ),
      practiceQuestions = listOf("Compare `wd=0.0` vs `wd=0.1` after 20 steps.", "Remove bias correction at Step 1 and check distortion."),
      mcqs = listOf(
        AiLessonMcq("How many extra optimizer state buffers per trainable parameter does standard Adam maintain?", listOf("0", "1", "2 (first moment m + second moment v)", "10"), 2, "Adam tracks running mean `m` and variance `v` per weight."),
        AiLessonMcq("Which optimizer is the current default for Transformers and LLMs?", listOf("Naive Perceptron", "AdamW", "K-Means", "OLS"), 1, "AdamW fixes weight decay scaling and handles sparse text gradients smoothly.")
      )
    ),
    AiLesson(
      id = "ai_t_104", number = 104, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Regularization and Dropout",
      introduction = "Deep neural nets pack millions of weights capable of memorizing random noise—Regularization and Dropout force networks to learn robust distributed patterns.",
      definition = "Regularization techniques (L1/L2 Weight Decay, Inverted Dropout, Label Smoothing, Data Augmentation, Early Stopping) constrain model capacity or inject training noise to slash overfitting variance.",
      detailedExplanation = "During training, **Inverted Dropout** randomly zeroes hidden activations with probability `p` and scales survivors by `1 / (1 - p)`—forcing neurons never to co-adapt lazily onto one teammate. Crucially, during inference (`model.eval()`), Dropout switches completely OFF so predictions stay deterministic and need no extra scaling math!",
      completeConceptInfo = "Why Inverted Scaling `1 / (1 - p)` during training? Because scaling at training time leaves test-time forward inference fast and untouched!",
      importantTerminology = listOf(
        AiTermItem("Inverted Dropout", "Zeroing random units during training while scaling active survivors by `1 / (1 - p)`."),
        AiTermItem("Co-Adaptation", "Hidden neurons lazily memorizing fragile dependencies only working with specific neighbor neurons.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Weight & Loss Penalties", "L2 Weight Decay, Label Smoothing."),
        AiClassificationItem("Stochastic & Data Techniques", "Dropout, DropPath, Random Flip/Crop Data Augmentation, Early Stopping.")
      ),
      workingPrinciples = "Train: `mask = (rand > p) / (1 - p); h_out = h * mask`. Eval: `h_out = h`.",
      architectureComponents = "Hidden Activation -> Train-Only Stochastic Mask -> Scaled Next Layer.",
      syntax = """# Inverted Dropout (active only when training=True)
if training:
    keep = [1.0/(1-p) if rng.random() >= p else 0.0 for _ in h]
    h = [a * m for a, m in zip(h, keep)]""",
      exampleSummary = "Implement deterministic seeded Inverted Dropout verifying expected activation sum preservation between Train and Eval modes.",
      workingProgram = """# Inverted Dropout Implementation (Train vs Inference Mode)
import random

def apply_dropout(activations, p=0.25, training=True, seed=42):
    if not training or p <= 0.0:
        return list(activations)
    rng = random.Random(seed)
    scale = 1.0 / (1.0 - p)
    return [round(a * scale, 2) if rng.random() >= p else 0.0 for a in activations]

h = [1.0, 2.0, 3.0, 4.0]
print("Train (p=0.25):", apply_dropout(h, p=0.25, training=True))
print("Eval  (off):   ", apply_dropout(h, p=0.25, training=False))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`random`)"),
      executionInstructions = "Run `python dropout_demo.py` to inspect inverted scaling during training vs clean eval output.",
      sampleInput = "h=[1.0, 2.0, 3.0, 4.0], p=0.25",
      sampleStdin = "",
      expectedOutput = """Train (p=0.25): [1.33, 0.0, 4.0, 5.33]
Eval  (off):    [1.0, 2.0, 3.0, 4.0]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if not training: return list(activations)", "Disables dropout cleanly during validation/inference."),
        AiLineExplanation("scale = 1.0 / (1.0 - p)", "Amplifies surviving activations (`1 / 0.75 = 1.33x`) so expected total magnitude matches Eval.")
      ),
      realWorldApplications = listOf("Preventing overfitting in Transformers (`dropout=0.1`) & MLPs (`0.2..0.5`)", "MC-Dropout uncertainty estimation"),
      advantages = listOf("Acts like cheap approximate ensembling of exponentially many thinned sub-networks"),
      disadvantages = listOf("Slightly slows training convergence; rarely needed inside BatchNorm convolutional stacks compared to dense heads"),
      practicalUseCases = listOf("Taming high-variance MLP & Transformer overfitting gaps"),
      importantNotes = listOf("Forgetting `model.eval()` in PyTorch causes fluctuating non-deterministic test predictions because Dropout stays ON!", "Apply heavy Data Augmentation before relying solely on high Dropout."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Explain why Inverted Dropout multiplies surviving neurons by `1 / (1 - p)` during training.", "To keep expected activation sum constant between training (when `p` neurons vanish) and inference (when 100% stay active without extra runtime scaling)."),
        AiLessonInterviewQa("Should Dropout remain ON or OFF during validation testing?", "OFF (`model.eval()`), except intentionally in Monte Carlo Dropout uncertainty sampling.")
      ),
      practiceQuestions = listOf("Increase `p=0.5` and observe `scale=2.0` survival boost.", "Check average activation sum across 1,000 random seeds."),
      mcqs = listOf(
        AiLessonMcq("With Dropout rate `p = 0.5` active during training, Inverted Dropout scales remaining activations by:", listOf("0.5", "1.0", "2.0", "0.0"), 2, "`1 / (1 - 0.5) = 2.0` preserves expected layer sum."),
        AiLessonMcq("What happens if you leave Dropout enabled during production inference?", listOf("Random silent drops cause noisy inconsistent predictions", "Model compiles faster", "Accuracy doubles", "Weights turn into integers"), 0, "Inference expects deterministic outputs via `model.eval()`.")
      )
    ),
    AiLesson(
      id = "ai_t_105", number = 105, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Batch Normalization",
      introduction = "As early neural layers shift weights during training, downstream layers chase a constantly moving target distribution—Normalization stabilizes deep architectures dramatically.",
      definition = "Batch Normalization (`BatchNorm`) normalizes layer activations across each mini-batch to zero mean and unit variance (`(x - mu_B) / sqrt(var_B + eps)`), then applies learnable scale `gamma` and shift `beta` parameters.",
      detailedExplanation = "BatchNorm smooths the optimization landscape so higher learning rates converge rapidly without explosion. Notice a crucial distinction vs **Layer Normalization (`LayerNorm`)**: BatchNorm normalizes across the Batch dimension (ideal for CNN image batches, unstable on batch_size=1 or variable sequence lengths!), whereas `LayerNorm` normalizes across the Features of each individual sample (the standard inside every Transformer!).",
      completeConceptInfo = "Inference Behavior: BatchNorm freezes running exponential moving averages `(running_mean, running_var)` instead of single-sample batch statistics!",
      importantTerminology = listOf(
        AiTermItem("`gamma` and `beta`", "Learnable scale & shift restoring representational flexibility if non-zero mean is helpful."),
        AiTermItem("BatchNorm vs LayerNorm", "Across batch samples (CNNs) vs across feature channels per token (Transformers/LLMs).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("BatchNorm (CV / CNNs)", "Normalizes per channel across mini-batch samples."),
        AiClassificationItem("LayerNorm / RMSNorm (LLMs / Transformers)", "Normalizes per token across hidden dimensions—independent of batch size!")
      ),
      workingPrinciples = "`x_hat = (x - batch_mean) / sqrt(batch_var + eps)`; `y = gamma * x_hat + beta`.",
      architectureComponents = "Linear/Conv Layer -> Norm (Mean/Var + Affine `gamma, beta`) -> Activation.",
      syntax = """# Layer Normalization across one sample's feature vector
mu = sum(x) / len(x)
std = math.sqrt(sum((v - mu)**2 for v in x)/len(x) + 1e-5)
normed = [gamma * ((v - mu)/std) + beta for v in x]""",
      exampleSummary = "Implement both BatchNorm (across batch samples per feature) and LayerNorm (across features per sample) to contrast them clearly.",
      workingProgram = """# BatchNorm vs LayerNorm Side-by-Side on a (2 samples x 3 features) Matrix
import math

batch = [[10.0, 20.0, 30.0],
         [14.0, 24.0, 34.0]]

def normalize_vec(vals, eps=1e-5):
    mu = sum(vals) / len(vals)
    std = math.sqrt(sum((v - mu) ** 2 for v in vals) / len(vals) + eps)
    return [round((v - mu) / std, 3) for v in vals]

# LayerNorm: normalizes EACH sample row across its 3 features
layer_norm = [normalize_vec(row) for row in batch]
# BatchNorm: normalizes EACH feature column across the 2 samples
bn_cols = [normalize_vec([batch[r][c] for r in range(2)]) for c in range(3)]
batch_norm = [[bn_cols[c][r] for c in range(3)] for r in range(2)]

print("LayerNorm (per-sample):", layer_norm)
print("BatchNorm (per-feature across batch):", batch_norm)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python normalization_layers.py` to inspect exact axis differences between LayerNorm and BatchNorm.",
      sampleInput = "2x3 batch matrix",
      sampleStdin = "",
      expectedOutput = """LayerNorm (per-sample): [[-1.225, 0.0, 1.225], [-1.225, 0.0, 1.225]]
BatchNorm (per-feature across batch): [[-1.0, -1.0, -1.0], [1.0, 1.0, 1.0]]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("[normalize_vec(row) for row in batch]", "LayerNorm computes stats independently per single sample row (works even at batch size 1!)."),
        AiLineExplanation("normalize_vec([batch[r][c] ...])", "BatchNorm computes stats vertically across samples per feature column.")
      ),
      realWorldApplications = listOf("ResNet/ConvNet stabilization (BatchNorm)", "GPT/Llama/BERT blocks (LayerNorm & RMSNorm)"),
      advantages = listOf("Allows drastically higher learning rates, stabilizes gradients, acts as mild regularizer"),
      disadvantages = listOf("BatchNorm degrades severely with tiny batches (`batch_size <= 4`) where sample variance is noisy"),
      practicalUseCases = listOf("Choosing LayerNorm/GroupNorm over BatchNorm for small-batch detection/LLMs"),
      importantNotes = listOf("Note: Putting `bias=True` directly before a BatchNorm layer is redundant because BatchNorm subtracts the mean anyway (`beta` replaces bias)!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do Transformers (LLMs) use LayerNorm / RMSNorm instead of BatchNorm?", "Text sequences vary in length and LLM training often uses small micro-batches; LayerNorm computes stats independently per token vector with zero batch-size dependency."),
        AiLessonInterviewQa("What does BatchNorm use during inference (`model.eval()`) instead of live batch stats?", "It uses frozen running averages of training mean and variance so single-image inference stays deterministic.")
      ),
      practiceQuestions = listOf("Implement RMSNorm (`x / sqrt(mean(x^2) + eps)`), removing mean subtraction just like LLaMA!", "Compare RMSNorm speed."),
      mcqs = listOf(
        AiLessonMcq("Along which dimension does `LayerNorm` normalize in Transformers?", listOf("Across different examples in the batch", "Across hidden features within each individual token/sample", "Across dataset files", "Across epochs"), 1, "LayerNorm operates per-sample across its feature channels."),
        AiLessonMcq("Why does `BatchNorm` behave poorly at `batch_size = 1`?", listOf("Variance of 1 item is 0, destabilizing batch estimates", "Python forbids size 1", "Outputs become strings", "GPU shuts down"), 0, "Single-sample batch variance collapses, making batch statistics meaningless.")
      )
    ),
    AiLesson(
      id = "ai_t_106", number = 106, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Convolutional Neural Networks (CNNs)",
      introduction = "A 1000x1000 photo contains 3 million inputs—dense MLP weights would explode immediately. CNNs conquered vision using small sliding shared filters.",
      definition = "A Convolutional Neural Network (CNN) is a deep neural architecture using learnable spatial convolution kernels (weight-sharing filters) with local receptive fields to extract translation-invariant hierarchies from grid data like images.",
      detailedExplanation = "Instead of connecting every pixel globally, a small `3x3` kernel slides across the image computing dot products at each patch. One `3x3` filter needs only `9` weights regardless of whether the image is `64x64` or `4096x4096`! Early filters learn edges/colors; middle kernels detect eyes/wheels; deep layers detect faces and cars.",
      completeConceptInfo = "Output Spatial Formula: `Out_Dim = floor((Input_Dim + 2*Padding - Kernel) / Stride) + 1`. Use `padding=1` on `3x3, stride=1` convolutions (`Same` padding) to preserve spatial size!",
      importantTerminology = listOf(
        AiTermItem("Convolution Kernel", "Small learnable weight grid (typically `3x3`) sliding across image patches."),
        AiTermItem("Weight Sharing & Equivariance", "Same edge detector detects horizontal edges anywhere in the image.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("1D & 2D Convolutions", "1D for audio/ECG time signals; 2D for images/spectrograms."),
        AiClassificationItem("Depthwise Separable Convs", "MobileNet efficiency trick running 8x–9x fewer multiplies on phones!")
      ),
      workingPrinciples = "Slide `K x K` filter across input grid -> Dot product patch * kernel + bias -> Apply ReLU.",
      architectureComponents = "Input Image -> `[Conv2D -> BatchNorm -> ReLU -> Pool] x N` -> GlobalAvgPool -> Dense Classifier.",
      syntax = """# Valid 2D Convolution step (stride=1)
patch_sum = sum(img[r+i][c+j] * kernel[i][j] for i in range(k) for j in range(k))""",
      exampleSummary = "Implement a 2D Convolution edge-detector kernel sliding over a 5x5 image matrix in pure Python.",
      workingProgram = """# Pure-Python 2D CNN Vertical Edge Convolution Kernel
image = [
    [10, 10, 90, 90, 90],
    [10, 10, 90, 90, 90],
    [10, 10, 90, 90, 90],
    [10, 10, 90, 90, 90]
]
kernel = [[-1, 0, 1],
          [-1, 0, 1],
          [-1, 0, 1]]   # Vertical edge filter

out_h, out_w = len(image) - 3 + 1, len(image[0]) - 3 + 1
feature_map = [
    [sum(image[r+i][c+j] * kernel[i][j] for i in range(3) for j in range(3)) for c in range(out_w)]
    for r in range(out_h)
]
print(f"Input (4x5) * Kernel (3x3) -> Feature Map ({out_h}x{out_w}):")
for row in feature_map:
    print(" ", row)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python cnn_conv2d.py` to watch high activations peak strictly along the dark-to-bright vertical boundary.",
      sampleInput = "4x5 step-edge image + 3x3 vertical kernel",
      sampleStdin = "",
      expectedOutput = """Input (4x5) * Kernel (3x3) -> Feature Map (2x3):
  [240, 240, 0]
  [240, 240, 0]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("out_h, out_w = len(image) - 3 + 1", "Follows exact CNN formula `(H - K)/S + 1` yielding `2x3` output."),
        AiLineExplanation("kernel = [[-1, 0, 1], ...]", "Left dark minus right bright fires strong `240` response on edges and `0` on uniform regions.")
      ),
      realWorldApplications = listOf("Medical radiology imaging", "Mobile face/object detection (MobileNet, EfficientNet, ResNet)"),
      advantages = listOf("Massive parameter savings via weight sharing + strong spatial inductive bias"),
      disadvantages = listOf("Standard local kernels struggle capturing long-range distant patch links until deep down (motivating Vision Transformers)"),
      practicalUseCases = listOf("Designing mobile-fast Edge Vision classifiers"),
      importantNotes = listOf("Notice why modern CNNs stack two `3x3` convs instead of one `5x5`: same `5x5` receptive field, two nonlinearities, and 28% fewer parameters (`2*9=18` vs `25`)!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compute output size for a `32x32` input through a `5x5` filter with `padding=0, stride=1`.", "`(32 + 0 - 5)/1 + 1 = 28x28`."),
        AiLessonInterviewQa("Why did ResNets replace huge ending Flatten+Dense blocks with Global Average Pooling?", "Flattening huge feature maps adds tens of millions of overfitting weights; Global Average Pooling averages each channel down cleanly to 1 scalar.")
      ),
      practiceQuestions = listOf("Flip the kernel horizontally `[[1,1,1],[0,0,0],[-1,-1,-1]]` to detect horizontal edges.", "Apply ReLU to `feature_map`."),
      mcqs = listOf(
        AiLessonMcq("What output size results from `28x28` input, `3x3` kernel, `padding=1`, `stride=1`?", listOf("26x26", "28x28", "30x30", "14x14"), 1, "`(28 + 2*1 - 3)/1 + 1 = 28x28` preserves exact dimensions."),
        AiLessonMcq("Why do CNNs use orders of magnitude fewer weights than MLPs on images?", listOf("Spatial weight sharing via small sliding kernels", "Dropping color channels", "Ignoring biases", "Running on CPU only"), 0, "One shared filter scans every coordinate instead of dedicated per-pixel weights.")
      )
    ),
    AiLesson(
      id = "ai_t_107", number = 107, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Pooling and Feature Maps",
      introduction = "As CNNs recognize higher-level shapes deeper in the network, spatial grid resolution shrinks intentionally while channel depth expands—driven by Pooling.",
      definition = "A Feature Map is the 2D activation grid output by one convolutional filter, while Pooling (`MaxPool`, `AvgPool`, `GlobalAveragePooling`) downsamples spatial `(H, W)` dimensions to compress compute and build local shift invariance.",
      detailedExplanation = "`2x2 MaxPooling` with stride 2 halves both width and height (cutting spatial area by 75%!), keeping the strongest detected feature signal inside each `2x2` window so slight pixel jitters don't break classification. At the network tail, `GlobalAveragePooling` collapses `(H, W, C)` smoothly into `(C,)` without dense overfitting!",
      completeConceptInfo = "Notice: Standard Pooling layers have ZERO learnable weights—unlike strided convolutions which downsample with learned kernels.",
      importantTerminology = listOf(
        AiTermItem("Max Pooling", "Selects maximum activation inside each `k x k` patch, preserving sharpest edge/texture hits."),
        AiTermItem("Global Average Pooling (GAP)", "Averages an entire `H x W` channel map into a single summary float.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Spatial Downsampling (`MaxPool2d`, `AvgPool2d`)", "Reduces `H, W` midway between convolution stages."),
        AiClassificationItem("Head Summarization (`AdaptiveAvgPool2d(1)`) ", "Produces fixed-size channel vectors regardless of input image dimensions.")
      ),
      workingPrinciples = "Partition Feature Map into `2x2` blocks -> Output `max(block)` -> Feed next deeper channel stack.",
      architectureComponents = "Feature Map `(H, W, C)` -> Downsampler `(H/2, W/2, C)` -> Deeper Semantic Conv.",
      syntax = """# 2x2 stride-2 MaxPooling over a 4x4 feature map
pooled = max(fmap[r][c], fmap[r][c+1], fmap[r+1][c], fmap[r+1][c+1])""",
      exampleSummary = "Apply `2x2` stride-2 MaxPooling and Global Average Pooling on a `4x4` CNN feature map.",
      workingProgram = """# CNN Feature Map MaxPooling (2x2, stride=2) & Global Average Pooling
fmap = [
    [1, 3, 2, 0],
    [4, 9, 1, 2],
    [0, 2, 8, 5],
    [1, 1, 3, 7]
]

pooled = [
    [max(fmap[r][c], fmap[r][c+1], fmap[r+1][c], fmap[r+1][c+1]) for c in (0, 2)]
    for r in (0, 2)
]
gap_value = sum(val for row in fmap for val in row) / 16.0
print("2x2 MaxPooled Map:", pooled)
print(f"Global Average Pooling Summary Scalar: {gap_value:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python pooling_maps.py` to reduce `4x4 -> 2x2 -> 1 scalar`.",
      sampleInput = "4x4 activation feature map",
      sampleStdin = "",
      expectedOutput = """2x2 MaxPooled Map: [[9, 2], [2, 8]]
Global Average Pooling Summary Scalar: 2.94""",
      lineByLineExplanation = listOf(
        AiLineExplanation("max(fmap[r][c], ...)", "Extracts strongest feature response inside each disjoint `2x2` quadrant."),
        AiLineExplanation("gap_value = sum(...) / 16.0", "Averages whole feature map down to 1 classification channel scalar.")
      ),
      realWorldApplications = listOf("ResNet / MobileNet / EfficientNet vision backbones"),
      advantages = listOf("75% spatial compute reduction per `2x2` pool + small-shift robustness"),
      disadvantages = listOf("Discards exact fine coordinate locations—avoid pooling aggressively inside pixel segmentation or keypoint tasks!"),
      practicalUseCases = listOf("Compressing intermediate vision feature maps cleanly"),
      importantNotes = listOf("How many trainable parameters are in a `MaxPool2d(2)` layer? Exact ZERO (`0`)!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How many trainable parameters does a `MaxPool2d(kernel_size=2)` layer add?", "Zero (`0`)—pooling applies fixed max/average operations without weights."),
        AiLessonInterviewQa("Why avoid aggressive MaxPooling when building fine-grained image segmentation or spatial reasoning?", "Repeated max-pooling throws away exact sub-pixel coordinates, which is why modern segmenters use U-Net skip connections or strided convolutions.")
      ),
      practiceQuestions = listOf("Compute `2x2 AvgPool` instead of `MaxPool` on `fmap`.", "Verify area reduction from `4x4=16` to `2x2=4` (75% shrink)."),
      mcqs = listOf(
        AiLessonMcq("How many learnable weights does a standard `2x2` MaxPooling layer contain?", listOf("4", "8", "0", "16"), 2, "Pooling applies fixed non-parametric max/avg aggregation."),
        AiLessonMcq("Applying `2x2` MaxPool with stride `2` on a `(64, 64, 32)` tensor produces what shape?", listOf("(32, 32, 32)", "(64, 64, 16)", "(16, 16, 32)", "(32, 32, 64)"), 0, "Spatial height & width halve cleanly while channels stay 32.")
      )
    ),
    AiLesson(
      id = "ai_t_108", number = 108, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Recurrent Neural Networks (RNNs)",
      introduction = "Stock tickers, spoken sentences, and sensor waveforms depend strictly on temporal order—Recurrent Neural Networks introduced looping internal hidden state across time steps.",
      definition = "A Recurrent Neural Network (RNN) is a sequence neural architecture that processes inputs token-by-token while maintaining a recurrent hidden state vector `h_t = tanh(W_hh * h_{t-1} + W_xh * x_t + b)` carrying context forward.",
      detailedExplanation = "Unlike fixed-size MLPs, an RNN shares identical weights `(W_xh, W_hh)` across arbitrary sequence lengths! However, training via Backpropagation Through Time (BPTT) repeatedly multiplies the same matrix `W_hh` across dozens of steps—causing Vanishing Gradients that make vanilla RNNs forget early words quickly (motivating LSTM, GRU, and later Transformers).",
      completeConceptInfo = "Key limitation: Sequential step `h_t` depends on `h_{t-1}`, blocking GPU parallelization across tokens during training!",
      importantTerminology = listOf(
        AiTermItem("Hidden State `h_t`", "Rolling summary vector encoding sequence memory up to step `t`."),
        AiTermItem("BPTT (Backpropagation Through Time)", "Unrolling recurrent steps across time to compute parameter gradients.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Many-to-One RNN", "Sentiment classification (sequence -> single verdict)."),
        AiClassificationItem("Many-to-Many RNN", "Sequence tagging or Seq2Seq machine translation.")
      ),
      workingPrinciples = "Initialize `h0 = 0` -> For `t` in sequence: `h_t = tanh(W_hh * h_{t-1} + W_xh * x_t + b)` -> Output head on `h_T` or all `h_t`.",
      architectureComponents = "Step Input `x_t` + Previous Memory `h_{t-1}` -> Tanh Recurrence Cell -> Updated State `h_t`.",
      syntax = """# Vanilla RNN scalar recurrence step
h = math.tanh(w_hh * h + w_xh * x_t + b)""",
      exampleSummary = "Run a vanilla RNN cell step-by-step across a numeric temporal sequence tracking rolling hidden state.",
      workingProgram = """# Vanilla RNN Cell Processing a 4-Step Sequence
import math

seq = [0.8, 0.4, -0.2, 0.9]
w_xh, w_hh, b = 0.7, 0.5, 0.0
h = 0.0

for step, x_t in enumerate(seq, start=1):
    h = math.tanh(w_hh * h + w_xh * x_t + b)
    print(f"Step {step} (x={x_t:4.1f}) -> Updated Hidden State h={h:.4f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python rnn_demo.py` to trace recurrent state evolution over 4 steps.",
      sampleInput = "4-step sequence [0.8, 0.4, -0.2, 0.9]",
      sampleStdin = "",
      expectedOutput = """Step 1 (x= 0.8) -> Updated Hidden State h=0.5080
Step 2 (x= 0.4) -> Updated Hidden State h=0.4884
Step 3 (x=-0.2) -> Updated Hidden State h=0.1038
Step 4 (x= 0.9) -> Updated Hidden State h=0.6056""",
      lineByLineExplanation = listOf(
        AiLineExplanation("h = math.tanh(w_hh * h + w_xh * x_t + b)", "Blends previous memory `h` with current step input `x_t`."),
        AiLineExplanation("math.tanh(...)", "Bounds recurrent hidden state inside `(-1, 1)` to prevent activation blow-up.")
      ),
      realWorldApplications = listOf("Lightweight streaming sensor/ECG anomaly trackers", "Legacy ASR/Seq2Seq baselines"),
      advantages = listOf("Handles variable-length streaming time series with fixed small RAM state `O(1)` at inference"),
      disadvantages = listOf("Slow sequential training (cannot parallelize across tokens like Transformers) and short memory horizon"),
      practicalUseCases = listOf("Edge streaming telemetry forecasting"),
      importantNotes = listOf("When gradient norms spike inside RNNs (`Exploding Gradient`), use `clip_grad_norm_(params, 1.0)`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do Transformers train orders of magnitude faster than RNNs on modern GPUs?", "RNNs must compute `h_t` sequentially after `h_{t-1}`, whereas Transformers process all tokens in parallel using self-attention matrix multiplies."),
        AiLessonInterviewQa("Why do vanilla RNNs struggle with long-range dependencies like remembering subject gender 40 words earlier?", "Backpropagation Through Time multiplies recurrent weights `W_hh` repeatedly across 40 steps, causing gradients to vanish toward zero.")
      ),
      practiceQuestions = listOf("Test exploding `w_hh = 3.0` vs vanishing `w_hh = 0.1` impulse decay.", "Add a linear readout `y = 2.0 * h` at Step 4."),
      mcqs = listOf(
        AiLessonMcq("Why does vanilla RNN memory fade over long 100-word sentences?", listOf("Too much GPU memory", "Vanishing gradients during Backpropagation Through Time", "UTF-8 compression", "ReLU deadlocks"), 1, "Repeated Jacobian multiplication across 100 steps decays gradients exponentially."),
        AiLessonMcq("Which technique stabilizes exploding gradients in recurrent networks?", listOf("Gradient Clipping", "Deleting biases", "Lowering batch size to 0", "Skipping epochs"), 0, "Clipping bounds maximum gradient norm before weight updates.")
      )
    ),
    AiLesson(
      id = "ai_t_109", number = 109, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Long Short-Term Memory (LSTM) & GRU",
      introduction = "To cure vanilla RNN amnesia across long sentences and time series, Hochreiter & Schmidhuber invented gated memory highways called LSTMs.",
      definition = "LSTM (Long Short-Term Memory) and GRU (Gated Recurrent Unit) are gated recurrent architectures using sigmoid gates (`Forget`, `Input`, `Output`) to regulate an additive Cell State conveyor belt, preserving gradients cleanly across long sequences.",
      detailedExplanation = "Instead of squashing everything violently through `tanh(W * h)` every step, an LSTM runs an additive **Cell State** `c_t = f_t * c_{t-1} + i_t * c_tilde`. If the Forget Gate `f_t ~ 1.0`, historical memory glides forward nearly unchanged like a highway—allowing gradients to flow untouched across 100+ steps! **GRU** merges cell+hidden states using only two gates (`Reset`, `Update`), cutting parameters ~25% cleanly.",
      completeConceptInfo = "Three LSTM Gates: Forget Gate (`what stale memory to erase`), Input Gate (`what new info to write`), Output Gate (`what slice of memory to expose now`).",
      importantTerminology = listOf(
        AiTermItem("Additive Cell State (`c_t`)", "Uninterrupted memory highway gated multiplicatively to stop vanishing gradients."),
        AiTermItem("GRU (Gated Recurrent Unit)", "Lighter 2-gate variant (`Update`, `Reset`) matching LSTM accuracy on smaller datasets.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("LSTM (3 Gates + Separate `c_t`, `h_t`)", "Best for complex long temporal dependencies."),
        AiClassificationItem("GRU (2 Gates + Unified `h_t`)", "Faster training and smaller parameter footprint.")
      ),
      workingPrinciples = "`f = sigmoid(...)` -> `i = sigmoid(...)` -> `c_t = f * c_prev + i * tanh(...)` -> `h_t = o * tanh(c_t)`.",
      architectureComponents = "Forget Gate + Input Gate + Candidate Memory -> Additive Cell Conveyor -> Output Gate.",
      syntax = """# Core LSTM cell-state memory highway equation
c_t = forget_gate * c_prev + input_gate * candidate""",
      exampleSummary = "Simulate an LSTM Cell State preserving an early flag signal smoothly via Forget Gate `f ~ 0.98` vs clearing it cleanly when `f ~ 0.05`.",
      workingProgram = """# Demonstrating LSTM Gated Cell-State Memory Preservation
c_prev = 1.0   # Remembered long-term signal (e.g. plural subject)

def lstm_memory_step(c_prev, forget_gate, input_gate, candidate):
    return forget_gate * c_prev + input_gate * candidate

c_keep = lstm_memory_step(c_prev, forget_gate=0.98, input_gate=0.05, candidate=0.2)
c_reset = lstm_memory_step(c_prev, forget_gate=0.05, input_gate=0.90, candidate=-0.8)

print(f"High Forget Gate (0.98 -> Keep Memory): c_t={c_keep:.3f}")
print(f"Low  Forget Gate (0.05 -> Reset Topic): c_t={c_reset:.3f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python lstm_gates.py` to compare memory retention vs topic reset.",
      sampleInput = "c_prev=1.0 under Keep vs Reset gate activations",
      sampleStdin = "",
      expectedOutput = """High Forget Gate (0.98 -> Keep Memory): c_t=0.990
Low  Forget Gate (0.05 -> Reset Topic): c_t=-0.710""",
      lineByLineExplanation = listOf(
        AiLineExplanation("forget_gate * c_prev", "Retains `98%` of old cell state cleanly when `f=0.98`, or wipes it on topic shift."),
        AiLineExplanation("+ input_gate * candidate", "Writes gated new information additively without overwriting whole state.")
      ),
      realWorldApplications = listOf("Industrial time-series forecasting & predictive sensor maintenance", "Lightweight real-time on-device speech wake-word/streaming models"),
      advantages = listOf("Solves short-term RNN amnesia cleanly while keeping `O(1)` per-step streaming inference memory"),
      disadvantages = listOf("Still requires sequential token steps during training (slower on long docs than parallel Transformers)"),
      practicalUseCases = listOf("Streaming Edge audio or continuous industrial IoT sensor streams"),
      importantNotes = listOf("Notice why Transformer KV-cache cost grows `O(Sequence_Len)` per generated token while LSTMs/State-Space models keep constant memory per step!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does an LSTM prevent vanishing gradients better than a vanilla RNN?", "Via the additive Cell State highway `c_t = f_t * c_{t-1} + ...`: when the Forget Gate `f_t` stays near `1.0`, error gradients flow backward cleanly without repetitive `W_hh` squashing."),
        AiLessonInterviewQa("Compare LSTM vs GRU.", "LSTM has 3 gates (Forget, Input, Output) and separate cell/hidden vectors; GRU merges them into 2 gates (Update, Reset) using ~25% fewer parameters.")
      ),
      practiceQuestions = listOf("Chain 20 steps with `forget_gate = 0.99` and check how much of `c_prev=1.0` survives!", "Implement Bidirectional readout idea (concat forward & backward states)."),
      mcqs = listOf(
        AiLessonMcq("Which LSTM gate decides what proportion of past Cell State memory to retain vs discard?", listOf("Output Gate", "Forget Gate", "Softmax Gate", "Pooling Gate"), 1, "The Forget Gate `f_t in (0, 1)` scales `c_{t-1}` directly."),
        AiLessonMcq("How does a GRU simplify the LSTM architecture?", listOf("Drops all nonlinearity", "Uses 2 gates (Update & Reset) and combines Cell/Hidden state", "Uses 10 gates", "Turns into a CNN"), 1, "GRUs merge cell/hidden states and combine forget/input control into one Update gate.")
      )
    ),
    AiLesson(
      id = "ai_t_110", number = 110, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Attention Mechanism",
      introduction = "Squeezing an entire 50-word paragraph into one fixed-size LSTM hidden bottleneck loses details—Attention lets models look directly back at whichever words matter right now.",
      definition = "The Attention Mechanism dynamically computes pairwise relevance weights (`Query * Key`) across every position in a sequence to produce context-aware weighted sums of `Value` vectors.",
      detailedExplanation = "In Scaled Dot-Product Attention (`Attention(Q, K, V) = softmax((Q @ K^T) / sqrt(d_k)) @ V`), each token emits a **Query** ('what I am looking for'), a **Key** ('what I contain'), and a **Value** ('what info I pass along'). Dividing by `sqrt(d_k)` prevents huge dot products from pushing Softmax into near-zero saturated gradients!",
      completeConceptInfo = "Key triumph: Any token connects to any distant token in **O(1) path steps** (unlike O(N) hops in an RNN), resolving long-range pronouns ('bank ... river' vs 'bank ... deposit') effortlessly!",
      importantTerminology = listOf(
        AiTermItem("Query, Key, Value `(Q, K, V)`", "Three learned projections computing dynamic retrieval weights over context tokens."),
        AiTermItem("`1 / sqrt(d_k)` Scaling", "Keeps Softmax pre-logits variance near 1 so attention weights stay smooth and trainable.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Self-Attention", "Tokens within the same sequence attend to one another."),
        AiClassificationItem("Cross-Attention", "Decoder queries attend over Encoder keys/values (e.g., Translation or Multimodal Vision-Language).")
      ),
      workingPrinciples = "Scores = `(Q @ K^T) / sqrt(d_k)` -> Optional Causal Mask -> Softmax Weights -> Weighted Value Sum.",
      architectureComponents = "Projections `(W_Q, W_K, W_V)` -> Scaled Dot-Product Scorer -> Softmax -> Context Weighted Blend.",
      syntax = """scores = [dot(q, k) / math.sqrt(d_k) for k in keys]
weights = softmax(scores)
context = sum(w * v for w, v in zip(weights, values))""",
      exampleSummary = "Execute Scaled Dot-Product Self-Attention in pure Python resolving ambiguous meaning ('bank' near 'river').",
      workingProgram = """# Scaled Dot-Product Attention Disambiguating Word Context
import math

def dot(a, b): return sum(x * y for x, y in zip(a, b))
def softmax(xs):
    m = max(xs)
    exps = [math.exp(x - m) for x in xs]
    return [e / sum(exps) for e in exps]

# Keys & Values for ["river", "bank", "money"] (2D semantic features: [water, finance])
tokens = ["river", "bank", "money"]
K = [[0.95, 0.05], [0.50, 0.50], [0.05, 0.95]]
V = [[1.00, 0.00], [0.50, 0.50], [0.00, 1.00]]
q_bank = [0.90, 0.10]  # Query in context of a water passage

d_k = len(q_bank)
scores = [dot(q_bank, k) / math.sqrt(d_k) for k in K]
attn_weights = softmax(scores)
context = [round(sum(w * v[i] for w, v in zip(attn_weights, V)), 3) for i in range(2)]

print("Attention Weights:", [(tok, round(w, 3)) for tok, w in zip(tokens, attn_weights)])
print("Updated Context Embedding for 'bank':", context)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python attention_demo.py` to observe 'bank' shift cleanly toward nature/water features (`[0.57, 0.43]`).",
      sampleInput = "Query near water context across ['river', 'bank', 'money']",
      sampleStdin = "",
      expectedOutput = """Attention Weights: [('river', 0.415), ('bank', 0.344), ('money', 0.241)]
Updated Context Embedding for 'bank': [0.587, 0.413]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("dot(q_bank, k) / math.sqrt(d_k)", "Computes scaled similarity between query and every sequence key."),
        AiLineExplanation("softmax(scores)", "Converts similarities into positive attention weights summing to `1.0`."),
        AiLineExplanation("sum(w * v ...)", "Blends Value vectors dynamically weighted by relevance.")
      ),
      realWorldApplications = listOf("Every modern LLM (GPT, Gemini, Claude, LLaMA)", "Vision-Language Cross-Attention (CLIP/ViT)"),
      advantages = listOf("Parallelizes across all tokens simultaneously and resolves distant word dependencies in 1 step"),
      disadvantages = listOf("Quadratic `O(N^2)` compute and memory with sequence length `N` (mitigated via FlashAttention)"),
      practicalUseCases = listOf("Inspecting attention heatmaps for interpretability & pronoun resolution"),
      importantNotes = listOf("Notice why self-attention scales `O(N^2)`: every token in an `N`-length prompt scores every other token (`N x N` attention matrix)!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why divide `Q @ K^T` by `sqrt(d_k)` in Scaled Dot-Product Attention?", "For large embedding dimension `d_k`, dot products grow large in variance, pushing Softmax into flat zero-gradient regions; dividing by `sqrt(d_k)` restores unit variance."),
        AiLessonInterviewQa("What is the computational complexity of standard Self-Attention with sequence length `N`?", "`O(N^2 * d)` compute/memory, because an `N x N` pairwise attention matrix is formed.")
      ),
      practiceQuestions = listOf("Change `q_bank` to `[0.10, 0.90]` ('finance' sentence) and watch attention swing to `'money'`!", "Apply a causal future-token mask setting upper scores to `-1e9`."),
      mcqs = listOf(
        AiLessonMcq("Why does Scaled Dot-Product Attention divide scores by `sqrt(d_k)`?", listOf("Zero out weights", "Prevent large dot products from saturating Softmax gradients", "Sort keys alphabetically", "Reduce vocabulary size"), 1, "Scaling keeps variance at 1 across varying head dimensions `d_k`."),
        AiLessonMcq("What is the time/memory scaling complexity of naive Self-Attention in context length `N`?", listOf("O(1)", "O(N)", "O(N^2)", "O(log N)"), 2, "Pairwise token attention computes an `N x N` score grid.")
      )
    ),
    AiLesson(
      id = "ai_t_111", number = 111, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Transformer Neural Architecture",
      introduction = "Introduced in Vaswani et al.'s landmark 2017 paper 'Attention Is All You Need', the Transformer completely reshaped AI across text, code, vision, and audio.",
      definition = "A Transformer is a fully parallelizable deep sequence architecture replacing recurrence entirely with Multi-Head Self-Attention, Positional Encodings, Residual Skip Connections, LayerNorm, and Position-Wise Feed-Forward Networks.",
      detailedExplanation = "Because self-attention is permutation-invariant (a bag of vectors has no inherent word order!), Transformers inject **Positional Encodings** (Sinusoidal or Rotary RoPE) first. Multi-Head Attention runs `h` parallel attention heads specializing in grammar, coreference, and semantics simultaneously. Residual connections `x + Sublayer(Norm(x))` enable stacking 100+ layers cleanly without gradient collapse!",
      completeConceptInfo = "Modern Split: Encoder-only (`BERT`: bidirectional understanding), Encoder-Decoder (`T5`: seq2seq), Decoder-only (`GPT/LLaMA`: causal autoregressive generation).",
      importantTerminology = listOf(
        AiTermItem("Multi-Head Attention", "Running `H` smaller independent attention projections in parallel to track multiple relationships at once."),
        AiTermItem("Positional Encoding (Sinusoidal / RoPE)", "Injecting sequence order coordinates into unordered token embeddings.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Encoder Block (Bidirectional)", "Every token sees left + right context (BERT embeddings, NER)."),
        AiClassificationItem("Causal Decoder Block", "Masked attention hides future tokens so next-token generation trains cleanly (GPT).")
      ),
      workingPrinciples = "Token Emb + Pos Enc -> `[Residual(MultiHeadAttn(Norm(x))) -> Residual(FFN(Norm(x)))] x N_layers` -> Unembed Logits.",
      architectureComponents = "Embeddings + PosEncoding -> N x Transformer Blocks (MHA + FFN + Residual/Norm) -> Linear Head.",
      syntax = """# Pre-Norm Transformer residual block flow
x = x + multi_head_attention(layer_norm(x))
x = x + feed_forward_mlp(layer_norm(x))""",
      exampleSummary = "Compute Sinusoidal Positional Encodings and trace a Pre-Norm Transformer Residual Block cleanly.",
      workingProgram = """# Transformer Positional Encoding & Pre-Norm Residual Block
import math

def pos_encoding(pos, d_model=4):
    return [
        round(math.sin(pos / (10000 ** (i / d_model))) if i % 2 == 0
              else math.cos(pos / (10000 ** ((i - 1) / d_model))), 4)
        for i in range(d_model)
    ]

for pos, word in enumerate(["AI", "transforms", "world"]):
    print(f"Pos {pos} ('{word:10s}') -> PosEnc={pos_encoding(pos)}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python transformer_block.py` to generate distinct positional vectors per token index.",
      sampleInput = "Token positions 0, 1, 2 with d_model=4",
      sampleStdin = "",
      expectedOutput = """Pos 0 ('AI        ') -> PosEnc=[0.0, 1.0, 0.0, 1.0]
Pos 1 ('transforms') -> PosEnc=[0.8415, 0.5403, 0.01, 0.9999]
Pos 2 ('world     ') -> PosEnc=[0.9093, -0.4161, 0.02, 0.9998]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("math.sin(pos / (10000 ** ...))", "Generates unique multi-frequency sine/cosine fingerprints per token position."),
        AiLineExplanation("Pos 0..2", "Demonstrates rapid oscillation in dimensions 0-1 and slow drift in 2-3 like a binary clock.")
      ),
      realWorldApplications = listOf("LLMs (GPT, Gemini, Llama)", "Vision Transformers (ViT)", "Protein folding & AlphaFold attention"),
      advantages = listOf("Massive GPU training parallelism across whole sequences and seamless scaling laws"),
      disadvantages = listOf("Quadratic context scaling (`O(N^2)`) and large KV-cache memory for giant prompts"),
      practicalUseCases = listOf("Understanding BERT vs GPT vs T5 architectural choices"),
      importantNotes = listOf("Without Positional Encodings, `'dog bites man'` and `'man bites dog'` produce identical Self-Attention activations!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do Transformers require Positional Encodings while RNNs do not?", "RNNs step sequentially so position is implicit in time order; Self-Attention treats inputs as an unordered set unless explicit positional signals (Sinusoidal or RoPE) are injected."),
        AiLessonInterviewQa("Why use Multi-Head Attention instead of 1 giant attention head?", "Multiple smaller heads let the network simultaneously track syntax agreement, nearby adjectives, and distant subject pronouns in distinct subspaces.")
      ),
      practiceQuestions = listOf("Compute cosine similarity between `pos_encoding(0)` and `pos_encoding(1)` vs `pos_encoding(2)`.", "Verify Pre-Norm vs Post-Norm residual order."),
      mcqs = listOf(
        AiLessonMcq("What component makes a Transformer sensitive to word order?", listOf("BatchNorm", "Positional Encoding (Sinusoidal / RoPE)", "Dropout", "Pooling"), 1, "Self-attention is permutation-equivariant without positional signals."),
        AiLessonMcq("Which Transformer variant uses a causal mask blocking future right-side tokens during training?", listOf("BERT Encoder", "GPT Decoder-Only", "K-Means", "ResNet"), 1, "Causal autoregressive decoders mask `j > i` so predicting token `t+1` cannot cheat.")
      )
    ),
    AiLesson(
      id = "ai_t_112", number = 112, module = AiModule.MODULE_7, level = AiLevel.INTERMEDIATE,
      topicName = "Transfer Learning and Fine-Tuning",
      introduction = "You rarely need 10,000 GPUs and 10 million photos to build high-accuracy Vision or NLP AI—Transfer Learning stands on the shoulders of pretrained giants.",
      definition = "Transfer Learning reuses weights learned on a massive general source dataset (ImageNet, web text) as initialization for a smaller target downstream task via Feature Extraction (frozen backbone) or Fine-Tuning (unfreezing top weights at tiny learning rates).",
      detailedExplanation = "A pretrained ResNet already knows how to detect edges, textures, fur, and wheels; a pretrained BERT already knows English grammar and negation! Freezing the base backbone (`requires_grad = False`) trains a tiny linear classification head in minutes on just 500 samples. Optionally unfreezing top layers afterward at a **10x–100x smaller learning rate** gently adapts features without destroying pretrained knowledge.",
      completeConceptInfo = "Golden Rule: Always use a **tiny learning rate** (`1e-5` to `3e-5`) when fine-tuning pretrained backbones so large initial head noise doesn't wreck pretrained weights!",
      importantTerminology = listOf(
        AiTermItem("Feature Extraction (Frozen Backbone)", "Backbone weights locked; only newly added task classification head trains."),
        AiTermItem("Differential Learning Rates", "Using tiny LR on pretrained base layers (`1e-5`) and larger LR on brand-new head layers (`1e-3`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Linear Probing / Frozen Feature Extraction", "Fastest training, safest against overfitting on tiny `<1,000` sample datasets."),
        AiClassificationItem("Full / LoRA Fine-Tuning", "Unfreezes backbone or injects low-rank adapters for peak domain specialization.")
      ),
      workingPrinciples = "Load Pretrained Weights -> Swap Final Head for `K` target classes -> Freeze Backbone & Train Head -> Optionally Unfreeze Top Blocks with Low LR.",
      architectureComponents = "Pretrained Frozen Backbone -> Domain Adapter / Head -> Target Task Classifier.",
      syntax = """# Conceptual PyTorch freeze + head swap
for p in backbone.parameters():
    p.requires_grad = False
backbone.fc = nn.Linear(in_features, num_custom_classes)""",
      exampleSummary = "Simulate differential parameter freezing & trainable parameter accounting during Transfer Learning.",
      workingProgram = """# Transfer Learning Parameter Freeze vs Fine-Tuning Accounting
layers = [
    ("conv_stem", 50_000, False),      # Frozen generic edge detectors
    ("mid_blocks", 1_200_000, False),  # Frozen shape extractors
    ("top_block", 400_000, True),      # Unfrozen for mild domain tuning
    ("custom_head", 2_560, True)       # Newly added classification head
]

trainable = sum(n for _, n, train in layers if train)
total = sum(n for _, n, _ in layers)
print(f"Total Model Params: {total:,}")
print(f"Trainable Params (Top + Head): {trainable:,} ({trainable/total*100:.1f}%) -> Fast & Low-Overfit!")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python transfer_learning.py` to inspect trainable parameter ratio reduction.",
      sampleInput = "4-stage network with bottom stages frozen",
      sampleStdin = "",
      expectedOutput = """Total Model Params: 1,652,560
Trainable Params (Top + Head): 402,560 (24.4%) -> Fast & Low-Overfit!""",
      lineByLineExplanation = listOf(
        AiLineExplanation("layers = [(\"conv_stem\", ..., False), ...]", "Locks generic low-level visual/linguistic layers (`False`), unfreezing only task-specific top weights."),
        AiLineExplanation("trainable / total * 100", "Dramatically reduces gradient compute and memory while guarding small datasets from overfitting.")
      ),
      realWorldApplications = listOf("Fine-tuning DistilBERT for company support tickets", "Adapting ResNet/ViT onto 500 medical microscopy images"),
      advantages = listOf("Cuts data requirements 100x, slashes GPU cost, reaches SOTA accuracy swiftly"),
      disadvantages = listOf("Negative Transfer occurs if source domain differs wildly or high LR destroys pretrained weights"),
      practicalUseCases = listOf("Every practical industry Vision and NLP project with `<100k` labeled examples"),
      importantNotes = listOf("Even when freezing a backbone with BatchNorm in PyTorch, remember `backbone.eval()` unless unfreezing BatchNorm tracking intentionally!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When building a custom plant-leaf disease classifier with only 400 labeled photos, how should you apply Transfer Learning?", "Load a pretrained ImageNet backbone (ResNet/MobileNet/ViT), freeze base weights first to train a new classification head with strong data augmentation, then optionally unfreeze top layers at `1e-5` LR."),
        AiLessonInterviewQa("Why train newly added heads before unfreezing pretrained layers?", "Randomly initialized head weights produce huge wild initial gradients that can scramble clean pretrained backbone filters if both update together at step 1.")
      ),
      practiceQuestions = listOf("Flip `top_block` to `False` (Pure Linear Probe) and print new trainable percentage (`0.15%`).", "Verify differential learning rate schedule ratios."),
      mcqs = listOf(
        AiLessonMcq("Why start fine-tuning pretrained models with a very small learning rate like `2e-5`?", listOf("Increase training epochs to 10,000", "Avoid overwriting valuable pretrained representations with noisy large steps", "Disable Softmax", "Force CPU execution"), 1, "Tiny LRs adapt weights gently without causing catastrophic forgetting."),
        AiLessonMcq("When your custom dataset has only 300 images, which Transfer Learning strategy reduces overfitting best?", listOf("Train 50M weights from scratch randomly", "Freeze pretrained backbone + train small classification head + Data Augmentation", "Remove validation set", "Set Dropout to 0.99"), 1, "Feature extraction leverages ImageNet representations without fitting millions of free weights on 300 photos.")
      )
    )
  )
}
