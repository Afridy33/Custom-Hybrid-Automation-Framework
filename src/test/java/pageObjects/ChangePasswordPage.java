package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class ChangePasswordPage extends BasePage
{
    public ChangePasswordPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(id = "input-password")
    WebElement txtPassword;

    @FindBy(id = "input-confirm")
    WebElement txtConfirm;

    @FindBy(xpath = "//input[@value='Continue']")
    WebElement btnContinue;

    public void changePassword(String password, String confirm)
    {
        type(txtPassword, password);
        type(txtConfirm, confirm);
        click(btnContinue);
    }

    public String getConfirmError()
    {
        return waitForText(By.xpath("//input[@id='input-confirm']/following-sibling::div[contains(@class,'text-danger')]"));
    }

    public String getPasswordError()
    {
        return waitForText(By.xpath("//input[@id='input-password']/following-sibling::div[contains(@class,'text-danger')]"));
    }
}
