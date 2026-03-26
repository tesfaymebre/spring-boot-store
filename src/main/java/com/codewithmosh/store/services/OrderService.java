package com.codewithmosh.store.services;

import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.codewithmosh.store.dtos.OrderDto;
import com.codewithmosh.store.exceptions.OrderNotFoundException;
import com.codewithmosh.store.mappers.OrderMapper;
import com.codewithmosh.store.repositories.OrderRepository;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final AuthService authService;

    public List<OrderDto> getAllOrders() {
        var user = authService.getCurrentUser();
        var orders = orderRepository.getOrdersByCustomer(user);
        return orders.stream().map(orderMapper::toDto).toList();
    }

    public OrderDto getOrderWithItems(Long orderId) {
        var order = orderRepository
                      .getOrderWithItems(orderId)
                      .orElseThrow(OrderNotFoundException::new);

        if (!order.isOwnedBy(authService.getCurrentUser())) {
            throw new AccessDeniedException("You don't have permission to access this order");
        }
        return orderMapper.toDto(order);
    }

}
