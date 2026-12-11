---
navigation:
  title: Ultrapure Water Generator
  icon: gtooc:ultrapure_water_generator
  parent: index.md
  position: 125
item_ids:
  - gtooc:ultrapure_water_generator
---

# Ultrapure Water Generator

<BlockImage id="gtooc:ultrapure_water_generator" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Research and Construction

* Research the Absolute Baryonic Perfection Purification Unit with a Data Module in a Research Station. The UXV Assembly Line recipe uses one of each of the eight purification units.
* Follow the **31 × 33 × 31** structure preview in JEI/EMI. The eight positions on the low front platform accept fluid hatches. Install at least one Fluid Input Hatch and one Fluid Output Hatch there.
* The chamfered base and tapered glass tower reference Twist Space Technology. Chambers inspired by GTOCore's eight purification stages sit around a raised octagonal ring, with four pale blue pipe bridges linking it to the tower. The raised reservoir features tiered glass, white ring lights, and four outlets.
* When building by hand, place a bucket of water in each of the four inlet positions shown in the preview before fitting the lamp caps. Water falls from the reservoir into the collectors on the bridges. The preview shows the white and light blue lamps lit.

</Column>

<Column gap="2" fullWidth={true}>

### Water Purification Plant

* When it needs a connection, the generator selects the nearest formed Water Purification Plant in a loaded chunk less than **32 blocks** from its controller. Both controllers must be in the same dimension and belong to the same GTO team.
* The generator screen shows the connected plant's coordinates. The enabled plant powers the generator through the connection.
* Losing the connection, disabling the plant, or running short of power pauses the batch. Progress resumes when the plant can supply power again.

</Column>

<Column gap="2" fullWidth={true}>

### Batch and Outputs

* Each parallel consumes **1,000 mB UU-Matter** and uses UXV recipe power for **60 seconds**.
* Each batch makes **3 draws**. Each draw yields **1,000 mB** of one fluid. The eight grades of purified water each have a **12%** chance. Stable Baryonic Matter has a **4%** chance.
* Repeated draws of a fluid are combined. Every parallel in the batch uses the same draw results. Power, input, and available output space limit the batch to **2,000,000 parallels**.
* With default output protection, the hatches must have room for the drawn fluids before the batch consumes any input. If the hatches fill during processing, the finished batch holds its outputs until space becomes available.

</Column>

</Column>
