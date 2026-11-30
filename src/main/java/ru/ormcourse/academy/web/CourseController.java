package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.CatalogData.*;
import ru.ormcourse.academy.service.CourseService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class CourseController {
    private final CourseService service;

    CourseController(CourseService service) {
        this.service = service;
    }

    @GetMapping("/courses")
    List<CourseView> list() {
        return service.list();
    }

    @PostMapping("/courses")
    ResponseEntity<CourseView> create(@Valid @RequestBody CourseInput input) {
        var saved = service.create(input);
        return created("/api/courses/" + saved.id(), saved);
    }

    @GetMapping("/courses/{id}")
    CourseDetails details(@PathVariable @Positive long id) {
        return service.details(id);
    }

    @PutMapping("/courses/{id}")
    CourseView update(@PathVariable @Positive long id, @Valid @RequestBody CourseInput input) {
        return service.update(id, input);
    }

    @DeleteMapping("/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable @Positive long id) {
        service.delete(id);
    }
}
