package com.smartbank.smartbank.complaint.service;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartbank.smartbank.auth.entity.Role;
import com.smartbank.smartbank.auth.entity.User;
import com.smartbank.smartbank.auth.repository.UserRepository;
import com.smartbank.smartbank.common.exception.ComplaintAccessDeniedException;
import com.smartbank.smartbank.common.exception.ResourceNotFoundException;
import com.smartbank.smartbank.complaint.document.ComplaintComment;
import com.smartbank.smartbank.complaint.dto.CommentResponse;
import com.smartbank.smartbank.complaint.dto.ComplaintRequest;
import com.smartbank.smartbank.complaint.dto.ComplaintResponse;
import com.smartbank.smartbank.complaint.entity.Complaint;
import com.smartbank.smartbank.complaint.entity.ComplaintAssignment;
import com.smartbank.smartbank.complaint.entity.ComplaintCategory;
import com.smartbank.smartbank.complaint.entity.ComplaintPriority;
import com.smartbank.smartbank.complaint.entity.ComplaintStatus;
import com.smartbank.smartbank.complaint.repository.ComplaintAssignmentRepository;
import com.smartbank.smartbank.complaint.repository.ComplaintRepository;
import com.smartbank.smartbank.events.outbox.OutboxService;
import com.smartbank.smartbank.events.payload.ComplaintCreatedEvent;
import com.smartbank.smartbank.sentiment.service.SentimentPersistenceService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ComplaintService {

        private final ComplaintRepository complaintRepository;

        private final ComplaintAssignmentRepository assignmentRepository;

        private final UserRepository userRepository;

        private final ComplaintConversationService conversationService;
        private final SentimentPersistenceService sentimentPersistenceService;

        private final OutboxService outboxService;

        @Value("${smartbank.complaint.default-sla-hours:48}")
        private long defaultSlaHours;

        @Transactional
        public ComplaintResponse createComplaint(
                        ComplaintRequest request,
                        String customerEmail) {

                User customer = getUser(customerEmail);

                String referenceNumber = generateReferenceNumber();

                Complaint complaint = Complaint.builder()
                                .referenceNumber(referenceNumber)
                                .customer(customer)
                                .category(request.category())
                                .priority(determinePriority(request.category()))
                                .status(ComplaintStatus.OPEN)
                                .subject(request.subject().trim())
                                .description(request.description().trim())
                                .slaDeadline(
                                                LocalDateTime.now().plusHours(defaultSlaHours))
                                .build();

                Complaint saved = complaintRepository.save(complaint);
                outboxService.addEvent(
                                "COMPLAINT",
                                saved.getId().toString(),
                                "ComplaintCreated",
                                "smartbank.complaint.created",
                                new ComplaintCreatedEvent(
                                                UUID.randomUUID(),
                                                saved.getId(),
                                                saved.getReferenceNumber(),
                                                saved.getCustomer().getId(),
                                                saved.getCategory().name(),
                                                saved.getPriority().name(),
                                                saved.getStatus().name(),
                                                saved.getCreatedAt()));

                sentimentPersistenceService.analyzeAndStore(
                                saved.getId().toString(),
                                "COMPLAINT_DESCRIPTION",
                                saved.getSubject() + " " + saved.getDescription());

                return mapToResponse(saved);
        }

        @Transactional(readOnly = true)
        public ComplaintResponse getComplaint(
                        UUID complaintId,
                        String requesterEmail) {

                Complaint complaint = getComplaintEntity(complaintId);

                User requester = getUser(requesterEmail);

                validateComplaintAccess(complaint, requester);

                return mapToResponse(complaint);
        }

        @Transactional(readOnly = true)
        public Page<ComplaintResponse> getMyComplaints(
                        String customerEmail,
                        Pageable pageable) {

                return complaintRepository
                                .findByCustomerEmail(customerEmail, pageable)
                                .map(this::mapToResponse);
        }

        @Transactional(readOnly = true)
        public Page<ComplaintResponse> getAssignedComplaints(
                        String agentEmail,
                        Pageable pageable) {

                return complaintRepository
                                .findByAssignedAgentEmail(agentEmail, pageable)
                                .map(this::mapToResponse);
        }

        @Transactional(readOnly = true)
        public Page<ComplaintResponse> getAllComplaints(
                        Pageable pageable) {

                return complaintRepository.findAll(pageable)
                                .map(this::mapToResponse);
        }

        @Transactional
        public ComplaintResponse assignComplaint(
                        UUID complaintId,
                        UUID agentId,
                        String managerEmail) {

                Complaint complaint = getComplaintEntity(complaintId);

                User manager = getUser(managerEmail);

                User agent = userRepository.findById(agentId)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Support agent not found"));

                boolean isSupportAgent = agent.getRoles()
                                .stream()
                                .anyMatch(role -> role.getName() == Role.RoleName.SUPPORT_AGENT);

                if (!agent.isEnabled() || !isSupportAgent) {
                        throw new IllegalArgumentException(
                                        "Selected user is not an active support agent");
                }

                if (complaint.getStatus() == ComplaintStatus.CLOSED ||
                                complaint.getStatus() == ComplaintStatus.RESOLVED) {

                        throw new IllegalStateException(
                                        "Cannot assign a resolved or closed complaint");
                }

                complaint.setAssignedAgent(agent);

                if (complaint.getStatus() == ComplaintStatus.OPEN) {
                        complaint.setStatus(ComplaintStatus.ASSIGNED);
                }

                assignmentRepository.save(
                                ComplaintAssignment.builder()
                                                .complaint(complaint)
                                                .agent(agent)
                                                .assignedBy(manager)
                                                .build());

                Complaint saved = complaintRepository.save(complaint);

                return mapToResponse(saved);
        }

        @Transactional
        public ComplaintResponse updateStatus(
                        UUID complaintId,
                        ComplaintStatus newStatus,
                        String requesterEmail) {

                Complaint complaint = getComplaintEntity(complaintId);

                User requester = getUser(requesterEmail);

                validateComplaintAccess(complaint, requester);

                ComplaintStatus currentStatus = complaint.getStatus();

                validateStatusTransition(currentStatus, newStatus);

                complaint.setStatus(newStatus);

                return mapToResponse(
                                complaintRepository.save(complaint));
        }

        @Transactional
        public CommentResponse addComment(
                        UUID complaintId,
                        String message,
                        String requesterEmail) {

                Complaint complaint = getComplaintEntity(complaintId);

                User requester = getUser(requesterEmail);

                validateComplaintAccess(complaint, requester);

                if (complaint.getStatus() == ComplaintStatus.CLOSED) {
                        throw new IllegalStateException(
                                        "Cannot add comments to a closed complaint");
                }

                String authorRole = requester.getRoles()
                                .stream()
                                .map(role -> role.getName().name())
                                .sorted()
                                .findFirst()
                                .orElse("UNKNOWN");

                ComplaintComment comment = ComplaintComment.builder()
                                .complaintId(complaintId.toString())
                                .authorId(requester.getId().toString())
                                .authorName(requester.getFullName())
                                .authorRole(authorRole)
                                .message(message.trim())
                                .createdAt(LocalDateTime.now())
                                .build();

                ComplaintComment saved = conversationService.addComment(comment);

                return mapComment(saved);
        }

        @Transactional(readOnly = true)
        public java.util.List<CommentResponse> getComments(
                        UUID complaintId,
                        String requesterEmail) {

                Complaint complaint = getComplaintEntity(complaintId);

                User requester = getUser(requesterEmail);

                validateComplaintAccess(complaint, requester);

                return conversationService
                                .getConversation(complaintId.toString())
                                .stream()
                                .map(this::mapComment)
                                .toList();
        }

        private User getUser(String email) {

                return userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        }

        private Complaint getComplaintEntity(UUID id) {

                return complaintRepository.findById(id)
                                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found"));
        }

        private void validateComplaintAccess(
                        Complaint complaint,
                        User requester) {

                Set<Role.RoleName> roles = requester.getRoles()
                                .stream()
                                .map(Role::getName)
                                .collect(java.util.stream.Collectors.toSet());

                boolean isAdmin = roles.contains(Role.RoleName.ADMIN);

                boolean isManager = roles.contains(Role.RoleName.MANAGER);

                boolean isCustomer = roles.contains(Role.RoleName.CUSTOMER);

                boolean isSupportAgent = roles.contains(Role.RoleName.SUPPORT_AGENT);

                boolean ownsComplaint = complaint.getCustomer().getId().equals(requester.getId());

                boolean assignedAgent = complaint.getAssignedAgent() != null &&
                                complaint.getAssignedAgent().getId()
                                                .equals(requester.getId());

                if (isAdmin || isManager) {
                        return;
                }

                if (isCustomer && ownsComplaint) {
                        return;
                }

                if (isSupportAgent && assignedAgent) {
                        return;
                }

                throw new ComplaintAccessDeniedException(
                                "You are not authorized to access this complaint");
        }

        private void validateStatusTransition(
                        ComplaintStatus current,
                        ComplaintStatus next) {

                boolean valid = switch (current) {

                        case OPEN ->
                                next == ComplaintStatus.ASSIGNED ||
                                                next == ComplaintStatus.ESCALATED;

                        case ASSIGNED ->
                                next == ComplaintStatus.IN_PROGRESS ||
                                                next == ComplaintStatus.ESCALATED;

                        case IN_PROGRESS ->
                                next == ComplaintStatus.ESCALATED ||
                                                next == ComplaintStatus.RESOLVED;

                        case ESCALATED ->
                                next == ComplaintStatus.IN_PROGRESS ||
                                                next == ComplaintStatus.RESOLVED;

                        case RESOLVED ->
                                next == ComplaintStatus.CLOSED ||
                                                next == ComplaintStatus.IN_PROGRESS;

                        case CLOSED -> false;
                };

                if (!valid) {
                        throw new IllegalStateException(
                                        "Invalid complaint status transition: "
                                                        + current + " -> " + next);
                }
        }

        private ComplaintPriority determinePriority(
                        ComplaintCategory category) {

                return switch (category) {

                        case UNAUTHORIZED_TRANSACTION ->
                                ComplaintPriority.CRITICAL;

                        case TRANSACTION_FAILURE, CARD_ISSUE ->
                                ComplaintPriority.HIGH;

                        case ACCOUNT_ACCESS, LOAN_ISSUE ->
                                ComplaintPriority.MEDIUM;

                        default ->
                                ComplaintPriority.LOW;
                };
        }

        private String generateReferenceNumber() {

                String date = LocalDateTime.now()
                                .format(DateTimeFormatter.ofPattern("yyyyMMdd"));

                return "SB-" + date + "-"
                                + UUID.randomUUID()
                                                .toString()
                                                .substring(0, 8)
                                                .toUpperCase();
        }

        private ComplaintResponse mapToResponse(
                        Complaint complaint) {

                return new ComplaintResponse(
                                complaint.getId(),
                                complaint.getReferenceNumber(),
                                complaint.getCustomer().getId(),
                                complaint.getCustomer().getFullName(),
                                complaint.getAssignedAgent() == null
                                                ? null
                                                : complaint.getAssignedAgent().getFullName(),
                                complaint.getCategory(),
                                complaint.getPriority(),
                                complaint.getStatus(),
                                complaint.getSubject(),
                                complaint.getDescription(),
                                complaint.getSlaDeadline(),
                                complaint.getCreatedAt(),
                                complaint.getUpdatedAt());
        }

        private CommentResponse mapComment(
                        ComplaintComment comment) {

                return new CommentResponse(
                                comment.getId(),
                                comment.getComplaintId(),
                                comment.getAuthorName(),
                                comment.getAuthorRole(),
                                comment.getMessage(),
                                comment.getCreatedAt());
        }
}
