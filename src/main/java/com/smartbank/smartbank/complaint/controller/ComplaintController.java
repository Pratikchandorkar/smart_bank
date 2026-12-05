package com.smartbank.smartbank.complaint.controller;



import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

import com.smartbank.smartbank.complaint.dto.AssignComplaintRequest;
import com.smartbank.smartbank.complaint.dto.CommentRequest;
import com.smartbank.smartbank.complaint.dto.CommentResponse;
import com.smartbank.smartbank.complaint.dto.ComplaintRequest;
import com.smartbank.smartbank.complaint.dto.ComplaintResponse;
import com.smartbank.smartbank.complaint.dto.ComplaintStatusRequest;
import com.smartbank.smartbank.complaint.service.ComplaintService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/complaints")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    // CUSTOMER: Register a complaint

    @PostMapping
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ComplaintResponse> createComplaint(
        @Valid @RequestBody ComplaintRequest request,
        Authentication authentication
    ) {

        ComplaintResponse response =
            complaintService.createComplaint(
                request,
                authentication.getName()
            );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    // CUSTOMER: View personal complaint history

    @GetMapping("/my")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Page<ComplaintResponse>> getMyComplaints(
        Pageable pageable,
        Authentication authentication
    ) {

        return ResponseEntity.ok(
            complaintService.getMyComplaints(
                authentication.getName(),
                pageable
            )
        );
    }

    // SUPPORT_AGENT: View assigned complaints

    @GetMapping("/assigned")
    @PreAuthorize("hasRole('SUPPORT_AGENT')")
    public ResponseEntity<Page<ComplaintResponse>> getAssignedComplaints(
        Pageable pageable,
        Authentication authentication
    ) {

        return ResponseEntity.ok(
            complaintService.getAssignedComplaints(
                authentication.getName(),
                pageable
            )
        );
    }

    // MANAGER / ADMIN: View all complaints

    @GetMapping
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<Page<ComplaintResponse>> getAllComplaints(
        Pageable pageable
    ) {

        return ResponseEntity.ok(
            complaintService.getAllComplaints(pageable)
        );
    }

    // Authorized user: View a particular complaint

    @GetMapping("/{complaintId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','SUPPORT_AGENT','MANAGER','ADMIN')")
    public ResponseEntity<ComplaintResponse> getComplaint(
        @PathVariable UUID complaintId,
        Authentication authentication
    ) {

        return ResponseEntity.ok(
            complaintService.getComplaint(
                complaintId,
                authentication.getName()
            )
        );
    }

    // MANAGER / ADMIN: Assign complaint

    @PostMapping("/{complaintId}/assign")
    @PreAuthorize("hasAnyRole('MANAGER','ADMIN')")
    public ResponseEntity<ComplaintResponse> assignComplaint(
        @PathVariable UUID complaintId,
        @Valid @RequestBody AssignComplaintRequest request,
        Authentication authentication
    ) {

        return ResponseEntity.ok(
            complaintService.assignComplaint(
                complaintId,
                request.agentId(),
                authentication.getName()
            )
        );
    }

    // SUPPORT_AGENT / MANAGER / ADMIN: Update status

    @PatchMapping("/{complaintId}/status")
    @PreAuthorize("hasAnyRole('SUPPORT_AGENT','MANAGER','ADMIN')")
    public ResponseEntity<ComplaintResponse> updateStatus(
        @PathVariable UUID complaintId,
        @Valid @RequestBody ComplaintStatusRequest request,
        Authentication authentication
    ) {

        return ResponseEntity.ok(
            complaintService.updateStatus(
                complaintId,
                request.status(),
                authentication.getName()
            )
        );
    }

    // Authorized user: Add conversation message

    @PostMapping("/{complaintId}/comments")
    @PreAuthorize("hasAnyRole('CUSTOMER','SUPPORT_AGENT','MANAGER','ADMIN')")
    public ResponseEntity<CommentResponse> addComment(
        @PathVariable UUID complaintId,
        @Valid @RequestBody CommentRequest request,
        Authentication authentication
    ) {

        CommentResponse response =
            complaintService.addComment(
                complaintId,
                request.message(),
                authentication.getName()
            );

        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(response);
    }

    // Authorized user: View conversation history

    @GetMapping("/{complaintId}/comments")
    @PreAuthorize("hasAnyRole('CUSTOMER','SUPPORT_AGENT','MANAGER','ADMIN')")
    public ResponseEntity<List<CommentResponse>> getComments(
        @PathVariable UUID complaintId,
        Authentication authentication
    ) {

        return ResponseEntity.ok(
            complaintService.getComments(
                complaintId,
                authentication.getName()
            )
        );
    }
}
