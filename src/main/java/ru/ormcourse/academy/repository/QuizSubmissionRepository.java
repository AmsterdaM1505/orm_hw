package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.QuizSubmission;

import java.util.List;

public interface QuizSubmissionRepository extends JpaRepository<QuizSubmission, Long> {
    List<QuizSubmission> findAllByQuizIdOrderByIdAsc(Long quizId);
    List<QuizSubmission> findAllByStudentIdOrderByIdAsc(Long studentId);
    boolean existsByQuizId(Long quizId);
}
