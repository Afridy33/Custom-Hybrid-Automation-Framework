package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.ForgottenPasswordPage;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccount;
import testBase.BaseClass;

/**
 * Module 1 - Login / Register : login, logout, forgotten password.
 */
public class TC002_LoginTest extends BaseClass
{
    private LoginPage openLoginPage()
    {
        HomePage hp = new HomePage(driver);
        hp.clickMyAccount();
        hp.clickLogin();
        return new LoginPage(driver);
    }

    @Test(groups = {"login", "smoke", "regression"})
    public void verify_account_login()
    {
        logger.info("*** verify_account_login ***");
        Assert.assertTrue(loginAs(p.getProperty("email"), p.getProperty("password")), "My Account page should be shown after login");
    }

    @Test(groups = {"login", "regression"})
    public void verify_login_with_wrong_password_shows_warning()
    {
        // Uses a throw-away account: OpenCart locks an email after 5 failed logins,
        // so hammering the shared config account would break the other login tests.
        String[] account = registerNewAccount();

        LoginPage lp = openLoginPage();
        lp.login(account[0], "Wrong@" + randomString());

        Assert.assertEquals(lp.getWarningMessage(), "Warning: No match for E-Mail Address and/or Password.");
        Assert.assertFalse(new MyAccount(driver).isDisplayedMyAccount());
    }

    @Test(groups = {"login", "regression"})
    public void verify_login_with_unregistered_email_shows_warning()
    {
        LoginPage lp = openLoginPage();
        lp.login(randomEmail(), randomPassword());

        Assert.assertEquals(lp.getWarningMessage(), "Warning: No match for E-Mail Address and/or Password.");
    }

    @Test(groups = {"login", "regression"})
    public void verify_login_with_empty_credentials_shows_warning()
    {
        LoginPage lp = openLoginPage();
        lp.clickLogin();

        Assert.assertEquals(lp.getWarningMessage(), "Warning: No match for E-Mail Address and/or Password.");
    }

    @Test(groups = {"login", "regression"})
    public void verify_password_field_is_masked()
    {
        LoginPage lp = openLoginPage();
        Assert.assertEquals(lp.getPasswordFieldType(), "password");
    }

    @Test(groups = {"login", "regression"})
    public void verify_forgotten_password_page_opens()
    {
        LoginPage lp = openLoginPage();
        lp.clickForgottenPassword();

        Assert.assertTrue(driver.getCurrentUrl().contains("account/forgotten"));
        Assert.assertEquals(lp.getContentHeading(), "Forgot Your Password?");
    }

    @Test(groups = {"login", "regression"})
    public void verify_forgotten_password_with_unknown_email_shows_warning()
    {
        openLoginPage().clickForgottenPassword();

        ForgottenPasswordPage fp = new ForgottenPasswordPage(driver);
        fp.requestReset(randomEmail());

        Assert.assertEquals(fp.getWarningMessage(), "Warning: The E-Mail Address was not found in our records, please try again!");
    }

    @Test(groups = {"login", "regression"})
    public void verify_new_customer_continue_opens_registration()
    {
        openLoginPage().clickNewCustomerContinue();
        Assert.assertTrue(driver.getCurrentUrl().contains("account/register"));
    }

    @Test(groups = {"login", "smoke", "regression"})
    public void verify_logout()
    {
        Assert.assertTrue(loginAs(p.getProperty("email"), p.getProperty("password")));

        MyAccount ma = new MyAccount(driver);
        ma.clkLogout();

        Assert.assertEquals(ma.getContentHeading(), "Account Logout");
    }

    @Test(groups = {"login", "regression"})
    public void verify_my_account_requires_login_after_logout()
    {
        Assert.assertTrue(loginAs(p.getProperty("email"), p.getProperty("password")));
        new MyAccount(driver).clkLogout();

        driver.get(url("account/account"));
        Assert.assertTrue(driver.getCurrentUrl().contains("account/login"), "Logged-out user should be redirected to login");
    }
}
