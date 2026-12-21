---
navigation:
  title: Matrix Cleanroom
  icon: gtooc:matrix_cleanroom
  parent: index.md
  position: 150
item_ids:
  - gtooc:matrix_cleanroom
---

# Matrix Cleanroom

<BlockImage id="gtooc:matrix_cleanroom" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Construction

* This structure and its operating rules are adapted from Twist Space Technology's `TST_CleanRoom`.
* Craft the controller from a standard Cleanroom, tin cables, LV coils, an LV circuit, an LV Electric Pump, and Lubricant buckets. See JEI/EMI for the arrangement.
* Adjust width, depth, and height in the JEI/EMI structure preview, and place the controller at the center of the ceiling.
* Outside width and depth are each **3–63 blocks**, and height is **4–64 blocks**. The floor may be rectangular; for an even dimension the controller occupies one of the two central positions.
* Build the ceiling edge, walls, and floor from Plascrete. Fill the interior of the ceiling with one filter casing type except at the controller: **Filter Casing** provides a Cleanroom, **Sterilizing Filter Casing** provides a Sterile Cleanroom, and **Law Filter Casing** provides an Absolute Cleanroom. Do not mix types. Use at least **20 Plascrete**.
* Cleanroom Glass, EV and higher reinforced borosilicate glass, elevator blocks, doors, energy, item and fluid I/O hatches, machine hulls, and diodes may replace part of the shell. Doors are only allowed in non-corner wall positions. The default replacement limit is **30%**, adjustable with `matrixCleanroomReplacementPercentage`; the percentage is rounded down to an integer. Add other blocks through the `gtooc:matrix_cleanroom_replacements` block tag.

</Column>

<Column gap="2" fullWidth={true}>

### Cleanroom conditions

* Install and power an Energy Input Hatch. The controller consumes **10 EU/t** while operating and restores cleanliness to **100%** every **20 ticks**.
* Machines inside are bound to the cleanroom tier selected by the ceiling filter casing. Disabling the machine or running out of power clears cleanliness; an invalid structure releases the bindings. A door panel that is not parallel to the wall reduces cleanliness by 2% during a structure check, such as when a correctly installed door is open.
* The controller periodically checks the structure and machines inside. Each side emits a redstone signal from 1 to 15 according to cleanliness.

</Column>

<Column gap="2" fullWidth={true}>

### Item and fluid transfers

* Items from input buses go to the first item output bus. Fluid input and output hatches are paired in position order. Transfers run once per cycle.
* Contents that cannot be transferred stay in the input. Extracted remainders go to the original output hatch when possible, or another output hatch of the same type if the original is absent. Breaking the controller preserves the remainder in its item.
* Inputs and outputs on the same ME network do not transfer to each other. Machine hulls and diodes can connect through the walls.

</Column>

</Column>
