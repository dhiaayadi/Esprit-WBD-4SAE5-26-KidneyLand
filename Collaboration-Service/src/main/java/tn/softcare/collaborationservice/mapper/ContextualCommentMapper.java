package tn.softcare.collaborationservice.mapper;

import org.mapstruct.*;
import tn.softcare.collaborationservice.dto.comment.ContextualCommentResponse;
import tn.softcare.collaborationservice.dto.mention.MentionSummaryResponse;
import tn.softcare.collaborationservice.entity.ContextualComment;
import tn.softcare.collaborationservice.entity.Mention;

import java.util.List;

@Mapper
public interface ContextualCommentMapper {


    @Mapping(target = "mentions", ignore = true)
    @Mapping(target = "referenceType", expression = "java(entity.getReferenceType().name())")
    ContextualCommentResponse toResponse(ContextualComment entity);

    MentionSummaryResponse toMentionSummary(Mention mention);

    List<MentionSummaryResponse> toMentionSummaryList(List<Mention> mentions);
}
