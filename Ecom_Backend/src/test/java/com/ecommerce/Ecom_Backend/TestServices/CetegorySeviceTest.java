package com.ecommerce.Ecom_Backend.TestServices;

import com.ecommerce.Ecom_Backend.DTOs.Request.CategoryRequest;
import com.ecommerce.Ecom_Backend.DTOs.Response.CategoryResponse;
import com.ecommerce.Ecom_Backend.Models.Category;
import com.ecommerce.Ecom_Backend.Repository.CategoryRepository;
import com.ecommerce.Ecom_Backend.Service.Impl.CategoryServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.AssertionsKt.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class CetegorySeviceTest{
    @Mock
    private  CategoryRepository categoryRepository;
    @Mock
    private  ModelMapper modelMapper;
    @InjectMocks
    private CategoryServiceImpl categoryService;

    @Test
    void getAllCategoriesTest(){

        Category category=new Category();
        category.setCategoryId(1L);
        category.setCategoryName("Toys");

        CategoryRequest request=new CategoryRequest();
        request.setCategoryName("Toys");

        Page<Category>page=new PageImpl<>(List.of(category));
        when(categoryRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(modelMapper.map(category, CategoryRequest.class)).thenReturn(request);

        CategoryResponse response=categoryService.getAllCategories(0,5);
        assertNotNull(response);
        assertEquals(1,response.getContent().size());

    }
    @Test
    void AlreadyExistsTest() {
        CategoryRequest request = new CategoryRequest();
        request.setCategoryName("Electronics");

        Category category = new Category();

        when(categoryRepository.findByCategoryName("Electronics")).thenReturn(category);
        assertThrows(ResponseStatusException.class,
                () -> categoryService.createCategory(request));

    }
    @Test
    void updateCategoryTest() {
        Category category=new Category();
        category.setCategoryName("Toy");

        CategoryRequest request=new CategoryRequest();
        request.setCategoryName("update Toy");

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(category)).thenReturn(category);
        when(modelMapper.map(category,CategoryRequest.class)).thenReturn(request);

        CategoryRequest res= categoryService.updateCategory(1L,request);

        assertEquals("update Toy",res.getCategoryName());
        verify(categoryRepository).save(category);

    }
    @Test
    void updateCategoryNotFoundTest() {

        CategoryRequest request = new CategoryRequest();

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> categoryService.updateCategory(1L, request));

    }
    @Test
    void deleteCategoryTest() {
        Category category=new Category();
        category.setCategoryId(1L);

        CategoryRequest request=new CategoryRequest();


        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(modelMapper.map(category,CategoryRequest.class)).thenReturn(request);

        CategoryRequest res= categoryService.deleteCategory(1L);

      assertNotNull(res);
      verify(categoryRepository,times(1)).delete(category);
    }
    @Test
    void deleteCategoryNotFoundTest() {

        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class,
                () -> categoryService.deleteCategory(1L));
    }
}
