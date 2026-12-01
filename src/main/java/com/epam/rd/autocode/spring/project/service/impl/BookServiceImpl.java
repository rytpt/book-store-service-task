package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BookDTO> getAllBooks() {
        log.debug("Loading all books");
        List<BookDTO> books = bookRepository.findAll().stream()
                .map(book -> modelMapper.map(book, BookDTO.class))
                .toList();
        log.debug("Loaded {} books", books.size());
        return books;
    }

    @Override
    @Transactional(readOnly = true)
    public BookDTO getBookByName(String name) {
        return modelMapper.map(findOrThrow(name), BookDTO.class);
    }

    @Override
    public BookDTO addBook(BookDTO dto) {
        log.debug("Adding book '{}'", dto.getName());
        if (bookRepository.existsByName(dto.getName())) {
            log.warn("Cannot add book, already exists: {}", dto.getName());
            throw new AlreadyExistException("Book already exists: " + dto.getName());
        }
        Book saved = bookRepository.save(modelMapper.map(dto, Book.class));
        log.info("Book added: '{}'", saved.getName());
        return modelMapper.map(saved, BookDTO.class);
    }

    @Override
    public BookDTO updateBookByName(String name, BookDTO dto) {
        Book book = findOrThrow(name);
        if (!name.equals(dto.getName()) && bookRepository.existsByName(dto.getName())) {
            throw new AlreadyExistException("Book already exists: " + dto.getName());
        }
        modelMapper.map(dto, book);
        Book savedBook = bookRepository.save(book);
        log.info("Book updated: '{}'", name);
        return modelMapper.map(savedBook, BookDTO.class);
    }

    @Override
    public void deleteBookByName(String name) {
        findOrThrow(name);
        bookRepository.deleteByName(name);
        log.info("Book deleted: '{}'", name);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BookDTO> getBooks(String query, Pageable pageable) {
        log.debug("Loading books page={} size={} query='{}'",
                pageable.getPageNumber(), pageable.getPageSize(), query);
        Page<Book> page = (query == null || query.isBlank())
                ? bookRepository.findAll(pageable)
                : bookRepository.findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                query.trim(), query.trim(), pageable);
        return page.map(book -> modelMapper.map(book, BookDTO.class));
    }

    private Book findOrThrow(String name) {
        return bookRepository.findByName(name)
                .orElseThrow(() -> {
                    log.warn("Book not found: {}", name);
                    return new NotFoundException("Book not found: " + name);
                });
    }
}
