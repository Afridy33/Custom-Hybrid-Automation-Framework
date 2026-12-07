package testBase;

import org.apache.commons.lang3.RandomStringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import pageObjects.AccountRegistrationPage;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccount;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.util.Date;
import java.util.Properties;

/**
 * Parent of every test class.
 * - Reads config.properties (URL, browser, timeouts, test account, test products)
 * - Starts Chrome / Firefox / Edge (browser chosen by -Dbrowser, the TestNG xml, or config.properties)
 * - Gives every test a clean session (cookies cleared, home page opened)
 * - Shared helpers: random data, login, register, open product, screenshots
 */
public class BaseClass
{
    public WebDriver driver;
    public Properties p;
    public Logger logger = LogManager.getLogger(this.getClass());
    public String browserName;

    @BeforeClass(alwaysRun = true)
    @Parameters({"os", "browser"})
    public void setup(@Optional("") String os, @Optional("") String br) throws IOException
    {
        p = new Properties();
        try (FileReader file = new FileReader(
                "." + File.separator + "src" + File.separator + "test" + File.separator
                        + "resources" + File.separator + "config.properties"))
        {
            p.load(file);
        }

        browserName = firstNonBlank(System.getProperty("browser"), br, p.getProperty("browser"), "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(firstNonBlank(System.getProperty("headless"), p.getProperty("headless"), "false"));

        switch (browserName)
        {
            case "chrome":
                ChromeOptions chromeOptions = new ChromeOptions();
                if (headless) chromeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                driver = new ChromeDriver(chromeOptions);
                break;

            case "edge":
                EdgeOptions edgeOptions = new EdgeOptions();
                if (headless) edgeOptions.addArguments("--headless=new", "--window-size=1920,1080");
                driver = new EdgeDriver(edgeOptions);
                break;

            case "firefox":
                FirefoxOptions firefoxOptions = new FirefoxOptions();
                if (headless) firefoxOptions.addArguments("-headless", "--width=1920", "--height=1080");
                driver = new FirefoxDriver(firefoxOptions);
                break;

            default:
                throw new IllegalArgumentException("Invalid browser name: '" + browserName + "'. Use chrome, firefox or edge.");
        }

        logger.info("Started {} (headless={}) for {}", browserName, headless, getClass().getSimpleName());

        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(Long.parseLong(p.getProperty("implicitWait", "5"))));
        driver.manage().window().maximize();
        driver.get(p.getProperty("appURL"));
    }

    /** Every test starts logged out, with an empty guest cart, on the home page. */
    @BeforeMethod(alwaysRun = true)
    public void resetSession()
    {
        driver.get(p.getProperty("appURL"));
        driver.manage().deleteAllCookies();
        driver.get(p.getProperty("appURL"));
    }

    @AfterClass(alwaysRun = true)
    public void tearDown()
    {
        if (driver != null)
        {
            driver.quit();
        }
    }

    // ---------------------------------------------------------------- data helpers

    public String randomString()
    {
        return RandomStringUtils.randomAlphabetic(5);
    }

    public String randomNumber()
    {
        return RandomStringUtils.randomNumeric(10);
    }

    public String randomEmail()
    {
        return "qa" + RandomStringUtils.randomAlphanumeric(8).toLowerCase() + System.currentTimeMillis() % 100000 + "@mailinator.com";
    }

    public String randomPassword()
    {
        return "Qa@" + RandomStringUtils.randomAlphanumeric(6);
    }

    // ---------------------------------------------------------------- flow helpers

    public String url(String route)
    {
        return p.getProperty("appURL") + "index.php?route=" + route;
    }

    public void openProduct(String productId)
    {
        driver.get(url("product/product&product_id=" + productId));
    }

    public String primaryProductId()   { return p.getProperty("product.primary.id"); }
    public String primaryProductName() { return p.getProperty("product.primary.name"); }
    public String secondaryProductId()   { return p.getProperty("product.secondary.id"); }
    public String secondaryProductName() { return p.getProperty("product.secondary.name"); }

    /** Logs in through the UI and returns true when the My Account page is shown. */
    public boolean loginAs(String email, String password)
    {
        HomePage hp = new HomePage(driver);
        hp.clickMyAccount();
        hp.clickLogin();

        LoginPage lp = new LoginPage(driver);
        lp.login(email, password);

        return new MyAccount(driver).isDisplayedMyAccount();
    }

    /**
     * Registers a brand-new account through the UI, logs out, and returns {email, password}.
     * Used by account/wishlist tests so parallel browsers never share state.
     */
    public String[] registerNewAccount()
    {
        String email = randomEmail();
        String password = randomPassword();

        HomePage hp = new HomePage(driver);
        hp.clickMyAccount();
        hp.clickRegister();

        AccountRegistrationPage reg = new AccountRegistrationPage(driver);
        reg.register(randomString().toUpperCase(), randomString().toUpperCase(), email, randomNumber(), password, password, true);

        String msg = reg.getConfirmationMsg();
        if (!"Your Account Has Been Created!".equals(msg))
        {
            throw new IllegalStateException("Could not create test account " + email + " - page said: " + msg);
        }
        logger.info("Registered test account {}", email);

        driver.get(url("account/logout"));
        return new String[]{email, password};
    }

    /** Saves a screenshot to ./screenshots and returns its path. */
    public String captureScreen(String name) throws IOException
    {
        String timeStamp = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
        File source = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
        Path target = Path.of(System.getProperty("user.dir"), "screenshots", name + "_" + browserName + "_" + timeStamp + ".png");
        Files.createDirectories(target.getParent());
        Files.copy(source.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
        return target.toString();
    }

    private static String firstNonBlank(String... values)
    {
        for (String v : values)
        {
            if (v != null && !v.trim().isEmpty()) return v.trim();
        }
        return null;
    }
}
