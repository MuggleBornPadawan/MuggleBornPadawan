# Series Plan — *The Resistant Medium: Materiality, Code, and Consciousness*

**Target Workspace:** `/home/rgroot/MuggleBornPadawan/blogs` (`dev.to/ganesh_rajendran_art`)
**Primary Source Corpus:** `archive/references/visual-art/` (all 8 primary-source syntheses)
**Series Status:** Parts 1–3 published on `dev.to`; Part 4 staged as a `dev.to` draft (`id: 5213328`, `published: false`, `--strict --check-urls` clean: 0 fails, 0 warnings)
**Target Length:** 4 long-form flagship cultural essays (~2,800–3,800 words / ~13–17 min read each)

---

## 1. Locked Design Decisions (From `/grill-me` Interview)

| Decision                   | Choice                                                                 | Implication                                                                                                                                                                                                                        |
|:---------------------------|:-----------------------------------------------------------------------|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **Series Identity**        | New standalone 4-part series                                           | Own `series:` frontmatter and TOC; cross-links *The Invisible Brush* Parts 1–3 without modifying their published structure                                                                                                         |
| **Series Title**           | `"The Resistant Medium: Materiality, Code, and Consciousness"`         | Anchors physical, digital, and neural themes around one thesis: meaning requires resistance and deliberate human choice                                                                                                            |
| **Narrative Spine**        | Polemic-First Hook → Historical & Cognitive Proof                      | Opens with the contemporary AI slop crisis (Part 1), excavates 100k years of physical friction (Part 2), traces 75 years of digital craft (Part 3), and closes with philosophy, *rasa*, and neuroaesthetics (Part 4)               |
| **Material History Scope** | Single combined comparative essay (Part 2)                             | Compresses Global, India, Indigenous India, Tamil Nadu, and Odisha research into one tightly structured narrative on material ecology and friction                                                                                 |
| **Critical Boundary**      | Choice-Density & Provenance Line                                       | Defends deterministic code art (Molnár, AARON, Hobbs, Quil) and embodied/self-trained ML (Sougwen Chung, Mario Klingemann); critiques unconsented scraped-corpus prompting and spectacle (Davis, Chiang, Steyerl, Saltz on Anadol) |
| **Technical Depth**        | Broad cultural essays (minimal tech jargon)                            | Explains graphics and ML shifts via studio agency and choice-space rather than GLSL boilerplate or neural-net math; readable across dev.to and humanities audiences                                                                |
| **Inline Visuals**         | Curated public-domain Wikimedia / museum HTTPS images                  | Pair Markdown comparison tables and text diagrams with verified public-domain museum/Wikimedia images (CC0/PD/CC-BY, verified via `lint_blog.bb --check-urls`)                                                                     |
| **Essay Length & Voice**   | Flagship long-form (~2,800–3,800 words), sharp critical-essayist voice | Leaves room for primary anecdotes, archaeometric proof, and peer-reviewed fMRI results without rushing                                                                                                                             |

### 1.1 Approved Pre-Draft Fixes

| # | Fix | Locked Decision |
|:--|:----|:----------------|
| 1 | Davis citation | Link only the Ben Davis author archive; name *Artnet News* in prose, unlinked (Artnet returns 403). |
| 2 | MoMA links | Cite MoMA by name/year; never link bare `moma.org` (403). |
| 3 | Carbon dioxide | Write "carbon dioxide" in prose; `CO₂` triggers a false `CO` acronym warning. |
| 4 | Acronyms | Hybrid: expand recurring acronyms; avoid one-off acronyms; no linter allowlist edits. |
| 5 | Artwork titles | Normal case with italics: *Mimicry*, *Memory*; never all-caps titles. |
| 6 | Series string | `series: "The Resistant Medium: Materiality, Code, and Consciousness"` in all 4 files. |
| 7 | Tag grounding | Keep tags; ensure each appears literally in body prose. |
| 8 | SEP links | Cite Danto and Tolstoy by book/year; link SEP only for Dewey, Collingwood, and Empathy. |
| 9 | Images | 2 per part (3 for Part 2), Commons API direct URLs, credit captions; no Warhol *Brillo Box* photo. |
| 10 | Fact precision | *Pixillation* is 1970; *Proxima Centauri* was in MoMA's 1968 show; *Emissaries* was acquired by MoMA. |

---

## 2. Repository, Linter & `dev.to` Compliance Invariants

All 4 drafts live in `archive/` and must pass `bb lint_blog.bb <file> --strict --check-urls` and the `blog-gate` render/fact checks before `--draft` upload via `publish_devto.bb`.

1. **Frontmatter Key Order (Exact):**
   `title`, `published`, `description`, `tags`, `series`, `cover_image`, `canonical_url`, `devto_id`
   - Use the identical series string in all 4 files: `series: "The Resistant Medium: Materiality, Code, and Consciousness"`.
   - Keep `published: false` until ready to go live; leave `cover_image:`, `canonical_url:`, `devto_id:` blank (no empty `""`).
2. **SEO & Tag Constraints (Pre-Verified via `bb`):**
   - `title`: `<= 65` characters.
   - `description`: `80–160` characters.
   - `tags`: max 4 lowercase alphanumeric tags (`a-z0-9`), with >=2 tags appearing in `title`/`description` and every tag substantiated in body prose.
   - `--strict` tag grounding: Part 1 body needs "generative art" and "philosophy"; Part 2 needs the noun "culture"; Part 3 needs "generative art"; Part 4 already aligns.
3. **Markdown & `dev.to` Render Safety:**
   - Start body sections at `##` (no `#` H1 in body).
   - **Zero `$...$` LaTeX:** Convert mixed-case chemical formulas to plain Unicode (`Fe₂O₃`, `MgSiO₃`, `CaCuSi₄O₁₀`). Write **carbon dioxide** in prose; do not use `CO₂`, because the linter parses the `CO` prefix as an unexpanded acronym.
   - **No Forbidden Links:** Strip all `file:///home/...`, relative `.md` links, bare unverified domain stubs (`` `ocula.com` ``, `` `plato.stanford.edu` ``), and personal GitHub URLs. Cite books/treatises cleanly by title/author/year, and hyperlink external claims only to verified full `https://` URLs (`doi.org`, `arxiv.org`, exact museum/publication URLs).
   - **Acronym Discipline (Hybrid):** Expand recurring acronyms on first prose use as `Full Name (ACRONYM)`; avoid one-off acronyms (`BP` -> "years ago"; `TX-2` -> "the Lincoln Laboratory computer"; `SC-4020` -> "the Stromberg-Carlson 4020") and two-letter place abbreviations (`NY` -> "New York"; `US` -> "United States"; `UK` -> "United Kingdom"). Never use all-caps artwork titles (*Mimicry*, *Memory*). Do not edit the linter allowlist for this series.
   - **Standard Ending:** Every post ends with `## References`, `---`, and `*Crafted with AI: Research, drafting, review, and refinement assisted by frontier AI models.*`.
