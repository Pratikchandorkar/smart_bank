package com.smartbank.smartbank.sentiment.dto;




import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SentimentRequest(

    @NotBlank(message = "Text is required")
    @Size(max = 10000)
    String text

) {}

