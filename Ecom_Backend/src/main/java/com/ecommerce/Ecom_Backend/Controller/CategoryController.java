package com.ecommerce.Ecom_Backend.Controller;

import com.ecommerce.Ecom_Backend.Config.AppConstants;
import com.ecommerce.Ecom_Backend.DTOs.Request.CategoryRequest;
import com.ecommerce.Ecom_Backend.DTOs.Response.CategoryResponse;
import com.ecommerce.Ecom_Backend.Service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequestMapping("api/category")
@RestController
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;




    @GetMapping("/public/categories")
    public ResponseEntity<CategoryResponse> getAllCategories(
            @RequestParam(name = "pageNumber",defaultValue = AppConstants.PAGE_NUMBER,required = false)Integer pageNumber,
            @RequestParam(name = "pageSize",defaultValue = AppConstants.PAGE_SIZE,required = false)Integer pageSize){
        CategoryResponse categoryResponse= categoryService.getAllCategories(pageNumber,pageSize);
        return new ResponseEntity<>(categoryResponse,HttpStatus.OK);
    }


    @PostMapping("/public/categories")
    public ResponseEntity<CategoryRequest> createCategories(@Valid @RequestBody CategoryRequest category){
        CategoryRequest categoryRequest= categoryService.createCategory(category);
        return new  ResponseEntity<>(categoryRequest,HttpStatus.CREATED);
    }

    @PutMapping("/admin/categories/update/{categoryId}")
    public ResponseEntity<CategoryRequest>updateCategory(@Valid @PathVariable Long categoryId,@RequestBody CategoryRequest categoryRequest){
        CategoryRequest updateCategory=categoryService.updateCategory(categoryId,categoryRequest);
        return  ResponseEntity.status(HttpStatus.OK).body(updateCategory);
    }

    @DeleteMapping("/admin/categories/del/{categoryId}")
    public ResponseEntity<CategoryRequest> deleCategory(@PathVariable Long categoryId){
        CategoryRequest status=categoryService.deleteCategory(categoryId);
        return  ResponseEntity.status(HttpStatus.OK).body(status);
    }


}
