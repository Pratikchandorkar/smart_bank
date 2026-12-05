package com.smartbank.smartbank.sentiment.service;



import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;

import com.smartbank.smartbank.sentiment.dictionary.BankingSentimentDictionary;
import com.smartbank.smartbank.sentiment.model.SentimentLevel;
import com.smartbank.smartbank.sentiment.model.SentimentResult;
import com.smartbank.smartbank.sentiment.model.SentimentType;

import java.util.*;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class LocalSentimentAnalysisService
        implements SentimentAnalysisService {

    private static final Pattern TOKEN_PATTERN =
        Pattern.compile("[a-z']+");

    private final BankingSentimentDictionary dictionary;

    @Override
    public SentimentResult analyze(String text) {

        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException(
                "Text cannot be empty"
            );
        }

        if (text.length() > 10000) {
            throw new IllegalArgumentException(
                "Text exceeds the maximum analysis length"
            );
        }

        List<String> tokens = tokenize(text);

        Map<String, Double> positiveWords =
            dictionary.positiveWords();

        Map<String, Double> negativeWords =
            dictionary.negativeWords();

        Set<String> urgencyWords =
            dictionary.urgencyWords();

        Set<String> negations =
            dictionary.negationWords();

        Set<String> intensifiers =
            dictionary.intensifierWords();

        List<String> positiveDetected = new ArrayList<>();
        List<String> negativeDetected = new ArrayList<>();
        List<String> urgencyDetected = new ArrayList<>();

        double positiveScore = 0;
        double negativeScore = 0;

        for (int i = 0; i < tokens.size(); i++) {

            String word = tokens.get(i);

            boolean negated = hasNegation(
                tokens,
                i,
                negations
            );

            double multiplier = hasIntensifier(
                tokens,
                i,
                intensifiers
            ) ? 1.5 : 1.0;

            if (urgencyWords.contains(word)) {
                urgencyDetected.add(word);
            }

            if (positiveWords.containsKey(word)) {

                double weight =
                    positiveWords.get(word) * multiplier;

                if (negated) {
                    negativeScore += weight;
                    negativeDetected.add(word);
                } else {
                    positiveScore += weight;
                    positiveDetected.add(word);
                }
            }

            if (negativeWords.containsKey(word)) {

                double weight =
                    negativeWords.get(word) * multiplier;

                if (negated) {
                    positiveScore += weight;
                    positiveDetected.add(word);
                } else {
                    negativeScore += weight;
                    negativeDetected.add(word);
                }
            }
        }

        double rawScore =
            positiveScore - negativeScore;

        double score = normalizeScore(
            rawScore,
            positiveScore + negativeScore
        );

        SentimentType sentiment =
            determineSentiment(score);

        boolean urgent = !urgencyDetected.isEmpty();

        boolean dissatisfaction =
            sentiment == SentimentType.NEGATIVE;

        SentimentLevel level = determineLevel(
            score,
            urgent,
            dissatisfaction
        );

        double confidence = calculateConfidence(
            positiveScore,
            negativeScore,
            tokens.size()
        );

        return SentimentResult.builder()
            .sentiment(sentiment)
            .level(level)
            .score(score)
            .confidence(confidence)
            .urgent(urgent)
            .dissatisfactionDetected(dissatisfaction)
            .detectedPositiveKeywords(
                positiveDetected.stream().distinct().toList()
            )
            .detectedNegativeKeywords(
                negativeDetected.stream().distinct().toList()
            )
            .detectedUrgencyKeywords(
                urgencyDetected.stream().distinct().toList()
            )
            .explanation(
                generateExplanation(
                    sentiment,
                    level,
                    urgent
                )
            )
            .build();
    }

    private List<String> tokenize(String text) {

        return TOKEN_PATTERN
            .matcher(text.toLowerCase(Locale.ROOT))
            .results()
            .map(match -> match.group())
            .toList();
    }

    private boolean hasNegation(
        List<String> tokens,
        int currentIndex,
        Set<String> negations
    ) {

        int start = Math.max(0, currentIndex - 3);

        for (int i = start; i < currentIndex; i++) {

            if (negations.contains(tokens.get(i))) {
                return true;
            }
        }

        return false;
    }

    private boolean hasIntensifier(
        List<String> tokens,
        int currentIndex,
        Set<String> intensifiers
    ) {

        if (currentIndex == 0) {
            return false;
        }

        return intensifiers.contains(
            tokens.get(currentIndex - 1)
        );
    }

    private double normalizeScore(
        double rawScore,
        double totalWeight
    ) {

        if (totalWeight == 0) {
            return 0;
        }

        double normalized =
            (rawScore / (totalWeight + 1.0)) * 100;

        return Math.round(normalized * 100.0) / 100.0;
    }

    private SentimentType determineSentiment(double score) {

        if (score <= -15) {
            return SentimentType.NEGATIVE;
        }

        if (score >= 15) {
            return SentimentType.POSITIVE;
        }

        return SentimentType.NEUTRAL;
    }

    private SentimentLevel determineLevel(
        double score,
        boolean urgent,
        boolean dissatisfaction
    ) {

        if (urgent && dissatisfaction) {
            return SentimentLevel.CRITICAL;
        }

        if (Math.abs(score) >= 65) {
            return SentimentLevel.HIGH;
        }

        if (Math.abs(score) >= 30) {
            return SentimentLevel.MEDIUM;
        }

        return SentimentLevel.LOW;
    }

    private double calculateConfidence(
        double positive,
        double negative,
        int tokenCount
    ) {

        double total = positive + negative;

        if (total == 0 || tokenCount == 0) {
            return 0;
        }

        double evidence = Math.min(1.0, total / 8.0);

        double dominance =
            Math.abs(positive - negative) / total;

        double confidence =
            0.5 + (0.4 * dominance * evidence);

        return Math.round(confidence * 100.0) / 100.0;
    }

    private String generateExplanation(
        SentimentType sentiment,
        SentimentLevel level,
        boolean urgent
    ) {

        if (urgent && sentiment == SentimentType.NEGATIVE) {
            return "Strong dissatisfaction with urgent banking indicators detected.";
        }

        return switch (sentiment) {

            case POSITIVE ->
                "Customer expresses positive banking experience.";

            case NEGATIVE ->
                "Customer expresses dissatisfaction with banking services.";

            case NEUTRAL ->
                "No strong positive or negative sentiment detected.";
        };
    }
}
