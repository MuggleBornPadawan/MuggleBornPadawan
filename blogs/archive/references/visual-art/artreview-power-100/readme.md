# 2026 ArtReview Power 100

Reference notes, structured dataset, and static directory for the **2026 ArtReview Power 100** (25th anniversary edition).

## Files

| File                                                                           | Description                                                                                            |
|:-------------------------------------------------------------------------------|:-------------------------------------------------------------------------------------------------------|
| [2026-artreview-power-100-research.md](./2026-artreview-power-100-research.md) | Research summary covering methodology, key themes, and top-10 highlights                               |
| [2026-artreview-power-100-table.md](./2026-artreview-power-100-table.md)       | Markdown table of all 100 ranked entries (rank, name, URL, category, nationality)                      |
| [scrape_power100.bb](./scrape_power100.bb)                                     | Babashka script that enriches the table via `gemini-2.5-flash` (`GEMINI_API_KEY` from `pass`) into EDN |
| [power100_2026.edn](./power100_2026.edn)                                       | Enriched EDN dataset generated from the table                                                          |
| [render_html.bb](./render_html.bb)                                             | Babashka script that renders `power100_2026.edn` into a standalone HTML directory                      |
| [index.html](./index.html)                                                     | Generated static HTML directory                                                                        |

## Usage

Regenerate the enriched EDN dataset (requires `bb` and `pass GEMINI_API_KEY`):

```bash
bb scrape_power100.bb
```

Render `index.html` from `power100_2026.edn`:

```bash
bb render_html.bb
```
