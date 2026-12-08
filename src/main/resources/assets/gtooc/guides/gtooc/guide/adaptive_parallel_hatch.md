---
navigation:
  title: Adaptive Parallel Hatch
  icon: gtooc:adaptive_parallel_hatch
  parent: index.md
  position: 20
item_ids:
  - gtooc:adaptive_parallel_hatch
---

# Adaptive Parallel Hatch

<BlockImage id="gtooc:adaptive_parallel_hatch" scale="4" />

Place this hatch in a compatible multiblock part position and link it to an <ItemLink id="gtooc:adaptive_hatch_terminal" />. Its parallel limit is taken from the terminal's parallel template. The template requires 64 matching parallel hatches; an invalid or missing link supplies no parallel capacity.

Adaptive hatches cannot be shared between multiblock controllers. The terminal address is checked periodically without forcing an unloaded chunk to load.
