package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class MyAccount extends BasePage
{
    public MyAccount(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//h2[text()='My Account']")
    WebElement txtMyAccount;

    @FindBy(xpath = "//div[@class='list-group']//a[text()='Logout']")
    WebElement lnkLogout;

    @FindBy(xpath = "//div[@id='content']//a[normalize-space()='Edit your account information']")
    WebElement lnkEditAccount;

    @FindBy(xpath = "//div[@id='content']//a[normalize-space()='Change your password']")
    WebElement lnkChangePassword;

    @FindBy(xpath = "//div[@id='content']//a[normalize-space()='Modify your address book entries']")
    WebElement lnkAddressBook;

    @FindBy(xpath = "//div[@id='content']//a[normalize-space()='Modify your wish list']")
    WebElement lnkWishList;

    @FindBy(xpath = "//div[@id='content']//a[normalize-space()='View your order history']")
    WebElement lnkOrderHistory;

    @FindBy(xpath = "//div[@id='content']//a[normalize-space()='Subscribe / unsubscribe to newsletter']")
    WebElement lnkNewsletter;

    public boolean isDisplayedMyAccount()
    {
        try
        {
            return txtMyAccount.isDisplayed();
        }
        catch (Exception e)
        {
            return false;
        }
    }

    public void clkLogout()
    {
        click(lnkLogout);
    }

    public boolean isEditAccountLinkShown()   { return isVisible(lnkEditAccount); }
    public boolean isChangePasswordLinkShown() { return isVisible(lnkChangePassword); }
    public boolean isAddressBookLinkShown()   { return isVisible(lnkAddressBook); }
    public boolean isWishListLinkShown()      { return isVisible(lnkWishList); }
    public boolean isOrderHistoryLinkShown()  { return isVisible(lnkOrderHistory); }
    public boolean isNewsletterLinkShown()    { return isVisible(lnkNewsletter); }

    public void clickEditAccount()   { click(lnkEditAccount); }
    public void clickChangePassword() { click(lnkChangePassword); }
    public void clickAddressBook()   { click(lnkAddressBook); }
    public void clickWishList()      { click(lnkWishList); }
    public void clickOrderHistory()  { click(lnkOrderHistory); }
    public void clickNewsletter()    { click(lnkNewsletter); }

    public String getSuccessMessage()
    {
        return waitForText(By.xpath("//div[contains(@class,'alert-success')]"));
    }
}
