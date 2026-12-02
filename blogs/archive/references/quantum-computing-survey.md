# Quantum Computing: A Broad Survey

**Prepared:** 3 December 2026
**Audience:** informed outsider — assumes no quantum mechanics, assumes you can read a table.
**Scope:** hardware modalities, error correction, algorithms, applications, cryptography, money, and how to read claims.
**Method:** primary sources where they exist (papers, standards, regulator and company documentation). Company roadmaps are labelled as such.

> **How flags work in this document.** Caveats are marked where the claim appears, not collected in an appendix.
> **⚠** marks something that changes how you should read the adjacent number or claim.
> **Confidence scale:** **High** = peer-reviewed and independently replicated, or a published standard. **Medium** = peer-reviewed but single-group, or company-reported with detailed technical documentation. **Low** = roadmap, preprint, or press release with no independent verification.

---

## 0. Bottom line

- The physics is real. The engineering is real. A *useful* machine is not here.
- The 2024–2026 story is **error correction crossing threshold**: on three platforms, adding physical qubits now lowers logical error rates instead of raising them.
- No quantum computer has run a commercially useful workload faster than the best classical method. Every "advantage" so far is a benchmark, a model system, or a claim that classical simulation later narrowed.
- The one consequence that already matters is cryptographic. RSA and elliptic-curve crypto are on a 2030–2035 retirement schedule, independent of whether the hardware arrives on time.
- Best calibrated outside estimate for a useful machine: DARPA's 2033 bar. DARPA says it is "more likely than not" that *at least one* company gets there. Anchor on that, not on vendor decks.

### Red flags at a glance

| # | Flag                                                    | Why it bites                                                                                    | Where  |
|---|---------------------------------------------------------|-------------------------------------------------------------------------------------------------|--------|
| 1 | **"Logical qubits" without a code distance**            | Distance-2 codes detect but cannot correct; runs get discarded                                  | §3, §4 |
| 2 | **Λ compared across different codes**                   | Color codes and surface codes have different thresholds; the ratio is not a like-for-like score | §3     |
| 3 | **Error per cycle, not per second**                     | Cycles differ by 100–1000× between modalities; per-cycle numbers flatter fast hardware          | §3     |
| 4 | **Advantage claims on model systems**                   | Every claim so far is a benchmark or toy Hamiltonian, not a customer workload                   | §6     |
| 5 | **"No classical method matched it"**                    | Usually means the best classical method was not run                                             | §6, §9 |
| 6 | **Roadmap dates treated as forecasts**                  | IBM's Kookaburra 2026 milestone was quietly dropped from the roadmap                            | §4     |
| 7 | **Topological qubit claims**                            | Nature's own editor's note contradicts the press release; no replication                        | §2     |
| 8 | **Photonic fidelities quoted conditional on detection** | Photon loss, the dominant error, is excluded from the quoted number                             | §2     |

---

## 1. What the machine actually does

A qubit is a two-level quantum system. It can hold a superposition of 0 and 1, and it can be entangled with other qubits so that the joint state has no independent description per qubit.

A computation is a sequence of unitary operations on the joint state. Measurement returns one classical bit per qubit and destroys the superposition. Speedup comes from **interference**: the algorithm arranges amplitudes so that wrong answers cancel and right answers add.

Three physical facts shape everything downstream.

| Constraint                                                         | Consequence                                                                                                                          |
|--------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------|
| **No-cloning theorem** — an unknown quantum state cannot be copied | No mid-computation checkpointing, no fan-out of data, no backup copy                                                                 |
| **Measurement collapses the state**                                | Output is classical bits; you often need many repetitions and amplitude amplification to extract an answer                           |
| **Decoherence**                                                    | Any coupling to the environment leaks information and destroys the state; hence millikelvin temperatures, vacuum, magnetic shielding |

A fourth, less quoted constraint matters for applications: **loading classical data is expensive**. There is no working qRAM. Preparing an arbitrary $n$-qubit state takes exponentially many gates in general. Most "quantum machine learning on your database" proposals die here, at the input stage, before the algorithm runs.

### What this buys you, in principle

| Task                              | Quantum cost vs. best known classical           | Proven?                                     |
|-----------------------------------|-------------------------------------------------|---------------------------------------------|
| Integer factoring, discrete log   | Exponential                                     | Yes, given fault tolerance (Shor 1994)      |
| Unstructured search               | Quadratic, and optimal in the black-box model   | Yes (Grover 1996)                           |
| Fermionic / spin model simulation | Exponential for some instances                  | Yes in principle; input and readout caveats |
| Linear algebra (HHL, QSVT)        | Exponential only under strong input assumptions | Contested — see §5                          |
| Combinatorial optimization        | Unknown; no asymptotic advantage established    | No                                          |
| Training classical ML models      | No known advantage on classical data            | No                                          |

The theoretical frame: **BQP** is the class of problems a quantum computer solves efficiently. Factoring is in BQP. It is unknown whether BQP contains NP, and most theorists conjecture it does not. There is no natural NP-hard problem with a proven quantum speedup.

---

## 2. The hardware bets

Six architectures are under serious development. They differ in what a qubit physically is, which determines error rates, connectivity, speed, and what breaks at scale.

