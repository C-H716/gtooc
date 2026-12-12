---
navigation:
  title: Biological Simulation Laboratory
  icon: gtooc:biological_simulation_laboratory
  parent: index.md
  position: 140
item_ids:
  - gtooc:biological_simulation_laboratory
---

# Biological Simulation Laboratory

<BlockImage id="gtooc:biological_simulation_laboratory" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Construction

* Craft the controller in a ZPM Assembler. Find the assembly recipe and both structure forms in JEI/EMI. The **9 × 10 × 9** base structure was adapted from GTLAdditions.
* Install item input and output, fluid input, and a standard or wireless Energy Hatch. The structure also accepts up to one UXV or higher Laser Target Hatch and one <ItemLink id="gtooc:thread_modifier_hatch" />.

</Column>

<Column gap="2" fullWidth={true}>

### Simulation and Incubation

* Supply a spawn egg, dimension data for the recipe's dimension, biomass, and either a diamond or netherite sword. The spawn egg and dimension data remain in the input bus. The base sword consumption chances are **0.15%** for diamond and **0.05%** for netherite. Consumption scales with the batch's parallel count.
* The diamond sword route uses **1,000 mB** of biomass and takes **400 ticks** before upgrades. The netherite sword route yields **5×** the listed drop amounts, uses **200 mB**, and takes **80 ticks**. JEI/EMI lists each mob's drops and chances.
* The GTO Incubator makes spawn eggs. For example, a cow spawn egg requires bones, raw beef, leather, biomass, and milk.

</Column>

<Column gap="2" fullWidth={true}>

### Infinity Catalyst

* The Certificate of Not Being a Noob Anymore is the GTCEu item `gtceu:nan_certificate`. An Extruder makes one certificate from **128 Neutronium Blocks**. The original recipe starts at **7 EU/t** and **2,147,483,647 ticks**.
* Install the certificate in the upgrade slot to switch to the **9 × 12 × 9** certificate structure. Select **2** under Structure Form in the preview. Extend the four sets of Naquadah Alloy Frames up the sides, wrap the existing roof edge with Computer Heat Vents and Fusion Glass, then build the two tiers of the roof. Install the Containment Field Generators in the center of the top tier. The base controller and hatch positions also serve the certificate structure.
* Completing the certificate structure unlocks Infinity Catalyst recipes. Once the current batch finishes, remove the certificate to form the base structure again. The outer frame and roof can stay in place.
* The Infinity Catalyst is reusable. The ordinary catalyst route yields **20×** the diamond sword drop amounts, uses **50 mB** of biomass, and takes **20 ticks** before upgrades.
* The Nether Star route requires **64** Nether Dimension Data and a Nether Star Block, with a **15%** base Nether Star drop chance. The Dragon Egg route requires **64** End Dimension Data and a Dragon Head for a guaranteed Dragon Egg.
* Each special route consumes **50 mB** of biomass and **50 mB** of sterilized biological culture medium per parallel. The 64 data items and the block or head are reusable.

</Column>

<Column gap="2" fullWidth={true}>

### Upgrade Slot

* The upgrade slot accepts only one Certificate of Not Being a Noob Anymore. Wait for the current batch to finish before inserting or removing it.
* **Base structure** · 64 parallels per thread, 100% power, 100% base duration.
* **Certificate** · The completed certificate structure provides 4,194,304 parallels per thread at 25% power and 10% base duration.
* The base structure handles one recipe per batch. The certificate structure supplies **128** base threads and allows one Thread Modifier Hatch to add **64** threads per ordinary Astral Array.
* Standard Energy Hatches and Wireless Energy Network Input Terminals follow the same power rules. Available power affects the recipe voltage tier and parallel count. The certificate upgrade affects power per parallel and minimum duration.
* In certificate mode, the batch shares the parallel budget across its recipes. Available inputs and output space limit the actual parallel count. Batch duration also depends on total energy and available input power.

</Column>

</Column>
