package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.cart.Cart;
import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.InsufficientFundsException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import com.epam.rd.autocode.spring.project.service.impl.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Map;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class CartControllerTest {

    @Autowired MockMvc mvc;
    @MockBean Cart cart;
    @MockBean BookService bookService;
    @MockBean OrderService orderService;
    @MockBean CustomUserDetailsService userDetailsService;
    @MockBean JwtService jwtService;

    private BookDTO book() {
        BookDTO b = new BookDTO();
        b.setName("A");
        b.setPrice(new BigDecimal("10.00"));
        return b;
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void show_calculatesRowsAndTotal() throws Exception {
        when(cart.getItems()).thenReturn(Map.of("A", 2));
        when(bookService.getBookByName("A")).thenReturn(book());

        mvc.perform(get("/cart"))
                .andExpect(view().name("cart"))
                .andExpect(model().attribute("rows", hasSize(1)))
                .andExpect(model().attribute("total", new BigDecimal("20.00")));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void show_deletedBook_isRemovedFromCart() throws Exception {
        when(cart.getItems()).thenReturn(Map.of("X", 1));
        when(bookService.getBookByName("X")).thenThrow(new NotFoundException("gone"));

        mvc.perform(get("/cart"))
                .andExpect(model().attribute("rows", hasSize(0)));

        verify(cart).remove("X");
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void show_emptyCart() throws Exception {
        when(cart.getItems()).thenReturn(Map.of());

        mvc.perform(get("/cart"))
                .andExpect(model().attribute("rows", hasSize(0)))
                .andExpect(model().attribute("total", BigDecimal.ZERO));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void show_asEmployee_forbidden() throws Exception {
        mvc.perform(get("/cart")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void add_defaultQuantityIsOne() throws Exception {
        mvc.perform(post("/cart/add").with(csrf()).param("bookName", "A"))
                .andExpect(redirectedUrl("/books"));

        verify(cart).add("A", 1);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void add_explicitQuantity() throws Exception {
        mvc.perform(post("/cart/add").with(csrf()).param("bookName", "A").param("quantity", "3"))
                .andExpect(redirectedUrl("/books"));

        verify(cart).add("A", 3);
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void add_zeroOrNegativeQuantity_isIgnored() throws Exception {
        mvc.perform(post("/cart/add").with(csrf()).param("bookName", "A").param("quantity", "0"))
                .andExpect(redirectedUrl("/books"));

        verify(cart, never()).add(any(), anyInt());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void remove_redirectsToCart() throws Exception {
        mvc.perform(post("/cart/remove").with(csrf()).param("bookName", "A"))
                .andExpect(redirectedUrl("/cart"));

        verify(cart).remove("A");
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void clear_redirectsToCart() throws Exception {
        mvc.perform(post("/cart/clear").with(csrf()))
                .andExpect(redirectedUrl("/cart"));

        verify(cart).clear();
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void checkout_createsOrderForLoggedInClientAndClearsCart() throws Exception {
        when(cart.getItems()).thenReturn(Map.of("A", 2));

        mvc.perform(post("/cart/checkout").with(csrf()))
                .andExpect(redirectedUrl("/orders/my"));

        ArgumentCaptor<OrderDTO> captor = ArgumentCaptor.forClass(OrderDTO.class);
        verify(orderService).addOrder(captor.capture());
        assertEquals("c@c.com", captor.getValue().getClientEmail());
        assertEquals(1, captor.getValue().getBookItems().size());
        assertEquals("A", captor.getValue().getBookItems().get(0).getBookName());
        assertEquals(2, captor.getValue().getBookItems().get(0).getQuantity());
        verify(cart).clear();
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void checkout_insufficientFunds_keepsCart() throws Exception {
        when(cart.getItems()).thenReturn(Map.of("A", 2));
        when(orderService.addOrder(any())).thenThrow(new InsufficientFundsException("no money"));

        mvc.perform(post("/cart/checkout").with(csrf()))
                .andExpect(status().isBadRequest());

        verify(cart, never()).clear();
    }
}