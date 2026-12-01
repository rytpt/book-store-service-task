package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.service.impl.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class EmployeeControllerTest {

    @Autowired MockMvc mvc;
    @MockBean EmployeeService employeeService;
    @MockBean CustomUserDetailsService userDetailsService;
    @MockBean JwtService jwtService;

    private EmployeeDTO employee() {
        return new EmployeeDTO("e@e.com", "HASH", "Emp", "555-123-4567", LocalDate.of(1990, 1, 1));
    }

    private MockHttpServletRequestBuilder validCreate() {
        return post("/employees/new").with(csrf())
                .param("email", "e@e.com").param("password", "Pass1234").param("name", "Emp")
                .param("phone", "555-123-4567").param("birthDate", "1990-01-01");
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void list_showsEmployees() throws Exception {
        when(employeeService.getAllEmployees()).thenReturn(List.of(employee()));

        mvc.perform(get("/employees"))
                .andExpect(view().name("employees"))
                .andExpect(model().attributeExists("employees"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void list_asCustomer_forbidden() throws Exception {
        mvc.perform(get("/employees")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void newForm_ok() throws Exception {
        mvc.perform(get("/employees/new"))
                .andExpect(view().name("employee-form"))
                .andExpect(model().attribute("formAction", "/employees/new"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_valid_redirects() throws Exception {
        mvc.perform(validCreate()).andExpect(redirectedUrl("/employees"));

        verify(employeeService).addEmployee(any(EmployeeDTO.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_blankPassword_rejected() throws Exception {
        mvc.perform(post("/employees/new").with(csrf())
                        .param("email", "e@e.com").param("name", "Emp")
                        .param("phone", "555-123-4567").param("birthDate", "1990-01-01"))
                .andExpect(view().name("employee-form"))
                .andExpect(model().attributeHasFieldErrors("employee", "password"));

        verify(employeeService, never()).addEmployee(any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_invalid_showsFieldErrors() throws Exception {
        mvc.perform(post("/employees/new").with(csrf()).param("phone", "abc").param("birthDate", "2999-01-01"))
                .andExpect(view().name("employee-form"))
                .andExpect(model().attributeHasFieldErrors("employee", "email", "name", "phone", "birthDate"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_duplicate_handledByGlobalHandler() throws Exception {
        when(employeeService.addEmployee(any())).thenThrow(new AlreadyExistException("exists"));

        mvc.perform(validCreate()).andExpect(status().isConflict());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_emptyStringPassword_rejected() throws Exception {
        mvc.perform(post("/employees/new").with(csrf())
                        .param("email", "e@e.com").param("password", "   ")
                        .param("name", "Emp").param("phone", "555-123-4567")
                        .param("birthDate", "1990-01-01"))
                .andExpect(view().name("employee-form"))
                .andExpect(model().attributeHasFieldErrors("employee", "password"));

        verify(employeeService, never()).addEmployee(any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void editForm_hidesPassword() throws Exception {
        when(employeeService.getEmployeeByEmail("e@e.com")).thenReturn(employee());

        mvc.perform(get("/employees/edit").param("email", "e@e.com"))
                .andExpect(view().name("employee-form"))
                .andExpect(model().attribute("employee", hasProperty("password", nullValue())))
                .andExpect(model().attribute("formAction", "/employees/edit?oldEmail=e@e.com"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void update_valid_redirects() throws Exception {
        mvc.perform(post("/employees/edit").with(csrf()).param("oldEmail", "e@e.com")
                        .param("email", "e@e.com").param("name", "Emp")
                        .param("phone", "555-123-4567").param("birthDate", "1990-01-01"))
                .andExpect(redirectedUrl("/employees"));

        verify(employeeService).updateEmployeeByEmail(eq("e@e.com"), any(EmployeeDTO.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void update_invalid_returnsForm() throws Exception {
        mvc.perform(post("/employees/edit").with(csrf()).param("oldEmail", "e@e.com"))
                .andExpect(view().name("employee-form"))
                .andExpect(model().attribute("formAction", "/employees/edit?oldEmail=e@e.com"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void delete_redirects() throws Exception {
        mvc.perform(post("/employees/delete").with(csrf()).param("email", "e@e.com"))
                .andExpect(redirectedUrl("/employees"));

        verify(employeeService).deleteEmployeeByEmail("e@e.com");
    }
}
