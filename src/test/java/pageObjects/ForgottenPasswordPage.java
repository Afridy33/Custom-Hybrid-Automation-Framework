package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class ForgottenPasswordPage extends BasePage
{
    public ForgottenPasswordPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(id = "input-email")
    WebElement txtEmail;

    @FindBy(xpath = "//input[@value='Continue']")
    WebElement btnContinue;

    public void requestReset(String email)
    {
        type(txtEmail, email);
        click(btnContinue);
    }

    public String getWarningMessage()
    {
        return waitForText(By.xpath("//div[contains(@class,'alert-danger')]"));
    }
}
