---
name: clj-code
description: "Author and verify idiomatic Clojure/Babashka code. Use when writing or refactoring .clj, .cljc, .cljs, or .bb files."
---

# Clojure Authoring & Verification Gate (LLM Spec)

## Preamble (Run ONLY on interactive execution, NOT for read-only lookup)
```bash
bb ~/.local/share/skills/harness-sync/scripts/skill-start.bb --skill clj-code
```
- Close on completion: `bb ~/.local/share/skills/harness-sync/scripts/skill-end.bb --outcome success`

## 1. Failure-Mode Overrides

| Never Emit | Emit Instead | Allowed Exception |
| :--- | :--- | :--- |
| Manual `loop`/`recur` | `map`, `filter`, `remove`, `keep`, `reduce`, `into` | Multi-accumulator tail recursion |
| Single-line dense `defn` | Multi-line form or `->` / `->>` / `some->` | Forms <= 80 cols with <= 2 calls |
| Repeated `get`/`first`/`second` | `{:keys [...]}` or `[x & xs]` destructuring | Single-key lookup |
| `(not (empty? xs))` | `(seq xs)` | None |
| `(catch Exception _ nil)` | Explicit error map, log, or rethrow | Best-effort cleanup with comment |
| `:use` or `:refer :all` | `[:as alias]` or `[:refer [sym]]` | None |
| `defprotocol` / `defrecord` | Plain maps + pure `defn` | Multi-impl dispatch or hot-path profiling |
| Top-level `def` + `atom` | Explicit state arg; `swap!` with pure fn | Managed lifecycle component |
| Lazy seq exiting `with-open` | `mapv`, `into []`, or `doall` inside scope | None |

## 2. Runtime Boundary

- **Babashka (`bb`):** Use built-in `babashka.fs`, `babashka.process`, `babashka.http-client`, `cheshire.core`, `clojure.edn`. Never assume unbundled JVM classes.
- **JVM (`deps.edn`):** Use declared project deps only. Add `^String`/`^long` type hints only on reflection warnings or hot paths.

## 3. Mandatory Post-Edit Gate

Run in order after editing Clojure/Babashka files:
1. `clj-kondo --lint <changed-paths>` -> 0 errors, 0 new warnings.
2. `cljfmt check <changed-paths>` -> run `cljfmt fix` on newly created files only; preserve surgical edits on existing files.
3. Executable proof (Level 4): eval changed namespace via `.nrepl-port`/`.socket-port`, `bb -e`, or `clj-test`.

## Scope Boundary
- Tests: see `clj-test`.
- JVM profiling: see `performance`.
- Cross-namespace impact: see `blast-radius`.
