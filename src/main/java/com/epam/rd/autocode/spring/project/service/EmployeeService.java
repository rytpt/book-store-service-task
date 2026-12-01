package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

public interface EmployeeService {

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    List<EmployeeDTO> getAllEmployees();

    EmployeeDTO getEmployeeByEmail(String email);

    EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO employee);

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    void deleteEmployeeByEmail(String email);

    @PreAuthorize("hasAnyRole('EMPLOYEE','ADMIN')")
    EmployeeDTO addEmployee(EmployeeDTO employee);
}