| Modality                     | Encoding                                                       | Best public 2026 numbers                                                                      | Strength                                                   | Weakness                                           | Leaders                                   |
|------------------------------|----------------------------------------------------------------|-----------------------------------------------------------------------------------------------|------------------------------------------------------------|----------------------------------------------------|-------------------------------------------|
| **Superconducting transmon** | Microwave-driven circuits at ~10–20 mK                         | 105 qubits; 2Q error 0.33%; 1.1 µs cycle; Λ = 2.14                                            | Fast gates; mature chip fabrication                        | Dilution fridge; dense wiring; planar connectivity | Google, IBM, USTC, Rigetti                |
| **Trapped ion**              | Hyperfine states of a single ion; laser or electronic control  | 98 qubits; 2Q error 7.9 × 10⁻⁴; all-to-all; Λ = 12 (color code)                               | Best fidelities; long coherence; full connectivity         | Slow gates; optics and wiring scale badly          | Quantinuum, IonQ, AQT                     |
| **Neutral atom**             | Atoms in optical tweezers; Rydberg gates                       | 1,000+ atoms; toric code run to 90 cycles with atom reloading                                 | Qubit count; reconfigurable connectivity                   | Atom loss; millisecond cycles                      | Atom Computing, QuEra, Infleqtion, Pasqal |
| ⚠ **Photonic**               | Single photons in dual-rail encoding; fusion-based measurement | Chipset in GlobalFoundries 300 mm flow; fidelities quoted **conditional on photon detection** | Room-temperature compute; fiber networking; fab-compatible | Photon loss; probabilistic sources; detectors      | PsiQuantum, Xanadu                        |
| ⚠ **Topological**            | Majorana zero modes in semiconductor–superconductor nanowires  | No peer-reviewed working qubit                                                                | Would be hardware-protected at the physical layer          | Contested physics; no independent replication      | Microsoft                                 |
| **Silicon spin**             | Electron spins in quantum dots, CMOS-compatible                | 8-dot array on a 300 mm line                                                                  | Fab compatibility; small footprint                         | Qubit count; device uniformity                     | Diraq, Quantum Motion, Intel              |

### ⚠ The Microsoft caveat is not a rounding error

> Nature attached an editor's note to the February 2025 Majorana paper stating that the results "do not represent evidence for the presence of Majorana zero modes in the reported devices." In June 2026 Nature published a peer-reviewed *Matters Arising* by Henry Legg alleging two coding errors in Microsoft's topological gap protocol — an antisymmetrisation step indexed by array position rather than physical voltage, and plotting code that displayed only the largest candidate region — plus raw transport data that appears disordered and gapless. Microsoft published a rebuttal and stands by the result. No outside laboratory has reproduced the parity readout.
>
> **Confidence: Low.** Treat the 2029 timeline as a company plan, not an engineering schedule.

Sources: <https://www.nature.com/articles/s41586-024-08449-y> · <https://www.theverge.com/tech/956450/nature-microsoft-quantum-computing-majorana-1-claims> · <https://www.scientificamerican.com/article/top-quantum-computer-expert-claims-microsofts-topological-qubit-doesnt-hold-up/>

---

## 3. Error correction: the actual milestone

### Why it is the whole game

Physical error rates sit around 10⁻³ per gate. Many algorithms need effective error rates around 10⁻¹⁰ to 10⁻¹². You cannot get there by making better qubits alone; you get there by **encoding one logical qubit across many physical qubits**.

The **threshold theorem**: below a critical physical error rate, the logical error rate falls exponentially as the code grows. Above it, adding qubits makes things worse. For the surface code under circuit-level noise, the threshold is roughly 1%.

The surface code uses $2d^2 - 1$ physical qubits per logical qubit at distance $d$. That ratio — hundreds to thousands of physical qubits per logical qubit — is the central engineering cost of the field.

### Google Willow, December 2024

| Metric             | Value                                                                                 |
|--------------------|---------------------------------------------------------------------------------------|
| Qubits             | 105                                                                                   |
| Code               | Distance-7 surface code, 101 physical qubits (49 data, 48 measure, 4 leakage removal) |
| Logical error      | 0.143% per cycle                                                                      |
| Suppression factor | Λ = 2.14 ± 0.02 per distance step                                                     |
| Logical lifetime   | 291 µs, vs 85 µs median physical qubit (2.4×)                                         |
| Real-time decoding | 63 µs average latency at d=5, against a 1.1 µs cycle                                  |
| Projection to 10⁻⁶ | Distance 27, ~1,457 physical qubits                                                   |

This is the first demonstration of exponential error suppression with code distance on a multi-qubit code. Repetition codes up to distance 29 revealed a correlated-error floor at 10⁻¹⁰, occurring roughly once per hour — an unexplained mechanism that will matter at scale.

Sources: <https://www.nature.com/articles/s41586-024-08449-y> · <https://quantumai.google/site-assets/downloads/willow-spec-sheet.pdf>

### Quantinuum Helios, 2026

Color codes at d = 3, 5, 7 on 98 trapped-ion qubits:

| Metric                         | Value                                       |
|--------------------------------|---------------------------------------------|
| Logical error at d=7           | 5 × 10⁻⁶ per syndrome extraction cycle      |
| Suppression factor             | Λ = 12 (memory)                             |
| Logical Clifford suppression   | Λ = 9 (d=3 → d=5)                           |
| Record logical memory fidelity | 99.9995% per cycle                          |
| Logical qubits demonstrated    | 48 error-corrected; up to 94 error-detected |

