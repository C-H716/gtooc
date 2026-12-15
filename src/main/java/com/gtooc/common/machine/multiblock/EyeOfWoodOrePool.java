/*
 * 矿物处理规则参考 Twist Space Technology 的 TST_EyeOfWood，适用 GPL-3.0。
 */
package com.gtooc.common.machine.multiblock;

import appeng.api.stacks.AEItemKey;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.properties.PropertyKey;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.content.ContentList;
import com.gregtechceu.gtceu.api.recipe.content.KeyIngredient;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gtocore.common.data.GTOOres;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Random;

final class EyeOfWoodOrePool {
    private static final int DRAWS = 8;

    private EyeOfWoodOrePool() {}

    static List<WeightedMaterial> overworldMaterials() {
        var source = GTOOres.ALL_ORES.get(Level.OVERWORLD);
        if (source == null || source.isEmpty()) return List.of();
        var materials = new ArrayList<WeightedMaterial>();
        for (var entry : source.reference2IntEntrySet()) {
            Material material = entry.getKey();
            if (material != null && entry.getIntValue() > 0 && hasOutput(material)) {
                materials.add(new WeightedMaterial(material, entry.getIntValue()));
            }
        }
        // 稳定排序使已保存的随机种子在重启后对应同一批矿物。
        materials.sort(Comparator.comparing(entry -> entry.material().getModid() + ":" + entry.material().getName()));
        return materials;
    }

    static ContentList roll(List<WeightedMaterial> pool, Random random) {
        long totalWeight = 0;
        for (var entry : pool) totalWeight += entry.weight();
        var outputs = new LinkedHashMap<AEItemKey, Long>();
        for (int i = 0; i < DRAWS; i++) {
            long target = random.nextLong(totalWeight);
            for (var entry : pool) {
                if (target < entry.weight()) {
                    addMaterial(outputs, entry.material());
                    break;
                }
                target -= entry.weight();
            }
        }
        var result = new ContentList.Builder(outputs.size());
        outputs.forEach((key, amount) -> result.add(KeyIngredient.exact(key), amount));
        return result.build();
    }

    private static boolean hasOutput(Material material) {
        return !ChemicalHelper.get(TagPrefix.dust, material).isEmpty()
                || !ChemicalHelper.get(TagPrefix.gem, material).isEmpty();
    }

    private static void addMaterial(LinkedHashMap<AEItemKey, Long> outputs, Material material) {
        var ore = material.getProperty(PropertyKey.ORE);
        List<Material> byproducts = ore == null ? List.of() : ore.getOreByProducts();
        add(outputs, TagPrefix.dust, material, byproducts.isEmpty() ? 128 : 64);
        if (byproducts.size() == 1) {
            add(outputs, TagPrefix.dust, byproducts.getFirst(), 48);
        } else {
            for (Material byproduct : byproducts) {
                if (byproduct != GTMaterials.Stone && byproduct != GTMaterials.Netherrack && byproduct != GTMaterials.Endstone) {
                    add(outputs, TagPrefix.dust, byproduct, 32);
                }
            }
        }
        if (!ChemicalHelper.get(TagPrefix.gemExquisite, material).isEmpty()) {
            add(outputs, TagPrefix.gemExquisite, material, 16);
            add(outputs, TagPrefix.gemFlawless, material, 32);
            add(outputs, TagPrefix.gem, material, 32);
        } else {
            add(outputs, TagPrefix.gem, material, 64);
        }
    }

    private static void add(LinkedHashMap<AEItemKey, Long> outputs, TagPrefix prefix, Material material, int amount) {
        if (material == null) return;
        ItemStack stack = ChemicalHelper.get(prefix, material);
        if (!stack.isEmpty()) outputs.merge(AEItemKey.of(stack), (long) amount, Long::sum);
    }

    record WeightedMaterial(Material material, int weight) {}
}
