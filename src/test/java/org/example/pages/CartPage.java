package org.example.pages;

import org.example.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Page object for the cart page (cart.html).
 *
 * DemoBlaze builds the cart with a chain of jQuery AJAX calls: load the config,
 * load the cart, then one call per product. Rows appear one by one, and an empty
 * cart shows nothing at all, so there is no single element to wait for.
 * Instead we wait until jQuery reports no requests still running (jQuery.active == 0).
 */
public class CartPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By cartRows = By.cssSelector("#tbodyid tr");
    private final By totalPrice = By.id("totalp");
    private final By placeOrderButton = By.cssSelector("button[data-target='#orderModal']");
    // Inside one row: columns are image, title, price, delete link
    private final By rowCells = By.tagName("td");
    private final By deleteLink = By.linkText("Delete");

    private static final int TITLE_COLUMN = 1;
    private static final int PRICE_COLUMN = 2;
    private static final int OPEN_FORM_ATTEMPTS = 3;
    private static final int OPEN_FORM_SECONDS = 5;

    public CartPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
        waitForCartToLoad();
    }

    /** Waits until the page has loaded and every jQuery AJAX request has finished. */
    private void waitForCartToLoad() {
        wait.until(d -> {
            JavascriptExecutor js = (JavascriptExecutor) d;
            Object ready = js.executeScript("return document.readyState");
            Object active = js.executeScript("return window.jQuery ? jQuery.active : -1");
            return "complete".equals(ready) && Long.valueOf(0).equals(active);
        });
    }

    public int getItemCount() {
        return driver.findElements(cartRows).size();
    }

    /** Product names in the cart, in table order. */
    public List<String> getProductNames() {
        List<String> names = new ArrayList<>();
        for (WebElement row : driver.findElements(cartRows)) {
            names.add(row.findElements(rowCells).get(TITLE_COLUMN).getText().trim());
        }
        return names;
    }

    /** Price of every row, for example [360, 820]. The cart shows prices without "$". */
    public List<Integer> getProductPrices() {
        List<Integer> prices = new ArrayList<>();
        for (WebElement row : driver.findElements(cartRows)) {
            prices.add(Integer.parseInt(row.findElements(rowCells).get(PRICE_COLUMN).getText().trim()));
        }
        return prices;
    }

    /** The total shown under the table. An empty cart shows no total, so return 0. */
    public int getTotal() {
        String text = driver.findElement(totalPrice).getText().trim();
        return text.isEmpty() ? 0 : Integer.parseInt(text);
    }

    /**
     * Deletes the first row with this product name.
     * DemoBlaze deletes the item on the server and then reloads the page,
     * so we wait for the old row to go stale and the new cart to load.
     */
    public void deleteProduct(String productName) {
        for (WebElement row : driver.findElements(cartRows)) {
            if (row.findElements(rowCells).get(TITLE_COLUMN).getText().trim().equals(productName)) {
                row.findElement(deleteLink).click();
                wait.until(ExpectedConditions.stalenessOf(row));
                waitForCartToLoad();
                return;
            }
        }
        throw new IllegalArgumentException("Product not in the cart: " + productName);
    }

    /**
     * Opens the "Place order" form.
     *
     * On a visible (non-headless) browser, Bootstrap sometimes ignores the first click on
     * "Place Order" and the form never opens (seen on Windows/Chrome, 3 of 9 checkout tests).
     * Selenium reports the click as done, so a plain wait for the form times out after 30 s.
     * We therefore click, give the form a few seconds to appear, and click again if it did not.
     * The form must still open from a real click; it is never opened with JavaScript.
     */
    public OrderModal placeOrder() {
        By orderForm = By.id("orderModal");
        WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(OPEN_FORM_SECONDS));
        for (int attempt = 1; attempt <= OPEN_FORM_ATTEMPTS; attempt++) {
            wait.until(ExpectedConditions.elementToBeClickable(placeOrderButton)).click();
            try {
                shortWait.until(ExpectedConditions.visibilityOfElementLocated(orderForm));
                break;
            } catch (TimeoutException e) {
                System.out.println("        Order form did not open after click " + attempt + ", clicking again");
            }
        }
        // OrderModal waits (full timeout) until the form can be typed into, and fails if it never opened
        return new OrderModal(driver);
    }

    public boolean isPlaceOrderButtonDisplayed() {
        return driver.findElement(placeOrderButton).isDisplayed();
    }
}
