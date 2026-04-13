package tn.softcare.collaborationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.softcare.collaborationservice.dto.comment.ContextualCommentCreateRequest;
import tn.softcare.collaborationservice.dto.comment.ContextualCommentResponse;
import tn.softcare.collaborationservice.dto.comment.ContextualCommentUpdateRequest;
import tn.softcare.collaborationservice.entity.ContextualComment;
import tn.softcare.collaborationservice.entity.enums.ReferenceType;
import tn.softcare.collaborationservice.exception.AccessDeniedException;
import tn.softcare.collaborationservice.exception.ResourceNotFoundException;
import tn.softcare.collaborationservice.mapper.ContextualCommentMapper;
import tn.softcare.collaborationservice.repository.ContextualCommentRepository;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ContextualCommentService {

    private final ContextualCommentRepository commentRepository;
    private final MentionService mentionService;
    private final ContextualCommentMapper commentMapper;

    @Transactional
    public ContextualCommentResponse create(
            ContextualCommentCreateRequest request,
            Long currentDoctorId,
            String currentUserId) {

        ReferenceType refType = parseReferenceType(request.getReferenceType());

        ContextualComment comment = ContextualComment.builder()
                .content(request.getContent().trim())
                .referenceType(refType)
                .referenceId(request.getReferenceId())
                .medicalRecordId(request.getMedicalRecordId())
                .createdByDoctorId(currentDoctorId)
                .createdBy(currentUserId)
                .build();

        ContextualComment saved = commentRepository.save(comment);

        if (request.getMentionedDoctorIds() != null && !request.getMentionedDoctorIds().isEmpty()) {
            mentionService.addMentions(saved.getId(), request.getMentionedDoctorIds());
        }

        log.info("Comment {} created by doctor {} on medicalRecord {}",
                saved.getId(), currentDoctorId, request.getMedicalRecordId());

        return toResponse(saved);
    }

    public List<ContextualCommentResponse> getByReference(String type, String referenceId) {
        ReferenceType refType = parseReferenceType(type);
        return commentRepository
                .findByReferenceTypeAndReferenceIdOrderByCreatedAtAsc(refType, referenceId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<ContextualCommentResponse> getByMedicalRecord(Long medicalRecordId) {
        return commentRepository
                .findByMedicalRecordIdOrderByCreatedAtAsc(medicalRecordId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    /** Read-only list for UI demo (do not expose in production without auth). */
    public List<ContextualCommentResponse> listAllForDemo() {
        return commentRepository.findAll().stream()
                .sorted(Comparator.comparing(ContextualComment::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .map(this::toResponse)
                .toList();
    }

    public ContextualCommentResponse getById(Long id) {
        ContextualComment comment = findCommentOrThrow(id);
        return toResponse(comment);
    }

    @Transactional
    public void delete(Long id, Long currentDoctorId) {
        ContextualComment comment = findCommentOrThrow(id);

        if (!comment.getCreatedByDoctorId().equals(currentDoctorId)) {
            throw new AccessDeniedException("You can only delete your own comments");
        }

        commentRepository.deleteById(id);
        log.info("Comment {} deleted by doctor {}", id, currentDoctorId);
    }

    @Transactional
    public ContextualCommentResponse update(
            Long commentId,
            ContextualCommentUpdateRequest request,
            Long currentDoctorId) {

        ContextualComment comment = findCommentOrThrow(commentId);

        if (!comment.getCreatedByDoctorId().equals(currentDoctorId)) {
            throw new AccessDeniedException("You can only edit your own comments");
        }

        boolean changed = false;

        if (request.getContent() != null && !request.getContent().isBlank()) {
            comment.setContent(request.getContent().trim());
            changed = true;
        }

        boolean hasAdds = request.getAddMentionedDoctorIds() != null && !request.getAddMentionedDoctorIds().isEmpty();
        boolean hasRemovals = request.getRemoveMentionedDoctorIds() != null
                && !request.getRemoveMentionedDoctorIds().isEmpty();

        if (hasRemovals) {
            mentionService.removeMentions(commentId, request.getRemoveMentionedDoctorIds());
            changed = true;
        }

        if (hasAdds) {
            mentionService.addMentions(commentId, request.getAddMentionedDoctorIds());
            changed = true;
        }

        if (changed) {
            comment = commentRepository.save(comment);
            log.info("Comment {} updated by doctor {}", commentId, currentDoctorId);
        }

        return toResponse(comment);
    }

    private ContextualComment findCommentOrThrow(Long id) {
        return commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ContextualComment", id));
    }


    private ContextualCommentResponse toResponse(ContextualComment comment) {
        return ContextualCommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .createdBy(comment.getCreatedBy())
                .createdAt(comment.getCreatedAt())
                .referenceType(comment.getReferenceType().name())
                .referenceId(comment.getReferenceId())
                .medicalRecordId(comment.getMedicalRecordId())
                .createdByDoctorId(comment.getCreatedByDoctorId())
                .mentions(mentionService.getMentionSummariesForComment(comment.getId()))
                .build();
    }

    private ReferenceType parseReferenceType(String type) {
        try {
            return ReferenceType.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(
                    "Invalid reference type: " + type + ". Valid values: FILE, REPORT, ANALYSIS, APPOINTMENT");
        }
    }
}
