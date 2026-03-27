package com.ecommerce.Ecom_Backend.Repository;

import com.ecommerce.Ecom_Backend.Models.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface CategoryRepository extends JpaRepository<Category,Long> {
    Category findByCategoryName(String category);


}
