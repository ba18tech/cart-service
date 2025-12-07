package com.ecom.cart_service.controller;

import com.ecom.cart_service.config.AppConstants;
import com.ecom.cart_service.dto.request.AddToCartDTO;
import com.ecom.cart_service.dto.request.UpdateQuantityDTO;
import com.ecom.cart_service.entity.Cart;
import com.ecom.cart_service.repository.CartRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for CartController
 * Tests actual HTTP requests and responses with real database operations
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Cart Controller Integration Tests")
class CartControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CartRepository cartRepository;

    private static final String BASE_URL = "/api/v1/cart";
    private static final Long TEST_USER_ID = 100L;
    private static final Long TEST_PRODUCT_ID = 200L;
    private static final String TEST_PRODUCT_NAME = "Test Product";
    private static final BigDecimal TEST_PRICE = new BigDecimal("99.99");
    private static final Integer TEST_QUANTITY = 2;

    @BeforeEach
    void setUp() {
        // Clean up database before each test
        cartRepository.deleteAll();
    }

    @AfterEach
    void tearDown() {
        // Clean up after each test
        cartRepository.deleteAll();
    }

    @Test
    @Order(1)
    @DisplayName("Should add new product to cart successfully")
    void shouldAddNewProductToCart_Successfully() throws Exception {
        // Given
        AddToCartDTO request = createAddToCartRequest(
                TEST_USER_ID, TEST_PRODUCT_ID, TEST_PRODUCT_NAME, TEST_PRICE, TEST_QUANTITY);

        // When & Then
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value(AppConstants.ADD_PRODUCT_ADDED_SUCCESSFULLY))
                .andExpect(jsonPath("$.data.userId").value(TEST_USER_ID))
                .andExpect(jsonPath("$.data.productId").value(TEST_PRODUCT_ID))
                .andExpect(jsonPath("$.data.productName").value(TEST_PRODUCT_NAME))
                .andExpect(jsonPath("$.data.price").value(TEST_PRICE.doubleValue()))
                .andExpect(jsonPath("$.data.quantity").value(TEST_QUANTITY))
                .andExpect(jsonPath("$.data.totalPrice").value(TEST_PRICE.multiply(BigDecimal.valueOf(TEST_QUANTITY)).doubleValue()))
                .andExpect(jsonPath("$.data.id").exists())
                .andExpect(jsonPath("$.data.createdAt").exists())
                .andExpect(jsonPath("$.data.updatedAt").exists());

        // Verify in database
        Optional<Cart> savedCart = cartRepository.findByUserIdAndProductId(TEST_USER_ID, TEST_PRODUCT_ID);
        assertThat(savedCart).isPresent();
        assertThat(savedCart.get().getQuantity()).isEqualTo(TEST_QUANTITY);
    }

    @Test
    @Order(2)
    @DisplayName("Should merge quantity when adding existing product")
    void shouldMergeQuantity_WhenAddingExistingProduct() throws Exception {
        // Given - Add product first time
        Cart existingCart = createAndSaveCart(TEST_USER_ID, TEST_PRODUCT_ID, 3);

        // When - Add same product again
        AddToCartDTO request = createAddToCartRequest(
                TEST_USER_ID, TEST_PRODUCT_ID, TEST_PRODUCT_NAME, TEST_PRICE, 2);

        // Then
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.quantity").value(5)) // 3 + 2 = 5
                .andExpect(jsonPath("$.data.id").value(existingCart.getId()));

        // Verify in database
        Optional<Cart> updatedCart = cartRepository.findById(existingCart.getId());
        assertThat(updatedCart).isPresent();
        assertThat(updatedCart.get().getQuantity()).isEqualTo(5);
    }

    @Test
    @Order(3)
    @DisplayName("Should return 400 when adding product with invalid data")
    void shouldReturn400_WhenAddingProductWithInvalidData() throws Exception {
        // Given - Invalid request (negative quantity)
        AddToCartDTO request = createAddToCartRequest(
                TEST_USER_ID, TEST_PRODUCT_ID, TEST_PRODUCT_NAME, TEST_PRICE, -1);

        // When & Then
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(4)
    @DisplayName("Should return 400 when adding product with null userId")
    void shouldReturn400_WhenAddingProductWithNullUserId() throws Exception {
        // Given
        AddToCartDTO request = createAddToCartRequest(
                null, TEST_PRODUCT_ID, TEST_PRODUCT_NAME, TEST_PRICE, TEST_QUANTITY);

        // When & Then
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(5)
    @DisplayName("Should return 400 when adding product with empty product name")
    void shouldReturn400_WhenAddingProductWithEmptyName() throws Exception {
        // Given
        AddToCartDTO request = createAddToCartRequest(
                TEST_USER_ID, TEST_PRODUCT_ID, "", TEST_PRICE, TEST_QUANTITY);

        // When & Then
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(6)
    @DisplayName("Should return 400 when adding product with zero price")
    void shouldReturn400_WhenAddingProductWithZeroPrice() throws Exception {
        // Given
        AddToCartDTO request = createAddToCartRequest(
                TEST_USER_ID, TEST_PRODUCT_ID, TEST_PRODUCT_NAME, BigDecimal.ZERO, TEST_QUANTITY);

        // When & Then
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(7)
    @DisplayName("Should add multiple products to same user cart")
    void shouldAddMultipleProducts_ToSameUserCart() throws Exception {
        // Given - Two different products
        AddToCartDTO product1 = createAddToCartRequest(
                TEST_USER_ID, 201L, "Product 1", new BigDecimal("10.00"), 1);
        AddToCartDTO product2 = createAddToCartRequest(
                TEST_USER_ID, 202L, "Product 2", new BigDecimal("20.00"), 2);

        // When - Add both products
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product1)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(product2)))
                .andExpect(status().isCreated());

        // Then - Verify both products in cart
        mockMvc.perform(get(BASE_URL + "/user/" + TEST_USER_ID))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(2)));
    }

    @Test
    @Order(8)
    @DisplayName("Should update cart item quantity successfully")
    void shouldUpdateCartItemQuantity_Successfully() throws Exception {
        // Given - Cart item exists
        Cart existingCart = createAndSaveCart(TEST_USER_ID, TEST_PRODUCT_ID, 2);
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(5);

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", existingCart.getId(), TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value(AppConstants.UPDATE_PRODUCT_QUANTITY_SUCCESSFULLY))
                .andExpect(jsonPath("$.data.id").value(existingCart.getId()))
                .andExpect(jsonPath("$.data.quantity").value(5))
                .andExpect(jsonPath("$.data.totalPrice").value(TEST_PRICE.multiply(BigDecimal.valueOf(5)).doubleValue()));

        // Verify in database
        Optional<Cart> updatedCart = cartRepository.findById(existingCart.getId());
        assertThat(updatedCart).isPresent();
        assertThat(updatedCart.get().getQuantity()).isEqualTo(5);
    }

    @Test
    @Order(9)
    @DisplayName("Should update quantity to minimum value (1)")
    void shouldUpdateQuantity_ToMinimumValue() throws Exception {
        // Given
        Cart existingCart = createAndSaveCart(TEST_USER_ID, TEST_PRODUCT_ID, 10);
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(1);

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", existingCart.getId(), TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity").value(1));
    }

    @Test
    @Order(10)
    @DisplayName("Should update quantity to maximum value (9999)")
    void shouldUpdateQuantity_ToMaximumValue() throws Exception {
        // Given
        Cart existingCart = createAndSaveCart(TEST_USER_ID, TEST_PRODUCT_ID, 2);
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(9999);

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", existingCart.getId(), TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity").value(9999));
    }

    @Test
    @Order(11)
    @DisplayName("Should return 404 when updating non-existent cart item")
    void shouldReturn404_WhenUpdatingNonExistentCartItem() throws Exception {
        // Given
        Long nonExistentCartId = 999L;
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(5);

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", nonExistentCartId, TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(AppConstants.DATA_NOT_FOUND));
    }

    @Test
    @Order(12)
    @DisplayName("Should return 404 when updating cart item with wrong user ID")
    void shouldReturn404_WhenUpdatingWithWrongUserId() throws Exception {
        // Given - Cart belongs to user 100
        Cart existingCart = createAndSaveCart(100L, TEST_PRODUCT_ID, 2);
        Long wrongUserId = 999L;
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(5);

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", existingCart.getId(), wrongUserId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(13)
    @DisplayName("Should return 400 when updating with invalid quantity (zero)")
    void shouldReturn400_WhenUpdatingWithZeroQuantity() throws Exception {
        // Given
        Cart existingCart = createAndSaveCart(TEST_USER_ID, TEST_PRODUCT_ID, 2);
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(0);

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", existingCart.getId(), TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(14)
    @DisplayName("Should return 400 when updating with negative quantity")
    void shouldReturn400_WhenUpdatingWithNegativeQuantity() throws Exception {
        // Given
        Cart existingCart = createAndSaveCart(TEST_USER_ID, TEST_PRODUCT_ID, 2);
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(-5);

        // When & Then
        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", existingCart.getId(), TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andDo(print())
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    @Order(15)
    @DisplayName("Should delete cart item successfully")
    void shouldDeleteCartItem_Successfully() throws Exception {
        // Given - Cart item exists
        Cart existingCart = createAndSaveCart(TEST_USER_ID, TEST_PRODUCT_ID, 2);
        Long cartId = existingCart.getId();

        // When & Then
        mockMvc.perform(delete(BASE_URL + "/{cartId}/user/{userId}", cartId, TEST_USER_ID))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value(AppConstants.REMOVE_PRODUCT_FROM_CART_SUCCESSFULLY))
                .andExpect(jsonPath("$.data").doesNotExist());

        // Verify cart item is deleted from database
        Optional<Cart> deletedCart = cartRepository.findById(cartId);
        assertThat(deletedCart).isEmpty();
    }

    @Test
    @Order(16)
    @DisplayName("Should return 404 when deleting non-existent cart item")
    void shouldReturn404_WhenDeletingNonExistentCartItem() throws Exception {
        // Given
        Long nonExistentCartId = 999L;

        // When & Then
        mockMvc.perform(delete(BASE_URL + "/{cartId}/user/{userId}", nonExistentCartId, TEST_USER_ID))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(AppConstants.DATA_NOT_FOUND));
    }

    @Test
    @Order(17)
    @DisplayName("Should return 404 when deleting cart item with wrong user ID")
    void shouldReturn404_WhenDeletingWithWrongUserId() throws Exception {
        // Given - Cart belongs to user 100
        Cart existingCart = createAndSaveCart(100L, TEST_PRODUCT_ID, 2);
        Long wrongUserId = 999L;

        // When & Then
        mockMvc.perform(delete(BASE_URL + "/{cartId}/user/{userId}", existingCart.getId(), wrongUserId))
                .andDo(print())
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));

        // Verify cart item still exists (not deleted)
        Optional<Cart> stillExistsCart = cartRepository.findById(existingCart.getId());
        assertThat(stillExistsCart).isPresent();
    }

    @Test
    @Order(18)
    @DisplayName("Should delete multiple cart items successfully")
    void shouldDeleteMultipleCartItems_Successfully() throws Exception {
        // Given - Two cart items
        Cart cart1 = createAndSaveCart(TEST_USER_ID, 201L, 1);
        Cart cart2 = createAndSaveCart(TEST_USER_ID, 202L, 2);

        // When - Delete first item
        mockMvc.perform(delete(BASE_URL + "/{cartId}/user/{userId}", cart1.getId(), TEST_USER_ID))
                .andExpect(status().isOk());

        // Then - Verify first item deleted
        assertThat(cartRepository.findById(cart1.getId())).isEmpty();

        // When - Delete second item
        mockMvc.perform(delete(BASE_URL + "/{cartId}/user/{userId}", cart2.getId(), TEST_USER_ID))
                .andExpect(status().isOk());

        // Then - Verify second item deleted
        assertThat(cartRepository.findById(cart2.getId())).isEmpty();
    }

    @Test
    @Order(19)
    @DisplayName("Should not delete cart item belonging to different user")
    void shouldNotDeleteCartItem_BelongingToDifferentUser() throws Exception {
        // Given - Cart belongs to user 100
        Cart user100Cart = createAndSaveCart(100L, TEST_PRODUCT_ID, 2);
        Long user200Id = 200L;

        // When - User 200 tries to delete user 100's cart
        mockMvc.perform(delete(BASE_URL + "/{cartId}/user/{userId}", user100Cart.getId(), user200Id))
                .andDo(print())
                .andExpect(status().isNotFound());

        // Then - Verify cart still exists
        assertThat(cartRepository.findById(user100Cart.getId())).isPresent();
    }

    @Test
    @Order(20)
    @Transactional
    @DisplayName("Integration: Complete workflow - Add, Update, Delete")
    void integrationTest_CompleteWorkflow() throws Exception {
        // Step 1: Add product to cart
        AddToCartDTO addRequest = createAddToCartRequest(
                TEST_USER_ID, TEST_PRODUCT_ID, TEST_PRODUCT_NAME, TEST_PRICE, 2);

        MvcResult addResult = mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(addRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.quantity").value(2))
                .andReturn();

        // Extract cart ID from response
        String addResponse = addResult.getResponse().getContentAsString();
        Long cartId = objectMapper.readTree(addResponse).get("data").get("id").asLong();

        // Step 2: Update quantity
        UpdateQuantityDTO updateRequest = new UpdateQuantityDTO(5);

        mockMvc.perform(put(BASE_URL + "/{cartId}/user/{userId}", cartId, TEST_USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.quantity").value(5));

        // Step 3: Verify cart item exists
        mockMvc.perform(get(BASE_URL + "/user/" + TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].quantity").value(5));

        // Step 4: Delete cart item
        mockMvc.perform(delete(BASE_URL + "/{cartId}/user/{userId}", cartId, TEST_USER_ID))
                .andExpect(status().isOk());

        // Step 5: Verify cart is empty
        mockMvc.perform(get(BASE_URL + "/user/" + TEST_USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    @Order(21)
    @DisplayName("Integration: Multiple users with separate carts")
    void integrationTest_MultipleUsersWithSeparateCarts() throws Exception {
        // Given - Two users
        Long user1 = 100L;
        Long user2 = 200L;

        // When - Add products to both users
        AddToCartDTO user1Product = createAddToCartRequest(
                user1, 201L, "User1 Product", new BigDecimal("10.00"), 1);
        AddToCartDTO user2Product = createAddToCartRequest(
                user2, 202L, "User2 Product", new BigDecimal("20.00"), 2);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user1Product)))
                .andExpect(status().isCreated());

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(user2Product)))
                .andExpect(status().isCreated());

        // Then - Verify each user has their own cart
        mockMvc.perform(get(BASE_URL + "/user/" + user1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].productName").value("User1 Product"));

        mockMvc.perform(get(BASE_URL + "/user/" + user2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].productName").value("User2 Product"));
    }

    // ==================== HELPER METHODS ====================

    private AddToCartDTO createAddToCartRequest(Long userId, Long productId,
                                                String productName, BigDecimal price, Integer quantity) {
        return AddToCartDTO.builder()
                .userId(userId)
                .productId(productId)
                .productName(productName)
                .price(price)
                .quantity(quantity)
                .build();
    }

    private Cart createAndSaveCart(Long userId, Long productId, Integer quantity) {
        Cart cart = Cart.builder()
                .userId(userId)
                .productId(productId)
                .productName(TEST_PRODUCT_NAME)
                .price(TEST_PRICE)
                .quantity(quantity)
                .build();
        return cartRepository.save(cart);
    }
}