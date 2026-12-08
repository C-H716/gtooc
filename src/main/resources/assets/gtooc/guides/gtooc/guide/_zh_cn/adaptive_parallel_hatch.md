---
navigation:
  title: 自适配并行控制仓
  icon: gtooc:adaptive_parallel_hatch
  parent: index.md
  position: 20
item_ids:
  - gtooc:adaptive_parallel_hatch
---

# 自适配并行控制仓

<BlockImage id="gtooc:adaptive_parallel_hatch" scale="4" />

将本仓放入兼容的多方块部件位置，并绑定到 <ItemLink id="gtooc:adaptive_hatch_terminal" />。并行上限取自终端的并行模板。模板需要 64 个同类并行仓；绑定无效或缺失时不会提供并行容量。

自适配仓不能在多方块控制器之间共享。系统会定期检查终端地址，不会为解析地址强制加载未加载的区块。
