package com.gtooc.common.item.pattern;

import appeng.api.crafting.PatternDetailsHelper;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.ContentList;
import com.gregtechceu.gtceu.api.recipe.content.KeyIngredient;
import com.gregtechceu.gtceu.api.recipe.extension.RecipeExtension;
import com.gregtechceu.gtceu.api.transfer.key.Keys;
import com.gregtechceu.gtceu.common.item.IntCircuitBehaviour;
import com.hepdd.gtmthings.common.item.VirtualProviderData;
import com.hepdd.gtmthings.data.CustomItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

final class PatternGeneratorRecipes {
    static final String ENCODER_NAME_TAG = "gtoxht:encoder_name";
    private static final int MAX_PATTERN_INPUTS = 81;
    static final int MAX_PATTERN_OUTPUTS = 27;

    private PatternGeneratorRecipes() {}

    record Entry(GTRecipeDefinition recipe, int circuit, List<PatternGeneratorFilter.Material> inputs,
                 List<PatternGeneratorFilter.Material> outputs, List<GenericStack> encodedInputs,
                 List<GenericStack> encodedOutputs) {
        String id() { return recipe.id.toString(); }

        boolean canEncode() {
            return !encodedInputs.isEmpty() && encodedInputs.size() <= MAX_PATTERN_INPUTS && !encodedOutputs.isEmpty();
        }

        List<GenericStack> selectableOutputs() {
            return mergeOutputs(null);
        }

        List<GenericStack> patternOutputs(PatternGeneratorSettings settings) {
            var selected = settings.recipeOutputs.get(id());
            if (selected != null) return mergeOutputs(selected);
            if (!settings.clearByproducts || encodedOutputs.size() < 2) return encodedOutputs;
            return mergeOutputs(Set.of(encodedOutputs.getFirst().what()));
        }

        private List<GenericStack> mergeOutputs(Set<AEKey> selected) {
            var merged = new LinkedHashMap<AEKey, GenericStack>();
            for (var stack : encodedOutputs) {
                if (selected == null || selected.contains(stack.what())) {
                    merged.merge(stack.what(), stack, GenericStack::sum);
                }
            }
            return List.copyOf(merged.values());
        }

        boolean matches(PatternGeneratorSettings settings) {
            return (settings.clearByproducts || encodedOutputs.size() <= MAX_PATTERN_OUTPUTS
                    || settings.recipeOutputs.containsKey(id()))
                    && PatternGeneratorFilter.matchesCircuit(settings.circuit, circuit)
                    && settings.allowsGhosts(inputs, true) && settings.allowsGhosts(outputs, false)
                    && PatternGeneratorFilter.allows(inputs, PatternGeneratorFilter.keywords(settings.inputWhite),
                            settings.inputNamedItems, settings.inputNamedFluids, Set.of())
                    && PatternGeneratorFilter.allows(outputs, PatternGeneratorFilter.keywords(settings.outputWhite),
                            settings.outputNamedItems, settings.outputNamedFluids, Set.of());
        }
    }

    static List<GTRecipeType> machineTypes(ItemStack machine) {
        if (!(machine.getItem() instanceof MetaMachineItem item)) return List.of();
        GTRecipeType[] types = item.getDefinition().getRecipeTypes();
        return types == null ? List.of()
                : Arrays.stream(types).filter(type -> type != null && type.registryName != null).distinct().toList();
    }

    static String typeTranslation(GTRecipeType type) {
        return type.registryName.toLanguageKey();
    }

    static String voltageTier(GTRecipeDefinition recipe) {
        return GTValues.VN[Math.max(0, Math.min(GTValues.VN.length - 1, recipe.tier))];
    }

    static List<Entry> recipes(GTRecipeType type) {
        return type.recipes.values().stream().map(PatternGeneratorRecipes::describe)
                .filter(Entry::canEncode)
                .sorted(Comparator.comparing(Entry::id)).toList();
    }

    static boolean isCurrent(GTRecipeDefinition recipe) {
        return recipe.recipeType.recipes.get(recipe.id) == recipe;
    }

