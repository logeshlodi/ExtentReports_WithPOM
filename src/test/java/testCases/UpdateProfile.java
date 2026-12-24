package testCases;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import pageObjects.LoginPageObjects;
import pageObjects.UpdateProfileObjects;
import practice.PracticeSite;
import tests.BaseTest;

/**
 * Two PageFactory page objects in one flow: log in, open My Profile, update it.
 * The Update Profile button is disabled for a moment, so the test waits for it to be clickable.
 */
public class UpdateProfile extends BaseTest {

    @Test(groups = "local", description = "PageFactory: update phone and city on My Profile")
    public void updateProfile() {
        WebDriver driver = getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        driver.get(PracticeSite.url("travel/login.html"));

        new LoginPageObjects(driver).login(LoginTestCase.EMAIL, LoginTestCase.PASSWORD);

        UpdateProfileObjects profile = new UpdateProfileObjects(driver);
        wait.until(ExpectedConditions.elementToBeClickable(profile.myProfileLink()));
        profile.openMyProfile();
        profile.enterDetails("1234567890", "Kings Landing");

        wait.until(ExpectedConditions.elementToBeClickable(profile.submitButton()));
        profile.submit();

        assertThat(wait.until(ExpectedConditions.visibilityOf(profile.message())).getText())
                .isEqualTo("Profile updated: 1234567890, Kings Landing");
    }
}
