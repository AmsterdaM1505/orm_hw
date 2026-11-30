package ru.ormcourse.academy.web;

import org.springframework.http.ResponseEntity;

import java.net.URI;

final class HttpResponses {
    private HttpResponses() {
    }

    static <T> ResponseEntity<T> created(String location, T body) {
        return ResponseEntity.created(URI.create(location)).body(body);
    }
}
