package com.epam.rd.autocode.spring.project.conf;

import com.epam.rd.autocode.spring.project.repo.ClientRepository;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;


@Component
@RequiredArgsConstructor
public class PasswordMigrationRunner implements ApplicationRunner {

    private final ClientRepository clientRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        clientRepository.findAll().forEach(c -> {
            if (!c.getPassword().startsWith("$2")) {
                c.setPassword(passwordEncoder.encode(c.getPassword()));
            }
        });
        employeeRepository.findAll().forEach(e -> {
            if (!e.getPassword().startsWith("$2")) {
                e.setPassword(passwordEncoder.encode(e.getPassword()));
            }
        });
    }
}
