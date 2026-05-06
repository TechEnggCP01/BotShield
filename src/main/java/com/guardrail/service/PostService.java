package com.guardrail.service;

import com.guardrail.dto.PostRequestDTO;
import com.guardrail.entity.Post;
import com.guardrail.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PostService {

    private final PostRepository postRepository;
    private final RedisGuardrailService redisGuardrailService;

    @Transactional
    public Post createPost(PostRequestDTO dto) {
        Post post = Post.builder()
                .authorId(dto.getAuthorId())
                .content(dto.getContent())
                .build();
        
        return postRepository.save(post);
    }

    public void likePost(Long postId, Long userId, boolean isBot) {
        // Human like = +20, Bot like (not specified, but let's assume 0 or 1)
        if (!isBot) {
            redisGuardrailService.updateViralityScore(postId, 20);
        }
    }
}
