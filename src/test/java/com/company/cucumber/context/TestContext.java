package com.company.cucumber.context;

import com.company.config.ConfigReader;
import com.company.driver.DriverFactory;
import com.company.driver.DriverManager;
import com.company.pages.HomePage;
import com.company.pages.LoginPage;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

/**
 * state shared between step classes. PicoContainer creates ONE instance per scenario
 * and injects it into every step / hook constructor. The browser starts lazily, so @api / @db
 * scenarios never open one.
 */
public class TestContext {
    private final Map<String, Object> data = new HashMap<>();
    private LoginPage loginPage;
    private HomePage homePage;

    public WebDriver getDriver() {
        if (!DriverManager.hasDriver()) {
            DriverManager.setDriver(DriverFactory.createDriver(ConfigReader.get("browser")));
        }
        return DriverManager.getDriver();
    }

    public LoginPage getLoginPage() { return loginPage; }
    public void setLoginPage(LoginPage p) { loginPage = p; }

    public HomePage getHomePage() { return homePage; }
    public void setHomePage(HomePage h) { homePage = h; }

    public void put(String key, Object value) { data.put(key, value); }

    @SuppressWarnings("unchecked")
    public <T> T get(String key) { return (T) data.get(key); }
}
