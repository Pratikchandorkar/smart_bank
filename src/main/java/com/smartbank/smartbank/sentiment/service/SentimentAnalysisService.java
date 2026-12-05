package com.smartbank.smartbank.sentiment.service;

import com.smartbank.smartbank.sentiment.model.SentimentResult;

public interface SentimentAnalysisService {

    SentimentResult analyze(String text);
}
