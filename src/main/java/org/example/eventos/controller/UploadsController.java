package org.example.eventos.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/uploads")
@CrossOrigin(origins = "http://localhost:4200")
public class UploadsController {

    @PostMapping
    public ResponseEntity<Map<String, String>> upload(@RequestParam("file") MultipartFile file) throws IOException {
        String original = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename();
        String clean = original.replaceAll("[^a-zA-Z0-9._-]", "_");
        String filename = Instant.now().toEpochMilli() + "_" + clean;
        Path dir = Paths.get("uploads");
        Files.createDirectories(dir);
        Path target = dir.resolve(filename);
        Files.write(target, file.getBytes());
        return ResponseEntity.ok(Map.of("imagenUrl", "/uploads/" + filename));
    }
}