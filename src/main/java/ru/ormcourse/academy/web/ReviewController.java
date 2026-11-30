package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.CatalogData.*;
import ru.ormcourse.academy.service.ReviewService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class ReviewController {
    private final ReviewService service;

    ReviewController(ReviewService service) {
        this.service = service;
    }

    @GetMapping("/courses/{courseId}/reviews")
    List<ReviewView> list(@PathVariable @Positive long courseId) {
        return service.list(courseId);
    }

    @PostMapping("/courses/{courseId}/reviews")
    ResponseEntity<ReviewView> create(@PathVariable @Positive long courseId,
            @RequestParam @Positive long studentId,
            @Valid @RequestBody ReviewInput input) {
        var saved = service.create(courseId, studentId, input);
        return created("/api/courses/" + courseId + "/reviews/" + studentId, saved);
    }

    @GetMapping("/courses/{courseId}/reviews/{studentId}")
    ReviewView get(@PathVariable @Positive long courseId, @PathVariable @Positive long studentId) {
        return service.get(courseId, studentId);
    }

    @PutMapping("/courses/{courseId}/reviews/{studentId}")
    ReviewView update(@PathVariable @Positive long courseId,
            @PathVariable @Positive long studentId,
            @Valid @RequestBody ReviewInput input) {
        return service.update(courseId, studentId, input);
    }

    @DeleteMapping("/courses/{courseId}/reviews/{studentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable @Positive long courseId, @PathVariable @Positive long studentId) {
        service.delete(courseId, studentId);
    }
}
