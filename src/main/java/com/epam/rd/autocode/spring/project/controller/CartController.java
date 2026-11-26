package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.cart.Cart;
import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.CartRow;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.service.BookService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cart")
public class CartController {

    private final Cart cart;
    private final BookService bookService;
    private final OrderService orderService;

    @GetMapping
    public String showCart(Model model) {
        List<CartRow> rows = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> e : new LinkedHashMap<>(cart.getItems()).entrySet()) {
            try {
                BookDTO book = bookService.getBookByName(e.getKey());
                BigDecimal subtotal = book.getPrice().multiply(BigDecimal.valueOf(e.getValue()));
                rows.add(new CartRow(book, e.getValue(), subtotal));
                total = total.add(subtotal);
            } catch (NotFoundException ex) {
                cart.remove(e.getKey());
            }
        }

        model.addAttribute("rows", rows);
        model.addAttribute("total", total);
        return "cart";
    }

    @PostMapping("/add")
    public String add(@RequestParam String bookName,
                      @RequestParam(defaultValue = "1") int quantity) {
        if (quantity > 0) {
            cart.add(bookName, quantity);
        }
        return "redirect:/books";
    }

    @PostMapping("/remove")
    public String remove(@RequestParam String bookName) {
        cart.remove(bookName);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear() {
        cart.clear();
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(Principal principal) {
        List<BookItemDTO> items = cart.getItems().entrySet().stream()
                .map(e -> new BookItemDTO(e.getKey(), e.getValue()))
                .toList();

        orderService.addOrder(new OrderDTO(principal.getName(), null, null, null, items));
        cart.clear();
        return "redirect:/orders/my";
    }
}
