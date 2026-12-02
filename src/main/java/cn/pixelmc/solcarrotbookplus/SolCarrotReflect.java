package cn.pixelmc.solcarrotbookplus;

import com.cazsius.solcarrot.client.gui.FoodBookScreen;
import com.cazsius.solcarrot.client.gui.elements.UIElement;
import com.cazsius.solcarrot.client.gui.elements.UIItemStack;

import net.minecraft.client.gui.components.Button;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.awt.Rectangle;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Cached reflection bridge for package-private classes in {@code com.cazsius.solcarrot.client.gui}.
 */
public final class SolCarrotReflect {
    private static final String GUI_PKG = "com.cazsius.solcarrot.client.gui.";

    private static volatile boolean initialized;
    private static volatile boolean available;

    private static Constructor<?> statListPageCtor;
    private static Constructor<?> configInfoPageCtor;
    private static Method itemListPagesMethod;
    private static Field foodDataField;
    private static Field prevPageButtonField;
    private static Field nextPageButtonField;
    private static Field foodDataEatenField;
    private static Field foodDataUneatenField;
    private static Field uiElementChildrenField;

    private SolCarrotReflect() {}

    public static boolean ensureInitialized() {
        if (initialized) return available;
        synchronized (SolCarrotReflect.class) {
            if (initialized) return available;
            try {
                Class<?> foodDataClass = Class.forName(GUI_PKG + "FoodData");
                Class<?> statListClass = Class.forName(GUI_PKG + "StatListPage");
                Class<?> configInfoClass = Class.forName(GUI_PKG + "ConfigInfoPage");
                Class<?> itemListClass = Class.forName(GUI_PKG + "ItemListPage");

                statListPageCtor =
                        statListClass.getDeclaredConstructor(foodDataClass, Rectangle.class);
                statListPageCtor.setAccessible(true);

                configInfoPageCtor =
                        configInfoClass.getDeclaredConstructor(foodDataClass, Rectangle.class);
                configInfoPageCtor.setAccessible(true);

                itemListPagesMethod =
                        itemListClass.getDeclaredMethod(
                                "pages", Rectangle.class, String.class, List.class);
                itemListPagesMethod.setAccessible(true);

                foodDataField = FoodBookScreen.class.getDeclaredField("foodData");
                foodDataField.setAccessible(true);

                prevPageButtonField = FoodBookScreen.class.getDeclaredField("prevPageButton");
                prevPageButtonField.setAccessible(true);

                nextPageButtonField = FoodBookScreen.class.getDeclaredField("nextPageButton");
                nextPageButtonField.setAccessible(true);

                foodDataEatenField = foodDataClass.getDeclaredField("eatenFoods");
                foodDataEatenField.setAccessible(true);

                foodDataUneatenField = foodDataClass.getDeclaredField("uneatenFoods");
                foodDataUneatenField.setAccessible(true);

                uiElementChildrenField = UIElement.class.getDeclaredField("children");
                uiElementChildrenField.setAccessible(true);

                available = true;
            } catch (Throwable ignored) {
                available = false;
            } finally {
                initialized = true;
            }
            return available;
        }
    }

    public static Object getFoodData(Object screen) {
        if (!ensureInitialized() || screen == null) return null;
        try {
            return foodDataField.get(screen);
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Button getPrevPageButton(Object screen) {
        if (!ensureInitialized() || screen == null) return null;
        try {
            Object raw = prevPageButtonField.get(screen);
            return raw instanceof Button b ? b : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Button getNextPageButton(Object screen) {
        if (!ensureInitialized() || screen == null) return null;
        try {
            Object raw = nextPageButtonField.get(screen);
            return raw instanceof Button b ? b : null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    public static Object newStatListPage(Object foodData, Rectangle frame) throws Exception {
        return statListPageCtor.newInstance(foodData, frame);
    }

    public static Object newConfigInfoPage(Object foodData, Rectangle frame) throws Exception {
        return configInfoPageCtor.newInstance(foodData, frame);
    }

    @SuppressWarnings("unchecked")
    public static List<Object> createItemListPages(
            Rectangle frame, String header, List<ItemStack> items) throws Exception {
        return (List<Object>) itemListPagesMethod.invoke(null, frame, header, items);
    }

    @SuppressWarnings("unchecked")
    public static List<Item> getEatenFoods(Object foodData) throws Exception {
        return (List<Item>) foodDataEatenField.get(foodData);
    }

    @SuppressWarnings("unchecked")
    public static List<Item> getUneatenFoods(Object foodData) throws Exception {
        return (List<Item>) foodDataUneatenField.get(foodData);
    }

    /**
     * Returns the {@link UIItemStack} currently under the cursor on {@code pageElement}, if any.
     */
    @SuppressWarnings("unchecked")
    public static UIItemStack findHoveredItemStack(
            Object pageElement, double mouseX, double mouseY) {
        if (!ensureInitialized() || !(pageElement instanceof UIElement root)) return null;
        int mx = (int) Math.floor(mouseX);
        int my = (int) Math.floor(mouseY);
        try {
            List<UIElement> children = (List<UIElement>) uiElementChildrenField.get(root);
            if (children == null) return null;
            return searchChildren(children, mx, my);
        } catch (Throwable ignored) {
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static UIItemStack searchChildren(List<UIElement> list, int mx, int my)
            throws IllegalAccessException {
        for (UIElement child : list) {
            if (child instanceof UIItemStack stackEl) {
                if (stackEl.frame != null
                        && stackEl.frame.contains(mx, my)
                        && stackEl.itemStack != null
                        && !stackEl.itemStack.isEmpty()) {
                    return stackEl;
                }
            }
            List<UIElement> sub = (List<UIElement>) uiElementChildrenField.get(child);
            if (sub != null && !sub.isEmpty()) {
                UIItemStack hit = searchChildren(sub, mx, my);
                if (hit != null) return hit;
            }
        }
        return null;
    }
}
