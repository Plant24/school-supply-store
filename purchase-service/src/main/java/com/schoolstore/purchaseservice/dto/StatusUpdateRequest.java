package com.schoolstore.purchaseservice.dto;

import com.schoolstore.purchaseservice.entity.PurchaseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusUpdateRequest {

    @NotNull(message = "Status is required")
    @Schema(example = "PAID")
    private PurchaseStatus status;
}
