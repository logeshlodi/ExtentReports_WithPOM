package probe;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import driver.DriverFactory;

/** TEMPORARY probe of live page structure. Not for merge. */
public class LiveProbe {

    WebDriver d;
    WebDriverWait w;

    @BeforeMethod(alwaysRun = true)
    public void up() {
        d = DriverFactory.start();
        w = new WebDriverWait(d, Duration.ofSeconds(40));
    }

    @AfterMethod(alwaysRun = true)
    public void down() {
        DriverFactory.quit();
    }

    void p(String s) {
        System.out.println("PROBE| " + s);
    }

    void console(String when) {
        d.manage().logs().get(LogType.BROWSER).getAll().forEach(e -> p("CONSOLE[" + when + "] " + e.getLevel() + " " + e.getMessage()));
    }

    String html(WebElement e, int max) {
        String s = e.getDomProperty("outerHTML");
        s = s.replaceAll("<svg.*?</svg>", "<svg/>").replaceAll("\\s+", " ");
        return s.length() > max ? s.substring(0, max) + "..." : s;
    }

    void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }

    @Test(groups = "probe")
    public void orange() {
        d.get("https://opensource-demo.orangehrmlive.com/");
        WebElement form = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form")));
        p("LOGIN FORM " + html(form, 4000));
        // empty submit
        d.findElement(By.cssSelector("button[type='submit']")).click();
        sleep(1500);
        for (WebElement e : d.findElements(By.cssSelector(".oxd-input-field-error-message"))) p("EMPTY ERR " + html(e, 400));
        console("empty");
        d.findElement(By.name("username")).sendKeys("Admin");
        d.findElement(By.name("password")).sendKeys("wrong-password");
        d.findElement(By.cssSelector("button[type='submit']")).click();
        WebElement alert = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-alert")));
        p("WRONG ALERT " + html(alert, 1500) + " TEXT=" + alert.getText());
        console("wrong");
        p("URL after wrong " + d.getCurrentUrl());
        w.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
        d.findElement(By.name("password")).sendKeys("admin123");
        d.findElement(By.cssSelector("button[type='submit']")).click();
        w.until(ExpectedConditions.urlContains("/dashboard"));
        WebElement menu = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("ul.oxd-main-menu")));
        p("MENU " + html(menu, 6000));
        List<WebElement> links = menu.findElements(By.tagName("a"));
        links.forEach(a -> p("MENU ITEM '" + a.getText() + "' " + a.getDomAttribute("href")));
        p("ASIDE " + html(d.findElement(By.tagName("aside")), 1500));
        for (WebElement h : d.findElements(By.tagName("h6"))) p("DASH H6 '" + h.getText() + "' " + h.getDomAttribute("class"));
        WebElement dd = d.findElement(By.cssSelector(".oxd-userdropdown-tab"));
        dd.click();
        WebElement ddm = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-dropdown-menu")));
        p("USER DROPDOWN " + html(ddm, 2000));
        dd.click();
        console("dashboard");
        d.findElement(By.linkText("My Info")).click();
        w.until(ExpectedConditions.urlContains("/pim/"));
        sleep(4000);
        p("MYINFO URL " + d.getCurrentUrl());
        for (WebElement t : d.findElements(By.cssSelector(".orangehrm-tabs a, .orangehrm-tabs-item, a.orangehrm-tabs-item"))) p("TAB '" + t.getText() + "' " + t.getDomAttribute("href") + " " + t.getDomAttribute("class"));
        d.findElement(By.linkText("Contact Details")).click();
        w.until(ExpectedConditions.urlContains("contactDetails"));
        sleep(5000);
        p("CONTACT URL " + d.getCurrentUrl());
        for (WebElement h : d.findElements(By.tagName("h6"))) p("CONTACT H6 '" + h.getText() + "' " + h.getDomAttribute("class"));
        List<WebElement> forms = d.findElements(By.tagName("form"));
        p("FORMS " + forms.size());
        for (WebElement f : forms) {
            p("FORM inputs=" + f.findElements(By.tagName("input")).size() + " " + html(f, 9000));
        }
        p("ALL INPUTS " + d.findElements(By.tagName("input")).size());
        for (WebElement i : d.findElements(By.tagName("input"))) p("INPUT name=" + i.getDomAttribute("name") + " type=" + i.getDomAttribute("type") + " class=" + i.getDomAttribute("class") + " val=" + i.getDomProperty("value"));
        p("BUTTONS");
        for (WebElement b : d.findElements(By.tagName("button"))) p("BUTTON type=" + b.getDomAttribute("type") + " text='" + b.getText() + "' disabled=" + b.getDomProperty("disabled"));
        console("contact");
        // Try a save with WebElement.submit()
        WebElement city = d.findElement(By.xpath("//label[text()='City']/ancestor::div[contains(@class,'oxd-input-group')]//input"));
        WebElement mobile = d.findElement(By.xpath("//label[text()='Mobile']/ancestor::div[contains(@class,'oxd-input-group')]//input"));
        city.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), "Kings Landing");
        mobile.sendKeys(org.openqa.selenium.Keys.chord(org.openqa.selenium.Keys.CONTROL, "a"), "1234567890");
        WebElement save = d.findElement(By.xpath("//form//button[@type='submit']"));
        save.submit();
        try {
            WebElement toast = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".oxd-toast")));
            p("TOAST " + html(toast, 1500) + " TEXT=" + toast.getText());
        } catch (RuntimeException e) {
            p("NO TOAST after submit(): " + e.getMessage().split("\n")[0]);
        }
        console("saved");
        d.navigate().refresh();
        sleep(5000);
        p("CITY after reload=" + d.findElement(By.xpath("//label[text()='City']/ancestor::div[contains(@class,'oxd-input-group')]//input")).getDomProperty("value"));
    }

    @Test(groups = "probe")
    public void sauce() {
        d.get("https://www.saucedemo.com/");
        WebElement form = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form")));
        p("SAUCE FORM " + html(form, 3000));
        console("load");
        String[][] rows = {{"", ""}, {"standard_user", ""}, {"standard_user", "a1"}, {"admin", ""}, {"not-an-email", "admin"}, {"locked_out_user", "secret_sauce"}};
        for (String[] r : rows) {
            d.get("https://www.saucedemo.com/");
            w.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name"))).sendKeys(r[0]);
            d.findElement(By.id("password")).sendKeys(r[1]);
            d.findElement(By.id("login-button")).click();
            WebElement err = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-test='error']")));
            p("SAUCE ERR [" + r[0] + "/" + r[1] + "] " + html(err, 800) + " TEXT=" + err.getText());
            console("err " + r[0]);
        }
        d.get("https://www.saucedemo.com/");
        w.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name"))).sendKeys("standard_user");
        d.findElement(By.id("password")).sendKeys("secret_sauce");
        d.findElement(By.id("login-button")).click();
        w.until(ExpectedConditions.urlContains("inventory"));
        p("SAUCE URL " + d.getCurrentUrl());
        d.findElement(By.id("react-burger-menu-btn")).click();
        WebElement logout = w.until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
        p("SAUCE MENU " + html(d.findElement(By.cssSelector("nav.bm-item-list")), 2000));
        new org.openqa.selenium.interactions.Actions(d).moveToElement(logout).click().perform();
        w.until(ExpectedConditions.visibilityOfElementLocated(By.id("user-name")));
        p("SAUCE after logout " + d.getCurrentUrl());
        console("logout");
    }

    @Test(groups = "probe")
    public void internet() {
        d.get("https://the-internet.herokuapp.com/javascript_error");
        sleep(1500);
        console("jserror");
        d.get("https://demowebshop.tricentis.com/login");
        WebElement form = w.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form")));
        p("DWS FORM " + html(form, 4000));
        p("DWS title " + d.getTitle());
        console("dws");
    }

    @Test(groups = "probe")
    public void js() {
        ((JavascriptExecutor) d).executeScript("return 1");
    }
}
