package com.company.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class CartPage extends BasePage {

    @FindBy(css = ".cart_item .inventory_item_name")
    private List<WebElement> items;

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public List<String> getItemNames() {
        return items.stream().map(WebElement::getText).toList();
    }
}
