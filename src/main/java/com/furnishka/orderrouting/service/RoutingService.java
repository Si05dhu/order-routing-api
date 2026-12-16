
package com.furnishka.orderrouting.service;

import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.furnishka.orderrouting.dto.OrderRequest;
import com.furnishka.orderrouting.entity.*;
import com.furnishka.orderrouting.dto.OrderResponse;
import com.furnishka.orderrouting.repository.*;

@Service
public class RoutingService {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private TruckRepository truckRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;
    
    @Transactional
    public OrderResponse routeOrder(OrderRequest request) {

        if (request.getOrderId() == null || request.getOrderId().isBlank()) {
            throw new RuntimeException("Order ID is required");
        }

        if (orderRepository.existsById(request.getOrderId())) {
            throw new RuntimeException("Order already exists");
        }

        Order order = new Order();

        order.setOrderId(request.getOrderId());
        order.setCustomer(request.getCustomer());
        order.setPickupLat(request.getPickupLat());
        order.setPickupLon(request.getPickupLon());
        order.setDropLat(request.getDropLat());
        order.setDropLon(request.getDropLon());
        order.setWeightKg(request.getWeightKg());
        order.setVolumeM3(request.getVolumeM3());
        order.setTempControlled(request.isTempControlled());
        order.setHazmat(request.isHazmat());
        order.setPriority(request.getPriority());
        order.setStatus("PENDING");

        orderRepository.save(order);

        return routeOrder(request.getOrderId());
    }
    @Transactional
    public OrderResponse routeOrder(String orderId) {
    	

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderResponse response = new OrderResponse();
        response.setOrderId(orderId);

        // Check whether this order is already assigned
        List<Assignment> assignments = assignmentRepository.findAll();

        for (Assignment a : assignments) {
            if (orderId.equals(a.getOrderId())
                    && "ASSIGNED".equalsIgnoreCase(a.getStatus())) {

                response.setDriverId(a.getDriverId());
                response.setTruckId(a.getTruckId());
                response.setStatus("ASSIGNED");
                response.setMessage("Order is already assigned.");
                return response;
            }
        }

        // Calculate depot-to-pickup and pickup-to-drop distance
        
        double pickupDistance = 0;
        double totalDistance = 0;
        
        double bestScore = Double.MAX_VALUE;
        Driver bestDriver = null;
        Truck bestTruck = null;
        double bestTripHours = 0;
        double bestDistanceKm = 0;

        List<Driver> drivers = driverRepository.findAll();
        List<Truck> trucks = truckRepository.findAll();

        for (Driver driver : drivers) {

            if (!driver.isOnDuty()) continue;

            for (Truck truck : trucks) {

                if (!"available".equalsIgnoreCase(truck.getStatus()))
                    continue;

                if (!driver.getDepot().equalsIgnoreCase(truck.getDepot()))
                    continue;

                // Do not reuse an already assigned driver or truck
                boolean busy = false;

                for (Assignment a : assignments) {
                    if ("ASSIGNED".equalsIgnoreCase(a.getStatus())
                            && (driver.getDriverId().equals(a.getDriverId())
                            || truck.getTruckId().equals(a.getTruckId()))) {
                        busy = true;
                        break;
                    }
                }

                if (busy) continue;

                // Capacity checks
                if (truck.getCapacityKg() < order.getWeightKg()
                        || truck.getCapacityM3() < order.getVolumeM3())
                    continue;

                // Temperature-controlled order
                if (order.isTempControlled() && !truck.isRefrigerated())
                    continue;

                // Hazardous material checks
                if (order.isHazmat()
                        && (!truck.isHazmatApproved()
                        || !driver.isHazmatCertified()))
                    continue;

                // Heavy truck requires HMV licence
                if (truck.getGvwKg() > 7500
                        && !"HMV".equalsIgnoreCase(driver.getLicenceClass()))
                    continue;

                // Depot distance check
                double[] coordinates = getDepotCoordinates(truck.getDepot());

                pickupDistance = haversine(
                        coordinates[0], coordinates[1],
                        order.getPickupLat(), order.getPickupLon());

                if (pickupDistance > 100) continue;

                double deliveryDistance = haversine(
                        order.getPickupLat(), order.getPickupLon(),
                        order.getDropLat(), order.getDropLon());

                totalDistance = pickupDistance + deliveryDistance;

                // Estimated trip time
                double tripHours = totalDistance / 40.0 + 0.5;

                if (driver.getHoursDrivenToday() + tripHours > 9)
                    continue;

                // Scoring: smaller suitable truck and higher driver rating
                double score = (truck.getCapacityKg() - order.getWeightKg())
                        + (truck.getCapacityM3() - order.getVolumeM3()) * 1000
                        - driver.getRating() * 100;

                if ("express".equalsIgnoreCase(order.getPriority())) {
                    score -= driver.getRating() * 100;
                }

                if (score < bestScore) {
                    bestScore = score;
                    bestDriver = driver;
                    bestTruck = truck;
                    bestTripHours = tripHours;
                    bestDistanceKm = totalDistance;
                }
            }
        }

        // No suitable driver and truck found
        if (bestDriver == null) {
            response.setStatus("UNROUTABLE");
            response.setMessage("No eligible driver and truck found.");
            return response;
        }

        // Save assignment
        Assignment assignment = new Assignment();

        assignment.setOrderId(orderId);
        assignment.setDriverId(bestDriver.getDriverId());
        assignment.setTruckId(bestTruck.getTruckId());
        assignment.setDistanceKm(bestDistanceKm);
        assignment.setTripHours(bestTripHours);
        assignment.setStatus("ASSIGNED");
        assignment.setReason("Driver and truck satisfy routing rules.");

        assignmentRepository.save(assignment);

        order.setStatus("ASSIGNED");
        orderRepository.save(order);

        bestTruck.setStatus("assigned");
        truckRepository.save(bestTruck);

        response.setDriverId(bestDriver.getDriverId());
        response.setTruckId(bestTruck.getTruckId());
        response.setStatus("ASSIGNED");
        response.setMessage("Order assigned successfully.");

        return response;
    }


    public List<OrderResponse> routeBatch(List<String> orderIds) {

        List<Order> orders = new ArrayList<>();

        for (String id : orderIds) {
            Order order = orderRepository.findById(id)
                    .orElseThrow(() ->
                        new RuntimeException("Order not found: " + id));

            orders.add(order);
        }

        orders.sort(Comparator.comparingInt(order ->
                "express".equalsIgnoreCase(order.getPriority()) ? 0 : 1));

        List<OrderResponse> responses = new ArrayList<>();

        for (Order order : orders) {
            responses.add(routeOrder(order.getOrderId()));
        }

        return responses;
    }


    private double haversine(double lat1, double lon1,
                             double lat2, double lon2) {

        final double R = 6371;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1))
                * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return R * c;
    }

    private double[] getDepotCoordinates(String depot) {

        switch (depot.toUpperCase()) {
            case "DEL":
                return new double[]{28.6139, 77.2090};

            case "BOM":
                return new double[]{19.0760, 72.8777};

            case "BLR":
                return new double[]{12.9716, 77.5946};

            case "HYD":
                return new double[]{17.3850, 78.4867};

            default:
                throw new RuntimeException("Invalid depot: " + depot);
        }
    }
}

