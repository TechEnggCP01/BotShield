package com.guardrail.controller;

import com.guardrail.dto.CommentRequestDTO;
import com.guardrail.entity.Comment;
import com.guardrail.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping("/{id}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequestDTO dto) {
        return ResponseEntity.ok(commentService.addComment(id, dto));
    }
}
