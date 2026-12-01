package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

public interface BookService {

    List<BookDTO> getAllBooks();

    BookDTO getBookByName(String name);

    @PreAuthorize("hasRole('EMPLOYEE')")
    BookDTO updateBookByName(String name, BookDTO book);

    @PreAuthorize("hasRole('EMPLOYEE')")
    void deleteBookByName(String name);

    @PreAuthorize("hasRole('EMPLOYEE')")
    BookDTO addBook(BookDTO book);

    Page<BookDTO> getBooks(String query, Pageable pageable);
}
