package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.LearningData.*;
import ru.ormcourse.academy.service.AssignmentService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class AssignmentController {
    private final AssignmentService service;

    AssignmentController(AssignmentService service) {
        this.service = service;
    }

    @GetMapping("/lessons/{lessonId}/assignments")
    List<AssignmentView> forLesson(@PathVariable @Positive long lessonId) {
        return service.forLesson(lessonId);
    }

    @PostMapping("/lessons/{lessonId}/assignments")
    ResponseEntity<AssignmentView> create(@PathVariable @Positive long lessonId,
            @Valid @RequestBody AssignmentInput input) {
        var saved = service.create(lessonId, input);
        return created("/api/assignments/" + saved.id(), saved);
    }

    @GetMapping("/assignments/{id}")
    AssignmentView get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/assignments/{id}")
    AssignmentView update(@PathVariable @Positive long id, @Valid @RequestBody AssignmentInput input) {
        return service.update(id, input);
    }

    @DeleteMapping("/assignments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable @Positive long id, @RequestParam @Positive long teacherId) {
        service.delete(id, teacherId);
    }

    @GetMapping("/assignments/{id}/submissions")
    List<SubmissionView> submissions(@PathVariable @Positive long id) {
        return service.submissions(id);
    }

    @PostMapping("/assignments/{id}/submissions")
    ResponseEntity<SubmissionView> submit(@PathVariable @Positive long id, @Valid @RequestBody SubmissionInput input) {
        var saved = service.submit(id, input);
        return created("/api/submissions/" + saved.id(), saved);
    }

    @GetMapping("/submissions/{id}")
    SubmissionView submission(@PathVariable @Positive long id) {
        return service.submission(id);
    }

    @PutMapping("/submissions/{id}/grade")
    SubmissionView grade(@PathVariable @Positive long id, @Valid @RequestBody GradeInput input) {
        return service.grade(id, input);
    }

    @GetMapping("/users/{studentId}/assignments")
    List<AssignmentView> studentAssignments(@PathVariable @Positive long studentId) {
        return service.studentAssignments(studentId);
    }

    @GetMapping("/users/{studentId}/submissions")
    List<SubmissionView> studentSubmissions(@PathVariable @Positive long studentId) {
        return service.studentSubmissions(studentId);
    }
}
