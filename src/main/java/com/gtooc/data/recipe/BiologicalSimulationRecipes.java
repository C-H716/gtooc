package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.Chance;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.data.GTSoundEntries;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.\u3164\u08ed\u08fc\u08fb;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.common.data.GTORecipeTypes;
import com.gtocore.common.data.machines.MultiBlockD;
import com.gtolib.\u3164\u08fe\u08eb\u08e8;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.machine.multiblock.BiologicalSimulationLaboratory;
import com.lowdragmc.lowdraglib.gui.texture.ProgressTexture.FillDirection;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.util.List;

public final class BiologicalSimulationRecipes {
    private static final List<Mob> MOBS = List.of(
            mob("blaze", Items.BLAZE_SPAWN_EGG, Level.NETHER, 7, drop(Items.BLAZE_ROD, 500)),
            mob("chicken", Items.CHICKEN_SPAWN_EGG, 2, drop(Items.CHICKEN, 7_500), drop(Items.FEATHER, 4_000), drop(Items.EGG, 1_000)),
            mob("cow", Items.COW_SPAWN_EGG, 2, drop(Items.BEEF, 7_500), drop(Items.LEATHER, 2_500)),
            mob("drowned", Items.DROWNED_SPAWN_EGG, 3, drop(Items.ROTTEN_FLESH, 7_500), drop(Items.COPPER_INGOT, 600)),
            mob("enderman", Items.ENDERMAN_SPAWN_EGG, Level.END, 6, drop(Items.ENDER_PEARL, 500)),
            mob("ghast", Items.GHAST_SPAWN_EGG, Level.NETHER, 7, drop(Items.GUNPOWDER, 6_000), drop(Items.GHAST_TEAR, 600)),
            mob("creeper", Items.CREEPER_SPAWN_EGG, 2, drop(Items.GUNPOWDER, 8_000)),
            mob("zombie", Items.ZOMBIE_SPAWN_EGG, 2, drop(Items.ROTTEN_FLESH, 7_500), drop(Items.IRON_INGOT, 600),
                    drop(Items.CARROT, 1_500), drop(Items.POTATO, 1_500)),
            mob("zombie_villager", Items.ZOMBIE_VILLAGER_SPAWN_EGG, 2, drop(Items.ROTTEN_FLESH, 7_500),
                    drop(Items.IRON_INGOT, 600), drop(Items.CARROT, 1_500), drop(Items.POTATO, 1_500)),
            mob("husk", Items.HUSK_SPAWN_EGG, 2, drop(Items.ROTTEN_FLESH, 7_500), drop(Items.IRON_INGOT, 600),
                    drop(Items.CARROT, 1_500), drop(Items.POTATO, 1_500)),
            mob("zombified_piglin", Items.ZOMBIFIED_PIGLIN_SPAWN_EGG, Level.NETHER, 3,
                    drop(Items.ROTTEN_FLESH, 7_500), drop(Items.GOLD_INGOT, 600), drop(Items.GOLD_NUGGET, 1_000)),
            mob("pig", Items.PIG_SPAWN_EGG, 2, drop(Items.PORKCHOP, 8_000)),
            mob("sheep", Items.SHEEP_SPAWN_EGG, 2, drop(Items.MUTTON, 8_000), drop(Items.WHITE_WOOL, 5_000)),
            mob("skeleton", Items.SKELETON_SPAWN_EGG, 2, drop(Items.BONE, 7_500), drop(Items.ARROW, 6_500)),
            mob("slime", Items.SLIME_SPAWN_EGG, 3, drop(Items.SLIME_BALL, 5_000)),
            mob("spider", Items.SPIDER_SPAWN_EGG, 2, drop(Items.STRING, 7_000), drop(Items.SPIDER_EYE, 2_000)),
            mob("vindicator", Items.VINDICATOR_SPAWN_EGG, 3, drop(Items.EMERALD, 1_000)),
            mob("witch", Items.WITCH_SPAWN_EGG, 3, drop(Items.STICK, 5_000), drop(Items.GUNPOWDER, 3_500), drop(Items.SUGAR, 3_500),
                    drop(Items.GLASS_BOTTLE, 3_500), drop(Items.REDSTONE, 600), drop(Items.GLOWSTONE_DUST, 600), drop(Items.SPIDER_EYE, 600)),
            mob("wither_skeleton", Items.WITHER_SKELETON_SPAWN_EGG, Level.NETHER, 8,
                    drop(Items.BONE, 7_500), drop(Items.COAL, 6_500), drop(Items.WITHER_SKELETON_SKULL, 500)),
            mob("rabbit", Items.RABBIT_SPAWN_EGG, 3, drop(Items.RABBIT, 7_000), drop(Items.RABBIT_HIDE, 1_000), drop(Items.RABBIT_FOOT, 500)),
            mob("donkey", Items.DONKEY_SPAWN_EGG, 2, drop(Items.LEATHER, 5_000)),
            mob("llama", Items.LLAMA_SPAWN_EGG, 2, drop(Items.LEATHER, 5_000)),
            mob("cat", Items.CAT_SPAWN_EGG, 2, drop(Items.STRING, 5_000)),
            mob("panda", Items.PANDA_SPAWN_EGG, 3, drop(Items.BAMBOO, 5_000)),
            mob("polar_bear", Items.POLAR_BEAR_SPAWN_EGG, 3, drop(Items.COD, 5_000), drop(Items.SALMON, 5_000)));

