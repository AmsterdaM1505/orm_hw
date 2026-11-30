package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
}
