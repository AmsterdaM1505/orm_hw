package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.QuizData.*;
import ru.ormcourse.academy.service.QuizService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class QuizController {
    private final QuizService service;

    QuizController(QuizService service) {
        this.service = service;
    }

    @GetMapping("/modules/{moduleId}/quizzes")
    List<QuizSummary> list(@PathVariable @Positive long moduleId) {
        return service.list(moduleId);
    }

    @PostMapping("/modules/{moduleId}/quizzes")
    ResponseEntity<QuizView> create(@PathVariable @Positive long moduleId, @Valid @RequestBody QuizInput input) {
        var saved = service.create(moduleId, input);
        return created("/api/quizzes/" + saved.id(), saved);
    }

    @GetMapping("/quizzes/{id}")
    QuizView get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/quizzes/{id}")
    QuizView update(@PathVariable @Positive long id, @Valid @RequestBody QuizInput input) {
        return service.update(id, input);
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable @Positive long id, @RequestParam @Positive long teacherId) {
        service.delete(id, teacherId);
    }

    @GetMapping("/quizzes/{id}/attempts")
    List<AttemptView> forQuiz(@PathVariable @Positive long id) {
        return service.forQuiz(id);
    }

    @PostMapping("/quizzes/{id}/attempts")
    ResponseEntity<AttemptView> take(@PathVariable @Positive long id, @Valid @RequestBody AttemptInput input) {
        var saved = service.take(id, input);
        return created("/api/quiz-attempts/" + saved.id(), saved);
    }

    @GetMapping("/quiz-attempts/{id}")
    AttemptView attempt(@PathVariable @Positive long id) {
        return service.attempt(id);
    }

    @GetMapping("/users/{studentId}/quiz-attempts")
    List<AttemptView> forStudent(@PathVariable @Positive long studentId) {
        return service.forStudent(studentId);
    }
}
