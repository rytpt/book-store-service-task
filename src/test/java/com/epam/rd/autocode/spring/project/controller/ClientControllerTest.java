package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.ClientDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.ClientService;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ClientController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class ClientControllerTest {

    @Autowired MockMvc mvc;
    @MockBean ClientService clientService;
    @MockBean CustomUserDetailsService userDetailsService;
    @MockBean JwtService jwtService;

    private ClientDTO client() {
        return new ClientDTO("a@a.com", "HASH", "Test", new BigDecimal("10.00"));
    }

    private MockHttpServletRequestBuilder validCreate() {
        return post("/clients/new").with(csrf())
                .param("email", "a@a.com").param("password", "Pass1234")
                .param("name", "Test").param("balance", "10.00");
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void list_asEmployee_showsClientsAndBlocked() throws Exception {
        when(clientService.getAllClients()).thenReturn(List.of(client()));
        when(clientService.getBlockedEmails()).thenReturn(Set.of("a@a.com"));

        mvc.perform(get("/clients"))
                .andExpect(status().isOk())
                .andExpect(view().name("clients"))
                .andExpect(model().attributeExists("clients", "blocked"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void list_asAdmin_ok() throws Exception {
        mvc.perform(get("/clients")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void list_asCustomer_forbidden() throws Exception {
        mvc.perform(get("/clients")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void newForm_ok() throws Exception {
        mvc.perform(get("/clients/new"))
                .andExpect(view().name("client-form"))
                .andExpect(model().attribute("formAction", "/clients/new"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_valid_redirects() throws Exception {
        mvc.perform(validCreate())
                .andExpect(redirectedUrl("/clients"));

        verify(clientService).addClient(any(ClientDTO.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_blankPassword_rejected() throws Exception {
        mvc.perform(post("/clients/new").with(csrf())
                        .param("email", "a@a.com").param("name", "Test").param("balance", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("client-form"))
                .andExpect(model().attributeHasFieldErrors("client", "password"))
                .andExpect(model().attribute("formAction", "/clients/new"));

        verify(clientService, never()).addClient(any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_invalid_showsFieldErrors() throws Exception {
        mvc.perform(post("/clients/new").with(csrf()).param("password", "abc"))
                .andExpect(view().name("client-form"))
                .andExpect(model().attributeHasFieldErrors("client", "email", "name", "password"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_duplicate_handledByGlobalHandler() throws Exception {
        when(clientService.addClient(any())).thenThrow(new AlreadyExistException("exists"));

        mvc.perform(validCreate())
                .andExpect(status().isConflict())
                .andExpect(view().name("error"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_emptyStringPassword_rejected() throws Exception {
        mvc.perform(post("/clients/new").with(csrf())
                        .param("email", "a@a.com").param("password", "   ")
                        .param("name", "Test").param("balance", "1"))
                .andExpect(view().name("client-form"))
                .andExpect(model().attributeHasFieldErrors("client", "password"));

        verify(clientService, never()).addClient(any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void editForm_hidesPassword() throws Exception {
        when(clientService.getClientByEmail("a@a.com")).thenReturn(client());

        mvc.perform(get("/clients/edit").param("email", "a@a.com"))
                .andExpect(view().name("client-form"))
                .andExpect(model().attribute("client", hasProperty("password", nullValue())))
                .andExpect(model().attribute("formAction", "/clients/edit?oldEmail=a@a.com"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void update_valid_redirects() throws Exception {
        mvc.perform(post("/clients/edit").with(csrf()).param("oldEmail", "a@a.com")
                        .param("email", "a@a.com").param("name", "Test").param("balance", "5"))
                .andExpect(redirectedUrl("/clients"));

        verify(clientService).updateClientByEmail(eq("a@a.com"), any(ClientDTO.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void update_invalid_returnsForm() throws Exception {
        mvc.perform(post("/clients/edit").with(csrf()).param("oldEmail", "a@a.com"))
                .andExpect(view().name("client-form"))
                .andExpect(model().attribute("formAction", "/clients/edit?oldEmail=a@a.com"));

        verify(clientService, never()).updateClientByEmail(any(), any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void delete_redirects() throws Exception {
        mvc.perform(post("/clients/delete").with(csrf()).param("email", "a@a.com"))
                .andExpect(redirectedUrl("/clients"));

        verify(clientService).deleteClientByEmail("a@a.com");
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void block_redirects() throws Exception {
        mvc.perform(post("/clients/block").with(csrf()).param("email", "a@a.com"))
                .andExpect(redirectedUrl("/clients"));

        verify(clientService).blockClient("a@a.com");
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void unblock_redirects() throws Exception {
        mvc.perform(post("/clients/unblock").with(csrf()).param("email", "a@a.com"))
                .andExpect(redirectedUrl("/clients"));

        verify(clientService).unblockClient("a@a.com");
    }
}