package com.ecommerce.Ecom_Backend.Repository;

import com.ecommerce.Ecom_Backend.Models.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
@Repository
public interface CartItemRepository extends JpaRepository<CartItem,Long> {
    @Query("SELECT c FROM CartItem c WHERE c.cart.id = ?1 AND c.product.id=?2")
    CartItem findCartItemByProductIdAndCartId(Long cartId, Long productId);
    @Modifying
    @Query("DELETE FROM CartItem c WHERE c.cart.id=?1 AND c.product.id=?2")
    void deleteCartItemByProductIdAndCartId(Long cartId, Long productId);
}
