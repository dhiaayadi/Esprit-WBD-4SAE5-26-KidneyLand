package tn.softcare.collaborationservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.softcare.collaborationservice.dto.comment.ContextualCommentCreateRequest;
import tn.softcare.collaborationservice.dto.comment.ContextualCommentResponse;
import tn.softcare.collaborationservice.dto.comment.ContextualCommentUpdateRequest;
import tn.softcare.collaborationservice.service.ContextualCommentService;
import tn.softcare.collaborationservice.web.UserIdHeader;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class ContextualCommentController {

    private final ContextualCommentService commentService;

    @PostMapping
    public ResponseEntity<ContextualCommentResponse> create(
            @Valid @RequestBody ContextualCommentCreateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {

        Long doctorId = UserIdHeader.doctorId(xUserId);
        String userId = UserIdHeader.userKey(xUserId);

        ContextualCommentResponse created = commentService.create(request, doctorId, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ContextualCommentResponse>> getByReference(
            @RequestParam String type,
            @RequestParam String referenceId) {

        return ResponseEntity.ok(commentService.getByReference(type, referenceId));
    }

    /** UI demo: full table of contextual comments (collaboration_db). */
    @GetMapping("/demo/list-all")
    public ResponseEntity<List<ContextualCommentResponse>> listAllForDemo() {
        return ResponseEntity.ok(commentService.listAllForDemo());
    }

    @GetMapping("/medical-record/{medicalRecordId}")
    public ResponseEntity<List<ContextualCommentResponse>> getByMedicalRecord(
            @PathVariable Long medicalRecordId) {

        return ResponseEntity.ok(commentService.getByMedicalRecord(medicalRecordId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ContextualCommentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(commentService.getById(id));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable Long id,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {
        Long doctorId = UserIdHeader.doctorId(xUserId);
        commentService.delete(id, doctorId);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ContextualCommentResponse> partialUpdate(
            @PathVariable Long id,
            @Valid @RequestBody ContextualCommentUpdateRequest request,
            @RequestHeader(value = "X-User-Id", required = false) String xUserId) {

        Long doctorId = UserIdHeader.doctorId(xUserId);
        ContextualCommentResponse updated = commentService.update(id, request, doctorId);
        return ResponseEntity.ok(updated);
    }
}
