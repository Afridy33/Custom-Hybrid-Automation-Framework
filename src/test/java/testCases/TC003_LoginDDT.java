package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.LoginPage;
import pageObjects.MyAccount;
import testBase.BaseClass;
import utilities.DataProviders;

/*
Understanding the possible test cases:
When the entry comes from the Excel sheet its gonna contain 3 columns
email, password, valid/invalid
so possible testcases for valid and invalid scenarios are:

Valid
    login success -> Testcase passed -> Logout
    login failure -> Testcase Failed

InValid
    login success -> Testcase Failed -> Logout
    login failure -> Testcase passed

Note: this is the cases for positive and negative cases.

*/

public class TC003_LoginDDT extends BaseClass
{

    @Test(dataProvider="LoginData", dataProviderClass = DataProviders.class)
    public void verify_loginDDT(String email, String pwd, String result)
    {
        HomePage hp = new HomePage(driver);
        hp.clickMyAccount();
        hp.clickLogin();

        LoginPage lp = new LoginPage(driver);
        lp.setTxtEmailAddress(email);
        lp.setTxtPassword(pwd);
        lp.clickLogin();

        MyAccount ma = new MyAccount(driver);

        boolean loginSuccess = ma.isDisplayedMyAccount();

        // equalsIgnoreCase is just an extension of equal
        //Note: To compare two strings, equals method is used all the time.
        if(result.equalsIgnoreCase("Valid"))
        {
            if(loginSuccess)
            {
                ma.clkLogout();
                Assert.assertTrue(true);
            }
            else
            {
                Assert.fail();
            }
        }
        else
        {
            if(loginSuccess)
            {
                ma.clkLogout();
                Assert.fail();
            }
            else
            {
                Assert.assertTrue(true);
            }
        }
    }
}
