package com.epam.rd.autocode.spring.project.view;

import com.epam.rd.autocode.spring.project.dto.OrderDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderView {
    private Long id;
    private OrderDTO order;
}
