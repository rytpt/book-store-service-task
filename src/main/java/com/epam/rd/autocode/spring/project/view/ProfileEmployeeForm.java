package com.epam.rd.autocode.spring.project.view;

import com.epam.rd.autocode.spring.project.validation.StrongPassword;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileEmployeeForm {
    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    @StrongPassword
    private String password;

    @NotBlank
    @Pattern(regexp = "^[0-9+\\-() ]{7,20}$")
    private String phone;

    @NotNull
    @Past
    private LocalDate birthDate;
}