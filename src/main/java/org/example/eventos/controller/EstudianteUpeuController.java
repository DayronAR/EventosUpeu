package org.example.eventos.controller;

import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.EstudianteUpeuDTO;
import org.example.eventos.service.EstudianteUpeuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/estudiantes-upeu")
@RequiredArgsConstructor
public class EstudianteUpeuController {

    private final EstudianteUpeuService service;

    @GetMapping
    public ResponseEntity<List<EstudianteUpeuDTO>> getAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{codigo}")
    public ResponseEntity<EstudianteUpeuDTO> getByCodigo(@PathVariable Long codigo) {
        return ResponseEntity.ok(service.findByCodigo(codigo));
    }

    @GetMapping("/by-email/{email}")
    public ResponseEntity<EstudianteUpeuDTO> getByEmail(@PathVariable String email) {
        return ResponseEntity.ok(service.findByEmail(email));
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<EstudianteUpeuDTO> getByEmailAlt(@PathVariable String email) {
        return ResponseEntity.ok(service.findByEmail(email));
    }

    @PostMapping
    public ResponseEntity<EstudianteUpeuDTO> create(@RequestBody EstudianteUpeuDTO dto) {
        return ResponseEntity.ok(service.create(dto));
    }

    @PutMapping("/{codigo}")
    public ResponseEntity<EstudianteUpeuDTO> update(@PathVariable Long codigo, @RequestBody EstudianteUpeuDTO dto) {
        return ResponseEntity.ok(service.update(codigo, dto));
    }

    @DeleteMapping("/{codigo}")
    public ResponseEntity<Void> delete(@PathVariable Long codigo) {
        service.delete(codigo);
        return ResponseEntity.noContent().build();
    }
}
