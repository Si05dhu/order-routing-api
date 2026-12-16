
package com.furnishka.orderrouting.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.furnishka.orderrouting.entity.Order;
import com.furnishka.orderrouting.repository.OrderRepository;
import com.furnishka.orderrouting.dto.OrderRequest;
import com.furnishka.orderrouting.dto.OrderResponse;
import com.furnishka.orderrouting.service.RoutingService;

@RestController
@RequestMapping("/orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private RoutingService routingService;

    @GetMapping
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    @PostMapping("/route")
    public OrderResponse routeOrder(@RequestBody OrderRequest request) {
        return routingService.routeOrder(request);
    }

    @PostMapping("/route-batch")
    public List<OrderResponse> routeBatch(
            @RequestBody List<OrderRequest> requests) {

        List<String> orderIds = requests.stream()
                .map(OrderRequest::getOrderId)
                .collect(Collectors.toList());

        return routingService.routeBatch(orderIds);
    }
}



