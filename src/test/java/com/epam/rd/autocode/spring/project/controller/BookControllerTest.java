package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.conf.SecurityConfig;
import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.security.JwtService;
import com.epam.rd.autocode.spring.project.service.BookService;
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
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(BookController.class)
@Import(SecurityConfig.class)
@ActiveProfiles("test")
class BookControllerTest {

    @Autowired MockMvc mvc;

    @MockBean BookService bookService;
    @MockBean CustomUserDetailsService userDetailsService;
    @MockBean JwtService jwtService;

    private BookDTO book(String name) {
        BookDTO b = new BookDTO();
        b.setName(name);
        b.setGenre("Fantasy");
        b.setAgeGroup(AgeGroup.ADULT);
        b.setPrice(new BigDecimal("10.00"));
        b.setPublicationDate(LocalDate.of(2020, 1, 1));
        b.setAuthor("Author");
        b.setPages(100);
        b.setLanguage(Language.ENGLISH);
        return b;
    }

    @Test
    void list_anonymous_redirectsToLogin() throws Exception {
        mvc.perform(get("/books"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void list_authenticated_showsBooks() throws Exception {
        Pageable pageable = PageRequest.of(0, 5, Sort.by(Sort.Direction.ASC, "name"));
        when(bookService.getBooks(any(), any()))
                .thenReturn(new PageImpl<>(List.of(book("A")), pageable, 1));

        mvc.perform(get("/books"))
                .andExpect(status().isOk())
                .andExpect(view().name("books"))
                .andExpect(model().attributeExists("books", "q", "sort", "dir"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void list_invalidSortAndHugeSize_areSanitized() throws Exception {
        when(bookService.getBooks(any(), any())).thenReturn(Page.empty());

        mvc.perform(get("/books").param("sort", "password").param("size", "99999"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("sort", "name"));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(bookService).getBooks(any(), captor.capture());
        assertEquals(50, captor.getValue().getPageSize());
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void list_descDirection_andNegativePage() throws Exception {
        when(bookService.getBooks(any(), any())).thenReturn(Page.empty());

        mvc.perform(get("/books").param("dir", "desc").param("page", "-3").param("q", "x"))
                .andExpect(model().attribute("dir", "desc"))
                .andExpect(model().attribute("q", "x"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void detail_showsBook() throws Exception {
        when(bookService.getBookByName("A")).thenReturn(book("A"));

        mvc.perform(get("/books/A"))
                .andExpect(status().isOk())
                .andExpect(view().name("book"))
                .andExpect(model().attributeExists("book"));
    }

    @Test
    @WithMockUser(roles = "CUSTOMER")
    void newForm_asCustomer_isForbidden() throws Exception {
        mvc.perform(get("/books/new")).andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void newForm_asEmployee_ok() throws Exception {
        mvc.perform(get("/books/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().attribute("formAction", "/books/new"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_valid_redirects() throws Exception {
        mvc.perform(post("/books/new").with(csrf())
                        .param("name", "New").param("genre", "Fantasy").param("ageGroup", "ADULT")
                        .param("price", "12.50").param("publicationDate", "2020-01-01")
                        .param("author", "Me").param("pages", "100").param("language", "ENGLISH"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/books"));

        verify(bookService).addBook(any(BookDTO.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_invalid_returnsFormWithErrors() throws Exception {
        mvc.perform(post("/books/new").with(csrf()))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().attributeHasFieldErrors("book", "name", "price"));

        verify(bookService, never()).addBook(any());
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void create_duplicate_showsErrorOnNameField() throws Exception {
        when(bookService.addBook(any())).thenThrow(new AlreadyExistException("exists"));

        mvc.perform(post("/books/new").with(csrf())
                        .param("name", "Dup").param("genre", "G").param("ageGroup", "ADULT")
                        .param("price", "1").param("publicationDate", "2020-01-01")
                        .param("author", "Me").param("pages", "1").param("language", "ENGLISH"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("book", "name"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void editForm_ok() throws Exception {
        when(bookService.getBookByName("A")).thenReturn(book("A"));

        mvc.perform(get("/books/A/edit"))
                .andExpect(view().name("book-form"))
                .andExpect(model().attribute("formAction", "/books/A/edit"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void update_valid_redirects() throws Exception {
        mvc.perform(post("/books/A/edit").with(csrf())
                        .param("name", "A").param("genre", "G").param("ageGroup", "ADULT")
                        .param("price", "1").param("publicationDate", "2020-01-01")
                        .param("author", "Me").param("pages", "1").param("language", "ENGLISH"))
                .andExpect(redirectedUrl("/books"));

        verify(bookService).updateBookByName(eq("A"), any(BookDTO.class));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void update_invalid_returnsForm() throws Exception {
        mvc.perform(post("/books/A/edit").with(csrf()))
                .andExpect(view().name("book-form"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void update_duplicateName_showsErrorOnNameField() throws Exception {
        when(bookService.updateBookByName(eq("A"), any())).thenThrow(new AlreadyExistException("exists"));

        mvc.perform(post("/books/A/edit").with(csrf())
                        .param("name", "B").param("genre", "G").param("ageGroup", "ADULT")
                        .param("price", "1").param("publicationDate", "2020-01-01")
                        .param("author", "Me").param("pages", "1").param("language", "ENGLISH"))
                .andExpect(status().isOk())
                .andExpect(view().name("book-form"))
                .andExpect(model().attributeHasFieldErrors("book", "name"))
                .andExpect(model().attribute("formAction", "/books/A/edit"));
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void delete_redirects() throws Exception {
        mvc.perform(post("/books/A/delete").with(csrf()))
                .andExpect(redirectedUrl("/books"));

        verify(bookService).deleteBookByName("A");
    }

    @Test
    @WithMockUser(roles = "EMPLOYEE")
    void post_withoutCsrf_isForbidden() throws Exception {
        mvc.perform(post("/books/A/delete")).andExpect(status().isForbidden());
    }
}
