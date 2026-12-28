package io.github.logeshlodi.extentreports.pages.controls;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

/**
 * Web tables. the-internet's data tables (static: everything at once) and LetCode's advanced table
 * (paginated: 5 rows a page, Next, page size, search, sort by header). After each click wait for
 * the table to change; the old row elements are gone (stale), so find them again.
 */
public class TablesPage extends ControlsPage {

    private static final By ROWS = By.cssSelector("#advancedtable tbody tr");
    private static final By FIRST_NUMBER = By.cssSelector("#advancedtable tbody tr:first-child td:first-child");

    public TablesPage(WebDriver driver) {
        super(driver);
    }

    public TablesPage openStaticTable() {
        openPage("controls.tables.url", "the-internet/tables.html");
        waitVisibility(By.id("table1"));
        return this;
    }

    public int staticRowCount() {
        return driver.findElements(By.cssSelector("#table1 tbody tr")).size();
    }

    public List<String> lastNames() {
        return driver.findElements(By.cssSelector("#table1 tbody td:nth-child(1)")).stream().map(WebElement::getText).toList();
    }

    /** The Due cell in the row whose last name is {@code lastName}. */
    public String dueFor(String lastName) {
        String due = driver.findElement(By.xpath("//table[@id='table1']//td[text()='" + lastName + "']/following-sibling::td[3]")).getText();
        checked(lastName + " owes " + due);
        return due;
    }

    public TablesPage openPaginatedTable() {
        openPage("controls.advancedtable.url", "letcode/advancedtable.html");
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 5));
        return this;
    }

    public List<String> column(int index) {
        return driver.findElements(By.cssSelector("#advancedtable tbody td:nth-child(" + index + ")")).stream()
                .map(WebElement::getText).toList();
    }

    /** Presses Next until it is disabled and returns the S.NO of every row on every page. */
    public List<Integer> numbersOnEveryPage() {
        List<Integer> numbers = new ArrayList<>();
        for (int page = 1; page <= 100; page++) {
            column(1).forEach(number -> numbers.add(Integer.parseInt(number.trim())));
            WebElement next = driver.findElement(By.xpath("//button[normalize-space()='Next']"));
            if (!next.isEnabled()) {
                break;
            }
            String firstBefore = driver.findElement(FIRST_NUMBER).getText();
            clickInView(next);
            wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(FIRST_NUMBER, firstBefore)));
        }
        checked("Read " + numbers.size() + " rows page by page");
        return numbers;
    }

    public TablesPage showEntries(int count) {
        step("Show " + count + " entries");
        new Select(driver.findElement(By.xpath("//span[normalize-space()='Show']/following-sibling::select[1]")))
                .selectByVisibleText(String.valueOf(count));
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, count));
        return this;
    }

    public int rowCount() {
        return driver.findElements(ROWS).size();
    }

    public TablesPage search(String text) {
        step("Search for '" + text + "'");
        driver.findElement(By.cssSelector("input[type='search']")).sendKeys(text);
        wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 1));
        checked("One row left");
        return this;
    }

    public TablesPage sortByUniversityName() {
        List<String> before = column(2);
        step("Click the UNIVERSITY NAME header");
        clickInView(driver.findElement(By.xpath("//table[@id='advancedtable']//th[starts-with(normalize-space(),'UNIVERSITY NAME')]")));
        wait.ignoring(StaleElementReferenceException.class).until(browser -> !column(2).equals(before));
        checked("Sorted");
        return this;
    }

    /**
     * Scrolls the element to the middle of the window, then clicks it. The live page can have a bar
     * lying over the bottom of the window; if one still takes the click, the click is sent with
     * JavaScript as a last resort (a user would scroll the bar away).
     */
    private void clickInView(WebElement element) {
        JavascriptExecutor javascript = (JavascriptExecutor) driver;
        javascript.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
        try {
            element.click();
        } catch (ElementClickInterceptedException e) {
            javascript.executeScript("arguments[0].click();", element);
        }
    }
}
