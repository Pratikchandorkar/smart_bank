package com.smartbank.smartbank.events.outbox;




import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class OutboxPublisher {

    private final OutboxClaimService claimService;
    private final OutboxDeliveryService deliveryService;
    private final KafkaTemplate<String, String> kafkaTemplate;

    @Scheduled(
        fixedDelayString =
            "${smartbank.events.outbox.publish-delay-ms:1000}"
    )
    public void publishPendingEvents() {
        var events = claimService.claimBatch();

        for (var event : events) {
            try {
                kafkaTemplate.send(
                        event.topic(),
                        event.eventKey(),
                        event.payload()
                ).get(10, TimeUnit.SECONDS);

                deliveryService.markPublished(event.id());

                log.info(
                        "Published outbox event id={} topic={}",
                        event.id(),
                        event.topic()
                );

            } catch (Exception ex) {
                log.error(
                        "Failed to publish outbox event id={} topic={}",
                        event.id(),
                        event.topic(),
                        ex
                );

                try {
                    deliveryService.markFailed(
                            event.id(),
                            event.attempts(),
                            ex
                    );
                } catch (Exception updateException) {
                    // The processing lease allows later recovery.
                    log.error(
                            "Could not update failed outbox event {}",
                            event.id(),
                            updateException
                    );
                }
            }
        }
    }
}
