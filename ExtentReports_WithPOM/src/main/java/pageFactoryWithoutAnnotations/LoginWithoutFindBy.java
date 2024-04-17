package pageFactoryWithoutAnnotations;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.support.PageFactory;
import org.testng.annotations.Test;

public class LoginWithoutFindBy {

	public static WebElement username;
	public static WebElement password;
	// public static WebElement btnLogin;

	@Test
	public void login() {

		// System.setProperty("webdriver.chrome.logfile", "chromedriver.log");

		WebDriver driver = new ChromeDriver();
		driver.manage().window().maximize();
		driver.get("https://opensource-demo.orangehrmlive.com/");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(300));

		PageFactory.initElements(driver, LoginWithoutFindBy.class);

		username.sendKeys("Admin1");

		password.sendKeys("admin");

		// btnLogin.click();

		driver.quit();

	}

}
