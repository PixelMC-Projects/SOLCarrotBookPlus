package cn.pixelmc.solcarrotbookplus;

import com.cazsius.solcarrot.client.gui.elements.UIImage;
import com.cazsius.solcarrot.client.gui.elements.UILabel;

import net.minecraft.client.gui.components.Button;

import java.util.List;

/** Duck interface mixed into {@code FoodBookScreen} for clean client-side interaction. */
public interface FoodBookAccess {
    enum Section {
        OVERVIEW,
        UNEATEN,
        EATEN
    }

    record PageMeta(
            Section section, String modId, String modName, int modPageIndex, int modPageTotal) {}

    List<PageMeta> scbp$getPageMetas();

    int scbp$getUneatenStartPage();

    int scbp$getEatenStartPage();

    int scbp$getUneatenCount();

    int scbp$getEatenCount();

    UIImage scbp$getBackground();

    UILabel scbp$getPageNumberLabel();

    Button scbp$getPrevPageButton();

    Button scbp$getNextPageButton();

    Object scbp$getCurrentPageElement();

    int scbp$getPageCount();

    int scbp$findNextModPage(int delta);

    void scbp$refreshPageNumberLabel();
}
