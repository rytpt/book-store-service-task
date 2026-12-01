package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.dto.EmployeeDTO;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.ClientService;
import com.epam.rd.autocode.spring.project.service.EmployeeService;
import com.epam.rd.autocode.spring.project.service.impl.CustomUserDetailsService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.*;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProfileController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class ProfileControllerTest {

    @Autowired MockMvc mvc;
    @MockBean ClientService clientService;
    @MockBean EmployeeService employeeService;
    @MockBean CustomUserDetailsService userDetailsService;
    @MockBean JwtService jwtService;

    private ClientDTO client() {
        return new ClientDTO("c@c.com", "HASH", "Client", new BigDecimal("50.00"));
    }

    private EmployeeDTO employee() {
        return new EmployeeDTO("e@e.com", "HASH", "Emp", "555-123-4567", LocalDate.of(1990, 1, 1));
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void profile_asCustomer_showsClientPage() throws Exception {
        when(clientService.getClientByEmail("c@c.com")).thenReturn(client());

        mvc.perform(get("/profile"))
                .andExpect(view().name("profile-client"))
                .andExpect(model().attribute("email", "c@c.com"))
                .andExpect(model().attribute("balance", new BigDecimal("50.00")))
                .andExpect(model().attribute("form", hasProperty("password", nullValue())));
    }

    @Test
    @WithMockUser(username = "e@e.com", roles = "EMPLOYEE")
    void profile_asEmployee_showsEmployeePage() throws Exception {
        when(employeeService.getEmployeeByEmail("e@e.com")).thenReturn(employee());

        mvc.perform(get("/profile"))
                .andExpect(view().name("profile-employee"))
                .andExpect(model().attribute("email", "e@e.com"))
                .andExpect(model().attribute("form", hasProperty("phone", is("555-123-4567"))));
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void updateClient_valid_changesOnlyNameAndPassword() throws Exception {
        when(clientService.getClientByEmail("c@c.com")).thenReturn(client());

        mvc.perform(post("/profile/client").with(csrf())
                        .param("name", "New Name").param("password", "NewPass123")
                        .param("balance", "999999").param("email", "hacker@x.com"))
                .andExpect(redirectedUrl("/profile?saved"));

        ArgumentCaptor<ClientDTO> captor = ArgumentCaptor.forClass(ClientDTO.class);
        verify(clientService).updateClientByEmail(eq("c@c.com"), captor.capture());
        assertEquals("New Name", captor.getValue().getName());
        assertEquals("NewPass123", captor.getValue().getPassword());
        assertEquals(new BigDecimal("50.00"), captor.getValue().getBalance());   // баланс підмінити не вдалося
        assertEquals("c@c.com", captor.getValue().getEmail());                   // email теж
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void updateClient_invalid_returnsFormWithInfo() throws Exception {
        when(clientService.getClientByEmail("c@c.com")).thenReturn(client());

        mvc.perform(post("/profile/client").with(csrf()).param("name", "").param("password", "abc"))
                .andExpect(view().name("profile-client"))
                .andExpect(model().attributeHasFieldErrors("form", "name", "password"))
                .andExpect(model().attribute("email", "c@c.com"))
                .andExpect(model().attribute("balance", new BigDecimal("50.00")));

        verify(clientService, never()).updateClientByEmail(any(), any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void updateClient_asEmployee_forbidden() throws Exception {
        mvc.perform(post("/profile/client").with(csrf()).param("name", "X"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "e@e.com", roles = "EMPLOYEE")
    void updateEmployee_valid_redirects() throws Exception {
        when(employeeService.getEmployeeByEmail("e@e.com")).thenReturn(employee());

        mvc.perform(post("/profile/employee").with(csrf())
                        .param("name", "New").param("phone", "555-000-1111").param("birthDate", "1991-02-03"))
                .andExpect(redirectedUrl("/profile?saved"));

        ArgumentCaptor<EmployeeDTO> captor = ArgumentCaptor.forClass(EmployeeDTO.class);
        verify(employeeService).updateEmployeeByEmail(eq("e@e.com"), captor.capture());
        assertEquals("New", captor.getValue().getName());
        assertEquals("555-000-1111", captor.getValue().getPhone());
        assertEquals(LocalDate.of(1991, 2, 3), captor.getValue().getBirthDate());
        assertEquals("e@e.com", captor.getValue().getEmail());
    }

    @Test
    @WithMockUser(username = "e@e.com", roles = "EMPLOYEE")
    void updateEmployee_invalid_returnsForm() throws Exception {
        when(employeeService.getEmployeeByEmail("e@e.com")).thenReturn(employee());

        mvc.perform(post("/profile/employee").with(csrf()).param("phone", "abc").param("birthDate", "2999-01-01"))
                .andExpect(view().name("profile-employee"))
                .andExpect(model().attributeHasFieldErrors("form", "name", "phone", "birthDate"))
                .andExpect(model().attribute("email", "e@e.com"));
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void deleteAccount_deletesAndLogsOut() throws Exception {
        mvc.perform(post("/profile/delete").with(csrf()))
                .andExpect(redirectedUrl("/login?logout"));

        verify(clientService).deleteClientByEmail("c@c.com");
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void deleteAccount_asEmployee_forbidden() throws Exception {
        mvc.perform(post("/profile/delete").with(csrf()))
                .andExpect(status().isForbidden());

        verify(clientService, never()).deleteClientByEmail(any());
    }

    @Test
    @WithMockUser(username = "c@c.com", roles = "CUSTOMER")
    void deleteAccount_expiresJwtCookie() throws Exception {
        mvc.perform(post("/profile/delete").with(csrf()))
                .andExpect(cookie().maxAge(JwtService.COOKIE_NAME, 0));
    }
}