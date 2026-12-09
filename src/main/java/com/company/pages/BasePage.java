package com.company.pages;

import com.company.config.ConfigReader;
import com.company.utils.HighlightTracker;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** shared behaviour for every Page Factory page object. */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final Logger log = LogManager.getLogger(getClass());

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicit.wait")));
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }

    protected void click(WebElement el) {
        HighlightTracker.set(el);
        wait.until(ExpectedConditions.elementToBeClickable(el));
        demoPause(el);
        el.click();
    }

    protected void type(WebElement el, String text) {
        HighlightTracker.set(el);
        wait.until(ExpectedConditions.visibilityOf(el));
        demoPause(el);
        el.clear();
        el.sendKeys(text);
    }

    protected String getText(WebElement el) {
        HighlightTracker.set(el);
        return wait.until(ExpectedConditions.visibilityOf(el)).getText();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    /**
     * Training "slow mode": highlights the element in red and pauses so the class can follow.
     * Set demo.delay (milliseconds) in the properties file or -Ddemo.delay=1500. 0 = full speed.
     * Never use Thread.sleep for synchronisation in real tests - waits above do that job.
     */
    protected void demoPause(WebElement el) {
        long delay = Long.parseLong(ConfigReader.get("demo.delay", "0").trim());
        if (delay <= 0) {
            return;
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].style.border='3px solid red';", el);
        try {
            Thread.sleep(delay);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        ((JavascriptExecutor) driver).executeScript("arguments[0].style.border='';", el);
    }
}
