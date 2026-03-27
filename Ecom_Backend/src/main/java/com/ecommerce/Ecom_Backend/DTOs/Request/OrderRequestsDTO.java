package com.ecommerce.Ecom_Backend.DTOs.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderRequestsDTO {
    private Long addressId;
    private String paymentMethod;
    private String pgPaymentId;
    private String pgName;
    private String pgStatus;
    private String pgResponseMessage;
}
