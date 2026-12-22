---
name: local-rag
description: "Local Clojure repo search and grounded Q&A using Babashka, SQLite FTS5 (BM25), and an OpenAI-compatible LLM endpoint. Use when setting up or querying local code search for a Clojure/Babashka repository."
---

## Preamble (Run ONLY on interactive execution, NOT for read-only lookup)
```bash
bb ~/.local/share/skills/harness-sync/scripts/skill-start.bb --skill local-rag
```
- Close on completion: `bb ~/.local/share/skills/harness-sync/scripts/skill-end.bb --outcome success`

Lexical (BM25) retrieval + grounded LLM answer over Clojure repos on low-RAM machines (6 GiB RAM, 0 swap, CPU-only). Not embeddings. For exact identifier lookup, ripgrep is faster and fresher — use this for "how does X work" questions spanning several forms.

## Architecture

| Component | Tool | Role |
|---|---|---|
| **Index** | SQLite FTS5 (`<root>/.rag/index.db`) | BM25 over top-level Clojure forms |
| **CLI** | `scripts/rag.bb` (Babashka, `edamame`) | Incremental index, query sanitising, retrieval |
| **SQLite access** | `/usr/bin/sqlite3` CLI via `babashka.process` | No `bb` pod download |
| **LLM** | OpenAI-compatible `/v1/chat/completions` | Local `llama-server` (default) or remote (opt-in) |

Script path: `$HOME/.local/share/skills/local-rag/scripts/rag.bb` (single source in central store).

## Setup

0. **Confirm model and endpoint** before indexing/asking:
   - `MODEL_PATH`: GGUF on disk (6 GiB box: 7B Q4_K_M is the ceiling; larger OOMs).
   - Endpoint: default `http://localhost:8080/v1/chat/completions` (override via `RAG_ENDPOINT` or `--endpoint`).
   - Remote hosts require explicit user consent AND `--allow-remote`; the script refuses non-localhost otherwise.

1. **Start an OpenAI-compatible server** (bounded context, CPU-only):
   ```bash
   ~/.local/bin/llama-server -m "$MODEL_PATH" -c 4096 -t 6 --port 8080 -ngl 0
   ```
   Check `curl -s http://localhost:8080/health` before asking. `-c 4096` covers prompt + answer; the chunk budget below leaves ~512 tokens for output.

2. **Index** (auto-runs before `search`/`ask` unless `--no-index`):
   ```bash
   bb ~/.local/share/skills/local-rag/scripts/rag.bb index --root <repo>
   ```
   - Walks `src/` and `test/`; if neither exists, walks the repo root.
   - Skips `target`, `.git`, `.rag`, `node_modules`, `.cpcache`, `classes`, `out`, `.clj-kondo`.
   - Creates `.rag/.gitignore` (`*`) so the index stays out of git.
   - Incremental by `mtime` + `size`; prunes indexed rows for deleted/renamed files. `--force` reindexes all.

3. **Schema** (`<root>/.rag/index.db`):
   ```sql
   CREATE TABLE IF NOT EXISTS files (
     path TEXT PRIMARY KEY,
     mtime INTEGER NOT NULL,
     size INTEGER NOT NULL
   );
   CREATE VIRTUAL TABLE IF NOT EXISTS code_chunks USING fts5(
     file_path UNINDEXED,
     ns,
     symbol_name,
     keywords,
     line_start UNINDEXED,
     line_end UNINDEXED,
     code,
     tokenize = 'unicode61 tokenchars ''-_!?/'''
   );
   ```
   - `tokenchars` keeps full symbols (`my-ns/fetch-user!`) intact in `code`/`symbol_name`; `keywords` holds lowercased ns + symbol + symbol parts + `defprotocol` method names so bare-name queries match.
   - `line_end` gives verifiable spans.
   - Chunking: one chunk per top-level form (`ns`, `defn`, `defn-`, `defmacro`, `defmulti`, `defonce`, `def`, `defmethod`, `defprotocol`, `defrecord`, `deftype`, `deftest`, `defspec`, `declare`). Hard caps: 2400 chars, 80 lines; oversized forms split on line boundaries (long lines on char windows). Top-level forms are located by a reader-aware balanced scanner (handles strings, regex, char literals, comments, `#_`, `#?`/`#?@`) and parsed with `edamame` (`:read-cond :allow`, features `:clj :bb`); unparseable forms are still indexed as raw chunks with no symbol.

4. **Search (no LLM)**:
   ```bash
   bb ~/.local/share/skills/local-rag/scripts/rag.bb search --root <repo> --query "fetch-user!" --k 5
   ```
   - Query sanitising: extracts identifier/word tokens, lowercases, drops stop words and 1-char terms, adds identifier sub-parts (`fetch-user` → `fetch`, `user`), quotes every term as `"term"*` (internal `"` doubled), joins with `OR`, caps at 8 terms / 16 FTS terms. Raw FTS syntax (`-`, `!`, `*`, `(`, `OR`) in user input cannot crash the query.
   - Ranked by `bm25(code_chunks, 0.0, 2.0, 4.0, 2.0, 0.0, 0.0, 1.0)` ascending (weights favour `symbol_name` and `keywords`). `--k` 1..20, default 5.
   - Output: `=== path:line_start-line_end  ns=...  symbol=...` then fenced code.

5. **Ask (retrieval + LLM)**:
   ```bash
   bb ~/.local/share/skills/local-rag/scripts/rag.bb ask --root <repo> \
     --query "How does fetch-user! handle missing ids?" --k 5
   ```
   - Runs incremental index check first.
   - Retrieval: `LIMIT k` chunks → fenced `clojure` blocks with `path:line_start-line_end` headers.
   - System prompt: answer only from snippets, cite `path:line-range` for every claim, admit insufficiency, no invented code. `max_tokens: 512`, `temperature: 0.2`.
   - Env: `RAG_ENDPOINT`, `RAG_MODEL` (default `local`), `RAG_API_KEY` (optional `Authorization: Bearer`).
   - No hits → prints `No matching chunks` and exits 0 without calling the LLM.

## Failure handling

| Condition | Behaviour |
|---|---|
| `sqlite3` missing or FTS5 unavailable | Non-zero exit with `sqlite3 failed` + stderr |
| Invalid `--k` / empty query | Exit 2 with message |
| LLM endpoint down / error | Exit 1 with error + `llama-server` start hint |
| Non-2xx or missing `choices[0].message.content` | Exit 1 with status/body |
| Non-localhost endpoint without `--allow-remote` | Exit 1, code exfiltration blocked |
| Deleted file left in index | Pruned on next index run |

## Verification (Level 4)

After editing `rag.bb` or setup, run against a fixture repo:
```bash
bb ~/.local/share/skills/local-rag/scripts/rag.bb index --root /tmp/ragfix
bb ~/.local/share/skills/local-rag/scripts/rag.bb search --root /tmp/ragfix --query "fetch-user!" --no-index
bb ~/.local/share/skills/local-rag/scripts/rag.bb search --root /tmp/ragfix --query 'fetch-user! OR (drop "x"' --no-index
bb ~/.local/share/skills/local-rag/scripts/rag.bb ask --root /tmp/ragfix --query "fetch user" --endpoint http://localhost:9/v1/chat/completions
clj-kondo --lint "$HOME/.local/share/skills/local-rag/scripts/rag.bb"
cljfmt check "$HOME/.local/share/skills/local-rag/scripts/rag.bb"
```
Expect: index prints counts; search returns `path:line-line` hits; hostile query returns hits (no FTS error); `ask` against dead endpoint exits 1 with hint; lint 0 warnings; fmt clean.
