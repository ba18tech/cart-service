package com.ecom.cart_service.service.impl;

import com.ecom.cart_service.config.AppConstants;
import com.ecom.cart_service.dto.request.AddToCartDTO;
import com.ecom.cart_service.dto.request.UpdateQuantityDTO;
import com.ecom.cart_service.dto.response.CartDTO;
import com.ecom.cart_service.entity.Cart;
import com.ecom.cart_service.exception.CartNotFoundException;
import com.ecom.cart_service.mapper.CartMapper;
import com.ecom.cart_service.repository.CartRepository;
import com.ecom.cart_service.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import org.springframework.data.domain.Pageable;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartMapper cartMapper;

    /**
     * Add the product to the cart if it doesn't exist, otherwise, update its quantity.
     */
    @Override
    public CartDTO addToCart(AddToCartDTO addToCartRequest) {
        Cart cart = cartRepository.findByUserIdAndProductId(addToCartRequest.getUserId(), addToCartRequest.getProductId())
                .map(existing -> {
                    existing.setQuantity(existing.getQuantity() + addToCartRequest.getQuantity());
                    return existing;
                })
                .orElseGet(() -> cartMapper.toEntity(addToCartRequest));
        return cartMapper.toResponse(cartRepository.save(cart));
    }

    @Override
    public List<CartDTO> getUserCart(Long userId) {
        return cartRepository.findAllByUserId(userId)
                .stream()
                .map(cartMapper::toResponse)
                .toList();
    }

    @Override
    public CartDTO updateCartItemQuantity(Long cartId, Long userId, UpdateQuantityDTO updateRequest) {
        Cart cart = cartRepository.findByIdAndUserId(cartId, userId)
                .orElseThrow(() -> new CartNotFoundException(AppConstants.DATA_NOT_FOUND));
        cart.setQuantity(updateRequest.getQuantity());
        return cartMapper.toResponse(cartRepository.save(cart));
    }

    @Override
    public void removeProductItemFromCart(Long cartId, Long userId) {
        Cart cart = cartRepository.findByIdAndUserId(cartId, userId)
                .orElseThrow(() -> new CartNotFoundException(AppConstants.DATA_NOT_FOUND));
        cartRepository.delete(cart);
    }

    @Override
    public Page<Cart> getUserCartItems(Pageable pageable) {
        return cartRepository.findAll(pageable);
    }
}
