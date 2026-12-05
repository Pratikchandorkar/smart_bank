package com.smartbank.smartbank.sentiment.dictionary;



import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class BankingSentimentDictionary {

    public Map<String, Double> positiveWords() {

        return Map.ofEntries(

            Map.entry("resolved", 3.0),
            Map.entry("refunded", 3.0),
            Map.entry("reversed", 2.5),
            Map.entry("satisfied", 3.0),
            Map.entry("excellent", 3.0),
            Map.entry("helpful", 2.5),
            Map.entry("appreciate", 2.0),
            Map.entry("thankful", 2.0),
            Map.entry("quickly", 1.5),
            Map.entry("successful", 2.0),
            Map.entry("secure", 1.5),
            Map.entry("good", 1.0),
            Map.entry("happy", 2.0),
            Map.entry("supportive", 2.0)
        );
    }

    public Map<String, Double> negativeWords() {

        return Map.ofEntries(

            Map.entry("fraud", 4.0),
            Map.entry("unauthorized", 4.0),
            Map.entry("stolen", 4.0),
            Map.entry("scammed", 4.0),
            Map.entry("cheated", 3.5),
            Map.entry("deducted", 2.5),
            Map.entry("failed", 2.5),
            Map.entry("failure", 2.5),
            Map.entry("delay", 2.0),
            Map.entry("delayed", 2.0),
            Map.entry("angry", 3.0),
            Map.entry("frustrated", 3.0),
            Map.entry("disappointed", 3.0),
            Map.entry("unhappy", 2.5),
            Map.entry("useless", 3.0),
            Map.entry("ignored", 3.0),
            Map.entry("unresolved", 3.0),
            Map.entry("complaint", 1.0),
            Map.entry("problem", 1.5),
            Map.entry("issue", 1.0),
            Map.entry("worried", 2.0),
            Map.entry("terrible", 3.0),
            Map.entry("poor", 2.0),
            Map.entry("incorrect", 2.0),
            Map.entry("missing", 2.0)
        );
    }

    public Set<String> urgencyWords() {

        return Set.of(
            "urgent",
            "immediately",
            "emergency",
            "critical",
            "asap",
            "fraud",
            "stolen",
            "unauthorized",
            "scammed",
            "blocked"
        );
    }

    public Set<String> negationWords() {

        return Set.of(
            "not",
            "never",
            "no",
            "without",
            "isn't",
            "wasn't",
            "don't",
            "didn't",
            "cannot",
            "can't"
        );
    }

    public Set<String> intensifierWords() {

        return Set.of(
            "very",
            "extremely",
            "highly",
            "really",
            "completely",
            "absolutely"
        );
    }
}
