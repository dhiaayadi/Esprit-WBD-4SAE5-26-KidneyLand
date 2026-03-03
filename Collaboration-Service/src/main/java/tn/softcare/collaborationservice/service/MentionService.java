package tn.softcare.collaborationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.softcare.collaborationservice.dto.mention.MentionResponse;
import tn.softcare.collaborationservice.dto.mention.MentionSummaryResponse;
import tn.softcare.collaborationservice.entity.ContextualComment;
import tn.softcare.collaborationservice.entity.Mention;
import tn.softcare.collaborationservice.exception.ResourceNotFoundException;
import tn.softcare.collaborationservice.mapper.MentionMapper;
import tn.softcare.collaborationservice.repository.ContextualCommentRepository;
import tn.softcare.collaborationservice.repository.MentionRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class MentionService {

    private final MentionRepository mentionRepository;
    private final ContextualCommentRepository commentRepository;
    private final MentionMapper mentionMapper;

    @Transactional
    public List<MentionResponse> addMentions(Long commentId, List<Long> doctorIds) {
        if (doctorIds == null || doctorIds.isEmpty()) {
            return Collections.emptyList();
        }

        ContextualComment comment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("ContextualComment", commentId));

        List<Mention> toSave = new ArrayList<>();

        for (Long doctorId : doctorIds) {
            if (doctorId == null)
                continue;
            if (!mentionRepository.existsByContextualCommentAndDoctorId(comment, doctorId)) {
                Mention mention = Mention.builder()
                        .contextualComment(comment)
                        .doctorId(doctorId)
                        .isRead(false)
                        .build();
                toSave.add(mention);
            }
        }

        if (toSave.isEmpty()) {
            log.debug("No new mentions to add for comment {}", commentId);
            return Collections.emptyList();
        }

        List<Mention> saved = mentionRepository.saveAll(toSave);
        log.info("Added {} mention(s) to comment {}", saved.size(), commentId);
        return saved.stream().map(mentionMapper::toResponse).toList();
    }


    @Transactional
    public void removeMentions(Long commentId, List<Long> doctorIds) {
        if (doctorIds == null || doctorIds.isEmpty())
            return;
        mentionRepository.deleteByCommentIdAndDoctorIds(commentId, doctorIds);
        log.debug("Removed {} mention(s) from comment {}", doctorIds.size(), commentId);
    }

    @Transactional
    public void clearMentionsForComment(Long commentId) {
        mentionRepository.deleteByCommentId(commentId);
        log.debug("Cleared all mentions for comment {}", commentId);
    }

    public List<MentionResponse> getMentionsForComment(Long commentId) {
        return mentionRepository.findByContextualCommentId(commentId)
                .stream()
                .map(mentionMapper::toResponse)
                .toList();
    }

    public List<MentionSummaryResponse> getMentionSummariesForComment(Long commentId) {
        return mentionRepository.findByContextualCommentId(commentId)
                .stream()
                .map(mentionMapper::toSummary)
                .toList();
    }

    public List<MentionResponse> getMentionsForDoctor(Long doctorId) {
        return mentionRepository.findByDoctorIdOrderByContextualComment_CreatedAtDesc(doctorId)
                .stream()
                .map(mentionMapper::toResponse)
                .toList();
    }

    @Transactional
    public void markMentionAsRead(Long mentionId, Long doctorId) {
        int updated = mentionRepository.markAsRead(mentionId, doctorId);
        if (updated == 0) {
            throw new ResourceNotFoundException("Mention not found or not owned by this doctor");
        }
        log.debug("Marked mention {} as read for doctor {}", mentionId, doctorId);
    }

    public long countUnreadMentions(Long doctorId) {
        return mentionRepository.countByDoctorIdAndIsReadFalse(doctorId);
    }
}