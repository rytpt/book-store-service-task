package com.epam.rd.autocode.spring.project.repo;

import com.epam.rd.autocode.spring.project.model.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {
    Optional<Book> findByName(String name);
    boolean existsByName(String name);
    void deleteByName(String name);
    Page<Book> findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(
            String name, String author, Pageable pageable);
}
