package io.github.logeshlodi.extentreports.pages.controls;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Links and images on the-internet: the status codes page (links to pages answering 200, 301, 404
 * and 500; the local copy has 200 and 404) and the broken images page (two of three are missing).
 * Each link's address is asked once over HTTP, without following redirects, because a browser
 * hides the status code; a picture that did not load has {@code naturalWidth} 0.
 */
public class LinksAndImagesPage extends ControlsPage {

    public LinksAndImagesPage(WebDriver driver) {
        super(driver);
    }

    public LinksAndImagesPage openStatusCodes() {
        openPage("controls.statuscodes.url", "the-internet/status_codes.html");
        waitVisibility(By.linkText("200"));
        return this;
    }

    /** Link text to the HTTP status its address answers. */
    public Map<String, Integer> statusOfEveryLink() throws IOException, InterruptedException {
        HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).connectTimeout(Duration.ofSeconds(10)).build();
        Map<String, Integer> statuses = new TreeMap<>();
        for (WebElement link : driver.findElements(By.cssSelector(".example ul a"))) {
            HttpRequest request = HttpRequest.newBuilder(URI.create(link.getDomProperty("href"))).timeout(Duration.ofSeconds(20)).build();
            statuses.put(link.getText(), http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode());
        }
        checked("Status of every link: " + statuses);
        return statuses;
    }

    /** Follows a link by its exact text and returns the new page's message. */
    public String follow(String linkText) {
        step("Follow the link '" + linkText + "'");
        click(By.linkText(linkText));
        String text = readText(By.cssSelector(".example p"));
        checked(text);
        return text;
    }

    public LinksAndImagesPage openBrokenImages() {
        openPage("controls.brokenimages.url", "the-internet/broken_images.html");
        waitVisibility(By.cssSelector(".example img"));
        return this;
    }

    public int imageCount() {
        return driver.findElements(By.cssSelector(".example img")).size();
    }

    public long brokenImageCount() {
        List<WebElement> images = driver.findElements(By.cssSelector(".example img"));
        long broken = images.stream().filter(image -> !(Boolean) ((JavascriptExecutor) driver)
                .executeScript("return arguments[0].complete && arguments[0].naturalWidth > 0;", image)).count();
        checked(broken + " of " + images.size() + " images did not load");
        return broken;
    }
}
