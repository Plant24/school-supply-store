package com.schoolstore.purchaseservice.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProductDto {

    private Long id;
    private String name;
    private double price;
    private int stock;
}
