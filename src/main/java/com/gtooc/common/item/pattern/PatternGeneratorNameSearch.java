package com.gtooc.common.item.pattern;

import com.lowdragmc.lowdraglib.side.fluid.FluidStack;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluids;

/** 客户端按当前语言解析显示名称，并同步对应的注册表 ID 位集合。 */
public final class PatternGeneratorNameSearch {
    public record Matches(BitSet items, BitSet fluids) {}
    private record Name(ResourceLocation id, boolean fluid, String text) {}
    private static List<Name> names = List.of();
    private static String language = "";
    private static Language loadedLanguage;

    private PatternGeneratorNameSearch() {}

    public static Matches find(String query) {
        var words = PatternGeneratorFilter.keywords(query);
        var items = new BitSet();
        var fluids = new BitSet();
        if (words.isEmpty()) return new Matches(items, fluids);
        String currentLanguage = Minecraft.getInstance().options.languageCode;
        if (names.isEmpty() || !language.equals(currentLanguage) || loadedLanguage != Language.getInstance()) {
            var rebuilt = new ArrayList<Name>();
            for (var item : BuiltInRegistries.ITEM) rebuilt.add(new Name(BuiltInRegistries.ITEM.getKey(item), false,
                    item.getDescription().getString().toLowerCase(Locale.ROOT)));
            for (var fluid : BuiltInRegistries.FLUID) if (fluid != Fluids.EMPTY) rebuilt.add(new Name(BuiltInRegistries.FLUID.getKey(fluid), true,
                    FluidStack.create(fluid, 1).getDisplayName().getString().toLowerCase(Locale.ROOT)));
            names = List.copyOf(rebuilt);
            language = currentLanguage;
            loadedLanguage = Language.getInstance();
        }
        for (Name name : names) if (PatternGeneratorFilter.containsKeyword(words, name.text())) {
            int index = name.fluid() ? BuiltInRegistries.FLUID.getId(BuiltInRegistries.FLUID.get(name.id()))
                    : BuiltInRegistries.ITEM.getId(BuiltInRegistries.ITEM.get(name.id()));
            if (index >= 0) (name.fluid() ? fluids : items).set(index);
        }
        return new Matches(items, fluids);
    }
}
