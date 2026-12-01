package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Client;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.repo.EmployeeRepository;
import com.epam.rd.autocode.spring.project.repo.OrderRepository;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final OrderRepository orderRepository;


    @Override
    @Transactional(readOnly = true)
    public List<EmployeeDTO> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(employee -> modelMapper.map(employee, EmployeeDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeByEmail(String email) {
        return modelMapper.map(findOrThrow(email), EmployeeDTO.class);
    }

    @Override
    public EmployeeDTO updateEmployeeByEmail(String email, EmployeeDTO dto) {
        Employee employee = findOrThrow(email);
        if (!email.equals(dto.getEmail()) && employeeRepository.existsByEmail(dto.getEmail())) {
            throw new AlreadyExistException("Employee already exists: " + dto.getEmail());
        }
        String oldPassword = employee.getPassword();
        modelMapper.map(dto, employee);
        if (dto.getPassword() == null || dto.getPassword().isBlank()) {
            employee.setPassword(oldPassword);
        } else {
            employee.setPassword(passwordEncoder.encode(dto.getPassword()));
        }
        log.debug("Updating employee {}", email);
        return modelMapper.map(employeeRepository.save(employee), EmployeeDTO.class);
    }

    @Override
    public void deleteEmployeeByEmail(String email) {
        findOrThrow(email);
        orderRepository.findAllByEmployeeEmail(email).forEach(o -> o.setEmployee(null));
        employeeRepository.deleteByEmail(email);
        log.info("Employee deleted: {}", email);
    }

    @Override
    public EmployeeDTO addEmployee(EmployeeDTO dto) {
        if (employeeRepository.existsByEmail(dto.getEmail())) {
            throw new AlreadyExistException("Employee already exists: " + dto.getEmail());
        }
        Employee employee = modelMapper.map(dto, Employee.class);
        employee.setPassword(passwordEncoder.encode(dto.getPassword()));
        Employee saved = employeeRepository.save(employee);
        log.info("Employee registered: {}", saved.getEmail());
        return modelMapper.map(saved, EmployeeDTO.class);
    }

    private Employee findOrThrow(String email) {
        return employeeRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Employee not found: " + email));
    }
}
