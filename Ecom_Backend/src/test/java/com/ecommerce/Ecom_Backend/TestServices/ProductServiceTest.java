package com.ecommerce.Ecom_Backend.TestServices;

import com.ecommerce.Ecom_Backend.DTOs.Request.ProductRequest;
import com.ecommerce.Ecom_Backend.Models.Category;
import com.ecommerce.Ecom_Backend.Models.Product;
import com.ecommerce.Ecom_Backend.Repository.CategoryRepository;
import com.ecommerce.Ecom_Backend.Repository.ProductRepository;
import com.ecommerce.Ecom_Backend.Service.FileService;
import com.ecommerce.Ecom_Backend.Service.Impl.ProductServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProductServiceTest {
    @InjectMocks
    private ProductServiceImpl productService;
    @Mock
    private  ProductRepository productRepository;
    @Mock
    private  CategoryRepository categoryRepository;
    @Mock
    private  FileService fileService;
    @Mock
    private  ModelMapper modelMapper;

    @Test
    void addProductTest() {
        ProductRequest request=new ProductRequest();
        request.setProductName("Phone");
        request.setPrice(1000.00);
        request.setDiscount(10);

        Category category=new Category();
        category.setCategoryId(1L);

        Product product = Product.builder()
                .productName("Laptop")
                .price(1000.00)
                .discount(10.00)
                .category(category)
                .build();

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.existsByProductNameAndCategory("Phone",category)).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(modelMapper.map(product,ProductRequest.class)).thenReturn(request);

        ProductRequest res=productService.addProduct(1L,request);

        assertNotNull(res);
        assertEquals("Phone",res.getProductName());
        verify(productRepository,times(1)).save(any(Product.class));

    }

    @Test
    void addProductCategoryNotFoundTest() {
        ProductRequest request = new ProductRequest();
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.addProduct(1L, request));

        assertEquals("404 NOT_FOUND \"Category Not Found\"", exception.getMessage());
    }

    @Test
    void addProductProductAlreadyExistsTest() {
        ProductRequest request = new ProductRequest();
        request.setProductName("Phone");
        Category category = new Category();
        category.setCategoryId(1L);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.existsByProductNameAndCategory("Phone", category)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.addProduct(1L, request));

        assertEquals("400 BAD_REQUEST \"This product already exist\"", exception.getMessage());
    }

    @Test
    void deleteProductTest() {
        Product product = Product.builder()
                .productId(1L)
                .productName("Laptop")
                .image("default.png")
                .build();

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(modelMapper.map(product, ProductRequest.class)).thenReturn(new ProductRequest());

        ProductRequest res = productService.deleteProduct(1L);

        assertNotNull(res);
        verify(productRepository, times(1)).delete(product);
    }

    @Test
    void deleteProductNotFound() {
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.deleteProduct(1L));
        assertEquals("404 NOT_FOUND", exception.getMessage());
    }

    @Test
    void UpdateProductTest(){
        ProductRequest request = new ProductRequest();
        request.setProductName("Phone Updated");
        request.setPrice(1200.00);
        request.setDiscount(5);
        request.setSpecialPrice(1140.00);

        Product existProduct = Product.builder()
                .productName("Phone")
                .price(1000.00)
                .discount(10.00)
                .specialPrice(900.00)
                .build();

        Product updatedProduct = Product.builder()
                .productName("Phone Updated")
                .price(1200.00)
                .discount(5.00)
                .specialPrice(1140.00)
                .build();
        when(productRepository.findById(1L)).thenReturn(Optional.of(existProduct));
        when(productRepository.save(existProduct)).thenReturn(updatedProduct);
        when(modelMapper.map(updatedProduct, ProductRequest.class)).thenReturn(request);
        when(modelMapper.map(request,Product.class)).thenReturn(updatedProduct);

        ProductRequest res=productService.updateProduct(1L ,request);

        assertEquals("Phone Updated",res.getProductName());
        assertEquals(1200,res.getPrice());

        verify(productRepository).findById(1L);
        verify(productRepository).save(existProduct);
    }

    @Test
    void updateNotFound(){
        ProductRequest request = new ProductRequest();
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> productService.updateProduct(1L, request));
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateProductImageTest() throws IOException {
        Product product = Product.builder()
                .productId(1L)
                .image("old.png")
                .build();
        MultipartFile file = mock(MultipartFile.class);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        doReturn("new.png").when(fileService).uploadImage(isNull() ,any(MultipartFile.class));
        when(productRepository.save(product)).thenReturn(product);
        when(modelMapper.map(product, ProductRequest.class)).thenReturn(new ProductRequest());

        ProductRequest res = productService.updateProductImage(1L, file);
        assertEquals("new.png",product.getImage());

        verify(productRepository).findById(1L);
        verify(fileService).uploadImage(isNull(), eq(file));
        verify(productRepository).save(product);
    }
}
