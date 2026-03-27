package com.ecommerce.Ecom_Backend.Service;

import com.ecommerce.Ecom_Backend.DTOs.Request.OrderRequest;
import jakarta.transaction.Transactional;

public interface OrderService  {
    @Transactional
    OrderRequest placeOrder(String email,Long addressId,String paymentMethod, String pgName, String pgPaymentId, String pgStatus, String pgResponseMessage);
}
