---
navigation:
  title: Stellar Domain Prospecting Nexus
  icon: gtooc:stellar_prospecting_nexus
  parent: index.md
  position: 90
item_ids:
  - gtooc:stellar_prospecting_nexus
---

# Stellar Domain Prospecting Nexus

<BlockImage id="gtooc:stellar_prospecting_nexus" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Structure and Mounting

* Build the **3 × 5 × 5** structure shown in JEI/EMI and mount it at the standard space elevator's resource collection position.
* The structure accepts automatic recipe ports, up to **2 Energy Hatches**, up to **1 Laser Input Hatch**, and one optional <ItemLink id="gtooc:thread_modifier_hatch" />. At least one energy or laser input is required.

</Column>

<Column gap="2" fullWidth={true}>

### Elevator Power and Parallel

* The connected standard elevator must be formed, contain at least **8 parts**, and have a tier I or higher power module. Otherwise the module has no parallel budget.
* Power module tiers I–V provide **1, 8, 64, 512, and 4,096** parallel operations.

</Column>

<Column gap="2" fullWidth={true}>

### Recipe Threads and Resource Processing

* The module supplies **32 base threads**. Each ordinary Astral Array in its Thread Modifier Hatch adds **64 threads**; the structure accepts at most one such hatch.
* Resource recipes scale parallel to the elevator budget and available recipe input/output capacity. The module shares its voltage budget between parallel operations and overclocking, keeping total recipe power within the available voltage.

</Column>

</Column>
