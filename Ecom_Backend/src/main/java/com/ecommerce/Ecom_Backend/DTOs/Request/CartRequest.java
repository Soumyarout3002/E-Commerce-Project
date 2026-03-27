package com.ecommerce.Ecom_Backend.DTOs.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartRequest {

    private Long cartId;
    private List<ProductRequest> products=new ArrayList<>();
    private  Double totalPrice=0.0;
}
