
package com.furnishka.orderrouting.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.furnishka.orderrouting.entity.Assignment;
import com.furnishka.orderrouting.entity.Driver;
import com.furnishka.orderrouting.entity.Order;
import com.furnishka.orderrouting.entity.Truck;
import com.furnishka.orderrouting.repository.AssignmentRepository;
import com.furnishka.orderrouting.repository.DriverRepository;
import com.furnishka.orderrouting.repository.OrderRepository;
import com.furnishka.orderrouting.repository.TruckRepository;

@Service
public class AssignmentService {

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private TruckRepository truckRepository;

    @Autowired
    private OrderRepository orderRepository;

    public List<Assignment> getAllAssignments() {
        return assignmentRepository.findAll();
    }

    public Assignment getAssignment(String orderId) {
        return assignmentRepository
            .findTopByOrderIdOrderByAssignmentIdDesc(orderId)
            .orElseThrow(() -> new RuntimeException("Assignment not found"));
    }
    private Assignment getActiveAssignment(String orderId) {
        return assignmentRepository.findByOrderIdAndStatus(orderId, "ASSIGNED")
            .orElseThrow(() -> new RuntimeException("Active assignment not found"));
    }
    @Transactional
    public String cancelAssignment(String orderId) {

        Assignment assignment = getActiveAssignment(orderId);

        Truck truck = truckRepository.findById(assignment.getTruckId())
                .orElseThrow(() -> new RuntimeException("Truck not found"));

        truck.setStatus("available");
        truckRepository.save(truck);

        assignment.setStatus("CANCELLED");
        assignment.setReason("Assignment cancelled.");
        assignmentRepository.save(assignment);

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setStatus("PENDING");
        orderRepository.save(order);

        return "Assignment cancelled successfully.";
    }

    @Transactional
    public String completeAssignment(String orderId) {

        Assignment assignment = getActiveAssignment(orderId);

        Truck truck = truckRepository.findById(assignment.getTruckId())
                .orElseThrow(() -> new RuntimeException("Truck not found"));

        Driver driver = driverRepository.findById(assignment.getDriverId())
                .orElseThrow(() -> new RuntimeException("Driver not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        driver.setHoursDrivenToday(
                driver.getHoursDrivenToday() + assignment.getTripHours());

        truck.setStatus("available");
        order.setStatus("DELIVERED");

        assignment.setStatus("COMPLETED");
        assignment.setReason("Delivery completed successfully.");

        driverRepository.save(driver);
        truckRepository.save(truck);
        orderRepository.save(order);
        assignmentRepository.save(assignment);

        return "Order completed successfully.";
    }
}
