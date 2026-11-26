package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/my")
    public String myOrders(Principal principal, Model model) {
        model.addAttribute("orders", orderService.getOrdersByClient(principal.getName()));
        return "orders";
    }

    @GetMapping("/confirmed")
    public String confirmedOrders(Principal principal, Model model) {
        model.addAttribute("orders", orderService.getOrdersByEmployee(principal.getName()));
        return "orders";
    }

    @GetMapping("/pending")
    public String pendingOrders(Model model) {
        model.addAttribute("views", orderService.getUnconfirmedOrders());
        return "pending-orders";
    }

    @PostMapping("/{id}/confirm")
    public String confirm(@PathVariable Long id, Principal principal) {
        orderService.confirmOrder(id, principal.getName());
        return "redirect:/orders/confirmed";
    }
}

