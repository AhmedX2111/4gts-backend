package com.nis._gtsbackend.scheduler;

import com.nis._gtsbackend.service.PortingRequestService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;

/**
 * Periodically cancels pending porting requests that exceed the configured donor response timeout.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PortingTimeoutJob {

    private final PortingRequestService portingRequestService;

    @Value("${app.porting.timeout-minutes:2}")
    private long timeoutMinutes;

    @Scheduled(fixedRateString = "${app.porting.timeout-check-interval-ms:15000}")
    public void cancelExpiredPendingRequests() {
        int canceledCount = portingRequestService.cancelExpiredRequests(Duration.ofMinutes(timeoutMinutes));
        if (canceledCount > 0) {
            log.info("Canceled {} expired pending porting request(s) older than {} minute(s)",
                    canceledCount, timeoutMinutes);
        }
    }
}
