package com.epam.rd.autocode.spring.project.service;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.exception.NotFoundException;
import com.epam.rd.autocode.spring.project.model.Book;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.impl.BookServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BookServiceImplTest {

    @Mock
    BookRepository bookRepository;
    @Spy ModelMapper modelMapper = new ModelMapper();
    @InjectMocks
    BookServiceImpl service;

    private Book book(String name) {
        Book b = new Book();
        b.setName(name);
        b.setGenre("Fantasy");
        b.setPrice(new BigDecimal("10.00"));
        return b;
    }

    private BookDTO dto(String name) {
        BookDTO d = new BookDTO();
        d.setName(name);
        d.setGenre("Fantasy");
        d.setPrice(new BigDecimal("10.00"));
        return d;
    }

    @Test
    void getAllBooks_returnsMappedList() {
        when(bookRepository.findAll()).thenReturn(List.of(book("A"), book("B")));

        List<BookDTO> result = service.getAllBooks();

        assertEquals(2, result.size());
        assertEquals("A", result.get(0).getName());
    }

    @Test
    void getBookByName_found() {
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A")));

        assertEquals("A", service.getBookByName("A").getName());
    }

    @Test
    void getBookByName_notFound_throws() {
        when(bookRepository.findByName("X")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.getBookByName("X"));
    }

    @Test
    void getBooks_noQuery_usesFindAll() {
        Pageable pageable = PageRequest.of(0, 5);
        when(bookRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(book("A")), pageable, 1));

        Page<BookDTO> result = service.getBooks(null, pageable);

        assertEquals(1, result.getTotalElements());
        assertEquals("A", result.getContent().get(0).getName());
    }

    @Test
    void getBooks_blankQuery_usesFindAll() {
        Pageable pageable = PageRequest.of(0, 5);
        when(bookRepository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(), pageable, 0));

        assertTrue(service.getBooks("   ", pageable).isEmpty());
        verify(bookRepository, never())
                .findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(any(), any(), any());
    }

    @Test
    void getBooks_withQuery_searchesByNameOrAuthor() {
        Pageable pageable = PageRequest.of(0, 5);
        when(bookRepository.findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase("whisper", "whisper", pageable))
                .thenReturn(new PageImpl<>(List.of(book("Silent Whispers")), pageable, 1));

        Page<BookDTO> result = service.getBooks("  whisper ", pageable);

        assertEquals("Silent Whispers", result.getContent().get(0).getName());
    }

    @Test
    void addBook_success_savesAndReturns() {
        when(bookRepository.existsByName("A")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookDTO result = service.addBook(dto("A"));

        assertEquals("A", result.getName());
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void addBook_duplicate_throwsAndDoesNotSave() {
        when(bookRepository.existsByName("A")).thenReturn(true);

        assertThrows(AlreadyExistException.class, () -> service.addBook(dto("A")));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBook_sameName_updatesFields() {
        Book existing = book("A");
        when(bookRepository.findByName("A")).thenReturn(Optional.of(existing));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BookDTO changed = dto("A");
        changed.setGenre("Mystery");

        BookDTO result = service.updateBookByName("A", changed);

        System.out.println("entity genre = " + existing.getGenre());
        System.out.println("result genre = " + result.getGenre());

        assertEquals("Mystery", existing.getGenre());
    }

    @Test
    void updateBook_renameToExisting_throws() {
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A")));
        when(bookRepository.existsByName("B")).thenReturn(true);

        assertThrows(AlreadyExistException.class, () -> service.updateBookByName("A", dto("B")));
        verify(bookRepository, never()).save(any());
    }

    @Test
    void updateBook_notFound_throws() {
        when(bookRepository.findByName("X")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.updateBookByName("X", dto("X")));
    }

    @Test
    void updateBook_renameToFreeName_succeeds() {
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A")));
        when(bookRepository.existsByName("B")).thenReturn(false);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        assertEquals("B", service.updateBookByName("A", dto("B")).getName());
    }

    @Test
    void deleteBook_success() {
        when(bookRepository.findByName("A")).thenReturn(Optional.of(book("A")));

        service.deleteBookByName("A");

        verify(bookRepository).deleteByName("A");
    }

    @Test
    void deleteBook_notFound_doesNotDelete() {
        when(bookRepository.findByName("X")).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.deleteBookByName("X"));
        verify(bookRepository, never()).deleteByName(any());
    }
}