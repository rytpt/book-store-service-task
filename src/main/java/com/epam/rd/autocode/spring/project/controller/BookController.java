package com.epam.rd.autocode.spring.project.controller;

import com.epam.rd.autocode.spring.project.dto.BookDTO;
import com.epam.rd.autocode.spring.project.model.enums.AgeGroup;
import com.epam.rd.autocode.spring.project.model.enums.Language;
import com.epam.rd.autocode.spring.project.repo.BookRepository;
import com.epam.rd.autocode.spring.project.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    @GetMapping("/new")
    public String newBookForm(Model model) {
        model.addAttribute("book", new BookDTO());
        model.addAttribute("ageGroups", AgeGroup.values());
        model.addAttribute("languages", Language.values());
        model.addAttribute("formAction", "/books/new");
        return "book-form";
    }

    @PostMapping("/new")
    public String createBook(@ModelAttribute("book") BookDTO book) {
        bookService.addBook(book);
        return "redirect:/books";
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
                             @ModelAttribute("book") BookDTO book) {
        bookService.updateBookByName(name, book);
        return "redirect:/books";
    }

    @PostMapping("/{name}/delete")
    public String deleteBook(@PathVariable String name) {
        bookService.deleteBookByName(name);
        return "redirect:/books";
    }

    @GetMapping
    public String getAllBooks(Model model) {
        model.addAttribute("books", bookService.getAllBooks());
        return "books";
    }

    @GetMapping("/{name}")
    public String getBook(@PathVariable String name,Model model) {
        model.addAttribute("book", bookService.getBookByName(name));
        return "book";
    }
}
