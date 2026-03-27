package com.ecommerce.Ecom_Backend.DTOs.Response;

import com.ecommerce.Ecom_Backend.DTOs.Request.CategoryRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CategoryResponse  {

    private List<CategoryRequest>content;
    private Integer pageNumber;
    private Integer pageSize;
    private Long totalElement;
    private Integer totalpages;
    private boolean lastpages;


}
