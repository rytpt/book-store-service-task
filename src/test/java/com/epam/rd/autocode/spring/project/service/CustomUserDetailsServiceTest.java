package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.BlockedClientRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.service.impl.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock ClientRepository clientRepository;
    @Mock EmployeeRepository employeeRepository;
    @Mock BlockedClientRepository blockedClientRepository;
    @InjectMocks CustomUserDetailsService service;

    private Client client() {
        Client c = new Client();
        c.setEmail("c@c.com");
        c.setPassword("HASH");
        return c;
    }

    @Test
    void loadUser_activeClient_hasCustomerRoleAndIsNotLocked() {
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client()));
        when(blockedClientRepository.existsByClientEmail("c@c.com")).thenReturn(false);

        UserDetails result = service.loadUserByUsername("c@c.com");

        assertEquals("c@c.com", result.getUsername());
        assertEquals("HASH", result.getPassword());
        assertTrue(result.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_CUSTOMER")));
        assertTrue(result.isAccountNonLocked());
        verify(employeeRepository, never()).findByEmail(any());
    }

    @Test
    void loadUser_blockedClient_isLocked() {
        when(clientRepository.findByEmail("c@c.com")).thenReturn(Optional.of(client()));
        when(blockedClientRepository.existsByClientEmail("c@c.com")).thenReturn(true);

        assertFalse(service.loadUserByUsername("c@c.com").isAccountNonLocked());
    }

    @Test
    void loadUser_employee_hasEmployeeRole() {
        Employee e = new Employee();
        e.setEmail("e@e.com");
        e.setPassword("HASH");
        when(clientRepository.findByEmail("e@e.com")).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail("e@e.com")).thenReturn(Optional.of(e));

        UserDetails result = service.loadUserByUsername("e@e.com");

        assertTrue(result.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_EMPLOYEE")));
        assertTrue(result.isAccountNonLocked());
        verify(blockedClientRepository, never()).existsByClientEmail(any());
    }

    @Test
    void loadUser_unknown_throws() {
        when(clientRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());
        when(employeeRepository.findByEmail("x@x.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class, () -> service.loadUserByUsername("x@x.com"));
    }
}
