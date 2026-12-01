package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.exception.AlreadyExistException;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;
    private static final Set<String> SORTABLE = Set.of("name", "author", "genre", "price");

    @GetMapping("/new")
    public String newBookForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("languages", Language.values());
        model.addAttribute("formAction", "/books/new");
        return "book-form";
    }

    @PostMapping("/new")
    public String createBook(@Valid @ModelAttribute("book") BookDTO book,
                             BindingResult result, Model model) {
        if (!result.hasErrors()) {
            try {
                bookService.addBook(book);
                return "redirect:/books";
            } catch (AlreadyExistException ex) {
                result.rejectValue("name", "validation.exists", ex.getMessage());
            }
        }
        fillBookForm(model, "/books/new");
        return "book-form";
    }

    @GetMapping("/{name}/edit")
    public String editBookForm(@PathVariable String name, Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("languages", Language.values());
        model.addAttribute("formAction", "/books/" + name + "/edit");
        return "book-form";
    }

    @PostMapping("/{name}/edit")
    public String updateBook(@PathVariable String name,
                             @Valid @ModelAttribute("book") BookDTO book,
                             BindingResult result, Model model) {
        if (!result.hasErrors()) {
            try {
                bookService.updateBookByName(name, book);
                return "redirect:/books";
            } catch (AlreadyExistException ex) {
                result.rejectValue("name", "validation.exists", ex.getMessage());
            }
        }
        fillBookForm(model, "/books/" + name + "/edit");
        return "book-form";
    }

    @PostMapping("/{name}/delete")
    public String deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return "redirect:/books";
    }

    @GetMapping
    public String getBooks(@RequestParam(defaultValue = "0") int page,
                           @RequestParam(defaultValue = "5") int size,
                           @RequestParam(defaultValue = "name") String sort,
                           @RequestParam(defaultValue = "asc") String dir,
                           @RequestParam(required = false) String q,
                           Model model) {
        if (!SORTABLE.contains(sort)) {
            sort = "name";                        // білий список: не довіряємо введенню
        }
        size = Math.min(Math.max(size, 1), 50);   // розумні межі
        page = Math.max(page, 0);

        Sort.Direction direction = "desc".equalsIgnoreCase(dir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sort));

        model.addAttribute("books", bookService.getBooks(q, pageable));
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", direction.name().toLowerCase());
        return "books";
    }

    @GetMapping("/{name}")
    public String getBook(@PathVariable String name,Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "book";
    }

    private void fillBookForm(Model model, String action) {
        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("languages", Language.values());
        model.addAttribute("formAction", action);
    }
}
