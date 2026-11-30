package ru.ormcourse.academy.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.ormcourse.academy.entity.Question;

public interface QuestionRepository extends JpaRepository<Question, Long> {
}
