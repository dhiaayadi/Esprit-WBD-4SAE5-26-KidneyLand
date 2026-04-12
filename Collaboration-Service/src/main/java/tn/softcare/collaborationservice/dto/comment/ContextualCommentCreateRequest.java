package tn.softcare.collaborationservice.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;


@Data
public class ContextualCommentCreateRequest {

    @NotBlank(message = "Content must not be blank")
    @Size(max = 5000, message = "Content must not exceed 5000 characters")
    private String content;

    @NotBlank(message = "Reference type is required (FILE, REPORT, ANALYSIS, APPOINTMENT)")
    private String referenceType;

    private String referenceId;

    @NotNull(message = "Medical record ID is required")
    private Long medicalRecordId;

    /**
     * Optional list of doctor IDs to @mention in this comment.
     */
    private List<Long> mentionedDoctorIds = new ArrayList<>();
}
