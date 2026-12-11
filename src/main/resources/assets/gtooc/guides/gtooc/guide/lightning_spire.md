---
navigation:
  title: Lightning Spire
  icon: gtooc:lightning_spire
  parent: index.md
  position: 130
item_ids:
  - gtooc:lightning_spire
---

# Lightning Spire

<BlockImage id="gtooc:lightning_spire" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Construction

* Craft the controller in an IV Assembler using Tesla Base Casings, an EV Lightning Rod, EV components, and IV circuits.
* Use the **11 × 23 × 11** structure preview in JEI/EMI. Fit item input and output buses, fluid inputs carrying both fuels, and one **EV or IV Dynamo Hatch** in Tesla Base Casing positions. Leave room to access the controller.
* The structure is ported from Twist Space Technology. Its Tesla textures come from Modernity-GTNH.
* Use Tesla Base Casings and IV Tesla Primary Windings in the base, Tesla Toroid Casings for the rings and crown, and **17 Tesla Secondary Windings** for the central conductor.
* Make Tesla Base Casings and Tesla Toroid Casings in an LV Assembler, Tesla Secondary Windings in an MV Assembler, and IV Tesla Primary Windings in an IV Assembler.

</Column>

<Column gap="2" fullWidth={true}>

### Operating modes

* Right-click the controller and open the **Machine Mode** page. Select **Generate**, **Install Rods**, or **Remove Rods**. A running cycle completes before the spire transfers any rods.
* Load standard EV Lightning Rods through an item input bus in Install Rods mode. The controller holds up to **16** rods.
* The Lightning Rods node on the controller's main page shows the installed count. Rods waiting in the input bus are not included.
* In Remove Rods mode, the spire returns rods to item output buses as space becomes available once the internal energy buffer is empty. Dismantling the controller clears the installed rods and stored energy.

</Column>

<Column gap="2" fullWidth={true}>

### Fuel and power

* Supply **128 mB liquid nitrogen** and **72 mB molten iron per installed rod** for each **256-tick** cycle. The spire draws the indicated amounts from stocked input hatches and can run in clear weather.
* A strike provides **131,072 EU per rod**. At 16 rods, a cycle provides **2,097,152 EU**, equivalent to **8,192 EU/t** over its duration.
* The spire buffers up to ten strikes. Transfer follows the hatch's power rating up to the spire's limit of **8,192 EU/t**. A standard EV Dynamo Hatch receives up to **4,096 EU/t**, while a 4 A EV or standard IV hatch can receive **8,192 EU/t**.
* When the buffer cannot hold one full strike, the next cycle waits before consuming any fuel.
* Use wire cutters on the controller to toggle the sparks and sound at the top of the tower.

</Column>

</Column>
