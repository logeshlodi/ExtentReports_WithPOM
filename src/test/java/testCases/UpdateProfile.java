package testCases;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import pageObjects.LoginPageObjects;
import pageObjects.UpdateProfileObjects;
import tests.BaseTest;

/**
 * Two PageFactory page objects in one flow: log in, open My Info, update the contact details.
 * The saved values load behind a loader after the page appears, so the test waits for the loader
 * to go and for Save to be clickable before it types and submits.
 *
 * <p>Dec 2026: this was "My Profile" on phptravels.net (phone and city), which blocks automated
 * browsers, then a local copy. It is now My Info > Contact Details on the public OrangeHRM demo
 * (mobile and city), or its local copy with {@code -Dsite=local}. The demo is shared and resets
 * itself, so the values written are plain practice values.
 */
public class UpdateProfile extends BaseTest {

    @Test(groups = {"local", "live"}, description = "PageFactory: update mobile and city in OrangeHRM's My Info")
    public void updateProfile() {
        WebDriver driver = getDriver();
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));

        new LoginPageObjects(driver).open().loginAsDemoAdmin();

        UpdateProfileObjects profile = new UpdateProfileObjects(driver);
        wait.until(ExpectedConditions.elementToBeClickable(profile.myInfoLink()));
        profile.openMyInfo();
        wait.until(ExpectedConditions.elementToBeClickable(profile.contactDetailsTab()));
        profile.openContactDetails();
        wait.until(ExpectedConditions.urlContains("contactDetails"));
        wait.until(ExpectedConditions.elementToBeClickable(profile.submitButton()));
        wait.until(ExpectedConditions.invisibilityOfElementLocated(UpdateProfileObjects.loader()));

        profile.enterDetails("1234567890", "Kings Landing");
        profile.submit();

        // Saving ends in one of two ways: the "Successfully Updated" toast, or errors under fields.
        // Waiting for either, then asserting, makes a failed save say why in the report.
        wait.until(d -> profile.isMessageShown() || !profile.fieldErrors().isEmpty());
        assertThat(profile.fieldErrors()).as("validation errors on the form").isEmpty();
        assertThat(profile.message().getText()).isEqualTo("Successfully Updated");
    }
}
