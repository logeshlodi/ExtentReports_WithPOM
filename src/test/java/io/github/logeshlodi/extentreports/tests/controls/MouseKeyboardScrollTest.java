package io.github.logeshlodi.extentreports.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.Keys;
import org.testng.annotations.Test;

import io.github.logeshlodi.extentreports.pages.controls.ContextMenuPage;
import io.github.logeshlodi.extentreports.pages.controls.HoversPage;
import io.github.logeshlodi.extentreports.pages.controls.InfiniteScrollPage;
import io.github.logeshlodi.extentreports.pages.controls.KeyPressesPage;
import io.github.logeshlodi.extentreports.pages.controls.MouseInteractionPage;
import io.github.logeshlodi.extentreports.tests.BaseTest;

/**
 * The mouse (double click, right click, hover, drag and drop, a hover menu, the site's own context
 * menu), the keyboard (single keys, Shift held, a shortcut) and scrolling (wheel, infinite scroll).
 *
 * <p>Dec 2026 (coverage round): new. Live pages: Selenium's mouse interaction page and the-internet
 * (hovers, context menu, key presses, infinite scroll); {@code -Dsite=local} for the copies.
 */
public class MouseKeyboardScrollTest extends BaseTest {

    @Test(groups = {"local", "live"}, description = "Double click, right click, hover, drag and drop")
    public void mouseActions() {
        MouseInteractionPage page = new MouseInteractionPage(getDriver()).open();
        assertThat(page.doubleClick()).isEqualTo("double-clicked");
        assertThat(page.rightClick()).isEqualTo("context-clicked");
        assertThat(page.hover()).isEqualTo("hovered");
        assertThat(page.dragOntoTarget()).isEqualTo("dropped");
    }

    @Test(groups = {"local", "live"}, description = "Hover shows a hidden caption")
    public void hoverMenu() {
        HoversPage page = new HoversPage(getDriver()).open();
        assertThat(page.isCaptionShown(2)).isFalse();
        assertThat(page.hoverAndReadCaption(2)).isEqualTo("name: user2");
    }

    @Test(groups = {"local", "live"}, description = "A right click opens the site's own menu")
    public void contextMenu() {
        assertThat(new ContextMenuPage(getDriver()).open().rightClickBox()).isEqualTo("You selected a context menu");
    }

    @Test(groups = {"local", "live"}, description = "Single keys, Shift held down, select all")
    public void keyboard() {
        KeyPressesPage page = new KeyPressesPage(getDriver()).open();
        assertThat(page.press("a", "A")).isEqualTo("You entered: A");
        assertThat(page.press(Keys.SPACE, "SPACE")).isEqualTo("You entered: SPACE");
        assertThat(page.clearWithShortcut().typeWithShift("b", "c").fieldValue()).isEqualTo("Bc");
        assertThat(page.clearWithShortcut().fieldValue()).isEmpty();
    }

    @Test(groups = {"local", "live"}, description = "Mouse wheel, and an infinite scroll that loads more")
    public void infiniteScroll() {
        InfiniteScrollPage page = new InfiniteScrollPage(getDriver()).open();
        assertThat(page.scrollWithTheWheel(300)).isPositive();
        int before = page.blockCount();
        assertThat(page.scrollUntilMoreLoad(2)).isGreaterThanOrEqualTo(before + 2);
    }
}