    private static GTRecipeType type;

    private BiologicalSimulationRecipes() {}

    static void registerType() {
        var recipeType = (\u3164\u08fe\u08eb\u08e8) GTOOCRecipeTypes.register(GtoocMod.id("biological_simulation"), 3, 7, 2, 0);
        // 维度数据在原生索引中按维度编码，查询物品与配方原料必须采用同一套转换。
        recipeType.\u3164\u08f5\u08e5\u08e6(\u3164\u08ed\u08fc\u08fb.\u3164\u08f5\u08f0\u08ed);
        recipeType.\u3164\u08ec\u08fe\u08fa(\u3164\u08ed\u08fc\u08fb.\u3164\u08e7\u08f0\u08e7);
        type = recipeType.setProgressBar(GuiTextures.PROGRESS_BAR_ARROW, FillDirection.LEFT_TO_RIGHT)
                .setSound(GTSoundEntries.ARC)
                .addDataInfo((recipe, info) -> {
                    if (requiresCertificate(recipe)) {
                        info.sentence(Component.translatable("gtooc.biological_simulation.needs_certificate"));
                    }
                });
    }

    public static GTRecipeType type() {
        return type;
    }

    public static void register() {
        registerController();
        registerCertificate();
        Item catalyst = GTOItems.INFINITY_CATALYST.get();
        for (Mob mob : MOBS) {
            registerSimulation(mob, Items.DIAMOND_SWORD, 1, 1, 15);
            registerSimulation(mob, Items.NETHERITE_SWORD, 2, 5, 5);
            registerSimulation(mob, catalyst, 3, 20, 0);
            registerSpawnEgg(mob);
        }
        GTOOCRecipeTypes.save(incubator("wandering_trader")
                .inputItems(Items.ROTTEN_FLESH, 4).inputItems(Items.LLAMA_SPAWN_EGG, 4)
                .inputItems(Items.DRAGON_BREATH, 4).inputItems(Items.ENCHANTED_GOLDEN_APPLE, 4)
                .inputItems(Items.LEAD, 4).outputItems(Items.WANDERING_TRADER_SPAWN_EGG));

        GTOOCRecipeTypes.save(special("nether_star", catalyst, Level.NETHER)
                .notConsumable(TagPrefix.block, GTMaterials.NetherStar)
                .chancedOutput(new ItemStack(Items.NETHER_STAR), Chance.of(1_500)));
        GTOOCRecipeTypes.save(special("dragon_egg", catalyst, Level.END)
                .notConsumable(Items.DRAGON_HEAD).outputItems(Items.DRAGON_EGG));
    }

    public static boolean requiresCertificate(GTRecipeDefinition recipe) {
        var catalyst = GTOItems.INFINITY_CATALYST.asStack();
        return recipe.itemInputs.ingredients().stream().anyMatch(ingredient -> ingredient.test(catalyst));
    }

