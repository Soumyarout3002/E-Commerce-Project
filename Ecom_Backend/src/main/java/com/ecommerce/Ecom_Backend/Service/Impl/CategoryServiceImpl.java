package com.ecommerce.Ecom_Backend.Service.Impl;

import com.ecommerce.Ecom_Backend.DTOs.Request.CategoryRequest;
import com.ecommerce.Ecom_Backend.DTOs.Response.CategoryResponse;
import com.ecommerce.Ecom_Backend.Models.Category;
import com.ecommerce.Ecom_Backend.Repository.CategoryRepository;
import com.ecommerce.Ecom_Backend.Service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    private final ModelMapper modelMapper;
    @Override
    public CategoryResponse getAllCategories(Integer pageNumber,Integer pageSize) {

        Pageable pageDetails= PageRequest.of(pageNumber,pageSize);
        Page<Category> categoryPage=categoryRepository.findAll(pageDetails);

          List<Category>categories=categoryPage.getContent();
          if(categories.isEmpty()){
              throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Categoty Not found");
          }
        List<CategoryRequest>categoryRequests=categories.stream()
                .map(category -> modelMapper.map(category, CategoryRequest.class))
                .collect(Collectors.toList());


        return CategoryResponse.builder()
                .content(categoryRequests)
                .pageNumber(categoryPage.getNumber())
                .pageSize(categoryPage.getSize())
                .totalElement(categoryPage.getTotalElements())
                .totalpages(categoryPage.getTotalPages())
                .lastpages(categoryPage.isLast())
                .build();
    }

    @Override
    public CategoryRequest createCategory(CategoryRequest categoryRequest) {

        Category categoryExsit=categoryRepository
                .findByCategoryName(categoryRequest.getCategoryName());

        if (categoryExsit != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category already exists");
        }

        Category category=modelMapper.map(categoryRequest,Category.class);

        Category savedCategory= categoryRepository.save(category);
        return modelMapper.map(savedCategory, CategoryRequest.class);
    }

    @Override
    public CategoryRequest deleteCategory(Long categoryId) {
        Category categories=categoryRepository.findById(categoryId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        categoryRepository.delete(categories);
        return modelMapper.map(categories, CategoryRequest.class);
    }

    @Override
    public CategoryRequest updateCategory( Long categoryId, CategoryRequest categoryRequest) {

       Category category = categoryRepository.findById(categoryId)
               .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));


       category.setCategoryName(categoryRequest.getCategoryName());
       Category updatedCategory=categoryRepository.save(category);

       return modelMapper.map( updatedCategory,CategoryRequest.class);

    }



}
