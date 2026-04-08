package pageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.security.PublicKey;



public class AccountRegistrationPage extends BasePage
{


    public AccountRegistrationPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath="//input[@id='input-firstname']")
    WebElement txtFirstName;

    @FindBy(xpath = "//input[@id='input-lastname']")
    WebElement txtLastName;

    @FindBy(xpath = "//input[@id='input-email']")
    WebElement txtEmail;

    @FindBy(xpath = "//input[@id='input-telephone']")
    WebElement txtTelephone;

    @FindBy(xpath = "//input[@id='input-password']")
    WebElement txtPassword;

    @FindBy(xpath = "//input[@id='input-confirm']")
    WebElement txtConfirmPassword;

    @FindBy(xpath = "//input[@name='agree']")
    WebElement cbAgree;

    @FindBy(xpath = "//input[@value='Continue']")
    WebElement lkContinue;

    @FindBy(xpath = "//h1[normalize-space()='Your Account Has Been Created!']")
    WebElement AccCreatedMsg;


    public void setTxtFirstName(String fName)
    {
        txtFirstName.sendKeys(fName);
    }

    public void setTxtLastName(String lName)
    {
        txtLastName.sendKeys(lName);
    }

    public void setTxtEmail(String email)
    {
        txtEmail.sendKeys(email);
    }

    public void setTxtTelephone(String telephone)
    {
        txtTelephone.sendKeys(telephone);
    }

    public void setTxtPassword(String pwd)
    {
        txtPassword.sendKeys(pwd);
    }

    public void setTxtConfirmPassword(String pwd)
    {
        txtConfirmPassword.sendKeys(pwd);
    }

    public void setCbAgree()
    {
        cbAgree.click();
    }

    public void setLkContinue()
    {
        lkContinue.click();
    }

    public String getConfirmationMsg()
    {
        try {
            return (AccCreatedMsg.getText());
        } catch (Exception e)
        {
            return (e.getMessage());
        }

    }


}
