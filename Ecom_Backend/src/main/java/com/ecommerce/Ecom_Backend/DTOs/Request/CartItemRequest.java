package com.ecommerce.Ecom_Backend.DTOs.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CartItemRequest {

    private Long cartItemId;
    private CartRequest cartRequest;
    private ProductRequest productRequest;
    private  Integer quantity;
    private Double discount;
    private Double productprice;
}
