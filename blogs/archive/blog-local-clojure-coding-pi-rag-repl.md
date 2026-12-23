---
title: "Local Clojure Coding with Pi: Glimmer Q4 + SQLite FTS5 REPL"
published: true
description: "A local, zero-cloud AI coding workflow for Clojure and Babashka on a 32 GB Mac Studio: Muse Glimmer Q4, SQLite FTS5 form chunking, and 3-stage REPL checks."
tags: clojure, babashka, localllm, sqlite
series:
cover_image: https://dev-to-uploads.s3.us-east-2.amazonaws.com/uploads/articles/rt259i77lj6i2bb7cpr0.png
canonical_url: https://dev.to/ganesh_rajendran_art/local-clojure-coding-with-pi-glimmer-q4-sqlite-fts5-repl-c36
devto_id: 5345435
---

Most AI coding tools treat Clojure like Java or Python: they send a wall of file context to a cloud API and hope the generated code compiles. That misses the entire point of Clojure. Clojure is built around a **live REPL**—an interactive feedback loop where you evaluate forms, inspect state, and run targeted tests in milliseconds.

When you pair a local coding agent with a live nREPL and a fast, exact symbol index, you don't need cloud APIs or massive context windows. You get a 100% local, zero-cloud workflow that respects Clojure's interactive nature.

Here is the exact setup I use on a **32 GB Mac Studio**: **Pi** as the coding agent, **Muse Glimmer 1.5 Q4** served via `llama-server`, **SQLite FTS5 (Full-Text Search 5)** (via Babashka) for lightweight retrieval-augmented generation (RAG), and a **3-stage REPL verification** loop.

---

## 1. The 32 GB Stack & Memory Budget