4. **Cross-Linking Prior Posts (`archive/`):**
   - Any prose mention of *The Invisible Brush* posts must hyperlink directly to their published `dev.to` URLs:
     - Part 1: `https://dev.to/ganesh_rajendran_art/the-invisible-brush-generative-art-and-the-algorithms-that-paint-32ig`
     - Part 2: `https://dev.to/ganesh_rajendran_art/who-made-this-the-author-shift-and-the-philosophy-of-generative-art-o3e`
     - Part 3: `https://dev.to/ganesh_rajendran_art/breaking-the-2d-plane-opengl-shaders-and-the-3d-graphics-pipeline-in-clojure-quil-3663`
5. **Series TOC Blockquote Convention:**
   ```markdown
   > *This is **Part N** of a 4-part series on **The Resistant Medium: Materiality, Code, and Consciousness**:*
   > 1. **Part 1: Title** (this article)
   > 2. *Part 2: Title (coming next)*
   ```
   After each new part publishes live, backfill its URL into earlier parts' TOC blockquotes and re-run `bb publish_devto.bb <prior-file.md> --id <devto_id>`.

---

## 3. Series Overview & File Map

| Part  | Target File (`archive/`)                                              | SEO Title (`<=65` chars)                                          | Meta Description (`80–160` chars)                                                                                                                          | Tags (`<=4`, aligned)                           | Primary Research Anchors                                                                        |
|:------|:----------------------------------------------------------------------|:------------------------------------------------------------------|:-----------------------------------------------------------------------------------------------------------------------------------------------------------|:------------------------------------------------|:------------------------------------------------------------------------------------------------|
| **1** | `archive/blog-resistant-medium-ai-slop-choice-deficit.md`             | `Why AI Makes Slop: Micro-Choices, Friction, and Authorship` (58) | `From Facebook nature slop to Ted Chiang on micro-choices: why statistical prompting erodes photographic trust and strips art of human agency.` (141)      | `ai, generativeart, art, philosophy`            | `ai-art-slop-criticism.md`                                                                      |
| **2** | `archive/blog-resistant-medium-material-friction.md`                  | `100,000 Years of Material Friction: Ochre to Chola Bronze` (57)  | `Global and Indian art history from Blombos ochre and Mehrgarh copper to Odisha Pattachitra and Tamil Kolam: why physical friction builds meaning.` (145)  | `art, history, india, culture`                  | `evolution-of-art-forms-materials-mediums-{global,india,india-indigenous,tamil-nadu,odisha}.md` |
| **3** | `archive/blog-resistant-medium-silicon-canvases.md`                   | `From Oscilloscopes to Latent Space: When Code Was a Canvas` (58) | `Tracing 75 years of digital art and creative coding from Laposky and AARON to Sougwen Chung and Stable Diffusion, separating craft from AI slop.` (144)   | `generativeart, digitalart, creativecoding, ai` | `evolution-of-digital-technology-medium-fine-art.md` + `ai-art-slop-criticism.md`               |
| **4** | `archive/blog-resistant-medium-consciousness-rasa-neuroaesthetics.md` | `Why Your Brain Knows It Is Art: Consciousness and Rasa` (54)     | `How aesthetic philosophy, Abhinavagupta rasa theory, Walter Benjamin, and neuroscience show art demands lived consciousness and viewer connection.` (146) | `art, neuroscience, philosophy, aesthetics`     | `art-consciousness-context-personal-connection.md`                                              |

---

## 4. Detailed Part-by-Part Blueprints

### Part 1 — Why AI Makes Slop: Micro-Choices, Friction, and Authorship

* **File:** `archive/blog-resistant-medium-ai-slop-choice-deficit.md`
* **Target Word Count:** ~3,000–3,400 words (~14–16 min read)
* **Opening Hook:** Begin inside Ben Davis's November 2024 *Artnet News* essay *"A New Genre of Bad A.I. Art Takes the Stage: Nature Slop"* — from "Shrimp Jesus" and fake child-prodigy bait to the swirling orange-and-blue planet post on *Astronomy Lovers* where jaded commenters yelled *"Screams A.I."* at a genuine infrared photograph of Venus taken by Japan's **Akatsuki** space probe.
* **Core Thesis:** Generative AI "slop" is not merely bad aesthetics; it is a double collapse — an **epistemic collapse** driven by engagement-farmed synthetic realism, and an **authorship collapse** driven by replacing thousands of intentional human micro-choices with statistical averaging.

