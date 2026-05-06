package com.guardrail.controller;

import com.guardrail.dto.PostRequestDTO;
import com.guardrail.entity.Post;
import com.guardrail.service.PostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<Post> createPost(@Valid @RequestBody PostRequestDTO dto) {
        return ResponseEntity.ok(postService.createPost(dto));
    }

    @PostMapping("/{id}/like")
    public ResponseEntity<String> likePost(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestParam(defaultValue = "false") boolean isBot) {
        postService.likePost(id, userId, isBot);
        return ResponseEntity.ok("Post liked successfully");
    }
}
