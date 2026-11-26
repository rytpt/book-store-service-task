package com.epam.rd.autocode.spring.project.dto;

import java.math.BigDecimal;

public record CartRow(BookDTO book, int quantity, BigDecimal subtotal) {}