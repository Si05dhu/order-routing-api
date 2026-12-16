package com.furnishka.orderrouting.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.furnishka.orderrouting.entity.Order;
public interface OrderRepository extends JpaRepository<Order, String>  {

}
