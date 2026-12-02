package cn.pixelmc.solcarrotbookplus;

import com.cazsius.solcarrot.client.gui.FoodBookScreen;
import com.cazsius.solcarrot.client.gui.elements.UIImage;
import com.cazsius.solcarrot.client.gui.elements.UIItemStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import org.lwjgl.glfw.GLFW;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Adds top section bookmark tabs, Shift+flip / wheel / arrow-key mod navigation, slot hover
 * highlight, and JEI click / R / U recipe lookup with ESC page restoration.
 */
public final class FoodBookClientHandler {
    private static double lastMouseX = -1;
    private static double lastMouseY = -1;

    private FoodBookClientHandler() {}

    private static FoodBookAccess accessOf(FoodBookScreen book) {
        Object raw = book;
        return raw instanceof FoodBookAccess access ? access : null;
    }

    @SubscribeEvent
    public static void onScreenInitPost(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof FoodBookScreen book)) return;
        FoodBookAccess access = accessOf(book);
        if (access == null) return;
        int totalPages = access.scbp$getPageCount();
        if (totalPages > 0) {
            int clamped = Math.max(0, Math.min(book.getCurrentPageNumber(), totalPages - 1));
            book.switchToPage(clamped);
        }

        UIImage bg = access.scbp$getBackground();
        if (bg == null) return;

        boolean zh = FoodBookGrouper.isChineseLocale();
        int topY = Math.max(4, bg.getMinY() - 18);
        int centerX = bg.getCenterX();
        int w1 = 38;
        int w2 = 70;
        int w3 = 70;
        int gap = 3;
        int startX = centerX - (w1 + w2 + w3 + gap * 2) / 2;

        String overviewText = zh ? "总览" : "Info";
        String uneatenText = (zh ? "未食用 " : "New ") + access.scbp$getUneatenCount();
        String eatenText = (zh ? "已食用 " : "Done ") + access.scbp$getEatenCount();

        event.addListener(
                new BookmarkTabButton(
                        startX,
                        topY,
                        w1,
                        17,
                        overviewText,
                        FoodBookAccess.Section.OVERVIEW,
                        book,
                        access,
                        0));

        event.addListener(
                new BookmarkTabButton(
                        startX + w1 + gap,
                        topY,
                        w2,
                        17,
                        uneatenText,
                        FoodBookAccess.Section.UNEATEN,
                        book,
                        access,
                        access.scbp$getUneatenStartPage()));

        event.addListener(
                new BookmarkTabButton(
                        startX + w1 + w2 + gap * 2,
                        topY,
                        w3,
                        17,
                        eatenText,
                        FoodBookAccess.Section.EATEN,
                        book,
                        access,
                        access.scbp$getEatenStartPage()));
    }

    @SubscribeEvent
    public static void onScreenRenderPost(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof FoodBookScreen book)) return;
        FoodBookAccess access = accessOf(book);
        if (access == null) return;
        int mx = event.getMouseX();
        int my = event.getMouseY();
        lastMouseX = mx;
        lastMouseY = my;

        GuiGraphics graphics = event.getGuiGraphics();
        UIItemStack hovered =
                SolCarrotReflect.findHoveredItemStack(access.scbp$getCurrentPageElement(), mx, my);
        if (hovered != null && hovered.frame != null && JeiBridge.isAvailable()) {
            Rectangle f = hovered.frame;
            int x1 = f.x - 1;
            int y1 = f.y - 1;
            int x2 = f.x + f.width + 1;
            int y2 = f.y + f.height + 1;
            graphics.fill(x1, y1, x2, y2, 0x38FFE082);
            graphics.fill(x1, y1, x2, y1 + 1, 0xAAC99A3B);
            graphics.fill(x1, y2 - 1, x2, y2, 0xAAC99A3B);
            graphics.fill(x1, y1, x1 + 1, y2, 0xAAC99A3B);
            graphics.fill(x2 - 1, y1, x2, y2, 0xAAC99A3B);
            return;
        }

        // Flip button hover hint for Shift+click mod jumping
        Button prev = access.scbp$getPrevPageButton();
        Button next = access.scbp$getNextPageButton();
        if (prev != null && prev.visible && prev.isMouseOver(mx, my)) {
            renderFlipTooltip(graphics, access, -1, mx, my);
        } else if (next != null && next.visible && next.isMouseOver(mx, my)) {
            renderFlipTooltip(graphics, access, 1, mx, my);
        }
    }

    @SubscribeEvent
    public static void onMousePressedPre(ScreenEvent.MouseButtonPressed.Pre event) {
        if (!(event.getScreen() instanceof FoodBookScreen book)) return;
        FoodBookAccess access = accessOf(book);
        if (access == null) return;
        double mx = event.getMouseX();
        double my = event.getMouseY();
        int button = event.getButton();

        // Shift + click flip arrows -> jump straight to previous / next mod
        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT && Screen.hasShiftDown()) {
            Button prev = access.scbp$getPrevPageButton();
            Button next = access.scbp$getNextPageButton();
            if (prev != null && prev.visible && prev.isMouseOver(mx, my)) {
                int target = access.scbp$findNextModPage(-1);
                if (target >= 0) {
                    book.switchToPage(target);
                    playPageTurn();
                    event.setCanceled(true);
                    return;
                }
            }
            if (next != null && next.visible && next.isMouseOver(mx, my)) {
                int target = access.scbp$findNextModPage(1);
                if (target >= 0) {
                    book.switchToPage(target);
                    playPageTurn();
                    event.setCanceled(true);
                    return;
                }
            }
        }

        // Click any food item on the page -> open JEI recipes (left) or uses (right)
        if ((button == GLFW.GLFW_MOUSE_BUTTON_LEFT || button == GLFW.GLFW_MOUSE_BUTTON_RIGHT)
                && JeiBridge.isAvailable()) {
            UIItemStack hovered =
                    SolCarrotReflect.findHoveredItemStack(
                            access.scbp$getCurrentPageElement(), mx, my);
            if (hovered != null && hovered.itemStack != null && !hovered.itemStack.isEmpty()) {
                boolean opened =
                        button == GLFW.GLFW_MOUSE_BUTTON_LEFT
                                ? JeiBridge.showRecipes(hovered.itemStack)
                                : JeiBridge.showUses(hovered.itemStack);
                if (opened) {
                    playUiClick();
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onMouseScrolledPre(ScreenEvent.MouseScrolled.Pre event) {
        if (!(event.getScreen() instanceof FoodBookScreen book)) return;
        FoodBookAccess access = accessOf(book);
        if (access == null) return;
        double scroll = event.getScrollDelta();
        if (scroll == 0.0) return;
        int delta = scroll < 0 ? 1 : -1;
        if (navigate(book, access, delta, Screen.hasShiftDown())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onKeyPressedPre(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof FoodBookScreen book)) return;
        FoodBookAccess access = accessOf(book);
        if (access == null) return;
        int key = event.getKeyCode();
        if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_A) {
            if (navigate(book, access, -1, Screen.hasShiftDown())) {
                event.setCanceled(true);
            }
            return;
        }
        if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_D) {
            if (navigate(book, access, 1, Screen.hasShiftDown())) {
                event.setCanceled(true);
            }
            return;
        }
        if ((key == GLFW.GLFW_KEY_R || key == GLFW.GLFW_KEY_U)
                && JeiBridge.isAvailable()
                && lastMouseX >= 0
                && lastMouseY >= 0) {
            UIItemStack hovered =
                    SolCarrotReflect.findHoveredItemStack(
                            access.scbp$getCurrentPageElement(), lastMouseX, lastMouseY);
            if (hovered != null && hovered.itemStack != null && !hovered.itemStack.isEmpty()) {
                boolean opened =
                        key == GLFW.GLFW_KEY_R
                                ? JeiBridge.showRecipes(hovered.itemStack)
                                : JeiBridge.showUses(hovered.itemStack);
                if (opened) {
                    playUiClick();
                    event.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || !(mc.screen instanceof FoodBookScreen) || !JeiBridge.isAvailable()) {
            return;
        }
        boolean zh = FoodBookGrouper.isChineseLocale();
        event.getToolTip()
                .add(
                        Component.literal(
                                        zh
                                                ? "左键查配方 · 右键查用途 (JEI)"
                                                : "Left-click: Recipes · Right-click: Uses (JEI)")
                                .withStyle(ChatFormatting.DARK_GRAY));
    }

    private static boolean navigate(
            FoodBookScreen book, FoodBookAccess access, int delta, boolean jumpMod) {
        int target =
                jumpMod ? access.scbp$findNextModPage(delta) : book.getCurrentPageNumber() + delta;
        if (target >= 0 && book.isWithinRange(target) && target != book.getCurrentPageNumber()) {
            book.switchToPage(target);
            playPageTurn();
            return true;
        }
        return false;
    }

    private static void renderFlipTooltip(
            GuiGraphics graphics, FoodBookAccess access, int delta, int mx, int my) {
        boolean zh = FoodBookGrouper.isChineseLocale();
        List<Component> lines = new ArrayList<>(2);
        lines.add(
                Component.literal(
                                delta > 0
                                        ? (zh ? "左键：下一页" : "Click: Next page")
                                        : (zh ? "左键：上一页" : "Click: Previous page"))
                        .withStyle(ChatFormatting.WHITE));
        int modTarget = access.scbp$findNextModPage(delta);
        if (modTarget >= 0 && modTarget < access.scbp$getPageMetas().size()) {
            FoodBookAccess.PageMeta meta = access.scbp$getPageMetas().get(modTarget);
            String label =
                    zh
                            ? "Shift+点击：跳至「" + meta.modName() + "」"
                            : "Shift+Click: Jump to " + meta.modName();
            lines.add(Component.literal(label).withStyle(ChatFormatting.GOLD));
        }
        Font font = Minecraft.getInstance().font;
        graphics.renderTooltip(font, lines, Optional.empty(), mx, my);
    }

    private static void playPageTurn() {
        Minecraft.getInstance()
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    private static void playUiClick() {
        Minecraft.getInstance()
                .getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
    }

    private static final class BookmarkTabButton extends AbstractButton {
        private final FoodBookAccess.Section section;
        private final FoodBookScreen book;
        private final FoodBookAccess access;
        private final int targetPage;

        BookmarkTabButton(
                int x,
                int y,
                int width,
                int height,
                String label,
                FoodBookAccess.Section section,
                FoodBookScreen book,
                FoodBookAccess access,
                int targetPage) {
            super(x, y, width, height, Component.literal(label));
            this.section = section;
            this.book = book;
            this.access = access;
            this.targetPage = targetPage;
            this.active = targetPage >= 0 && book.isWithinRange(targetPage);
        }

        @Override
        public void onPress() {
            if (targetPage >= 0 && book.isWithinRange(targetPage)) {
                book.switchToPage(targetPage);
                playPageTurn();
            }
        }

        @Override
        protected void renderWidget(
                GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean selected = isSelectedSection();
            int x1 = getX();
            int y1 = getY() + (selected ? 0 : 2);
            int x2 = x1 + width;
            int y2 = getY() + height;

            int bgColor;
            int borderColor;
            int textColor;
            if (!active) {
                bgColor = 0xAAC9BA9B;
                borderColor = 0xAA8C7858;
                textColor = 0xFF7D6B52;
            } else if (selected) {
                bgColor = 0xFFF5E9CC;
                borderColor = 0xFF9C7233;
                textColor = 0xFF3A2312;
            } else if (isHoveredOrFocused()) {
                bgColor = 0xFFEBDAB6;
                borderColor = 0xFF8C6B3B;
                textColor = 0xFF3A2312;
            } else {
                bgColor = 0xFFD9C6A0;
                borderColor = 0xFF7C6140;
                textColor = 0xFF5A4028;
            }

            // Soft parchment bookmark tab shape
            graphics.fill(x1 + 1, y1, x2 - 1, y2, bgColor);
            graphics.fill(x1, y1 + 1, x2, y2, bgColor);
            // Top / side borders
            graphics.fill(x1 + 1, y1, x2 - 1, y1 + 1, borderColor);
            graphics.fill(x1, y1 + 1, x1 + 1, y2, borderColor);
            graphics.fill(x2 - 1, y1 + 1, x2, y2, borderColor);
            if (selected) {
                // Warm gold accent bar along top edge of active tab
                graphics.fill(x1 + 2, y1 + 1, x2 - 2, y1 + 2, 0xFFD4A034);
            }

            Font font = Minecraft.getInstance().font;
            String text = getMessage().getString();
            int maxW = width - 6;
            if (font.width(text) > maxW) {
                text = font.plainSubstrByWidth(text, maxW - font.width("…")) + "…";
            }
            int tx = x1 + (width - font.width(text)) / 2;
            int ty = y1 + (y2 - y1 - font.lineHeight) / 2 + 1;
            graphics.drawString(font, text, tx, ty, textColor, false);
        }

        private boolean isSelectedSection() {
            int cur = book.getCurrentPageNumber();
            List<FoodBookAccess.PageMeta> metas = access.scbp$getPageMetas();
            if (cur < 0 || cur >= metas.size()) return false;
            return metas.get(cur).section() == section;
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
