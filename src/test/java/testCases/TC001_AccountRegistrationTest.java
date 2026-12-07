package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.AccountRegistrationPage;
import pageObjects.HomePage;
import pageObjects.MyAccount;
import testBase.BaseClass;
import utilities.DataProviders;

/**
 * Module 1 - Login / Register : account registration.
 */
public class TC001_AccountRegistrationTest extends BaseClass
{
    private AccountRegistrationPage openRegistrationPage()
    {
        HomePage hp = new HomePage(driver);
        hp.clickMyAccount();
        hp.clickRegister();
        return new AccountRegistrationPage(driver);
    }

    @Test(groups = {"login", "smoke", "regression"})
    public void verify_account_registration()
    {
        logger.info("*** verify_account_registration ***");
        AccountRegistrationPage registration = openRegistrationPage();

        String pwd = randomPassword();
        registration.register(randomString().toUpperCase(), randomString().toUpperCase(),
                randomEmail(), randomNumber(), pwd, pwd, true);

        Assert.assertEquals(registration.getConfirmationMsg(), "Your Account Has Been Created!");
    }

    @Test(groups = {"login", "regression"})
    public void verify_registration_with_newsletter_subscription()
    {
        AccountRegistrationPage registration = openRegistrationPage();

        String pwd = randomPassword();
        registration.setTxtFirstName(randomString());
        registration.setTxtLastName(randomString());
        registration.setTxtEmail(randomEmail());
        registration.setTxtTelephone(randomNumber());
        registration.setTxtPassword(pwd);
        registration.setTxtConfirmPassword(pwd);
        registration.selectNewsletterYes();
        registration.setCbAgree();
        registration.setLkContinue();

        Assert.assertEquals(registration.getConfirmationMsg(), "Your Account Has Been Created!");
    }

    @Test(groups = {"login", "regression"})
    public void verify_registration_without_privacy_policy_shows_warning()
    {
        AccountRegistrationPage registration = openRegistrationPage();

        String pwd = randomPassword();
        registration.register(randomString(), randomString(), randomEmail(), randomNumber(), pwd, pwd, false);

        Assert.assertEquals(registration.getWarningMessage(), "Warning: You must agree to the Privacy Policy!");
    }

    @Test(groups = {"login", "regression"})
    public void verify_registration_with_all_fields_empty_shows_field_errors()
    {
        AccountRegistrationPage registration = openRegistrationPage();
        registration.setLkContinue();

        Assert.assertEquals(registration.getFieldError("firstname"), "First Name must be between 1 and 32 characters!");
        Assert.assertEquals(registration.getFieldError("lastname"), "Last Name must be between 1 and 32 characters!");
        Assert.assertEquals(registration.getFieldError("email"), "E-Mail Address does not appear to be valid!");
        Assert.assertEquals(registration.getFieldError("telephone"), "Telephone must be between 3 and 32 characters!");
        Assert.assertEquals(registration.getFieldError("password"), "Password must be between 4 and 20 characters!");
    }

    @Test(groups = {"login", "regression"})
    public void verify_registration_with_existing_email_shows_warning()
    {
        AccountRegistrationPage registration = openRegistrationPage();

        String pwd = randomPassword();
        registration.register(randomString(), randomString(), p.getProperty("email"), randomNumber(), pwd, pwd, true);

        Assert.assertEquals(registration.getWarningMessage(), "Warning: E-Mail Address is already registered!");
    }

    @Test(groups = {"login", "regression"})
    public void verify_new_account_is_logged_in_after_registration()
    {
        AccountRegistrationPage registration = openRegistrationPage();

        String pwd = randomPassword();
        registration.register(randomString(), randomString(), randomEmail(), randomNumber(), pwd, pwd, true);
        Assert.assertEquals(registration.getConfirmationMsg(), "Your Account Has Been Created!");

        driver.get(url("account/account"));
        Assert.assertTrue(new MyAccount(driver).isDisplayedMyAccount(), "New customer should land in My Account without logging in again");
    }

    @Test(groups = {"login", "regression"})
    public void verify_login_page_link_on_registration_page()
    {
        AccountRegistrationPage registration = openRegistrationPage();
        registration.clickLoginPageLink();

        Assert.assertTrue(driver.getCurrentUrl().contains("account/login"), "Should navigate to the login page");
    }

    /** Data-driven negative validation - rows come from TestData.xlsx / RegistrationTestData. */
    @Test(dataProvider = "RegistrationData", dataProviderClass = DataProviders.class, groups = {"login", "regression", "ddt"})
    public void verify_registration_field_validation_DDT(String scenario, String firstName, String lastName, String email,
                                                        String telephone, String password, String confirm,
                                                        String errorField, String expectedError)
    {
        logger.info("Registration DDT scenario: {}", scenario);
        AccountRegistrationPage registration = openRegistrationPage();

        String emailToUse = "RANDOM".equalsIgnoreCase(email) ? randomEmail() : email;
        registration.register(firstName, lastName, emailToUse, telephone, password, confirm, true);

        Assert.assertEquals(registration.getFieldError(errorField), expectedError, "Scenario: " + scenario);
    }
}
