package com.qa.automation.webui;

import static org.assertj.core.api.Assertions.assertThat;

import com.qa.automation.components.LeftSidebar;
import com.qa.automation.pages.ProductDetailsPage;
import com.qa.automation.pages.ProductsPage;
import com.qa.automation.testdata.TestAccountData;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

public class ProductsTests extends WebTestBase {

  @Test
  @Tag("TC-08")
  @DisplayName("Should show the product list and the details of the first product")
  void shouldShowProductListAndProductDetails() {
    // Arrange
    ProductsPage productsPage = new ProductsPage(driver);
    ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
    productsPage.openProductsPage();
    assertThat(productsPage.getTitle()).isEqualToIgnoringCase("All Products");
    assertThat(driver.getCurrentUrl()).endsWith("/products");
    assertThat(productsPage.isProductListVisible())
        .as("The product list should be visible")
        .isTrue();
    String expectedName = productsPage.getFirstProductName();

    // Act
    productsPage.openFirstProduct();

    // Assert
    assertThat(driver.getCurrentUrl()).contains("/product_details/");
    assertThat(detailsPage.getName()).isEqualTo(expectedName);
    assertThat(detailsPage.getCategory()).matches("Category: .+");
    assertThat(detailsPage.getPrice()).matches("Rs\\. \\d+");
    assertThat(detailsPage.getAvailability()).matches("Availability: .+");
    assertThat(detailsPage.getCondition()).matches("Condition: .+");
    assertThat(detailsPage.getBrand()).matches("Brand: .+");
  }

  @Test
  @Tag("TC-09")
  @DisplayName("Should show only matching products after a search")
  void shouldShowMatchingProductsAfterSearch() {
    // Arrange
    ProductsPage productsPage = new ProductsPage(driver);
    String searchTerm = "jean";
    productsPage.openProductsPage();
    assertThat(productsPage.getTitle()).isEqualToIgnoringCase("All Products");

    // Act
    productsPage.searchFor(searchTerm);

    // Assert
    assertThat(productsPage.isSearchedProductsTitleVisible())
        .as("'Searched Products' should be visible after searching")
        .isTrue();
    assertThat(productsPage.getProductNames())
        .isNotEmpty()
        .allSatisfy(name -> assertThat(name).containsIgnoringCase(searchTerm));
  }

  @Test
  @Tag("TC-27")
  @DisplayName("Should show no products when the search term matches nothing")
  void shouldShowNoProductsForUnknownSearchTerm() {
    // Arrange
    ProductsPage productsPage = new ProductsPage(driver);
    String searchTerm = "nonexistent-" + UUID.randomUUID();
    productsPage.openProductsPage();
    assertThat(productsPage.isProductListVisible())
        .as("Precondition: products are shown before searching")
        .isTrue();

    // Act
    productsPage.searchFor(searchTerm);

    // Assert
    assertThat(productsPage.isSearchedProductsTitleVisible())
        .as("'Searched Products' should be visible after searching")
        .isTrue();
    assertThat(productsPage.isProductListEmpty()).as("No products should be shown").isTrue();
  }

  @Test
  @Tag("TC-18")
  @DisplayName("Should open the Women and Men sub-category pages from the sidebar")
  void shouldShowCategoryProducts() {
    // Arrange – WebTestBase has opened the home page
    LeftSidebar sidebar = new LeftSidebar(driver);
    ProductsPage productsPage = new ProductsPage(driver);
    assertThat(sidebar.isCategoryListVisible())
        .as("Precondition: categories are visible on the left side bar")
        .isTrue();

    // Act
    sidebar.openCategory("Women", "Tops");
    String womenTitle = productsPage.getTitle();
    String womenUrl = driver.getCurrentUrl();
    boolean womenProductsShown = productsPage.isProductListVisible();
    sidebar.openCategory("Men", "Jeans");

    // Assert
    assertThat(womenTitle).isEqualToIgnoringCase("Women - Tops Products");
    assertThat(womenUrl).endsWith("/category_products/2");
    assertThat(womenProductsShown).as("Women - Tops products should be shown").isTrue();
    assertThat(productsPage.getTitle()).isEqualToIgnoringCase("Men - Jeans Products");
    assertThat(driver.getCurrentUrl()).endsWith("/category_products/6");
    assertThat(productsPage.isProductListVisible())
        .as("Men - Jeans products should be shown")
        .isTrue();
  }

  @Test
  @Tag("TC-19")
  @DisplayName("Should open two brand pages from the sidebar, each with all its products")
  void shouldShowBrandProducts() {
    // Arrange
    LeftSidebar sidebar = new LeftSidebar(driver);
    ProductsPage productsPage = new ProductsPage(driver);
    productsPage.openProductsPage();
    assertThat(sidebar.isBrandListVisible())
        .as("Precondition: brands are visible on the left side bar")
        .isTrue();
    int poloCount = sidebar.getBrandProductCount("Polo");
    int madameCount = sidebar.getBrandProductCount("Madame");

    // Act
    sidebar.openBrand("Polo");
    String poloTitle = productsPage.getTitle();
    String poloUrl = driver.getCurrentUrl();
    int poloProductsShown = productsPage.getProductCount();
    sidebar.openBrand("Madame");

    // Assert
    assertThat(poloTitle).isEqualToIgnoringCase("Brand - Polo Products");
    assertThat(poloUrl).endsWith("/brand_products/Polo");
    assertThat(poloProductsShown).isPositive().isEqualTo(poloCount);
    assertThat(productsPage.getTitle()).isEqualToIgnoringCase("Brand - Madame Products");
    assertThat(driver.getCurrentUrl()).endsWith("/brand_products/Madame");
    assertThat(productsPage.getProductCount()).isPositive().isEqualTo(madameCount);
  }

  @Test
  @Tag("TC-21")
  @DisplayName("Should thank the user after submitting a product review")
  void shouldAddReviewOnProduct() {
    // Arrange
    ProductsPage productsPage = new ProductsPage(driver);
    ProductDetailsPage detailsPage = new ProductDetailsPage(driver);
    productsPage.openProductsPage();
    assertThat(productsPage.getTitle()).isEqualToIgnoringCase("All Products");
    productsPage.openFirstProduct();
    assertThat(detailsPage.isWriteYourReviewVisible())
        .as("Precondition: 'Write Your Review' is visible")
        .isTrue();
    assertThat(detailsPage.getWriteYourReviewTitle()).isEqualToIgnoringCase("Write Your Review");

    // Act
    detailsPage.submitReview(
        TestAccountData.NAME, TestAccountData.uniqueEmail(), "Good quality, fits well.");

    // Assert
    assertThat(detailsPage.getReviewSuccessMessage()).isEqualTo("Thank you for your review.");
  }
}
