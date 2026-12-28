package io.github.logeshlodi.extentreports.pages.controls;

import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Selenium's shadow root page: a check box inside a custom element's shadow root, hidden from normal
 * searches. Get the root with {@code getShadowRoot()} and search it with CSS (XPath does not work there).
 */
public class ShadowRootPage extends ControlsPage {

    public ShadowRootPage(WebDriver driver) {
        super(driver);
    }

    public ShadowRootPage open() {
        openPage("controls.shadow.url", "seleniumdev/shadowRootPage.html");
        waitVisibility(By.tagName("custom-checkbox-element"));
        return this;
    }

    public boolean normalSearchFindsTheCheckbox() {
        return !driver.findElements(By.cssSelector("custom-checkbox-element input")).isEmpty();
    }

    private WebElement shadowCheckbox() {
        SearchContext root = driver.findElement(By.tagName("custom-checkbox-element")).getShadowRoot();
        return root.findElement(By.cssSelector("input[type='checkbox']"));
    }

    public ShadowRootPage tickShadowCheckbox() {
        step("Tick the check box inside the shadow root");
        shadowCheckbox().click();
        return this;
    }

    public boolean isShadowCheckboxTicked() {
        boolean ticked = shadowCheckbox().isSelected();
        checked("Shadow check box ticked: " + ticked);
        return ticked;
    }
}
