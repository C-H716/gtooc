# dev33 电压与结构方块映射

适用于 GTO 0.6.0-dev33、Minecraft 1.20.1、GTOCore / GTOLib 26.11.10 和 GTCEu GTO 26.11.26。

## 电压、机壳与耐压玻璃

`V` 为档位额定电压，`VA` 为配方常用功率，单位均为 EU/t。机壳的标称档位对应板材系列。判断实际取得阶段时，以配方机器、供电、原料、研究和环境前置中的最高门槛为准。

| 档位 | `V` | `VA` | GTCEu 普通机壳 ID | 主板材 | GTOCore `GLASSMAP` 对应玻璃 ID |
| --- | ---: | ---: | --- | --- | --- |
| ULV | 8 | 7 | `gtceu:ulv_machine_casing` | 锻铁 `WroughtIron` | — |
| LV | 32 | 30 | `gtceu:lv_machine_casing` | 钢 `Steel` | — |
| MV | 128 | 120 | `gtceu:mv_machine_casing` | 铝 `Aluminium` | `gtceu:tempered_glass` |
| HV | 512 | 480 | `gtceu:hv_machine_casing` | 不锈钢 `StainlessSteel` | `gtocore:borosilicate_glass` |
| EV | 2,048 | 1,920 | `gtceu:ev_machine_casing` | 钛 `Titanium` | `gtocore:titanium_borosilicate_glass` |
| IV | 8,192 | 7,680 | `gtceu:iv_machine_casing` | 钨钢 `TungstenSteel` | `gtocore:tungsten_borosilicate_glass` |
| LuV | 32,768 | 30,720 | `gtceu:luv_machine_casing` | 铑镀钯 `RhodiumPlatedPalladium` | `gtocore:hsss_borosilicate_glass` |
| ZPM | 131,072 | 122,880 | `gtceu:zpm_machine_casing` | 硅岩合金 `NaquadahAlloy` | `gtocore:naquadah_borosilicate_glass` |
| UV | 524,288 | 491,520 | `gtceu:uv_machine_casing` | 锿 `Darmstadtium` | `gtocore:tritanium_borosilicate_glass` |
| UHV | 2,097,152 | 1,966,080 | `gtceu:uhv_machine_casing` | 中子素 `Neutronium` | `gtocore:amprosium_borosilicate_glass` |
| UEV | 8,388,608 | 7,864,320 | `gtceu:uev_machine_casing` | 量子合金 `Quantanium` | `gtocore:enderium_borosilicate_glass` |
| UIV | 33,554,432 | 31,457,280 | `gtceu:uiv_machine_casing` | 精金 `Adamantium` | `gtocore:taranium_borosilicate_glass` |
| UXV | 134,217,728 | 125,829,120 | `gtceu:uxv_machine_casing` | 振金 `Vibranium` | `gtocore:quarks_borosilicate_glass` |
| OpV | 536,870,912 | 503,316,480 | `gtceu:opv_machine_casing` | 龙金属 `Draconium` | `gtocore:draconium_borosilicate_glass` |
| MAX | 2,147,483,648 | 2,013,265,920 | `gtceu:max_machine_casing` | 混沌无尽合金 `ChaosInfinityAlloy` | `gtocore:cosmic_neutronium_borosilicate_glass` |

- 普通机壳为 `GTBlocks.MACHINE_CASING_*`。dev33 的激光焊接配方用八张同档板，配方功率为 16 EU/t。成品的取得阶段主要由板材决定。机器外壳为 `GTMachines.HULL[tier]`，ID 格式为 `gtceu:<tier>_machine_hull`，组装还需要相应线缆及塑料。
- `BlockMap.GLASSMAP` 记录结构用的标称耐压档。基础硼硅玻璃登记在 HV，合金炉配方为 30 EU/t。EV 至 MAX 的强化硼硅玻璃由流体固化器使用一块基础硼硅玻璃和 1,152 mB 对应材料，在表列 `VA` 下制作。
- `BlockMap.CALMAP` 提供 LV 至 MAX 的 `gtocore:component_assembly_line_casing_<tier>`。`INTEGRALFRAMEWORKMAP` 提供 ULV 至 MAX 的 `gtocore:integral_framework_<tier>`。ID 中的档位小写。密封机壳索引 `BlockMap.HERMETIC_CASING` 覆盖 ULV 至 OpV，ULV 和 UEV 至 OpV 由 GTOCore 扩充。

