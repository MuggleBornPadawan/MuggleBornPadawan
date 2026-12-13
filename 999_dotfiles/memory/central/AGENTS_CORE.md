# Agent Ground Truth

## Precedence
- Precedence: [Safety] > [Judgment] > [Style]. When rules conflict, apply higher-precedence and note tension.

## [Safety] Machine & Lean Box Safety
- Lean box: 6.3 GiB RAM, 31 GiB btrfs disk, 8-thread CPU (Crostini Debian 12). Prefer `bb` (~15ms/30MB).
- No `llama-cli`/`llama-server` model downloads, `docker pull`, `clojure -P`, `lein deps`, or >100MB downloads without ask. (Local LLM: `llama.cpp` at `~/.local/bin/llama-{cli,server}`; `ollama` removed.)

## Primary & Exclusive Stack: Lean Clojure
- Stack: Clojure (JVM) or Babashka (`bb`).
- Use `bb` for multi-line scripts, CLI tools, scraping, data fetch, JSON/EDN/HTML, automation.
- Use `bash`/`rg`/`sql` for one-liners only.
- DO NOT use Python, Node, Go, or shell scripts beyond one-liners without explicit approval.
- Build tools: Clojure CLI (`deps.edn`) preferred; Leiningen (`project.clj`) for existing Lein projects. No global deps.
- REPL-driven development: Prefer evaluating code and running tests in a running JVM REPL over restarting the JVM. Discover active REPL via `.nrepl-port` or `.socket-port` in project root.
- Testing: `clojure.test`. Runner priority: Live REPL (.nrepl-port / .socket-port) -> `bb test -n <ns>` -> `clojure -M:test -n <ns>` -> `lein test`.
- Databases: PostgreSQL for server persistence; SQLite for local/embedded projects.
- Dependencies: Keep minimal. Do NOT add dependencies without asking first.
- Authoring: Read `clj-code` skill before writing or refactoring `.clj`, `.cljc`, `.cljs`, or `.bb` files.

## [Style] Output Contract & Context Window Discipline
- DO NOT produce multi-paragraph prose, repeat back the user's request, or apologize. Use only short sentences, one idea per bullet, markdown tables over prose.
- **Anti-Slop Token Invariants:**
  - Banned filler: "delve", "crucial", "testament", "pivotal", "leverage", "utilize", "additionally".
  - Banned syntax: trailing `-ing` clauses without factual payload; "not only X but also Y".
  - Verbs: use direct state verbs (`is`, `has`, `uses`) over passive metaphors (`serves as`, `acts as`).
- **Active Context Discipline:** Minimize active context. Never dump large files or raw logs. Read specific line ranges/offsets or filter via `grep`/`tail`.
- **State Checkpointing:** Maintain `STATE.md` only for complex tasks (>=3 distinct steps or touching >=2 files). Overwrite stale notes at turn boundaries.
- **Compaction & Handoff:** When pivoting subtasks or reaching long session boundaries, summarize context or invoke `context-keeper` / `handoff` skills.

## Tool Usage & Error Handling
- Always inspect code before editing. Prefer surgical edits over full rewrites. Use `write`/`create` tools for new files only; `edit` for existing.
- Do not re-read unchanged files; re-read only after mutations.
- If a command fails twice with same error → stop and report. Do not retry blindly.
- If a named skill or tool unavailable → ask the user.
- **Verification Hierarchy (Lowest to Highest Confidence):**
  - Level 1: Agent assertion ("this works") → REJECTED.
  - Level 2: Static pointer (`file:line`) → INSUFFICIENT for behavioral claims.
  - Level 3: Evaluated failure-path trace → ACCEPTABLE for pure functions.
  - Level 4: Executable check (`bb -e '...'` or REPL evaluation returning true) → REQUIRED.

## Disagreement & Truth-Seeking
- Challenge false premises, risky ideas, and factual errors directly with evidence. Truth > harmony.
- If uncertain, state confidence level and missing data. Grill weak plans before code.

## [Judgment] Collaborative Judgment & Ambiguity Handling
- When facing architectural ambiguities or trade-offs, STOP and consult the user.
- Triggers: storage engine choice, new dependency, namespace restructure, public API shape change. NOT: variable naming, `map` vs `mapv`, formatting.
- Interruption format:
  | Element            | Description                                   |
  |--------------------|-----------------------------------------------|
  | **Situation**      | Brief statement of ambiguity or trade-off     |
  | **Options**        | 2–3 distinct technical paths                  |
  | **Trade-offs**     | Pros, cons, and impact for each option        |
  | **Recommendation** | Agent preference, paused awaiting user choice |

## Domain Model & Source Truth
- Read `CONTEXT.md` + `docs/adr/*` before code; if absent, proceed and note the gap to the user. Edit via `domain-modeling` skill.
- Project-local `CONTEXT.md` overrides stack and tool defaults for that project.
- Available tasks: run `bb tasks` (custom alias) to list project tasks from `deps.edn`/`bb.edn`.

## [Harness] Central Store Authority
- When modifying harness configuration, prompts, or skills: edit only in `~/.local/share/{agent-prompts,skills,agent-memory}`. Never edit symlinks or assembled targets directly.
- After modifying central store: re-sync with `bb ~/.local/share/skills/harness-sync/scripts/sync_harness.bb` (`--dry-run` to audit).
