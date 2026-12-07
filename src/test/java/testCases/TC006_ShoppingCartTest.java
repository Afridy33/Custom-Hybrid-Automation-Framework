package testCases;

import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.ProductPage;
import pageObjects.ShoppingCartPage;
import testBase.BaseClass;

/**
 * Module 3 - Cart / Checkout : shopping cart.
 * Every test starts with an empty guest cart (cookies are cleared in BaseClass.resetSession).
 */
public class TC006_ShoppingCartTest extends BaseClass
{
    private void addToCart(String productId, int qty)
    {
        openProduct(productId);
        ProductPage pp = new ProductPage(driver);
        if (qty > 1) pp.setQuantity(qty);
        pp.clickAddToCart();
        pp.waitForAlertContaining("to your shopping cart");
    }

    private ShoppingCartPage openCart()
    {
        driver.get(url("checkout/cart"));
        return new ShoppingCartPage(driver);
    }

    @Test(groups = {"cart", "smoke", "regression"})
    public void verify_empty_cart_shows_empty_message()
    {
        new HomePage(driver).clickShoppingCart();
        ShoppingCartPage cart = new ShoppingCartPage(driver);

        Assert.assertTrue(cart.getHeading().startsWith("Shopping Cart"));
        Assert.assertTrue(cart.isCartEmpty());
    }

    @Test(groups = {"cart", "smoke", "regression"})
    public void verify_added_product_is_listed_in_cart()
    {
        addToCart(primaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        Assert.assertTrue(cart.containsProduct(primaryProductName()), "Cart: " + cart.getProductNames());
        Assert.assertEquals(cart.getQuantity(0), 1);
    }

    @Test(groups = {"cart", "regression"})
    public void verify_two_different_products_are_listed_in_cart()
    {
        addToCart(primaryProductId(), 1);
        addToCart(secondaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        Assert.assertEquals(cart.getRowCount(), 2);
        Assert.assertTrue(cart.containsProduct(primaryProductName()));
        Assert.assertTrue(cart.containsProduct(secondaryProductName()));
    }

    @Test(groups = {"cart", "regression"})
    public void verify_adding_same_product_twice_increases_quantity()
    {
        addToCart(primaryProductId(), 1);
        addToCart(primaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        Assert.assertEquals(cart.getRowCount(), 1, "Same product should be merged into one row");
        Assert.assertEquals(cart.getQuantity(0), 2);
    }

    @Test(groups = {"cart", "regression"})
    public void verify_update_quantity_recalculates_row_total()
    {
        addToCart(primaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        cart.updateQuantity(0, 4);
        Assert.assertTrue(cart.waitForAlertContaining("You have modified your shopping cart").contains("Success"));

        cart = new ShoppingCartPage(driver);
        Assert.assertEquals(cart.getQuantity(0), 4);
        Assert.assertEquals(cart.getRowTotal(0), cart.getUnitPrice(0) * 4, 0.01);
    }

    @Test(groups = {"cart", "regression"})
    public void verify_remove_product_empties_cart()
    {
        addToCart(primaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        cart.removeProduct(0);

        Assert.assertTrue(new ShoppingCartPage(driver).isCartEmpty());
    }

    @Test(groups = {"cart", "regression"})
    public void verify_invalid_coupon_shows_warning()
    {
        addToCart(primaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        cart.applyCoupon("INVALID" + randomString());

        Assert.assertEquals(cart.waitForAlertContaining("Coupon"),
                "Warning: Coupon is either invalid, expired or reached its usage limit!");
    }

    @Test(groups = {"cart", "regression"})
    public void verify_invalid_gift_voucher_shows_warning()
    {
        addToCart(primaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        cart.applyGiftVoucher("BADVOUCHER" + randomString());

        Assert.assertEquals(cart.waitForAlertContaining("Gift Certificate"),
                "Warning: Gift Certificate is either invalid or the balance has been used up!");
    }

    @Test(groups = {"cart", "regression"})
    public void verify_header_cart_dropdown_lists_added_product()
    {
        addToCart(primaryProductId(), 1);
        driver.get(p.getProperty("appURL"));

        String dropdown = new HomePage(driver).openCartDropdownAndGetText();
        Assert.assertTrue(dropdown.contains(primaryProductName()), "Cart dropdown: " + dropdown);
    }

    @Test(groups = {"cart", "regression"})
    public void verify_continue_shopping_returns_to_home()
    {
        addToCart(primaryProductId(), 1);
        ShoppingCartPage cart = openCart();

        cart.clickContinueShopping();

        Assert.assertEquals(driver.getTitle(), "Your Store");
    }

    @Test(groups = {"cart", "regression"})
    public void verify_out_of_stock_product_is_flagged_in_cart()
    {
        openProduct(primaryProductId());
        ProductPage pp = new ProductPage(driver);
        if (pp.isInStock())
        {
            throw new SkipException(primaryProductName() + " is in stock on the demo site - nothing to flag");
        }
        pp.clickAddToCart();
        pp.waitForAlertContaining("to your shopping cart");

        Assert.assertTrue(openCart().hasStockWarning(), "Out-of-stock item should be flagged with ***");
    }
}