    private static void registerCertificate() {
        // dev33 跳过 GTCEu 的杂项配方加载器，按原参数恢复证书的生存获取途径。
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("nan_certificate"), GTRecipeTypes.EXTRUDER_RECIPES)
                .inputItems(TagPrefix.block, GTMaterials.Neutronium, 64)
                .inputItems(TagPrefix.block, GTMaterials.Neutronium, 64)
                .outputItems(GTItems.NAN_CERTIFICATE)
                .addMaterialInfo(true)
                .EUt(GTValues.VA[GTValues.ULV]).duration(Integer.MAX_VALUE));
    }

    private static void registerController() {
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("equipment/" + BiologicalSimulationLaboratory.ID),
                GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(MultiBlockD.SLAUGHTERHOUSE, 32)
                .inputItems(GTMachines.WORLD_ACCELERATOR[GTValues.IV], 8)
                .inputItems(GTMachines.WORLD_ACCELERATOR[GTValues.LuV], 8)
                .inputItems(CustomTags.UV_CIRCUITS, 8)
                .inputItems(GTItems.FIELD_GENERATOR_ZPM, 4)
                .inputItems(GTItems.EMITTER_ZPM, 4)
                .inputItems(GTItems.SENSOR_ZPM, 4)
                .inputItems(GTItems.ROBOT_ARM_ZPM, 4)
                .inputItems(GTItems.CONVEYOR_MODULE_ZPM, 4)
                .inputFluids(GTMaterials.Americium, 2_304)
                .outputItems(GTOOCMachines.biologicalSimulationLaboratoryDefinition())
                .EUt(GTValues.VA[GTValues.ZPM]).duration(1_200));
    }

    private static void registerSimulation(Mob mob, Item tool, int variant, int factor, int inputChance) {
        var builder = new GTRecipeBuilder(GtoocMod.id(mob.id + "_" + variant), type)
                .notConsumable(mob.egg)
                .notConsumable(dimensionData(mob.dimension, 1))
                .inputFluids(GTMaterials.Biomass, 1_000 / factor)
                .EUt(GTValues.VA[mob.tier]).duration(400 / factor);
        if (inputChance == 0) {
            builder.notConsumable(tool);
        } else {
            builder.chancedInput(new ItemStack(tool), Chance.of(inputChance));
        }
        for (Drop drop : mob.drops) {
            builder.chancedOutput(new ItemStack(drop.item, 2 * factor), Chance.of(drop.chance));
        }
        GTOOCRecipeTypes.save(builder);
    }

    private static void registerSpawnEgg(Mob mob) {
        var builder = incubator(mob.id).outputItems(mob.egg);
        if (mob.egg == Items.WITCH_SPAWN_EGG) {
            builder.inputItems(Items.REDSTONE, 4).inputItems(Items.GLOWSTONE_DUST, 4)
                    .inputItems(Items.SUGAR, 4).inputItems(Items.GLASS_BOTTLE, 4);
        } else {
            for (int i = 0; i < Math.min(4, mob.drops.size()); i++) {
                Item item = mob.drops.get(i).item;
                if (item != Items.BONE || i > 0) builder.inputItems(item, 4);
            }
        }
        int circuit = switch (mob.id) {
            case "cat", "zombie", "donkey", "creeper" -> 1;
            case "zombie_villager", "llama" -> 2;
            case "husk" -> 3;
            default -> 0;
        };
        if (circuit > 0) builder.circuitMeta(circuit);
        GTOOCRecipeTypes.save(builder);
    }

    private static GTRecipeBuilder incubator(String mob) {
        return new GTRecipeBuilder(GtoocMod.id("incubation/" + mob + "_spawn_egg"), GTORecipeTypes.INCUBATOR_RECIPES)
                .inputItems(Items.BONE, 4)
                .inputFluids(GTMaterials.Biomass, 1_000).inputFluids(GTMaterials.Milk, 1_000)
                .EUt(GTValues.VA[GTValues.HV]).duration(1_200);
    }

    private static GTRecipeBuilder special(String name, Item catalyst, ResourceKey<Level> dimension) {
        return new GTRecipeBuilder(GtoocMod.id(name), type)
                .notConsumable(dimensionData(dimension, 64)).notConsumable(catalyst)
                .inputFluids(GTMaterials.Biomass, 50).inputFluids(GTOMaterials.BiohmediumSterilized, 50)
                .EUt(GTValues.VA[GTValues.UV]).duration(100);
    }

    private static ItemStack dimensionData(ResourceKey<Level> dimension, int count) {
        return GTOItems.DIMENSION_DATA.get().\u3164\u08f5\u08f0\u08ed(dimension).copyWithCount(count);
    }

    private static Mob mob(String id, Item egg, int tier, Drop... drops) {
        return mob(id, egg, Level.OVERWORLD, tier, drops);
    }

    private static Mob mob(String id, Item egg, ResourceKey<Level> dimension, int tier, Drop... drops) {
        return new Mob(id, egg, dimension, tier, List.of(drops));
    }

    private static Drop drop(Item item, int chance) {
        return new Drop(item, chance);
    }

    private record Drop(Item item, int chance) {}

    private record Mob(String id, Item egg, ResourceKey<Level> dimension, int tier, List<Drop> drops) {}
}
