package com.example.bai3.service;

import com.example.bai3.dto.OrderSummaryDTO;
import com.example.bai3.entity.PurchaseOrder;
import com.example.bai3.repository.PurchaseOrderRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final PurchaseOrderRepository orderRepo;

    public OrderService(PurchaseOrderRepository orderRepo) {
        this.orderRepo = orderRepo;
    }

    public OrderSummaryDTO getMySummary() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();

        List<PurchaseOrder> orders = orderRepo.findByUserUsername(username);

        List<PurchaseOrder> completedOrders = orders.stream()
                .filter(o -> "COMPLETED".equals(o.getStatus()))
                .collect(Collectors.toList());

        double totalSpent = completedOrders.stream()
                .flatMap(o -> o.getItems().stream())
                .mapToDouble(i -> i.getQuantity() * i.getUnitPrice())
                .sum();

        List<String> purchasedItems = completedOrders.stream()
                .flatMap(o -> o.getItems().stream())
                .map(i -> i.getProduct().getName())
                .distinct()
                .collect(Collectors.toList());

        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
