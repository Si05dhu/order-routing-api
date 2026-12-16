
package com.furnishka.orderrouting.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.furnishka.orderrouting.entity.Driver;
import com.furnishka.orderrouting.repository.DriverRepository;
import com.furnishka.orderrouting.repository.AssignmentRepository;

@RestController
@RequestMapping("/drivers")
public class DriverController {

    @Autowired
    private DriverRepository driverRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @GetMapping
    public List<Driver> getAllDrivers(
            @RequestParam(defaultValue = "false") boolean available) {

        List<Driver> drivers = driverRepository.findAll();

        if (!available) {
            return drivers;
        }

        return drivers.stream()
                .filter(Driver::isOnDuty)
                .filter(driver -> assignmentRepository.findAll().stream()
                        .noneMatch(a ->
                                "ASSIGNED".equalsIgnoreCase(a.getStatus())
                                && driver.getDriverId().equals(a.getDriverId())))
                .collect(Collectors.toList());
    }
}
