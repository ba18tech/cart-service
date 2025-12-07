package com.ecom.cart_service.testdata;

import com.ecom.cart_service.dto.request.AddToCartDTO;
import com.ecom.cart_service.dto.request.UpdateQuantityDTO;
import com.ecom.cart_service.dto.response.CartDTO;
import com.ecom.cart_service.entity.Cart;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Test data builder class for creating test objects
 * Provides centralized test data creation with default values
 */
public class CartTestDataBuilder {

    // Default test constants
    public static final Long DEFAULT_CART_ID = 1L;
    public static final Long DEFAULT_USER_ID = 100L;
    public static final Long DEFAULT_PRODUCT_ID = 200L;
    public static final String DEFAULT_PRODUCT_NAME = "Test Product";
    public static final BigDecimal DEFAULT_PRICE = new BigDecimal("99.99");
    public static final Integer DEFAULT_QUANTITY = 2;
    public static final LocalDateTime DEFAULT_TIMESTAMP = LocalDateTime.of(2024, 1, 1, 10, 0);

    // Alternative test constants
    public static final Long ALT_USER_ID = 101L;
    public static final Long ALT_PRODUCT_ID = 201L;
    public static final String ALT_PRODUCT_NAME = "Alternative Product";
    public static final BigDecimal ALT_PRICE = new BigDecimal("49.99");
    public static final Integer ALT_QUANTITY = 3;

