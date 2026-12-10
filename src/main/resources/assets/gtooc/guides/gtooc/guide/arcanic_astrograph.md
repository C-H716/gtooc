---
navigation:
  title: Arcanic Astrograph
  icon: gtooc:arcanic_astrograph
  parent: index.md
  position: 120
item_ids:
  - gtooc:arcanic_astrograph
  - gtooc:astral_array
---

# Arcanic Astrograph

<BlockImage id="gtooc:arcanic_astrograph" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Structure and Research

* Research the Eye of Harmony with a blank Microcosm in a Research Station, then craft the controller in the Suprachronal Assembly Line.
* Build the **33 × 33 × 33** structure shown in JEI/EMI and connect item and fluid inputs and outputs.
* The structure adapts the GTLAdditions Arcanic Astrograph and the GTOCore/GTOLib Eye of Harmony MBS layout.

</Column>

<Column gap="2" fullWidth={true}>

### Wireless Power and Astral Arrays

* The controller uses its placing player's wireless energy account by default and can run before arrays are installed.
* Any player may sneak-right-click the formed controller to install arrays. If no placer owner is recorded, the first installation that accepts an array binds the installer's account; accepting zero arrays does not bind it.
* The controller starts at **2,048 parallel**. Each ordinary array adds 1, and each <ItemLink id="gtooc:compressed_astral_array" /> adds 1,024.
* Capacity is **42,441 array equivalents**, for a maximum of **44,489 parallel**. Breaking the controller returns installed arrays and arrays held for compression or output.

</Column>

<Column gap="2" fullWidth={true}>

### Cosmos Simulation

* During a dimension simulation, the orbiting body at the center of the structure follows the dimension specified by the recipe. The general element simulation uses the default starfield.
* Item and fluid input hatches refill internal reserves to **1,024,000,000 mB hydrogen** and **1,024,000,000 mB helium**. Each successfully started recipe consumes one full reserve of each and settles its wireless energy cost once.
* Put a programmed circuit numbered **1–4** in an item input hatch to select the overclock stage. Each higher stage halves recipe duration and multiplies startup energy by eight. Compression cycles do not require a circuit.
* New controllers start at the highest tier among current Cosmos Simulation recipes. Older controllers below the maximum can advance by starting recipes at their current tier; each tier requires **17 + 4 × current tier** starts.

</Column>

<Column gap="2" fullWidth={true}>

### Astral Array Compression

* Select **Astral Array Compression Cycle**. Each cycle lasts **60 seconds** and settles **9,223,372,036,854,775,807 EU** at startup.
* Every 10 ticks, the controller scans for ordinary Astral Array item entities in a collection area centered 16 blocks in front of the controller and extending 11.5 blocks in each direction.
* Each complete batch of **1,024 arrays** rolls for one compressed array. The chance starts at 30% and reaches 100% at 42,441 installed array equivalents.
* Formula: `Output chance = min(100%, 30% + 70% × (N / 42,441)^1.5)`
* `N` is the number of installed array equivalents. Unmatched arrays stay buffered for later cycles. Compressed outputs stay buffered until output space is available; the next cycle waits for that space.
* JEI/EMI also lists a **5%** Quantum Manipulator chance and a guaranteed Suprachronal Assembly Line route. See the [Astral Array Compression Guide](recipe/compressed_astral_array_recipe.md) for the cycle details.

</Column>

</Column>
