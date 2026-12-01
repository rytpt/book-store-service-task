package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.repo.BlockedClientRepository;
import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service

@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final BlockedClientRepository blockedClientRepository;

    @Override
    public UserDetails loadUserByUsername(String email) {
        return clientRepository.findByEmail(email)
                .<UserDetails>map(c -> build(c, "CUSTOMER",
                        blockedClientRepository.existsByClientEmail(c.getEmail())))
                .or(() -> employeeRepository.findByEmail(email)
                        .map(e -> build(e, "EMPLOYEE", false)))
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
    }

    private UserDetails build(com.epam.rd.autocode.spring.project.model.User user,
                              String role, boolean locked) {
        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPassword())
                .roles(role)
                .accountLocked(locked)
                .build();
    }
}
