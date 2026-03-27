package com.ecommerce.Ecom_Backend.Service;

import com.ecommerce.Ecom_Backend.DTOs.Request.ProductRequest;
import com.ecommerce.Ecom_Backend.DTOs.Response.ProductResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface ProductService {
     ProductRequest addProduct(Long categoryId, ProductRequest productRequest);

     ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortByOrder);


     ProductRequest updateProduct(Long productId, ProductRequest productRequest);


     ProductResponse searchByCatrgory(Long categoryId,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

     ProductResponse SearchProductByKeyword(String keyword,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder);

     ProductRequest deleteProduct(Long productId);

     ProductRequest updateProductImage(Long productId, MultipartFile image) throws IOException;
}