## 常用加热线圈

GTCEu GTO 的组装配方使用八根对应材料的二倍导线，并采用其配方档位的 `VA`。线圈的热等级由 `HEATING_COILS` 单独登记。

| 组装配方电压 | 线圈方块 ID |
| --- | --- |
| LV | `gtceu:cupronickel_coil_block` |
| MV | `gtceu:kanthal_coil_block` |
| HV | `gtceu:nichrome_coil_block` |
| EV | `gtceu:rtm_alloy_coil_block` |
| IV | `gtceu:hssg_coil_block` |
| LuV | `gtceu:naquadah_coil_block` |
| ZPM | `gtceu:trinium_coil_block` |
| UV | `gtceu:tritanium_coil_block` |

## 超净水生成器选材

控制器的配方档位为 UXV。以下是大面积结构与最高阶段用料的取得依据。

| 蓝图符号 | 方块 ID | 配方与取得依据 |
| --- | --- | --- |
| `A` | `gtocore:sterile_water_plant_casing` | 120 EU/t 组装。浅青色无菌水处理机械方块，用于管桥、立柱和外环色带 |
| `R` | `gtocore:reinforced_sterile_water_plant_casing` | 30 EU/t 组装。以无菌水处理机械方块为前置，构成银灰色底盘和外环框架 |
| `W`、`I` | `gtceu:white_lamp`、`gtceu:light_blue_lamp` | 7 EU/t 组装。白色灯用于塔芯和管桥，淡蓝色灯用于外围立柱 |
| `Q` | `gtocore:coolant_pip_casing` | 16 EU/t 组装。7050 铝合金框架、5A06 铝合金板和大型铝流体管，合金材料链最高到 EV |
| `G` | `gtocore:enderium_borosilicate_glass` | 7,864,320 EU/t 流体固化。基础硼硅玻璃和 1,152 mB 末影合金 |
| `V` | `gtocore:taranium_borosilicate_glass` | 31,457,280 EU/t 流体固化。基础硼硅玻璃和 1,152 mB 塔兰金属 |
| `D` | `gtocore:omni_purpose_infinity_fused_glass` | 491,520 EU/t 物理气相沉积。使用塔兰硼硅玻璃和 UXV 恒星锻炉产出的夸克胶子等离子体 |
| `B` | `gtocore:quark_exclusion_casing` | 7,680 EU/t 组装。夸克胶子等离子体的取得阶段为 UXV |

夸克管道的装配与研究功率分别为 UEV 和 UIV，重夸克简并态物质来自 UXV 恒星锻炉。冷却液管道机壳用于净化舱内的管线，末级净化舱沿用原生结构的三轴布置。

## 维护

更新方块表时核对目标 JAR 内的 `GTValues`、`GTBlocks`、`BlockMap` 和配方。现有条目依据 GTCEu GTO 的 `MachineRecipeLoader`，以及 GTOCore dev33 的 `MachineRecipe`、`GlassRecipe`、`AssemblerA` 和 `StellarForge`。GTOCore 源码快照对应 `1bd24fd111ea45be837c1f3062f8485cd9bfd44f`。

使用 JDK 21 在仓库根目录运行 `java scripts/GenerateUltrapureWaterBlueprint.java`，可重新生成超净水生成器的固定压缩蓝图。常规 Gradle 构建从资源目录打包蓝图。 [生成脚本](scripts/GenerateUltrapureWaterBlueprint.java) · [符号绑定](src/main/java/com/gtooc/common/machine/multiblock/UltrapureWaterGeneratorStructure.java)
