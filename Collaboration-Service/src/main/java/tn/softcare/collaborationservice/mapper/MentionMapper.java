package tn.softcare.collaborationservice.mapper;

import org.mapstruct.*;
import tn.softcare.collaborationservice.dto.mention.MentionResponse;
import tn.softcare.collaborationservice.dto.mention.MentionSummaryResponse;
import tn.softcare.collaborationservice.entity.Mention;

@Mapper
public interface MentionMapper {

    @Mapping(target = "commentId", source = "contextualComment.id")
    MentionResponse toResponse(Mention mention);

    MentionSummaryResponse toSummary(Mention mention);
}
