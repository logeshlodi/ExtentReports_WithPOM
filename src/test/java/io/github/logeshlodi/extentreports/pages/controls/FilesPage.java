package io.github.logeshlodi.extentreports.pages.controls;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.FluentWait;

/**
 * Selenium's upload and download pages. Upload: send the files' absolute paths (one per line) to
 * the {@code <input type="file">}; never click it, that opens the operating system's dialog. On a
 * Grid a {@link LocalFileDetector} copies the files over first. Download: Chrome and Edge are told
 * through the DevTools protocol ({@link HasCdp}) to save into a folder of ours; for other browsers
 * and the Grid the link's file is fetched with Java's {@link HttpClient}. Either way the file is
 * checked. The upload only chooses the files; nothing is sent to the site.
 */
public class FilesPage extends ControlsPage {

    public FilesPage(WebDriver driver) {
        super(driver);
    }

    public FilesPage openUpload() {
        openPage("controls.upload.url", "seleniumdev/upload.html");
        waitVisibility(By.id("upload"));
        return this;
    }

    /** Chooses the files and returns the names the input holds. */
    public List<String> chooseFiles(Path... files) {
        if (driver.getClass() == RemoteWebDriver.class) {
            ((RemoteWebDriver) driver).setFileDetector(new LocalFileDetector());
        }
        WebElement input = driver.findElement(By.id("upload"));
        String paths = Arrays.stream(files).map(file -> file.toAbsolutePath().toString()).collect(Collectors.joining("\n"));
        step("Choose " + files.length + " files");
        input.sendKeys(paths);
        @SuppressWarnings("unchecked")
        List<String> names = (List<String>) ((JavascriptExecutor) driver)
                .executeScript("return Array.from(arguments[0].files).map(f => f.name);", input);
        checked("The input holds " + names);
        return names;
    }

    public FilesPage openDownloads() {
        openPage("controls.downloads.url", "seleniumdev/downloads/download.html");
        waitVisibility(By.linkText("File 1"));
        return this;
    }

    /** Downloads "File 1" (file_1.txt) into {@code folder} and returns what it holds. */
    public String downloadFirstFile(Path folder) throws IOException, InterruptedException {
        WebElement link = driver.findElement(By.linkText("File 1"));
        if (driver instanceof HasCdp devTools) {
            devTools.executeCdpCommand("Browser.setDownloadBehavior",
                    Map.of("behavior", "allow", "downloadPath", folder.toAbsolutePath().toString()));
            step("Click 'File 1'; the browser saves it in " + folder);
            link.click();
            Path file = folder.resolve("file_1.txt");
            new FluentWait<>(file).withTimeout(Duration.ofSeconds(20)).pollingEvery(Duration.ofMillis(250))
                    .until(path -> Files.isRegularFile(path) && path.toFile().length() > 0);
            checked("Downloaded " + file.getFileName() + " (" + Files.size(file) + " bytes)");
            return Files.readString(file);
        }
        step("Fetch the link's file over HTTP (this browser can't be told where to save)");
        HttpResponse<String> response = HttpClient.newHttpClient().send(
                HttpRequest.newBuilder(URI.create(link.getDomProperty("href"))).timeout(Duration.ofSeconds(20)).build(),
                HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("The link answered " + response.statusCode());
        }
        checked("Fetched the file (" + response.body().length() + " characters)");
        return response.body();
    }
}
