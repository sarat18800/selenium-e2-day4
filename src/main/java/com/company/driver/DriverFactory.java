package com.company.driver;

import com.company.config.ConfigReader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

import java.net.MalformedURLException;
import java.net.URL;

/**
 * Driver Factory pattern.
 * ONE place decides which browser to create, based on config (browser / headless / grid.url).
 * grid.url empty  -> local browser (Selenium Manager downloads the driver).
 * grid.url filled -> RemoteWebDriver on Selenium Grid (e.g. -Dgrid.url=http://localhost:4444).
 */
public final class DriverFactory {
    private static final Logger log = LogManager.getLogger(DriverFactory.class);

    private DriverFactory() {}

    public static WebDriver createDriver(String browser) {
        boolean headless = ConfigReader.getBoolean("headless");
        String gridUrl = ConfigReader.get("grid.url", "").trim();
        String b = browser == null ? "chrome" : browser.toLowerCase();
        log.info("Creating {} driver (headless={}, grid={})", b, headless, gridUrl.isEmpty() ? "no" : gridUrl);

        Capabilities options = options(b, headless);
        if (!gridUrl.isEmpty()) {
            try {
                return new RemoteWebDriver(new URL(gridUrl), options);
            } catch (MalformedURLException e) {
                throw new IllegalArgumentException("Invalid grid.url: " + gridUrl, e);
            }
        }
        switch (b) {
            case "firefox": return new FirefoxDriver((FirefoxOptions) options);
            case "edge":    return new EdgeDriver((EdgeOptions) options);
            default:        return new ChromeDriver((ChromeOptions) options);
        }
    }

    private static Capabilities options(String b, boolean headless) {
        switch (b) {
            case "firefox": {
                FirefoxOptions ff = new FirefoxOptions();
                if (headless) ff.addArguments("-headless");
                return ff;
            }
            case "edge": {
                EdgeOptions edge = new EdgeOptions();
                if (headless) edge.addArguments("--headless=new");
                edge.addArguments("--window-size=1920,1080");
                return edge;
            }
            default: {
                ChromeOptions ch = new ChromeOptions();
                if (headless) {
                    // --no-sandbox / --disable-dev-shm-usage: needed on Linux CI agents and Docker
                    ch.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage");
                }
                ch.addArguments("--window-size=1920,1080", "--disable-search-engine-choice-screen");
                return ch;
            }
        }
    }
}
