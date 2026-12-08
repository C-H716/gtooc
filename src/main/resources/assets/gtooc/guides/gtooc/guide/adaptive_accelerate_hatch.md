---
navigation:
  title: Adaptive Acceleration Hatch
  icon: gtooc:adaptive_accelerate_hatch
  parent: index.md
  position: 50
item_ids:
  - gtooc:adaptive_accelerate_hatch
---

# Adaptive Acceleration Hatch

<BlockImage id="gtooc:adaptive_accelerate_hatch" scale="4" />

Place this hatch in a compatible electric multiblock part position and link it to an <ItemLink id="gtooc:adaptive_hatch_terminal" />. It shortens new recipe durations using the acceleration value represented by the terminal's acceleration template. The template requires 16 matching acceleration hatches.

The base duration percentage is `52 − 2 × template tier`. A recipe tier above the template tier adds 20 percentage points per tier, and the final duration is clamped to at least one tick. The hatch cannot be shared between controllers.
