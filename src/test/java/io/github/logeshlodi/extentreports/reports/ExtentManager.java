package io.github.logeshlodi.extentreports.reports;

import java.nio.file.Path;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import io.github.logeshlodi.extentreports.config.Config;
import io.github.logeshlodi.extentreports.driver.DriverFactory;

/**
 * Holds the one ExtentReports instance for the whole run.
 *
 * <p>Why a lazy holder: the report must be created once and shared by all threads. The
 * "initialization-on-demand holder" idiom gives a thread-safe singleton without locks.
 * The old version attached a new Spark reporter on every call, which is why it was rewritten.
 *
 * <p>The HTML report is written to target/extent-reports/extent-report.html, inside target/
 * so it is never committed by mistake. Change it with -Dextent.report.path=...
 */
public final class ExtentManager {

    public static final String DEFAULT_REPORT_PATH = "target/extent-reports/extent-report.html";

    private ExtentManager() {
    }

    private static final class Holder {
        private static final ExtentReports INSTANCE = create();
    }

    public static ExtentReports getExtentReports() {
        return Holder.INSTANCE;
    }

    public static Path reportPath() {
        return Path.of(Config.get("extent.report.path", DEFAULT_REPORT_PATH));
    }

    private static ExtentReports create() {
        ExtentSparkReporter spark = new ExtentSparkReporter(reportPath().toFile());
        spark.config().setDocumentTitle("ExtentReports with POM");
        spark.config().setReportName("Selenium + TestNG + ExtentReports learning project");
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setTimeStampFormat("yyyy-MM-dd HH:mm:ss");

        ExtentReports extent = new ExtentReports();
        extent.attachReporter(spark);
        extent.setSystemInfo("Author", "Logesh V");
        extent.setSystemInfo("Pattern reference", "SW Test Academy, Extent Reports with TestNG");
        extent.setSystemInfo("OS", System.getProperty("os.name"));
        extent.setSystemInfo("Java", System.getProperty("java.version"));
        extent.setSystemInfo("Browser", DriverFactory.browserName());
        return extent;
    }
}
