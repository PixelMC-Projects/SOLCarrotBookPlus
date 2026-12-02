package cn.pixelmc.solcarrotbookplus.mixin;

import cn.pixelmc.solcarrotbookplus.FoodBookAccess;
import cn.pixelmc.solcarrotbookplus.FoodBookGrouper;
import cn.pixelmc.solcarrotbookplus.SolCarrotReflect;

import com.cazsius.solcarrot.SOLCarrotConfig;
import com.cazsius.solcarrot.client.gui.FoodBookScreen;
import com.cazsius.solcarrot.client.gui.elements.UIImage;
import com.cazsius.solcarrot.client.gui.elements.UILabel;

import net.minecraft.client.gui.components.Button;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Rebuilds {@link FoodBookScreen} pages so uneaten foods come first, eaten foods come second, and
 * each page displays only a single mod's foods with localized mod headers.
 */
@Mixin(value = FoodBookScreen.class, remap = false)
public abstract class FoodBookScreenMixin implements FoodBookAccess {
    @Shadow private UIImage background;
    @Shadow private UILabel pageNumberLabel;
    @Shadow @Final private List<Object> pages;
    @Shadow private int currentPageNumber;

    @Unique private final List<PageMeta> scbp$pageMetas = new ArrayList<>();
    @Unique private int scbp$uneatenStartPage = -1;
    @Unique private int scbp$eatenStartPage = -1;
    @Unique private int scbp$uneatenCount = 0;
    @Unique private int scbp$eatenCount = 0;

    @Inject(method = "initPages", at = @At("HEAD"), cancellable = true, remap = false)
    private void scbp$initPages(CallbackInfo ci) {
        if (!SolCarrotReflect.ensureInitialized() || background == null) {
            return;
        }
        Object foodData = SolCarrotReflect.getFoodData(this);
        if (foodData == null) {
            return;
        }
        try {
            pages.clear();
            scbp$pageMetas.clear();
            scbp$uneatenStartPage = -1;
            scbp$eatenStartPage = -1;

            Rectangle frame = background.frame;
            boolean zh = FoodBookGrouper.isChineseLocale();
            String overviewName = zh ? "总览" : "Overview";

            pages.add(SolCarrotReflect.newStatListPage(foodData, frame));
            scbp$pageMetas.add(new PageMeta(Section.OVERVIEW, "", overviewName, 0, 2));

            pages.add(SolCarrotReflect.newConfigInfoPage(foodData, frame));
            scbp$pageMetas.add(new PageMeta(Section.OVERVIEW, "", overviewName, 1, 2));

            List<Item> uneaten = SolCarrotReflect.getUneatenFoods(foodData);
            List<Item> eaten = SolCarrotReflect.getEatenFoods(foodData);
            scbp$uneatenCount = uneaten != null ? uneaten.size() : 0;
            scbp$eatenCount = eaten != null ? eaten.size() : 0;

            // 1. Uneaten foods FIRST (grouped by mod)
            if (SOLCarrotConfig.shouldShowUneatenFoods() && uneaten != null && !uneaten.isEmpty()) {
                scbp$uneatenStartPage = pages.size();
                scbp$addGroupedSection(frame, Section.UNEATEN, zh ? "未食用" : "Uneaten", uneaten);
            }

            // 2. Eaten foods SECOND (grouped by mod)
            if (eaten != null && !eaten.isEmpty()) {
                scbp$eatenStartPage = pages.size();
                scbp$addGroupedSection(frame, Section.EATEN, zh ? "已食用" : "Eaten", eaten);
            }

            scbp$refreshPageNumberLabel();
            ci.cancel();
        } catch (Throwable ignored) {
            // Fall back safely to vanilla SOLCarrot initPages() if anything unexpected occurs.
        }
    }

    @Inject(method = "switchToPage", at = @At("TAIL"), remap = false)
    private void scbp$afterSwitchToPage(int pageNumber, CallbackInfo ci) {
        scbp$refreshPageNumberLabel();
    }

