
package com.furnishka.orderrouting.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.furnishka.orderrouting.entity.Truck;
import com.furnishka.orderrouting.repository.TruckRepository;

@RestController
@RequestMapping("/trucks")
public class TruckController {

    @Autowired
    private TruckRepository truckRepository;

    @GetMapping
    public List<Truck> getAllTrucks(
            @RequestParam(defaultValue = "false") boolean available) {

        List<Truck> trucks = truckRepository.findAll();

        if (!available) {
            return trucks;
        }

        return trucks.stream()
                .filter(truck ->
                        "available".equalsIgnoreCase(truck.getStatus()))
                .collect(Collectors.toList());
    }
}

