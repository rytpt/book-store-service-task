package com.epam.rd.autocode.spring.project.service.impl;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final ModelMapper modelMapper;

    @Override
    @Transactional(readOnly = true)
    public List<BookDTO> getAllBooks() {
        return bookRepository.findAll().stream()
                .map(book -> modelMapper.map(book, BookDTO.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BookDTO getBookByName(String name) {
        return modelMapper.map(findOrThrow(name), BookDTO.class);
    }

    @Override
    public BookDTO addBook(BookDTO dto) {
        if (bookRepository.existsByName(dto.getName())) {
            throw new AlreadyExistException("Book already exists: " + dto.getName());
        }
        Book saved = bookRepository.save(modelMapper.map(dto, Book.class));
        return modelMapper.map(saved, BookDTO.class);
    }

    @Override
    public BookDTO updateBookByName(String name, BookDTO dto) {
        Book book = findOrThrow(name);
        if (!name.equals(dto.getName()) && bookRepository.existsByName(dto.getName())) {
            throw new AlreadyExistException("Book already exists: " + dto.getName());
        }
        modelMapper.map(dto, book);
        return modelMapper.map(bookRepository.save(book), BookDTO.class);
    }

    @Override
    public void deleteBookByName(String name) {
        findOrThrow(name);
        bookRepository.deleteByName(name);
    }

    private Book findOrThrow(String name) {
        return bookRepository.findByName(name)
                .orElseThrow(() -> new NotFoundException("Book not found: " + name));
    }
}
