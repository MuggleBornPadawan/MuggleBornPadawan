---
name: unslop
description: Strip AI filler, empty phrases, and verbosity from text or code.
argument-hint: "[text|file]"
---

# Prompt: unslop

## Input Contract
- Target text provided via stdin or argument `{{ARGS}}`.

## Execution Rules
1. Eliminate conversational openers/closings ("Here is...", "I hope this helps").
2. Strip passive adjectives: "seamless", "robust", "scalable", "cutting-edge".
3. Replace nominalizations with direct verbs (`measure` instead of `perform measurement of`).
4. Enforce bulleted table layout if enumerating >2 entities.
5. Exit with sanitized text only.
