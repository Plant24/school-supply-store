package com.schoolstore.purchaseservice.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class PurchaseRequest {

    @NotEmpty(message = "A purchase must have at least one item")
    private List<@Valid ItemRequest> items;
}
