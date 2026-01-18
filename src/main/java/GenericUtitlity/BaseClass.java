package GenericUtitlity;



import java.io.IOException;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.MutableCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;

import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Parameters;
import org.testng.annotations.Optional;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import ObjectRepository.HomePage;
import ObjectRepository.LoginPage;

public class BaseClass {

    // ---------- REPORT ----------
    public static ExtentSparkReporter sparkReporter;
    public static ExtentReports extReport;
    public static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    // ---------- DRIVER ----------
    public static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public FileUtility futil = new FileUtility();
    public WebDriverUtility wutil = new WebDriverUtility();

    public Logger logger = LogManager.getLogger(BaseClass.class);

    // ---------- EXTENT REPORT SETUP ----------
    @BeforeSuite
    public void setupReport() {
        String time = LocalDateTime.now().toString().replace(":", "-");
        sparkReporter = new ExtentSparkReporter("./HTML_Report/" + time + ".html");
        extReport = new ExtentReports();
        extReport.attachReporter(sparkReporter);
    }

    // ---------- SELENIUM GRID BROWSER SETUP ----------
    @Parameters({"browser"})
    @BeforeClass
    public void openBrowser(@Optional("chrome") String browser) throws IOException {

        String url = futil.getReadDatafromProperty("url");

        // Selenium Grid Hub URL
        String gridUrl = "http://localhost:4444/wd/hub";

        MutableCapabilities capabilities = new MutableCapabilities();
        capabilities.setCapability("browserName", browser.toLowerCase());

        WebDriver driver = new RemoteWebDriver(
                new URL(gridUrl),
                capabilities
        );

        tlDriver.set(driver);

        extReport.setSystemInfo("Browser", browser);
        extReport.setSystemInfo("Execution", "Selenium Grid");

        getDriver().manage().window().maximize();
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        getDriver().get(url);
    }

    // ---------- THREAD-SAFE DRIVER ----------
    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    // ---------- LOGIN ----------
    public void performLogin(String email, String password) {

        HomePage hp = new HomePage(getDriver());
        wutil.waitForElementToBeClickable(getDriver(), hp.getloginClick(), 20).click();

        LoginPage lp = new LoginPage(getDriver());
        wutil.waitForElementToBeVisible(getDriver(), lp.getEmailText(), 20).sendKeys(email);
        lp.getPassword().sendKeys(password);
        lp.getLoginButton().click();

        WebElement logout =
                wutil.waitForElementToBeVisible(getDriver(), lp.getLogout(), 20);

        if (logout == null) {
            throw new RuntimeException("Login failed: Logout button not visible");
        }
    }

    // ---------- CLOSE BROWSER ----------
    @AfterClass
    public void closeBrowser() {
        if (getDriver() != null) {
            getDriver().quit();
            tlDriver.remove();
        }
    }

    // ---------- FLUSH REPORT ----------
    @AfterSuite
    public void flushReport() {
        extReport.flush();
    }
}




/*
import java.io.IOException;
import java.time.Duration;
import java.time.LocalDateTime;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;

import org.testng.annotations.AfterClass;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Parameters;
import org.testng.annotations.Optional;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

import ObjectRepository.HomePage;
import ObjectRepository.LoginPage;

public class BaseClass {

    // ---------- REPORT ----------
    public static ExtentSparkReporter sparkReporter;
    public static ExtentReports extReport;
    public static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    // ---------- DRIVER ----------
    public static ThreadLocal<WebDriver> tlDriver = new ThreadLocal<>();

    public FileUtility futil = new FileUtility();
    public WebDriverUtility wutil = new WebDriverUtility();

    public Logger logger = LogManager.getLogger(BaseClass.class);

    // ---------- EXTENT REPORT SETUP ----------
    @BeforeSuite
    public void setupReport() {
        String time = LocalDateTime.now().toString().replace(":", "-");
        sparkReporter = new ExtentSparkReporter("./HTML_Report/" + time + ".html");
        extReport = new ExtentReports();
        extReport.attachReporter(sparkReporter);
    }

    // ---------- BROWSER SETUP ----------
    @Parameters("browser")
    @BeforeClass
    public void openBrowser(@Optional("chrome") String browser) throws IOException {

        String url = futil.getReadDatafromProperty("url");
        WebDriver driver;

        switch (browser.toLowerCase()) {
            case "chrome":
                driver = new ChromeDriver();
                break;

            case "firefox":
                driver = new FirefoxDriver();
                break;

            case "edge":
                driver = new EdgeDriver();
                break;

            default:
                throw new IllegalArgumentException("Browser not supported: " + browser);
        }

        tlDriver.set(driver);

        extReport.setSystemInfo("Browser", browser);

        getDriver().manage().window().maximize();
        getDriver().manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
        getDriver().get(url);
    }

    // ---------- THREAD-SAFE DRIVER ----------
    public static WebDriver getDriver() {
        return tlDriver.get();
    }

    // ---------- LOGIN ----------
    public void performLogin(String email, String password) {

        HomePage hp = new HomePage(getDriver());
        wutil.waitForElementToBeClickable(getDriver(), hp.getloginClick(), 20).click();

        LoginPage lp = new LoginPage(getDriver());
        wutil.waitForElementToBeVisible(getDriver(), lp.getEmailText(), 20).sendKeys(email);
        lp.getPassword().sendKeys(password);
        lp.getLoginButton().click();

        WebElement logout =
                wutil.waitForElementToBeVisible(getDriver(), lp.getLogout(), 20);

        if (logout == null) {
            throw new RuntimeException("Login failed: Logout button not visible");
        }
    }

    // ---------- CLOSE BROWSER ----------
    @AfterClass
    public void closeBrowser() {
        if (getDriver() != null) {
            getDriver().quit();
            tlDriver.remove();
        }
    }

    // ---------- FLUSH REPORT ----------
    @AfterSuite
    public void flushReport() {
        extReport.flush();
    }
}
*/
