package com.company.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Remembers the element used by the current step so its screenshot shows it highlighted. */
public final class HighlightTracker {
    private static final ThreadLocal<WebElement> ELEMENT = new ThreadLocal<>();

    private HighlightTracker() {}

    public static void set(WebElement el) {
        ELEMENT.set(el);
    }

    public static WebElement get() {
        return ELEMENT.get();
    }

    public static void highlight(WebDriver driver) {
        WebElement el = ELEMENT.get();
        if (el != null) {
            ((JavascriptExecutor) driver).executeScript("arguments[0].style.outline='4px solid magenta';", el);
        }
    }

    public static void clear(WebDriver driver) {
        WebElement el = ELEMENT.get();
        if (el != null) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].style.outline='';", el);
            } catch (RuntimeException ignored) {
                // the element may have been replaced by a page navigation
            }
            ELEMENT.remove();
        }
    }
}
