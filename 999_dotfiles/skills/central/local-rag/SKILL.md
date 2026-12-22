---
name: local-rag
description: Scaffold and run lightweight Clojure repo RAG using Babashka, SQLite FTS5 (BM25), and local llama-server. Use when setting up or querying local code search for a Clojure/Babashka repository.
---

# Local Clojure RAG (`bb` + SQLite FTS5 + `llama-server`)

Lightweight, model-agnostic RAG for Clojure repositories on low-RAM machines (6 GiB RAM, 0 swap, CPU-only).

## Architecture

| Component | Tool | Role |
|---|---|---|
| **Index** | SQLite FTS5 (`.rag/index.db`) | BM25 lexical search over top-level Clojure forms |
| **Chunker / CLI** | Babashka (`bb`) + `edamame` | Incremental `mtime` indexing and query orchestration |
| **LLM** | OpenAI-compatible `/v1/chat/completions` | Any local `llama-server` GGUF or remote endpoint (default: `http://localhost:8080`) |

## Setup

0. **Confirm Model & Endpoint**: Before scaffolding or running RAG, ask the user which model (`MODEL_PATH`) and OpenAI-compatible endpoint (default: `http://localhost:8080/v1/chat/completions`) they want to use.

1. **Start an OpenAI-compatible server** (e.g. `llama-server` with bounded context for 6 GiB RAM):
   ```bash
   ~/.local/bin/llama-server \
     -m "$MODEL_PATH" \
     -c 4096 -t 6 --port 8080
   ```

2. **SQLite Schema** (`.rag/index.db`):
   ```sql
   CREATE TABLE IF NOT EXISTS files (
     path TEXT PRIMARY KEY,
     mtime INTEGER NOT NULL
   );

   CREATE VIRTUAL TABLE IF NOT EXISTS code_chunks USING fts5(
     file_path,
     ns,
     symbol_name,
     line_start UNINDEXED,
     code,
     tokenize = 'unicode61 tokenchars ''-_/?!*.'''
   );
   ```
   `tokenchars` keeps Clojure symbols (`my-ns/fetch-user!`) intact as single tokens.

3. **Chunking & Incremental Indexing**:
   - Walk `src/` and `test/` for `.clj`, `.cljc`, `.bb`.
   - Compare file `mtime` against `files`; skip unchanged files.
   - Parse top-level forms (`ns`, `defn`, `defn-`, `defmethod`, `defprotocol`, `def`) with `edamame`.
   - Delete stale `code_chunks` by `file_path`, insert new chunks, update `files`.
   - Run the incremental `mtime` check automatically on every `ask` call (takes milliseconds).

4. **Retrieval & Generation**:
   - Query `code_chunks` ordered by `bm25(code_chunks)` with `LIMIT 5`.
   - Format matches as fenced `clojure` blocks with `file_path:line_start`.
   - Prepend to prompt and POST to `http://localhost:8080/v1/chat/completions`.
