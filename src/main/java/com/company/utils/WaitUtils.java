package com.company.utils;

import com.company.config.ConfigReader;
import com.company.driver.DriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** reusable explicit waits. */
public final class WaitUtils {
    private WaitUtils() {}

    private static WebDriverWait w() {
        return new WebDriverWait(DriverManager.getDriver(), Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
    }

    public static WebElement visible(By by) {
        return w().until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    public static WebElement clickable(By by) {
        return w().until(ExpectedConditions.elementToBeClickable(by));
    }

    public static boolean invisible(By by) {
        return w().until(ExpectedConditions.invisibilityOfElementLocated(by));
    }

    public static void pageLoaded() {
        w().until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }
}
