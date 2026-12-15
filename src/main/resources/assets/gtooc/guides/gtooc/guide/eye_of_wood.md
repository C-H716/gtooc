---
navigation:
  title: Eye of Wood
  icon: gtooc:eye_of_wood
  parent: index.md
  position: 140
item_ids:
  - gtooc:eye_of_wood
---

# Eye of Wood

<BlockImage id="gtooc:eye_of_wood" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Construction

* Assemble the controller in an LV Assembler using four brick blocks, four planks, an enchanted golden apple, 64 LV emitters, 64 LV field generators, 64 LV circuits, and an integrated circuit set to 17.
* Build the **33 × 33 × 33** structure shown in JEI/EMI. Its layout is ported from Twist Space Technology.
* Install at least one item input bus, item output bus, fluid input hatch, and fluid output hatch in bronze brick casing positions. The machine requires no energy hatch.
* The remaining structure uses lapis blocks, bookshelves, bricks, chiseled stone bricks, and planks.
* Operates only in the Overworld and GTOCore's Void and Superflat dimensions. In other dimensions, recipes do not start and fluids are not collected; completed outputs can still be exported.

</Column>

<Column gap="2" fullWidth={true}>

### Water, lava and success chance

* While formed, the controller collects water and lava from its input hatches every 20 ticks, including while disabled or running. Each internal reserve holds up to **2,147,483,647 mB**; excess remains in the input.
* Each run uses all currently stored water and lava and takes **1,200 ticks**. Material collected during a run is retained for the next one.
* The highest success chance is **75%**, reached with **256,000 mB each** of water and lava. The machine displays its current reserves and chance.
* Let `dW` and `dL` be the absolute difference between each stored amount and 256,000, divided by 1,000 and rounded down. If either is at least 256, the chance is **0.01%**. Otherwise it is `floor(7500 - 7499 × (1 - S^(-dW-dL))) / 10000`, where `S = 2,000,000,000^(1/256)`.

</Column>

<Column gap="2" fullWidth={true}>

### Outputs

* A successful run makes **eight weighted draws** from GTOCore's built-in Overworld mineral pool. Each draw yields the corresponding dust, available ore byproducts, and available gem grades.
* A failed run yields steam equal to **36,000 mB × the integer success chance** on a 10,000-point scale, up to **270,000,000 mB**.
* Completed outputs wait in the controller when a hatch is full and transfer as space becomes available. The next run waits until the previous output has been exported.
* Use a screwdriver on the controller to toggle the animated model at the center of the structure.

</Column>

</Column>
