package tn.softcare.collaborationservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.softcare.collaborationservice.dto.mention.MentionCreateRequest;
import tn.softcare.collaborationservice.dto.mention.MentionResponse;
import tn.softcare.collaborationservice.service.MentionService;

import java.util.List;

@RestController
@RequestMapping("/api/mentions")
@RequiredArgsConstructor
public class MentionController {

    private final MentionService mentionService;

    @PostMapping
    public ResponseEntity<List<MentionResponse>> addMentions(
            @Valid @RequestBody MentionCreateRequest request) {

        List<MentionResponse> added = mentionService.addMentions(request.getCommentId(), request.getDoctorIds());
        return ResponseEntity.ok(added);
    }

    @GetMapping("/comment/{commentId}")
    public ResponseEntity<List<MentionResponse>> getMentionsByComment(@PathVariable Long commentId) {
        return ResponseEntity.ok(mentionService.getMentionsForComment(commentId));
    }

    @GetMapping("/my")
    public ResponseEntity<List<MentionResponse>> getMyMentions() {
        Long doctorId = 1L;
        return ResponseEntity.ok(mentionService.getMentionsForDoctor(doctorId));
    }

    @PatchMapping("/{mentionId}/read")
    public ResponseEntity<Void> markAsRead(@PathVariable Long mentionId) {

        Long doctorId = 1L;
        mentionService.markMentionAsRead(mentionId, doctorId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getUnreadCount() {
        Long doctorId = 1L;
        return ResponseEntity.ok(mentionService.countUnreadMentions(doctorId));
    }
}