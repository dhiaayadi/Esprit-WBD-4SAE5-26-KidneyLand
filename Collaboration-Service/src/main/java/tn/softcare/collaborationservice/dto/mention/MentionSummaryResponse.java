package tn.softcare.collaborationservice.dto.mention;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class MentionSummaryResponse {
    Long mentionId;
    Long doctorId;

    @JsonProperty("isRead")
    Boolean isRead;
}
