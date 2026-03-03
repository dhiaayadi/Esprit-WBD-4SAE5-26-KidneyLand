package tn.softcare.collaborationservice.dto.mention;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MentionSummaryResponse {
    Long mentionId;
    Long doctorId;
    Boolean isRead;
}
