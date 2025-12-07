package com.ecom.cart_service.service;

import com.ecom.cart_service.config.AppConstants;
import com.ecom.cart_service.dto.request.AddToCartDTO;
import com.ecom.cart_service.dto.request.UpdateQuantityDTO;
import com.ecom.cart_service.dto.response.CartDTO;
import com.ecom.cart_service.entity.Cart;
import com.ecom.cart_service.exception.CartNotFoundException;
import com.ecom.cart_service.mapper.CartMapper;
import com.ecom.cart_service.repository.CartRepository;
import com.ecom.cart_service.service.impl.CartServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static com.ecom.cart_service.testdata.CartTestDataBuilder.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CartServiceImpl
 * Uses CartTestDataBuilder for centralized test data creation
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Cart Service Tests")
class CartServiceImplTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartMapper cartMapper;

    @InjectMocks
    private CartServiceImpl cartService;

    private Cart cart;
    private CartDTO cartDTO;
    private AddToCartDTO addToCartDTO;
    private UpdateQuantityDTO updateQuantityDTO;

    @BeforeEach
    void setUp() {
        // Use test data builder for initialization
        cart = createDefaultCart();
        cartDTO = createDefaultCartDTO();
        addToCartDTO = createDefaultAddToCartDTO();
        updateQuantityDTO = createDefaultUpdateQuantityDTO();
    }

    @Test
    @DisplayName("Should add new product to cart when product doesn't exist")
    void shouldAddNewProductToCart_WhenProductDoesNotExist() {
        // Given
        when(cartRepository.findByUserIdAndProductId(DEFAULT_USER_ID, DEFAULT_PRODUCT_ID))
                .thenReturn(Optional.empty());
        when(cartMapper.toEntity(any(AddToCartDTO.class))).thenReturn(cart);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(cartDTO);

        // When
        CartDTO result = cartService.addToCart(addToCartDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(DEFAULT_CART_ID);
        assertThat(result.getUserId()).isEqualTo(DEFAULT_USER_ID);
        assertThat(result.getProductId()).isEqualTo(DEFAULT_PRODUCT_ID);
        assertThat(result.getQuantity()).isEqualTo(DEFAULT_QUANTITY);

        verify(cartRepository, times(1)).findByUserIdAndProductId(DEFAULT_USER_ID, DEFAULT_PRODUCT_ID);
        verify(cartMapper, times(1)).toEntity(addToCartDTO);
        verify(cartRepository, times(1)).save(any(Cart.class));
        verify(cartMapper, times(1)).toResponse(any(Cart.class));
    }

    @Test
    @DisplayName("Should update quantity when product already exists in cart")
    void shouldUpdateQuantity_WhenProductAlreadyExists() {
        // Given
        Cart existingCart = createCartWithQuantity(3);
        Cart updatedCart = createCartWithQuantity(5);
        CartDTO updatedCartDTO = createCartDTOWithQuantity(5);

        when(cartRepository.findByUserIdAndProductId(DEFAULT_USER_ID, DEFAULT_PRODUCT_ID))
                .thenReturn(Optional.of(existingCart));
        when(cartRepository.save(any(Cart.class))).thenReturn(updatedCart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(updatedCartDTO);

        // When
        CartDTO result = cartService.addToCart(addToCartDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getQuantity()).isEqualTo(5);

        verify(cartRepository, times(1)).findByUserIdAndProductId(DEFAULT_USER_ID, DEFAULT_PRODUCT_ID);
        verify(cartMapper, never()).toEntity(any());
        verify(cartRepository, times(1)).save(any(Cart.class));
        verify(cartMapper, times(1)).toResponse(any(Cart.class));
    }

    @Test
    @DisplayName("Should handle null values gracefully when adding to cart")
    void shouldHandleNullValues_WhenAddingToCart() {
        // Given
        AddToCartDTO nullDTO = null;

        // When & Then
        assertThatThrownBy(() -> cartService.addToCart(nullDTO))
                .isInstanceOf(NullPointerException.class);
    }

    @Test
    @DisplayName("Should add product with custom quantity")
    void shouldAddProduct_WithCustomQuantity() {
        // Given
        Integer customQuantity = 10;
        AddToCartDTO customAddDTO = createAddToCartDTOWithQuantity(customQuantity);
        Cart customCart = createCartWithQuantity(customQuantity);
        CartDTO customCartDTO = createCartDTOWithQuantity(customQuantity);

        when(cartRepository.findByUserIdAndProductId(anyLong(), anyLong()))
                .thenReturn(Optional.empty());
        when(cartMapper.toEntity(any(AddToCartDTO.class))).thenReturn(customCart);
        when(cartRepository.save(any(Cart.class))).thenReturn(customCart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(customCartDTO);

        // When
        CartDTO result = cartService.addToCart(customAddDTO);

        // Then
        assertThat(result.getQuantity()).isEqualTo(customQuantity);
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    @DisplayName("Should return list of cart items for user")
    void shouldReturnListOfCartItems_ForUser() {
        // Given
        List<Cart> cartList = createCartListForUser(DEFAULT_USER_ID, 2);
        List<CartDTO> cartDTOList = createCartDTOList(2);

        when(cartRepository.findAllByUserId(DEFAULT_USER_ID)).thenReturn(cartList);
        when(cartMapper.toResponse(cartList.get(0))).thenReturn(cartDTOList.get(0));
        when(cartMapper.toResponse(cartList.get(1))).thenReturn(cartDTOList.get(1));

        // When
        List<CartDTO> result = cartService.getUserCart(DEFAULT_USER_ID);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);

        verify(cartRepository, times(1)).findAllByUserId(DEFAULT_USER_ID);
        verify(cartMapper, times(2)).toResponse(any(Cart.class));
    }

    @Test
    @DisplayName("Should return empty list when user has no cart items")
    void shouldReturnEmptyList_WhenUserHasNoCartItems() {
        // Given
        when(cartRepository.findAllByUserId(DEFAULT_USER_ID)).thenReturn(List.of());

        // When
        List<CartDTO> result = cartService.getUserCart(DEFAULT_USER_ID);

        // Then
        assertThat(result).isNotNull();
        assertThat(result).isEmpty();

        verify(cartRepository, times(1)).findAllByUserId(DEFAULT_USER_ID);
        verify(cartMapper, never()).toResponse(any());
    }

    @Test
    @DisplayName("Should handle invalid user ID when getting cart")
    void shouldHandleInvalidUserId_WhenGettingCart() {
        // Given
        Long invalidUserId = -1L;
        when(cartRepository.findAllByUserId(invalidUserId)).thenReturn(List.of());

        // When
        List<CartDTO> result = cartService.getUserCart(invalidUserId);

        // Then
        assertThat(result).isEmpty();
        verify(cartRepository, times(1)).findAllByUserId(invalidUserId);
    }

    @Test
    @DisplayName("Should return cart for multiple users separately")
    void shouldReturnCart_ForMultipleUsersSeparately() {
        // Given
        Long user1 = DEFAULT_USER_ID;
        Long user2 = ALT_USER_ID;

        List<Cart> user1Carts = createCartListForUser(user1, 2);
        List<Cart> user2Carts = createCartListForUser(user2, 1);

        when(cartRepository.findAllByUserId(user1)).thenReturn(user1Carts);
        when(cartRepository.findAllByUserId(user2)).thenReturn(user2Carts);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(cartDTO);

        // When
        List<CartDTO> user1Result = cartService.getUserCart(user1);
        List<CartDTO> user2Result = cartService.getUserCart(user2);

        // Then
        assertThat(user1Result).hasSize(2);
        assertThat(user2Result).hasSize(1);
    }

    @Test
    @DisplayName("Should update cart item quantity successfully")
    void shouldUpdateCartItemQuantity_Successfully() {
        // Given
        Integer newQuantity = 5;
        Cart updatedCart = createCartWithQuantity(newQuantity);
        CartDTO updatedCartDTO = createCartDTOWithQuantity(newQuantity);

        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID))
                .thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(updatedCart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(updatedCartDTO);

        // When
        CartDTO result = cartService.updateCartItemQuantity(
                DEFAULT_CART_ID, DEFAULT_USER_ID, updateQuantityDTO);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getQuantity()).isEqualTo(newQuantity);

        verify(cartRepository, times(1)).findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID);
        verify(cartRepository, times(1)).save(any(Cart.class));
        verify(cartMapper, times(1)).toResponse(any(Cart.class));
    }

    @Test
    @DisplayName("Should throw exception when cart item not found for update")
    void shouldThrowException_WhenCartItemNotFoundForUpdate() {
        // Given
        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> cartService.updateCartItemQuantity(
                DEFAULT_CART_ID, DEFAULT_USER_ID, updateQuantityDTO))
                .isInstanceOf(CartNotFoundException.class)
                .hasMessage(com.ecom.cart_service.config.AppConstants.DATA_NOT_FOUND);

        verify(cartRepository, times(1)).findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID);
        verify(cartRepository, never()).save(any());
        verify(cartMapper, never()).toResponse(any());
    }

    @Test
    @DisplayName("Should throw exception when updating with wrong user ID")
    void shouldThrowException_WhenUpdatingWithWrongUserId() {
        // Given
        Long wrongUserId = 999L;
        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, wrongUserId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> cartService.updateCartItemQuantity(
                DEFAULT_CART_ID, wrongUserId, updateQuantityDTO))
                .isInstanceOf(CartNotFoundException.class)
                .hasMessage(AppConstants.DATA_NOT_FOUND);

        verify(cartRepository, times(1)).findByIdAndUserId(DEFAULT_CART_ID, wrongUserId);
    }

    @Test
    @DisplayName("Should update quantity to minimum value")
    void shouldUpdateQuantity_ToMinimumValue() {
        // Given
        UpdateQuantityDTO minQuantityDTO = createUpdateQuantityDTO(1);
        Cart updatedCart = createCartWithQuantity(1);
        CartDTO updatedCartDTO = createCartDTOWithQuantity(1);

        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID))
                .thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(updatedCart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(updatedCartDTO);

        // When
        CartDTO result = cartService.updateCartItemQuantity(
                DEFAULT_CART_ID, DEFAULT_USER_ID, minQuantityDTO);

        // Then
        assertThat(result.getQuantity()).isEqualTo(1);
        verify(cartRepository, times(1)).save(any(Cart.class));
    }

    @Test
    @DisplayName("Should update quantity to maximum value")
    void shouldUpdateQuantity_ToMaximumValue() {
        // Given
        UpdateQuantityDTO maxQuantityDTO = createUpdateQuantityDTO(9999);
        Cart updatedCart = createCartWithQuantity(9999);
        CartDTO updatedCartDTO = createCartDTOWithQuantity(9999);

        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID))
                .thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenReturn(updatedCart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(updatedCartDTO);

        // When
        CartDTO result = cartService.updateCartItemQuantity(
                DEFAULT_CART_ID, DEFAULT_USER_ID, maxQuantityDTO);

        // Then
        assertThat(result.getQuantity()).isEqualTo(9999);
    }

    @Test
    @DisplayName("Should remove product from cart successfully")
    void shouldRemoveProductFromCart_Successfully() {
        // Given
        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID))
                .thenReturn(Optional.of(cart));
        doNothing().when(cartRepository).delete(any(Cart.class));

        // When
        cartService.removeProductItemFromCart(DEFAULT_CART_ID, DEFAULT_USER_ID);

        // Then
        verify(cartRepository, times(1)).findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID);
        verify(cartRepository, times(1)).delete(cart);
    }

    @Test
    @DisplayName("Should throw exception when cart item not found for removal")
    void shouldThrowException_WhenCartItemNotFoundForRemoval() {
        // Given
        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> cartService.removeProductItemFromCart(
                DEFAULT_CART_ID, DEFAULT_USER_ID))
                .isInstanceOf(CartNotFoundException.class)
                .hasMessage(AppConstants.DATA_NOT_FOUND);

        verify(cartRepository, times(1)).findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID);
        verify(cartRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Should throw exception when removing with wrong user ID")
    void shouldThrowException_WhenRemovingWithWrongUserId() {
        // Given
        Long wrongUserId = 999L;
        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, wrongUserId))
                .thenReturn(Optional.empty());

        // When & Then
        assertThatThrownBy(() -> cartService.removeProductItemFromCart(
                DEFAULT_CART_ID, wrongUserId))
                .isInstanceOf(CartNotFoundException.class)
                .hasMessage(AppConstants.DATA_NOT_FOUND);

        verify(cartRepository, times(1)).findByIdAndUserId(DEFAULT_CART_ID, wrongUserId);
        verify(cartRepository, never()).delete(any());
    }

    @Test
    @DisplayName("Should handle multiple removals correctly")
    void shouldHandleMultipleRemovals_Correctly() {
        // Given
        Cart cart1 = createCart(1L, DEFAULT_USER_ID, 201L, "Product 1",
                new BigDecimal("10.00"), 1);
        Cart cart2 = createCart(2L, DEFAULT_USER_ID, 202L, "Product 2",
                new BigDecimal("20.00"), 2);

        when(cartRepository.findByIdAndUserId(1L, DEFAULT_USER_ID))
                .thenReturn(Optional.of(cart1));
        when(cartRepository.findByIdAndUserId(2L, DEFAULT_USER_ID))
                .thenReturn(Optional.of(cart2));
        doNothing().when(cartRepository).delete(any(Cart.class));

        // When
        cartService.removeProductItemFromCart(1L, DEFAULT_USER_ID);
        cartService.removeProductItemFromCart(2L, DEFAULT_USER_ID);

        // Then
        verify(cartRepository, times(2)).delete(any(Cart.class));
    }

    @Test
    @DisplayName("Should return paginated cart items")
    void shouldReturnPaginatedCartItems() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        List<Cart> cartList = createCartListForUser(DEFAULT_USER_ID, 2);
        Page<Cart> cartPage = new PageImpl<>(cartList, pageable, cartList.size());

        when(cartRepository.findAll(pageable)).thenReturn(cartPage);

        // When
        Page<Cart> result = cartService.getUserCartItems(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getNumber()).isEqualTo(0);
        assertThat(result.getSize()).isEqualTo(10);

        verify(cartRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should return empty page when no cart items exist")
    void shouldReturnEmptyPage_WhenNoCartItemsExist() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Cart> emptyPage = new PageImpl<>(List.of(), pageable, 0);

        when(cartRepository.findAll(pageable)).thenReturn(emptyPage);

        // When
        Page<Cart> result = cartService.getUserCartItems(pageable);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);

        verify(cartRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should handle different page sizes")
    void shouldHandleDifferentPageSizes() {
        // Given
        Pageable pageable = PageRequest.of(0, 5);
        List<Cart> cartList = createCartListForUser(DEFAULT_USER_ID, 5);
        Page<Cart> cartPage = new PageImpl<>(cartList, pageable, 20);

        when(cartRepository.findAll(pageable)).thenReturn(cartPage);

        // When
        Page<Cart> result = cartService.getUserCartItems(pageable);

        // Then
        assertThat(result.getContent()).hasSize(5);
        assertThat(result.getTotalElements()).isEqualTo(20);
        assertThat(result.getTotalPages()).isEqualTo(4);

        verify(cartRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Should return correct page when requesting second page")
    void shouldReturnCorrectPage_WhenRequestingSecondPage() {
        // Given
        Pageable pageable = PageRequest.of(1, 10);
        List<Cart> cartList = List.of(
                createCart(11L, DEFAULT_USER_ID, 211L, "Product 11",
                        new BigDecimal("110.00"), 1),
                createCart(12L, DEFAULT_USER_ID, 212L, "Product 12",
                        new BigDecimal("120.00"), 1)
        );
        Page<Cart> cartPage = new PageImpl<>(cartList, pageable, 12);

        when(cartRepository.findAll(pageable)).thenReturn(cartPage);

        // When
        Page<Cart> result = cartService.getUserCartItems(pageable);

        // Then
        assertThat(result.getNumber()).isEqualTo(1);
        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(12);

        verify(cartRepository, times(1)).findAll(pageable);
    }

    @Test
    @DisplayName("Integration: Add product, update quantity, then remove")
    void integrationTest_AddUpdateRemove() {
        // Add product
        when(cartRepository.findByUserIdAndProductId(DEFAULT_USER_ID, DEFAULT_PRODUCT_ID))
                .thenReturn(Optional.empty());
        when(cartMapper.toEntity(any(AddToCartDTO.class))).thenReturn(cart);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(cartDTO);

        CartDTO addedCart = cartService.addToCart(addToCartDTO);
        assertThat(addedCart).isNotNull();

        // Update quantity
        when(cartRepository.findByIdAndUserId(DEFAULT_CART_ID, DEFAULT_USER_ID))
                .thenReturn(Optional.of(cart));
        CartDTO updatedCart = cartService.updateCartItemQuantity(
                DEFAULT_CART_ID, DEFAULT_USER_ID, updateQuantityDTO);
        assertThat(updatedCart).isNotNull();

        // Remove product
        doNothing().when(cartRepository).delete(any(Cart.class));
        cartService.removeProductItemFromCart(DEFAULT_CART_ID, DEFAULT_USER_ID);

        verify(cartRepository, times(1)).delete(any(Cart.class));
    }

    @Test
    @DisplayName("Integration: Add same product multiple times")
    void integrationTest_AddSameProductMultipleTimes() {
        // First add
        when(cartRepository.findByUserIdAndProductId(DEFAULT_USER_ID, DEFAULT_PRODUCT_ID))
                .thenReturn(Optional.empty())
                .thenReturn(Optional.of(cart));
        when(cartMapper.toEntity(any(AddToCartDTO.class))).thenReturn(cart);
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartMapper.toResponse(any(Cart.class))).thenReturn(cartDTO);

        cartService.addToCart(addToCartDTO);

        // Second add (should update quantity)
        cartService.addToCart(addToCartDTO);

        verify(cartRepository, times(2)).save(any(Cart.class));
    }

    @Test
    @DisplayName("Integration: User with multiple products workflow")
    void integrationTest_UserWithMultipleProducts() {
        // Given
        AddToCartDTO product1DTO = createAddToCartDTOForUser(DEFAULT_USER_ID, 201L);
        AddToCartDTO product2DTO = createAddToCartDTOForUser(DEFAULT_USER_ID, 202L);

        Cart product1Cart = createCartForUser(DEFAULT_USER_ID, 201L);
        Cart product2Cart = createCartForUser(DEFAULT_USER_ID, 202L);

        // Add first product
        when(cartRepository.findByUserIdAndProductId(DEFAULT_USER_ID, 201L))
                .thenReturn(Optional.empty());
        when(cartMapper.toEntity(product1DTO)).thenReturn(product1Cart);
        when(cartRepository.save(product1Cart)).thenReturn(product1Cart);
        when(cartMapper.toResponse(product1Cart)).thenReturn(cartDTO);

        cartService.addToCart(product1DTO);

        // Add second product
        when(cartRepository.findByUserIdAndProductId(DEFAULT_USER_ID, 202L))
                .thenReturn(Optional.empty());
        when(cartMapper.toEntity(product2DTO)).thenReturn(product2Cart);
        when(cartRepository.save(product2Cart)).thenReturn(product2Cart);
        when(cartMapper.toResponse(product2Cart)).thenReturn(cartDTO);

        cartService.addToCart(product2DTO);

        // Verify both products added
        verify(cartRepository, times(2)).save(any(Cart.class));
    }
}