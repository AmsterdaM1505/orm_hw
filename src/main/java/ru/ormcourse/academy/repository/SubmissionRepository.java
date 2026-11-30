package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.Submission;

import java.util.List;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {
    List<Submission> findAllByAssignmentIdOrderByIdAsc(Long assignmentId);
    List<Submission> findAllByStudentIdOrderByIdAsc(Long studentId);
    boolean existsByAssignmentIdAndStudentId(Long assignmentId, Long studentId);
    boolean existsByAssignmentIdAndScoreGreaterThan(Long assignmentId, int score);
}
