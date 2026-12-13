---
navigation:
  title: 自适配整体框架
  icon: gtooc:adaptive_integral_framework
  parent: index.md
  position: 59
item_ids:
  - gtooc:adaptive_integral_framework
---

# 自适配整体框架

<BlockImage id="gtooc:adaptive_integral_framework" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### 放置

* 将本方块放置在接受任意 GTOCore 整体框架等级的结构位置。
* 在终端模板槽放入 **16** 个同档 GTOCore 原生整体框架，所有绑定的自适配整体框架均读取该模板的等级。
* 模板数量不足、未绑定或终端离线时提供 ULV 等级。同一结构内的所有整体框架位置必须提供相同等级。

</Column>

<Column gap="2" fullWidth={true}>

### 制作

* 在 LuV 组装机中使用整体框架（LuV）、LuV 无线能源输入仓、LuV 机器外壳、4 个 LuV 传感器、4 个 LuV 电路与 576 mB 突变活性焊料制造。

</Column>

<Column gap="2" fullWidth={true}>

### 绑定

* 使用绑定闪存将本方块绑定到 <ItemLink id="gtooc:adaptive_hatch_terminal" />。
* 本方块不能在多个多方块控制器之间共享。
* 终端模板变化后，已绑定的方块会请求结构检查，使控制器读取新等级。终端所在区块必须保持加载。

</Column>

</Column>
