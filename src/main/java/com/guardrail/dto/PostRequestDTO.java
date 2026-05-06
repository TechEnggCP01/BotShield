package com.guardrail.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostRequestDTO {
    @NotNull(message = "Author ID is required")
    private Long authorId;

    @NotBlank(message = "Content cannot be empty")
    private String content;

    private boolean isBot;
}
