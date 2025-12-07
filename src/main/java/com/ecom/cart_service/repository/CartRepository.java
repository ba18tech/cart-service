package com.ecom.cart_service.repository;

import com.ecom.cart_service.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    /**
     * Find cart item by user ID and product ID
     * @param userId user ID
     * @param productId product ID
     * @return optional cart item
     */
    Optional<Cart> findByUserIdAndProductId(Long userId, Long productId);

    List<Cart> findAllByUserId(Long userId);

    Optional<Cart> findByIdAndUserId(Long id, Long userId);
}
