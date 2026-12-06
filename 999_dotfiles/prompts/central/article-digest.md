---
name: article-digest
description: Study a URL, file, or topic and save a structured digest with an infographic prompt, alternate social visual prompts, and short/long social posts to pwd.
argument-hint: "[url|file|topic]"
---

# Prompt: article-digest

Input: `{{ARGS}}`
Output file: `./<slug>-digest.md` (in `pwd`, `<slug>` = lowercase kebab-case, 2–5 words).

## 1. Ingest Source
- If `{{ARGS}}` is empty: stop and ask for `[url|file|topic]`.
- URL: fetch/search via web tools. If paywalled or truncated, record only observed facts; never extrapolate missing sections.
- File: read via file-reading tool.
- Topic/text: synthesize directly.
- Extract:
  - `Metadata`: Title, Source/Publication, Author(s), Date, URL/Path.
  - `Themes`: Markdown table (`Dimension | Key Points`) with 3–6 rows.

## 2. Generate Visual Prompts (Text-Only)
Select palette, typography, and illustration style matching the source domain. Do not invoke image-generation tools.

1. **Primary — Vertical Infographic:**
   - Must specify: Title, Subtitle, Color Palette, Typography/Style, 4–5 numbered layout sections mapped 1:1 to `Themes`, Source Footer.
2. **Alternates (select 1–2 highest-engagement formats for this content):**
   - `Carousel Deck (4–5 slides)`: multi-pillar frameworks, step-by-step lessons, listicles.
   - `Stat / Quote Card`: single contrarian thesis or stark number.
   - `Comparison Card`: before-vs-after, historical shift, trade-off.
   - `System / Process Diagram`: workflows, architectures, feedback loops.
   - Each alternate prompt must specify: format, aspect ratio, visual layout, exact text copy per panel/slide.

## 3. Generate Social Posts
Rules:
- Use direct state verbs (`is`, `has`, `uses`).
- Ban: `delve`, `crucial`, `testament`, `pivotal`, `leverage`, `utilize`, `additionally`, `seamless`, `robust`, `cutting-edge`.
- Ban: trailing `-ing` filler clauses; `not only X but also Y`.

Formats:
- **Short (X / Mastodon):** `<= 280` characters. Structure: `[Hook] + [Core insight] + [Source]`.
- **Long (LinkedIn):** `60–110` words. Structure: `[Hook] + [3–4 bullet or compact takeaways] + [1 closing question]`.

## 4. Verification Gate (Required Before Exit)
Execute all 3 checks; fix failures before final reply:
1. **Fact Check:** Trace every name, date, number, and claim across `Themes`, `Visual Prompts`, and `Social Posts` back to Step 1 observed source text. Delete or mark `[unverified]` anything unsupported.
2. **Proofread:** Verify Short post `<= 280` chars, Long post `60–110` words, zero banned tokens, no typos.
3. **Sanity Check:** Verify `./<slug>-digest.md` exists, is non-empty, and contains all 4 sections (`Overview`, `Key Themes`, `Visual Prompts`, `Social Media Variants`).

## 5. Save & Exit
- Write `./<slug>-digest.md` with sections: `## Overview`, `## Key Themes`, `## Visual Prompts`, `## Social Media Variants`.
- Reply with only: clickable link to `./<slug>-digest.md` and pass/fail status of the Step 4 Verification Gate.
