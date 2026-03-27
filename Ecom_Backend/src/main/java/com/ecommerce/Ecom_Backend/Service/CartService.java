package com.ecommerce.Ecom_Backend.Service;

import com.ecommerce.Ecom_Backend.DTOs.Request.CartRequest;
import jakarta.transaction.Transactional;

import java.util.List;

public interface CartService {
    CartRequest addProductToCart(Long productId,Integer quantity);

    List<CartRequest>getAllCart();

    CartRequest getCart(String email,Long cartId);

    @Transactional
    CartRequest updateProductQuantityInCart(Long productId,Integer quantity);

    void updateProductInCart(Long cartId, Long productId);

    String deleteProductFromCart(Long cartId,Long productId);
}
