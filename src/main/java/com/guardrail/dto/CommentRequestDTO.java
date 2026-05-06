package com.guardrail.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommentRequestDTO {
    @NotNull(message = "Author ID is required")
    private Long authorId;

    @NotBlank(message = "Content cannot be empty")
    private String content;

    private Integer parentCommentId; // For depth calculation

    private boolean isBot;
}
