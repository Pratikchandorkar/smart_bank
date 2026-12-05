package com.smartbank.smartbank.complaint.dto;



import com.smartbank.smartbank.complaint.entity.ComplaintStatus;

import jakarta.validation.constraints.NotNull;

public record ComplaintStatusRequest(

    @NotNull
    ComplaintStatus status

) {}
