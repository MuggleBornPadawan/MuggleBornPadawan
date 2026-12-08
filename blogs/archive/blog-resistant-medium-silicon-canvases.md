---
title: "From Oscilloscopes to Latent Space: When Code Was a Canvas"
published: true
description: "Tracing 75 years of digital art and creative coding from Laposky and AARON to Sougwen Chung and Stable Diffusion, separating craft from AI slop."
tags: generativeart, digitalart, creativecoding, ai
series: "The Resistant Medium: Materiality, Code, and Consciousness"
cover_image: https://dev-to-uploads.s3.us-east-2.amazonaws.com/uploads/articles/hvf8ann3ypdxkmo59a6s.png
canonical_url: https://dev.to/ganesh_rajendran_art/from-oscilloscopes-to-latent-space-when-code-was-a-canvas-49ho
devto_id: 5213114
---

> *This is **Part 3** of a 4-part series on **The Resistant Medium: Materiality, Code, and Consciousness**:*
> 1. [**Part 1: Why AI Makes Slop: Micro-Choices, Friction, and Authorship**](https://dev.to/ganesh_rajendran_art/why-ai-makes-slop-micro-choices-friction-and-authorship-5hd9)
> 2. [**Part 2: 100,000 Years of Material Friction: Ochre to Chola Bronze**](https://dev.to/ganesh_rajendran_art/100000-years-of-material-friction-ochre-to-chola-bronze-5b5m)
> 3. **Part 3: From Oscilloscopes to Latent Space: When Code Was a Canvas** (this article)
> 4. [**Part 4: Why Your Brain Knows It Is Art: Consciousness and Rasa**](https://dev.to/ganesh_rajendran_art/why-your-brain-knows-it-is-art-consciousness-and-rasa-41hj)

In 1950, in Cherokee, Iowa, Ben Laposky sat beside an analog oscilloscope and a rack of sine-wave generators. He turned the dials until the electron beam drew a curve on the phosphor, then held color filters in front of a camera and opened the shutter.

The trace lasted a fraction of a second. The photograph lasted.

Laposky called the images *Oscillons*. They are not paintings of waves. They are waves, recorded. The oscilloscope is the medium, the signal generator is the brush, and the camera is the fixative. A medium that erases itself every frame forces a choice about time: you can watch, or you can expose.

![A Lissajous figure glowing on an analog oscilloscope](https://upload.wikimedia.org/wikipedia/commons/4/46/Lissajous-Figur_1_zu_3_%28Oszilloskop%29.jpg)

*A Lissajous figure on an analog oscilloscope, the kind of trace Ben Laposky began photographing in 1950. Photograph by Oliver Kurmis, Creative Commons Attribution-ShareAlike 3.0, via Wikimedia Commons.*

Thirteen years later, Ivan Sutherland pressed a light pen against a cathode-ray tube at MIT Lincoln Laboratory. The pen had a shutter button and a focus scale. The screen had a vector display and a computer behind it. When Sutherland moved the pen, *Sketchpad* did not record a mark. It solved a constraint.

Draw a line, and the program keeps it straight. Move an endpoint, and the connected shapes follow. The drawing became a set of relationships, not a residue of graphite. Sutherland published the work as MIT Lincoln Laboratory Technical Report 296 in 1963. The report is a blueprint for computer-aided design, and also for a new kind of studio: one where the surface remembers, and the hand negotiates with a rule.

![The light pen used with Ivan Sutherland's Sketchpad](https://upload.wikimedia.org/wikipedia/commons/thumb/9/9d/SketchpadDissertation-Fig4-1.tif/960px-SketchpadDissertation-Fig4-1.tif.jpg)

*The light pen for Ivan Sutherland's Sketchpad system, which ran on the Lincoln Laboratory computer, from his 1963 dissertation. Photograph by Ivan Sutherland, scanned by Kerry Rodden, Creative Commons Attribution-ShareAlike 3.0, via Wikimedia Commons.*

This essay is about that negotiation. Digital art did not begin as one-click magic. It began as electrical and mathematical resistance: phosphor that faded, plotters that stepped, framebuffers that ran out of memory, networks that dropped packets, models that collapsed every particular into a mean.

The tools changed. The question did not. Every medium makes some decisions expensive. The expensive decisions are the ones that leave traces.

## The Plotter Does Not Improvise

Laposky's *Oscillons* were exhibited and collected; the Victoria and Albert Museum holds *Oscillon 40* from 1952. He was a sign painter and independent mathematician, and his images sit between measurement and composition. The machine did not generate the curve from a dataset. It generated the curve from a frequency. The artist chose the frequency, the phase, the exposure, the filter. The result was a picture of a relationship.

Then the plotter.

In 1965, Georg Nees ran algorithms on a Zuse Z22 computer driving a Graphomat flatbed plotter in Stuttgart. Frieder Nake programmed a Zuse Z64 Graphomat. A. Michael Noll drove a Bell Labs mainframe and a Stromberg-Carlson 4020 microfilm plotter, and showed the results at the Howard Wise Gallery in New York in April 1965.

A plotter is a machine with a pen. It moves the pen in steps, lifts it, lowers it, and draws one line at a time. The paper is fixed. The pen has a width. The algorithm has to specify every segment. There is no blur tool, no undo, no latent space. The plotter does not improvise. It executes.

That constraint is the aesthetic. Plotter art looks like early computer graphics because it is early computer graphics: grids, moiré patterns, precise curves, and the visible arithmetic of the machine. The beauty is not despite the step size. It is the step size, made visible.

At Bell Labs, Ken Knowlton built Bell Flicks (BEFLIX), a language for turning punched-card matrices into raster-scan frames on microfilm. He collaborated with Lillian Schwartz, whose film *Pixillation* appeared in 1970. Schwartz's kinetic sculpture *Proxima Centauri* was included in MoMA's 1968 exhibition *The Machine as Seen at the End of the Mechanical Age*, and her films later entered MoMA's collection.

The museum let the machine in as a spectacle. It later collected the films as art. The order matters: the institution accepted the apparatus before it had a theory of the screen.

In Paris, Vera Molnár began writing Fortran rules for hardware plotters in 1968. Her geometric series are not random. They are controlled permutations, a grammar of squares and lines with deliberate perturbations. In London, Jasia Reichardt curated *Cybernetic Serendipity* at the Institute of Contemporary Arts (ICA) in 1968, putting plotter drawings, cybernetic sculpture, and algorithmic text in the same rooms.

The gallery became a control room.

Harold Cohen went further. He began building AARON in the late 1960s at the University of California, San Diego, named it in 1973, and showed it at SFMoMA that year. AARON encoded Cohen's own rules for composition: start in the foreground, move to the background; distribute small and large forms; evaluate the result; draw again. Cohen built plotters and painting machines, which he called turtles, to execute the program's decisions.

The difference that matters is the corpus. AARON did not scrape a century of paintings. It ran on rules Cohen wrote down, rules he spent decades revising. The Whitney Museum's 2024 retrospective showed versions of the software alongside live plotters, and the curator Christiane Paul described the work as a collaboration among Cohen, the code, and the machine. That is the right frame. AARON is a portrait of Cohen's decisions, written as code.

I have traced this lineage before, in [*The Invisible Brush* Part 1](https://dev.to/ganesh_rajendran_art/the-invisible-brush-generative-art-and-the-algorithms-that-paint-32ig) and in [Part 2](https://dev.to/ganesh_rajendran_art/who-made-this-the-author-shift-and-the-philosophy-of-generative-art-o3e) on authorship. The short version is that generative art is old, and its oldest argument is not about machines making images. It is about which decisions the artist keeps.

## The Framebuffer Becomes a Studio

In 1973, Richard Shoup built SuperPaint at the Xerox Palo Alto Research Center (PARC). The system ran on a Data General Nova 800, used a graphics tablet and stylus, and stored a full image in a semiconductor framebuffer: roughly 640 by 480 pixels (486 visible lines in the National Television System Committee (NTSC) standard), eight bits deep. Shoup wire-wrapped much of the hardware by hand.

The framebuffer changed the physics of erasure. On paper, a mark is permanent. On film, an exposure is permanent. In a framebuffer, a mark is a number, and a number can be changed. The screen became a surface with memory and an undo.

SuperPaint also captured video, mixed it with paint, and anti-aliased lines that would otherwise look jagged. The machine was a video tool, a painting tool, and an image processor at once. The studio had become a signal chain.

The commercial paint systems followed. Quantel Paintbox arrived in 1981 and entered the studios of David Hockney and Richard Hamilton. Apple MacPaint arrived in 1984, with Bill Atkinson's one-bit pixels. Andy Warhol used ProPaint on an Amiga 1000 in 1985 to make a live portrait of Debbie Harry. The hand moved from canvas to mouse, but it still moved.

Then the layers. Adobe Photoshop shipped in 1990, built by Thomas and John Knoll. Photoshop 3.0 introduced layers in 1994. A layer is a stack of reversible decisions. You can paint on one, hide it, blend it, and return to the one below. The glass plate of the darkroom became a stack of transparent surfaces, and the composite became the native form.

Three-dimensional space went through the same shift. Edwin Catmull's 1974 dissertation at the University of Utah introduced the Z-buffer and texture mapping. Turner Whitted's 1980 paper introduced recursive ray tracing, with reflections, shadows, and refractions. Robert L. Cook's 1984 "Shade Trees" made surface appearance a modular expression. OpenGL arrived in 1992 and made interactive 3D geometry portable across machines.

Depth, shadow, and surface became parameters. The artist now negotiates a model of light. For the Clojure and shader version of that story, see [*The Invisible Brush* Part 3](https://dev.to/ganesh_rajendran_art/breaking-the-2d-plane-opengl-shaders-and-the-3d-graphics-pipeline-in-clojure-quil-3663).

The pattern is consistent. Each new tool moved the resistance. It did not remove it. The artist traded the grain of the stone for the grid of the framebuffer, the drying time of the fresco for the refresh rate of the screen, the weight of the bronze for the polygon budget. The choices were still dense. They were simply mediated by software.

## The Medium Bites Back

The web made the mediation visible.

In 1996, Olia Lialina made *My Boyfriend Came Back From the War*, a browser-based work built from nested frames, one-bit images, animated GIFs, and hyperlinked fragments of text. Each click divided the screen into smaller frames. The story advanced through cuts, but the cuts were made by the viewer. The work had dozens of frames, and the images were black and white because one-bit files loaded faster on a dial-up connection.

The browser was the gallery, the frame was the brush, and the network was the drying time. Lialina did not fight the medium's limits. She composed with them.

Jodi.org did something more adversarial. The duo treated the browser's rendering quirks, error pages, and source code as raw material. The work looked broken because the medium was the point. Rhizome, founded in 1996, began preserving these works, which meant migrating them: from one browser to another, from one protocol to another, from one plugin to another.

Net art made a truth explicit that painting had hidden: the medium is a stack, and the stack decays. A fresco lasts because calcium carbonate is stable. A net artwork lasts because someone keeps porting it.

In 1999, Andreas Gursky made *Rhein II*, a monumental chromogenic print of the Rhine. The image looks like a quiet landscape. It is a composite. Gursky removed buildings, power lines, and people, then printed the result at a scale that turns a riverbank into an abstract band of color. The edit is invisible. The choice is total.

Cory Arcangel took the opposite route. In 2002, he hacked a 1985 Super Mario Brothers cartridge and removed everything except the scrolling clouds. *Super Mario Clouds* has no Mario, no coins, no sound, no play. The Whitney Museum acquired it. Arcangel insists on mastering the hardware before he alters it; the work is not a joke about a video game. It is a readymade, and the console is the frame.

The creative coding toolkits arrived to make this kind of work teachable. Processing, begun by Casey Reas and Ben Fry at the MIT Media Lab in 2001, turned code into a sketchbook. openFrameworks, released in 2005 by Zach Lieberman, Theo Watson, and Arturo Castro, connected graphics, computer vision, and audio. p5.js, released by Lauren Lee McCarthy in 2013, brought the same model into the browser. Shadertoy, founded by Inigo Quilez and Pol Jeremias in 2013, made fragment shaders a shared medium.

A toolkit is a medium. It ships with defaults, idioms, and a community. The defaults are decisions someone else made. The artist who learns the toolkit inherits a grammar, then spends years learning where to break it.

Spatial work pushed the stack into rooms. Daniel Rozin's *Wooden Mirror* (1999) used a camera and 830 motorized wooden tiles to reflect the viewer's silhouette in real time. Ian Cheng's *Emissaries* trilogy (2015–2017) ran as a continuous, unscripted simulation in the Unity game engine; MoMA acquired it. Jakob Kudsk Steensen's *The Deep Listener* (2019) built photogrammetric habitats in Unreal Engine and augmented reality for the Serpentine Galleries. teamLab Borderless, opened in Tokyo in 2018, routed synchronized projections across sensor-equipped rooms so the light responded to visitors.

The medium is now a room, a sensor, a game engine, a runtime. The artist does not paint the image. The artist designs the conditions under which the image happens.

The blockchain added a different kind of constraint. In 2014, Kevin McCoy and Anil Dash minted *Quantum* on Namecoin during Rhizome's *Seven on Seven* conference. In 2018, the Ethereum Improvement Proposals (EIPs) process produced EIP-721, which standardized the non-fungible token interface. In 2020, Art Blocks began storing generative scripts directly on the Ethereum blockchain, so each mint rendered deterministically from its transaction hash. Tyler Hobbs's *Fidenza* (2021) is the best-known example.

The script is the artwork. The hash is the seed. The chain is the provenance. The medium bites back in bandwidth, decay, hardware, and transaction fees.

## The Neural Fork

In 2015, Sougwen Chung built the first Drawing Operations Unit, a robotic arm with a camera and custom software that tracked her drawing gestures and answered them in real time. She called the collaboration *Mimicry*. The second generation, *Memory* (2017), added a recurrent neural network (RNN) trained on two decades of her own archived drawings. The robot drew alongside her, not from a scraped corpus but from her own hand.

The Victoria and Albert Museum acquired *Memory* in 2022. The acquisition included a print, a film, and the RNN model inside a 3D-printed sculpture — the V&A notes its material evokes data decay. The museum described it as the first AI model acquired by a major cultural institution.

The provenance is the point. Chung's dataset is her own archive. The machine's memory is her memory. The work is a collaboration, but it is not an average of the internet.

Mario Klingemann's *Memories of Passersby I* (2018) took a different route to the same place. A custom generative adversarial network (GAN) ran inside a hand-built chestnut console, generating portrait streams in real time. There was no prompt box and no stored image database. The work was a system with a body, and the body was part of the argument.

Then the interface collapsed.

Goodfellow and colleagues published the GAN paper in 2014. DeepDream and neural style transfer followed in 2015. Ho, Jain, and Abbeel published denoising diffusion probabilistic models (DDPM) in 2020. Radford and colleagues aligned text and images with Contrastive Language-Image Pretraining (CLIP) in 2021. Rombach and colleagues moved diffusion into a compressed latent space in 2022, and Stable Diffusion put that model on a consumer graphics card.

Each step moved the interface farther from the hand and closer to a sentence. The artist could now type "a cathedral made of glass and root systems" and receive an image in seconds. The system had seen billions of images. The artist had made a wish.

The wish is not nothing. The prompt is a choice, and the seed is a choice, and the curation of the output is a choice. But the choices are sparse. The model fills the rest with a mean. That is the same argument Ted Chiang made in [Part 1](https://dev.to/ganesh_rajendran_art/why-ai-makes-slop-micro-choices-friction-and-authorship-5hd9), and the critique Jerry Saltz made about Refik Anadol's *Unsupervised* at MoMA: a system trained on a museum's archive can produce spectacle, but spectacle is not the same as a decision.

The toolmakers know the interface is too thin. Low-Rank Adaptation (LoRA), published in 2021, lets an artist fine-tune a large model on a small personal dataset. ControlNet, published in 2023, injects spatial conditioning into a frozen diffusion model, so edges, depth maps, and poses can steer the output. These are handles on the distribution. They restore some friction, but they arrive after the prompt, as corrections to a wish.

The fork is real. On one side, a self-trained model with a provenance you can trace. On the other, a text box over a scraped corpus. Both use neural networks. Only one keeps the artist's decisions in the loop.

| Interface | What resists | Where the choices live | Provenance |
|:--|:--|:--|:--|
| Plotter code, 1965 | Pen step, paper size, plotter speed | Algorithm, parameters, pen changes | Signed plot, code listing |
| Paint program, 1984 | Pixel grid, memory, tool defaults | Stroke, layer, color | File, print, screen |
| Self-trained model, 2017 | Dataset boundary, robot arm, latency | Archive curation, gesture, live response | Artist's own corpus, museum record |
| Text-to-image, 2022 | Almost nothing at the point of making | Prompt, seed, reroll, curation | Opaque training corpus |

The computer was never frictionless. It was a stack of constraints: phosphor decay, plotter steps, framebuffer memory, polygon budgets, shader precision, network latency, dataset curation. Latent diffusion did not remove the stack. It hid the stack behind a sentence.

The question is not whether the machine resists. It always does. The question is whether the artist keeps a hand on the stack.

Part 4 turns from making to receiving. If friction and provenance explain how a work gets made, what happens inside a brain when it knows the work is art?

---

## References

*References grouped by era: 3a–c early plotters, 4a–b Bell Labs, 8a–d framebuffer era, 21a–e contemporary systems.*

1. **Sutherland, I. E. (1963).** *Sketchpad: A Man-Machine Graphical Communication System*. MIT Lincoln Laboratory Technical Report 296. [PDF](https://www.cl.cam.ac.uk/techreports/UCAM-CL-TR-574.pdf).
2. **Laposky, B. (1952).** *Oscillon 40*. Victoria and Albert Museum. [Object record](https://collections.vam.ac.uk/item/O187634/oscillon-40-photograph-laposky-ben/).
3a. **Nees, G. (1965).** *Computergrafik*, Stuttgart.
3b. **Nake, F. (1965).** Zuse Z64 Graphomat drawings.
3c. **Noll, A. M. (1965).** Computer-generated plotter drawings, Howard Wise Gallery, New York.
4a. **Knowlton, K. (1963).** Bell Flicks (BEFLIX), Bell Labs.
4b. **Schwartz, L. (1970).** *Pixillation*.
5a. **Molnár, V. (1968).** Fortran plotter series, Paris.
5b. **Reichardt, J. (1968).** *Cybernetic Serendipity*, Institute of Contemporary Arts, London.
6. **Cohen, H. (1973–2016).** AARON. [Whitney Museum, 2024](https://whitney.org/exhibitions/harold-cohen-aaron).
7. **Shoup, R. (1973).** SuperPaint, Xerox Palo Alto Research Center. [Computer History Museum](https://www.computerhistory.org/collections/catalog/102624026/).
8a. **Knoll, T. & Knoll, J. (1990; layers 1994).** Adobe Photoshop.
8b. **Catmull, E. (1974).** Z-buffer and texture mapping.
8c. **Whitted, T. (1980).** Recursive ray tracing.
8d. **Cook, R. L. (1984).** "Shade Trees."
9. **Lialina, O. (1996).** *My Boyfriend Came Back From the War*. Rhizome ArtBase, New York.
10. **Arcangel, C. (2002).** *Super Mario Clouds*. [Whitney Museum](https://whitney.org/collection/works/20588).
11. **Chung, S. (2017).** *Memory (Drawing Operations Unit Generation 2)*. [Victoria and Albert Museum](https://www.vam.ac.uk/blog/digital/the-algorithmic-gesture-sougwen-chungs-memory).
12. **Klingemann, M. (2018).** *Memories of Passersby I*.
13. **Goodfellow, I., et al. (2014).** "Generative Adversarial Networks." [arXiv:1406.2661](https://arxiv.org/abs/1406.2661).
14. **Gatys, L. A., Ecker, A. S., & Bethge, M. (2015).** "A Neural Algorithm of Artistic Style." [arXiv:1508.06576](https://arxiv.org/abs/1508.06576).
15. **Ho, J., Jain, A., & Abbeel, P. (2020).** "Denoising Diffusion Probabilistic Models." [arXiv:2006.11239](https://arxiv.org/abs/2006.11239).
16. **Radford, A., et al. (2021).** "Learning Transferable Visual Models From Natural Language Supervision." [arXiv:2103.00020](https://arxiv.org/abs/2103.00020).
17. **Hu, E. J., et al. (2021).** "LoRA: Low-Rank Adaptation of Large Language Models." [arXiv:2106.09685](https://arxiv.org/abs/2106.09685).
18. **Rombach, R., et al. (2022).** "High-Resolution Image Synthesis with Latent Diffusion Models." [arXiv:2112.10752](https://arxiv.org/abs/2112.10752).
19. **Zhang, L., Rao, A., & Agrawala, M. (2023).** "Adding Conditional Control to Text-to-Image Diffusion Models." [arXiv:2302.05543](https://arxiv.org/abs/2302.05543).
20. **Entriken, W., et al. (2018).** "EIP-721: Non-Fungible Token Standard." [Ethereum Improvement Proposals](https://eips.ethereum.org/EIPS/eip-721).
21a. **McCoy, K. & Dash, A. (2014).** *Quantum*, Namecoin.
21b. **Hobbs, T. (2021).** *Fidenza*, Art Blocks.
21c. **Cheng, I. (2015–2017).** *Emissaries*, Unity.
21d. **Rozin, D. (1999).** *Wooden Mirror*.
21e. **Steensen, J. K. (2019).** *The Deep Listener*.

---

*Crafted with AI: Research, drafting, review, and refinement assisted by frontier AI models.*
