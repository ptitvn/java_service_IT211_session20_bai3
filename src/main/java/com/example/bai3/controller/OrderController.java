package com.example.bai3.controller;

import com.example.bai3.dto.OrderSummaryDTO;
import com.example.bai3.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/my-summary")
    public ResponseEntity<OrderSummaryDTO> mySummary() {
        return ResponseEntity.ok(orderService.getMySummary());
    }
}
