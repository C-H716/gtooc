---
navigation:
  title: 无线电网终端
  icon: gtooc:wireless_energy_network_input_terminal
  parent: index.md
  position: 77
item_ids:
  - gtooc:wireless_energy_network_input_terminal
  - gtooc:wireless_energy_network_output_terminal
---

# 无线电网终端

<Row>
  <BlockImage id="gtooc:wireless_energy_network_input_terminal" scale="4" />
  <BlockImage id="gtooc:wireless_energy_network_output_terminal" scale="4" />
</Row>

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### 制造

* 使用数据模块研究对应方向的 MAX 级 16,777,216 A 无线激光仓，在超时空装配线制造终端。两条配方均可在 JEI/EMI 查看。

</Column>

<Column gap="2" fullWidth={true}>

### 电网绑定

* 放置时自动绑定放置者的无线电网。手持闪存右键可绑定自己的电网，左键可解除绑定。
* 终端已有绑定时，只有所有者、同队玩家或管理员可以修改绑定。

</Column>

<Column gap="2" fullWidth={true}>

### 多方块能量传输

* 输入终端安装在能源仓或激光靶仓仓位，从绑定电网取电。输出终端安装在动力仓或激光源仓仓位，将控制器产生的 EU 送入绑定电网。
* 两种终端的额定电压均为 2,147,483,648 V，额定电流均为 67,108,864 A。实际传输受无线电网供给和当前维度规则影响，每个终端均有内部 EU 缓冲。
* 终端在所连接的多方块控制器与无线电网之间传输能量。每个终端仅供一个控制器使用。

</Column>

</Column>
