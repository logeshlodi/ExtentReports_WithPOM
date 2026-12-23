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
 */
public class AccountMenu {

    private final WebElement root;

    public AccountMenu(WebDriver driver) {
        this.root = driver.findElement(By.id("account-menu"));
    }

    public List<String> itemNames() {
        return root.findElements(By.tagName("a")).stream().map(WebElement::getText).toList();
    }

    public void open(String itemName) {
        root.findElement(By.linkText(itemName)).click();
    }
}