Running a capable coding model alongside a JVM/nREPL on 32 GB of unified memory requires discipline; I covered the hardware trade-offs behind that choice in [*The 32k Cliff: Hardware for Local AI Coding*](https://dev.to/ganesh_rajendran_art/the-32k-cliff-choosing-the-right-hardware-for-your-local-ai-coding-harness-4hoa). Every gigabyte spent on an embedding model or a bloated tool is a gigabyte taken away from your LLM or your JVM heap.

- **Model:** `Muse Glimmer 1.5 30B` served via `llama-server`—either the `UD-Q4_K_XL` or the `Q4_K_M` quantization, both GGUF (llama.cpp quant file format). On-disk size is `~14.6–15.8 GiB` depending on quantization and publisher: 14.61 GiB for `UD-Q4_K_XL` and 15.77 GiB for `Q4_K_M`.
- **Resident memory:** roughly `18–22 GB` including the key-value (KV) cache, depending on context length (measured on my machine).
- **Headroom:** Leaves **~10–14 GB** on 32 GB macOS for the OS, your editor, and a running JVM/nREPL.
- **Agent:** **Pi**, connected to `llama-server`, handling file edits, shell commands, and automatic context compaction.

Because there is no room for a separate GPU-resident embedding model, retrieval has to run on the CPU with zero VRAM overhead.

---

## 2. Lightweight RAG: Why SQLite FTS5 Beats Vectors for Clojure

Vector embeddings are great for fuzzy semantic similarity in prose, but they are a poor fit for Clojure codebases:

1. **Exact symbol matching:** Clojure relies on exact namespaces, `defn` names, and namespaced keywords (`:order/id`). Vector embeddings blur identifiers; **BM25 (Best Matching 25)** in SQLite FTS5 matches them directly.
2. **Zero VRAM overhead:** SQLite FTS5 runs on the CPU in **~25 ms end-to-end** per CLI search (measured on my machine)—no embedding model competing with Glimmer 1.5 Q4 for unified memory.

The same no-vector-DB, Babashka-native search principle from [*Lean AI Second Brain*](https://dev.to/ganesh_rajendran_art/lean-ai-second-brain-babashka-git-local-llms-14gk) applies here, specialized to Clojure forms.

### Form-Level Chunking

Instead of splitting files by arbitrary line counts or character windows, split on **top-level definition forms** (`ns`, `defn`/`defn-`, `defmacro`, `defprotocol`, `deftest`, and common `def*` forms like `def`, `defonce`, `defrecord`, `defmulti`, `defmethod`, `deftype`, `definterface`, and `definline`). Every retrieved chunk is syntactically complete.

Index these sources:
- `src/**/*.clj*` (top-level and nested)
- `test/**/*.clj*`

Store `file_path`, `ns`, `symbol_name`, `start_line`, and `end_line` alongside the form text so the agent knows *where* the symbol lives before it ever opens a file. The indexer carries the most recent `ns` declaration forward onto each following form, so every chunk has a namespace.

### Minimal Babashka FTS5 Indexer & Search CLI

You can build this in a single Babashka script using `edamame` (for location-aware form parsing) and `pod-babashka-go-sqlite3`:

```clojure
#!/usr/bin/env bb
(ns rag
  (:require [babashka.pods :as pods]
            [babashka.fs :as fs]
            [clojure.string :as str]
            [edamame.core :as e]))

(pods/load-pod 'org.babashka/go-sqlite3 "0.2.7")
(require '[pod.babashka.go-sqlite3 :as sqlite])

(def db-path ".rag/index.db")

(defn init-db! []
  (fs/create-dirs ".rag")
  (sqlite/execute! db-path
    ["CREATE VIRTUAL TABLE IF NOT EXISTS chunks USING fts5(
        file_path, ns, symbol_name, start_line, end_line, body,
        tokenize=\"unicode61 tokenchars '_-/:.'\"
      )"]))

(def form-ops
  '#{ns defn defn- defmacro defprotocol deftest
     def defonce defrecord deftype defmulti defmethod definterface definline})

(defn parse-forms [file]
  (let [content (slurp (str file))
        lines   (str/split-lines content)
        forms   (e/parse-string-all content
                  {:all true :row-key :line :end-row-key :end-line
                   :read-cond :allow :features #{:bb}})]
    (loop [[form & more] forms
           current-ns ""
           chunks []]
      (if-not form
        chunks
        (let [m  (meta form)
              op (when (seq? form) (first form))
              sym (when (seq? form) (second form))
              ns-name (if (= op 'ns) (str sym) current-ns)]
          (recur more ns-name
            (if (contains? form-ops op)
              (conj chunks
                {:file_path   (str file)
                 :ns          ns-name
                 :symbol_name (str sym)
                 :start_line  (:line m 1)
                 :end_line    (:end-line m (count lines))
                 :body        (str/join "\n" (subvec lines (dec (:line m 1)) (:end-line m (count lines))))})
              chunks)))))))

(defn index! []
  (init-db!)
  (let [chunks (vec (for [file (concat (fs/glob "src" "**.clj*")
                                       (fs/glob "test" "**.clj*"))
                           chunk (parse-forms file)]
                       chunk))
        sql (str "BEGIN IMMEDIATE; DELETE FROM chunks; "
                 (str/join " "
                   (repeat (count chunks)
                     "INSERT INTO chunks (file_path, ns, symbol_name, start_line, end_line, body) VALUES (?, ?, ?, ?, ?, ?);"))
                 " COMMIT;")
        params (mapcat (fn [chunk]
                         [(:file_path chunk) (:ns chunk) (:symbol_name chunk)
                          (:start_line chunk) (:end_line chunk) (:body chunk)])
                       chunks)]
    (sqlite/execute! db-path (into [sql] params))
    (println "Indexed" db-path)))

(def ^:private fts-syntax
  #"[\"()*]|\b(?:AND|OR|NOT)\b|\b(?:file_path|ns|symbol_name|start_line|end_line|body):")

(def ^:private fts-token
  #"\s+|\"(?:[^\"]|\"\")*\"|[()]|\b(?:file_path|ns|symbol_name|start_line|end_line|body):|\b(?:AND|OR|NOT)\b|[^\s()\"]+|\S")

(def ^:private fts-syntax-token
  #"(?:\s+|\"(?:[^\"]|\"\")*\"|[()]|\b(?:file_path|ns|symbol_name|start_line|end_line|body):|\b(?:AND|OR|NOT)\b)")

(def ^:private qualified-symbol
  #"^([A-Za-z][A-Za-z0-9_.-]*)/([A-Za-z0-9_*+!?<>=$-]+)$")

(defn- quote-fts-term [term]
  (cond
    (re-matches #"[A-Za-z0-9_]+\*?" term) term
    (re-matches #".+\*" term)
      (str "\"" (str/replace (subs term 0 (dec (count term))) "\"" "\"\"") "\"*")
    :else
      (str "\"" (str/replace term "\"" "\"\"") "\"")))

(defn- protect-fts-terms [query]
  (->> (re-seq fts-token query)
       (map (fn [tok]
              (if (re-matches fts-syntax-token tok)
                tok
                (quote-fts-term tok))))
       (apply str)))

(defn- query->fts [query]
  (if-let [[_ ns sym] (re-matches qualified-symbol query)]
    (str "ns:\"" ns "\" AND symbol_name:\"" sym "\"")
    (if (re-find fts-syntax query)
      (protect-fts-terms query)
      (str "\"" (str/replace query "\"" "\"\"") "\""))))

(defn search [query]
  (let [q    (query->fts query)
        rows (sqlite/query db-path
               ["SELECT file_path, symbol_name, start_line, end_line, body
                 FROM chunks WHERE chunks MATCH ? ORDER BY rank LIMIT 8"
                q])]
    (doseq [{:keys [file_path symbol_name start_line end_line body]} rows]
      (println (format "--- %s:%s-%s (%s) ---" file_path start_line end_line symbol_name))
      (println body)
      (println))))

(case (first *command-line-args*)
  "index"  (index!)
  "search" (search (second *command-line-args*))
  (println "Usage: bb rag.clj [index | search <query>]"))
```

Notice the `tokenchars "_-/:."` option on `unicode61`: it keeps Clojure identifiers like `order-items/calculate-total` and `:order/id` intact as single tokens instead of splitting them on hyphens, slashes, or colons.

Instead of running `grep` and reading entire files—which burns context—Pi runs `bb rag.clj search "<query>"` via its shell tool and pulls only the top 5–8 relevant forms. Bare arguments are auto-quoted, so `bb rag.clj search ':order/id'` and `bb rag.clj search order-items/calculate-total` both work. FTS5 operators (`AND`, `OR`, `NOT`) and column filters (`ns:`, `symbol_name:`, and the other indexed columns) are preserved while Clojure identifiers in the same query are quoted automatically, so `bb rag.clj search 'reduce AND :order/price'` and `bb rag.clj search 'ns:order-items'` run as intended. Exact `ns/symbol` queries are rewritten to `ns` + `symbol_name` filters, so a definition matches even when no call site spells the qualified symbol.

`index!` parses every file before replacing the table inside one transaction, so a malformed file aborts the rebuild without leaving a partial index.

One-time setup note: the first `index` or `search` run downloads the `pod-babashka-go-sqlite3` binary (~8 MB) from GitHub. After that, indexing and search are fully offline.

---

## 3. 3-Stage REPL-Driven Verification

Local models are fast, but they still make arity mistakes, miss requires, or break subtle edge cases. Pi treats every edit as **unverified** until it passes three checks via its shell tool:

| Stage                  | Check                                 | Mechanism                                            |
|------------------------|---------------------------------------|------------------------------------------------------|
| **1. Reader / Syntax** | Valid Clojure/EDN (Extensible Data Notation), balanced parens | `bb -e '(edamame.core/parse-string-all (slurp "<file>") {:all true :syntax-quote true :read-cond :allow :features #{:bb}})'` |
| **2. Live REPL Eval**  | Symbol resolution, arity, compilation | Evaluate against `.nrepl-port` (or `bb` for scripts) |
| **3. Targeted Tests**  | Behavioral correctness                | `bb test -n <ns>` or `clojure -M:test -n <ns>` (after adding the configs below) |

The `-n` commands assume a project test task/alias; these minimal configs make them work as written:

`bb.edn`:
```clojure
{:paths ["src" "test"]
 :tasks
 {test {:doc "Run one test namespace: bb test -n <ns>"
        :requires ([clojure.test :as t])
        :task (let [[flag ns-str] *command-line-args*]
                (when-not (and (= "-n" flag) ns-str)
                  (throw (ex-info "Usage: bb test -n <ns>" {})))
                (let [ns-sym (symbol ns-str)
                      {:keys [fail error]} (do (require ns-sym)
                                               (t/run-tests ns-sym))]
                  (System/exit (if (zero? (+ fail error)) 0 1))))}}}
```

`deps.edn`:
```clojure
{:paths ["src"]
 :aliases
 {:test {:extra-paths ["test"]
         :extra-deps {io.github.cognitect-labs/test-runner
                      {:git/tag "v0.5.1" :git/sha "dfb30dd"}}
         :main-opts ["-m" "cognitect.test-runner"]
         :exec-fn cognitect.test-runner.api/test}}}
```

If Stage 2 or Stage 3 fails, Pi reads the error and stacktrace directly from the shell output and self-corrects until green. You never have to copy-paste an exception back into a chat window. Stage 3 applies the same targeted-test discipline as [*Complexity-Aware TDD in Clojure*](https://dev.to/ganesh_rajendran_art/complexity-aware-tdd-in-clojure-from-on2-to-on-log-k-56mo).

---

## 4. Configuring Pi (`AGENTS.md`)

To wire this into Pi, add a concise instruction block to your project's `AGENTS.md` (or `CONTEXT.md`):

```markdown
# Agent Workflow

## Retrieval
- Refresh the index after edits or file changes before searching:
  `bb rag.clj index`
- Before reading whole files, query the local FTS5 index:
  `bb rag.clj search "<symbol or keyword>"`
- Only read specific line ranges returned by the search.

## Verification (Required Before Reporting Done)
Every Clojure/Babashka edit must pass all three stages:
1. **Syntax:** `bb -e '(edamame.core/parse-string-all (slurp "<file>") {:all true :syntax-quote true :read-cond :allow :features #{:bb}})'`
2. **REPL Eval:** Evaluate the modified namespace/forms against `.nrepl-port` (or run `bb` for scripts).
3. **Tests:** Run targeted tests with the project's test task/alias: `bb test -n <ns>` or `clojure -M:test -n <ns>`.

If any stage fails, read the stacktrace and fix it before replying.
```

---

## 5. End-to-End Workflow

1. **Start infrastructure:** Launch `llama-server` with **Muse Glimmer 1.5 Q4** and start your project's **nREPL** (or `bb`).
2. **Keep the index fresh:** Run `bb rag.clj index` at the start of each task and after any edit or file change under `src/` or `test/` before the next search. The full rebuild is atomic and cheap for typical projects.
3. **Run Pi:** Give Pi the task. It queries `bb rag.clj search` for the relevant forms, edits the target files, runs the 3-stage REPL/test verification, and iterates on any failures automatically.

You get the speed of a local 32 GB machine, exact symbol retrieval without VRAM overhead, and the confidence of a live Clojure REPL—all without sending a single line of code to the cloud.

---

## References

- [SQLite FTS5 documentation](https://sqlite.org/fts5.html) and the [`bm25()` ranking function](https://sqlite.org/fts5.html#the_bm25_function)
- [`pod-babashka-go-sqlite3`](https://github.com/babashka/pod-babashka-go-sqlite3)
- [`edamame`](https://github.com/borkdude/edamame)
- [Muse-Glimmer-1.5-30B model card](https://huggingface.co/meta-models/Muse-Glimmer-1.5-30B)
- [`unsloth/Muse-Glimmer-1.5-30B-GGUF`](https://huggingface.co/unsloth/Muse-Glimmer-1.5-30B-GGUF) (`UD-Q4_K_XL`)
- [`NANI-Nithin/Muse-Glimmer-1.5-30B-GGUF`](https://huggingface.co/NANI-Nithin/Muse-Glimmer-1.5-30B-GGUF) (`Q4_K_M`)

---

*Crafted with AI: Research, drafting, review, and refinement assisted by frontier AI models.*
