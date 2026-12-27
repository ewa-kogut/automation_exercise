package com.qa.automation.webui;

import static org.assertj.core.api.Assertions.assertThat;

import com.qa.automation.components.CartModal;
import com.qa.automation.pages.CartPage;
import com.qa.automation.pages.HomePage;
import com.qa.automation.pages.ProductsPage;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class CartTests extends WebTestBase {

  private static final String FIRST_PRODUCT_ID = "1";
  private static final String SECOND_PRODUCT_ID = "2";

  @Test
  @Tag("TC-12")
  @DisplayName("Should show both added products in the cart with price, quantity and total")
  void shouldAddTwoProductsToCart() {
    // Arrange
    ProductsPage productsPage = new ProductsPage(driver);
    CartPage cartPage = new CartPage(driver);
    productsPage.openProductsPage();
    String firstName = productsPage.getProductName(FIRST_PRODUCT_ID);
    String firstPrice = productsPage.getProductPrice(FIRST_PRODUCT_ID);
    String secondName = productsPage.getProductName(SECOND_PRODUCT_ID);
    String secondPrice = productsPage.getProductPrice(SECOND_PRODUCT_ID);

    // Act
    productsPage.addProductToCart(FIRST_PRODUCT_ID);
    productsPage.continueShopping();
    productsPage.addProductToCart(SECOND_PRODUCT_ID);
    productsPage.viewCart();

    // Assert
    assertThat(cartPage.getProductNames()).containsExactly(firstName, secondName);
    assertThat(cartPage.getPrices()).containsExactly(firstPrice, secondPrice);
    assertThat(cartPage.getQuantities()).containsExactly("1", "1");
    assertThat(cartPage.getTotals()).containsExactly(firstPrice, secondPrice);
  }

  @Test
  @Tag("TC-17")
  @DisplayName("Should remove the chosen product from the cart and keep the other one")
  void shouldRemoveProductFromCart() {
    // Arrange
    HomePage homePage = new HomePage(driver);
    ProductsPage productsPage = new ProductsPage(driver);
    CartPage cartPage = new CartPage(driver);
    assertThat(homePage.isHomePageVisible()).as("Precondition: home page is visible").isTrue();
    productsPage.openProductsPage();
    String firstName = productsPage.getProductName(FIRST_PRODUCT_ID);
    String secondName = productsPage.getProductName(SECOND_PRODUCT_ID);
    productsPage.addProductToCart(FIRST_PRODUCT_ID);
    productsPage.continueShopping();
    productsPage.addProductToCart(SECOND_PRODUCT_ID);
    productsPage.continueShopping();
    cartPage.openCartPage();
    assertThat(cartPage.getProductNames())
        .as("Precondition: both products are in the cart")
        .containsExactly(firstName, secondName);

    // Act
    cartPage.removeProduct(FIRST_PRODUCT_ID);

    // Assert
    assertThat(cartPage.isProductRemoved(FIRST_PRODUCT_ID))
        .as("Row of the removed product should disappear")
        .isTrue();
    assertThat(cartPage.getProductNames()).containsExactly(secondName);
  }

  @Test
  @Tag("TC-22")
  @DisplayName("Should add a product from Recommended Items to the cart")
  void shouldAddRecommendedProductToCart() {
    // Arrange – WebTestBase has opened the home page
    HomePage homePage = new HomePage(driver);
    CartModal cartModal = new CartModal(driver);
    CartPage cartPage = new CartPage(driver);
    assertThat(homePage.isRecommendedItemsVisible())
        .as("Precondition: 'Recommended Items' are visible at the bottom of the page")
        .isTrue();
    assertThat(homePage.getRecommendedItemsTitle()).isEqualToIgnoringCase("Recommended Items");

    // Act
    String productName = homePage.addShownRecommendedProductToCart();
    cartModal.viewCart();

    // Assert
    assertThat(driver.getCurrentUrl()).endsWith("/view_cart");
    assertThat(cartPage.getProductNames()).containsExactly(productName);
  }

  @Test
  @Disabled("Not automated yet: planned as the next cart scenario")
  @Tag("TC-13")
  @DisplayName("Should keep the chosen product quantity in the cart")
  void shouldKeepChosenQuantityInCart() {
    // Arrange – not automated yet

    // Act – not automated yet

    // Assert – not automated yet
  }
}
