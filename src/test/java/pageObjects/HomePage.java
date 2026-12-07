package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class HomePage extends BasePage
{
    public HomePage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//span[normalize-space()='My Account']")
    WebElement lnkMyAccount;

    @FindBy(xpath = "//ul[@class='dropdown-menu dropdown-menu-right']//a[normalize-space()='Register']")
    WebElement lnkRegister;

    @FindBy(xpath = "//ul[@class='dropdown-menu dropdown-menu-right']//a[normalize-space()='Login']")
    WebElement lnkLogin;

    @FindBy(name = "search")
    WebElement txtSearch;

    @FindBy(xpath = "//div[@id='search']//button")
    WebElement btnSearch;

    @FindBy(xpath = "//a[@title='Shopping Cart']")
    WebElement lnkShoppingCart;

    @FindBy(xpath = "//a[@title='Checkout']")
    WebElement lnkCheckout;

    @FindBy(id = "wishlist-total")
    WebElement lnkWishList;

    @FindBy(xpath = "//div[@id='cart']/button")
    WebElement btnCartDropdown;

    @FindBy(id = "cart-total")
    WebElement txtCartTotal;

    @FindBy(xpath = "//div[@id='logo']//a")
    WebElement lnkLogo;

    @FindBy(xpath = "//div[contains(@class,'product-layout')]//div[@class='caption']//h4/a")
    List<WebElement> featuredProducts;

    public void clickMyAccount()
    {
        click(lnkMyAccount);
    }

    public void clickRegister()
    {
        click(lnkRegister);
    }

    public void clickLogin()
    {
        click(lnkLogin);
    }

    public void searchFor(String term)
    {
        type(txtSearch, term);
        click(btnSearch);
    }

    public void clickShoppingCart()
    {
        click(lnkShoppingCart);
    }

    public void clickCheckout()
    {
        click(lnkCheckout);
    }

    public void clickWishList()
    {
        click(lnkWishList);
    }

    public String getWishListHeaderText()
    {
        return lnkWishList.getText().trim();
    }

    public String getCartTotalText()
    {
        return textOf(txtCartTotal);
    }

    /** The header cart text is refreshed by AJAX a moment after "Add to Cart" - wait for it. */
    public boolean waitForCartTotalToContain(String fragment)
    {
        try
        {
            return wait.until(ExpectedConditions.textToBePresentInElement(txtCartTotal, fragment));
        }
        catch (Exception e)
        {
            return false;
        }
    }

    public String openCartDropdownAndGetText()
    {
        click(btnCartDropdown);
        return waitForText(By.xpath("//div[@id='cart']//ul[contains(@class,'dropdown-menu')]"));
    }

    public void clickLogo()
    {
        click(lnkLogo);
    }

    public List<String> getFeaturedProductNames()
    {
        return textsOf(featuredProducts);
    }

    public void openFeaturedProduct(int index)
    {
        click(featuredProducts.get(index));
    }
}
