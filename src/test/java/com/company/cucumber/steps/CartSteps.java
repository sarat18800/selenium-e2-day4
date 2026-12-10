package com.company.cucumber.steps;

import com.company.cucumber.context.TestContext;
import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

import java.util.Map;

/** Data Tables + state shared through TestContext. */
public class CartSteps {
    private final TestContext ctx;

    public CartSteps(TestContext ctx) {
        this.ctx = ctx;
    }

    @When("the user adds the following products to the cart")
    public void addProducts(DataTable table) {
        for (Map<String, String> row : table.asMaps()) {
            ctx.getHomePage().addToCart(row.get("product"));
        }
    }

    @Then("the cart badge should show {int}")
    public void cartBadge(int expected) {
        Assert.assertTrue(ctx.getHomePage().waitForCartCount(expected),
                "Cart badge did not reach " + expected + " (actual: " + ctx.getHomePage().getCartCount() + ")");
    }

    @Then("the cart should be empty")
    public void cartEmpty() {
        Assert.assertEquals(ctx.getHomePage().getCartCount(), 0);
    }
}
