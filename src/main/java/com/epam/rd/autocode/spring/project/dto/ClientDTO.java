package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.validation.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data @NoArgsConstructor @AllArgsConstructor
public class ClientDTO{

    @NotBlank
    @Email
    private String email;

    @StrongPassword
    private String password;

    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    @PositiveOrZero
    private BigDecimal balance;
}
