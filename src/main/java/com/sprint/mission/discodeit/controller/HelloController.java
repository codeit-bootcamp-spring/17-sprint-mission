package com.sprint.mission.discodeit.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/hellos")
public class HelloController {

    @GetMapping(path = "/{name}")
    public Map<String, String> find(@PathVariable("name") String name) {
        return Map.of("message", "Hello, " + name + "!");
    }

    @DeleteMapping(path = "/{name}")
    public ResponseEntity<Void> delete(@PathVariable("name") String name) {
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
