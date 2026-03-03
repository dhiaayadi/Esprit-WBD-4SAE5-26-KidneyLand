package tn.softcare.collaborationservice.dto.mention;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MentionCreateRequest {

    @NotNull(message = "Comment ID is required")
    private Long commentId;

    @NotEmpty(message = "At least one doctor ID must be provided")
    private List<Long> doctorIds;
}
