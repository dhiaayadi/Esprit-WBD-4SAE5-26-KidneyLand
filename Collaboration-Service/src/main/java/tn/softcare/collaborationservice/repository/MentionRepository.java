package tn.softcare.collaborationservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import tn.softcare.collaborationservice.entity.ContextualComment;
import tn.softcare.collaborationservice.entity.Mention;

import java.util.List;

public interface MentionRepository extends JpaRepository<Mention, Long> {

    List<Mention> findByContextualCommentId(Long commentId);

    List<Mention> findByDoctorIdOrderByContextualComment_CreatedAtDesc(Long doctorId);

    boolean existsByContextualCommentAndDoctorId(ContextualComment comment, Long doctorId);

    @Modifying
    @Query("DELETE FROM Mention m WHERE m.contextualComment.id = :commentId AND m.doctorId IN :doctorIds")
    void deleteByCommentIdAndDoctorIds(@Param("commentId") Long commentId, @Param("doctorIds") List<Long> doctorIds);

    @Modifying
    @Query("DELETE FROM Mention m WHERE m.contextualComment.id = :commentId")
    void deleteByCommentId(@Param("commentId") Long commentId);

    @Modifying
    @Query("UPDATE Mention m SET m.isRead = true WHERE m.mentionId = :mentionId AND m.doctorId = :doctorId")
    int markAsRead(@Param("mentionId") Long mentionId, @Param("doctorId") Long doctorId);

    long countByDoctorIdAndIsReadFalse(Long doctorId);
}