Sources: <https://arxiv.org/abs/2610.24077> · <https://www.quantinuum.com/blog/quantinuum-closes-in-on-one-million-error-free-operations>

### ⚠ Three cautions on comparing these numbers

> 1. **Λ is not comparable across codes.** Color codes have a lower threshold but better sub-threshold scaling than surface codes. Quoting Λ = 12 against Λ = 2.14 compares two different codes with different thresholds, and flatters one while underselling the other.
> 2. **Error per cycle is not error per second.** Superconducting cycles are ~1 µs; trapped-ion cycles are hundreds of microseconds to milliseconds. For algorithm runtime, what matters is error per unit *time* and gate throughput, not per-cycle error. Fast, noisier hardware can win on wall clock.
> 3. **"Logical qubit" has three distinct meanings.**
>    - **Corrected**: distance ≥ 3, errors detected and fixed during the run.
>    - **Detected**: distance 2, errors flagged and affected runs discarded (post-selection).
>    - **Post-selected**: any of the above with a discard rate large enough to do the work.
>
>    A headline count means nothing without code distance and discard rate.

### ⚠ The metric-drift problem, illustrated

> Infleqtion announced "30 logical qubits" in September 2026, encoded in 80 atoms. The code is distance-2 `[[8,3,2]]`, run with post-selection: it detects an error but cannot correct one. Its earlier 2026 target specified **error correction**; the target it met specified **detection**, and the 2028 target of 100 logical qubits was restated without the error-correction condition or the million-operation target given to investors in March.
>
> This is not fraud. It is the ordinary gravitational pull of a marketing metric. Read every count against the code distance.

Source: <https://postquantum.com/industry-news/infleqtion-30-logical-qubits/>

### Honest scoreboard, late 2026

| Measure                                               | State of the art                      |
|-------------------------------------------------------|---------------------------------------|
| Error-corrected logical qubits doing real computation | Single digits to low double digits    |
| With detection and post-selection                     | Tens (48–96)                          |
| Needed for first scientific utility                   | Low hundreds                          |
| Needed for commercial workloads                       | Thousands                             |
| Needed to break RSA-2048                              | ~1 million noisy physical qubits (§5) |

---

## 4. Where the hardware stands

| Player                         | Delivered                                                                             | Next public claim                                                                                                           | Claim confidence    |
|--------------------------------|---------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------|---------------------|
| **Google**                     | Willow 105q; below-threshold QEC; Quantum Echoes                                      | Milestone 3 long-lived logical qubit; "commercially relevant by end of decade" (March 2026)                                 | Medium              |
| **IBM**                        | Heron 156q; Nighthawk r2 120q / 7,500 gates / 100k samples per second                 | Nighthawk r3 520 programmable qubits (2027); two linked = 1,040 qubits; Starling 200 logical qubits / 10⁸ operations (2029) | ⚠ Medium-low        |
| **Quantinuum**                 | Helios 98q; Λ = 12; 48 corrected logical qubits; real-time GPU decoding               | Apollo, full fault tolerance (2029)                                                                                         | Medium              |
| **Atom Computing / Microsoft** | 24 logical qubits (2024, detection); toric code 90 cycles with reloading (2026)       | Magne, 1,200+ atoms, commercial logical qubits on demand (early 2027)                                                       | Medium              |
| **PsiQuantum**                 | Omega chipset in GlobalFoundries production; 3 cabinets of ~100 connected in Milpitas | 2027 Australian facility "operational," not a computer; utility scale later                                                 | ⚠ Low-medium        |
| **Microsoft**                  | Majorana 1 (contested); Majorana 2 preprint (22 s parity lifetime, Z basis only)      | 2029 scalable machine (accelerated from 2033)                                                                               | ⚠ Low               |
| **IonQ**                       | Tempo; Superion 256 announced, first ions trapped, deliveries 2027                    | 10K generation; fault tolerance in a 2027 lab setting per company                                                           | ⚠ Low-medium        |
| **USTC (China)**               | Zuchongzhi 3.2, 107q, d=7 surface code Λ = 1.40; Jiuzhang 4.0, 1,024 squeezed states  | Distance 9 and 11 codes                                                                                                     | Medium — unverified |

Confidence refers to the **next public claim**, not to the hardware already delivered. Delivered milestones are facts; the right-hand column is a forecast.

### Calibration case: IBM's Kookaburra

IBM promised Kookaburra in 2026 as "the first quantum processor module that stores and processes error-corrected information." As of late November 2026, Kookaburra is absent from IBM's hardware roadmap and from its Starling progress update. The path is now described in terms of Nighthawk r3 and Loon.

Source: <https://intelligenceprogress.com/quantum/ibm-roadmap>

A dropped milestone is more informative than a delayed one. It tells you where the engineering actually bit.

### IBM's 2029 architecture, in one paragraph

Starling: 200 logical qubits, 100 million operations, built from **bivariate bicycle qLDPC codes** rather than surface codes. The claim is roughly 10× fewer physical qubits for the same logical error rate. The machine is modular: processor modules linked by microwave "l-couplers" across separate cryostats. As of November 2026, IBM has validated the coupler technology, cut Josephson junction count from ~5,000 to ~2,000 per processor, demonstrated a decoder that meets Starling's requirements, cooled two cryogenic modules as one system, and matched room-temperature gate performance with cryogenic control ASICs. Inter-module error is ~1%, against a 0.1% target.

