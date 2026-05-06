package com.guardrail.service;

import com.guardrail.dto.CommentRequestDTO;
import com.guardrail.entity.Bot;
import com.guardrail.entity.Comment;
import com.guardrail.entity.Post;
import com.guardrail.exception.BusinessException;
import com.guardrail.repository.BotRepository;
import com.guardrail.repository.CommentRepository;
import com.guardrail.repository.PostRepository;
import com.guardrail.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final PostRepository postRepository;
    private final BotRepository botRepository;
    private final UserRepository userRepository;
    private final RedisGuardrailService redisGuardrailService;

    @Transactional
    public Comment addComment(Long postId, CommentRequestDTO dto) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new BusinessException("Post not found"));

        int depth = 0;
        if (dto.getParentCommentId() != null) {
            Comment parent = commentRepository.findById(Long.valueOf(dto.getParentCommentId()))
                    .orElseThrow(() -> new BusinessException("Parent comment not found"));
            depth = parent.getDepthLevel() + 1;
        }

        // 1. Vertical Cap: Depth cannot exceed 20
        if (depth > 20) {
            throw new BusinessException("Comment depth limit exceeded (max 20)");
        }

        if (dto.isBot()) {
            // 2. Horizontal Cap: Max 100 bot replies per post
            redisGuardrailService.validateBotLimit(postId);

            // 3. Cooldown & Notification logic
            // We need the human author of the post to apply cooldown/notif
            Long humanId = post.getAuthorId(); // Assuming post author is target
            
            // Check if post author is actually a human (in a real system we'd verify this)
            if (userRepository.existsById(humanId)) {
                redisGuardrailService.validateBotCooldown(dto.getAuthorId(), humanId);
                
                // Trigger notification logic
                Bot bot = botRepository.findById(dto.getAuthorId()).orElse(null);
                String botName = (bot != null) ? bot.getName() : "Unknown Bot";
                redisGuardrailService.handleNotification(humanId, botName);
            }

            // Update Virality: Bot reply = +1
            redisGuardrailService.updateViralityScore(postId, 1);
        } else {
            // Human comment = +50
            redisGuardrailService.updateViralityScore(postId, 50);
        }

        Comment comment = Comment.builder()
                .postId(postId)
                .authorId(dto.getAuthorId())
                .content(dto.getContent())
                .depthLevel(depth)
                .build();

        return commentRepository.save(comment);
    }
}
