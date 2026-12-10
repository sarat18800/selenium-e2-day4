package com.company.pages;

import com.company.utils.HighlightTracker;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/** Products (inventory) page shown after a successful login. */
public class HomePage extends BasePage {

    @FindBy(css = "span.title")
    private WebElement title;

    @FindBy(className = "shopping_cart_link")
    private WebElement cartLink;

    @FindBy(css = ".inventory_item_name")
    private List<WebElement> productNames;

    // parametrized XPath: one template, many products
    private static final String ADD_TO_CART =
            "//div[text()='%s']/ancestor::div[@class='inventory_item']//button";

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public boolean isWelcomeDisplayed() {
        try {
            return "Products".equals(getText(title));
        } catch (TimeoutException e) {
            return false;
        }
    }

    public HomePage addToCart(String productName) {
        log.info("Adding '{}' to cart", productName);
        By button = By.xpath(String.format(ADD_TO_CART, productName));
        int before = getCartCount();
        click(wait.until(ExpectedConditions.elementToBeClickable(button)));
        if (!waitForCartCount(before + 1)) {
            // A native click can be lost while the page is still finishing loading.
            // Retry once with a JavaScript click, which the page's click handler receives directly.
            log.warn("Cart count did not increase after click - retrying with JS click for '{}'", productName);
            WebElement btn = wait.until(ExpectedConditions.presenceOfElementLocated(button));
            ((JavascriptExecutor) driver).executeScript("arguments[0].click();", btn);
            waitForCartCount(before + 1);
        }
        return this;
    }

    public int getCartCount() {
        List<WebElement> badge = driver.findElements(By.className("shopping_cart_badge"));
        if (!badge.isEmpty()) {
            HighlightTracker.set(badge.get(0));
        }
        return badge.isEmpty() ? 0 : Integer.parseInt(badge.get(0).getText());
    }

    /** Waits until the cart badge shows the expected count (badge updates are async). */
    public boolean waitForCartCount(int expected) {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(d -> getCartCount() == expected);
        } catch (TimeoutException e) {
            return false;
        }
    }

    public List<String> getProductNames() {
        return productNames.stream().map(WebElement::getText).toList();
    }

    public CartPage openCart() {
        click(cartLink);
        return new CartPage(driver);
    }
}
