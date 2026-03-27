package com.ecommerce.Ecom_Backend.DTOs.Request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {

    private Long productId;
    private String productName;
    private String description;
    private String image;
    private Integer quantity;
    private Integer discount;
    private Double price;
    private Double specialPrice;
}
