package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.CatalogData.*;
import ru.ormcourse.academy.service.ContentService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class ContentController {
    private final ContentService service;

    ContentController(ContentService service) {
        this.service = service;
    }

    @GetMapping("/courses/{courseId}/modules")
    List<ModuleView> modules(@PathVariable @Positive long courseId) {
        return service.modules(courseId);
    }

    @PostMapping("/courses/{courseId}/modules")
    ResponseEntity<ModuleView> addModule(@PathVariable @Positive long courseId,
            @Valid @RequestBody ModuleInput input) {
        var saved = service.addModule(courseId, input);
        return created("/api/modules/" + saved.id(), saved);
    }

    @GetMapping("/modules/{id}")
    ModuleView module(@PathVariable @Positive long id) {
        return service.module(id);
    }

    @PutMapping("/modules/{id}")
    ModuleView updateModule(@PathVariable @Positive long id, @Valid @RequestBody ModuleInput input) {
        return service.updateModule(id, input);
    }

    @DeleteMapping("/modules/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteModule(@PathVariable @Positive long id) {
        service.deleteModule(id);
    }

    @GetMapping("/modules/{moduleId}/lessons")
    List<LessonView> lessons(@PathVariable @Positive long moduleId) {
        return service.lessons(moduleId);
    }

    @PostMapping("/modules/{moduleId}/lessons")
    ResponseEntity<LessonView> addLesson(@PathVariable @Positive long moduleId,
            @Valid @RequestBody LessonInput input) {
        var saved = service.addLesson(moduleId, input);
        return created("/api/lessons/" + saved.id(), saved);
    }

    @GetMapping("/lessons/{id}")
    LessonView lesson(@PathVariable @Positive long id) {
        return service.lesson(id);
    }

    @PutMapping("/lessons/{id}")
    LessonView updateLesson(@PathVariable @Positive long id, @Valid @RequestBody LessonInput input) {
        return service.updateLesson(id, input);
    }

    @DeleteMapping("/lessons/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteLesson(@PathVariable @Positive long id) {
        service.deleteLesson(id);
    }

    @GetMapping("/lessons/{lessonId}/materials")
    List<MaterialView> materials(@PathVariable @Positive long lessonId) {
        return service.materials(lessonId);
    }

    @PostMapping("/lessons/{lessonId}/materials")
    ResponseEntity<MaterialView> addMaterial(@PathVariable @Positive long lessonId,
            @Valid @RequestBody MaterialInput input) {
        var saved = service.addMaterial(lessonId, input);
        return created("/api/materials/" + saved.id(), saved);
    }

    @GetMapping("/materials/{id}")
    MaterialView material(@PathVariable @Positive long id) {
        return service.material(id);
    }

    @PutMapping("/materials/{id}")
    MaterialView updateMaterial(@PathVariable @Positive long id, @Valid @RequestBody MaterialInput input) {
        return service.updateMaterial(id, input);
    }

    @DeleteMapping("/materials/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteMaterial(@PathVariable @Positive long id) {
        service.deleteMaterial(id);
    }

    @GetMapping("/courses/{courseId}/sessions")
    List<SessionView> sessions(@PathVariable @Positive long courseId) {
        return service.sessions(courseId);
    }

    @PostMapping("/courses/{courseId}/sessions")
    ResponseEntity<SessionView> addSession(@PathVariable @Positive long courseId,
            @Valid @RequestBody SessionInput input) {
        var saved = service.addSession(courseId, input);
        return created("/api/sessions/" + saved.id(), saved);
    }

    @GetMapping("/sessions/{id}")
    SessionView session(@PathVariable @Positive long id) {
        return service.session(id);
    }

    @PutMapping("/sessions/{id}")
    SessionView updateSession(@PathVariable @Positive long id, @Valid @RequestBody SessionInput input) {
        return service.updateSession(id, input);
    }

    @DeleteMapping("/sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void deleteSession(@PathVariable @Positive long id) {
        service.deleteSession(id);
    }
}
