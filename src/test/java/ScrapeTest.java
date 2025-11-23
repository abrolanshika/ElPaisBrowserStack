package Tests;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import java.net.URL;
import java.util.HashMap;

public class ScrapeTest {

    WebDriver driver;

    @Parameters({ "os", "osVersion", "browser", "browserVersion", "device" })
    @BeforeMethod
    public void setup(String os, String osVersion, String browser, String browserVersion, String device) throws Exception {

        String username = "anshikaabrol_QRY2cg";
        String accessKey = "5JetL3wd8igyGHGWZ5F9";

        HashMap<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("projectName", "AutomationAssignment");
        bstackOptions.put("sessionName", "Opinion Scraping Test");
        bstackOptions.put("buildName", "ElPais-Scraper");

        if (device != null && !device.trim().isEmpty()) {
            // Mobile
            bstackOptions.put("deviceName", device);
        } else {
            // Desktop
            bstackOptions.put("platformName", os + " " + osVersion);
            bstackOptions.put("browserVersion", browserVersion);
        }

        // ---- SELECT OPTIONS BASED ON BROWSER ----
        RemoteWebDriver remoteWebDriver;

        switch (browser.toLowerCase()) {
            case "chrome":
                ChromeOptions chrome = new ChromeOptions();
                chrome.setCapability("bstack:options", bstackOptions);
                remoteWebDriver = new RemoteWebDriver(
                        new URL("https://" + username + ":" + accessKey + "@hub-cloud.browserstack.com/wd/hub"), chrome);
                break;

            case "firefox":
                FirefoxOptions firefox = new FirefoxOptions();
                firefox.setCapability("bstack:options", bstackOptions);
                remoteWebDriver = new RemoteWebDriver(
                        new URL("https://" + username + ":" + accessKey + "@hub-cloud.browserstack.com/wd/hub"), firefox);
                break;

            case "safari":
                SafariOptions safari = new SafariOptions();
                safari.setCapability("bstack:options", bstackOptions);
                remoteWebDriver = new RemoteWebDriver(
                        new URL("https://" + username + ":" + accessKey + "@hub-cloud.browserstack.com/wd/hub"), safari);
                break;

            default:
                throw new IllegalArgumentException("Invalid browser: " + browser);
        }

        driver = remoteWebDriver;
    }

    @Test
    public void runScraperTest() throws Exception {
        ElPaisTest.run(driver);
    }
}
