package com.ecommerce.Ecom_Backend.Service.Impl;

import com.ecommerce.Ecom_Backend.DTOs.Request.OrderRequest;
import com.ecommerce.Ecom_Backend.Models.*;
import com.ecommerce.Ecom_Backend.Repository.*;
import com.ecommerce.Ecom_Backend.Service.CartService;
import com.ecommerce.Ecom_Backend.Service.OrderService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class Orderserviceimpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final AddressRepository addressRepository;
    private final CartRepository cartRepository;
    private final CartService cartService;
    private final ModelMapper modelMapper;
    @Override
    public OrderRequest placeOrder(String emailId,Long addressId, String paymentMethod, String pgName, String pgPaymentId, String pgStatus, String pgResponseMessage) {
        Cart cart=cartRepository.findCartByEmail(emailId);
        if (cart==null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not Found");
        }

        Address address=addressRepository.findById(addressId).orElseThrow(
                ()->new RuntimeException("not found"));

        Order order=new Order();
        order.setEmail(emailId);
        order.setOrderDate(LocalDate.now());
        order.setTotalAmount(cart.getTotalPrice());
        order.setOrderStatus("Order Accepted !");
        order.setAddress(address);

        Payment payment=new Payment(pgPaymentId,pgPaymentId,pgStatus,pgResponseMessage,pgName);
        payment.setOrder(order);
        payment=paymentRepository.save(payment);
        order.setPayment(payment);

        Order savedOrder=orderRepository.save(order);

        List<CartItem>cartItems=cart.getCartItem();
        if (cartItems.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not Found");
        }

        List<OrderItems>orderItems=new ArrayList<>();
        for (CartItem cartItem : cartItems){
            OrderItems orderItem=new OrderItems();
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setDiscount(cartItem.getDiscount());
            orderItem.setOrderedProductPrice(cartItem.getProductprice());
            orderItem.setOrder(savedOrder);
            orderItems.add(orderItem);
        }

        orderItems =orderItemRepository.saveAll(orderItems);

        cart.getCartItem().forEach(items->{
            int quantity=items.getQuantity();
            Product product=items.getProduct();

            product.setQuantity(product.getQuantity()-quantity);

            productRepository.save(product);

            cartService.deleteProductFromCart(cart.getCartId(),product.getProductId());
        });
        OrderRequest orderRequest=modelMapper.map(savedOrder,OrderRequest.class);
        orderItems.forEach(item ->orderRequest.getOderItems().add(modelMapper.map(item, OrderItems.class)));

        orderRequest.setAddressId(addressId);


        return orderRequest;
    }
}
