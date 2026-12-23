package pageObjects;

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
 * The less common PageFactory annotations, on the travel "My Profile" page.
 *
 * <ul>
 *   <li>{@code @FindBys} = AND, chained: an input inside the form #profilefrm.</li>
 *   <li>{@code @FindAll} = OR: elements matching any of the locators. An element that matches two
 *       locators is returned twice, so de-duplicate if you count them.</li>
 *   <li>{@code @CacheLookup}: find once, then reuse. Only safe for elements that never re-render;
 *       on a page that redraws, the cached element goes stale.</li>
 *   <li>{@code AjaxElementLocatorFactory}: every lookup retries for up to N seconds, a built-in
 *       wait for slow pages. It waits for presence only, not visibility or clickability.</li>
 * </ul>
 */
public class AdvancedFindByObjects {

    @FindBys({@FindBy(id = "profilefrm"), @FindBy(tagName = "input")})
    private List<WebElement> formInputs;

    @FindAll({@FindBy(name = "phone"), @FindBy(name = "city"), @FindBy(css = "input[type='tel']")})
    private List<WebElement> phoneOrCity;

    @CacheLookup
    @FindBy(tagName = "h1")
    private WebElement heading;

    public AdvancedFindByObjects(WebDriver driver, int timeoutSeconds) {
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, timeoutSeconds), this);
    }

    public List<WebElement> formInputs() {
        return formInputs;
    }

    public List<WebElement> phoneOrCity() {
        return phoneOrCity;
    }

    public String heading() {
        return heading.getText();
    }
}
