package tn.softcare.collaborationservice.dto.comment;

import lombok.Builder;
import lombok.Value;
import tn.softcare.collaborationservice.dto.mention.MentionSummaryResponse;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO for a ContextualComment.
 * Immutable (Lombok @Value).
 */
@Value
@Builder
public class ContextualCommentResponse {

    Long id;
    String content;
    String createdBy;
    LocalDateTime createdAt;
    String referenceType;
    String referenceId;
    Long medicalRecordId;
    Long createdByDoctorId;
    List<MentionSummaryResponse> mentions;
}