    static GTRecipeDefinition find(GTRecipeType type, String id) {
        if (!PatternGeneratorPresetFiles.validRecipeId(id)) return null;
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key != null) return type.recipes.get(key);
        // GTOLib 的复合配方 ID 可在路径中保留原始命名空间。
        return type.recipes.values().stream().filter(recipe -> recipe.id.toString().equals(id)).findFirst().orElse(null);
    }

    static Entry describe(GTRecipeDefinition recipe) {
        var inputs = new ArrayList<PatternGeneratorFilter.Material>();
        var outputs = new ArrayList<PatternGeneratorFilter.Material>();
        var encodedInputs = new ArrayList<GenericStack>();
        var encodedOutputs = new ArrayList<GenericStack>();
        int circuit = appendItems(recipe.itemInputs, inputs, encodedInputs, true);
        for (RecipeExtension<?> extension : recipe.recipeExtensions) {
            // GTOLib 将催化剂存放在独立的配方扩展中，原生样板编码也将其作为输入。
            if (!"catalyst".equals(extension.name)) continue;
            // recipeExtensions 为原始类型数组，通配类型使 getData 的泛型参数可推断，避免未检查调用与转换。
            Object data = recipe.data.getData(extension);
            if (data instanceof ContentList catalysts) {
                appendItems(catalysts, inputs, encodedInputs, true);
            }
        }
        appendItems(recipe.itemOutputs, outputs, encodedOutputs, false);
        appendFluids(recipe.fluidInputs, inputs, encodedInputs, true);
        appendFluids(recipe.fluidOutputs, outputs, encodedOutputs, false);
        return new Entry(recipe, circuit, List.copyOf(inputs), List.copyOf(outputs),
                List.copyOf(encodedInputs), List.copyOf(encodedOutputs));
    }

    static ItemStack encode(Entry entry, ServerPlayer player, PatternGeneratorSettings settings) {
        if (!isCurrent(entry.recipe()) || !entry.canEncode()) {
            throw new IllegalArgumentException("Recipe missing or changed: " + entry.id());
        }
        Entry current = describe(entry.recipe());
        if (!current.encodedInputs().equals(entry.encodedInputs())
                || !current.encodedOutputs().equals(entry.encodedOutputs()) || current.circuit() != entry.circuit()) {
            throw new IllegalArgumentException("Recipe contents changed: " + entry.id());
        }
        var outputs = entry.patternOutputs(settings);
        if (outputs.isEmpty() || outputs.size() > MAX_PATTERN_OUTPUTS) {
            throw new IllegalArgumentException("Invalid pattern output count: " + entry.id());
        }
        ItemStack encoded = PatternDetailsHelper.encodeProcessingPattern(entry.encodedInputs().toArray(GenericStack[]::new),
                outputs.toArray(GenericStack[]::new));
        if (encoded.isEmpty()) return encoded;

        // GTOCore 通过完整配方 ID 绑定配方，并通过 UUID 查询编码者。
        var tag = encoded.getOrCreateTag();
        tag.putString("recipe", entry.id());
        tag.putUUID("uuid", player.getUUID());
        tag.putString(ENCODER_NAME_TAG, player.getGameProfile().getName());
        var lore = new ListTag();
        var circuit = entry.circuit() == 0 ? Component.translatable("gtooc.gui.pattern_generator.circuit_none")
                : Component.translatable("gtooc.gui.pattern_generator.circuit_value", entry.circuit());
        var summary = Component.translatable("gtooc.gui.pattern_generator.preview_info",
                voltageTier(entry.recipe()), entry.recipe().getInputEUt(), circuit);
        lore.add(StringTag.valueOf(Component.Serializer.toJson(summary)));
        encoded.getOrCreateTagElement("display").put("Lore", lore);
        return encoded;
    }

    private static int appendItems(ContentList contents, List<PatternGeneratorFilter.Material> materials,
                                   List<GenericStack> encoded, boolean input) {
        int circuit = 0;
        for (int index = 0; index < contents.size(); index++) {
            KeyIngredient ingredient = contents.ingredient(index);
            for (ItemStack stack : ingredient.getItems()) {
                if (!stack.isEmpty()) {
                    var item = stack.getItem();
                    materials.add(new PatternGeneratorFilter.Material(BuiltInRegistries.ITEM.getKey(item).toString(),
                            false, BuiltInRegistries.ITEM.getId(item)));
                }
            }
            if (!(ingredient.displayKey() instanceof AEItemKey itemKey)) continue;
            ItemStack chosen = itemKey.toStack();
            int configuration = ingredient.circuitConfiguration();
            if (configuration < 0 && IntCircuitBehaviour.isIntegratedCircuit(chosen)) {
                configuration = IntCircuitBehaviour.getCircuitConfiguration(chosen);
            }
            if (input && configuration >= 0) {
                circuit = configuration;
            } else if (input) {
                chosen = chooseUniversalCircuit(ingredient, chosen);
            }
            if (input && (configuration >= 0 || !contents.isConsumable(index))) {
                chosen = VirtualProviderData.setLocked(
                        VirtualProviderData.setVirtualItem(CustomItems.VIRTUAL_ITEM_PROVIDER.asStack(), chosen), true);
            }
            encoded.add(new GenericStack(AEItemKey.of(chosen), contents.amount(index)));
        }
        return circuit;
    }

    private static void appendFluids(ContentList contents, List<PatternGeneratorFilter.Material> materials,
                                     List<GenericStack> encoded, boolean input) {
        for (int index = 0; index < contents.size(); index++) {
            KeyIngredient ingredient = contents.ingredient(index);
            for (var stack : ingredient.getFluids(1)) {
                if (stack.isEmpty()) continue;
                var fluid = stack.getFluid();
                materials.add(new PatternGeneratorFilter.Material(BuiltInRegistries.FLUID.getKey(fluid).toString(),
                        true, BuiltInRegistries.FLUID.getId(fluid)));
            }
            if (!(ingredient.displayKey() instanceof AEFluidKey fluidKey)) continue;
            long amount = contents.amount(index);
            AEKey key = fluidKey;
            if (input && !contents.isConsumable(index)) {
                ItemStack provider = VirtualProviderData.setVirtualFluid(CustomItems.VIRTUAL_FLUID_PROVIDER.asStack(),
                        Keys.toFluidStack(fluidKey, amount));
                key = AEItemKey.of(VirtualProviderData.setLocked(provider, true));
            }
            encoded.add(new GenericStack(key, amount));
        }
    }

    private static ItemStack chooseUniversalCircuit(KeyIngredient ingredient, ItemStack fallback) {
        // 仅当原配方接受目标整合包的通用电路时才替换候选物品。
        for (String tier : GTValues.VN) {
            var id = ResourceLocation.fromNamespaceAndPath("gtocore", "universal_circuit_" + tier.toLowerCase(Locale.ROOT));
            if (!BuiltInRegistries.ITEM.containsKey(id)) continue;
            var candidate = new ItemStack(BuiltInRegistries.ITEM.get(id));
            if (ingredient.test(candidate)) return candidate;
        }
        return fallback;
    }
}
