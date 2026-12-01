package com.epam.rd.autocode.spring.project.dto;

import com.epam.rd.autocode.spring.project.validation.StrongPassword;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data @NoArgsConstructor @AllArgsConstructor
public class EmployeeDTO{

    @NotBlank
    @Email
    private String email;

    @StrongPassword
    private String password;

    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    @Pattern(regexp = "^[0-9+\\-() ]{7,20}$")
    private String phone;

    @Past
    private LocalDate birthDate;
}
