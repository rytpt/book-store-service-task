package com.epam.rd.autocode.spring.project.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "EMPLOYEES")
@Getter @Setter @NoArgsConstructor
public class Employee extends User{
    private String phone;
    private LocalDate birthDate;

    public Employee(Long id, String email, String password, String name,
                    String phone, LocalDate birthDate) {
        super(id, email, password, name);
        this.phone = phone;
        this.birthDate = birthDate;
    }
}
