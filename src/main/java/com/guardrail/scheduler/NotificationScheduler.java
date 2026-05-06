package com.guardrail.scheduler;

import com.guardrail.service.RedisGuardrailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationScheduler {

    private final RedisGuardrailService redisGuardrailService;

    /**
     * Cron Job: Runs every 5 minutes.
     * Aggregates pending notifications and prints a summary.
     */
    @Scheduled(cron = "0 */5 * * * *")
    public void processPendingNotifications() {
        log.info("Starting scheduled notification aggregation...");
        
        Set<String> keys = redisGuardrailService.getAllPendingNotifKeys();
        if (keys == null || keys.isEmpty()) {
            log.debug("No pending notifications to process.");
            return;
        }

        for (String key : keys) {
            String userId = key.split(":")[1].replace("user_", "");
            Long size = redisGuardrailService.getPendingNotifSize(key);
            
            if (size != null && size > 0) {
                // Pop the first bot name for the summary
                Object firstBot = redisGuardrailService.popPendingNotif(key);
                int others = size.intValue() - 1;

                if (others > 0) {
                    log.info("Summarized Push Notification for User {}: Bot {} and {} others interacted with your posts.", 
                            userId, firstBot, others);
                } else {
                    log.info("Summarized Push Notification for User {}: Bot {} interacted with your posts.", 
                            userId, firstBot);
                }
                
                // Clear the rest of the list as processed
                redisGuardrailService.clearPendingNotifs(key);
            }
        }
        
        log.info("Scheduled notification aggregation completed.");
    }
}
