---
navigation:
  title: Super Parallel Hatch
  icon: gtooc:super_parallel_hatch
  parent: index.md
  position: 71
item_ids:
  - gtooc:super_parallel_hatch
---

# Super Parallel Hatch

<BlockImage id="gtooc:super_parallel_hatch" scale="4" />

<Column gap="15" fullWidth={true}>
<Column gap="2" fullWidth={true}>

### Manufacturing

* Research a MAX Parallel Control Hatch on a Data Module, then craft the hatch in a UIV Assembly Line. See JEI/EMI for the research and crafting recipes.

</Column>
<Column gap="2" fullWidth={true}>

### Installation and configuration

* Install it in a compatible multiblock's Parallel Control Hatch position. Multiple controllers can share the same hatch if their structure patterns allow it.
* Right-click the hatch to set the recipe parallel limit from **1 to 2,147,483,647**. A newly placed hatch starts at the maximum, and the world saves the configured value.
* Each connected controller uses the new limit when it next selects a recipe. Available inputs, output space, and the controller's own limits determine the actual batch size.
* A stack of 64 hatches can serve as the Adaptive Hatch Terminal's parallel template, supplying the maximum template value.
* The hatch design is from GTLAdditions.

</Column>
</Column>
