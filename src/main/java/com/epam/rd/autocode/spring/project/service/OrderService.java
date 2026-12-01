package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.view.OrderView;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.*;

public interface OrderService {

    List<OrderDTO> getOrdersByClient(String clientEmail);

    List<OrderDTO> getOrdersByEmployee(String employeeEmail);

    @PreAuthorize("hasRole('EMPLOYEE')")
    List<OrderView> getUnconfirmedOrders();

    @PreAuthorize("hasRole('CUSTOMER')")
    OrderDTO addOrder(OrderDTO order);

    @PreAuthorize("hasRole('EMPLOYEE')")
    OrderDTO confirmOrder(Long orderId, String employeeEmail);
}