Source: <https://research.ibm.com/blog/path-to-starling>

That is genuine progress on a hard integration problem. It is also four years of integration work compressed into a claim.

---

## 5. Algorithms: proven, quadratic, heuristic

The single most useful distinction in the field is between three tiers of speedup claim.

| Tier                                                 | Examples                                                                   | Status                               |
|------------------------------------------------------|----------------------------------------------------------------------------|--------------------------------------|
| **Proven exponential vs. best known classical**      | Shor (factoring, discrete log); Hamiltonian simulation for certain systems | Real, requires fault tolerance       |
| **Proven quadratic, optimal in the black-box model** | Grover search                                                              | Real, modest                         |
| **Proven for structured problems only**              | Decoded quantum interferometry (polynomial fitting over finite fields)     | Narrow but genuine                   |
| **Heuristic; no asymptotic advantage established**   | QAOA, VQE, quantum annealing, most "quantum ML"                            | Unproven; benchmarks negative so far |

### Shor's algorithm and the crypto timeline

Shor's algorithm factors $N$ in polynomial time. The resource question is what a real machine costs.

Craig Gidney's 2025 estimate: **2048-bit RSA in under a week with under one million noisy qubits**, assuming a square grid of qubits, 0.1% gate error, 1 µs surface-code cycle, 10 µs control reaction time, and magic state cultivation. The reduction from the 2019 estimate of 20 million qubits comes from approximate residue arithmetic, yoked surface codes for idle logical qubits, and cheaper magic state distillation.

An independent check (FormalRV) puts the schedule at 6.65 days on a 1.05M-qubit machine, with 125 shots and 2.27 years total — worse than the paper's headline, but the same order of magnitude. That is what an honest resource estimate looks like.

Sources: <https://arxiv.org/abs/2505.15917> · <https://www.qprogram.org/shor/gidney-2025>

Two things this is not: a demonstration, and a forecast. It is an estimate conditional on a fault-tolerant machine that does not exist.

### Why quantum machine learning mostly failed

Ewin Tang and successors showed that a large class of "exponential" quantum linear algebra algorithms can be **dequantized**: given the same input assumptions in a classical model (ℓ2-norm sampling instead of QRAM state preparation), a classical algorithm matches them up to polynomial factors.

The pattern: the exponential advantage was an artifact of the input model, not of quantumness.

- Recommendation systems, quantum PCA, low-rank regression, supervised clustering: dequantized.
- HHL survives only with a poly-logarithmic condition number and efficient state preparation — conditions real datasets do not satisfy.
- Sparse matrix inversion remains BQP-complete and resists dequantization, but the practical instances are unclear.

Source: <https://ewintang.com/assets/tang_thesis.pdf>

The remaining honest case for quantum linear algebra is **quantum data** — states produced by another quantum system — where no classical analogue of the input exists.

### Optimization is the weakest case

- One-layer QAOA on 3-regular Max-Cut guarantees a ratio of ~0.692. Goemans-Williamson gives 0.878 on general graphs and 0.9326 on degree-3 graphs.
- A 2026 hardware benchmark across four NP-hard problems (multidimensional knapsack, max independent set, quadratic assignment, market share) found the QAOA-family circuits noise-dominated after compilation, with most feasible low-fidelity outcomes inside the random baseline.
- No asymptotic quantum advantage for NP-hard optimization has been proven, and the black-box lower bound rules out the generic route.

Sources: <https://arxiv.org/abs/2607.11637> · <https://journals.aps.org/pra/abstract/10.1103/hm1z-z9p2>

### ⚠ Chemistry is the strongest case — and it got harder in 2026

FeMoco (the iron-molybdenum cofactor of nitrogenase) has been the flagship benchmark since 2017. Resource estimates run to ~10¹⁰ T gates and thousands of logical qubits for chemical accuracy.

Two 2026 results cut against the optimism:

1. A classical team estimated the FeMoco-76 ground-state energy to chemical accuracy in 2026, at an idealized cost of under a minute on Frontier (extrapolated; a variational calculation without extrapolation would take ~22.9 hours). No formal error bound.
2. A November 2026 economic analysis of 26 benchmark instances found that, even at an optimistic $7,000 per QPU-hour and mid-range CPU clusters, **classical computation remains cheaper for six of seven systems**. FeMoco alone remains sensitive to the classical method and extrapolation strategy.

Sources: <https://arxiv.org/abs/2610.37840> · <https://arxiv.org/html/2611.34889v1>

The benchmark that justified a decade of quantum chemistry roadmaps is now contested by classical methods. That does not kill the case — strongly correlated systems remain hard — but it moves the goalposts.

---

## 6. The "quantum advantage" fights

This is where the field's credibility is decided. 2026 was messy, and the mess is informative.

### Google, October 2025: Quantum Echoes

An out-of-time-order correlator (OTOC) measured on 65 qubits of Willow. Google estimates 13,000× faster than tensor-network contraction on Frontier: 3.2 years of supercomputer time vs 2.1 hours of data collection.

Why it is different from earlier claims: it is **verifiable**. Another quantum computer of similar quality can reproduce the value, and the protocol is robust to noise. Previous sampling claims were not efficiently checkable.

