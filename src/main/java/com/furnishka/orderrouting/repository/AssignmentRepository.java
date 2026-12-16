package com.furnishka.orderrouting.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.furnishka.orderrouting.entity.Assignment;

import java.util.Optional;

public interface AssignmentRepository
        extends JpaRepository<Assignment, Long> {
	Optional<Assignment> findTopByOrderIdOrderByAssignmentIdDesc(String orderId);
    Optional<Assignment> findByOrderIdAndStatus(
            String orderId, String status);
}

