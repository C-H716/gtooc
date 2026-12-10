---
navigation:
  title: 星域勘采枢纽
  icon: gtooc:stellar_prospecting_nexus
  parent: index.md
  position: 90
item_ids:
  - gtooc:stellar_prospecting_nexus
---

# 星域勘采枢纽

<BlockImage id="gtooc:stellar_prospecting_nexus" scale="4" />

<Column gap="15" fullWidth={true}>

<Column gap="2" fullWidth={true}>

### 结构与挂载

* 按 JEI/EMI 中的 **3 × 5 × 5** 结构预览搭建，并将模块安装到标准太空电梯的资源采集位置。
* 结构支持自动配方端口、最多 **2 个能源仓**、最多 **1 个激光输入仓**，以及一个可选的 <ItemLink id="gtooc:thread_modifier_hatch" />。能源仓或激光输入仓至少安装其一。

</Column>

<Column gap="2" fullWidth={true}>

### 电梯供电与并行

* 连接的标准电梯必须已成型、部件数不少于 **8**，并安装 I 级或更高电力模块；否则模块没有并行预算。
* 电力模块 I–V 级分别提供 **1、8、64、512 和 4,096** 次并行。

</Column>

<Column gap="2" fullWidth={true}>

### 配方线程与资源处理

* 模块提供 **32 条基础线程**。线程修正仓内每个普通星阵增加 **64 条线程**；结构最多安装一个线程修正仓。
* 资源配方并行受电梯预算及配方输入、输出容量限制。模块在并行与超频之间分配可用电压，确保配方总功率不超过该电压。

</Column>

</Column>
