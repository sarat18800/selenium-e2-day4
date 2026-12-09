package com.company.cucumber.steps;

import com.company.config.ConfigReader;
import com.company.cucumber.context.TestContext;
import com.company.pages.LoginPage;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/** step definitions with Cucumber expressions. */
public class LoginSteps {
    private final TestContext ctx;

    public LoginSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @Given("the user is on the login page")
    public void onLoginPage() {
        ctx.getDriver().get(ConfigReader.get("base.url"));
        ctx.setLoginPage(new LoginPage(ctx.getDriver()));
    }

    @Given("the user is logged in as {string}")
    public void loggedInAs(String user) {
        onLoginPage();
        login(user, "secret_sauce");
    }

    @When("the user logs in with username {string} and password {string}")
    public void login(String user, String pwd) {
        ctx.setHomePage(ctx.getLoginPage().loginAs(user, pwd));
    }

    @Then("the products page should be displayed")
    public void productsDisplayed() {
        Assert.assertTrue(ctx.getHomePage().isWelcomeDisplayed());
    }

    @Then("the error message {string} should be shown")
    public void errorShown(String expected) {
        Assert.assertEquals(ctx.getLoginPage().getError(), expected);
    }

    @Then("the login result should be {string}")
    public void loginResult(String result) {
        switch (result) {
            case "success" -> Assert.assertTrue(ctx.getHomePage().isWelcomeDisplayed());
            case "locked" -> Assert.assertTrue(ctx.getLoginPage().getError().contains("locked out"));
            default -> Assert.assertTrue(ctx.getLoginPage().getError().contains("do not match"));
        }
    }
}
