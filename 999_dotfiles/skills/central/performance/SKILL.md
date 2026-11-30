---
name: performance
description: "Optimize Clojure hot paths. Use when profiling, GC pauses, or zero-allocation pipelines."
---

# Clojure Performance Engineering
## Preamble (Run ONLY on interactive execution, NOT for read-only lookup)
```bash
bb ~/.local/share/skills/harness-sync/scripts/skill-start.bb --skill performance
```
- Close on completion: `bb ~/.local/share/skills/harness-sync/scripts/skill-end.bb --outcome success`

Optimization discipline for Clojure on the JVM.
Follow these steps to optimize hot paths without damaging idiomatic code.

## Core Rule: Measure First

Do not optimize without measurement.
Premature optimization damages Clojure readability and breaks REPL workflow.

1. **Profile first:** Identify the exact bottleneck function.
2. **Benchmark:** Get a reliable baseline number.
3. **Optimize:** Apply surgical changes to the hot path only.
4. **Verify:** Re-benchmark to confirm speedup and check allocations.

### Invariant: Explain the Number
Never report speedups without satisfying these preconditions:
- Warmup verified (JIT threshold reached; minimum 2 Criterium quick-bench runs).
- Allocation delta verified (compare `(c/quick-bench ...)` GC cycle counts).
- Confounders ruled out: no lazy-seq evaluation deferred outside measured scope.
- Hardware invariant: report CPU thread load during test run.

---

## 1. Profiling and Benchmarking

### Microbenchmarks: Criterium
Do not use `time` for microbenchmarks. Warm-up and GC distort results.

```clojure
(require '[criterium.core :as c])

;; Fast check (seconds)
(c/quick-bench (my-function arg))

;; Full statistical benchmark
(c/bench (my-function arg))
```

### System Profiling: clj-async-profiler
Profile workloads without JVM safepoint bias. Generate flame graphs.

```clojure
(require '[clj-async-profiler.core :as prof])

;; Profile block execution
(prof/profile (run-workload))

;; View flame graph in browser
(prof/serve-ui 8080)
```

---

## 2. Eliminate Compiler Friction

Enable compiler warnings at the top of performance namespaces:

```clojure
(set! *warn-on-reflection* true)
(set! *unchecked-math* :warn-on-boxed)
```

* `*warn-on-reflection*`: Warns when Clojure falls back to slow reflection.
* `*unchecked-math* :warn-on-boxed`: Warns when math operations box numbers into objects.

---

## 3. Hot-Path Patterns — see `references/patterns.md`
> Patterns A-G (primitive loops, transducers, transients, defrecord, arrays, StringBuilder, ByteBuffer) moved.
> SKILL.md keeps: Measure first → Profile → Benchmark → Optimize hot path only → Verify.

## 4. Checklist — see `references/patterns.md` for full verify list

## References
- Full patterns: `references/patterns.md`
