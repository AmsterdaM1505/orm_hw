package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.Enrollment;

import java.util.List;
import java.util.Optional;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    @EntityGraph(attributePaths = "student")
    List<Enrollment> findAllByCourseIdOrderByIdAsc(Long courseId);

    @EntityGraph(attributePaths = "course")
    List<Enrollment> findAllByStudentIdOrderByIdAsc(Long studentId);

    Optional<Enrollment> findByCourseIdAndStudentId(Long courseId, Long studentId);

    boolean existsByCourseIdAndStudentId(Long courseId, Long studentId);
}
