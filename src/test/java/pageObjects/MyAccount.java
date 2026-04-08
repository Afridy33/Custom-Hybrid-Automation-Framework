package pageObjects;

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

    @FindBy(xpath = "//div[@class='list-group'] //a[text()='Logout']")
    WebElement lnkLogout;

    public boolean isDisplayedMyAccount()
    {
        try {
            return (txtMyAccount.isDisplayed());
        }
        catch (Exception e)
        {
            return false;
        }
    }

    public void clkLogout()
    {
        lnkLogout.click();
    }

}
