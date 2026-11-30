package ru.ormcourse.academy.web;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.ormcourse.academy.dto.AccountData.*;
import ru.ormcourse.academy.service.AccountService;

import java.util.List;

import static ru.ormcourse.academy.web.HttpResponses.created;

@RestController
@RequestMapping("/api")
class AccountController {
    private final AccountService service;

    AccountController(AccountService service) {
        this.service = service;
    }

    @GetMapping("/users")
    List<UserView> list() {
        return service.list();
    }

    @PostMapping("/users")
    ResponseEntity<UserView> create(@Valid @RequestBody NewUser input) {
        var saved = service.create(input);
        return created("/api/users/" + saved.id(), saved);
    }

    @GetMapping("/users/{id}")
    UserView get(@PathVariable @Positive long id) {
        return service.get(id);
    }

    @PutMapping("/users/{id}")
    UserView update(@PathVariable @Positive long id, @Valid @RequestBody UserUpdate input) {
        return service.update(id, input);
    }

    @DeleteMapping("/users/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable @Positive long id) {
        service.delete(id);
    }

    @GetMapping("/users/{id}/profile")
    ProfileView profile(@PathVariable @Positive long id) {
        return service.profile(id);
    }

    @PutMapping("/users/{id}/profile")
    ProfileView updateProfile(@PathVariable @Positive long id, @Valid @RequestBody ProfileInput input) {
        return service.updateProfile(id, input);
    }

    @DeleteMapping("/users/{id}/profile")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void removeProfile(@PathVariable @Positive long id) {
        service.removeProfile(id);
    }
}
