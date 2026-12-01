package com.epam.rd.autocode.spring.project.view;

import com.epam.rd.autocode.spring.project.validation.StrongPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProfileClientForm {
    @NotBlank
    @Size(min = 2, max = 50)
    private String name;

    @StrongPassword
    private String password;
}
