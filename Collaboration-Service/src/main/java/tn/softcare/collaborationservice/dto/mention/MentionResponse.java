package tn.softcare.collaborationservice.dto.mention;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MentionResponse {
    Long mentionId;
    Long commentId;
    Long doctorId;
    Boolean isRead;
}
