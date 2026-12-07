package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import pageObjects.HomePage;
import pageObjects.SearchResultsPage;
import testBase.BaseClass;
import utilities.DataProviders;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Module 2 - Search / Product : product search, filters, sorting, views.
 */
public class TC004_SearchTest extends BaseClass
{
    private SearchResultsPage search(String term)
    {
        new HomePage(driver).searchFor(term);
        return new SearchResultsPage(driver);
    }

    @Test(groups = {"search", "smoke", "regression"})
    public void verify_search_with_valid_product_returns_matching_results()
    {
        SearchResultsPage results = search("mac");

        Assert.assertEquals(results.getHeading(), "Search - mac");
        Assert.assertTrue(results.getResultCount() > 0, "Expected at least one result");
        for (String name : results.getProductNames())
        {
            Assert.assertTrue(name.toLowerCase().contains("mac"), "Unexpected result: " + name);
        }
    }

    @Test(groups = {"search", "regression"})
    public void verify_search_with_nonexistent_product_shows_no_results()
    {
        SearchResultsPage results = search("xyzproduct" + randomString());

        Assert.assertEquals(results.getResultCount(), 0);
        Assert.assertTrue(results.isNoResultsMessageShown());
    }

    @Test(groups = {"search", "regression"})
    public void verify_search_with_empty_term_shows_no_results()
    {
        SearchResultsPage results = search("");

        Assert.assertEquals(results.getResultCount(), 0);
        Assert.assertTrue(results.isNoResultsMessageShown());
    }

    @Test(groups = {"search", "regression"})
    public void verify_search_is_case_insensitive()
    {
        List<String> lower = search("macbook").getProductNames();
        List<String> upper = search("MACBOOK").getProductNames();

        Assert.assertFalse(lower.isEmpty());
        Assert.assertEquals(upper, lower);
    }

    @Test(groups = {"search", "regression"})
    public void verify_search_by_partial_name()
    {
        List<String> names = search("Mac").getProductNames();

        Assert.assertTrue(names.contains("iMac"), "Partial term should match iMac: " + names);
        Assert.assertTrue(names.contains("MacBook"), "Partial term should match MacBook: " + names);
    }

    @Test(groups = {"search", "regression"})
    public void verify_search_in_product_descriptions_widens_results()
    {
        SearchResultsPage results = search("intel");
        int nameOnly = results.getResultCount();

        results.searchAgain("intel", true, null);
        int withDescriptions = results.getResultCount();

        Assert.assertTrue(withDescriptions >= nameOnly,
                "Description search (" + withDescriptions + ") should not return fewer results than name search (" + nameOnly + ")");
        Assert.assertTrue(withDescriptions > 0, "'intel' appears in laptop descriptions, expected results");
    }

    @Test(groups = {"search", "regression"})
    public void verify_search_with_category_filter_narrows_results()
    {
        SearchResultsPage results = search("mac");
        int allCategories = results.getResultCount();

        results.searchAgain("mac", false, "Desktops");
        List<String> filtered = results.getProductNames();

        Assert.assertTrue(filtered.size() <= allCategories);
        Assert.assertTrue(filtered.contains("iMac"), "iMac is a desktop: " + filtered);
    }

    @Test(groups = {"search", "regression"})
    public void verify_sort_by_name_a_to_z()
    {
        SearchResultsPage results = search("mac");
        results.sortBy("Name (A - Z)");

        List<String> actual = results.getProductNames();
        List<String> expected = new ArrayList<>(actual);
        expected.sort(String.CASE_INSENSITIVE_ORDER);
        Assert.assertEquals(actual, expected);
    }

    @Test(groups = {"search", "regression"})
    public void verify_sort_by_name_z_to_a()
    {
        SearchResultsPage results = search("mac");
        results.sortBy("Name (Z - A)");

        List<String> actual = results.getProductNames();
        List<String> expected = new ArrayList<>(actual);
        expected.sort(Collections.reverseOrder(String.CASE_INSENSITIVE_ORDER));
        Assert.assertEquals(actual, expected);
    }

    @Test(groups = {"search", "regression"})
    public void verify_sort_by_price_low_to_high()
    {
        SearchResultsPage results = search("mac");
        results.sortBy("Price (Low > High)");

        List<Double> actual = results.getProductPrices();
        List<Double> expected = new ArrayList<>(actual);
        Collections.sort(expected);
        Assert.assertFalse(actual.isEmpty());
        Assert.assertEquals(actual, expected);
    }

    @Test(groups = {"search", "regression"})
    public void verify_list_and_grid_view_toggle()
    {
        SearchResultsPage results = search("mac");

        results.switchToListView();
        Assert.assertTrue(results.isListView(), "Products should render as a list");

        results.switchToGridView();
        Assert.assertTrue(results.isGridView(), "Products should render as a grid");
    }

    /** Data-driven search - rows come from TestData.xlsx / SearchTestData. */
    @Test(dataProvider = "SearchData", dataProviderClass = DataProviders.class, groups = {"search", "regression", "ddt"})
    public void verify_search_DDT(String term, String expectedProduct)
    {
        List<String> names = search(term).getProductNames();
        Assert.assertTrue(names.contains(expectedProduct), "Searching '" + term + "' should list " + expectedProduct + " but got " + names);
    }
}
