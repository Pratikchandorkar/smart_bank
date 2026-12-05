package com.smartbank.smartbank.complaint.repository;






import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.data.jpa.repository.JpaRepository;

import com.smartbank.smartbank.complaint.entity.Complaint;
import com.smartbank.smartbank.complaint.entity.ComplaintStatus;

import java.util.Optional;
import java.util.UUID;

public interface ComplaintRepository
        extends JpaRepository<Complaint, UUID> {

    Optional<Complaint> findByReferenceNumber(String referenceNumber);

    Page<Complaint> findByCustomerEmail(
        String email,
        Pageable pageable
    );

    Page<Complaint> findByAssignedAgentEmail(
        String email,
        Pageable pageable
    );

    Page<Complaint> findByStatus(
        ComplaintStatus status,
        Pageable pageable
    );

    boolean existsByReferenceNumber(String referenceNumber);


long countByStatus(
        ComplaintStatus status
);

}
