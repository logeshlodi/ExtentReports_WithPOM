package testCases;

import java.time.Duration;

import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import pageComponents.MainMenu;
import pageObjects.AdvancedFindByObjects;
import pageObjects.LoginPageObjects;
import pageObjects.UpdateProfileObjects;
import tests.BaseTest;

/**
 * Page components, advanced PageFactory annotations and soft assertions.
 *
 * <p>Soft assertions (AssertJ {@code SoftAssertions}) check everything and report all failures at
 * the end, instead of stopping at the first. Useful for checking many fields of one page;
 * use hard assertions when later steps depend on the result.
 *
 * <p>Dec 2026: these ran on a local copy of phptravels.net (which blocks automated browsers). They
 * now run on the public OrangeHRM demo, or its local copy with {@code -Dsite=local}: its side menu
 * is the component, and My Info > Contact Details is the page for the annotations.
 */
public class AdvancedPageFactoryTest extends BaseTest {

    private static WebDriverWait wait(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    private void logIn(WebDriver driver) {
        new LoginPageObjects(driver).open().loginAsDemoAdmin();
        wait(driver).until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("ul.oxd-main-menu")));
    }

    @Test(groups = {"local", "live"}, description = "Page Component Model: the side menu as its own class")
    public void mainMenuComponent() {
        WebDriver driver = getDriver();
        logIn(driver);

        MainMenu menu = new MainMenu(driver);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(menu.itemNames()).contains("Admin", "PIM", "Leave", "My Info", "Dashboard");
        menu.open("My Info");
        wait(driver).until(ExpectedConditions.urlContains("viewPersonalDetails"));
        softly.assertThat(driver.getCurrentUrl()).contains("/pim/viewPersonalDetails");
        softly.assertAll();
    }

    @Test(groups = {"local", "live"}, description = "@FindBys, @FindAll, @CacheLookup and AjaxElementLocatorFactory")
    public void advancedAnnotations() {
        WebDriver driver = getDriver();
        logIn(driver);
        new MainMenu(driver).open("My Info");
        wait(driver).until(ExpectedConditions.elementToBeClickable(By.linkText("Contact Details"))).click();
        wait(driver).until(ExpectedConditions.urlContains("contactDetails"));
        wait(driver).until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("form.oxd-form")));
        wait(driver).until(ExpectedConditions.invisibilityOfElementLocated(UpdateProfileObjects.loader()));

        AdvancedFindByObjects page = new AdvancedFindByObjects(driver, 10);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(page.heading()).isEqualTo("Contact Details");
        // Street 1 and 2, City, State, Zip, Home, Mobile, Work, Work Email, Other Email.
        softly.assertThat(page.formInputs()).hasSize(10);
        // Mobile matches two of the three locators, so @FindAll returns it twice: 3 elements, 2 distinct.
        softly.assertThat(page.mobileOrCity()).hasSize(3);
        softly.assertThat(page.mobileOrCity().stream().distinct()).hasSize(2);
        softly.assertAll();
    }
}
