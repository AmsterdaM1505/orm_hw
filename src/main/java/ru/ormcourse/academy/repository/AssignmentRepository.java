package ru.ormcourse.academy.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import ru.ormcourse.academy.entity.Assignment;

import java.util.List;
import java.util.Optional;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {
    List<Assignment> findAllByLessonIdOrderByIdAsc(Long lessonId);

    @Query("""
            select a from Assignment a
            join a.lesson l join l.module m
            where exists (select e.id from Enrollment e where e.course = m.course and e.student.id = :studentId)
            order by a.dueAt, a.id
            """)
    List<Assignment> findAvailableToStudent(Long studentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Assignment a where a.id = :id")
    Optional<Assignment> findForUpdate(Long id);
}
