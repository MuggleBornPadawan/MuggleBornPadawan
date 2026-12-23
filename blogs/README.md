# Blog Repository

Technical essays and `dev.to` publishing tooling for [`dev.to/ganesh_rajendran_art`](https://dev.to/ganesh_rajendran_art). Published posts conform to [`CHECKLIST.md`](CHECKLIST.md) (frontmatter schema, SEO limits, grounded tags, acronym expansion, references, and AI footnotes).

**24 essays** (`5` series · `8` standalone) · **Jump to:** [Tooling & Docs](#tooling--docs) · [Published Series](#published-series) · [Standalone Essays](#standalone-essays) · [Usage](#usage) · [Acronym Glossary](#acronym-glossary)

---

## Tooling & Docs

| File | Purpose |
|:---|:---|
| [`CHECKLIST.md`](CHECKLIST.md) | Editorial and `dev.to` conformance rules (frontmatter, SEO, series TOCs, URLs, footnotes). |
| [`lint_blog.bb`](lint_blog.bb) | Babashka linter enforcing `CHECKLIST.md` (`bb lint_blog.bb <file.md> [--strict] [--check-urls]`). |
| [`publish_devto.bb`](publish_devto.bb) | Babashka publisher; runs `lint_blog.bb` pre-flight checks and pushes via the `dev.to` API + `pass`. |
| [`ACTION_ITEMS.md`](ACTION_ITEMS.md) | Portfolio roadmap, distribution channels, and domain backlog. |
| [`archive/references/`](archive/references/) | Primary-source research notes, visual prompts, and demo code for published series. |

---

## Published Series

### The Economics of Memory Safety (4 Parts)

| Part | Title | Archive | Summary |
|:---:|:---|:---|:---|
| 1 | [The Economics of Memory Safety: Cost of Rewriting](https://dev.to/ganesh_rajendran_art/the-economics-of-memory-safety-inaction-vs-the-cost-of-rewriting-43in) | [`blog-memory-safety-economics.md`](archive/blog-memory-safety-economics.md) | TCO comparison of greenfield Rust rewrites, incremental FFI, hardened runtimes, and hardware MTE against CISA/ONCD mandates and the ~70% CVE baseline. |
| 2 | [Beyond the Rewrite Trap: Memory Safety with Clojure](https://dev.to/ganesh_rajendran_art/beyond-the-rewrite-trap-high-velocity-memory-safety-with-clojure-and-tiered-systems-2m9b) | [`blog-clojure-memory-safety.md`](archive/blog-clojure-memory-safety.md) | Tiered architecture pairing Clojure domain orchestration with confined Rust/C++ kernels across Project Panama (JDK 22+), GraalVM Native Image, Babashka FFI, and ClojureScript Wasm. |
| 3 | [The Full-Stack Case for Clojure: AI & Concurrency](https://dev.to/ganesh_rajendran_art/the-full-stack-case-for-clojure-ai-concurrency-and-regulatory-reality-4oh4) | [`blog-clojure-best-suited-today.md`](archive/blog-clojure-best-suited-today.md) | Evidence-based case for Clojure across AI pipelines, concurrency models, REPL-driven workflows, Babashka, full-stack ClojureScript, and compliance (CISA, ONCD, EU CRA). |
| 4 | [Complexity-Aware TDD in Clojure: From O(n^2) to O(n log k)](https://dev.to/ganesh_rajendran_art/complexity-aware-tdd-in-clojure-from-on2-to-on-log-k-56mo) | [`blog-tdd-complexity-clojure.md`](archive/blog-tdd-complexity-clojure.md) | How pure functions, persistent data structures, and the REPL turn TDD into a precision tool for complexity-correct pipelines. |

### The World Model Series (4 Parts)

| Part | Title | Archive | Summary |
|:---:|:---|:---|:---|
| 1 | [Why World Models Had to Exist: 80 Years of AI](https://dev.to/ganesh_rajendran_art/why-world-models-had-to-exist-80-years-of-ai-trying-to-understand-reality-42nk) | [`blog-world-models-why-they-had-to-exist.md`](archive/blog-world-models-why-they-had-to-exist.md) | How eight decades of AI paradigms since 1943 failed in the same direction—lacking an internal model of reality—and led to World Models. |
| 2 | [The World Model Trilemma: Pixels, Splats, and Symbolic Physics](https://dev.to/ganesh_rajendran_art/the-world-model-trilemma-pixels-splats-and-symbolic-physics-59ci) | [`blog-world-models-trilemma.md`](archive/blog-world-models-trilemma.md) | Systems analysis of Google Genie 4, Runway GWM Worlds 2, World Labs Marble, and Tencent HY-World 2.0 across latent video diffusion, 3D Gaussian splatting, and MuJoCo physics. |
| 3 | [Game Engines Were World Models All Along](https://dev.to/ganesh_rajendran_art/game-engines-were-world-models-all-along-1cm4) | [`blog-game-engines-world-models-all-along.md`](archive/blog-game-engines-world-models-all-along.md) | Links game-engine render loops, physics ticks, and action-to-consequence pipelines to DreamerV3, VPT, Genie, and GameNGen. |
| 4 | [Game Engines & World Models: How Video Games Teach AI Reality](https://dev.to/ganesh_rajendran_art/game-engines-world-models-how-video-games-teach-ai-reality-9f0) | [`blog-game-engines-world-models-plain-english.md`](archive/blog-game-engines-world-models-plain-english.md) | Plain-English beginner guide tracing how Mario's game loop became the blueprint for AI world models. |

### The Invisible Brush: Generative Art & Creative Computation (3 Parts)

| Part | Title | Archive | Summary |
|:---:|:---|:---|:---|
| 1 | [The Invisible Brush: Generative Art and the Algorithms That Paint](https://dev.to/ganesh_rajendran_art/the-invisible-brush-generative-art-and-the-algorithms-that-paint-32ig) | [`blog-pcg-generative-art-clojure.md`](archive/blog-pcg-generative-art-clojure.md) | Long-form exploration of Procedural Content Generation (Perlin noise, L-systems, cellular automata, particle systems) in Clojure and Quil. |
| 2 | [Who Made This? The Philosophy of Generative Art](https://dev.to/ganesh_rajendran_art/who-made-this-the-author-shift-and-the-philosophy-of-generative-art-o3e) | [`blog-generative-art-philosophy.md`](archive/blog-generative-art-philosophy.md) | Examines upstream authorship, control vs. chaos, sixty years of practitioners (Molnár to Hobbs), and tripartite collaboration (artist, algorithm, seed). |
| 3 | [Breaking the 2D Plane: 3D Graphics in Clojure & Quil](https://dev.to/ganesh_rajendran_art/breaking-the-2d-plane-opengl-shaders-and-the-3d-graphics-pipeline-in-clojure-quil-3663) | [`blog-generative-art-3d-pipeline.md`](archive/blog-generative-art-3d-pipeline.md) | Graphics stack from JVM/JOGL to GPU silicon: 3D procedural terrain meshes, triangle strips, camera projection matrices, and GLSL shaders. |

### The Resistant Medium: Materiality, Code, and Consciousness (4 Parts)

| Part | Title | Archive | Summary |
|:---:|:---|:---|:---|
| 1 | [Why AI Makes Slop: Micro-Choices, Friction, and Authorship](https://dev.to/ganesh_rajendran_art/why-ai-makes-slop-micro-choices-friction-and-authorship-5hd9) | [`blog-resistant-medium-ai-slop-choice-deficit.md`](archive/blog-resistant-medium-ai-slop-choice-deficit.md) | From viral nature slop to Ted Chiang on micro-choices: why statistical prompting erodes photographic trust and strips human agency. |
| 2 | [100,000 Years of Material Friction: Ochre to Chola Bronze](https://dev.to/ganesh_rajendran_art/100000-years-of-material-friction-ochre-to-chola-bronze-5b5m) | [`blog-resistant-medium-material-friction.md`](archive/blog-resistant-medium-material-friction.md) | Global and Indian art history from Blombos ochre and Mehrgarh copper to Odisha Pattachitra and Tamil Kolam: why material resistance builds meaning. |
| 3 | [From Oscilloscopes to Latent Space: When Code Was a Canvas](https://dev.to/ganesh_rajendran_art/from-oscilloscopes-to-latent-space-when-code-was-a-canvas-49ho) | [`blog-resistant-medium-silicon-canvases.md`](archive/blog-resistant-medium-silicon-canvases.md) | 75 years of digital craft from Laposky and AARON to Sougwen Chung and Stable Diffusion, separating creative coding from AI slop. |
| 4 | [Why Your Brain Knows It Is Art: Consciousness and Rasa](https://dev.to/ganesh_rajendran_art/why-your-brain-knows-it-is-art-consciousness-and-rasa-41hj) | [`blog-resistant-medium-consciousness-rasa-neuroaesthetics.md`](archive/blog-resistant-medium-consciousness-rasa-neuroaesthetics.md) | Aesthetic philosophy, Abhinavagupta's *rasa* theory, Walter Benjamin, and neuroaesthetics showing why art requires lived consciousness. |

### Quantum Computing for the Rest of Us (2 Parts)

| Part | Title | Archive | Summary |
|:---:|:---|:---|:---|
| 1 | [Quantum Computing for the Rest of Us (No Math, No PhD)](https://dev.to/ganesh_rajendran_art/quantum-computing-for-the-rest-of-us-no-math-no-phd-21nc) | [`quantum-computing-for-dummies.md`](archive/quantum-computing-for-dummies.md) | Zero-math explainer of qubits, superposition, entanglement, and interference, with a grounded look at what quantum computers can and cannot do. |
| 2 | [Why Quantum Computers Still Can't Beat Your Laptop](https://dev.to/ganesh_rajendran_art/why-quantum-computers-still-cant-beat-your-laptop-31b4) | [`blog-quantum-computing-intro.md`](archive/blog-quantum-computing-intro.md) | Quantum computing without hype: interference, error correction, realistic 2033 milestones, and post-quantum cryptography transitions. |

---

## Standalone Essays

| Title | Archive | Summary |
|:---|:---|:---|
| [The 32k Cliff: Hardware for Local AI Coding](https://dev.to/ganesh_rajendran_art/the-32k-cliff-choosing-the-right-hardware-for-your-local-ai-coding-harness-4hoa) | [`blog-local-coding-harness-hardware-guide.md`](archive/blog-local-coding-harness-hardware-guide.md) | Explores the 32k context degradation cliff and compares Mac Studio M5 Ultra, NVIDIA RTX Pro 6000, and NVIDIA DGX Spark. |
| [The Self-Healing Code Thesis: AI and the Next 10 Years](https://dev.to/ganesh_rajendran_art/the-self-healing-code-thesis-compilers-ai-and-the-next-10-years-of-software-49ml) | [`blog-compiler-vs-ai.md`](archive/blog-compiler-vs-ai.md) | Compilers vs. AI over the next decade: GCC vs. Copilot case study, self-healing feedback loops, timeline roadmap, and 11 citations. |
| [The Carmack Pipeline: How DOOM Hacks Predict LLM Architecture](https://dev.to/ganesh_rajendran_art/the-carmack-pipeline-how-dooms-1993-hacks-predict-modern-llm-architecture-392d) | [`blog-carmack-pipeline-doom-to-llms.md`](archive/blog-carmack-pipeline-doom-to-llms.md) | Maps DOOM's 1993 engine techniques (fixed-point math, BSP trees, dirty rectangles, lockstep networking, WAD caching) to frontier LLM serving. |
| [Proving What AI Generates: Lean 4 Inside Clojure](https://dev.to/ganesh_rajendran_art/proving-what-ai-generates-running-formally-verified-lean-4-inside-clojure-services-3hip) | [`blog-lean-jvm-ai-agents.md`](archive/blog-lean-jvm-ai-agents.md) | Bridges formal verification and JVM microservices via the Ansatz Lean/JVM SDK (`org.replikativ/ansatz-lean-jvm`), REPL invocation, and forkable state. |
| [Lean AI Second Brain: Babashka, Git & Local LLMs](https://dev.to/ganesh_rajendran_art/lean-ai-second-brain-babashka-git-local-llms-14gk) | [`blog-lean-ai-second-brain.md`](archive/blog-lean-ai-second-brain.md) | Zero-leak AI second brain built with Markdown, Git, Babashka, and local Ollama (`15ms` search, no vector DB bloat). |
| [The Co-Design Flywheel: Recursive AI Across All Seven OSI Layers](https://dev.to/ganesh_rajendran_art/the-co-design-flywheel-recursive-ai-across-all-seven-osi-layers-3863) | [`blog-recursive-osi-codesign.md`](archive/blog-recursive-osi-codesign.md) | How recursive AI co-design across hardware, networking, and software beats horizontal stacks from IoT sensors to RoCEv2 GPU clusters. |
| [Local Clojure Coding with Pi: Glimmer Q4 + SQLite FTS5 REPL](https://dev.to/ganesh_rajendran_art/local-clojure-coding-with-pi-glimmer-q4-sqlite-fts5-repl-c36) | [`blog-local-clojure-coding-pi-rag-repl.md`](archive/blog-local-clojure-coding-pi-rag-repl.md) | Zero-cloud Clojure workflow on a 32 GB Mac Studio pairing Pi with Muse Glimmer 1.5 Q4, SQLite FTS5 form-level RAG, and 3-stage REPL/test verification. |

---

## Usage

### Linting Posts

Enforce `CHECKLIST.md` rules (frontmatter, dev.to conformance, title/description lengths, series TOC consistency, acronym definitions, references, and AI footnotes) using Babashka:

```bash
# Lint a post
bb lint_blog.bb archive/blog-game-engines-world-models-all-along.md

# Lint with strict checking (warnings treated as failures)
bb lint_blog.bb archive/blog-game-engines-world-models-all-along.md --strict

# Verify external URLs are reachable
bb lint_blog.bb archive/blog-game-engines-world-models-all-along.md --check-urls

# View linter options
bb lint_blog.bb --help
```

### Publishing to dev.to

Publish blog posts to dev.to with Babashka (API key retrieved via `pass dev.to`). Pre-flight checks from `lint_blog.bb` run automatically before publishing:

```bash
# Publish immediately (title extracted from first # heading)
bb publish_devto.bb archive/blog-compiler-vs-ai.md

# Publish with custom tags (max 4, comma-separated)
bb publish_devto.bb archive/blog-compiler-vs-ai.md --tags ai,compilers,programming

# Save as draft on dev.to without publishing live
bb publish_devto.bb archive/blog-compiler-vs-ai.md --draft

# Update an existing article by ID (PUT)
bb publish_devto.bb archive/blog-world-models-trilemma.md --id 4993516

# Verify external URLs reachable during pre-flight lint
bb publish_devto.bb archive/blog-compiler-vs-ai.md --check-urls

# View CLI options
bb publish_devto.bb --help
```

---

## Acronym Glossary

Terms tracked by `lint_blog.bb` (`common-acronyms`). When adding an allowlisted term here, add it to [`lint_blog.bb`](lint_blog.bb#L23-L39) too (and vice versa).

### Excluded Terms (Must Expand on First Use)

| Term | Expansion | Policy |
|:---|:---|:---|
| CHERI | Capability Hardware Enhanced RISC Instructions | Expand on first use (not allowlisted) |
| FP4 | 4-bit floating point | Expand on first use (not allowlisted) |
| MTE | Memory Tagging Extension | Expand on first use (not allowlisted) |
| PCG | Procedural Content Generation | Expand on first use (not allowlisted) |
| RAG | Retrieval-Augmented Generation | Expand on first use (not allowlisted) |

<details>
<summary><strong>Allowlisted Terms (164 entries — synced with <code>lint_blog.bb</code>)</strong></summary>

| Term | Expansion |
|:---|:---|
| 2D | Two-Dimensional |
| 3D | Three-Dimensional |
| AARON | Proper noun — Harold Cohen's pioneering generative-art program |
| ACL2 | A Computational Logic for Applicative Common Lisp |
| ACM | Association for Computing Machinery |
| AI | Artificial Intelligence |
| ALU | Arithmetic Logic Unit |
| AMD | Proper noun — Advanced Micro Devices |
| AMS | American Mathematical Society |
| API | Application Programming Interface |
| ARM | Advanced RISC Machine (originally Acorn RISC Machine; officially just "Arm") |
| ASCII | American Standard Code for Information Interchange |
| ASPLOS | Architectural Support for Programming Languages and Operating Systems |
| ASUS | Proper noun — ASUSTeK Computer vendor |
| AWS | Amazon Web Services |
| CC | International Conference on Compiler Construction |
| CD | Continuous Delivery / Deployment (in CI/CD) |
| CGO | Symposium on Code Generation and Optimization |
| CI | Continuous Integration |
| CLI | Command-Line Interface |
| COG | Proper noun — project/repo name (e.g. COG Second Brain) |
| CPU | Central Processing Unit |
| CSS | Cascading Style Sheets |
| CTO | Chief Technology Officer |
| CVPR | Conference on Computer Vision and Pattern Recognition (IEEE/CVF) |
| DARPA | Defense Advanced Research Projects Agency |
| DB | Database |
| DDR4 | Double Data Rate 4 (SDRAM, 4th generation) |
| DDR5 | Double Data Rate 5 (SDRAM, 5th generation) |
| DEC | Proper noun — Digital Equipment Corporation |
| DENDRAL | Proper noun — pioneering Stanford expert system (chemical analysis) |
| DGX | Proper noun — Nvidia DGX AI server line |
| DNA | Deoxyribonucleic Acid |
| DNS | Domain Name System |
| DOM | Document Object Model |
| DOOM | Proper noun — id Software's 1993 game |
| DR | Part of `TL;DR` (scanner matches `TL` and `DR` separately) |
| ECC | Error Correcting Code (memory) |
| EOF | End of File |
| ETHIC | Long-context evaluation benchmark — name, not an acronym |
| EU | European Union |
| FBI | Federal Bureau of Investigation |
| FFI | Foreign Function Interface |
| FP6 | 6-bit floating point |
| FP8 | 8-bit floating point |
| FPS | Frames Per Second |
| GB | Gigabyte |
| GB10 | Proper noun — Nvidia GB10 Grace Blackwell Superchip codename |
| GB202 | Proper noun — Nvidia Blackwell GPU die codename |
| GC | Garbage Collection / Collector |
| GCC | GNU Compiler Collection |
| GDDR6 | Graphics Double Data Rate 6 |
| GDDR7 | Graphics Double Data Rate 7 |
| GIF | Graphics Interchange Format |
| GLSL | OpenGL Shading Language |
| GNU | GNU's Not Unix |
| GPT | Generative Pre-trained Transformer |
| GPU | Graphics Processing Unit |
| HBM | High Bandwidth Memory |
| HP | Proper noun — HP Inc. vendor |
| HTML | HyperText Markup Language |
| HTTP | Hypertext Transfer Protocol |
| HTTPS | Hypertext Transfer Protocol Secure |
| HY | Tencent model-name prefix (HY-World, HY-Pano) — proper noun |
| ICML | International Conference on Machine Learning |
| ICSE | International Conference on Software Engineering |
| ID | Identifier |
| IDE | Integrated Development Environment |
| IEC | International Electrotechnical Commission |
| IEEE | Institute of Electrical and Electronics Engineers |
| IF | IF-THEN production-rule keyword — not an acronym |
| II | Roman numeral 2 (list numbering, not an acronym) |
| III | Roman numeral 3 (list numbering, not an acronym) |
| INT4 | 4-bit integer precision |
| INT8 | 8-bit integer precision |
| IO | Input / Output |
| IP | Internet Protocol |
| IRE | Institute of Radio Engineers (venue; predecessor of IEEE) |
| IROS | IEEE/RSJ International Conference on Intelligent Robots and Systems (venue) |
| ISO | International Organization for Standardization |
| IT | Information Technology |
| IV | Roman numeral 4 ("Part IV" numbering, not an acronym) |
| JDK | Java Development Kit |
| JEP | JDK Enhancement Proposal (OpenJDK feature process) |
| JSON | JavaScript Object Notation |
| JTC1 | Joint Technical Committee 1 (ISO/IEC JTC 1, information technology) |
| JVM | Java Virtual Machine |
| LLM | Large Language Model |
| LLMs | Large Language Models (plural of LLM) |
| LLVM | Proper noun — compiler framework (formerly "Low Level Virtual Machine") |
| LM | Language Model (in product names LM Studio, MLX-LM) |
| LMS | LMS Journal of Computation and Mathematics (venue) |
| LMSYS | Large Model Systems Organization (Berkeley SkyLab; Chatbot Arena / LMArena) |
| MB | Megabyte |
| MIT | Massachusetts Institute of Technology |
| ML | Machine Learning |
| MLX | Proper noun — Apple's machine-learning framework for Apple Silicon (officially unexpanded) |
| MSI | Proper noun — Micro-Star International vendor |
| MYCIN | Proper noun — pioneering Stanford expert system (bacterial-infection diagnosis) |
| NAACL | North American Chapter of the Association for Computational Linguistics (venue) |
| NIM | Proper noun — Nvidia Inference Microservices |
| NLP | Natural Language Processing |
| NVIDIA | Proper noun — Nvidia Corporation |
| OEM | Original Equipment Manufacturer |
| OS | Operating System |
| PDF | Portable Document Format |
| PLDI | Programming Language Design and Implementation |
| POSIX | Portable Operating System Interface (used allusively for open standards) |
| PR | Pull Request |
| PROSPECTOR | Proper noun — pioneering SRI expert system (mineral exploration) |
| RAM | Random Access Memory |
| REPL | Read-Eval-Print Loop |
| REST | Representational State Transfer |
| RGB | Red, Green, Blue |
| RISC | Reduced Instruction Set Computer |
| ROM | Read-Only Memory |
| RSJ | Robotics Society of Japan (venue) |
| RTX | Proper noun — Nvidia RTX GPU brand |
| RULER | Long-context evaluation benchmark — name, not an acronym ("what's the real context size") |
| SC22 | Subcommittee 22 (ISO/IEC JTC 1/SC 22, programming languages) |
| SDFs | Signed Distance Function/Field (graphics; plural) |
| SDK | Software Development Kit |
| SEIP | Software Engineering in Practice (ICSE track) |
| SEO | Search Engine Optimization |
| SERP | Search Engine Results Page |
| SHA | Secure Hash Algorithm |
| SIMD | Single Instruction, Multiple Data |
| SPIR | Standard Portable Intermediate Representation (Khronos; SPIR-V is the Vulkan-era version) |
| SQL | Structured Query Language |
| SSH | Secure Shell |
| SSL | Secure Sockets Layer |
| SVG | Scalable Vector Graphics |
| TB | Terabyte |
| TDD | Test-Driven Development |
| TDP | Thermal Design Power |
| THEN | IF-THEN production-rule keyword — not an acronym |
| TL | Part of `TL;DR` (scanner matches `TL` and `DR` separately) |
| TLS | Transport Layer Security |
| TOC | Table of Contents |
| TOPS | Tera Operations Per Second (AI compute metric) |
| TPU | Tensor Processing Unit |
| TPUs | Tensor Processing Units (plural of TPU) |
| TRACTOR | DARPA program — Translating All C to Rust |
| TRT | TensorRT — Nvidia inference library (TRT-LLM) |
| TSMC | Taiwan Semiconductor Manufacturing Company |
| UC | University of California (in UC Berkeley) |
| UI | User Interface |
| URI | Uniform Resource Identifier |
| URL | Uniform Resource Locator |
| USB | Universal Serial Bus |
| USD | United States Dollar |
| UTF | Unicode Transformation Format |
| UV | Texture-mapping coordinate axes (U/V) — not an acronym |
| UX | User Experience |
| VI | Roman numeral 6 ("Part VI" numbering, not an acronym) |
| VII | Roman numeral 7 ("Part VII" numbering, not an acronym) |
| VM | Virtual Machine |
| VRAM | Video Random-Access Memory |
| WASD | Keyboard movement keys (W/A/S/D) — not an acronym |
| WASM | WebAssembly |
| XCON | Proper noun — pioneering DEC expert system (computer configuration) |
| XML | Extensible Markup Language |
| XTDB | Proper noun — Clojure-native database (formerly Crux) |
| YAML | YAML Ain't Markup Language |

</details>
