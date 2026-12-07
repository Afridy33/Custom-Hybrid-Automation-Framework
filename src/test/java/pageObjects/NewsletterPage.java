package pageObjects;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class NewsletterPage extends BasePage
{
    public NewsletterPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//input[@name='newsletter'][@value='1']")
    WebElement rdYes;

    @FindBy(xpath = "//input[@name='newsletter'][@value='0']")
    WebElement rdNo;

    @FindBy(xpath = "//input[@value='Continue']")
    WebElement btnContinue;

    public void subscribe(boolean yes)
    {
        click(yes ? rdYes : rdNo);
        click(btnContinue);
    }

    public boolean isSubscribed()
    {
        return rdYes.isSelected();
    }
}
