package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class CheckoutPage extends BasePage
{
    public CheckoutPage(WebDriver driver)
    {
        super(driver);
    }

    @FindBy(xpath = "//input[@name='account'][@value='guest']")
    WebElement rdGuestCheckout;

    @FindBy(xpath = "//input[@name='account'][@value='register']")
    WebElement rdRegisterAccount;

    @FindBy(id = "button-account")
    WebElement btnAccountContinue;

    @FindBy(xpath = "//div[@id='collapse-checkout-option']//input[@id='input-email']")
    WebElement txtLoginEmail;

    @FindBy(xpath = "//div[@id='collapse-checkout-option']//input[@id='input-password']")
    WebElement txtLoginPassword;

    @FindBy(id = "button-login")
    WebElement btnLogin;

    @FindBy(id = "button-guest")
    WebElement btnGuestContinue;

    public boolean isCheckoutPage()
    {
        return getCurrentUrl().contains("checkout/checkout") && getContentHeading().equals("Checkout");
    }

    public boolean isGuestOptionShown()
    {
        return waitForText(By.xpath("//div[@id='collapse-checkout-option']//label[contains(.,'Guest Checkout')]")).contains("Guest Checkout");
    }

    public boolean isRegisterOptionShown()
    {
        return isVisible(rdRegisterAccount);
    }

    public void continueAsGuest()
    {
        click(rdGuestCheckout);
        click(btnAccountContinue);
    }

    public void loginAsReturningCustomer(String email, String password)
    {
        type(txtLoginEmail, email);
        type(txtLoginPassword, password);
        click(btnLogin);
    }

    public String getCheckoutWarning()
    {
        return waitForText(By.xpath("//div[@id='collapse-checkout-option']//div[contains(@class,'alert-danger')]"));
    }

    /** Submits the guest billing form without filling it. */
    public void submitEmptyGuestDetails()
    {
        click(btnGuestContinue);
    }

    /** @param field e.g. payment-firstname, payment-lastname, payment-email, payment-telephone, payment-address-1, payment-city */
    public String getGuestFieldError(String field)
    {
        return waitForText(By.xpath("//*[@id='input-" + field + "']/following-sibling::div[contains(@class,'text-danger')]"));
    }
}