#### Section-by-Section Outline
1. **The Akatsuki Venus Trap (Epistemic Paranoia & Dead Feeds)**
   - Trace Davis's taxonomy: "Shrimp Jesus," child-prodigy engagement scams (*Amazing Statues*, Dec 2023), "nature slop" (heart-shaped blue lightning, giant orange supermoon behind Devils Tower selling T-shirts), and "property slop" (*Log Cabin Vibes*).
   - Explain the platform economy reported by Max Read (*New York* Magazine, Kenya/Vietnam prompt workshops monetizing Facebook's *Performance Bonus* program) and Mark Zuckerberg's explicit embrace of AI-generated feed content (via Jason Koebler / 404 Media).
   - Explain why "sloppers" keep weird rendering glitches (to trigger skeptical replies and boost algorithmic reach) and why ordinary feeds drift into *"beyond-real-or-fake"* scrolling — leaving viewers unable to be moved even by genuine space-probe science.
   - Pair with Claire Bishop (*Disordered Attention*, 2024) and Nesrine Malik (*The Guardian*, April 2025).
2. **Ten Thousand Choices vs. One Hundred Words (Ted Chiang's Friction Argument)**
   - Introduce Ted Chiang's *"Why A.I. Isn't Going to Make Art"* (*The New Yorker*, Aug 31, 2024) via Roald Dahl's 1953 *The Great Automatic Grammatizator*.
   - Contrast writing a 10,000-word story or painting a canvas (thousands of continuous micro-choices) against a 100-word text prompt (leaving almost all downstream decisions to statistical interpolation).
   - Dismantle the "photography analogy" (photographers built fine-grained control over framing, exposure, darkroom/lens optics) and the "forklift in the weight room" fallacy (automating cognitive/craft struggle destroys the muscle art builds).
   - Cite Google's Gemini fan-mail commercial backlash (writing a child's letter to Olympic hurdler Sydney McLaughlin-Levrone) to show why stripping effort strips human intent.
3. **Statistical Rendering vs. Likeness (Steyerl, Chayka, Saltz, Pasquinelli)**
   - Unpack Hito Steyerl's *"Mean Images"* (*New Left Review* 140/141, 2023): three meanings of "mean" (statistical average, prescriptive baseline, social exclusion — *"replacing likeness with likeliness"*).
   - Connect Kyle Chayka (*Filterworld*, 2024; *"A.I. Is Homogenizing Our Thoughts"*, *New Yorker*, June 2025) on algorithmic taste flattening and cognitive homogenization.
   - Contrast Refik Anadol's *Unsupervised* at MoMA through Jerry Saltz's critique (*"MoMA's Glorified Lava Lamp"*, *Vulture*, Feb 2023 — *"like-generating mediocrity"* that *"struggles to transcend its source material"*) and Brian Droitcour on museum *"data slurry."*
   - Ground labor and dataset politics via Matteo Pasquinelli (*The Eye of the Master*, 2023 — expropriation of collective *General Intellect*), Kate Crawford & Trevor Paglen (*Excavating AI*, 2019 — ImageNet taxonomy bias), Molly Crabapple (CAIR open letter / *LA Times* — unconsented style knockoffs), and Joanna Zylinska (*AI Art*, 2020).
4. **The Nuance Boundary: Why Code Art Is Not Prompt Slop**
   - Acknowledge counter-arguments fairly (Jonathan Jones in *The Guardian* on Midjourney/DALL-E 2 feeling *"incoherent, creepy and gorgeous"*; Dean Kissick in *Harper's* Dec 2024 attacking institutional didacticism rather than AI).
   - Preview the series thesis & link to Part 2 of [*The Invisible Brush*](https://dev.to/ganesh_rajendran_art/who-made-this-the-author-shift-and-the-philosophy-of-generative-art-o3e): designing explicit rules in code (Vera Molnár, Harold Cohen's `AARON`, Tyler Hobbs) preserves intentional micro-choices and transparent provenance, whereas zero-friction prompting over scraped human archives erases them.
   - **ASCII Conceptual Diagram:** Contrast 3 Authorship Topologies (`Direct Craft` vs. `Explicit Algorithmic System` vs. `Statistical Prompt Interpolation`).
   - Bridge to Part 2: To see what happens when friction vanishes, inspect 100,000 years of what human hands actually pushed against.

* **Acronyms to Expand on First Prose Use:** `CAIR` (Center for Artistic Inquiry and Reporting), `CGI` (Computer-Generated Imagery), `JAXA` (Japan Aerospace Exploration Agency). (`AI`, `ML`, `AARON`, `MoMA` [mixed case], `MIT` are safe/allowlisted.) If `NASA` appears, expand it once.
* **Image Slots (2, approved):**
  1. **Akatsuki Venus infrared image** (JAXA Akatsuki Venus Climate Orbiter — use the official IR frame if available, otherwise the CC BY 4.0 `Venus night side IR (Akatsuki)` Commons file with credit).
  2. **Giuseppe Arcimboldo** *Vertumnus* or *Summer* (public domain — visual foil for Davis's "Arcimboldo-style Shrimp Jesus" reference without displaying AI slop itself).
* **Verified Citation URLs:**
  - Davis: `https://www.benadavis.com/archives/2024/12/29/a-new-genre-of-bad-art-takes-the-stage-nature-slop/` (author archive; name *Artnet News* unlinked because Artnet returns 403).
  - Chiang: `https://www.newyorker.com/culture/the-weekend-essay/why-ai-isnt-going-to-make-art`
  - Steyerl: `https://newleftreview.org/issues/ii140/articles/hito-steyerl-mean-images`
  - Saltz: `https://www.vulture.com/article/jerry-saltz-moma-refik-anadol-unsupervised.html`
  - Chayka: `https://www.newyorker.com/culture/infinite-scroll/ai-is-homogenizing-our-thoughts`
  - Crawford & Paglen: `https://excavating.ai`
  - Crabapple & CAIR: `https://artisticinquiry.org/ai-open-letter`
  - Read: `https://nymag.com/intelligencer/article/ai-generated-content-internet-online-slop-spam.html` (NY Mag title: *"Drowning in Slop"*; the Substack post was *"We're in our slop era"*).
  - Malik: `https://www.theguardian.com/commentisfree/2025/apr/21/ai-slop-artificial-intelligence-social-media`
  - Akatsuki image: `https://upload.wikimedia.org/wikipedia/commons/5/5d/Venus_night_side_IR_%28Akatsuki%29.jpg` (JAXA Akatsuki IR2 data; rendering by Meli thev, Creative Commons Attribution 4.0).
  - Vertumnus image: `https://upload.wikimedia.org/wikipedia/commons/7/74/Giuseppe_Arcimboldo_-_Rudolf_II_of_Habsburg_as_Vertumnus_-_Google_Art_Project.jpg` (public domain).
  - **Published (2026-12-08):** `archive/blog-resistant-medium-ai-slop-choice-deficit.md` is live at `https://dev.to/ganesh_rajendran_art/why-ai-makes-slop-micro-choices-friction-and-authorship-5hd9` (`devto_id: 5212531`; cover image uploaded). Passes `--strict --check-urls`: 0 fails, 0 warnings, 3,389 prose words. Needs Part 4 TOC backfill when Part 4 goes live.

---

### Part 2 — 100,000 Years of Material Friction: Ochre to Chola Bronze

* **File:** `archive/blog-resistant-medium-material-friction.md`
* **Target Word Count:** ~3,400–3,800 words (~16–18 min read)
* **Opening Hook:** Open inside **Blombos Cave**, South Africa, ~100,000 years ago: two *Haliotis midae* abalone shells holding liquefied iron-oxide ochre mixed with bone, charcoal, grindstones, and hammerstones (Henshilwood et al., *Science* 2011) — followed 27,000 years later by cross-hatched red ochre lines deliberately drawn on a silcrete flake (*Nature* 2018). Art began with chemistry, geology, and effortful physical planning long before galleries existed.
* **Core Thesis:** Across 100,000 years of global, South Asian, and Indian indigenous traditions, artists did not merely "express ideas onto neutral matter" — the stubbornness, toxicity, firing temperature, and ecological seasonality of the medium actively co-authored the work.

#### Section-by-Section Outline
1. **Chemistry Before Canvases: Prehistoric Toolkits & Ancient Silicates**
   - Trace early global material breakthroughs: Blombos Cave (100,000-year-old ochre toolkit and 73,000-year-old silcrete crayon), Leang Karampuang, Sulawesi narrative pig-and-therianthrope painting (at least 51,200 years old, Oktaviana et al. *Nature* 2024), Chauvet-Pont d'Arc (charcoal vs. manganese oxides, Quiles et al. *PNAS* 2016), Dolní Věstonice thermal-shock loess figurines (Vandiver et al. *Science* 1989), Xianrendong 20,000-year-old pre-agricultural pottery (Wu et al. *Science* 2012), Kuahuqiao *urushiol* lacquer (8,000–7,000 years old), Huaca Prieta 6,200-year-old indigo cotton (Splitstoser et al. *Science Advances* 2016).
   - Compare deliberate high-heat ancient chemistry: **Egyptian blue** (CaCuSi₄O₁₀), **Han purple/blue** (BaCuSi₂O₆, Berke 2007), **Maya blue** (indigo locked inside palygorskite clay nano-channels, José-Yacamán et al. *Science* 1996), Vitruvius's *buon fresco* carbonatation, and Pliny's pigment economics (*colores floridi* vs. *colores austeri*).
2. **India's Metallurgical & Pyrotechnic Firsts (Mehrgarh to Chola & Bidri)**
   - **Mehrgarh (~7,000–6,000 years ago):** Mineralized Old World cotton inside a copper bead (Moulherat et al. *J. Archaeol. Sci.* 2002) and the world's earliest known lost-wax cast object — a wheel-shaped copper amulet melted at ~1,085 °C (Thoury et al. *Nature Comm.* 2016).
   - **Harappan phase-transformation & Mohenjo-daro:** Firing soft talc steatite above 900 °C into hard white enstatite (MgSiO₃); the ~2500 BCE *Dancing Girl* lost-wax bronze.
   - **Tamil Nadu's Sangam industrial science (TNSDA / NIAS):** Kilvalai ochre boulders (~3,000 years ago), Keezhadi (~580 BCE) Black-and-Red Ware inverted firing and Tamil-Brahmi potsherds, **Adichanallur** wrought-and-quenched high-tin beta-bronze (~20–23% tin, Sharada Srinivasan), and **Kodumanal** crucible steel precursors to Wootz steel.
   - **Treatise-bound durability:** Ajanta's dung-husk-hair mud plaster + *Chitrasutra*'s *vajralepa* glue; Brihadisvara's Chola lime-medium murals (verified by S. Paramasivan 1936–1937); *Mānasollāsa* (1129 CE) *madhuchishta vidhana* lost-wax casting in **Chola / Swamimalai** bronzes; **Bidriware**'s 16:1 zinc-copper alloy permanently blackened with Bidar fort potassium nitrate soil; **Odisha's** Konark Sun Temple pairing khondalite walls, fine chlorite carvings, and laterite cores (*Shilpa Prakasha*).
3. **Global Mobility of Binders & Pigments (Bamiyan to *Bero-ai* & Paint Tubes)**
   - Correct Eurocentric origin myths: Bamiyan Buddhist murals used walnut and poppyseed drying oils in the mid-7th century CE (~800 years before Jan van Eyck, Cotte et al. *J. Anal. At. Spectrom.* 2008), and Theophilus codified linseed oil c. 1100–1120 CE.
   - Trace global material alchemy: 9th-century Abbasid metallic-nanoparticle lusterware; 1704 Berlin **Prussian blue** (accidental ferric ferrocyanide synthesis) sailing to Japan as *bero-ai* for Hokusai's waves; Mughal *wasli* board agate-burnished for micro-brushwork alongside Basohli *Sternocera* jewel-beetle wing inlays and Monghyr *piuri* (Indian yellow); John Goffe Rand's 1841 collapsible metal paint tube (U.S. Patent 2,252) enabling *plein air* Impressionism; Yves Klein's 1960 PVA-suspended International Klein Blue (*Rhodopas M60A*).
4. **Living Ecologies of Indigenous India (Mud Wall, River Silt, Bast & Rice Paste)**
   - Showcase how regional Indian traditions bind art directly to soil, forest resins, rivers, and calendar rituals:
     - **Jharkhand & Central India:** Hazaribagh **Sohrai-Khovar** *kanghi* comb-sgraffito in local *dudhi matti* kaolin and *kali matti* manganese soils; **Warli** *chowk* rice paste on cow-dung walls; **Bastar/Adilabad/Sadeibereni Dhokra** *dhuna* (sal resin) + beeswax coils extruded through a *phichki* press over termite-hill clay cores.
     - **Odisha:** **Lanjia Saura** *Idital* rice paste over red ochre mud walls (GI 2024); **Dongria Kondh** *Kapdaganda* Niyamgiri shawls (GI 2024); **Gadaba** wild *Calotropis* (*Kerang*) bast weave; **Raghurajpur Pattachitra** cotton laminated with chalk + wood-apple (*kaitha*) gum and painted in ground conch shell (*sankha*), cinnabar (*hingula*), and orpiment (*haritala*); **Talapatra** palm-leaf etching with iron *lekhan* and charcoal-oil rub; **Cuttack Tarakasi** silver filigree and **Kendrapara Kaincha** vetiver grass.
     - **Tamil Nadu:** **Alu Kurumba** *Vengai* tree-bark resin (*Pterocarpus marsupium*); **Toda** *Pukhoor* counted-thread embroidery; **Pattamadai** *korai* reed mats retted in Tamiraparani river currents; **Nachiarkoil** lamps cast in Cauvery *vandal* silt; **Tanjore** jackfruit *palagai* + chalk gesso + 22k gold foil; daily threshold **Kolam** rice-flour geometry; and **K. C. S. Paniker / Cholamandal** adapting scripts and *repoussé* copper into modernism alongside **Ramkinkar Baij**'s concrete-laterite *Santhal Family*, **Meera Mukherjee**'s Bastar-inspired bronzes, and **Subodh Gupta / Nalini Malani**.
   - **Comparative Table:** Material Resistance vs. Ecological Anchor across 6 flagship global & Indian mediums.
   - Note the 1966–1980s wall-to-paper shifts (Mithila drought AIHB intervention, Jivya Soma Mashe's Warli paper works, Jangarh Singh Shyam & Bhuri Bai at Bharat Bhavan, Tara Books handmade silkscreens) — proving mediums *can* migrate onto new substrates while preserving high-friction human choice!
   - Bridge to Part 3: What happened when the substrate ceased to be clay, bronze, or paper — and became electrons, CRT phosphors, code, and neural weights?

* **Acronyms & Linter Traps:** Expand `ASI`, `TNSDA`, `NIAS`, `GI`, `BRW`, `NBPW`, `PVA`, `AIHB`, `PVTG`, `SCSTRTI`, `UNESCO`, `IKB`, `PNAS` (Proceedings of the National Academy of Sciences), and `CE`/`BCE` on first use. Write "years ago" instead of `BP`. `AMS` is allowlisted (as American Mathematical Society), so "accelerator mass spectrometry (AMS)" passes without a warning. Use the noun "culture" at least once for tag grounding.
* **Image Slots (3, approved):**
  1. **Blombos Cave engraved ochre** (73,000-year-old silcrete/ochre cross-hatching or 100,000-year-old ochre toolkit).
  2. **Dancing Girl of Mohenjo-daro** (`File:Dancing_girl_of_Mohenjo-daro.jpg`, CC0 — direct `upload.wikimedia.org` URL and credit: Gary Todd).
  3. **Chola Nataraja bronze** (11th–12th c. Tamil Nadu, Government Museum Chennai or National Museum New Delhi — Wikimedia public domain). Use an Odisha Pattachitra or Konark carving only as the alternate if the bronze URL fails.
* **Primary Verified URLs:**
  - All DOIs in `global.md` & `india.md` (`https://doi.org/10.1126/science.1211535`, `10.1038/s41586-018-0514-3`, `10.1038/s41586-024-07541-7`, `10.1073/pnas.1523158113`, `10.1126/science.246.4933.1002`, `10.1126/science.1218643`, `10.1126/sciadv.1501623`, `10.1039/b606268g`, `10.1126/science.273.5272.223`, `10.1039/b801358f`, `10.1006/jasc.2001.0779`, `10.1038/ncomms13356`). Verify exact `whc.unesco.org` / `metmuseum.org` / `tnarch.gov.in` / `vam.ac.uk` sub-URLs for any hyperlinked museum records before drafting.
  - **Published (2026-12-08):** `archive/blog-resistant-medium-material-friction.md` is live at `https://dev.to/ganesh_rajendran_art/100000-years-of-material-friction-ochre-to-chola-bronze-5b5m` (`devto_id: 5212812`; cover image uploaded). Final tags: `art, history, india, heritage` (`--strict` flags 1 warning because `heritage` does not appear in prose — queue fix alongside Part 4 TOC backfill). The published version added GI Journal references 16f–16g and split the treatise bundle into 16a–16e.
  - **Verified image URLs:**
    - Blombos 73,000-year-old drawing: `https://upload.wikimedia.org/wikipedia/commons/1/1b/Claimed_Oldest_Known_Drawing_by_Human_Hands_Discovered_in_South_African_Cave.jpg` (public domain; Henshilwood et al.).
    - *Dancing Girl*: `https://upload.wikimedia.org/wikipedia/commons/thumb/0/0b/Dancing_girl_of_Mohenjo-daro.jpg/960px-Dancing_girl_of_Mohenjo-daro.jpg` (Gary Todd, public-domain dedication).
    - Chola Nataraja: `https://upload.wikimedia.org/wikipedia/commons/thumb/f/f7/11th_century_Nataraja%2C_Chola_period_bronze%2C_Government_Museum%2C_Chennai.jpg/960px-11th_century_Nataraja%2C_Chola_period_bronze%2C_Government_Museum%2C_Chennai.jpg` (Richard Mortel, Creative Commons Attribution 2.0).
  - **Link policy:** Science, PNAS, and Royal Society of Chemistry DOI hosts return 403 to the linter, so those papers are cited by author/journal/year without hyperlinks. PubMed records and Nature DOI links verified reachable.

---

### Part 3 — From Oscilloscopes to Latent Space: When Code Was a Canvas

* **File:** `archive/blog-resistant-medium-silicon-canvases.md`
* **Target Word Count:** ~3,000–3,500 words (~14–16 min read)
* **Opening Hook:** Begin in **1950** with **Ben Laposky** sitting beside an analog cathode-ray oscilloscope and sine-wave oscillators in Cherokee, Iowa, holding color filters in front of a camera to catch glowing mathematical waveforms on film (*Oscillons*) — followed 13 years later by **Ivan Sutherland** pressing a light pen onto a CRT screen in *Sketchpad* (MIT Lincoln Lab TR #296, 1963). Digital art did not begin as one-click magic; it began as electrical and mathematical resistance.
* **Core Thesis:** Across 75 years of computing as a fine-art medium, breakthroughs expanded what artists could build *without* severing human authorship — until prompt-driven latent diffusion inverted the interface, collapsing thousands of creative micro-choices into a statistical wish.

#### Section-by-Section Outline
1. **Mainframes, Plotters & Early Symbolic Rules (1950–1973)**
   - Trace the hardware-bound pioneers: Laposky's *Oscillons*, Sutherland's *Sketchpad* (1963), and the 1965 algorithmic plotter trio — **Georg Nees** (Zuse Z22), **Frieder Nake** (Zuse Z64), and **A. Michael Noll** (IBM 7094 and Stromberg-Carlson 4020 plotter at Howard Wise Gallery, New York).
   - **Ken Knowlton**'s BEFLIX (Bell Flicks) and **Lillian Schwartz**'s *Pixillation* (1970); Schwartz's sculpture *Proxima Centauri* appeared in MoMA's 1968 *The Machine as Seen at the End of the Mechanical Age*, and her films later entered MoMA's collection. **Vera Molnár** coding Fortran geometric series in Paris (1968) and Jasia Reichardt's *Cybernetic Serendipity* (ICA London, 1968).
   - **Harold Cohen**'s `AARON` (1971–1973+ SFMoMA; 2024 Whitney retrospective): encoding explicit compositional and drawing rules into robotic turtle plotters — Cohen spent decades refining *his own* aesthetic ruleset, never scraping another painter's corpus.
   - Cross-link directly to [*The Invisible Brush* Part 1](https://dev.to/ganesh_rajendran_art/the-invisible-brush-generative-art-and-the-algorithms-that-paint-32ig) and [*Part 2*](https://dev.to/ganesh_rajendran_art/who-made-this-the-author-shift-and-the-philosophy-of-generative-art-o3e).
2. **The Pixel Studio & Virtual Space (1973–1995)**
   - Explain the studio shift in plain, vivid terms (honoring Q6's minimal-jargon cultural framing): Richard Shoup's **SuperPaint** (Xerox PARC, 1973) introducing the digital framebuffer; **Quantel Paintbox** (1981) adopted by David Hockney and Richard Hamilton; **MacPaint** (1984) and Andy Warhol on the **Amiga 1000** *ProPaint* (1985); **Photoshop 1.0 / 3.0** (1990 / 1994) turning non-destructive layers into a painter's glass plate.
   - Trace how 3D space gained depth, shadow, and surface feel: Edwin Catmull's depth-sorting and surface textures (1974), Turner Whitted's recursive reflections and shadows (ray tracing, 1980), Robert L. Cook's modular surface descriptions (*Shade Trees*, 1984), and OpenGL (1992) making interactive spatial geometry portable. (Cross-link [*The Invisible Brush* Part 3](https://dev.to/ganesh_rajendran_art/breaking-the-2d-plane-opengl-shaders-and-the-3d-graphics-pipeline-in-clojure-quil-3663) for readers wanting the Clojure/GPU deep dive.)
3. **The Medium Bites Back: Net Art, Hacked ROMs & Open Toolkits (1995–2018)**
   - Show artists treating browsers, protocols, hardware, and ecosystems as resistant raw material: **Jodi.org** and **Olia Lialina** (*My Boyfriend Came Back From the War*, 1996, Rhizome); **Andreas Gursky**'s monumental composite *Rhein II* (1999); **Cory Arcangel** rewriting a 1985 Nintendo cartridge to strip everything except scrolling clouds (*Super Mario Clouds*, 2002).
   - **Processing** (Casey Reas & Ben Fry, 2001), **openFrameworks** (2005), **p5.js** (Lauren Lee McCarthy, 2013), **Shadertoy** (Inigo Quilez & Pol Jeremias, 2013), **Daniel Rozin**'s motorized *Wooden Mirror* (1999), **Ian Cheng**'s unscripted Unity simulations (*Emissaries*, acquired by MoMA), **Jakob Kudsk Steensen**'s AR/photogrammetry habitats (*The Deep Listener*, 2019), and **teamLab Borderless** (2018).
   - **On-chain deterministic scripts:** Kevin McCoy & Anil Dash's *Quantum* (Namecoin, 2014), Ethereum's non-fungible token standard EIP-721 (2018), and **Art Blocks** / **Tyler Hobbs**'s *Fidenza* (2021) where immutable code remains the medium.
4. **The Neural Fork in the Road: Self-Trained Co-Drawing vs. Latent-Space Prompting (2014–Present)**
   - **High-Friction / Provenance-Intact Neural Art:**
     - **Sougwen Chung** (*D.O.U.G.* / *Mimicry* / *Memory*, V&A): trains a recurrent neural network strictly on her *own* drawing archive and paints live alongside a robotic arm — physical gesture, resistance, and self-authored provenance stay intact.
     - **Mario Klingemann** (*Memories of Passersby I*, 2018): custom-built generative adversarial network inside a walnut/chestnut console — curated training curation, hardware craft, zero prompt-box lottery.
   - **Low-Friction / Statistical Interpolation & Spectacle:**
     - Trace the architectural pivot calmly without math jargon: Generative Adversarial Networks (Goodfellow et al. 2014) → DeepDream & Neural Style Transfer (2015) → Denoising Diffusion (Ho et al. 2020) → Contrastive text-image alignment (CLIP, Radford et al. 2021) → Latent Diffusion / Stable Diffusion (Rombach et al. 2022).
     - Examine tools trying to restore spatial control — Low-Rank Adaptation (`LoRA`, Hu et al. 2021) and `ControlNet` (Zhang et al. 2023) — vs. default consumer text-prompting and Refik Anadol's MoMA *Unsupervised* (2022–2023), linking back to Jerry Saltz and Ted Chiang from Part 1.
   - **Comparison Table:** *Where Did the Artist's Choices Go?* (Plotter/Code vs. Photoshop/3D vs. Chung's Self-Trained RNN vs. Text-to-Image Prompt).
   - Bridge to Part 4: If provenance, micro-choices, and friction explain the *making* side, what happens on the *receiving* side inside human consciousness and the brain?

* **Acronyms & Linter Traps:** Expand `CRT`, `CAD`, `BEFLIX` as "Bell Flicks (BEFLIX)", `SFMoMA` (mixed case is safe), `ICA`, `PARC`, `SGI`, `NES`, `AR`, `LED`, `EIP` (write "Ethereum Improvement Proposals (EIPs)" before "EIP-721"), `NFT`, `GAN`, `CNN`, `RNN`, `DDPM`, `CLIP`, `NST`, `LoRA`, `LDM`, `NYU`, `ITP`, and `IBM` on first use. Avoid `TX-2` (write "the Lincoln Laboratory computer") and `SC-4020` (write "the Stromberg-Carlson 4020"); never use all-caps artwork titles.
* **Image Slots (2, approved):**
  1. **Ben Laposky *Oscillon* or early analog oscilloscope waveform** (public domain / Wikimedia Commons).
  2. **Ivan Sutherland *Sketchpad* CRT photo** (MIT / Computer History Museum / Wikimedia Commons; caption must say "Lincoln Laboratory computer", not `TX-2`) or an early plotter/Molnár artifact as the alternate.
* **Primary Verified URLs Ready:**
  - `https://eips.ethereum.org/EIPS/eip-721`
  - `https://arxiv.org/abs/1406.2661` (GANs)
  - `https://arxiv.org/abs/1508.06576` (NST)
  - `https://arxiv.org/abs/2006.11239` (DDPM)
  - `https://arxiv.org/abs/2103.00020` (CLIP)
  - `https://arxiv.org/abs/2106.09685` (LoRA)
  - `https://arxiv.org/abs/2112.10752` (Latent Diffusion)
  - `https://arxiv.org/abs/2302.05543` (ControlNet)
  - Plus verify exact `mit.edu` / `computerhistory.org` / `whitney.org` / `vam.ac.uk` URLs for Sutherland, SuperPaint, Arcangel, Cohen, Chung. Do not link bare `moma.org` (403); cite MoMA by name/year.
  - **Published (2026-12-08):** `archive/blog-resistant-medium-silicon-canvases.md` is live at `https://dev.to/ganesh_rajendran_art/from-oscilloscopes-to-latent-space-when-code-was-a-canvas-49ho` (`devto_id: 5213114`; cover image uploaded). Passes `--strict --check-urls`: 0 fails, 0 warnings, 3,194 prose words, 23 URLs, 2 images. Needs Part 4 TOC backfill when Part 4 goes live.
  - **Verified image URLs:**
    - Analog oscilloscope Lissajous figure: `https://upload.wikimedia.org/wikipedia/commons/4/46/Lissajous-Figur_1_zu_3_%28Oszilloskop%29.jpg` (Oliver Kurmis, Creative Commons Attribution-ShareAlike 3.0).
    - Sutherland light pen: `https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/SketchpadDissertation-Fig4-1.tif/lossy-page1-960px-SketchpadDissertation-Fig4-1.tif.jpg` (Ivan Sutherland; scan by Kerry Rodden, Creative Commons Attribution-ShareAlike 3.0).
  - **Verified citation URLs:** Whitney AARON exhibition and *Super Mario Clouds* record; V&A *Memory* blog and *Oscillon 40* record; Computer History Museum SuperPaint lecture; Cambridge *Sketchpad* PDF; all arXiv papers; EIP-721.
  - **Link policy:** Rhizome returns 403 to the linter, so Lialina and Rhizome are cited by name/year without hyperlinks.

---

### Part 4 — Why Your Brain Knows It Is Art: Consciousness, *Rasa*, and Neuroaesthetics

* **File:** `archive/blog-resistant-medium-consciousness-rasa-neuroaesthetics.md`
* **Target Word Count:** ~3,200–3,600 words (~15–17 min read)
* **Opening Hook:** Open with **Ulrich Kirk et al.'s (2009) *NeuroImage* fMRI experiment**: participants lie inside a brain scanner looking at identical abstract images. The only variable changed by researchers is a semantic label above the frame — *"from a gallery"* versus *"computer-generated."* Aesthetic ratings and medial orbitofrontal cortex activity shift measurably based solely on believed human origin and context.
* **Core Thesis:** Art is never pixels or pigments sitting passively in a frame; it is an active circuit linking **individual consciousness**, **collective cultural consciousness**, **historical/material context**, and **embodied personal connection** — a four-pillar architecture confirmed independently by Sanskrit *rasa* theory, twentieth-century aesthetics, and modern fMRI neuroaesthetics.

#### Section-by-Section Outline
1. **Pillar 1 — Individual Consciousness: Doing, Undergoing, and *Aboutness***
   - **John Dewey** (*Art as Experience*, 1934): the real artwork is not a static museum object, but *"what the product does with and in experience"* through active *doing and undergoing* against a resistant medium.
   - **R. G. Collingwood** (*The Principles of Art*, 1938): art clarifies half-formed, overwhelming emotion into conscious recognition through expressive work.
   - **Arthur Danto** (*"The Artworld"*, 1964; *The Transfiguration of the Commonplace*, 1981): Andy Warhol's *Brillo Boxes* prove perceptually indistinguishable surfaces diverge categorically because art requires **aboutness**, authorial intent, and art-historical meaning — directly explaining why an identical-looking AI prompt output fails Danto's test alongside Ted Chiang's micro-choices.
2. **Pillar 2 — Collective Consciousness: From *Rasa* to Archetypes**
   - **Abhinavagupta** (*Abhinavabhāratī* & *Locana*, c. 10th c. CE): unpack three luminous Sanskrit concepts:
     - ***Sādhāraṇīkaraṇa*** (universalization): stripping private ego attachment (*"my personal grief"*) so emotion resonates universally.
     - ***Sāhridaya*** (*"one of one heart"*): the culturally attuned, receptive viewer meeting the artist halfway.
     - ***Caitanya*** (unconditioned shared aesthetic awareness).
   - Pair with **Ananda K. Coomaraswamy** (*The Transformation of Nature in Art*, 1934) on disciplined contemplative tradition over private ego; **Émile Durkheim** (*The Elementary Forms of the Religious Life*, 1912) on *représentations collectives*; and **Carl Jung** (1922) on visionary art speaking *"from the mind and heart of the artist to the mind and heart of mankind."*
3. **Pillar 3 — Context: Aura, Ritual, and the *Period Eye***
   - **Walter Benjamin** (*The Work of Art in the Age of Mechanical Reproduction*, 1935): *aura* (unique presence in time and space, physical history, *cult value*) vs. mass reproduction (*exhibition value*). Connect directly back to Part 2's living Indian contexts (*Sohrai-Khovar*, *Saura Idital*, *Warli Chowk*, Tamil *Kolam* — artworks anchored in seasonal mud walls, kinship, and dawn thresholds, stripped of meaning when flattened into infinite digital feeds).
   - **Michael Baxandall** (*Painting and Experience in Fifteenth-Century Italy*, 1972): **The Period Eye** — viewers decode images using cognitive skills built inside real social life (barrel-gauging geometry, liturgical gestures, pigment contracts). Contrast a fifteenth-century Florentine merchant's Period Eye with today's flattened algorithmic feed.
4. **Pillar 4 — Personal Connection: *Einfühlung*, the Beholder's Share, and the Brain on Art**
   - Trace the philosophy of viewer co-creation: **Robert Vischer** (1873) & **Theodor Lipps** on *Einfühlung* ("feeling into" forms); **Leo Tolstoy** (*What Is Art?*, 1897) on deliberate emotional *"infection"* uniting maker and audience; **Ernst Gombrich** (*Art and Illusion*, 1960) on **The Beholder's Share** (paintings remain inert codes until the viewer's own memory and schemas complete them).
   - Anchor every philosophical claim with the **four empirical neuroaesthetics pillars**:
     - **Freedberg & Gallese (2007, *Trends in Cognitive Sciences*):** Viewing artworks activates **embodied simulation** of physical gestures and the maker's visible traces (brushstrokes, chisel marks, carved palm-leaf grooves) in mirror-motor systems.
     - **Kirk et al. (2009, *NeuroImage*):** Semantic origin labels (*gallery* vs. *computer-generated*) significantly alter medial orbitofrontal and prefrontal valuation.
     - **Vessel, Starr & Rubin (2012, 2013, *Frontiers*):** Sensory/reward circuits scale linearly with pleasantness, whereas **the Default Mode Network (`DMN`) shows a sudden step-like jump exclusively for deeply moving art** — proving profound art touches self-referential autobiographical consciousness rather than surface eye-candy.
     - **Chatterjee & Vartanian (2014, *Trends in Cognitive Sciences*):** The **aesthetic triad** integrating **sensory-motor**, **emotion-valuation**, and **meaning-knowledge** networks — proving pixels alone cannot manufacture deep aesthetic resonance when meaning and provenance are empty.
   - **Four-Pillar Synthesis Table + ASCII Circuit Diagram:** `Maker (Consciousness + Micro-Choices + Resistant Medium)` ↔ `Shared Context (Period Eye + Cultural Symbols)` ↔ `Viewer (Embodied Simulation + Beholder's Share + DMN Resonance)`.
   - **Series Epilogue:** Return to Ben Davis's Akatsuki Venus warning from Part 1. The antidote to an era drowning in frictionless synthetic images is not abandoning technology (as Part 3 showed, algorithms and silicon can remain deeply human mediums); it is defending friction, provenance, and the irreplaceable human bridge between one conscious mind and another.

* **Acronyms to Expand on First Prose Use:** `fMRI` (functional Magnetic Resonance Imaging), `DMN` (default mode network), `IGNCA` (Indira Gandhi National Centre for the Arts). Cite Danto and Tolstoy by book/year; link SEP only for Dewey, Collingwood, and Empathy. Do not use the bare acronym `SEP` in prose; write "Stanford Encyclopedia of Philosophy" instead.
* **Image Slots (2 images + optional diagram):**
  1. **Fifteenth-century Renaissance panel** (e.g., Piero della Francesca or Fra Angelico) illustrating Baxandall's *Period Eye* (Wikimedia Commons public domain). Do not use a Warhol *Brillo Box* photo; the artwork remains copyrighted.
  2. **Ajanta Cave 1 Bodhisattva Padmapani** (public domain Wikimedia Commons — connecting Indian classical *rasa* and *mud-plaster* murals visually across Parts 2 & 4).
  3. Optional: clean ASCII + Markdown aesthetic-triad table (no image URL).
* **Primary Verified URLs Ready:**
  - `https://doi.org/10.1016/j.tics.2007.02.003` (Freedberg & Gallese 2007)
  - `https://doi.org/10.1016/j.neuroimage.2008.10.009` (Kirk et al. 2009)
  - `https://doi.org/10.3389/fnhum.2012.00066` (Vessel, Starr & Rubin 2012)
  - `https://doi.org/10.3389/fnins.2013.00258` (Vessel, Starr & Rubin 2013)
  - `https://doi.org/10.1016/j.tics.2014.03.003` (Chatterjee & Vartanian 2014)
  - SEP URLs verified: `https://plato.stanford.edu/entries/dewey-aesthetics/`, `https://plato.stanford.edu/entries/collingwood-aesthetics/`, `https://plato.stanford.edu/entries/empathy/`. Cite Danto (*"The Artworld"*, 1964; *The Transfiguration of the Commonplace*, 1981) and Tolstoy (*What Is Art?*, 1897) by book/year; no SEP links.
  - **Draft status (2026-12-08):** `archive/blog-resistant-medium-consciousness-rasa-neuroaesthetics.md` staged on `dev.to` as draft `id: 5213328` (`https://dev.to/ganesh_rajendran_art/why-your-brain-knows-it-is-art-consciousness-and-rasa-4ad5-temp-slug-1898147`; local `published: false`, `cover_image`/`canonical_url`/`devto_id` kept blank until live publish so Parts 1–3 TOC lint stays clean). Passes `--strict --check-urls`: 0 fails, 0 warnings, 2,978 prose words, 15 URLs, 2 Wikimedia Commons thumbnail images (`200 image/jpeg`). When publishing live, pass `--id 5213328`, then backfill `devto_id`/`canonical_url`/`cover_image`, update Parts 1–3 TOCs (and Part 2's `heritage` tag grounding), and update `README.md`.
  - **Verified image URLs:**
    - Piero della Francesca *The Baptism of Christ*: `https://thumb.wikimedia.org/wikipedia/commons/thumb/9/92/Piero_della_Francesca_-_Battesimo_di_Cristo_%28National_Gallery%2C_London%29.jpg/960px-Piero_della_Francesca_-_Battesimo_di_Cristo_%28National_Gallery%2C_London%29.jpg` (public domain).
    - Ajanta Cave 1 *Bodhisattva Padmapani*: `https://thumb.wikimedia.org/wikipedia/commons/thumb/c/cd/Bodhisattva_Padmapani%2C_cave_1%2C_Ajanta%2C_India.jpg/960px-Bodhisattva_Padmapani%2C_cave_1%2C_Ajanta%2C_India.jpg` (public domain).

---

## 5. Execution, Verification & Publishing Workflow (Per-Part Loop)

Execute Parts 1 → 4 sequentially so every cross-link and series TOC stays consistent:

1. **Resolve Citations & Curate Wikimedia Commons Image URLs (Per Part):**
   - Query Wikimedia Commons API via Babashka (`action=query&prop=imageinfo&iiprop=url|extmetadata`) to retrieve exact direct `https://upload.wikimedia.org/...` URLs, verify CC0/Public Domain/CC-BY licenses, and record exact artist/photographer/museum credits for captions. Strip `utm_*` query parameters from the direct URL.
   - Verify exact primary article/SEP/museum URLs for every item slated for `## References` (never include domain-only stubs or unverified URLs).
   - Reject known-blocked URLs: `news.artnet.com` (403), bare `moma.org` (403), and anything that fails `--check-urls`. Cite blocked institutions by name/year instead.
2. **Draft Markdown Essay into `archive/`:**
   - Write full prose (`published: false`, standard frontmatter key order, Unicode only for mixed-case chemistry and "carbon dioxide" in prose, expanded acronyms, `## References`, standard AI footnote, Series TOC blockquote linking prior parts and listing upcoming parts in italics).
3. **Deterministic Lint + URL Verification:**
   ```bash
   bb lint_blog.bb archive/<part-file>.md --strict --check-urls
   ```
   Confirm `0 fail(s), 0 warning(s)` and `All N external URL(s) verified reachable`. Re-run once on transient network failures before changing a URL.
4. **Editorial & Render Sanity Gate (`blog-gate`):**
   - Inspect Markdown tables, ASCII diagrams, image alt texts/credits, acronym coverage, and exact numerical/historical fidelity against `archive/references/visual-art/*.md`.
   - Confirm the `series:` string is identical across all drafted parts.
5. **Stage on `dev.to` as Draft (`--draft`):**
   ```bash
   bb publish_devto.bb archive/<part-file>.md --draft --check-urls
   ```
6. **Go Live, Backfill Frontmatter & Update Earlier Parts:**
   - After user review & cover image upload, publish live (`bb publish_devto.bb archive/<part-file>.md`), record `devto_id` + `canonical_url` + `cover_image` in frontmatter, update earlier parts' Series TOC blockquotes (`bb publish_devto.bb archive/<earlier-part>.md --id <devto_id>`), and append the new post entry to `README.md`.
