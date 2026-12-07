package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class EditAccountPage extends BasePage
{
    public EditAccountPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(id = "input-firstname")
    WebElement txtFirstName;

    @FindBy(id = "input-lastname")
    WebElement txtLastName;

    @FindBy(id = "input-telephone")
    WebElement txtTelephone;

    @FindBy(xpath = "//input[@value='Continue']")
    WebElement btnContinue;

    public String getFirstName()
    {
        return txtFirstName.getAttribute("value");
    }

    public void setFirstName(String name)
    {
        type(txtFirstName, name);
    }

    public void setTelephone(String phone)
    {
        type(txtTelephone, phone);
    }

    public void clickContinue()
    {
        click(btnContinue);
    }

    public String getFieldError(String field)
    {
        return waitForText(By.xpath("//input[@id='input-" + field + "']/following-sibling::div[contains(@class,'text-danger')]"));
    }
}
