---
navigation:
  title: Wireless Energy Network Terminals
  icon: gtooc:wireless_energy_network_input_terminal
  parent: index.md
  position: 77
item_ids:
  - gtooc:wireless_energy_network_input_terminal
  - gtooc:wireless_energy_network_output_terminal
---

# Wireless Energy Network Terminals

<Row>
  <BlockImage id="gtooc:wireless_energy_network_input_terminal" scale="4" />
  <BlockImage id="gtooc:wireless_energy_network_output_terminal" scale="4" />
</Row>

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### Fabrication

* Research the matching MAX-tier 16,777,216 A wireless laser hatch with a Data Module. Fabricate the terminal in the Suprachronal Assembly Line. JEI/EMI lists both recipes.

</Column>

<Column gap="2" fullWidth={true}>

### Grid binding

* Placing a terminal links it to the placing player's wireless grid. Right-click with a Data Stick to link your grid, or left-click with it to unlink.
* While the terminal is linked, the owner, their teammates and administrators can change its binding.

</Column>

<Column gap="2" fullWidth={true}>

### Multiblock energy transfer

* The input terminal fits Energy Hatch or Laser Target Hatch positions and draws EU from the linked grid. The output terminal fits Dynamo Hatch or Laser Source Hatch positions and returns generated EU to the linked grid.
* Both terminals are rated at 2,147,483,648 V and 67,108,864 A. Actual transfer depends on grid supply and the rules for the current dimension. Each terminal has an internal EU buffer.
* The terminals exchange energy with their multiblock controller and the wireless grid. One controller uses each terminal.

</Column>

</Column>
