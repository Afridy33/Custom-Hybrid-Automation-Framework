package testCases;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.MyAccount;
import pageObjects.ProductPage;
import pageObjects.SearchResultsPage;
import pageObjects.ShoppingCartPage;
import pageObjects.WishListPage;
import testBase.BaseClass;

/**
 * Module 4 - Account / Wishlist : wish list.
 * Fresh account per class (per browser); the wish list is emptied before every test.
 */
public class TC009_WishListTest extends BaseClass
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
    public void loginAndClearWishList()
    {
        Assert.assertTrue(loginAs(email, password), "Precondition: test account must be able to log in");
        driver.get(url("account/wishlist"));
        new WishListPage(driver).clearAll();
    }

    private WishListPage openWishList()
    {
        driver.get(url("account/wishlist"));
        return new WishListPage(driver);
    }

    private void addPrimaryProductToWishList()
    {
        openProduct(primaryProductId());
        ProductPage pp = new ProductPage(driver);
        pp.clickAddToWishList();
        pp.waitForAlertContaining("to your wish list");
    }

    @Test(groups = {"wishlist", "regression"})
    public void verify_wishlist_is_empty_initially()
    {
        WishListPage wl = openWishList();

        Assert.assertEquals(wl.getHeading(), "My Wish List");
        Assert.assertTrue(wl.isEmpty());
    }

    @Test(groups = {"wishlist", "smoke", "regression"})
    public void verify_add_to_wishlist_from_product_page_shows_success()
    {
        openProduct(primaryProductId());
        ProductPage pp = new ProductPage(driver);
        pp.clickAddToWishList();

        Assert.assertTrue(pp.getSuccessMessage().contains("Success: You have added " + primaryProductName() + " to your wish list!"));
    }

    @Test(groups = {"wishlist", "regression"})
    public void verify_added_product_is_listed_in_wishlist()
    {
        addPrimaryProductToWishList();
        Assert.assertTrue(openWishList().containsProduct(primaryProductName()));
    }

    @Test(groups = {"wishlist", "regression"})
    public void verify_header_wishlist_count_updates()
    {
        addPrimaryProductToWishList();
        driver.get(p.getProperty("appURL"));

        Assert.assertTrue(new HomePage(driver).getWishListHeaderText().contains("(1)"),
                "Header should read Wish List (1)");
    }

    @Test(groups = {"wishlist", "regression"})
    public void verify_remove_product_from_wishlist()
    {
        addPrimaryProductToWishList();
        WishListPage wl = openWishList();

        wl.removeProduct(primaryProductName());

        Assert.assertEquals(wl.getSuccessMessage(), "Success: You have modified your wish list!");
        Assert.assertTrue(new WishListPage(driver).isEmpty());
    }

    @Test(groups = {"wishlist", "cart", "regression"})
    public void verify_add_to_cart_from_wishlist()
    {
        addPrimaryProductToWishList();
        WishListPage wl = openWishList();

        wl.addToCart(primaryProductName());
        Assert.assertTrue(wl.waitForAlertContaining("to your shopping cart").contains(primaryProductName()));

        driver.get(url("checkout/cart"));
        Assert.assertTrue(new ShoppingCartPage(driver).containsProduct(primaryProductName()));
    }

    @Test(groups = {"wishlist", "search", "regression"})
    public void verify_add_to_wishlist_from_search_results()
    {
        new HomePage(driver).searchFor(secondaryProductName());
        SearchResultsPage results = new SearchResultsPage(driver);
        results.addToWishListFromResult(secondaryProductName());
        results.waitForAlertContaining("to your wish list");

        Assert.assertTrue(openWishList().containsProduct(secondaryProductName()));
    }

    @Test(groups = {"wishlist", "regression"})
    public void verify_two_products_in_wishlist()
    {
        addPrimaryProductToWishList();
        openProduct(secondaryProductId());
        ProductPage pp = new ProductPage(driver);
        pp.clickAddToWishList();
        pp.waitForAlertContaining("to your wish list");

        WishListPage wl = openWishList();
        Assert.assertEquals(wl.getProductNames().size(), 2, "Wish list: " + wl.getProductNames());
    }

    @Test(groups = {"wishlist", "account", "regression"})
    public void verify_wishlist_opens_from_my_account()
    {
        driver.get(url("account/account"));
        new MyAccount(driver).clickWishList();

        Assert.assertEquals(new WishListPage(driver).getHeading(), "My Wish List");
    }
}
