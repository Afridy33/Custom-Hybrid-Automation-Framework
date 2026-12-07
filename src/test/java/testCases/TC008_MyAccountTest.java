package testCases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pageObjects.ChangePasswordPage;
import pageObjects.EditAccountPage;
import pageObjects.MyAccount;
import pageObjects.NewsletterPage;
import testBase.BaseClass;

/**
 * Module 4 - Account / Wishlist : My Account area.
 * A fresh account is registered once per class (per browser), so parallel cross-browser
 * runs never edit the same customer.
 */
public class TC008_MyAccountTest extends BaseClass
{
    private String email;
    private String password;

    @BeforeClass(alwaysRun = true)   // runs after BaseClass.setup (TestNG runs parent config first)
    public void createAccount()
    {
        String[] account = registerNewAccount();
        email = account[0];
        password = account[1];
    }

    @BeforeMethod(alwaysRun = true)  // runs after BaseClass.resetSession
    public void login()
    {
        Assert.assertTrue(loginAs(email, password), "Precondition: test account must be able to log in");
    }

    @Test(groups = {"account", "smoke", "regression"})
    public void verify_my_account_page_shows_all_sections()
    {
        MyAccount ma = new MyAccount(driver);

        Assert.assertTrue(ma.isEditAccountLinkShown(), "Edit account link");
        Assert.assertTrue(ma.isChangePasswordLinkShown(), "Change password link");
        Assert.assertTrue(ma.isAddressBookLinkShown(), "Address book link");
        Assert.assertTrue(ma.isWishListLinkShown(), "Wish list link");
        Assert.assertTrue(ma.isOrderHistoryLinkShown(), "Order history link");
        Assert.assertTrue(ma.isNewsletterLinkShown(), "Newsletter link");
    }

    @Test(groups = {"account", "regression"})
    public void verify_edit_account_updates_first_name()
    {
        MyAccount ma = new MyAccount(driver);
        ma.clickEditAccount();

        String newName = "Qa" + randomString();
        EditAccountPage edit = new EditAccountPage(driver);
        edit.setFirstName(newName);
        edit.clickContinue();

        Assert.assertEquals(ma.getSuccessMessage(), "Success: Your account has been successfully updated.");

        ma.clickEditAccount();
        Assert.assertEquals(new EditAccountPage(driver).getFirstName(), newName);
    }

    @Test(groups = {"account", "regression"})
    public void verify_edit_account_with_empty_first_name_shows_error()
    {
        new MyAccount(driver).clickEditAccount();

        EditAccountPage edit = new EditAccountPage(driver);
        edit.setFirstName("");
        edit.clickContinue();

        Assert.assertEquals(edit.getFieldError("firstname"), "First Name must be between 1 and 32 characters!");
    }

    @Test(groups = {"account", "regression"})
    public void verify_change_password_mismatch_shows_error()
    {
        new MyAccount(driver).clickChangePassword();

        ChangePasswordPage cp = new ChangePasswordPage(driver);
        cp.changePassword("NewPass@1", "Different@2");

        Assert.assertEquals(cp.getConfirmError(), "Password confirmation does not match password!");
    }

    @Test(groups = {"account", "regression"})
    public void verify_change_password_too_short_shows_error()
    {
        new MyAccount(driver).clickChangePassword();

        ChangePasswordPage cp = new ChangePasswordPage(driver);
        cp.changePassword("abc", "abc");

        Assert.assertEquals(cp.getPasswordError(), "Password must be between 4 and 20 characters!");
    }

    @Test(groups = {"account", "regression"})
    public void verify_change_password_then_login_with_new_password()
    {
        MyAccount ma = new MyAccount(driver);
        ma.clickChangePassword();

        String newPassword = randomPassword();
        new ChangePasswordPage(driver).changePassword(newPassword, newPassword);
        Assert.assertEquals(ma.getSuccessMessage(), "Success: Your password has been successfully updated.");
        password = newPassword;   // keep later tests in this class working

        driver.get(url("account/logout"));
        Assert.assertTrue(loginAs(email, newPassword), "Should log in with the new password");
    }

    @Test(groups = {"account", "regression"})
    public void verify_newsletter_subscribe()
    {
        MyAccount ma = new MyAccount(driver);
        ma.clickNewsletter();
        new NewsletterPage(driver).subscribe(true);

        Assert.assertEquals(ma.getSuccessMessage(), "Success: Your newsletter subscription has been successfully updated!");

        ma.clickNewsletter();
        Assert.assertTrue(new NewsletterPage(driver).isSubscribed(), "'Yes' should stay selected");
    }

    @Test(groups = {"account", "regression"})
    public void verify_order_history_is_empty_for_new_account()
    {
        MyAccount ma = new MyAccount(driver);
        ma.clickOrderHistory();

        Assert.assertEquals(ma.getContentHeading(), "Order History");
        Assert.assertTrue(driver.getPageSource().contains("You have not made any previous orders!"));
    }

    @Test(groups = {"account", "regression"})
    public void verify_address_book_page_opens()
    {
        MyAccount ma = new MyAccount(driver);
        ma.clickAddressBook();

        Assert.assertEquals(ma.getContentHeading(), "Address Book Entries");
    }

    @Test(groups = {"account", "regression"})
    public void verify_logout_from_my_account()
    {
        MyAccount ma = new MyAccount(driver);
        ma.clkLogout();

        Assert.assertEquals(ma.getContentHeading(), "Account Logout");
    }
}
