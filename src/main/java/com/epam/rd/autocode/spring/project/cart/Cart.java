package com.epam.rd.autocode.spring.project.cart;

import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@SessionScope
public class Cart {

    private final Map<String, Integer> items = new LinkedHashMap<>();   // назва книги → кількість

    public void add(String bookName, int quantity) {
        items.merge(bookName, quantity, Integer::sum);   // якщо книга вже є, кількості додаються
    }

    public void remove(String bookName) {
        items.remove(bookName);
    }

    public void clear() {
        items.clear();
    }

    public Map<String, Integer> getItems() {
        return Collections.unmodifiableMap(items);
    }
}