    /**
     * Create a default Cart entity for testing
     */
    public static Cart createDefaultCart() {
        return Cart.builder()
                .id(DEFAULT_CART_ID)
                .userId(DEFAULT_USER_ID)
                .productId(DEFAULT_PRODUCT_ID)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(DEFAULT_QUANTITY)
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a Cart entity with custom values
     */
    public static Cart createCart(Long id, Long userId, Long productId,
                                  String productName, BigDecimal price, Integer quantity) {
        return Cart.builder()
                .id(id)
                .userId(userId)
                .productId(productId)
                .productName(productName)
                .price(price)
                .quantity(quantity)
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a Cart entity without ID (for new cart items)
     */
    public static Cart createCartWithoutId() {
        return Cart.builder()
                .userId(DEFAULT_USER_ID)
                .productId(DEFAULT_PRODUCT_ID)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(DEFAULT_QUANTITY)
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a Cart entity with custom user and product IDs
     */
    public static Cart createCartForUser(Long userId, Long productId) {
        return Cart.builder()
                .id(DEFAULT_CART_ID)
                .userId(userId)
                .productId(productId)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(DEFAULT_QUANTITY)
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a Cart entity with custom quantity
     */
    public static Cart createCartWithQuantity(Integer quantity) {
        return Cart.builder()
                .id(DEFAULT_CART_ID)
                .userId(DEFAULT_USER_ID)
                .productId(DEFAULT_PRODUCT_ID)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(quantity)
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a list of Cart entities for a user
     */
    public static List<Cart> createCartListForUser(Long userId, int count) {
        List<Cart> carts = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            carts.add(Cart.builder()
                    .id((long) (i + 1))
                    .userId(userId)
                    .productId(DEFAULT_PRODUCT_ID + i)
                    .productName(DEFAULT_PRODUCT_NAME + " " + (i + 1))
                    .price(DEFAULT_PRICE.add(BigDecimal.valueOf(i * 10)))
                    .quantity(DEFAULT_QUANTITY + i)
                    .createdAt(DEFAULT_TIMESTAMP)
                    .updatedAt(DEFAULT_TIMESTAMP)
                    .build());
        }
        return carts;
    }

    // ==================== CART DTO BUILDERS ====================

    /**
     * Create a default CartDTO for testing
     */
    public static CartDTO createDefaultCartDTO() {
        return CartDTO.builder()
                .id(DEFAULT_CART_ID)
                .userId(DEFAULT_USER_ID)
                .productId(DEFAULT_PRODUCT_ID)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(DEFAULT_QUANTITY)
                .totalPrice(calculateTotalPrice(DEFAULT_PRICE, DEFAULT_QUANTITY))
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a CartDTO with custom values
     */
    public static CartDTO createCartDTO(Long id, Long userId, Long productId,
                                        BigDecimal price, Integer quantity) {
        return CartDTO.builder()
                .id(id)
                .userId(userId)
                .productId(productId)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(price)
                .quantity(quantity)
                .totalPrice(calculateTotalPrice(price, quantity))
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a CartDTO with custom quantity
     */
    public static CartDTO createCartDTOWithQuantity(Integer quantity) {
        return CartDTO.builder()
                .id(DEFAULT_CART_ID)
                .userId(DEFAULT_USER_ID)
                .productId(DEFAULT_PRODUCT_ID)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(quantity)
                .totalPrice(calculateTotalPrice(DEFAULT_PRICE, quantity))
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create a list of CartDTO for testing
     */
    public static List<CartDTO> createCartDTOList(int count) {
        List<CartDTO> dtos = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            BigDecimal price = DEFAULT_PRICE.add(BigDecimal.valueOf(i * 10));
            Integer quantity = DEFAULT_QUANTITY + i;
            dtos.add(CartDTO.builder()
                    .id((long) (i + 1))
                    .userId(DEFAULT_USER_ID)
                    .productId(DEFAULT_PRODUCT_ID + i)
                    .productName(DEFAULT_PRODUCT_NAME + " " + (i + 1))
                    .price(price)
                    .quantity(quantity)
                    .totalPrice(calculateTotalPrice(price, quantity))
                    .createdAt(DEFAULT_TIMESTAMP)
                    .updatedAt(DEFAULT_TIMESTAMP)
                    .build());
        }
        return dtos;
    }

    /**
     * Create a default AddToCartDTO for testing
     */
    public static AddToCartDTO createDefaultAddToCartDTO() {
        return AddToCartDTO.builder()
                .userId(DEFAULT_USER_ID)
                .productId(DEFAULT_PRODUCT_ID)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(DEFAULT_QUANTITY)
                .build();
    }

    /**
     * Create an AddToCartDTO with custom values
     */
    public static AddToCartDTO createAddToCartDTO(Long userId, Long productId,
                                                  String productName, BigDecimal price, Integer quantity) {
        return AddToCartDTO.builder()
                .userId(userId)
                .productId(productId)
                .productName(productName)
                .price(price)
                .quantity(quantity)
                .build();
    }

    /**
     * Create an AddToCartDTO with custom user and product IDs
     */
    public static AddToCartDTO createAddToCartDTOForUser(Long userId, Long productId) {
        return AddToCartDTO.builder()
                .userId(userId)
                .productId(productId)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(DEFAULT_QUANTITY)
                .build();
    }

    /**
     * Create an AddToCartDTO with custom quantity
     */
    public static AddToCartDTO createAddToCartDTOWithQuantity(Integer quantity) {
        return AddToCartDTO.builder()
                .userId(DEFAULT_USER_ID)
                .productId(DEFAULT_PRODUCT_ID)
                .productName(DEFAULT_PRODUCT_NAME)
                .price(DEFAULT_PRICE)
                .quantity(quantity)
                .build();
    }


    /**
     * Create a default UpdateQuantityDTO for testing
     */
    public static UpdateQuantityDTO createDefaultUpdateQuantityDTO() {
        return UpdateQuantityDTO.builder()
                .quantity(5)
                .build();
    }

    /**
     * Create an UpdateQuantityDTO with custom quantity
     */
    public static UpdateQuantityDTO createUpdateQuantityDTO(Integer quantity) {
        return UpdateQuantityDTO.builder()
                .quantity(quantity)
                .build();
    }


    /**
     * Calculate total price (price * quantity)
     */
    private static BigDecimal calculateTotalPrice(BigDecimal price, Integer quantity) {
        return price.multiply(BigDecimal.valueOf(quantity));
    }

    /**
     * Create alternative test data (for scenarios needing different products)
     */
    public static Cart createAlternativeCart() {
        return Cart.builder()
                .id(2L)
                .userId(ALT_USER_ID)
                .productId(ALT_PRODUCT_ID)
                .productName(ALT_PRODUCT_NAME)
                .price(ALT_PRICE)
                .quantity(ALT_QUANTITY)
                .createdAt(DEFAULT_TIMESTAMP)
                .updatedAt(DEFAULT_TIMESTAMP)
                .build();
    }

    /**
     * Create CartDTO from Cart entity (for testing mapper)
     */
    public static CartDTO createCartDTOFromEntity(Cart cart) {
        return CartDTO.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .productId(cart.getProductId())
                .productName(cart.getProductName())
                .price(cart.getPrice())
                .quantity(cart.getQuantity())
                .totalPrice(calculateTotalPrice(cart.getPrice(), cart.getQuantity()))
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }

    /**
     * Builder pattern for creating custom Cart with fluent API
     */
    public static class CartBuilder {
        private Long id = DEFAULT_CART_ID;
        private Long userId = DEFAULT_USER_ID;
        private Long productId = DEFAULT_PRODUCT_ID;
        private String productName = DEFAULT_PRODUCT_NAME;
        private BigDecimal price = DEFAULT_PRICE;
        private Integer quantity = DEFAULT_QUANTITY;
        private LocalDateTime createdAt = DEFAULT_TIMESTAMP;
        private LocalDateTime updatedAt = DEFAULT_TIMESTAMP;

        public CartBuilder withId(Long id) {
            this.id = id;
            return this;
        }

        public CartBuilder withUserId(Long userId) {
            this.userId = userId;
            return this;
        }

        public CartBuilder withProductId(Long productId) {
            this.productId = productId;
            return this;
        }

        public CartBuilder withProductName(String productName) {
            this.productName = productName;
            return this;
        }

        public CartBuilder withPrice(BigDecimal price) {
            this.price = price;
            return this;
        }

        public CartBuilder withQuantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public CartBuilder withTimestamps(LocalDateTime timestamp) {
            this.createdAt = timestamp;
            this.updatedAt = timestamp;
            return this;
        }

        public Cart build() {
            return Cart.builder()
                    .id(id)
                    .userId(userId)
                    .productId(productId)
                    .productName(productName)
                    .price(price)
                    .quantity(quantity)
                    .createdAt(createdAt)
                    .updatedAt(updatedAt)
                    .build();
        }
    }

    /**
     * Get a new CartBuilder instance
     */
    public static CartBuilder aCart() {
        return new CartBuilder();
    }
}