package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);
    boolean existsByNameAndIdNot(String name, Long id);
}
