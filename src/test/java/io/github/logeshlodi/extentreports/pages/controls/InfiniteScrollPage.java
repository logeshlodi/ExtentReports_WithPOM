package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.interactions.Actions;

/**
 * the-internet's infinite scroll: another block of text ({@code div.jscroll-added}) each time the
 * page reaches the bottom. Scroll with the mouse wheel or JavaScript, then wait for new content.
 */
public class InfiniteScrollPage extends ControlsPage {

    private final By blocks = By.cssSelector(".jscroll-added");

    public InfiniteScrollPage(WebDriver driver) {
        super(driver);
    }

    public InfiniteScrollPage open() {
        openPage("controls.infinitescroll.url", "the-internet/infinite_scroll.html");
        wait.until(browser -> !browser.findElements(blocks).isEmpty());
        return this;
    }

    public int blockCount() {
        return driver.findElements(blocks).size();
    }

    /** Goes back to the top and turns the mouse wheel; returns how far the page scrolled. The page must be taller than the window. */
    public long scrollWithTheWheel(int pixels) {
        step("Back to the top, then turn the mouse wheel " + pixels + " px");
        JavascriptExecutor javascript = (JavascriptExecutor) driver;
        javascript.executeScript("window.scrollTo(0, 0)");
        new Actions(driver).scrollByAmount(0, pixels).perform();
        wait.until(browser -> ((Number) javascript.executeScript("return window.scrollY")).longValue() > 0);
        return ((Number) javascript.executeScript("return window.scrollY")).longValue();
    }

    /** Scrolls to the bottom until at least {@code more} new blocks have loaded; returns the new count. */
    public int scrollUntilMoreLoad(int more) {
        int before = blockCount();
        step("Scroll to the bottom until " + more + " more blocks load");
        wait.until(browser -> {
            ((JavascriptExecutor) browser).executeScript("window.scrollTo(0, document.body.scrollHeight)");
            return blockCount() >= before + more;
        });
        checked("Blocks on the page: " + blockCount());
        return blockCount();
    }
}
