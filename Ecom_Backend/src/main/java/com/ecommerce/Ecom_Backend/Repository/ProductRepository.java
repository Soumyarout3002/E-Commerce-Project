package com.ecommerce.Ecom_Backend.Repository;

import com.ecommerce.Ecom_Backend.Models.Category;
import com.ecommerce.Ecom_Backend.Models.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product,Long> {


    Page<Product> findByCategoryOrderByPriceAsc(Category category, Pageable pageable);


    Page<Product> findByProductNameContainingIgnoreCase(String keyword,Pageable pageable);

    boolean existsByProductNameAndCategory(String productName, Category category);
}
