package com.guardrail.service;

import com.guardrail.exception.RateLimitException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisGuardrailService {

    private final RedisTemplate<String, Object> redisTemplate;

    // Keys
    private static final String BOT_COUNT_KEY = "post:%d:bot_count";
    private static final String VIRALITY_SCORE_KEY = "post:%d:virality_score";
    private static final String COOLDOWN_KEY = "cooldown:bot_%d:human_%d";
    private static final String NOTIF_COOLDOWN_KEY = "notification_cooldown:user_%d";
    private static final String PENDING_NOTIFS_KEY = "pending_notifs:user_%d";

    /**
     * Atomic Horizontal Cap: Max 100 bot replies per post.
     */
    public void validateBotLimit(Long postId) {
        String key = String.format(BOT_COUNT_KEY, postId);
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count > 100) {
            log.warn("Bot limit exceeded for post {}. Current count: {}", postId, count);
            throw new RateLimitException("Post has reached maximum allowed bot replies (100)");
        }
    }

    /**
     * Atomic Cooldown Cap: Bot interacts with same human once every 10 mins.
     */
    public void validateBotCooldown(Long botId, Long humanId) {
        String key = String.format(COOLDOWN_KEY, botId, humanId);
        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, "locked", Duration.ofMinutes(10));
        if (Boolean.FALSE.equals(success)) {
            log.warn("Bot {} is in cooldown for human {}", botId, humanId);
            throw new RateLimitException("Bot is in cooldown for this human (10 min)");
        }
    }

    /**
     * Atomic Virality Score Update
     */
    public void updateViralityScore(Long postId, long scoreDelta) {
        String key = String.format(VIRALITY_SCORE_KEY, postId);
        redisTemplate.opsForValue().increment(key, scoreDelta);
    }

    /**
     * Notification Logic: Check cooldown and queue if necessary.
     */
    public void handleNotification(Long humanId, String botName) {
        String cooldownKey = String.format(NOTIF_COOLDOWN_KEY, humanId);
        Boolean inCooldown = redisTemplate.hasKey(cooldownKey);

        if (Boolean.TRUE.equals(inCooldown)) {
            String pendingKey = String.format(PENDING_NOTIFS_KEY, humanId);
            redisTemplate.opsForList().leftPush(pendingKey, botName);
            log.debug("Notification for user {} queued. Bot: {}", humanId, botName);
        } else {
            log.info("Push Notification Sent to User {}: Bot {} interacted with your content", humanId, botName);
            redisTemplate.opsForValue().set(cooldownKey, "active", Duration.ofMinutes(15));
        }
    }

    /**
     * Helper for Scheduler to find all pending notification keys
     */
    public Set<String> getAllPendingNotifKeys() {
        return redisTemplate.keys("pending_notifs:user_*");
    }

    public void clearPendingNotifs(String key) {
        redisTemplate.delete(key);
    }

    public Object popPendingNotif(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }
    
    public Long getPendingNotifSize(String key) {
        return redisTemplate.opsForList().size(key);
    }
}
