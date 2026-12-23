# Local Clojure Coding with Pi: Glimmer 1.5 Q4 + RAG + REPL

Unified workflow for **Pi** backed by **Muse Glimmer 1.5 Q4** (`llama.cpp`) on a **32 GB Mac Studio** for Clojure/Babashka development—no fine-tuning required.

---

## 1. Stack & Memory Budget

- **Model:** `Muse Glimmer 1.5 UD-Q4_K_XL` (`15.7 GB` file, `20.8 GB` unified) or `Q4_K_M` (`16.9 GB` file, `22.0 GB` unified) served via `llama-server`.
- **Headroom:** Leaves ~10–11 GB on 32 GB macOS for the OS, editor, and a running JVM/nREPL.
- **Agent:** **Pi** (connects to `llama-server`, handles file edits, shell commands, and automatic context compaction).

---

## 2. Lightweight RAG (SQLite FTS5 / BM25)

**Why FTS5 over vector embeddings:**
- **Exact symbol matching:** Clojure relies on exact namespaces, `defn` names, and namespaced keywords (`:order/id`). BM25 matches these directly without blurring identifiers.
- **Zero VRAM overhead:** Runs on CPU in ~15 ms with no separate embedding model competing with Glimmer 1.5 Q4.

**Indexing strategy:**
- **Sources:** `src/**/*.clj*`, `test/**/*.clj*`, `deps.edn`, `bb.edn`, `CONTEXT.md`, `docs/adr/*`.
- **Chunking:** Split on **top-level forms** (`ns`, `defn`, `defmacro`, `defprotocol`, `deftest`) so every retrieved chunk is syntactically complete.
- **Metadata per chunk:** `file_path`, `ns`, `symbol_name`, `start_line`, `end_line`.

**How Pi uses it:**
Instead of `grep` + reading entire files (which burns context), Pi runs your FTS5 CLI (`bb rag search "<query>"`) via its shell tool to pull only the top 5–10 relevant forms.

---

## 3. REPL-Driven Verification

Pi treats every edit as unverified until it passes three checks via its shell tool:

| Stage | Check | Mechanism |
|---|---|---|
| **1. Reader / Syntax** | Valid Clojure/EDN, balanced parens | `bb -e '(read-string ...)'` or `edamame` |
| **2. Live REPL Eval** | Symbol resolution, arity, compilation | Evaluate against `.nrepl-port` (or `bb` for scripts) |
| **3. Targeted Tests** | Behavioral correctness | `bb test -n <ns>` or `clojure -M:test -n <ns>` |

If Stage 2 or 3 fails, Pi reads the error/stacktrace directly and can retry. The loop detects failures; it does not prove correctness. It fits tasks where specifying expected behavior in tests is much cheaper than implementing it, with tests owned outside the model.

**External verification wrapper:** write the failing tests yourself, then run Pi through a wrapper that records `git rev-parse HEAD` before the run, checks afterwards that `test/`, `deps.edn`, `bb.edn`, `project.clj`, and `build.clj` did not change and that no untracked files appeared, then runs the suite in a fresh process and rejects zero-assertion runs or missing summaries.

---

## 4. End-to-End Workflow

1. **Start infrastructure:** Launch `llama-server` with **Glimmer 1.5 Q4** and start your project's **nREPL** (or `bb`).
2. **Keep index fresh:** Update the **SQLite FTS5** index over `src/`, `test/`, `deps.edn`, and `CONTEXT.md`.
3. **Configure Pi (`AGENTS.md` / `CONTEXT.md`):** Instruct Pi to:
   - Query `bb rag search` before reading whole files.
   - Verify every edit against `.nrepl-port` or `bb test` before reporting done.
4. **Run Pi through the wrapper:** Author the failing tests and commit them first. The wrapper runs Pi, enforces oracle integrity, and re-runs the tests in a fresh process. A passing wrapper detects failures and oracle violations; it does not prove correctness beyond the written tests.
