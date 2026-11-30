---
name: blast-radius
description: "Verify cross-namespace impact and hidden invariants using executable Clojure/bb proofs. Use before refactoring or landing shared changes."
---

# Blast Radius Analysis

## Preamble (Run ONLY on interactive execution, NOT for read-only lookup)
```bash
bb ~/.local/share/skills/harness-sync/scripts/skill-start.bb --skill blast-radius
```
- Close on completion: `bb ~/.local/share/skills/harness-sync/scripts/skill-end.bb --outcome success`

## Execution Protocol

| Phase | Action | Machine Output Constraint |
| :--- | :--- | :--- |
| **1. Ingress** | Parse target diff or function signature change. | Vector of modified vars: `[ns/var ...]`. |
| **2. Static Callers** | Run `rg -l "<symbol>"` across repo. | Caller file list. Fail fast if empty. |
| **3. Invariant Scan** | Identify implicit state: keywords, map shapes, dynamic vars. | Map of assumptions: `{:var symbol :expects schema}`. |
| **4. Proof Execution** | Run Babashka / REPL assertion hitting dependent caller code. | Must return `true` or zero exit code; trace on failure. |

## Verification Hierarchy Enforcer
- Reject text-only explanations of safety.
- Require executable proof:
```clojure
;; In-REPL or via `bb -e`:
(assert (= :expected-state (dependent.ns/caller-fn {:sample :data})))
```
