package io.github.logeshlodi.extentreports.pages;

import java.util.List;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.CacheLookup;
import org.openqa.selenium.support.FindAll;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.FindBys;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;

/**
 * The less common PageFactory annotations, on OrangeHRM's My Info > Contact Details page.
 *
 * <ul>
 *   <li>{@code @FindBys} = AND, chained: an input inside the contact details form. The page has
 *       more inputs (the side menu's search box, a check box under Attachments); the chain keeps
 *       only the form's 10.</li>
 *   <li>{@code @FindAll} = OR: elements matching any of the locators. An element that matches two
 *       locators is returned twice, so de-duplicate if you count them.</li>
 *   <li>{@code @CacheLookup}: find once, then reuse. Only safe for elements that never re-render;
 *       on a page that redraws, the cached element goes stale.</li>
 *   <li>{@code AjaxElementLocatorFactory}: every lookup retries for up to N seconds, a built-in
 *       wait for slow pages. It waits for presence only, not visibility or clickability.</li>
 * </ul>
 *
 * <p>Dec 2026: this was the "My Profile" page of phptravels.net (then a local copy), which blocks
 * automated browsers. OrangeHRM's inputs have no name or type, so they are found from their
 * labels and headings; the Mobile input still matches two of the three {@code @FindAll} locators.
 */
public class AdvancedFindByPage {

    @FindBys({@FindBy(css = "form.oxd-form"), @FindBy(tagName = "input")})
    private List<WebElement> formInputs;

    @FindAll({
            @FindBy(xpath = "//label[text()='Mobile']/ancestor::div[contains(@class,'oxd-input-group')]//input"),
            @FindBy(xpath = "//label[text()='City']/ancestor::div[contains(@class,'oxd-input-group')]//input"),
            // The second input after the "Telephone" heading (Home, then Mobile): Mobile again.
            @FindBy(xpath = "//h6[text()='Telephone']/following::input[2]")})
    private List<WebElement> mobileOrCity;

    @CacheLookup
    @FindBy(css = "h6.orangehrm-main-title")
    private WebElement pageHeading;

    public AdvancedFindByPage(WebDriver driver, int timeoutSeconds) {
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, timeoutSeconds), this);
    }

    public List<WebElement> formInputs() {
        return formInputs;
    }

    public List<WebElement> mobileOrCity() {
        return mobileOrCity;
    }

    public String pageHeading() {
        return pageHeading.getText();
    }
}
