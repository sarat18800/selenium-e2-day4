package com.company.utils;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** JavaScript Executor helpers. Use only when native WebDriver actions are not possible. */
public final class JsUtils {
    private JsUtils() {}

    private static JavascriptExecutor js(WebDriver driver) {
        return (JavascriptExecutor) driver;
    }

    public static void click(WebDriver driver, WebElement el) {
        js(driver).executeScript("arguments[0].click();", el);
    }

    public static void scrollIntoView(WebDriver driver, WebElement el) {
        js(driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", el);
    }

    public static void scrollToBottom(WebDriver driver) {
        js(driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    public static void setValue(WebDriver driver, WebElement el, String value) {
        js(driver).executeScript(
                "arguments[0].value = arguments[1];"
                        + "arguments[0].dispatchEvent(new Event('input', {bubbles: true}));"
                        + "arguments[0].dispatchEvent(new Event('change', {bubbles: true}));", el, value);
    }

    public static void highlight(WebDriver driver, WebElement el) {
        js(driver).executeScript("arguments[0].style.border='3px solid red';", el);
    }

    public static String getPageTitle(WebDriver driver) {
        return (String) js(driver).executeScript("return document.title;");
    }
}
