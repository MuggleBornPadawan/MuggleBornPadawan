---
name: article-digest
description: Study a URL, file, or topic and save a structured digest with an infographic prompt, alternate social visual prompts, and short/long social posts to pwd.
argument-hint: "[url|file|topic]"
---

# Prompt: article-digest

Digest `{{ARGS}}` in a single pass and save `<slug>-digest.md` in `pwd`.

## 1. Study Source
- **URL:** Fetch/search via web tools.
- **File:** Read via file-reading tool.
- **Topic/Text:** Synthesize directly.
- Extract **Metadata** (Title, Publication/Source, Author, Date, URL/Path) and a concise **Key Themes & Takeaways** markdown table.

## 2. Visual Prompts (Text-Only)
Produce ready-to-use image-generation prompts with an **adaptive aesthetic** (palette, typography, illustration style) matched to the topic's domain.

1. **Primary — Vertical Infographic Prompt:** Title, subtitle, 4–5 structured visual sections mapped to the key themes, color palette, typography, and source footer.
2. **Alternates (1–2 best-fit for social engagement):** Pick the 1–2 formats that best fit the material:
   - **Carousel Deck (4–5 slides):** Best for multi-pillar frameworks, step-by-step lessons, or listicles (LinkedIn/Instagram).
   - **Stat / Quote Card:** Best for a single contrarian insight, stark number, or punchy thesis (X/LinkedIn).
   - **Comparison / Before-vs-After Card:** Best for historical shifts, trade-offs, or old-vs-new models.
   - **System / Process Diagram:** Best for workflows, architectures, or cause-and-effect loops.

## 3. Social Media Variants
Write two versions using direct state verbs (`is`, `has`, `uses`). No AI filler ("delve", "crucial", "testament", "pivotal", "leverage", "utilize", "additionally"), no trailing `-ing` fluff, no "not only X but also Y".

- **Short (X / Mastodon):** <= 280 characters. Hook + core insight + source.
- **Long (LinkedIn):** 60–110 words. Crisp hook + key takeaways + closing question to prompt discussion.

## 4. Save & Output
1. Derive a short kebab-case `<slug>` from the title/topic.
2. Write `<slug>-digest.md` in `pwd` containing:
   - Overview & Key Themes table
   - Primary Infographic Prompt + Alternate Visual Prompt(s)
   - Social Media Variants (Short + Long)
3. Reply concisely with the clickable link to `<slug>-digest.md` and a brief summary of the generated sections.
