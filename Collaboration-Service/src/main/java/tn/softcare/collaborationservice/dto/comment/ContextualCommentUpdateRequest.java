package tn.softcare.collaborationservice.dto.comment;

import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO for partially updating a ContextualComment.
 * Only fields provided (non-null) will be applied.
 */
@Data
public class ContextualCommentUpdateRequest {

    @Size(max = 5000, message = "Content must not exceed 5000 characters")
    private String content;

    /**
     * Doctor IDs to @mention (added to existing mentions).
     * Using Long consistently — previously was List<String> causing type mismatch.
     */
    private List<Long> addMentionedDoctorIds = new ArrayList<>();

    /**
     * Doctor IDs whose mentions should be removed.
     */
    private List<Long> removeMentionedDoctorIds = new ArrayList<>();
}