Why it is not yet useful: the accompanying molecular demonstration (15- and 28-atom systems) matched NMR but "is not yet beyond classical." The random circuits in the learning demo remain a toy model.

Sources: <https://www.nature.com/articles/s41586-025-09526-6> · <https://blog.google/innovation-and-ai/technology/research/quantum-echoes-willow-verifiable-quantum-advantage/>

Peer reviewers split on whether it constitutes advantage. Scott Aaronson called it "a decent candidate." Aram Harrow noted that a classical algorithmic advance could still erase it — which is exactly what happened to Google's 2019 claim.

### The 2019 precedent

Sycamore's random circuit sampling: 200 seconds vs an estimated 10,000 years on the best supercomputer. In 2023, USTC ran the same task in about 14 seconds on 1,400 A100 GPUs. On Frontier, the estimate is 1.6 seconds.

That is the base rate for "quantum supremacy" claims: they have a half-life measured in years, not decades.

Source: <https://en.ustc.edu.cn/info/1007/5015.htm>

### IBM, July 2026: three preprints, one revision

IBM announced "the quantum advantage era" with three preprints.

| Claim                                              | Scale                                                                           | What happened                                                                                                                                                                                                                      |
|----------------------------------------------------|---------------------------------------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| Doped Clifford sampling (IBM + UChicago)           | 70 data qubits + 27 ancillas; depth 70; 468 T gates; certified fidelity ≥ 0.284 | Outside team computed exact amplitudes for all 2,051 published samples in 37.3 minutes on 256 H100s. IBM revised the paper, added the challengers as co-authors, and replaced the instance with a 64-qubit ring (fidelity ≥ 0.349) |
| Floquet Ising dynamics (Qedma + RIKEN + BlueQubit) | 74 qubits                                                                       | Unchallenged; unreplicated; late-time results depend on an extrapolation heuristic the authors flag as potentially biased                                                                                                          |
| Operator Loschmidt echo (Algorithmiq)              | 56 qubits                                                                       | Unchallenged; unreplicated; the estimate "lacks a quantitative statement of its accuracy" by the authors' own account                                                                                                              |

The doped Clifford episode is the system working: public circuits, adversarial benchmarking, a redesigned target. It is also not an adjudicated advantage. The original instance did not survive; the revised one is an active candidate taking classical fire.

Sources: <https://quantumobserver.com/ibm-quantum-advantage-preprints/> · <https://quantum-advantage-tracker.github.io/>

### ⚠ The tracker's structural weakness

> An analysis of the Quantum Advantage Tracker found that of 12 instances with both a quantum arm and a classical challenger, in 8 every classical rival shares an institution with the quantum team. In the "observable estimations" registry — the format in which advantage gets announced — no third party has ever submitted a classical method.
>
> Outside scrutiny appears where results are checkable without permission, and disappears where you have to trust the party doing the measurement. That is a structural fact about the scoreboard, not an accusation.

Source: <https://rosettaquantum.com/blog/who-submits-the-classical-rival-en/>

---

## 7. Post-quantum cryptography: the part that already affects you

This is the only quantum-adjacent deadline that is already binding on real systems.

### Standards

| Standard   | Algorithm                                  | Status                                                           |
|------------|--------------------------------------------|------------------------------------------------------------------|
| FIPS 203   | ML-KEM (module-lattice key encapsulation)  | Final, August 2024                                               |
| FIPS 204   | ML-DSA (module-lattice signatures)         | Final, August 2024                                               |
| FIPS 205   | SLH-DSA (stateless hash-based signatures)  | Final, August 2024                                               |
| SP 800-208 | LMS, XMSS (stateful hash-based signatures) | Final, October 2020                                              |
| FIPS 206   | FN-DSA (Falcon)                            | Draft still pending; reworked for fixed-point arithmetic in 2026 |
| FIPS 207   | HQC (code-based backup KEM)                | Selected March 2025; draft pending, final expected 2027          |

ML-KEM is currently the only approved post-quantum key-establishment scheme. SLH-DSA is not part of CNSA 2.0 and is not approved for national-security use.

### Dates

| Milestone                                                | Date        | Scope                                                   |
|----------------------------------------------------------|-------------|---------------------------------------------------------|
| Quantum-vulnerable public-key algorithms **deprecated**  | after 2030  | NIST standards and guidelines (IR 8547, final Oct 2026) |
| Quantum-vulnerable public-key algorithms **disallowed**  | after 2035  | NIST standards and guidelines                           |
| Federal high-value assets: PQC key establishment         | 31 Dec 2030 | EO 14412 / OMB M-26-15                                  |
| Federal high-value assets: PQC signatures                | 31 Dec 2031 | EO 14412 / OMB M-26-15                                  |
| New national-security acquisitions must support CNSA 2.0 | 1 Jan 2027  | CNSSP 15                                                |
| Non-compliant national-security equipment phased out     | 31 Dec 2030 | CNSSP 15                                                |
| CNSA 2.0 mandated for national-security systems          | 31 Dec 2031 | CNSSP 15                                                |
| All national-security systems quantum-resistant          | 2035        | NSM-10                                                  |

