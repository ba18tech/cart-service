package com.ecom.cart_service.service;

import com.ecom.cart_service.dto.request.AddToCartDTO;
import com.ecom.cart_service.dto.request.UpdateQuantityDTO;
import com.ecom.cart_service.dto.response.CartDTO;
import com.ecom.cart_service.entity.Cart;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface CartService {
    CartDTO addToCart(AddToCartDTO addToCartRequest);
    List<CartDTO> getUserCart(Long userId);
    CartDTO updateCartItemQuantity(Long cartId, Long userId, UpdateQuantityDTO updateRequest);
    void removeProductItemFromCart(Long cartId, Long userId);
    Page<Cart> getUserCartItems(Pageable pageable);
}
