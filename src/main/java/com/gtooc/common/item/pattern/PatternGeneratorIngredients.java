package com.gtooc.common.item.pattern;

import com.lowdragmc.lowdraglib.LDLib;
import com.lowdragmc.lowdraglib.side.fluid.FluidStack;
import java.lang.reflect.Method;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;

final class PatternGeneratorIngredients {
    private PatternGeneratorIngredients() {}

    static Object unwrap(Object ingredient) {
        if (LDLib.isJeiLoaded() && Jei.TYPE.isInstance(ingredient)) {
            return invoke(Jei.INGREDIENT, ingredient);
        }
        if (LDLib.isEmiLoaded() && Emi.TYPE.isInstance(ingredient)) {
            if (invoke(Emi.KEY, ingredient) instanceof Fluid fluid) {
                return FluidStack.create(fluid, 1, (CompoundTag) invoke(Emi.NBT, ingredient));
            }
            return invoke(Emi.ITEM, ingredient);
        }
        return ingredient;
    }

    private static Object invoke(Method method, Object target) {
        try {
            return method.invoke(target);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Could not read dragged ingredient", error);
        }
    }

    private static Class<?> api(String name) {
        try {
            return Class.forName(name);
        } catch (ClassNotFoundException error) {
            throw new IllegalStateException("Ingredient API is missing: " + name, error);
        }
    }

    private static Method accessor(Class<?> type, String name) {
        try {
            return type.getMethod(name);
        } catch (NoSuchMethodException error) {
            throw new IllegalStateException("Ingredient API method is missing: " + name, error);
        }
    }

    // 按 LDLib 的加载状态访问可选的客户端拖放接口。
    private static final class Jei {
        private static final Class<?> TYPE = api("mezz.jei.api.ingredients.ITypedIngredient");
        private static final Method INGREDIENT = accessor(TYPE, "getIngredient");
    }

    private static final class Emi {
        private static final Class<?> TYPE = api("dev.emi.emi.api.stack.EmiStack");
        private static final Method KEY = accessor(TYPE, "getKey");
        private static final Method ITEM = accessor(TYPE, "getItemStack");
        private static final Method NBT = accessor(TYPE, "getNbt");
    }
}
