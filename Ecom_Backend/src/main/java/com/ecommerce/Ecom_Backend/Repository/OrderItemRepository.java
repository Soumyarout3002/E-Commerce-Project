package com.ecommerce.Ecom_Backend.Repository;

import com.ecommerce.Ecom_Backend.Models.OrderItems;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItems,Long> {
}