Sources: <https://csrc.nist.gov/pubs/ir/8547/final> · <https://www.whitehouse.gov/presidential-actions/2026/06/securing-the-nation-against-advanced-cryptographic-attacks/> · <https://www.nsa.gov/Press-Room/Press-Releases-Statements/Press-Release-View/Article/4615285/nsa-announces-post-quantum-cryptography-measures-to-safeguard-national-security/>

### Why now, if the hardware is not here

**Harvest now, decrypt later.** Traffic captured today under RSA or ECDH can be decrypted once a cryptographically relevant machine exists. If your data has a 10-year confidentiality requirement, the relevant deadline is not the machine's arrival date; it is the arrival date minus the data lifetime.

That turns migration into a data-retention and inventory problem, not a physics problem.

### The practical trap

The 2035 date is the end point, not the start. NIST's own framing is that high-risk systems move much earlier, and NSA's schedule requires new national-security purchases to support CNSA 2.0 from January 2027. Anything with a long service life — firmware roots of trust, embedded devices, archives — needs a plan before the final cut-off, because the signing keys may outlive the hardware.

---

## 8. Money, politics, and the shape of the industry

| Datum                                                             | Value                               | Source                                   |
|-------------------------------------------------------------------|-------------------------------------|------------------------------------------|
| Quantum computing market, 2025                                    | ~$1.4B                              | Hyperion / QED-C                         |
| Projected 2028                                                    | ~$3.0B, ~30% CAGR                   | Hyperion / QED-C                         |
| Quantum technology investment, 2025                               | $12.6B, 6.3× 2024                   | McKinsey Quantum Technology Monitor 2026 |
| Public funding commitments, global                                | ~$56.7B cumulative                  | QED-C                                    |
| Respondents seeing some probability of a "quantum winter" by 2031 | 54%                                 | QED-C                                    |
| QC market projection, 2035                                        | $43B–$71B (conservative–optimistic) | McKinsey                                 |
| DARPA utility-scale bar                                           | 2033                                | DARPA QBI                                |

Two structural observations:

1. **Capital is concentrating in mature players.** Nearly all of 2025's jump came from post-IPO financing ($5.7B) and late-stage venture ($2.3B), not from new entrants. That is a consolidation signal, not a boom signal.
2. **The industry is still grant-dependent.** 52% of surveyed companies received government R&D funding in 2025; 34% took venture capital. Commercial revenue is real but small, and concentrated in on-premises systems to governments and national labs.

### Policy, June 2026

Executive Order 14413 created QC-ADDS — a national effort to build a quantum computer for scientific discovery, with at least one machine hosted at a DOE facility — and directed DOE to run a "Quantum Genesis" competition targeting fault-tolerant systems with **logical qubits in the low hundreds by 2028**, plus a National Quantum Supercomputing User Facility.

The scale is roughly what the physics says a first science machine looks like. The date is aggressive by about two to four years against every vendor roadmap and against DARPA's own 2033 assessment bar.

Sources: <https://www.whitehouse.gov/presidential-actions/2026/06/ushering-in-the-next-frontier-of-quantum-innovation/> · <https://www.energy.gov/science/articles/energy-department-announces-initiative-create-and-deploy-worlds-first>

### DARPA QBI: the best outside scoreboard

The Quantum Benchmarking Initiative exists to answer one question: can any approach reach **utility scale** — computational value exceeding cost — by 2033?

| Stage | What happens                                       | Award ceiling |
|-------|----------------------------------------------------|---------------|
| A     | Concept and feasibility                            | $1M           |
| B     | Detailed R&D plan, risk burn-down, prototypes      | $15M          |
| C     | Government verification and validation on hardware | $300M         |

Six companies are in Stage C as of October 2026: Atom Computing, Diraq, IBM, IonQ, Microsoft, PsiQuantum. Seven remain in Stage B, including Quantinuum, QuEra, Xanadu, Photonic, Nord Quantique, Quantum Motion, and Silicon Quantum Computing.

DARPA's own stated view: "more likely than not that at least one company will be able to create an industrially useful quantum computer by 2033." That is the most credible single number in the field, because DARPA is paid to say no and has no product to sell.

Source: <https://www.darpa.mil/research/programs/quantum-benchmarking-initiative>

### China

China is pursuing all four major modalities, with strong state coordination and an explicit indigenisation strategy.

| System               | Type                                               | Status                                                                              |
|----------------------|----------------------------------------------------|-------------------------------------------------------------------------------------|
| Zuchongzhi 3.0 / 3.2 | Superconducting, 105 / 107 qubits                  | Distance-7 surface code below threshold, Λ = 1.40 (PRL, Dec 2025)                   |
| Jiuzhang 4.0         | Photonic Gaussian boson sampling                   | 1,024 squeezed states, 8,176 modes, up to 3,050 detected photons (Nature, May 2026) |
| Origin Wukong-180    | Superconducting, 180 compute qubits + 251 couplers | Online May 2026; 99.9% 1Q, 99% 2Q fidelity (company-reported)                       |
| Tianyan-504          | Superconducting, 504 qubits                        | Cloud-accessible via China Telecom                                                  |

China accounts for more than half of global quantum patents as of 2025, and has begun domestic production of dilution refrigerators. Independent third-party verification of Chinese system benchmarks is largely absent, which is the main reason to discount the numbers relative to Western results.

Sources: <https://www.csis.org/analysis/understanding-chinas-quest-quantum-advancement> · <https://journals.aps.org/prl/abstract/10.1103/PhysRevLett.134.090601>

