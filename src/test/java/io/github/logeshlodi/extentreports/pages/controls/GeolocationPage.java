package io.github.logeshlodi.extentreports.pages.controls;

import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chromium.HasCdp;

/**
 * the-internet's geolocation page ("Where am I?"). Chrome and Edge take a position through the
 * DevTools protocol ({@link HasCdp}): grant the permission so no prompt blocks the test, then set
 * the position. Other browsers (and the Grid) get a small JavaScript stand-in for
 * {@code navigator.geolocation}.
 */
public class GeolocationPage extends ControlsPage {

    public GeolocationPage(WebDriver driver) {
        super(driver);
    }

    public GeolocationPage open() {
        openPage("controls.geolocation.url", "the-internet/geolocation.html");
        waitVisibility(By.xpath("//button[normalize-space()='Where am I?']"));
        return this;
    }

    public GeolocationPage pretendToBeAt(double latitude, double longitude) {
        if (driver instanceof HasCdp devTools) {
            step("Set the position " + latitude + ", " + longitude + " through DevTools");
            devTools.executeCdpCommand("Browser.grantPermissions", Map.of("permissions", List.of("geolocation")));
            devTools.executeCdpCommand("Emulation.setGeolocationOverride",
                    Map.of("latitude", latitude, "longitude", longitude, "accuracy", 100));
        } else {
            step("Replace navigator.geolocation with a stand-in at " + latitude + ", " + longitude);
            ((JavascriptExecutor) driver).executeScript(
                    "const position = { coords: { latitude: arguments[0], longitude: arguments[1], accuracy: 100 } };"
                            + "navigator.geolocation.getCurrentPosition = function (success) { success(position); };",
                    latitude, longitude);
        }
        return this;
    }

    /** Presses "Where am I?" and returns the latitude and longitude the page shows. */
    public String[] whereAmI() {
        step("Press 'Where am I?'");
        click(By.xpath("//button[normalize-space()='Where am I?']"));
        String latitude = readText(By.id("lat-value"));
        String longitude = readText(By.id("long-value"));
        checked("The page shows " + latitude + ", " + longitude);
        return new String[] { latitude, longitude };
    }
}
