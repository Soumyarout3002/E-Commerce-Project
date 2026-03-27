package com.ecommerce.Ecom_Backend.Repository;

import com.ecommerce.Ecom_Backend.Models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {
}
