package com.company.utils;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** helpers for dynamic elements, checkboxes, dropdowns, web tables and windows. */
public final class ElementUtils {
    private ElementUtils() {}

    private static WebDriverWait w(WebDriver driver) {
        return new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    /** Retries a click when the DOM re-renders the element (StaleElementReferenceException). */
    public static void safeClick(WebDriver driver, By locator) {
        for (int attempt = 1; attempt <= 3; attempt++) {
            try {
                w(driver).until(ExpectedConditions.elementToBeClickable(locator)).click();
                return;
            } catch (StaleElementReferenceException e) {
                if (attempt == 3) throw e;
            }
        }
    }

    public static void setCheckbox(WebDriver driver, By locator, boolean check) {
        WebElement box = w(driver).until(ExpectedConditions.elementToBeClickable(locator));
        if (box.isSelected() != check) {
            box.click();
        }
    }

    public static void selectByText(WebDriver driver, By locator, String text) {
        new Select(driver.findElement(locator)).selectByVisibleText(text);
    }

    public static String selectedOption(WebDriver driver, By locator) {
        return new Select(driver.findElement(locator)).getFirstSelectedOption().getText();
    }

    /** Custom (non-select) dropdown: open the trigger, then click the option by its text. */
    public static void selectFromCustomDropdown(WebDriver driver, By trigger, String optionText) {
        safeClick(driver, trigger);
        safeClick(driver, By.xpath(String.format("//*[normalize-space()='%s']", optionText)));
    }

    /** Web table: returns every cell of the column whose header matches the given text. */
    public static List<String> getColumnValues(WebDriver driver, By table, String header) {
        WebElement t = driver.findElement(table);
        List<WebElement> headers = t.findElements(By.cssSelector("thead th"));
        int index = -1;
        for (int i = 0; i < headers.size(); i++) {
            if (headers.get(i).getText().trim().equalsIgnoreCase(header)) {
                index = i + 1;
                break;
            }
        }
        if (index < 0) {
            throw new IllegalArgumentException("Column not found: " + header);
        }
        List<String> values = new ArrayList<>();
        for (WebElement cell : t.findElements(By.cssSelector("tbody tr td:nth-child(" + index + ")"))) {
            values.add(cell.getText().trim());
        }
        return values;
    }

    /** Switches to the first window that is not the original one and returns the original handle. */
    public static String switchToNewWindow(WebDriver driver) {
        String original = driver.getWindowHandle();
        w(driver).until(ExpectedConditions.numberOfWindowsToBe(2));
        Set<String> handles = driver.getWindowHandles();
        for (String h : handles) {
            if (!h.equals(original)) {
                driver.switchTo().window(h);
                break;
            }
        }
        return original;
    }
}
