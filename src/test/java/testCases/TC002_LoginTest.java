package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccount;
import testBase.BaseClass;

public class TC002_LoginTest extends BaseClass
{
    @Test
    public void verify_account_login()
    {
        try {
            //Homepage
            HomePage hp = new HomePage(driver);
            hp.clickMyAccount();
            hp.clickLogin();

            //Login
            LoginPage lp = new LoginPage(driver);
            lp.setTxtEmailAddress(p.getProperty("email"));
            lp.setTxtPassword(p.getProperty("password"));
            lp.clickLogin();

            //MyAccount
            MyAccount ma = new MyAccount(driver);

            Assert.assertTrue(ma.isDisplayedMyAccount());
        }
        catch (Exception e)
        {
            Assert.fail();
        }
    }
}
