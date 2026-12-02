package cn.pixelmc.solcarrotbookplus;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Groups foods by mod namespace, resolves localized mod names, and formats compact page headers.
 */
public final class FoodBookGrouper {
    private static final int MAX_HEADER_WIDTH_PX = 148;
    private static final Pattern PUA_OR_CTRL = Pattern.compile("[\\uE000-\\uF8FF\\p{Cc}\\p{Cf}]+");

    public record ModGroup(String modId, String displayName, List<Item> items) {}

    private FoodBookGrouper() {}

    public static List<ModGroup> groupByMod(List<Item> foods) {
        if (foods == null || foods.isEmpty()) return List.of();
        Map<String, List<Item>> byMod = new LinkedHashMap<>();
        for (Item item : foods) {
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(item);
            String modId = key != null ? key.getNamespace() : "minecraft";
            byMod.computeIfAbsent(modId, ignored -> new ArrayList<>()).add(item);
        }

        List<ModGroup> groups = new ArrayList<>(byMod.size());
        for (var entry : byMod.entrySet()) {
            groups.add(
                    new ModGroup(
                            entry.getKey(),
                            resolveModDisplayName(entry.getKey()),
                            entry.getValue()));
        }

        // Put vanilla first, then order mods by food count descending so major food mods come
        // right up front, breaking ties cleanly by display name.
        groups.sort(
                Comparator.comparingInt((ModGroup g) -> "minecraft".equals(g.modId) ? 0 : 1)
                        .thenComparing(
                                Comparator.comparingInt((ModGroup g) -> g.items.size()).reversed())
                        .thenComparing(
                                g -> g.displayName.toLowerCase(Locale.ROOT), String::compareTo));
        return groups;
    }

    public static String resolveModDisplayName(String modId) {
        if (modId == null || modId.isBlank() || "minecraft".equals(modId)) {
            return isChineseLocale() ? "原版" : "Minecraft";
        }
        Language lang = Language.getInstance();
        String[] candidates = {
            "modmenu.nameTranslation." + modId,
            "itemGroup." + modId,
            "itemGroup." + modId + ".main",
            "itemGroup." + modId + "." + modId,
            "item_group." + modId,
            "creativetab." + modId,
            "creativetab." + modId + ".main",
            "creativetab." + modId + "." + modId,
            "creative_tab." + modId,
            modId + ".itemGroup"
        };
        for (String key : candidates) {
            if (lang.has(key)) {
                String clean = cleanText(lang.getOrDefault(key));
                if (!clean.isEmpty() && clean.length() <= 32) {
                    return clean;
                }
            }
        }
        return ModList.get()
                .getModContainerById(modId)
                .map(c -> cleanText(c.getModInfo().getDisplayName()))
                .filter(name -> !name.isEmpty())
                .orElse(modId);
    }

    public static String formatHeader(
            String sectionLabel, String modName, int itemCount, int pageIndex, int pageTotal) {
        String suffix =
                pageTotal > 1
                        ? " (" + (pageIndex + 1) + "/" + pageTotal + ")"
                        : " (" + itemCount + ")";
        String prefix = sectionLabel + " · ";
        Font font = Minecraft.getInstance().font;
        if (font == null) return prefix + modName + suffix;

        String full = prefix + modName + suffix;
        if (font.width(full) <= MAX_HEADER_WIDTH_PX) return full;

        int budget =
                MAX_HEADER_WIDTH_PX - font.width(prefix) - font.width(suffix) - font.width("…");
        if (budget <= 12) return sectionLabel + suffix;
        String clipped = font.plainSubstrByWidth(modName, budget).stripTrailing();
        return prefix + clipped + "…" + suffix;
    }

    public static boolean isChineseLocale() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null || mc.options.languageCode == null) return true;
        return mc.options.languageCode.toLowerCase(Locale.ROOT).startsWith("zh");
    }

    private static String cleanText(String raw) {
        if (raw == null) return "";
        String stripped = ChatFormatting.stripFormatting(raw);
        if (stripped == null) return "";
        return PUA_OR_CTRL.matcher(stripped).replaceAll("").replaceAll("\\s+", " ").strip();
    }
}
