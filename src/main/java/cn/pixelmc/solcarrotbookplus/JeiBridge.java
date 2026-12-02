package cn.pixelmc.solcarrotbookplus;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.runtime.IJeiRuntime;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

/** Soft-dependency JEI bridge; never classloads JEI classes unless JEI is actually installed. */
public final class JeiBridge {
    private static volatile Object runtime;

    private JeiBridge() {}

    static void setRuntime(Object jeiRuntime) {
        runtime = jeiRuntime;
    }

    public static boolean isAvailable() {
        return runtime != null && ModList.get().isLoaded("jei");
    }

    public static boolean showRecipes(ItemStack stack) {
        if (!isAvailable() || stack == null || stack.isEmpty()) return false;
        return Impl.show(runtime, stack, true);
    }

    public static boolean showUses(ItemStack stack) {
        if (!isAvailable() || stack == null || stack.isEmpty()) return false;
        return Impl.show(runtime, stack, false);
    }

    private static final class Impl {
        private static boolean show(Object rawRuntime, ItemStack stack, boolean recipes) {
            if (!(rawRuntime instanceof IJeiRuntime jei)) return false;
            RecipeIngredientRole role =
                    recipes ? RecipeIngredientRole.OUTPUT : RecipeIngredientRole.INPUT;
            IFocus<ItemStack> focus =
                    jei.getJeiHelpers()
                            .getFocusFactory()
                            .createFocus(role, VanillaTypes.ITEM_STACK, stack.copy());
            jei.getRecipesGui().show(focus);
            return true;
        }
    }
}
