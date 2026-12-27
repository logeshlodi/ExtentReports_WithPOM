package pageComponents;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Page Component Model: a piece of UI that appears on many pages (a menu, header, footer or
 * table) gets its own class, scoped to its root element. Pages then hold components instead of
 * repeating the same locators.
 *
 * <p>All lookups start from {@code root}, so "a" means "a link inside this menu", never any
 * link on the page.
 *
 * <p>Dec 2026: this was {@code AccountMenu}, the account menu of phptravels.net (then a local copy),
 * which blocks automated browsers. It is now the side menu of the OrangeHRM demo, on every page
 * after login, so the class was renamed to say what it is.
 */
public class MainMenu {

    private final WebElement root;

    public MainMenu(WebDriver driver) {
        this.root = driver.findElement(By.cssSelector("ul.oxd-main-menu"));
    }

    public List<String> itemNames() {
        return root.findElements(By.tagName("a")).stream().map(WebElement::getText).toList();
    }

    public void open(String itemName) {
        root.findElement(By.linkText(itemName)).click();
    }
}