    @Unique
    private void scbp$addGroupedSection(
            Rectangle frame, Section section, String sectionLabel, List<Item> foods)
            throws Exception {
        List<FoodBookGrouper.ModGroup> groups = FoodBookGrouper.groupByMod(foods);
        for (FoodBookGrouper.ModGroup group : groups) {
            List<Item> items = group.items();
            int perPage = 30;
            int totalPages = (items.size() + perPage - 1) / perPage;
            for (int pageIdx = 0; pageIdx < totalPages; pageIdx++) {
                int from = pageIdx * perPage;
                int to = Math.min(from + perPage, items.size());
                List<ItemStack> stacks = new ArrayList<>(to - from);
                for (int i = from; i < to; i++) {
                    stacks.add(new ItemStack(items.get(i)));
                }
                String header =
                        FoodBookGrouper.formatHeader(
                                sectionLabel,
                                group.displayName(),
                                items.size(),
                                pageIdx,
                                totalPages);
                List<Object> built = SolCarrotReflect.createItemListPages(frame, header, stacks);
                for (Object page : built) {
                    pages.add(page);
                    scbp$pageMetas.add(
                            new PageMeta(
                                    section,
                                    group.modId(),
                                    group.displayName(),
                                    pageIdx,
                                    totalPages));
                }
            }
        }
    }

    @Override
    public List<PageMeta> scbp$getPageMetas() {
        return Collections.unmodifiableList(scbp$pageMetas);
    }

    @Override
    public int scbp$getUneatenStartPage() {
        return scbp$uneatenStartPage;
    }

    @Override
    public int scbp$getEatenStartPage() {
        return scbp$eatenStartPage;
    }

    @Override
    public int scbp$getUneatenCount() {
        return scbp$uneatenCount;
    }

    @Override
    public int scbp$getEatenCount() {
        return scbp$eatenCount;
    }

    @Override
    public UIImage scbp$getBackground() {
        return background;
    }

    @Override
    public UILabel scbp$getPageNumberLabel() {
        return pageNumberLabel;
    }

    @Override
    public Button scbp$getPrevPageButton() {
        return SolCarrotReflect.getPrevPageButton(this);
    }

    @Override
    public Button scbp$getNextPageButton() {
        return SolCarrotReflect.getNextPageButton(this);
    }

    @Override
    public Object scbp$getCurrentPageElement() {
        if (currentPageNumber < 0 || currentPageNumber >= pages.size()) return null;
        return pages.get(currentPageNumber);
    }

    @Override
    public int scbp$getPageCount() {
        return pages.size();
    }

    @Override
    public int scbp$findNextModPage(int delta) {
        int total = scbp$pageMetas.size();
        if (total <= 1 || currentPageNumber < 0 || currentPageNumber >= total) return -1;
        PageMeta cur = scbp$pageMetas.get(currentPageNumber);
        if (delta > 0) {
            for (int i = currentPageNumber + 1; i < total; i++) {
                PageMeta next = scbp$pageMetas.get(i);
                if (next.section() != cur.section() || !next.modId().equals(cur.modId())) {
                    return i;
                }
            }
            return -1;
        } else {
            // Find the start of the current group first, then jump to the start of the previous
            // group.
            int groupStart = currentPageNumber;
            while (groupStart > 0) {
                PageMeta prev = scbp$pageMetas.get(groupStart - 1);
                if (prev.section() == cur.section() && prev.modId().equals(cur.modId())) {
                    groupStart--;
                } else {
                    break;
                }
            }
            if (groupStart == 0) return -1;
            int prevGroupEnd = groupStart - 1;
            PageMeta target = scbp$pageMetas.get(prevGroupEnd);
            int targetStart = prevGroupEnd;
            while (targetStart > 0) {
                PageMeta before = scbp$pageMetas.get(targetStart - 1);
                if (before.section() == target.section() && before.modId().equals(target.modId())) {
                    targetStart--;
                } else {
                    break;
                }
            }
            return targetStart;
        }
    }

    @Override
    public void scbp$refreshPageNumberLabel() {
        if (pageNumberLabel == null || pages.isEmpty()) return;
        pageNumberLabel.text = (currentPageNumber + 1) + "/" + pages.size();
    }
}
