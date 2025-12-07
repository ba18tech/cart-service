package com.ecom.cart_service.mapper;

import com.ecom.cart_service.dto.request.AddToCartDTO;
import com.ecom.cart_service.dto.response.CartDTO;
import com.ecom.cart_service.entity.Cart;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class CartMapper {
    /*
        Convert AddToCart request to cart entity
     */
    public Cart toEntity(AddToCartDTO request) {
        return Cart.builder()
                .userId(request.getUserId())
                .productId(request.getProductId())
                .productName(request.getProductName())
                .price(request.getPrice())
                .quantity(request.getQuantity())
                .build();
    }

    public CartDTO toResponse(Cart cart) {
        return CartDTO.builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .productId(cart.getProductId())
                .productName(cart.getProductName())
                .price(cart.getPrice())
                .quantity(cart.getQuantity())
                .totalPrice(cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity())))
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();

    }
}
