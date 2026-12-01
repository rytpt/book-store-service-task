package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.OrderException;
import com.epam.rd.autocode.spring.project.view.OrderView;
import com.epam.rd.autocode.spring.project.exception.InsufficientFundsException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BookRepository bookRepository;

    @Override
    @Transactional(readOnly = true)
    public List<OrderDTO> getOrdersByClient(String clientEmail) {
        if (!clientRepository.existsByEmail(clientEmail)) {
            throw new NotFoundException("Client not found: " + clientEmail);
        }
        return orderRepository.findAllByClientEmail(clientEmail).stream()
                .map(this::toDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderView> getUnconfirmedOrders() {
        return orderRepository.findAllByEmployeeIsNull().stream()
                .map(order -> new OrderView(order.getId(), toDto(order)))
                .toList();
    }

    @Override
    public List<OrderDTO> getOrdersByEmployee(String employeeEmail) {
        if (!employeeRepository.existsByEmail(employeeEmail)) {
            throw new NotFoundException("Employee not found: " + employeeEmail);
        }
        return orderRepository.findAllByEmployeeEmail(employeeEmail).stream()
                .map(this::toDto).toList();
    }

    @Override
    public OrderDTO addOrder(OrderDTO dto) {
        Client client = clientRepository.findByEmail(dto.getClientEmail())
                .orElseThrow(() -> new NotFoundException("Client not found: " + dto.getClientEmail()));

        Order order = new Order();
        order.setClient(client);
        order.setOrderDate(LocalDateTime.now());

        if (dto.getEmployeeEmail() != null && !dto.getEmployeeEmail().isBlank()) {
            order.setEmployee(employeeRepository.findByEmail(dto.getEmployeeEmail())
                    .orElseThrow(() -> new NotFoundException("Employee not found: " + dto.getEmployeeEmail())));
        }

        BigDecimal total = BigDecimal.ZERO;
        for (BookItemDTO itemDto : dto.getBookItems()) {
            if (itemDto.getQuantity() == null || itemDto.getQuantity() <= 0) {
                continue;
            }
            Book book = bookRepository.findByName(itemDto.getBookName())
                    .orElseThrow(() -> new NotFoundException("Book not found: " + itemDto.getBookName()));

            BookItem item = new BookItem();
            item.setOrder(order);
            item.setBook(book);
            item.setQuantity(itemDto.getQuantity());
            order.getBookItems().add(item);

            total = total.add(book.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));
        }

        if (order.getBookItems().isEmpty()) {
            throw new OrderException("error.order.empty");
        }
        if (client.getBalance().compareTo(total) < 0) {
            log.warn("Insufficient funds for {}: need {}, have {}", client.getEmail(), total, client.getBalance());
            throw new InsufficientFundsException(
                    "Not enough balance: need " + total + ", have " + client.getBalance());
        }

        client.setBalance(client.getBalance().subtract(total));
        order.setPrice(total);
        Order savedOrder = orderRepository.save(order);
        log.info("Order placed by {}: {} item(s), total {}", client.getEmail(), savedOrder.getBookItems().size(), total);
        return toDto(savedOrder);
    }

    @Override
    public OrderDTO confirmOrder(Long orderId, String employeeEmail) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("Order not found: " + orderId));

        if (order.getEmployee() != null) {
            throw new OrderException("error.order.confirmed");
        }

        Employee employee = employeeRepository.findByEmail(employeeEmail)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + employeeEmail));

        order.setEmployee(employee);
        log.info("Order {} confirmed by {}", orderId, employeeEmail);
        return toDto(order);
    }

    private OrderDTO toDto(Order order) {
        List<BookItemDTO> items = order.getBookItems().stream()
                .map(i -> new BookItemDTO(i.getBook().getName(), i.getQuantity()))
                .toList();
        return new OrderDTO(
                order.getClient().getEmail(),
                order.getEmployee() == null ? null : order.getEmployee().getEmail(),
                order.getOrderDate(),
                order.getPrice(),
                items);
    }
}
