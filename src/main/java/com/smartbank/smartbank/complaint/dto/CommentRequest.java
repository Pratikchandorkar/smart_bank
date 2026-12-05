package com.smartbank.smartbank.complaint.dto;




import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequest(

    @NotBlank(message = "Comment cannot be empty")
    @Size(max = 5000)
    String message

) {}

