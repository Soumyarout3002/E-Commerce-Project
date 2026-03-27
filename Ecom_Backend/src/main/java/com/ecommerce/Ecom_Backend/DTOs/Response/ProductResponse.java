package com.ecommerce.Ecom_Backend.DTOs.Response;

import com.ecommerce.Ecom_Backend.DTOs.Request.ProductRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProductResponse {
    private List<ProductRequest>content;
    private Integer pageNumber;
    private Integer pageSize;
    private Integer totalElement;
    private Long totalpages;
    private boolean lastpages;
}
