package com.schoolstore.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {

    @NotBlank(message = "Full name is required")
    @Schema(example = "Ahmed Ali")
    private String fullName;

    @Schema(example = "01001234567")
    private String phone;
}
