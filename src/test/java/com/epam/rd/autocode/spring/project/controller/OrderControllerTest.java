package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.InsufficientFundsException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.exception.OrderException;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.impl.CustomUserDetailsService;
import com.epam.rd.autocode.spring.project.view.OrderView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class OrderControllerTest {

    @Autowired MockMvc mvc;
    @MockBean
    OrderService orderService;
    @MockBean CustomUserDetailsService userDetailsService;
    @MockBean JwtService jwtService;

    private OrderDTO order() {
        return new OrderDTO("c@c.com", null, LocalDateTime.now(), new BigDecimal("10.00"),
                List.of(new BookItemDTO("A", 1)));
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void myOrders_usesLoggedInEmail() throws Exception {
        when(orderService.getOrdersByClient("c@c.com")).thenReturn(List.of(order()));

        mvc.perform(get("/orders/my"))
                .andExpect(view().name("orders"))
                .andExpect(model().attributeExists("orders"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void myOrders_asEmployee_forbidden() throws Exception {
        mvc.perform(get("/orders/my")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "e@e.com", roles = "EMPLOYEE")
    void confirmedOrders_usesLoggedInEmail() throws Exception {
        when(orderService.getOrdersByEmployee("e@e.com")).thenReturn(List.of(order()));

        mvc.perform(get("/orders/confirmed"))
                .andExpect(view().name("orders"))
                .andExpect(model().attributeExists("orders"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void pending_showsViews() throws Exception {
        when(orderService.getUnconfirmedOrders()).thenReturn(List.of(new OrderView(1L, order())));

        mvc.perform(get("/orders/pending"))
                .andExpect(view().name("pending-orders"))
                .andExpect(model().attributeExists("views"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void pending_asCustomer_forbidden() throws Exception {
        mvc.perform(get("/orders/pending")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "e@e.com", roles = "EMPLOYEE")
    void confirm_redirectsAndPassesEmployeeEmail() throws Exception {
        mvc.perform(post("/orders/1/confirm").with(csrf()))
                .andExpect(redirectedUrl("/orders/confirmed"));

        verify(orderService).confirmOrder(1L, "e@e.com");
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void confirm_orderException_returns400() throws Exception {
        when(orderService.confirmOrder(anyLong(), any())).thenThrow(new OrderException("error.order.confirmed"));

        mvc.perform(post("/orders/1/confirm").with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(view().name("error"))
                .andExpect(model().attribute("status", 400));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void confirm_notFound_returns404() throws Exception {
        when(orderService.confirmOrder(anyLong(), any())).thenThrow(new NotFoundException("Order not found"));

        mvc.perform(post("/orders/1/confirm").with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(view().name("error"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void confirm_insufficientFunds_returns400() throws Exception {
        when(orderService.confirmOrder(anyLong(), any())).thenThrow(new InsufficientFundsException("no money"));

        mvc.perform(post("/orders/1/confirm").with(csrf()))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void pending_accessDenied_returns403() throws Exception {
        when(orderService.getUnconfirmedOrders()).thenThrow(new AccessDeniedException("denied"));

        mvc.perform(get("/orders/pending"))
                .andExpect(status().isForbidden())
                .andExpect(view().name("error"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void confirm_unexpectedError_returns500WithoutDetails() throws Exception {
        when(orderService.confirmOrder(anyLong(), any())).thenThrow(new RuntimeException("secret SQL details"));

        mvc.perform(post("/orders/1/confirm").with(csrf()))
                .andExpect(status().isInternalServerError())
                .andExpect(model().attribute("message", nullValue()));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void webException_keepsItsOwnStatus() throws Exception {
        mvc.perform(get("/orders/1/confirm"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(view().name("error"));
    }
}