---

## 9. How to read the next claim you see

Five questions, in order. Most claims fail at question 1 or 4.

1. **Physical or logical?** A qubit count without a code distance is marketing.
2. **Corrected, detected, or post-selected?** Distance 2 plus discarding runs is not error correction.
3. **Memory or computation?** Storing a logical qubit is much easier than running non-Clifford gates on it. Magic state distillation — the thing that makes T gates possible — has not been demonstrated below threshold by anyone.
4. **Compared to which classical method, at what scale?** "No classical method matched it" usually means "we did not run the best one." Ask for the classical baseline's name and its runtime.
5. **Peer-reviewed, preprint, or press release?** In this field the gap between those three is where most of the error lives. The Microsoft Majorana case is the cleanest example: a Nature paper with an editor's note contradicting the press release.

Add two field-specific checks:

- **What is the cycle time?** Error per cycle across modalities is not comparable. Ask for error per microsecond and gate throughput.
- **Has anyone outside the group reproduced it?** Reproduction, verification, and classical refutation are three different acts. Only the first settles a hardware claim.

---

## 10. What would change the picture

Falsifiable indicators, roughly in order of importance.

| Indicator                                                                 | Why it matters                                                                 | Plausible window |
|---------------------------------------------------------------------------|--------------------------------------------------------------------------------|------------------|
| A logical qubit at 10⁻⁹ error per cycle with real-time decoding           | The gate to algorithm-scale computation; without it, overhead eats the machine | 2028–2032        |
| Below-threshold magic state distillation                                  | The missing piece for universal fault tolerance; nobody has shown it           | 2027–2030        |
| A chemistry result classical methods cannot reproduce, on a real molecule | First genuine scientific utility                                               | 2028–2033        |
| 100+ *corrected* logical qubits with non-Clifford gates                   | "Early fault tolerance" threshold                                              | 2028–2030        |
| A classical algorithm that erases Quantum Echoes                          | Would repeat the 2019 Sycamore pattern                                         | Any time         |
| Independent replication of Majorana parity readout                        | Validates or kills the topological bet                                         | Unknown          |
| Inter-module gate error at 0.1% over 100+ couplers                        | IBM's Starling depends on it entirely                                          | 2028–2029        |

### Two bets I would not take

- **That RSA is broken before 2035.** The resource estimates require a million-qubit fault-tolerant machine with 0.1% gate error. Nothing on the roadmap is within an order of magnitude of that, and the integration problems (wiring, decoding, cryogenics) are not solved at any scale.
- **That a quantum computer beats classical optimization on a business problem this decade.** No asymptotic advantage is proven, the hardware benchmarks are noise-dominated, and the classical heuristics keep improving.

### One bet I would take

- **That post-quantum migration slips past its deadlines.** The standards are final, the policy dates are binding, and the inventory problem is larger than most organizations think. This is the boring, high-probability failure mode.

---

## 11. One-paragraph summary for a decision-maker

Quantum computing is a real technology with a real engineering trajectory, currently at the stage where error correction has just started to work and nothing useful has been computed. The credible timeline for a machine that solves a problem classical computers cannot is the early 2030s, and the credible timeline for a commercially relevant one is later. The near-term action item is not purchasing quantum hardware; it is migrating cryptography off RSA and elliptic curves before 2030, because the threat model that justifies it — harvest now, decrypt later — is already active. Everything else is a research program with a plausible payoff in chemistry and materials science, and an unproven payoff everywhere else.

---

## Sources

### Primary papers and standards

- Google Quantum AI and Collaborators, "Quantum error correction below the surface code threshold," *Nature*, 9 Dec 2024. <https://www.nature.com/articles/s41586-024-08449-y>
- Google Quantum AI and Collaborators, "Observation of constructive interference at the edge of quantum ergodicity," *Nature*, 22 Oct 2025. <https://www.nature.com/articles/s41586-025-09526-6>
- Quantinuum et al., "Quantum error correction well below the color code threshold," arXiv:2610.24077, Oct 2026. <https://arxiv.org/abs/2610.24077>
- Quantinuum et al., "A 98-qubit trapped-ion quantum computer with all-to-all connectivity," *Nature*, 17 Jun 2026. <https://doi.org/10.1038/s41586-026-10676-4>
- Atom Computing and Collaborators, "Quantum error correction with the toric code," arXiv:2606.04079, Jun 2026. <https://arxiv.org/abs/2606.04079>
- C. Gidney, "How to factor 2048 bit RSA integers with less than a million noisy qubits," arXiv:2505.15917, May 2025. <https://arxiv.org/abs/2505.15917>
- E. Tang, "Quantum Machine Learning Without Any Quantum" (thesis), 2023. <https://ewintang.com/assets/tang_thesis.pdf>
- A. M. Dalzell et al., "Quantum algorithms: A survey of applications and end-to-end complexities," arXiv:2310.03011.
- H. Legg, "On the robustness of topological gap detection via transport," *Nature* Matters Arising, 24 Jun 2026; with Microsoft Quantum reply.
- NIST, FIPS 203, 204, 205 (Aug 2024); NIST IR 8547, "Transition to Post-Quantum Cryptography Standards," final, 27 Oct 2026. <https://csrc.nist.gov/pubs/ir/8547/final>
- The Nobel Prize in Physics 2025, scientific background. <https://www.nobelprize.org/prizes/physics/2025/press-release/>

