package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookItemDTO;
import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import com.epam.rd.autocode.spring.project.exception.InsufficientFundsException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.exception.OrderException;
import com.epam.rd.autocode.spring.project.model.*;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.OrderServiceImpl;
import com.epam.rd.autocode.spring.project.view.OrderView;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock OrderRepository orderRepository;
    @Mock ClientRepository clientRepository;
    @Mock EmployeeRepository employeeRepository;
    @Mock BookRepository bookRepository;
    @InjectMocks OrderServiceImpl service;

    private Client client(String balance) {
        Client c = new Client();
        c.setEmail("c@c.com");
        c.setBalance(new BigDecimal(balance));
        return c;
    }

    private Book book(String name, String price) {
        Book b = new Book();
        b.setName(name);
        b.setPrice(new BigDecimal(price));
        return b;
    }

    private OrderDTO orderDto(BookItemDTO... items) {
        return new OrderDTO("c@c.com", null, null, null, List.of(items));
    }

    @Test
    void addOrder_success_calculatesTotalAndDeductsBalance() {
        Client client = client("100.00");
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client));
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A", "10.00")));
        when(bookRepository.findByName("B")).thenReturn(Optional.of(book("B", "5.50")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDTO result = service.addOrder(orderDto(new BookItemDTO("A", 2), new BookItemDTO("B", 1)));

        assertEquals(new BigDecimal("25.50"), result.getPrice());
        assertEquals(new BigDecimal("74.50"), client.getBalance());
        assertEquals(2, result.getBookItems().size());
        assertNull(result.getEmployeeEmail());
        assertNotNull(result.getOrderDate());
    }

    @Test
    void addOrder_ignoresPriceSentByClient() {
        Client client = client("100.00");
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client));
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A", "10.00")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDTO input = new OrderDTO("c@c.com", null, null, new BigDecimal("0.01"),
                List.of(new BookItemDTO("A", 1)));

        assertEquals(new BigDecimal("10.00"), service.addOrder(input).getPrice());
    }

    @Test
    void addOrder_insufficientFunds_throwsAndKeepsBalance() {
        Client client = client("5.00");
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client));
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A", "10.00")));

        assertThrows(InsufficientFundsException.class,
                () -> service.addOrder(orderDto(new BookItemDTO("A", 1))));

        assertEquals(new BigDecimal("5.00"), client.getBalance());
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addOrder_clientNotFound_throws() {
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.addOrder(orderDto(new BookItemDTO("A", 1))));
    }

    @Test
    void addOrder_bookNotFound_throws() {
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client("100.00")));
        when(bookRepository.findByName("X")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.addOrder(orderDto(new BookItemDTO("X", 1))));
    }

    @Test
    void addOrder_allQuantitiesZero_throwsOrderException() {
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client("100.00")));

        OrderException ex = assertThrows(OrderException.class,
                () -> service.addOrder(orderDto(new BookItemDTO("A", 0))));

        assertEquals("error.order.empty", ex.getMessage());
    }

    @Test
    void addOrder_withEmployeeEmail_assignsEmployee() {
        Employee employee = new Employee();
        employee.setEmail("e@e.com");
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client("100.00")));
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee));
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A", "10.00")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDTO input = new OrderDTO("c@c.com", "e@e.com", null, null, List.of(new BookItemDTO("A", 1)));

        assertEquals("e@e.com", service.addOrder(input).getEmployeeEmail());
    }

    @Test
    void addOrder_blankEmployeeEmail_leavesEmployeeEmpty() {
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client("100.00")));
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A", "10.00")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDTO input = new OrderDTO("c@c.com", "  ", null, null, List.of(new BookItemDTO("A", 1)));

        assertNull(service.addOrder(input).getEmployeeEmail());
        verify(employeeRepository, never()).findByEmail(any());
    }

    @Test
    void addOrder_employeeNotFound_throws() {
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client("100.00")));
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.empty());

        OrderDTO input = new OrderDTO("c@c.com", "e@e.com", null, null, List.of(new BookItemDTO("A", 1)));

        assertThrows(NotFoundException.class, () -> service.addOrder(input));
    }

    @Test
    void addOrder_nullQuantity_isSkipped() {
        Client client = client("100.00");
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client));
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A", "10.00")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDTO result = service.addOrder(orderDto(
                new BookItemDTO("X", null), new BookItemDTO("A", 1)));

        assertEquals(1, result.getBookItems().size());
        assertEquals("A", result.getBookItems().get(0).getBookName());
        verify(bookRepository, never()).findByName("X");
    }

    @Test
    void addOrder_negativeQuantity_isSkipped() {
        Client client = client("100.00");
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client));
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A", "10.00")));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderDTO result = service.addOrder(orderDto(
                new BookItemDTO("Y", -1), new BookItemDTO("A", 1)));

        assertEquals(1, result.getBookItems().size());
        verify(bookRepository, never()).findByName("Y");
    }

    @Test
    void getOrdersByClient_clientMissing_throws() {
        when(clientRepository.existsByEmail("c@c.com")).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.getOrdersByClient("c@c.com"));
    }

    @Test
    void getOrdersByClient_returnsMappedOrders() {
        Order order = new Order();
        order.setClient(client("0"));
        order.setPrice(new BigDecimal("10.00"));
        BookItem item = new BookItem();
        item.setBook(book("A", "10.00"));
        item.setQuantity(1);
        order.getBookItems().add(item);

        when(clientRepository.existsByEmail("c@c.com")).thenReturn(true);
        when(orderRepository.findAllByClientEmail("c@c.com")).thenReturn(List.of(order));

        List<OrderDTO> result = service.getOrdersByClient("c@c.com");

        assertEquals(1, result.size());
        assertEquals("A", result.get(0).getBookItems().get(0).getBookName());
    }

    @Test
    void getOrdersByEmployee_employeeMissing_throws() {
        when(employeeRepository.existsByEmail("e@e.com")).thenReturn(false);

        assertThrows(NotFoundException.class, () -> service.getOrdersByEmployee("e@e.com"));
    }

    @Test
    void getOrdersByEmployee_returnsOrders() {
        Order order = new Order();
        order.setClient(client("0"));
        Employee e = new Employee();
        e.setEmail("e@e.com");
        order.setEmployee(e);
        when(employeeRepository.existsByEmail("e@e.com")).thenReturn(true);
        when(orderRepository.findAllByEmployeeEmail("e@e.com")).thenReturn(List.of(order));

        assertEquals("e@e.com", service.getOrdersByEmployee("e@e.com").get(0).getEmployeeEmail());
    }

    @Test
    void confirmOrder_assignsEmployee() {
        Order order = new Order();
        order.setClient(client("0"));
        Employee employee = new Employee();
        employee.setEmail("e@e.com");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee));

        OrderDTO result = service.confirmOrder(1L, "e@e.com");

        assertEquals("e@e.com", result.getEmployeeEmail());
        assertSame(employee, order.getEmployee());
    }

    @Test
    void confirmOrder_alreadyConfirmed_throws() {
        Order order = new Order();
        order.setEmployee(new Employee());
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        OrderException ex = assertThrows(OrderException.class, () -> service.confirmOrder(1L, "e@e.com"));

        assertEquals("error.order.confirmed", ex.getMessage());
    }

    @Test
    void confirmOrder_orderNotFound_throws() {
        when(orderRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.confirmOrder(99L, "e@e.com"));
    }

    @Test
    void confirmOrder_employeeNotFound_throws() {
        Order order = new Order();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(employeeRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.confirmOrder(1L, "x@x.com"));
    }

    @Test
    void getUnconfirmedOrders_wrapsWithIds() {
        Order order = new Order();
        order.setId(7L);
        order.setClient(client("0"));
        when(orderRepository.findAllByEmployeeIsNull()).thenReturn(List.of(order));

        List<OrderView> result = service.getUnconfirmedOrders();

        assertEquals(7L, result.get(0).getId());
    }
}