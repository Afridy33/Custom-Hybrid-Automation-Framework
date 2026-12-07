package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SearchResultsPage extends BasePage
{
    public SearchResultsPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//div[@id='content']/h1")
    WebElement txtHeading;

    @FindBy(xpath = "//div[@class='product-thumb']//h4/a")
    List<WebElement> productNames;

    @FindBy(xpath = "//div[@class='product-thumb']//p[@class='price']")
    List<WebElement> productPrices;

    @FindBy(xpath = "//div[contains(@class,'product-layout')]")
    List<WebElement> productLayouts;

    @FindBy(id = "input-search")
    WebElement txtSearchCriteria;

    @FindBy(id = "description")
    WebElement cbSearchInDescription;

    @FindBy(name = "category_id")
    WebElement drpCategory;

    @FindBy(id = "button-search")
    WebElement btnSearch;

    @FindBy(id = "input-sort")
    WebElement drpSort;

    @FindBy(id = "list-view")
    WebElement btnListView;

    @FindBy(id = "grid-view")
    WebElement btnGridView;

    public String getHeading()
    {
        return textOf(txtHeading);
    }

    public List<String> getProductNames()
    {
        return textsOf(productNames);
    }

    public int getResultCount()
    {
        return productNames.size();
    }

    public boolean isNoResultsMessageShown()
    {
        return !waitForText(By.xpath("//div[@id='content']//p[contains(normalize-space(),'There is no product that matches the search criteria.')]")).isEmpty();
    }

    /** First price shown on each card (the special price when there is one). */
    public List<Double> getProductPrices()
    {
        List<Double> prices = new ArrayList<>();
        Pattern money = Pattern.compile("\\$([\\d,]+\\.\\d{2})");
        for (WebElement price : productPrices)
        {
            Matcher m = money.matcher(price.getText());
            if (m.find())
            {
                prices.add(Double.parseDouble(m.group(1).replace(",", "")));
            }
        }
        return prices;
    }

    public void searchAgain(String term, boolean inDescriptions, String categoryVisibleText)
    {
        type(txtSearchCriteria, term);
        if (inDescriptions && !cbSearchInDescription.isSelected())
        {
            click(cbSearchInDescription);
        }
        if (categoryVisibleText != null)
        {
            new Select(drpCategory).selectByVisibleText(categoryVisibleText);
        }
        click(btnSearch);
    }

    /** e.g. "Name (A - Z)", "Name (Z - A)", "Price (Low > High)" as shown in the dropdown. */
    public void sortBy(String visibleText)
    {
        new Select(drpSort).selectByVisibleText(visibleText);
        wait.until(ExpectedConditions.urlContains("sort="));
    }

    public void switchToListView()
    {
        click(btnListView);
    }

    public void switchToGridView()
    {
        click(btnGridView);
    }

    public boolean isListView()
    {
        return !productLayouts.isEmpty() && productLayouts.get(0).getAttribute("class").contains("product-list");
    }

    public boolean isGridView()
    {
        return !productLayouts.isEmpty() && productLayouts.get(0).getAttribute("class").contains("product-grid");
    }

    public void openProduct(String name)
    {
        click(Driver.findElement(By.linkText(name)));
    }

    public void addToWishListFromResult(String name)
    {
        WebElement btn = Driver.findElement(By.xpath("//div[@class='product-thumb'][.//h4/a[normalize-space()='" + name + "']]//button[contains(@onclick,'wishlist.add')]"));
        click(btn);
    }

    public void addToCartFromResult(String name)
    {
        WebElement btn = Driver.findElement(By.xpath("//div[@class='product-thumb'][.//h4/a[normalize-space()='" + name + "']]//button[contains(@onclick,'cart.add')]"));
        click(btn);
    }
}
