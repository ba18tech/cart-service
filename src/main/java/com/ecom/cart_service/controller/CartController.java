package com.ecom.cart_service.controller;

import com.ecom.cart_service.config.ApiResponse;
import com.ecom.cart_service.config.AppConstants;
import com.ecom.cart_service.config.Pagination;
import com.ecom.cart_service.dto.request.AddToCartDTO;
import com.ecom.cart_service.dto.request.UpdateQuantityDTO;
import com.ecom.cart_service.dto.response.CartDTO;
import com.ecom.cart_service.entity.Cart;
import com.ecom.cart_service.mapper.CartMapper;
import com.ecom.cart_service.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.data.domain.Pageable;
import java.util.List;

@RestController
@RequestMapping("/api/v1/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;
    private final CartMapper cartMapper;

    @PostMapping
    public ResponseEntity<ApiResponse<CartDTO>> addToCart(
            @Valid @RequestBody AddToCartDTO addToCartRequest) {
        CartDTO cartResponse = cartService.addToCart(addToCartRequest);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(cartResponse, AppConstants.ADD_PRODUCT_ADDED_SUCCESSFULLY));
    }

    @PutMapping("/{cartId}/user/{userId}")
    public ResponseEntity<ApiResponse<CartDTO>> updateCartItemQuantity(
            @PathVariable Long cartId,
            @PathVariable Long userId,
            @Valid @RequestBody UpdateQuantityDTO updateQuantityRequest) {

        CartDTO response = cartService.updateCartItemQuantity(cartId, userId, updateQuantityRequest);
        return ResponseEntity.ok(ApiResponse.success(response, AppConstants.UPDATE_PRODUCT_QUANTITY_SUCCESSFULLY));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<CartDTO>>> getUserCart(@PathVariable Long userId) {
        List<CartDTO> response = cartService.getUserCart(userId);
        return ResponseEntity.ok(ApiResponse.success(response, AppConstants.GET_PRODUCT_SUCCESSFULLY));
    }

    @DeleteMapping("/{cartId}/user/{userId}")
    public ResponseEntity<ApiResponse<Void>> removeFromCart(@PathVariable Long cartId, @PathVariable Long userId) {
        cartService.removeProductItemFromCart(cartId, userId);
        return ResponseEntity.ok(ApiResponse.success(AppConstants.REMOVE_PRODUCT_FROM_CART_SUCCESSFULLY));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<CartDTO>>> getCartItems(Pageable pageable) {
        // Fetch paged cart items
        Page<Cart> userCartItems = cartService.getUserCartItems(pageable);

        // Map Cart -> CartDTO
        List<CartDTO> cartDTOs = userCartItems.getContent()
                .stream()
                .map(cartMapper::toResponse)
                .toList();

        // Return ApiResponse with list and pagination
        return ResponseEntity.ok(
                ApiResponse.success(cartDTOs, AppConstants.GET_PRODUCT_SUCCESSFULLY, Pagination.toPagination(userCartItems))
        );
    }
}
