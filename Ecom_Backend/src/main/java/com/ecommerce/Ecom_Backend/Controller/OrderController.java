package com.ecommerce.Ecom_Backend.Controller;

import com.ecommerce.Ecom_Backend.DTOs.Request.OrderRequest;
import com.ecommerce.Ecom_Backend.DTOs.Request.OrderRequestsDTO;
import com.ecommerce.Ecom_Backend.Service.OrderService;
import com.ecommerce.Ecom_Backend.Util.AuthUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/order")
public class OrderController {

    private final OrderService orderService;

    private final AuthUtil authUtil;

    @PostMapping("users/payments/{paymentMethod}")
    public ResponseEntity<OrderRequest> orderProducts(@PathVariable String paymentMethod, @RequestBody OrderRequestsDTO orderRequestDTO) {
        String emailId = authUtil.loggedInEmail();
        OrderRequest order = orderService.placeOrder(
                emailId,
                orderRequestDTO.getAddressId(),
                paymentMethod,
                orderRequestDTO.getPgName(),
                orderRequestDTO.getPgPaymentId(),
                orderRequestDTO.getPgStatus(),
                orderRequestDTO.getPgResponseMessage()
        );
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

}
