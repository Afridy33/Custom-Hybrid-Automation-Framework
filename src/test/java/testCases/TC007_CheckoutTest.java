package testCases;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import pageObjects.CheckoutPage;
import pageObjects.HomePage;
import pageObjects.ProductPage;
import pageObjects.ShoppingCartPage;
import testBase.BaseClass;

/**
 * Module 3 - Cart / Checkout : checkout entry and validation.
 *
 * Note: the public TutorialsNinja demo marks many products as out of stock, and OpenCart
 * then sends the shopper back to the cart. Tests that need the checkout page detect that
 * and SKIP with a clear reason instead of failing - point the framework at a store with
 * stock (or change product.primary.id in config.properties) and they run end to end.
 */
public class TC007_CheckoutTest extends BaseClass
{
    private CheckoutPage goToCheckoutWithProduct()
    {
        openProduct(primaryProductId());
        ProductPage pp = new ProductPage(driver);
        pp.clickAddToCart();
        pp.waitForAlertContaining("to your shopping cart");

        driver.get(url("checkout/cart"));
        ShoppingCartPage cart = new ShoppingCartPage(driver);
        cart.clickCheckout();

        if (driver.getCurrentUrl().contains("checkout/cart"))
        {
            throw new SkipException("Store blocked checkout (product out of stock on the demo site): " + primaryProductName());
        }
        return new CheckoutPage(driver);
    }

    @Test(groups = {"checkout", "regression"})
    public void verify_checkout_with_empty_cart_redirects_to_cart()
    {
        driver.get(url("checkout/checkout"));

        Assert.assertTrue(driver.getCurrentUrl().contains("checkout/cart"), "Empty cart should redirect to the cart page");
        Assert.assertTrue(new ShoppingCartPage(driver).isCartEmpty());
    }

    @Test(groups = {"checkout", "regression"})
    public void verify_header_checkout_link_with_empty_cart_redirects_to_cart()
    {
        new HomePage(driver).clickCheckout();
        Assert.assertTrue(driver.getCurrentUrl().contains("checkout/cart"));
    }

    @Test(groups = {"checkout", "regression"})
    public void verify_cart_checkout_button_leads_to_checkout_or_stock_warning()
    {
        openProduct(primaryProductId());
        ProductPage pp = new ProductPage(driver);
        boolean inStock = pp.isInStock();
        pp.clickAddToCart();
        pp.waitForAlertContaining("to your shopping cart");

        driver.get(url("checkout/cart"));
        new ShoppingCartPage(driver).clickCheckout();

        if (inStock)
        {
            Assert.assertTrue(new CheckoutPage(driver).isCheckoutPage(), "In-stock cart should open checkout");
        }
        else
        {
            Assert.assertTrue(driver.getCurrentUrl().contains("checkout/cart"), "Out-of-stock cart must not reach checkout");
            Assert.assertTrue(new ShoppingCartPage(driver).hasStockWarning());
        }
    }

    @Test(groups = {"checkout", "smoke", "regression"})
    public void verify_checkout_page_offers_guest_and_register_options()
    {
        CheckoutPage checkout = goToCheckoutWithProduct();

        Assert.assertTrue(checkout.isCheckoutPage());
        Assert.assertTrue(checkout.isGuestOptionShown(), "Guest Checkout option should be shown");
        Assert.assertTrue(checkout.isRegisterOptionShown(), "Register Account option should be shown");
    }

    @Test(groups = {"checkout", "regression"})
    public void verify_guest_checkout_mandatory_fields_validation()
    {
        CheckoutPage checkout = goToCheckoutWithProduct();
        checkout.continueAsGuest();
        checkout.submitEmptyGuestDetails();

        Assert.assertEquals(checkout.getGuestFieldError("payment-firstname"), "First Name must be between 1 and 32 characters!");
        Assert.assertEquals(checkout.getGuestFieldError("payment-lastname"), "Last Name must be between 1 and 32 characters!");
        Assert.assertEquals(checkout.getGuestFieldError("payment-email"), "E-Mail Address does not appear to be valid!");
        Assert.assertEquals(checkout.getGuestFieldError("payment-telephone"), "Telephone must be between 3 and 32 characters!");
    }

    @Test(groups = {"checkout", "regression"})
    public void verify_returning_customer_invalid_login_on_checkout()
    {
        CheckoutPage checkout = goToCheckoutWithProduct();
        checkout.loginAsReturningCustomer(randomEmail(), randomPassword());

        Assert.assertEquals(checkout.getCheckoutWarning(), "Warning: No match for E-Mail Address and/or Password.");
    }
}
