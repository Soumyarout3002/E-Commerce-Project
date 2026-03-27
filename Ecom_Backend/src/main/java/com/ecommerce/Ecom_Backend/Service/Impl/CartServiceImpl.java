package com.ecommerce.Ecom_Backend.Service.Impl;

import com.ecommerce.Ecom_Backend.DTOs.Request.CartRequest;
import com.ecommerce.Ecom_Backend.DTOs.Request.ProductRequest;
import com.ecommerce.Ecom_Backend.Models.Cart;
import com.ecommerce.Ecom_Backend.Models.CartItem;
import com.ecommerce.Ecom_Backend.Models.Product;
import com.ecommerce.Ecom_Backend.Repository.CartItemRepository;
import com.ecommerce.Ecom_Backend.Repository.CartRepository;
import com.ecommerce.Ecom_Backend.Repository.ProductRepository;
import com.ecommerce.Ecom_Backend.Service.CartService;
import com.ecommerce.Ecom_Backend.Util.AuthUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RequiredArgsConstructor
@Service
public class CartServiceImpl implements CartService {
    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    private final AuthUtil authUtil;
    private final CartItemRepository cartItemRepository;
    @Override
    public CartRequest addProductToCart(Long productId, Integer quantity) {
        Cart cart=cearteCart();
        Product product=productRepository.findById(productId).orElseThrow(
                ()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"product not Found"));



        if (product.getQuantity() == 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Product out of stock");
        }

        if (product.getQuantity() < quantity) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Insufficient quantity available");
        }

        CartItem cartItem=cartItemRepository.findCartItemByProductIdAndCartId(productId,cart.getCartId());


        if (cartItem!=null) {
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }else {
            cartItem = new CartItem();
            cartItem.setProduct(product);
            cartItem.setCart(cart);
            cartItem.setQuantity(quantity);
            cartItem.setDiscount(product.getDiscount());
            cartItem.setProductprice(product.getSpecialPrice());
        }

        cartItemRepository.save(cartItem);

        product.setQuantity(product.getQuantity()-quantity);
        productRepository.save(product);

        cart.setTotalPrice(cart.getTotalPrice()+(product.getSpecialPrice()*quantity));
        cartRepository.save(cart);

        CartRequest cartRequest=modelMapper.map(cart,CartRequest.class);


        List<ProductRequest>products=cart.getCartItem().stream().map(Item ->{
            ProductRequest pd=modelMapper.map(Item.getProduct(),ProductRequest.class);
            pd.setQuantity(Item.getQuantity());
        return pd;}).toList();
        cartRequest.setProducts(products);
        return cartRequest;
    }

    @Override
    public List<CartRequest> getAllCart() {
        List<Cart> cart=cartRepository.findAll();

        if (cart.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Cart is not found");
        }
        List<CartRequest> cartRequests=cart.stream().map(cart1->{
            CartRequest cartRequest=modelMapper.map(cart1,CartRequest.class);

            List<ProductRequest>product=cart1.getCartItem().stream().map(cartItem->{
                ProductRequest productRequest=modelMapper.map(cartItem.getProduct(),ProductRequest.class);
                productRequest.setQuantity(cartItem.getQuantity());
                return productRequest;
            }).collect(Collectors.toList());
        cartRequest.setProducts(product);
        return cartRequest;
        }).collect(Collectors.toList());
        return cartRequests;
    }

    @Override
    public CartRequest getCart(String email, Long cartId) {
        Cart cart=cartRepository.findCartByEmailAndCartId(email,cartId);

        if (cart==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"cart not found");

        }
            CartRequest cartRequest=modelMapper.map(cart,CartRequest.class);
        cart.getCartItem().forEach(ct->ct.getProduct().setQuantity(ct.getQuantity()));

            List<ProductRequest>product=cart.getCartItem().stream().map(cti->
                modelMapper.map(cti.getProduct(),ProductRequest.class)).toList();
            cartRequest.setProducts(product);

            return cartRequest;

    }

    @Override
    public CartRequest updateProductQuantityInCart(Long productId, Integer quantity) {
        String emailId=authUtil.loggedInEmail();
        Cart useCart=cartRepository.findCartByEmail(emailId);
        Long cartId=useCart.getCartId();

        Cart cart=cartRepository.findById(cartId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cart not Found"));

        Product product=productRepository.findById(productId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not Found"));

        if (product.getQuantity() == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not Found");

        }

        if (product.getQuantity() < quantity) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"please make oder of product less than or equal to quantity");


        }

        CartItem cartItem=cartItemRepository.findCartItemByProductIdAndCartId(cartId,productId);
        if (cartItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"CartItem not Found");

        }
        int NewQuantity=cartItem.getQuantity()+quantity;

        if (NewQuantity<0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not Found");
        }

        if (NewQuantity==0){
            deleteProductFromCart(cartId,productId);
        }else {
            cartItem.setProductprice(product.getSpecialPrice());
            cartItem.setQuantity(product.getQuantity());
            cartItem.setDiscount(product.getDiscount());
            cart.setTotalPrice(cart.getTotalPrice()+(cartItem.getProductprice()*quantity));
            cartRepository.save(cart);

        }
        CartItem updateCartItem=cartItemRepository.save(cartItem);
        if (updateCartItem.getQuantity()==0){
            cartItemRepository.deleteById(updateCartItem.getCartItemId());
        }
        CartRequest cartRequest=modelMapper.map(cart,CartRequest.class);
        List<CartItem>cartItems=cart.getCartItem();

        Stream<ProductRequest>productStream=cartItems.stream().map(Item ->{
            ProductRequest pd=modelMapper.map(Item.getProduct(),ProductRequest.class);
            return pd;});
        cartRequest.setProducts(productStream.toList());
        return cartRequest;
    }


    public Cart cearteCart(){
        Cart Usercart=cartRepository.findCartByEmail(authUtil.loggedInEmail());
        if (Usercart!=null){
            return Usercart;
        }
        Cart cart=new Cart();
        cart.setTotalPrice(0.00);
        cart.setUser(authUtil.loggedInUser());
        Cart newCart=cartRepository.save(cart);

        return newCart;
    }
    @Transactional
    @Override
    public void updateProductInCart(Long cartId, Long productId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() ->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cart not Found"));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"product not Found"));


        CartItem cartItem = cartItemRepository.findCartItemByProductIdAndCartId(cartId, productId);
        if (cartItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not Found");

        }
        double cartPrice = cart.getTotalPrice() - (cartItem.getProductprice() * cartItem.getQuantity());

        cartItem.setProductprice(product.getSpecialPrice());

        cart.setTotalPrice(cartPrice+ (cartItem.getProductprice() * cartItem.getQuantity()));
        CartItem savedCart=cartItemRepository.save(cartItem);

    }


    @Transactional
    @Override
    public String deleteProductFromCart(Long cartId, Long productId) {
        Cart cart=cartRepository.findById(cartId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Cart not Found"));

        Product product=productRepository.findById(productId)
                .orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND,"CartItem not Found"));


        CartItem cartItem=cartItemRepository.findCartItemByProductIdAndCartId(cartId,productId);
        if (cartItem == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"CartItem not Found");

        }
        cart.setTotalPrice(cart.getTotalPrice() - (cartItem.getProductprice() * cartItem.getQuantity()));

        cartItemRepository.deleteCartItemByProductIdAndCartId(cartId,productId);

        return "Product"+cartItem.getProduct().getProductName()+ "product remove suceessfully.";
    }

    }



