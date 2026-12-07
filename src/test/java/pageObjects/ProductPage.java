package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class ProductPage extends BasePage
{
    public ProductPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//div[@id='content']//h1")
    WebElement txtProductName;

    @FindBy(xpath = "//div[@id='content']//ul[@class='list-unstyled']//h2")
    WebElement txtPrice;

    @FindBy(xpath = "//div[@id='content']//ul[@class='list-unstyled']/li[contains(.,'Availability')]")
    WebElement txtAvailability;

    @FindBy(id = "input-quantity")
    WebElement txtQuantity;

    @FindBy(id = "button-cart")
    WebElement btnAddToCart;

    @FindBy(xpath = "//div[@id='content']//button[contains(@onclick,'wishlist.add')]")
    WebElement btnAddToWishList;

    @FindBy(xpath = "//div[@id='content']//button[contains(@onclick,'compare.add')]")
    WebElement btnAddToCompare;

    @FindBy(xpath = "//a[@href='#tab-description']")
    WebElement tabDescription;

    @FindBy(id = "tab-description")
    WebElement pnlDescription;

    @FindBy(xpath = "//a[@href='#tab-review']")
    WebElement tabReview;

    @FindBy(id = "input-name")
    WebElement txtReviewName;

    @FindBy(id = "input-review")
    WebElement txtReviewText;

    @FindBy(id = "button-review")
    WebElement btnReviewContinue;

    public String getProductName()
    {
        return textOf(txtProductName);
    }

    public String getPrice()
    {
        return textOf(txtPrice);
    }

    public String getAvailability()
    {
        return textOf(txtAvailability);
    }

    public boolean isInStock()
    {
        return getAvailability().contains("In Stock");
    }

    public void setQuantity(int qty)
    {
        type(txtQuantity, String.valueOf(qty));
    }

    public void clickAddToCart()
    {
        click(btnAddToCart);
    }

    public void clickAddToWishList()
    {
        click(btnAddToWishList);
    }

    public void clickAddToCompare()
    {
        click(btnAddToCompare);
    }

    public String getSuccessMessage()
    {
        return waitForText(By.xpath("//div[contains(@class,'alert-success')]"));
    }

    public String openDescriptionTabAndGetText()
    {
        click(tabDescription);
        return textOf(pnlDescription);
    }

    public void openReviewTab()
    {
        click(tabReview);
    }

    /** rating 1-5, or 0 to leave the rating empty. */
    public void writeReview(String name, String text, int rating)
    {
        openReviewTab();
        type(txtReviewName, name);
        type(txtReviewText, text);
        if (rating > 0)
        {
            click(Driver.findElement(By.xpath("//input[@name='rating'][@value='" + rating + "']")));
        }
        click(btnReviewContinue);
    }

    public String getReviewAlert()
    {
        return waitForText(By.xpath("//form[@id='form-review']//div[contains(@class,'alert')]"));
    }
}