### Company and agency documentation

- Google Quantum AI, Willow spec sheet. <https://quantumai.google/site-assets/downloads/willow-spec-sheet.pdf>
- Google Quantum AI, "Quantum Echoes" announcement, 22 Oct 2025. <https://blog.google/innovation-and-ai/technology/research/quantum-echoes-willow-verifiable-quantum-advantage/>
- Google Quantum AI, neutral-atom expansion, 24 Mar 2026. <https://blog.google/innovation-and-ai/technology/research/neutral-atom-quantum-computers/>
- IBM Research, "Tracking progress on the path to IBM Quantum Starling," 11 Nov 2026. <https://research.ibm.com/blog/path-to-starling>
- IBM, Quantum roadmap 2026. <https://www.ibm.com/roadmaps/quantum/2026/>
- Quantinuum, logical-fidelity record, 19 Oct 2026. <https://www.quantinuum.com/blog/quantinuum-closes-in-on-one-million-error-free-operations>
- Quantinuum, real-time GPU decoding, 2 Dec 2026. <https://www.quantinuum.com/press-releases/quantinuum-demonstrates-first-fault-tolerant-quantum-computation-enabled-by-real-time-gpu-decoding>
- PsiQuantum, Omega platform. <https://www.psiquantum.com/>
- IonQ, Superion 256 launch, 8 Sep 2026. <https://www.ionq.com/news/ionq-launches-superion-product-line-industry-leading-upgradeable-platform-designed-to-scale-manufacturable-fault-tolerant-quantum-computing>
- DARPA, Quantum Benchmarking Initiative. <https://www.darpa.mil/research/programs/quantum-benchmarking-initiative>
- USTC, Zuchongzhi-3 announcement, 3 Mar 2025. <https://en.ustc.edu.cn/info/1007/5015.htm>
- CSIS, "Understanding China's Quest for Quantum Advancement," 29 Jan 2026. <https://www.csis.org/analysis/understanding-chinas-quest-quantum-advancement>

### Policy

- Executive Order 14412, "Securing the Nation Against Advanced Cryptographic Attacks," 22 Jun 2026. <https://www.whitehouse.gov/presidential-actions/2026/06/securing-the-nation-against-advanced-cryptographic-attacks/>
- Executive Order 14413, "Ushering in the Next Frontier of Quantum Innovation," 22 Jun 2026. <https://www.whitehouse.gov/presidential-actions/2026/06/ushering-in-the-next-frontier-of-quantum-innovation/>
- DOE, Quantum Genesis initiative, 22 Jun 2026. <https://www.energy.gov/science/articles/energy-department-announces-initiative-create-and-deploy-worlds-first>
- NSA, CNSA 2.0 and post-quantum measures, 1 Oct 2026. <https://www.nsa.gov/Press-Room/Press-Releases-Statements/Press-Release-View/Article/4615285/nsa-announces-post-quantum-cryptography-measures-to-safeguard-national-security/>

### Market data

- McKinsey, *Quantum Technology Monitor 2026*. <https://www.mckinsey.com/~/media/mckinsey/business%20functions/technology/our%20insights/mckinsey%20quantum%20technology%20monitor%202026%20a%20commercial%20tipping%20point/quantum-technology-monitor-2026.pdf>
- QED-C / Hyperion Research, *State of the Global Quantum Industry 2026*. <https://quantumconsortium.org/mp-files/2026-market-forecast-quantum-computing.pdf>
- MIT Initiative on the Digital Economy, *2026 Quantum Index Report*. <https://ide.mit.edu/insights/2026-quantum-index-report/>

### Trackers and critical reviews

- Quantum Advantage Tracker. <https://quantum-advantage-tracker.github.io/>
- Quantum Observer, "IBM Quantum Advantage: Three Preprints, Three Claims," 1 Aug 2026. <https://quantumobserver.com/ibm-quantum-advantage-preprints/>
- Rosetta Quantum, "90 days later: what remains of IBM's three July 2026 quantum advantage claims?" 30 Oct 2026. <https://rosettaquantum.com/blog/what-remains-of-ibms-three-july-2026-quantum-advantage-claims-en/>
- Rosetta Quantum, "Who submits the classical rival on the Quantum Advantage Tracker?" 10 Sep 2026. <https://rosettaquantum.com/blog/who-submits-the-classical-rival-en/>
- *The Quantum State*, logical-qubit milestones. <https://quantumstate.news/data/logical-qubit-milestones>
- PostQuantum, "Infleqtion 30 Logical Qubits Rely on Error Detection," 24 Sep 2026. <https://postquantum.com/industry-news/infleqtion-30-logical-qubits/>
- *The Register*, "Quantum: 'Five years, that's all we got…'" 28 Nov 2026. <https://www.theregister.com/hpc/2026/11/28/quantum_five_years_thats_all_we_got/5312034>
- Arthur D. Little, "The uncertainty principle of quantum computing progress," 2 Mar 2026. <https://www.adlittle.com/cz-en/insights/viewpoints/uncertainty-principle-quantum-computing-progress>

---

*Confidence labels are defined at the top of this document and marked at each point of use. A number with no label and a peer-reviewed citation in place is **High**. A number with no citation is company-reported and should be read as **Low**.*
