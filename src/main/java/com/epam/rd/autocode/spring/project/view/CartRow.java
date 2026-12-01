package com.epam.rd.autocode.spring.project.view;

import com.epam.rd.autocode.spring.project.dto.BookDTO;

import java.math.BigDecimal;

public record CartRow(BookDTO book, int quantity, BigDecimal subtotal) {}