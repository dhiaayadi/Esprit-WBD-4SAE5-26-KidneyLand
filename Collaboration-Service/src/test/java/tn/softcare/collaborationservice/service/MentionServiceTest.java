package tn.softcare.collaborationservice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.softcare.collaborationservice.dto.mention.MentionResponse;
import tn.softcare.collaborationservice.entity.ContextualComment;
import tn.softcare.collaborationservice.entity.Mention;
import tn.softcare.collaborationservice.exception.ResourceNotFoundException;
import tn.softcare.collaborationservice.mapper.MentionMapper;
import tn.softcare.collaborationservice.repository.ContextualCommentRepository;
import tn.softcare.collaborationservice.repository.MentionRepository;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("MentionService Unit Tests")
class MentionServiceTest {

    @Mock
    private MentionRepository mentionRepository;

    @Mock
    private ContextualCommentRepository commentRepository;

    @Mock
    private MentionMapper mentionMapper;

    @InjectMocks
    private MentionService mentionService;

    private ContextualComment comment;
    private static final Long COMMENT_ID = 1L;
    private static final Long DOCTOR_ID = 100L;

    @BeforeEach
    void setUp() {
        comment = ContextualComment.builder()
                .id(COMMENT_ID)
                .content("Test comment")
                .createdByDoctorId(DOCTOR_ID)
                .build();
    }

    @Test
    @DisplayName("addMentions() - should return empty list when doctorIds is null")
    void addMentions_shouldReturnEmptyWhenDoctorIdsIsNull() {
        List<MentionResponse> result = mentionService.addMentions(COMMENT_ID, null);

        assertThat(result).isEmpty();
        verifyNoInteractions(commentRepository, mentionRepository);
    }

    @Test
    @DisplayName("addMentions() - should throw ResourceNotFoundException for unknown comment")
    void addMentions_shouldThrowForUnknownComment() {
        when(commentRepository.findById(COMMENT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> mentionService.addMentions(COMMENT_ID, List.of(DOCTOR_ID)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("addMentions() - should skip existing mentions (no duplicates)")
    void addMentions_shouldSkipDuplicates() {
        when(commentRepository.findById(COMMENT_ID)).thenReturn(Optional.of(comment));
        when(mentionRepository.existsByContextualCommentAndDoctorId(comment, DOCTOR_ID)).thenReturn(true);

        List<MentionResponse> result = mentionService.addMentions(COMMENT_ID, List.of(DOCTOR_ID));

        assertThat(result).isEmpty();
        verify(mentionRepository, never()).saveAll(any());
    }

    @Test
    @DisplayName("addMentions() - should save new mention and return response")
    void addMentions_shouldSaveNewMention() {
        Mention savedMention = Mention.builder()
                .mentionId(1L)
                .doctorId(DOCTOR_ID)
                .contextualComment(comment)
                .isRead(false)
                .build();

        MentionResponse expectedResponse = MentionResponse.builder()
                .mentionId(1L)
                .doctorId(DOCTOR_ID)
                .commentId(COMMENT_ID)
                .isRead(false)
                .build();

        when(commentRepository.findById(COMMENT_ID)).thenReturn(Optional.of(comment));
        when(mentionRepository.existsByContextualCommentAndDoctorId(comment, DOCTOR_ID)).thenReturn(false);
        when(mentionRepository.saveAll(any())).thenReturn(List.of(savedMention));
        when(mentionMapper.toResponse(savedMention)).thenReturn(expectedResponse);

        List<MentionResponse> result = mentionService.addMentions(COMMENT_ID, List.of(DOCTOR_ID));

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getDoctorId()).isEqualTo(DOCTOR_ID);
    }

    @Test
    @DisplayName("markMentionAsRead() - should throw ResourceNotFoundException when mention not found or not owned")
    void markMentionAsRead_shouldThrowWhenNotFound() {
        when(mentionRepository.markAsRead(1L, DOCTOR_ID)).thenReturn(0);

        assertThatThrownBy(() -> mentionService.markMentionAsRead(1L, DOCTOR_ID))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("not found or not owned");
    }

    @Test
    @DisplayName("countUnreadMentions() - should return count from repository")
    void countUnreadMentions_shouldReturnCount() {
        when(mentionRepository.countByDoctorIdAndIsReadFalse(DOCTOR_ID)).thenReturn(3L);

        long count = mentionService.countUnreadMentions(DOCTOR_ID);

        assertThat(count).isEqualTo(3L);
    }
}
