package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.LearningData.*;
import ru.ormcourse.academy.service.EnrollmentService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class EnrollmentController {
    private final EnrollmentService service;

    EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @GetMapping("/courses/{courseId}/enrollments")
    List<EnrollmentView> forCourse(@PathVariable @Positive long courseId) {
        return service.forCourse(courseId);
    }

    @GetMapping("/users/{studentId}/enrollments")
    List<EnrollmentView> forStudent(@PathVariable @Positive long studentId) {
        return service.forStudent(studentId);
    }

    @PostMapping("/courses/{courseId}/enrollments")
    ResponseEntity<EnrollmentView> enroll(@PathVariable @Positive long courseId,
            @RequestParam @Positive long studentId) {
        var saved = service.enroll(courseId, studentId);
        return created("/api/courses/" + courseId + "/enrollments/" + studentId, saved);
    }

    @GetMapping("/courses/{courseId}/enrollments/{studentId}")
    EnrollmentView get(@PathVariable @Positive long courseId, @PathVariable @Positive long studentId) {
        return service.get(courseId, studentId);
    }

    @PutMapping("/courses/{courseId}/enrollments/{studentId}")
    EnrollmentView updateStatus(@PathVariable @Positive long courseId,
            @PathVariable @Positive long studentId,
            @Valid @RequestBody StatusInput input) {
        return service.updateStatus(courseId, studentId, input.status());
    }

    @DeleteMapping("/courses/{courseId}/enrollments/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void withdraw(@PathVariable @Positive long courseId, @PathVariable @Positive long studentId) {
        service.withdraw(courseId, studentId);
    }
}
