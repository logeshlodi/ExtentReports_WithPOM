package testCases;

import java.time.Duration;

import org.assertj.core.api.SoftAssertions;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import pageComponents.AccountMenu;
import pageObjects.AdvancedFindByObjects;
import pageObjects.LoginPageObjects;
import practice.PracticeSite;
import tests.BaseTest;

/**
 * Page components, advanced PageFactory annotations and soft assertions.
 *
 * <p>Soft assertions (AssertJ {@code SoftAssertions}) check everything and report all failures at
 * the end, instead of stopping at the first. Useful for checking many fields of one page;
 * use hard assertions when later steps depend on the result.
 */
public class AdvancedPageFactoryTest extends BaseTest {

    private void logIn(WebDriver driver) {
        driver.get(PracticeSite.url("travel/login.html"));
        new LoginPageObjects(driver).login(LoginTestCase.EMAIL, LoginTestCase.PASSWORD);
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(By.id("account-menu")));
    }

    @Test(groups = "local", description = "Page Component Model: the account menu as its own class")
    public void accountMenuComponent() {
        WebDriver driver = getDriver();
        logIn(driver);

        AccountMenu menu = new AccountMenu(driver);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(menu.itemNames()).containsExactly("My Bookings", "My Profile", "Logout");
        menu.open("My Profile");
        softly.assertThat(driver.getCurrentUrl()).endsWith("profile.html");
        softly.assertAll();
    }

    @Test(groups = "local", description = "@FindBys, @FindAll, @CacheLookup and AjaxElementLocatorFactory")
    public void advancedAnnotations() {
        WebDriver driver = getDriver();
        logIn(driver);
        new AccountMenu(driver).open("My Profile");

        AdvancedFindByObjects page = new AdvancedFindByObjects(driver, 10);
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(page.heading()).isEqualTo("My Profile");
        softly.assertThat(page.formInputs()).hasSize(2);
        // phone matches two of the three locators (name=phone and input[type='tel']), so @FindAll
        // returns it twice: 3 elements, 2 distinct.
        softly.assertThat(page.phoneOrCity()).hasSize(3);
        softly.assertThat(page.phoneOrCity().stream().distinct()).hasSize(2);
        softly.assertAll();
    }
}
