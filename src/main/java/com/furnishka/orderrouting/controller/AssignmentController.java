
package com.furnishka.orderrouting.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.furnishka.orderrouting.entity.Assignment;
import com.furnishka.orderrouting.service.AssignmentService;

@RestController
@RequestMapping("/assignments")
public class AssignmentController {

    @Autowired
    private AssignmentService assignmentService;

    @GetMapping
    public List<Assignment> getAllAssignments() {
        return assignmentService.getAllAssignments();
    }

    @GetMapping("/{orderId}")
    public Assignment getAssignment(@PathVariable String orderId) {
        return assignmentService.getAssignment(orderId);
    }

    @DeleteMapping("/{orderId}")
    public String cancelAssignment(@PathVariable String orderId) {
        return assignmentService.cancelAssignment(orderId);
    }

    @PostMapping("/{orderId}/complete")
    public String completeAssignment(@PathVariable String orderId) {
        return assignmentService.completeAssignment(orderId);
    }
}

