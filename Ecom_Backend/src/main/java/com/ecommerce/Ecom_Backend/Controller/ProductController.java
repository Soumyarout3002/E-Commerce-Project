package com.ecommerce.Ecom_Backend.Controller;

import com.ecommerce.Ecom_Backend.Config.AppConstants;
import com.ecommerce.Ecom_Backend.DTOs.Request.ProductRequest;
import com.ecommerce.Ecom_Backend.DTOs.Response.ProductResponse;
import com.ecommerce.Ecom_Backend.Service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/product")
public class ProductController {

    private final ProductService productService;

    @GetMapping("/public/products")
    public ResponseEntity<ProductResponse> getAllProduct(
            @RequestParam(name = "pageNumber",defaultValue = AppConstants.PAGE_NUMBER,required = false)Integer pageNumber,
            @RequestParam(name = "pageSize",defaultValue = AppConstants.PAGE_SIZE,required = false)Integer pageSize,
            @RequestParam(name = "sortBy",defaultValue = AppConstants.SORT_PRODUCT_BY,required = false)String sortBy,
            @RequestParam(name = "sortByOrder",defaultValue = AppConstants.SORT_DIR,required = false)String sortByOrder
               ){
        ProductResponse productResponse=productService.getAllProducts(pageNumber,pageSize,sortBy,sortByOrder);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }


    @PostMapping("/public/categories/{categoryId}/product")
    public ResponseEntity<ProductRequest> createProducts(@PathVariable Long categoryId, @RequestBody ProductRequest productRequest){
        ProductRequest SavedproductRequest= productService.addProduct(categoryId,productRequest);
        return new  ResponseEntity<>(SavedproductRequest,HttpStatus.CREATED);
    }

    @GetMapping("/public/categories/{categoryId}/products")
    public ResponseEntity<ProductResponse>getSearchBycategory(@PathVariable Long categoryId,
                                                              @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
                                                              @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
                                                              @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCT_BY, required = false) String sortBy,
                                                              @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder){
        ProductResponse productResponse=productService.searchByCatrgory(categoryId,pageNumber,pageSize,sortBy,sortOrder);
        return  ResponseEntity.status(HttpStatus.OK).body(productResponse);
    }


    @GetMapping("/public/keyword/{keyword}")
    public ResponseEntity<ProductResponse> getAllProductByKeyword(@PathVariable String keyword,@RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
                                                                  @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
                                                                  @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_PRODUCT_BY, required = false) String sortBy,
                                                                  @RequestParam(name = "sortOrder", defaultValue = AppConstants.SORT_DIR, required = false) String sortOrder){
        ProductResponse productResponse=productService.SearchProductByKeyword(keyword,pageNumber,pageSize,sortBy,sortOrder);
        return new ResponseEntity<>(productResponse, HttpStatus.OK);
    }

    @PutMapping("/admin/products/update/{productId}")
    public ResponseEntity<ProductRequest>updateProduct(@PathVariable Long productId,
                                                       @RequestBody ProductRequest productRequest){
        ProductRequest productUpdated=productService.updateProduct(productId,productRequest);
        return  ResponseEntity.status(HttpStatus.OK).body(productUpdated);
    }


    @DeleteMapping("/admin/products/del/{productId}")
    public ResponseEntity<ProductRequest> deleteProguct(@PathVariable Long productId){
        ProductRequest deletedProduct=productService.deleteProduct(productId);
        return  ResponseEntity.status(HttpStatus.OK).body(deletedProduct);
    }

    @PutMapping("/admin/products/{productId}/image/")
    public ResponseEntity<ProductRequest>updateProductImage(@PathVariable Long productId,
                                                            @RequestParam("image")MultipartFile image) throws IOException {
        ProductRequest productImageUpdated=productService.updateProductImage(productId,image);
        return  ResponseEntity.status(HttpStatus.OK).body(productImageUpdated);
    }

}
