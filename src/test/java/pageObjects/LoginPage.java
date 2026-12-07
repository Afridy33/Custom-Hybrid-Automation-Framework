package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage
{
    public LoginPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(id = "input-email")
    WebElement txtEmailAddress;

    @FindBy(id = "input-password")
    WebElement txtPassword;

    @FindBy(xpath = "//input[@value='Login']")
    WebElement lnkLogin;

    @FindBy(xpath = "//div[@class='form-group']/a[normalize-space()='Forgotten Password']")
    WebElement lnkForgottenPassword;

    @FindBy(xpath = "//div[@class='well']//a[normalize-space()='Continue']")
    WebElement btnNewCustomerContinue;

    public void setTxtEmailAddress(String emailAddress)
    {
        type(txtEmailAddress, emailAddress);
    }

    public void setTxtPassword(String password)
    {
        type(txtPassword, password);
    }

    public void clickLogin()
    {
        click(lnkLogin);
    }

    public void login(String email, String password)
    {
        setTxtEmailAddress(email);
        setTxtPassword(password);
        clickLogin();
    }

    public String getWarningMessage()
    {
        return waitForText(By.xpath("//div[contains(@class,'alert-danger')]"));
    }

    public String getPasswordFieldType()
    {
        return txtPassword.getAttribute("type");
    }

    public void clickForgottenPassword()
    {
        click(lnkForgottenPassword);
    }

    public void clickNewCustomerContinue()
    {
        click(btnNewCustomerContinue);
    }
}
