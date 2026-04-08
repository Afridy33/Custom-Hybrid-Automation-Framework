package pageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage
{
    public LoginPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//input[@placeholder = 'E-Mail Address']")
    WebElement txtEmailAddress;

    @FindBy(xpath= "//input[@placeholder = 'Password']")
    WebElement txtPassword;

    @FindBy(xpath= "//input[@value= 'Login']")
    WebElement lnkLogin;

    public void setTxtEmailAddress(String emailAddress)
    {
        txtEmailAddress.sendKeys(emailAddress);
    }

    public void setTxtPassword(String password)
    {
        txtPassword.sendKeys(password);
    }

    public void clickLogin()
    {
        lnkLogin.click();
    }

}
