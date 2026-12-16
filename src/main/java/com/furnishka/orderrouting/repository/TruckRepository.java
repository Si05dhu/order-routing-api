package com.furnishka.orderrouting.repository;
import org.springframework.data.jpa.repository.JpaRepository;
import com.furnishka.orderrouting.entity.Truck;
public interface TruckRepository extends JpaRepository<Truck, String> {

}
