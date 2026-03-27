package com.ecommerce.Ecom_Backend.Controller;

import com.ecommerce.Ecom_Backend.DTOs.Request.CartRequest;
import com.ecommerce.Ecom_Backend.Models.Cart;
import com.ecommerce.Ecom_Backend.Repository.CartRepository;
import com.ecommerce.Ecom_Backend.Service.CartService;
import com.ecommerce.Ecom_Backend.Util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/cart")
@RestController
@RequiredArgsConstructor
public class CartConroller {
    private final CartRepository cartRepository;
    private final CartService cartService;
    private final AuthUtil authUtil;

    @GetMapping
    public ResponseEntity<List<CartRequest>>getCarts(){
        List<CartRequest>cartRequests=cartService.getAllCart();
        return new ResponseEntity<>(cartRequests, HttpStatus.OK);
    }

    @PostMapping("/product/{productId}/quantity/{quantity}")
    public ResponseEntity<CartRequest>addProductTocart(@PathVariable Long productId,
                                                             @PathVariable Integer quantity) {
        CartRequest cartRequests = cartService.addProductToCart(productId, quantity);
        return new ResponseEntity<>(cartRequests, HttpStatus.CREATED);
    }

    @GetMapping("/cart/users/carts")
    public ResponseEntity<CartRequest>getCartById(){
        String emailId=authUtil.loggedInEmail();
        Cart cart=cartRepository.findCartByEmail(emailId);
        Long cartId=cart.getCartId();
        CartRequest cartRequests=cartService.getCart(emailId,cartId);
        return new ResponseEntity<>(cartRequests, HttpStatus.OK);
    }

    @PutMapping("/product/{productId}/operation/{opn}")
    public ResponseEntity<CartRequest>updateCartProduct(@PathVariable Long productId,
                                                       @PathVariable String opn) {
        CartRequest cartRequests = cartService.updateProductQuantityInCart(productId,
                opn.equalsIgnoreCase("delete")?-1:1);
        return new ResponseEntity<>(cartRequests, HttpStatus.OK);
    }

    @DeleteMapping("/cart/{cartId}/product/{productId}")
    public ResponseEntity<String>deleteCartProduct(@PathVariable Long cartId,
                                                       @PathVariable Long productId) {
        String delCart = cartService.deleteProductFromCart(cartId, productId);
        return new ResponseEntity<>(delCart, HttpStatus.OK);
    }


}
