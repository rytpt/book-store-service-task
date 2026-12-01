package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.model.Order;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.impl.EmployeeServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;


import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceImplTest {

    @Mock EmployeeRepository employeeRepository;
    @Mock OrderRepository orderRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Spy ModelMapper modelMapper = new ModelMapper();
    @InjectMocks EmployeeServiceImpl service;

    private Employee employee(String email) {
        Employee e = new Employee();
        e.setEmail(email);
        e.setName("Emp");
        e.setPassword("OLD");
        e.setPhone("555-123-4567");
        e.setBirthDate(LocalDate.of(1990, 1, 1));
        return e;
    }

    private EmployeeDTO dto(String email, String password) {
        return new EmployeeDTO(email, password, "Emp", "555-123-4567", LocalDate.of(1990, 1, 1));
    }

    @Test
    void addEmployee_encodesPassword() {
        when(employeeRepository.existsByEmail("e@e.com")).thenReturn(false);
        when(passwordEncoder.encode("Pass1234")).thenReturn("HASH");
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        EmployeeDTO result = service.addEmployee(dto("e@e.com", "Pass1234"));

        assertEquals("HASH", result.getPassword());
    }

    @Test
    void addEmployee_duplicate_throws() {
        when(employeeRepository.existsByEmail("e@e.com")).thenReturn(true);

        assertThrows(AlreadyExistException.class, () -> service.addEmployee(dto("e@e.com", "Pass1234")));
    }

    @Test
    void getEmployeeByEmail_notFound_throws() {
        when(employeeRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getEmployeeByEmail("x@x.com"));
    }

    @Test
    void getAllEmployees_returnsList() {
        when(employeeRepository.findAll()).thenReturn(List.of(employee("a@a.com")));

        assertEquals(1, service.getAllEmployees().size());
    }

    @Test
    void getEmployeeByEmail_found_returnsDto() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));

        EmployeeDTO result = service.getEmployeeByEmail("e@e.com");

        assertEquals("e@e.com", result.getEmail());
        assertEquals("555-123-4567", result.getPhone());
    }

    @Test
    void updateEmployee_blankPassword_keepsOld() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateEmployeeByEmail("e@e.com", dto("e@e.com", ""));

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertEquals("OLD", captor.getValue().getPassword());
    }

    @Test
    void updateEmployee_nullPassword_keepsOldHash() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateEmployeeByEmail("e@e.com", dto("e@e.com", null));

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertEquals("OLD", captor.getValue().getPassword());
        verify(passwordEncoder, never()).encode(any());
    }

    @Test
    void updateEmployee_newPassword_isEncoded() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));
        when(passwordEncoder.encode("NewPass123")).thenReturn("NEWHASH");
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateEmployeeByEmail("e@e.com", dto("e@e.com", "NewPass123"));

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertEquals("NEWHASH", captor.getValue().getPassword());
    }

    @Test
    void updateEmployee_changeEmailToExisting_throws() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));
        when(employeeRepository.existsByEmail("other@e.com")).thenReturn(true);

        assertThrows(AlreadyExistException.class,
                () -> service.updateEmployeeByEmail("e@e.com", dto("other@e.com", "")));
        verify(employeeRepository, never()).save(any());
    }

    @Test
    void updateEmployee_changeEmailToFree_succeeds() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));
        when(employeeRepository.existsByEmail("new@e.com")).thenReturn(false);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("new@e.com",
                service.updateEmployeeByEmail("e@e.com", dto("new@e.com", "")).getEmail());
    }

    @Test
    void updateEmployee_sameEmail_doesNotCheckDuplicates() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(inv -> inv.getArgument(0));

        service.updateEmployeeByEmail("e@e.com", dto("e@e.com", ""));

        verify(employeeRepository, never()).existsByEmail(any());
    }

    @Test
    void updateEmployee_notFound_throws() {
        when(employeeRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> service.updateEmployeeByEmail("x@x.com", dto("x@x.com", "")));
    }

    @Test
    void deleteEmployee_unassignsOrders() {
        Employee e = employee("e@e.com");
        Order order = new Order();
        order.setEmployee(e);
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(e));
        when(orderRepository.findAllByEmployeeEmail("e@e.com")).thenReturn(List.of(order));

        service.deleteEmployeeByEmail("e@e.com");

        assertNull(order.getEmployee());
        verify(employeeRepository).deleteByEmail("e@e.com");
    }

    @Test
    void deleteEmployee_notFound_throws() {
        when(employeeRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.deleteEmployeeByEmail("x@x.com"));
    }

    @Test
    void deleteEmployee_noOrders_stillDeletes() {
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(employee("e@e.com")));
        when(orderRepository.findAllByEmployeeEmail("e@e.com")).thenReturn(List.of());

        service.deleteEmployeeByEmail("e@e.com");

        verify(employeeRepository).deleteByEmail("e@e.com");
    }

    @Test
    void deleteEmployee_notFound_doesNotDelete() {
        when(employeeRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.deleteEmployeeByEmail("x@x.com"));
        verify(employeeRepository, never()).deleteByEmail(any());
    }
}
