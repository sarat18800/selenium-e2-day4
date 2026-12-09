package com.company.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/** Page Factory page with fluent navigation (https://www.saucedemo.com). */
public class LoginPage extends BasePage {

    @FindBy(id = "user-name")
    private WebElement username;

    @FindBy(id = "password")
    private WebElement password;

    @FindBy(id = "login-button")
    private WebElement loginBtn;

    @FindBy(css = "h3[data-test='error']")
    private WebElement errorMsg;

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public HomePage loginAs(String user, String pwd) {
        log.info("Logging in as {}", user);
        type(username, user);
        type(password, pwd);
        click(loginBtn);
        return new HomePage(driver);
    }

    public String getError() {
        return getText(errorMsg);
    }
}
