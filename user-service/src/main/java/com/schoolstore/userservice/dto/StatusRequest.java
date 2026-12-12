package com.schoolstore.userservice.dto;

import jakarta.validation.constraints.NotNull;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class StatusRequest {

    @NotNull(message = "Active is required")
    @Schema(example = "false")
    private Boolean active;
}
