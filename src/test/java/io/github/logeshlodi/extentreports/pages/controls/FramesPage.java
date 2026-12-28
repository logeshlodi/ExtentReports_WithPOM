package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Frames: the-internet's nested frames (LEFT, MIDDLE, RIGHT inside the top frame, BOTTOM below) and
 * Selenium's iframes page (a form inside an iframe). An element inside a frame can't be found until
 * you switch into it; {@code defaultContent()} goes back to the top page.
 */
public class FramesPage extends ControlsPage {

    public FramesPage(WebDriver driver) {
        super(driver);
    }

    public FramesPage openNestedFrames() {
        openPage("controls.nestedframes.url", "the-internet/nested_frames.html");
        return this;
    }

    /** Switches down through the named frames, reads the innermost body text, then returns to the top page. */
    public String textInFrame(String... frameNames) {
        driver.switchTo().defaultContent();
        for (String name : frameNames) {
            driver.switchTo().frame(name);
        }
        String text = driver.findElement(By.tagName("body")).getText().trim();
        step("Frame " + String.join(" > ", frameNames) + " says " + text);
        driver.switchTo().defaultContent();
        return text;
    }

    public FramesPage openIframes() {
        openPage("controls.iframes.url", "seleniumdev/iframes.html");
        return this;
    }

    /** Fills the form inside the iframe, sends it, and returns the title of the page that opens in the frame. */
    public String sendFormInsideIframe(String email, String age) {
        step("Switch into the iframe and send its form");
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("iframe1"));
        driver.findElement(By.id("email")).sendKeys(email);
        driver.findElement(By.id("age")).sendKeys(age);
        driver.findElement(By.id("submitButton")).click();
        // getTitle() is always the top page's title, so ask the frame's own document.
        wait.until(browser -> "We Arrive Here".equals(((JavascriptExecutor) browser).executeScript("return document.title")));
        String title = (String) ((JavascriptExecutor) driver).executeScript("return document.title");
        driver.switchTo().defaultContent();
        checked("The iframe now shows '" + title + "'");
        return title;
    }

    public String topPageHeading() {
        return readText(By.id("iframe_page_heading"));
    }
}
