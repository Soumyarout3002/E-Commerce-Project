package com.ecommerce.Ecom_Backend.DTOs.Request;

import com.ecommerce.Ecom_Backend.Models.OrderItems;
import com.ecommerce.Ecom_Backend.Models.Payment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequest {

    private Long orderId;
    private String eamil;
    private List<OrderItems> oderItems;
    private LocalDate orderDate;
    private Payment payment;
    private Double totalAmount;
    private String orderStatus;
    private Long addressId;
}

