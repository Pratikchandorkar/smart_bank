package com.smartbank.smartbank.complaint.dto;



import com.smartbank.smartbank.complaint.entity.ComplaintCategory;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ComplaintRequest(

    @NotNull(message = "Complaint category is required")
    ComplaintCategory category,

    @NotBlank(message = "Subject is required")
    @Size(min = 5, max = 200)
    String subject,

    @NotBlank(message = "Description is required")
    @Size(min = 20, max = 5000)
    String description

) {}
