package com.smartbank.smartbank.sentiment.controller;



import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;

import org.springframework.web.bind.annotation.*;

import com.smartbank.smartbank.sentiment.dto.SentimentRequest;
import com.smartbank.smartbank.sentiment.dto.SentimentResponse;
import com.smartbank.smartbank.sentiment.dto.SentimentStatisticsResponse;
import com.smartbank.smartbank.sentiment.model.SentimentResult;
import com.smartbank.smartbank.sentiment.service.SentimentAnalysisService;
import com.smartbank.smartbank.sentiment.service.SentimentAnalyticsService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/sentiment")
@RequiredArgsConstructor
public class SentimentController {

    private final SentimentAnalysisService analysisService;

    private final SentimentAnalyticsService analyticsService;

    @PostMapping("/analyze")
    @PreAuthorize(
        "hasAnyRole('SUPPORT_AGENT','FRAUD_ANALYST','MANAGER','ADMIN')"
    )
    public ResponseEntity<SentimentResponse> analyze(
        @Valid @RequestBody SentimentRequest request
    ) {

        SentimentResult result =
            analysisService.analyze(request.text());

        SentimentResponse response = new SentimentResponse(
            result.getSentiment(),
            result.getLevel(),
            result.getScore(),
            result.getConfidence(),
            result.isUrgent(),
            result.isDissatisfactionDetected(),
            result.getDetectedPositiveKeywords(),
            result.getDetectedNegativeKeywords(),
            result.getDetectedUrgencyKeywords(),
            result.getExplanation()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<SentimentStatisticsResponse>
            getStatistics() {

        return ResponseEntity.ok(
            analyticsService.getStatistics()
        );
    }
}
