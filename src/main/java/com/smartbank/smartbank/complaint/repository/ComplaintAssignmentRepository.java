package com.smartbank.smartbank.complaint.repository;



import org.springframework.data.jpa.repository.JpaRepository;

import com.smartbank.smartbank.complaint.entity.ComplaintAssignment;

import java.util.List;
import java.util.UUID;

public interface ComplaintAssignmentRepository
        extends JpaRepository<ComplaintAssignment, UUID> {

    List<ComplaintAssignment> findByComplaintIdOrderByAssignedAtAsc(
        UUID complaintId
    );
}
