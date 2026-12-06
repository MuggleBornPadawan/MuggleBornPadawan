---
name: blog-gate
description: Review any blog draft for lint, executable code truth, factual sanity, and dev.to render safety. Use when user asks to review, proofread, sanity-check, or pre-publish a blog/post/article.
argument-hint: "[file.md]"
---

Review blog file `{{ARGS}}` (if empty or literal `{{ARGS}}`, use the `.md` path provided by the user; if none, ask before proceeding).

Role: **Verifier only.** MUST NOT edit the target file until the user replies with option picks (e.g., `1A, 3B`).
Evidence rule: Every `PASS`/`FAIL` claim MUST cite observed tool output from this session (Level-4: `bb -e`, REPL `true`, or captured stdout). Model assertions = `REJECTED`.

## 1. Load
1. Read the target `.md` file. Note frontmatter, fenced code blocks, `mermaid` blocks, `$...$` math, and `Run: <file>` references.
2. List the companion asset dir (same dir or `<stem>/` beside the `.md`). Flag any `Run: <file>` that does not resolve to an existing file.

## 2. Lint (deterministic)
1. Run:
   `bb /home/rgroot/MuggleBornPadawan/blogs/lint_blog.bb <file.md> --archive-dir /home/rgroot/MuggleBornPadawan/blogs/archive`
   (Add `--check-urls` when network is available.)
2. Record `[FAIL]` and `[WARN]` counts and lines verbatim. (Lint already checks frontmatter, tags, local/empty links, acronyms, `## References`, AI footnote, and word count—do not duplicate.)
3. If lint exits non-zero or has `[FAIL]`: still run Steps 3–4, skip Step 5, and place the lint output first in Step 6.

## 3. Execute all code (required)
1. Extract each runnable fenced block to `/tmp/<filename-stem>/`, preserving language.
2. Run with pinned toolchains and capture stdout:
   - `clojure` / `bb`: `bb <file>.bb`
   - `c`: `gcc -std=c11 -Wall -Wextra -Werror <file>.c -o <bin> && ./<bin>`
   - `java`: `javac <File>.java && java <File>`
   - Non-runnable blocks (`text`, `output`, `mermaid`, `yaml`, pseudocode): mark `SKIP` (note reason).
   - Missing toolchain: mark `SKIP (toolchain missing)`.
3. Diff actual stdout vs blog-claimed output. Byte counts, hashes, and table values MUST match exactly (`PASS` or `FAIL`).
4. Flag ephemeral values (ports, PIDs, timestamps) as `VARIES`; never assert exact equality.

## 4. Fact sanity
1. Verify every version pin, RFC/standard ID, spec claim, and arithmetic claim:
   - RFC/standard IDs resolve to real documents.
   - Library/JDK/JEP versions exist; API claims match release notes.
   - Recompute byte/MTU/airtime/ratio math explicitly.
2. Flag region-specific constants (radio params, payload limits) missing a region tag.
3. Flag unverified superlatives (`40x`, `25% smaller`) unless attributed in text or `## References`.

## 5. Render + proofread (dev.to)
1. `mermaid` blocks: keep, but require a 1-line plain-text fallback for RSS/search/no-JS.
2. No `$...$` LaTeX: flag for rewrite as plain text (`N+1`) or inline code.
3. No `Run: <missing-file>` promises: flag for `Snippet:` when no repo file exists.
4. Tables: verify column alignment between code constants and printed output.
5. Proofread prose: flag typos, grammar errors, broken Markdown syntax, and dangling/contradictory phrasing.

## 6. Report (no prose essay)
Before emitting, verify every `PASS`/`FAIL` in the tables below is backed by tool output from this session.

Per issue, emit:
```markdown
**<N>. <title>**
- **Situation:** <one line>
- **Recommendation:** <A|B|C> — <one line>

| Option | Change | Cost |
| :--- | :--- | :--- |
| A | ... | ... |
| B | ... | ... |
```

Close with:
- **Lint:** `<N> fail(s), <M> warning(s)` (+ verbatim `[FAIL]`/`[WARN]` lines if any)
- **Exec table:** `| Block | Lang | Status (PASS/FAIL/SKIP/VARIES) | Note |`
- **Fact table:** `| Claim | Status (PASS/FAIL/UNVERIFIED) | Source |`
- End with: `Reply with picks (e.g. 1A, 3B) to apply.`
