package com.ecommerce.Ecom_Backend.Service.Impl;

import com.ecommerce.Ecom_Backend.DTOs.Request.ProductRequest;
import com.ecommerce.Ecom_Backend.DTOs.Response.ProductResponse;
import com.ecommerce.Ecom_Backend.Models.Category;
import com.ecommerce.Ecom_Backend.Models.Product;
import com.ecommerce.Ecom_Backend.Repository.CategoryRepository;
import com.ecommerce.Ecom_Backend.Repository.ProductRepository;
import com.ecommerce.Ecom_Backend.Repository.UserRepository;
import com.ecommerce.Ecom_Backend.Service.FileService;
import com.ecommerce.Ecom_Backend.Service.ProductService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final FileService fileService;
    private final ModelMapper modelMapper;
    private final UserRepository userRepository;

    @Value("${project.image}")
    private String path;

    @Override
    public ProductRequest addProduct(Long categoryId, ProductRequest productRequest) {
        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Category Not Found"));

        if (productRepository.existsByProductNameAndCategory(productRequest.getProductName(),category)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"This product already exist");
        }

        double discounPrice=productRequest.getPrice()-((productRequest.getDiscount()*0.01)*productRequest.getPrice());
        Product product= Product.builder()
                .productName(productRequest.getProductName())
                .description(productRequest.getDescription())
                .price(productRequest.getPrice())
                .quantity(productRequest.getQuantity())
                .discount(productRequest.getPrice())
                .specialPrice(discounPrice)
                .image("default.png")
                .category(category)
                .build();

        Product savedProd=productRepository.save(product);
        return modelMapper.map(savedProd, ProductRequest.class);

    }


    @Override
    public ProductResponse getAllProducts(Integer pageNumber, Integer pageSize, String sortBy, String sortByOrder) {

        Sort sortByAndOrder=sortByOrder.equalsIgnoreCase("asc")
        ?Sort.by(sortBy).ascending():Sort.by(sortBy).descending();

        Pageable pagedetail= PageRequest.of(pageNumber,pageSize,sortByAndOrder);
        Page<Product> pageProduct=productRepository.findAll(pagedetail);
        List<Product>products=pageProduct.getContent();

        List<ProductRequest>productRequests=products.stream()
                .map(product -> modelMapper.map(product, ProductRequest.class))
                .toList();


        return ProductResponse.builder()
                .content(productRequests)
                .pageNumber(pageProduct.getNumber())
                .totalElement(pageProduct.getTotalPages())
                .lastpages(pageProduct.isLast())
                .build();
    }

    @Override
    public ProductRequest updateProduct(Long productId, ProductRequest productRequest) {

        Product productFromDB=productRepository.findById(productId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));

        Product product=modelMapper.map(productRequest,Product.class);

        productFromDB.setProductName(product.getProductName());
        productFromDB.setDescription(product.getDescription());
        productFromDB.setPrice(product.getPrice());
        productFromDB.setQuantity(product.getQuantity());
        productFromDB.setDiscount(product.getDiscount());
        productFromDB.setSpecialPrice(product.getSpecialPrice());


        Product updateProduct=productRepository.save(productFromDB);
        return modelMapper.map(updateProduct, ProductRequest.class);
    }

    @Override
    public ProductResponse searchByCatrgory(Long categoryId,Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Category category=categoryRepository.findById(categoryId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not Found"+categoryId));
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();
        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Product> pageProducts = productRepository.findByCategoryOrderByPriceAsc(category, pageDetails);
        List<Product> product = pageProducts.getContent();

        if(product.isEmpty()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Category not Found");
        }

        List<ProductRequest>productRequests=product.stream()
                .map(products -> modelMapper.map(products, ProductRequest.class))
                .toList();
        ProductResponse productResponse=new ProductResponse();
        productResponse.setContent(productRequests);

        return productResponse;
    }

    @Override
    public ProductResponse SearchProductByKeyword(String keyword, Integer pageNumber, Integer pageSize, String sortBy, String sortOrder) {
        Sort sortByAndOrder = sortOrder.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndOrder);
        Page<Product>pageProduct= productRepository.findByProductNameContainingIgnoreCase(keyword,pageDetails);

        List<ProductRequest>productRequests=pageProduct.stream()
                .map(products -> modelMapper.map(products, ProductRequest.class))
                .toList();


        return ProductResponse.builder()
                .content(productRequests)
                .pageNumber(pageProduct.getNumber())
                .totalElement(pageProduct.getTotalPages())
                .lastpages(pageProduct.isLast())
                .build();

    }

    @Override
    public ProductRequest deleteProduct(Long productId) {
        Product product=productRepository.findById(productId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));

        File file=new File(path + product.getImage());
        if (file.exists()){
            file.delete();
        }

        productRepository.delete(product);
        return modelMapper.map(product, ProductRequest.class);
    }

    @Override
    public ProductRequest updateProductImage(Long productId, MultipartFile image) throws IOException {
        Product productFromDb=productRepository.findById(productId)
                .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));

        File oldFile=new File(path + productFromDb.getImage());
        if (oldFile.exists()){
            oldFile.delete();
        }

        String filename=fileService.uploadImage(path,image);

        productFromDb.setImage(filename);
        Product updatedProduct=productRepository.save(productFromDb);
        return modelMapper.map(updatedProduct, ProductRequest.class);

    }


}

