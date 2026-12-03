package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.support;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Helper de soporte para estandarizar respuestas HTTP en los adaptadores REST.
 */
@Component
public class ApiResponseSupport {

    public <T> ResponseEntity<T> ok(T body) {
        return ResponseEntity.ok(body);
    }

    public <T> ResponseEntity<List<T>> okList(List<T> items) {
        return ResponseEntity.ok(items);
    }

    public <T> ResponseEntity<T> created(T body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    public ResponseEntity<Void> noContent() {
        return ResponseEntity.noContent().build();
    }
}
