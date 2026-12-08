---
navigation:
  title: 自适配加速仓
  icon: gtooc:adaptive_accelerate_hatch
  parent: index.md
  position: 50
item_ids:
  - gtooc:adaptive_accelerate_hatch
---

# 自适配加速仓

<BlockImage id="gtooc:adaptive_accelerate_hatch" scale="4" />

将本仓放入兼容的电力多方块部件位置，并绑定到 <ItemLink id="gtooc:adaptive_hatch_terminal" />。本仓按终端加速模板表示的数值缩短后续配方耗时。模板需要 16 个同类加速仓。

基础耗时百分比为 `52 − 2 × 模板等级`。配方等级高于模板等级时，每高一级增加 20 个百分点，最终耗时至少为 1 tick。自适配仓不能在控制器之间共享。
