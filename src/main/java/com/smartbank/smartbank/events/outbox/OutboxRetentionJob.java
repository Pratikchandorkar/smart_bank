package com.smartbank.smartbank.events.outbox;




import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxRetentionJob {

    private final OutboxEventRepository repository;

    @Value("${smartbank.maintenance.outbox.retention-days:30}")
    private long retentionDays;

    @Scheduled(
        cron = "${smartbank.maintenance.outbox.cleanup-cron:0 0 2 * * *}"
    )
    @Transactional
    public void removeOldPublishedEvents() {
        LocalDateTime cutoff =
                LocalDateTime.now().minusDays(retentionDays);

        int deleted = repository.deletePublishedBefore(
                OutboxStatus.PUBLISHED,
                cutoff
        );

        log.info(
                "Outbox retention cleanup removed {} published events",
                deleted
        );
    }
}
    

