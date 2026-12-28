package io.github.logeshlodi.extentreports.tests.controls;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.util.Base64;
import java.util.Map;

import org.testng.annotations.Test;

import io.github.logeshlodi.extentreports.pages.controls.BasicAuthPage;
import io.github.logeshlodi.extentreports.pages.controls.BrowserFeaturesPage;
import io.github.logeshlodi.extentreports.pages.controls.GeolocationPage;
import io.github.logeshlodi.extentreports.pages.controls.LinksAndImagesPage;
import io.github.logeshlodi.extentreports.tests.BaseTest;

/**
 * Basic authentication, cookies, local and session storage, screenshots, links (by text and broken
 * ones), broken images and geolocation.
 *
 * <p>Dec 2026 (coverage round): new. Live pages: the-internet (basic auth with its printed demo
 * login admin / admin, home page, status codes, broken images, geolocation); {@code -Dsite=local}
 * for the copies.
 */
public class BrowserFeaturesTest extends BaseTest {

    private static final byte[] PNG = { (byte) 0x89, 'P', 'N', 'G' };

    @Test(groups = {"local", "live"}, description = "Basic authentication through the address")
    public void basicAuth() {
        assertThat(new BasicAuthPage(getDriver()).openWithDemoLogin().message())
                .startsWith("Congratulations! You must have the proper credentials.");
    }

    @Test(groups = {"local", "live"}, description = "Add, read and delete cookies")
    public void cookies() {
        BrowserFeaturesPage page = new BrowserFeaturesPage(getDriver()).open().addCookie("lesson", "cookies");
        assertThat(page.cookieValue("lesson")).isEqualTo("cookies");
        assertThat(page.deleteAllCookies().cookieCount()).isZero();
    }

    @Test(groups = {"local", "live"}, description = "Local and session storage survive a reload")
    public void storage() {
        BrowserFeaturesPage page = new BrowserFeaturesPage(getDriver()).open().storeAndReload("theme", "dark");
        assertThat(page.localStorageItem("theme")).isEqualTo("dark");
        assertThat(page.sessionStorageItem("theme")).isEqualTo("dark");
    }

    @Test(groups = {"local", "live"}, description = "Window, element and Base64 screenshots")
    public void screenshots() throws IOException {
        BrowserFeaturesPage page = new BrowserFeaturesPage(getDriver()).open();
        byte[] window = page.saveWindowScreenshot("BrowserFeaturesTest-window.png");
        byte[] heading = page.headingScreenshot();
        assertThat(window).startsWith(PNG);
        assertThat(heading).startsWith(PNG);
        assertThat(heading.length).isLessThan(window.length);
        assertThat(Base64.getDecoder().decode(page.base64Screenshot())).startsWith(PNG);
    }

    @Test(groups = {"local", "live"}, description = "Broken links answer 4xx or 5xx; follow a link by its text")
    public void links() throws IOException, InterruptedException {
        LinksAndImagesPage page = new LinksAndImagesPage(getDriver()).openStatusCodes();
        Map<String, Integer> statuses = page.statusOfEveryLink();
        assertThat(statuses).containsKeys("200", "404");
        statuses.forEach((text, status) -> assertThat(status >= 400).as("link %s answered %d", text, status)
                .isEqualTo(text.startsWith("4") || text.startsWith("5")));
        assertThat(page.follow("200")).contains("This page returned a 200 status code.");
    }

    @Test(groups = {"local", "live"}, description = "Two of three images are broken")
    public void brokenImages() {
        LinksAndImagesPage page = new LinksAndImagesPage(getDriver()).openBrokenImages();
        assertThat(page.imageCount()).isEqualTo(3);
        assertThat(page.brokenImageCount()).isEqualTo(2);
    }

    @Test(groups = {"local", "live"}, description = "The page shows the position we set")
    public void geolocation() {
        String[] position = new GeolocationPage(getDriver()).open().pretendToBeAt(51.5072, -0.1276).whereAmI();
        assertThat(position).containsExactly("51.5072", "-0.1276");
    }
}
