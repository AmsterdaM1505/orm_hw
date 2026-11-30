package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.CourseModule;

import java.util.List;

public interface CourseModuleRepository extends JpaRepository<CourseModule, Long> {
    List<CourseModule> findAllByCourseIdOrderByPositionAscIdAsc(Long courseId);
}
