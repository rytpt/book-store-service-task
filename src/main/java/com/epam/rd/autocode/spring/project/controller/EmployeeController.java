package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.model.Employee;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("employees", employeeService.getAllEmployees());
        return "employees";
    }

    @GetMapping("/new")
    public String newForm(Model model){
        model.addAttribute("employee", new EmployeeDTO());
        model.addAttribute("formAction", "/employees/new");
        return "employee-form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("employee") EmployeeDTO employee,
                         BindingResult result, Model model) {
        if (employee.getPassword() == null || employee.getPassword().isBlank()) {
            result.rejectValue("password", "validation.password.required", "Password is required");
        }
        if (result.hasErrors()) {
            model.addAttribute("formAction", "/employees/new");
            return "employee-form";
        }
        employeeService.addEmployee(employee);
        return "redirect:/employees";
    }

    @GetMapping("/edit")
    public String editForm(@RequestParam String email, Model model) {
        EmployeeDTO employee = employeeService.getEmployeeByEmail(email);
        employee.setPassword(null);
        model.addAttribute("employee", employee);
        model.addAttribute("formAction", "/employees/edit?oldEmail=" + email);
        return "employee-form";
    }

    @PostMapping("/edit")
    public String update(@RequestParam("oldEmail") String oldEmail,
                         @Valid @ModelAttribute("employee") EmployeeDTO employee,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("formAction", "/employees/edit?oldEmail=" + oldEmail);
            return "employee-form";
        }
        employeeService.updateEmployeeByEmail(oldEmail, employee);
        return "redirect:/employees";
    }

    @PostMapping("/delete")
    public String delete(@RequestParam String email) {
        employeeService.deleteEmployeeByEmail(email);
        return "redirect:/employees";
    }
}
