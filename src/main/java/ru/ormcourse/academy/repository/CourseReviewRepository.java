package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.CourseReview;

import java.util.List;
import java.util.Optional;

public interface CourseReviewRepository extends JpaRepository<CourseReview, Long> {
    List<CourseReview> findAllByCourseIdOrderByIdAsc(Long courseId);
    Optional<CourseReview> findByCourseIdAndStudentId(Long courseId, Long studentId);
}
