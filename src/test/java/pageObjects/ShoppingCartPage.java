package pageObjects;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;

public class ShoppingCartPage extends BasePage
{
    public ShoppingCartPage(WebDriver driver)
    {
        super(driver);
    }

    private static final String CART_ROWS = "//div[@class='table-responsive']//tbody/tr";

    @FindBy(xpath = "//div[@class='table-responsive']//tbody/tr/td[2]/a")
    List<WebElement> productNames;

    @FindBy(xpath = "//div[@class='table-responsive']//input[contains(@name,'quantity')]")
    List<WebElement> quantityInputs;

    @FindBy(xpath = "//div[@class='table-responsive']//button[@type='submit']")
    List<WebElement> updateButtons;

    @FindBy(xpath = "//div[@class='table-responsive']//button[contains(@onclick,'cart.remove')]")
    List<WebElement> removeButtons;

    @FindBy(xpath = "//a[@href='#collapse-coupon']")
    WebElement lnkCoupon;

    @FindBy(id = "input-coupon")
    WebElement txtCoupon;

    @FindBy(id = "button-coupon")
    WebElement btnApplyCoupon;

    @FindBy(xpath = "//a[@href='#collapse-voucher']")
    WebElement lnkVoucher;

    @FindBy(id = "input-voucher")
    WebElement txtVoucher;

    @FindBy(id = "button-voucher")
    WebElement btnApplyVoucher;

    @FindBy(xpath = "//div[@class='buttons clearfix']//a[normalize-space()='Checkout']")
    WebElement btnCheckout;

    @FindBy(xpath = "//div[@class='buttons clearfix']//a[normalize-space()='Continue Shopping']")
    WebElement btnContinueShopping;

    public String getHeading()
    {
        return waitForText(By.xpath("//div[@id='content']/h1"));
    }

    public boolean isCartEmpty()
    {
        return waitForText(By.xpath("//div[@id='content']/p")).contains("Your shopping cart is empty!");
    }

    public List<String> getProductNames()
    {
        return textsOf(productNames);
    }

    public boolean containsProduct(String name)
    {
        for (String n : getProductNames())
        {
            if (n.equals(name)) return true;
        }
        return false;
    }

    public int getRowCount()
    {
        return Driver.findElements(By.xpath(CART_ROWS)).size();
    }

    public void updateQuantity(int rowIndex, int qty)
    {
        type(quantityInputs.get(rowIndex), String.valueOf(qty));
        click(updateButtons.get(rowIndex));
    }

    public int getQuantity(int rowIndex)
    {
        return Integer.parseInt(Driver.findElements(By.xpath("//div[@class='table-responsive']//input[contains(@name,'quantity')]"))
                .get(rowIndex).getAttribute("value").trim());
    }

    /** Unit price column (5th) of the given row, as a number. */
    public double getUnitPrice(int rowIndex)
    {
        return money(Driver.findElements(By.xpath(CART_ROWS)).get(rowIndex).findElement(By.xpath("./td[5]")).getText());
    }

    /** Row total column (6th) of the given row, as a number. */
    public double getRowTotal(int rowIndex)
    {
        return money(Driver.findElements(By.xpath(CART_ROWS)).get(rowIndex).findElement(By.xpath("./td[6]")).getText());
    }

    public void removeProduct(int rowIndex)
    {
        WebElement btn = removeButtons.get(rowIndex);
        click(btn);
        wait.until(ExpectedConditions.stalenessOf(btn));
    }

    public void applyCoupon(String code)
    {
        click(lnkCoupon);
        type(txtCoupon, code);
        click(btnApplyCoupon);
    }

    public void applyGiftVoucher(String code)
    {
        click(lnkVoucher);
        type(txtVoucher, code);
        click(btnApplyVoucher);
    }

    public boolean hasStockWarning()
    {
        return !Driver.findElements(By.xpath("//div[contains(@class,'alert-danger')][contains(.,'not available in the desired quantity')]")).isEmpty();
    }

    public void clickCheckout()
    {
        click(btnCheckout);
    }

    public void clickContinueShopping()
    {
        click(btnContinueShopping);
    }

    private static double money(String text)
    {
        return Double.parseDouble(text.replaceAll("[^\\d.]", ""));
    }
}
