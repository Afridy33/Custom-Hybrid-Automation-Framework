package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class AccountRegistrationPage extends BasePage
{
    public AccountRegistrationPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(id = "input-firstname")
    WebElement txtFirstName;

    @FindBy(id = "input-lastname")
    WebElement txtLastName;

    @FindBy(id = "input-email")
    WebElement txtEmail;

    @FindBy(id = "input-telephone")
    WebElement txtTelephone;

    @FindBy(id = "input-password")
    WebElement txtPassword;

    @FindBy(id = "input-confirm")
    WebElement txtConfirmPassword;

    @FindBy(xpath = "//input[@name='newsletter'][@value='1']")
    WebElement rdNewsletterYes;

    @FindBy(xpath = "//input[@name='agree']")
    WebElement cbAgree;

    @FindBy(xpath = "//input[@value='Continue']")
    WebElement lkContinue;

    @FindBy(xpath = "//h1[normalize-space()='Your Account Has Been Created!']")
    WebElement AccCreatedMsg;

    @FindBy(xpath = "//div[@id='content']//p/a[normalize-space()='login page']")
    WebElement lnkLoginPage;

    public void setTxtFirstName(String fName)
    {
        type(txtFirstName, fName);
    }

    public void setTxtLastName(String lName)
    {
        type(txtLastName, lName);
    }

    public void setTxtEmail(String email)
    {
        type(txtEmail, email);
    }

    public void setTxtTelephone(String telephone)
    {
        type(txtTelephone, telephone);
    }

    public void setTxtPassword(String pwd)
    {
        type(txtPassword, pwd);
    }

    public void setTxtConfirmPassword(String pwd)
    {
        type(txtConfirmPassword, pwd);
    }

    public void selectNewsletterYes()
    {
        click(rdNewsletterYes);
    }

    public void setCbAgree()
    {
        click(cbAgree);
    }

    public void setLkContinue()
    {
        click(lkContinue);
    }

    /** Fills the whole form and submits it. */
    public void register(String fName, String lName, String email, String phone, String pwd, String confirm, boolean agree)
    {
        setTxtFirstName(fName);
        setTxtLastName(lName);
        setTxtEmail(email);
        setTxtTelephone(phone);
        setTxtPassword(pwd);
        setTxtConfirmPassword(confirm);
        if (agree)
        {
            setCbAgree();
        }
        setLkContinue();
    }

    public String getConfirmationMsg()
    {
        try
        {
            return AccCreatedMsg.getText();
        }
        catch (Exception e)
        {
            return e.getMessage();
        }
    }

    /**
     * Inline validation message under a field.
     * @param field one of: firstname, lastname, email, telephone, password, confirm
     */
    public String getFieldError(String field)
    {
        return waitForText(By.xpath("//input[@id='input-" + field + "']/following-sibling::div[contains(@class,'text-danger')]"));
    }

    /** Top-of-page warning (privacy policy, email already registered). */
    public String getWarningMessage()
    {
        return waitForText(By.xpath("//div[contains(@class,'alert-danger')]"));
    }

    public void clickLoginPageLink()
    {
        click(lnkLoginPage);
    }
}
