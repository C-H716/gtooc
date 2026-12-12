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
* Use the **11 × 23 × 11** structure preview in JEI/EMI. Fit item input and output buses, fluid inputs carrying both fuels, and one Dynamo Hatch in Tesla Base Casing positions. Leave room to access the controller.
* The structure is ported from Twist Space Technology. Its Tesla textures come from Modernity-GTNH.
* Use Tesla Base Casings and IV Tesla Primary Windings in the base, Tesla Toroid Casings for the rings and crown, and **17 Tesla Secondary Windings** for the central conductor.
* Make Tesla Base Casings and Tesla Toroid Casings in an LV Assembler, Tesla Secondary Windings in an MV Assembler, and IV Tesla Primary Windings in an IV Assembler.

</Column>

<Column gap="2" fullWidth={true}>

### Operating modes

* Right-click the controller and open the **Machine Mode** page. Select **Generate**, **Install Rods**, or **Remove Rods**. A running cycle completes before the spire transfers any rods.
* Load standard EV, IV, or LuV Lightning Rods through an item input bus in Install Rods mode. Tiers may be mixed, up to **512** rods in total.
* The controller's main page updates the installed count, fuel per strike, and cycle average output. Rods waiting in the input bus are not included. The cycle average is the energy per strike divided by 256 ticks; actual output also depends on operating conditions and the dynamo hatch.
* In Remove Rods mode, the spire returns rods at their original tiers to item output buses as space becomes available once the internal energy buffer is empty. Dismantling the controller clears the installed rods and stored energy.

</Column>

<Column gap="2" fullWidth={true}>

### Fuel and power

* Supply **128 mB liquid nitrogen** and **72 mB molten iron per installed rod** for each **256-tick** cycle. The spire draws the indicated amounts from stocked input hatches and can run in clear weather.
* Each strike yields **28 million, 112 million, or 448 million EU** per EV, IV, or LuV rod, respectively. Mixed tiers add together; 512 rods of one tier yield an average of **56 million, 224 million, or 896 million EU/t**, respectively.
* The spire buffers up to ten strikes. Transfer is limited by the hatch's voltage, amperage, and remaining capacity. Choose a hatch capable of handling the generated power.
* When the buffer cannot hold one full strike, the next cycle waits before consuming any fuel.
* Use wire cutters on the controller to toggle the sparks and sound at the top of the tower.

</Column>

</Column>
