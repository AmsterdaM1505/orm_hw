package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.CatalogData.*;
import ru.ormcourse.academy.service.ClassificationService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class ClassificationController {
    private final ClassificationService service;

    ClassificationController(ClassificationService service) {
        this.service = service;
    }

    @GetMapping("/categories")
    List<Named> categories() {
        return service.categories();
    }

    @PostMapping("/categories")
    ResponseEntity<Named> addCategory(@Valid @RequestBody CategoryInput input) {
        var saved = service.addCategory(input.name());
        return created("/api/categories/" + saved.id(), saved);
    }

    @GetMapping("/categories/{id}")
    Named category(@PathVariable @Positive long id) {
        return service.category(id);
    }

    @PutMapping("/categories/{id}")
    Named updateCategory(@PathVariable @Positive long id, @Valid @RequestBody CategoryInput input) {
        return service.updateCategory(id, input.name());
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteCategory(@PathVariable @Positive long id) {
        service.deleteCategory(id);
    }

    @GetMapping("/tags")
    List<Named> tags() {
        return service.tags();
    }

    @PostMapping("/tags")
    ResponseEntity<Named> addTag(@Valid @RequestBody TagInput input) {
        var saved = service.addTag(input.name());
        return created("/api/tags/" + saved.id(), saved);
    }

    @GetMapping("/tags/{id}")
    Named tag(@PathVariable @Positive long id) {
        return service.tag(id);
    }

    @PutMapping("/tags/{id}")
    Named updateTag(@PathVariable @Positive long id, @Valid @RequestBody TagInput input) {
        return service.updateTag(id, input.name());
    }

    @DeleteMapping("/tags/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteTag(@PathVariable @Positive long id) {
        service.deleteTag(id);
    }
}
