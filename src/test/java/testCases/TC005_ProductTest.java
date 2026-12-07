package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.ProductPage;
import pageObjects.SearchResultsPage;
import testBase.BaseClass;

/**
 * Module 2 - Search / Product : product details page.
 */
public class TC005_ProductTest extends BaseClass
{
    private ProductPage openPrimaryProduct()
    {
        openProduct(primaryProductId());
        return new ProductPage(driver);
    }

    @Test(groups = {"product", "smoke", "regression"})
    public void verify_product_page_shows_name_price_and_availability()
    {
        ProductPage pp = openPrimaryProduct();

        Assert.assertEquals(pp.getProductName(), primaryProductName());
        Assert.assertTrue(pp.getPrice().matches("\\$[\\d,]+\\.\\d{2}"), "Price format: " + pp.getPrice());
        Assert.assertTrue(pp.getAvailability().startsWith("Availability:"), "Availability row: " + pp.getAvailability());
    }

    @Test(groups = {"product", "regression"})
    public void verify_product_opened_from_search_results()
    {
        new HomePage(driver).searchFor(primaryProductName());
        new SearchResultsPage(driver).openProduct(primaryProductName());

        Assert.assertEquals(new ProductPage(driver).getProductName(), primaryProductName());
    }

    @Test(groups = {"product", "regression"})
    public void verify_featured_product_on_home_opens_product_page()
    {
        HomePage hp = new HomePage(driver);
        String first = hp.getFeaturedProductNames().get(0);
        hp.openFeaturedProduct(0);

        Assert.assertEquals(new ProductPage(driver).getProductName(), first);
    }

    @Test(groups = {"product", "smoke", "regression"})
    public void verify_add_to_cart_from_product_page_shows_success()
    {
        ProductPage pp = openPrimaryProduct();
        pp.clickAddToCart();

        Assert.assertTrue(pp.getSuccessMessage().contains("Success: You have added " + primaryProductName() + " to your shopping cart!"));
    }

    @Test(groups = {"product", "regression"})
    public void verify_add_quantity_three_updates_header_cart()
    {
        ProductPage pp = openPrimaryProduct();
        pp.setQuantity(3);
        pp.clickAddToCart();
        pp.getSuccessMessage();

        Assert.assertTrue(new HomePage(driver).waitForCartTotalToContain("3 item(s)"), "Header cart should show 3 item(s)");
    }

    @Test(groups = {"product", "regression"})
    public void verify_description_tab_shows_content()
    {
        String description = openPrimaryProduct().openDescriptionTabAndGetText();
        Assert.assertFalse(description.isEmpty(), "Description tab should not be empty");
    }

    @Test(groups = {"product", "regression"})
    public void verify_review_without_rating_shows_warning()
    {
        ProductPage pp = openPrimaryProduct();
        pp.writeReview("QA Tester", "This review text is definitely longer than twenty five characters.", 0);

        Assert.assertEquals(pp.getReviewAlert(), "Warning: Please select a review rating!");
    }

    @Test(groups = {"product", "regression"})
    public void verify_review_with_short_text_shows_warning()
    {
        ProductPage pp = openPrimaryProduct();
        pp.writeReview("QA Tester", "Too short", 5);

        Assert.assertEquals(pp.getReviewAlert(), "Warning: Review Text must be between 25 and 1000 characters!");
    }

    @Test(groups = {"product", "regression"})
    public void verify_review_with_short_name_shows_warning()
    {
        ProductPage pp = openPrimaryProduct();
        pp.writeReview("QA", "This review text is definitely longer than twenty five characters.", 4);

        Assert.assertEquals(pp.getReviewAlert(), "Warning: Review Name must be between 3 and 25 characters!");
    }

    @Test(groups = {"product", "regression"})
    public void verify_add_to_compare_shows_success()
    {
        ProductPage pp = openPrimaryProduct();
        pp.clickAddToCompare();

        Assert.assertTrue(pp.getSuccessMessage().contains("Success: You have added " + primaryProductName() + " to your product comparison!"));
    }

    @Test(groups = {"product", "wishlist", "regression"})
    public void verify_add_to_wishlist_as_guest_asks_to_login()
    {
        ProductPage pp = openPrimaryProduct();
        pp.clickAddToWishList();

        Assert.assertTrue(pp.getSuccessMessage().contains("You must login or create an account to save " + primaryProductName() + " to your wish list!"));
    }
}
