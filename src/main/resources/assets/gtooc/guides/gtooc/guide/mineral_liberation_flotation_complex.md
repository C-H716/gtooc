---
navigation:
  title: Mineral Liberation-Flotation Complex
  icon: gtooc:mineral_liberation_flotation_complex
  parent: index.md
  position: 60
item_ids:
  - gtooc:mineral_liberation_flotation_complex
---

# Mineral Liberation-Flotation Complex

<BlockImage id="gtooc:mineral_liberation_flotation_complex" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Structure

* Build the **65 × 37 × 85** structure shown in JEI/EMI. The structure and controller implementation are adapted from GTL-Enhancedcore.
* Its 184 marked positions accept up to **2 Energy Hatches**, **1 Laser Target Hatch**, **1 Maintenance Hatch**, **1 Parallel Hatch**, and item or fluid input and output ports.

</Column>

<Column gap="2" fullWidth={true}>

### Ore Routes

* The controller provides **12 mineral routes**. Each batch accepts **64 raw ores** or **2 ore blocks** and produces **3,000 mB** of the matching mineral froth.
* Each batch also consumes **1,000 mB distilled water**, route-specific turpentine, and collector dust. Most routes use **24 dust**; enriched naquadah uses **48**. JEI/EMI lists each route's exact materials.

</Column>

<Column gap="2" fullWidth={true}>

### Operation

* Recipes use **UHV** power and support standard overclocking and the Parallel Hatch.
* Base duration is **60 seconds**; enriched naquadah recipes take **120 seconds** before overclocking.
* Energy Hatches or a Laser Target Hatch supply power, subject to the structure's ability limits.

</Column>

</Column>
