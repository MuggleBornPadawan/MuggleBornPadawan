# GMAtari: An Atari Benchmark With Standardized Interface and Evaluation

- **Primary Source:** [arXiv:2612.29626](https://arxiv.org/abs/2612.29626) (published December 17, 2026)
- **Authors:** Shibhansh Dohare, Gloria Kennickell, Rex Asabor, Joseph Modayil, John Carmack (Keen Technologies)
- **Code Repository:** [Keen-Technologies/atari_benchmark](https://github.com/Keen-Technologies/atari_benchmark)

## Plain-Language Summary

**GMAtari** is a standardized "report card" for testing AI agents that learn to play classic Atari video games:

- **The Problem:** Researchers test game-playing AIs in slightly different ways (game settings, training rules, scoring math), making it hard to tell which AI is actually better.
- **The Game Runs the Show:** A single benchmark program controls the game and sends screen images to the AI, asking "what button do you press next?"—just like a human or robot looking at a TV and holding a controller.
- **Live Speedometer (Reward per Minute):** Instead of practicing in private before a final exam, the AI is graded continuously on how many points it scores per minute *while it is learning*.
- **Fairer Overall Score (Geometric Mean):** Combining scores across **32 games** with a geometric mean ensures doubling your score in a low-scoring game counts just as much as doubling your score in a high-scoring game.

## Problem & Key Design Decisions

Published Arcade Learning Environment (ALE) results (commonly at 400k- and 200M-frame regimes) are often not directly comparable due to differences in environment configuration, training protocols, and statistical analysis ([arXiv:2612.29626](https://arxiv.org/abs/2612.29626)).

| Component                  | Design                                                                                                                                                                 | Source                                               |
|:---------------------------|:-----------------------------------------------------------------------------------------------------------------------------------------------------------------------|:-----------------------------------------------------|
| **Interface**              | Inverted agent-environment interface: single-file benchmark harness with minimal dependencies calls the agent and drives environment interaction, logging, and scoring | [arXiv:2612.29626](https://arxiv.org/abs/2612.29626) |
| **Single-Game Metric**     | Average reward per (simulated) minute (RPM) during learning, with no separate testing phase; includes partial episodes at frame boundaries                             | [arXiv:2612.29626](https://arxiv.org/abs/2612.29626) |
| **Cross-Game Aggregation** | Geometric mean (GM) across 32 Atari games; weights proportional improvements equally and removes the need for human normalization                                      | [arXiv:2612.29626](https://arxiv.org/abs/2612.29626) |
| **Target Setting**         | Algorithms that learn from a single stream of experience                                                                                                               | [arXiv:2612.29626](https://arxiv.org/abs/2612.29626) |

## Use Cases

- **Comparing RL algorithms fairly:** Decouples the benchmark from agent training loops so different codebases can be compared under identical environment, logging, and scoring rules.
- **Evaluating sample-efficient / online learning:** Grades agents continuously via RPM (400k and 2M frame regimes) without a separate test phase.
- **Single-stream ("hard mode") research:** Tests algorithms that learn from a single stream of experience rather than parallelized environments.
- **Sim-to-real / physical robotics:** Uses the same observation-in / action-out interface as Keen Technologies' **Physical Atari robotic controller**.
- **Continual learning research:** Serves as a foundation for evaluating agents that learn continually across cycles of different games.
- **Low-budget statistical benchmarking:** Achieves reliable confidence intervals with as few as **4 independent runs per game** ([arXiv:2612.29626](https://arxiv.org/abs/2612.29626)).

## Evaluation Findings

- Compares six open-source reinforcement learning agents at **400k** and **2M** frames ([arXiv:2612.29626](https://arxiv.org/abs/2612.29626)).
- Statistically reliable confidence intervals can often be achieved with as few as **4 independent runs per game** ([arXiv:2612.29626](https://arxiv.org/abs/2612.29626)).

## Trade-offs & Author Commentary

Source:

- **Single stream vs. parallel environments:** Single stream is "hard mode" and surfaces learning limitations that parallel environments can mask.
- **RPM incentives:** May incentivize deliberate dying if rewards occur shortly after respawn, or impose a performance ceiling, though conventional algorithms still improve steadily through 200M frames.
- **Zero/negative scores:** Geometric mean does not handle zero or negative scores well (e.g., *Pong*), which may overlook aspects of learning with negative rewards.
