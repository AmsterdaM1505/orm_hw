package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import ru.ormcourse.academy.entity.Course;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {
    @EntityGraph(attributePaths = {"category", "teacher", "tags"})
    List<Course> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"category", "teacher", "tags"})
    @Query("select c from Course c where c.id = :id")
    Optional<Course> findDetailsById(Long id);

    boolean existsByCategoryId(Long categoryId);
    boolean existsByTagsId(Long tagId);
}
