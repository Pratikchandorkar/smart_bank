package com.smartbank.smartbank.analytics.controller;



import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.smartbank.smartbank.analytics.dto.OperationalAnalyticsResponse;
import com.smartbank.smartbank.analytics.service.OperationalAnalyticsService;

@RestController
@RequestMapping("/api/v1/analytics")
@RequiredArgsConstructor
public class OperationalAnalyticsController {

    private final OperationalAnalyticsService analyticsService;

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<OperationalAnalyticsResponse> getDashboard() {
        return ResponseEntity.ok(
                analyticsService.getDashboard()
        );
    }
}

