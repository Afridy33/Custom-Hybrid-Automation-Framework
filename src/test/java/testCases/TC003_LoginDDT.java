package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccount;
import testBase.BaseClass;
import utilities.DataProviders;

/*
Data comes from TestData.xlsx / LoginTestData with 3 columns: email, password, Valid/Invalid

Valid
    login success -> Testcase passed -> Logout
    login failure -> Testcase Failed

Invalid
    login success -> Testcase Failed -> Logout
    login failure -> Testcase passed
*/

public class TC003_LoginDDT extends BaseClass
{
    @Test(dataProvider = "LoginData", dataProviderClass = DataProviders.class, groups = {"login", "regression", "ddt"})
    public void verify_loginDDT(String email, String pwd, String result)
    {
        HomePage hp = new HomePage(driver);
        hp.clickMyAccount();
        hp.clickLogin();

        LoginPage lp = new LoginPage(driver);
        lp.login(email, pwd);

        MyAccount ma = new MyAccount(driver);
        boolean loginSuccess = ma.isDisplayedMyAccount();

        if (loginSuccess)
        {
            ma.clkLogout();
        }

        if (result.equalsIgnoreCase("Valid"))
        {
            Assert.assertTrue(loginSuccess, "Valid credentials should log in: " + email);
        }
        else
        {
            Assert.assertFalse(loginSuccess, "Invalid credentials should NOT log in: " + email);
        }
    }
}
