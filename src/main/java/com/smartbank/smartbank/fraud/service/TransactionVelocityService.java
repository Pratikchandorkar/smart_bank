package com.smartbank.smartbank.fraud.service;




import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class TransactionVelocityService {

    private final StringRedisTemplate redisTemplate;

    @Value("${smartbank.fraud.velocity-window-minutes:5}")
    private long windowMinutes;

    public long recordAndGetCount(UUID customerId) {
        String key = "fraud:velocity:" + customerId;

        try {
            Long count = redisTemplate.opsForValue().increment(key);

            if (count != null && count == 1L) {
                redisTemplate.expire(
                        key,
                        Duration.ofMinutes(windowMinutes)
                );
            }

            return count == null ? 0 : count;

        } catch (DataAccessException ex) {
            // Keep transaction simulation available if Redis is down.
            // Velocity risk is unavailable for this assessment.
            log.warn(
                    "Redis velocity check unavailable for customer {}",
                    customerId,
                    ex
            );
            return 0;
        }
    }
}

