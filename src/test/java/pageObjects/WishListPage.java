package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class WishListPage extends BasePage
{
    public WishListPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//div[@class='table-responsive']//tbody/tr/td[2]/a")
    List<WebElement> productNames;

    private static final By REMOVE_LINKS = By.xpath("//div[@class='table-responsive']//a[contains(@href,'remove=')]");

    public String getHeading()
    {
        return waitForText(By.xpath("//div[@id='content']/h2"));
    }

    public boolean isEmpty()
    {
        return waitForText(By.xpath("//div[@id='content']/p")).contains("Your wish list is empty.");
    }

    public List<String> getProductNames()
    {
        return textsOf(productNames);
    }

    public boolean containsProduct(String name)
    {
        return getProductNames().contains(name);
    }

    public void removeProduct(String name)
    {
        click(Driver.findElement(By.xpath("//div[@class='table-responsive']//tr[td[2]/a[normalize-space()='" + name + "']]//a[contains(@href,'remove=')]")));
    }

    public void addToCart(String name)
    {
        click(Driver.findElement(By.xpath("//div[@class='table-responsive']//tr[td[2]/a[normalize-space()='" + name + "']]//button[contains(@onclick,'cart.add')]")));
    }

    /** Removes everything so each test starts with an empty wish list. */
    public void clearAll()
    {
        List<WebElement> links = Driver.findElements(REMOVE_LINKS);
        while (!links.isEmpty())
        {
            Driver.get(links.get(0).getAttribute("href"));
            links = Driver.findElements(REMOVE_LINKS);
        }
    }

    public String getSuccessMessage()
    {
        return waitForText(By.xpath("//div[contains(@class,'alert-success')]"));
    }
}
