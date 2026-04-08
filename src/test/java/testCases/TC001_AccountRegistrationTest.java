package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.AccountRegistrationPage;
import pageObjects.HomePage;
import testBase.BaseClass;

public class TC001_AccountRegistrationTest extends BaseClass
{

    @Test
    public void verify_account_registration()
    {
        HomePage hp = new HomePage(driver);
        hp.clickMyAccount();
        hp.clickRegister();

        AccountRegistrationPage registration = new AccountRegistrationPage(driver);
        registration.setTxtFirstName(randomString().toUpperCase());
        registration.setTxtLastName(randomString().toUpperCase());
        registration.setTxtEmail(randomString() + "@gmail.com");
        registration.setTxtTelephone(randomNumber());

        registration.setTxtPassword("asdfghjk");
        registration.setTxtConfirmPassword("asdfghjk");

        registration.setCbAgree();
        registration.setLkContinue();

        String cnfmsg = registration.getConfirmationMsg();

        Assert.assertEquals(cnfmsg, "Your Account Has Been Created!");
    }


}
