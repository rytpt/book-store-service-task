package com.epam.rd.autocode.spring.project.exception;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.ui.Model;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Locale;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

    private final MessageSource messages;

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFound(NotFoundException ex, Model model,
                                 HttpServletResponse response, Locale locale) {
        log.warn("Not found: {}", ex.getMessage());
        return render(HttpStatus.NOT_FOUND, "error.notFound", model, response, locale);
    }

    @ExceptionHandler(AlreadyExistException.class)
    public String handleAlreadyExists(AlreadyExistException ex, Model model,
                                      HttpServletResponse response, Locale locale) {
        log.warn("Conflict: {}", ex.getMessage());
        return render(HttpStatus.CONFLICT, "error.alreadyExists", model, response, locale);
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public String handleFunds(InsufficientFundsException ex, Model model,
                              HttpServletResponse response, Locale locale) {
        log.warn("Insufficient funds: {}", ex.getMessage());
        return render(HttpStatus.BAD_REQUEST, "error.insufficientFunds", model, response, locale);
    }

    @ExceptionHandler(OrderException.class)
    public String handleOrder(OrderException ex, Model model,
                              HttpServletResponse response, Locale locale) {
        log.warn("Order error: {}", ex.getMessage());
        return render(HttpStatus.BAD_REQUEST, ex.getMessage(), model, response, locale);  // повідомлення = ключ
    }

    @ExceptionHandler(AccessDeniedException.class)
    public String handleAccessDenied(AccessDeniedException ex, Model model,
                                     HttpServletResponse response, Locale locale) {
        log.warn("Access denied: {}", ex.getMessage());
        return render(HttpStatus.FORBIDDEN, "error.forbidden", model, response, locale);
    }

    @ExceptionHandler(Exception.class)
    public String handleOther(Exception ex, Model model,
                              HttpServletResponse response, Locale locale) {
        if (ex instanceof ErrorResponse er) {
            HttpStatus status = HttpStatus.valueOf(er.getStatusCode().value());
            log.warn("Web error {}: {}", status.value(), ex.getMessage());
            return render(status, null, model, response, locale);   // текст підбере error.html за кодом
        }
        log.error("Unexpected error", ex);
        return render(HttpStatus.INTERNAL_SERVER_ERROR, null, model, response, locale);
    }

    private String render(HttpStatus status, String key, Model model,
                          HttpServletResponse response, Locale locale) {
        response.setStatus(status.value());
        model.addAttribute("status", status.value());
        model.addAttribute("message",
                key == null ? null : messages.getMessage(key, null, key, locale));
        return "error";
    }
}
