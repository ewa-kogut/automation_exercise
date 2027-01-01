package com.qa.automation.webui;

import static com.qa.automation.testdata.TestAccountData.NAME;
import static com.qa.automation.testdata.TestAccountData.PASSWORD;
import static org.assertj.core.api.Assertions.assertThat;

import com.qa.automation.api.TestAccountCleanup;
import com.qa.automation.api.clients.AccountApiClient;
import com.qa.automation.components.CartModal;
import com.qa.automation.pages.CartPage;
import com.qa.automation.pages.HomePage;
import com.qa.automation.pages.LoginPage;
import com.qa.automation.pages.ProductsPage;
import com.qa.automation.testdata.TestAccountData;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class CartTests extends WebTestBase {

  private static final String FIRST_PRODUCT_ID = "1";
  private static final String SECOND_PRODUCT_ID = "2";

  /** Set only by a test that creates an account; the other tests have nothing to clean up. */
  private String accountEmail;

  @AfterEach
  void deleteTestAccount() {
    if (accountEmail != null) {
      TestAccountCleanup.deleteAccount(accountEmail, PASSWORD);
    }
  }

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
  @Tag("TC-20")
  @DisplayName("Should keep all searched products in the cart after login")
  void shouldKeepSearchedProductsInCartAfterLogin() {
    // Arrange – the account is created through the API, then a guest searches for products
    AccountApiClient accountApiClient = new AccountApiClient();
    ProductsPage productsPage = new ProductsPage(driver);
    CartPage cartPage = new CartPage(driver);
    LoginPage loginPage = new LoginPage(driver);
    HomePage homePage = new HomePage(driver);
    String searchTerm = "jean";
    accountEmail = TestAccountData.uniqueEmail();
    Response created =
        accountApiClient.createAccount(TestAccountData.accountData(NAME, accountEmail, PASSWORD));
    assertThat(JsonPath.from(created.asString()).getInt("responseCode"))
        .as("Precondition: the API creates the account")
        .isEqualTo(201);
    productsPage.openProductsPage();
    assertThat(productsPage.getTitle())
        .as("Precondition: the All Products page is open")
        .isEqualToIgnoringCase("All Products");
    productsPage.searchFor(searchTerm);
    assertThat(productsPage.isSearchedProductsTitleVisible())
        .as("Precondition: 'Searched Products' is visible")
        .isTrue();
    List<String> foundNames = productsPage.getProductNames();
    assertThat(foundNames)
        .as("Precondition: the search finds only matching products")
        .isNotEmpty()
        .allSatisfy(name -> assertThat(name).containsIgnoringCase(searchTerm));

    // Act – the guest adds every found product, then logs in and opens the cart again
    for (String productId : productsPage.getProductIds()) {
      productsPage.addProductToCart(productId);
      productsPage.continueShopping();
    }
    cartPage.openCartPage();
    List<String> namesBeforeLogin = cartPage.getProductNames();
    loginPage.openLoginPage();
    loginPage.login(accountEmail, PASSWORD);
    boolean loggedIn = homePage.isLoggedIn();
    cartPage.openCartPage();
    List<String> namesAfterLogin = cartPage.getProductNames();

    // Assert
    assertThat(namesBeforeLogin)
        .as("Cart before login")
        .containsExactlyInAnyOrderElementsOf(foundNames);
    assertThat(loggedIn).as("The user should be logged in").isTrue();
    assertThat(namesAfterLogin)
        .as("Cart after login")
        .containsExactlyInAnyOrderElementsOf(foundNames);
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
