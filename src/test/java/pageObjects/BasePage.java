package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Common parent for all page objects: PageFactory init + explicit-wait helpers.
 */
public class BasePage
{
    WebDriver Driver;
    WebDriverWait wait;

    public BasePage(WebDriver driver)
    {
        this.Driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(driver, this);
    }

    protected void click(WebElement element)
    {
        wait.until(ExpectedConditions.elementToBeClickable(element));
        try
        {
            element.click();
        }
        catch (Exception e)
        {
            // Fallback for elements covered by sticky headers / animations (mostly Firefox)
            ((JavascriptExecutor) Driver).executeScript("arguments[0].scrollIntoView({block:'center'}); arguments[0].click();", element);
        }
    }

    protected void type(WebElement element, String text)
    {
        wait.until(ExpectedConditions.visibilityOf(element));
        element.clear();
        if (text != null)
        {
            element.sendKeys(text);
        }
    }

    protected boolean isVisible(WebElement element)
    {
        try
        {
            return element.isDisplayed();
        }
        catch (Exception e)
        {
            return false;
        }
    }

    protected String textOf(WebElement element)
    {
        try
        {
            return wait.until(ExpectedConditions.visibilityOf(element)).getText().trim();
        }
        catch (Exception e)
        {
            return "";
        }
    }

    /** Text of the first visible element matching the locator, waiting for it to appear. */
    protected String waitForText(By locator)
    {
        try
        {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(locator)).getText().trim();
        }
        catch (Exception e)
        {
            return "";
        }
    }

    /** Waits for an alert box (success / danger) whose text contains the given fragment. */
    public String waitForAlertContaining(String fragment)
    {
        By alert = By.xpath("//div[contains(@class,'alert')][contains(normalize-space(.),\"" + fragment + "\")]");
        return waitForText(alert);
    }

    protected List<String> textsOf(List<WebElement> elements)
    {
        List<String> texts = new ArrayList<>();
        for (WebElement e : elements)
        {
            texts.add(e.getText().trim());
        }
        return texts;
    }

    public String getPageTitle()
    {
        return Driver.getTitle();
    }

    public String getCurrentUrl()
    {
        return Driver.getCurrentUrl();
    }

    /** Text of the main H1/H2 heading inside #content. */
    public String getContentHeading()
    {
        return waitForText(By.xpath("(//div[@id='content']//h1 | //div[@id='content']//h2)[1]"));
    }
}
