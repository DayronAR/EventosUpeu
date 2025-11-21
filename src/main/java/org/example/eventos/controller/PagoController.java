package org.example.eventos.controller;

import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.PagoDTO;
import org.example.eventos.service.PagoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final PagoService pagoService;

    @GetMapping
    private List<PagoDTO> findAll(@RequestParam(value = "eventoId", required = false) Long eventoId,
                                  @RequestParam(value = "inscripcionId", required = false) Long inscripcionId) {
        if (eventoId != null) {
            return pagoService.findByEventoId(eventoId);
        }
        if (inscripcionId != null) {
            return pagoService.findByInscripcionId(inscripcionId);
        }
        return pagoService.findAll();
    }

    @GetMapping("/{id}")
    private PagoDTO findById(@PathVariable Long id) {
        return pagoService.findById(id);
    }

    @PostMapping
    private PagoDTO create(@RequestBody PagoDTO pagoDTO) {
        return pagoService.create(pagoDTO);
    }

    @PutMapping("/{id}")
    private PagoDTO update(@PathVariable Long id, @RequestBody PagoDTO pagoDTO) {
        return pagoService.update(id, pagoDTO);
    }

    @DeleteMapping("/{id}")
    private void delete(@PathVariable Long id) {
        pagoService.delete(id);
    }

    @GetMapping("/config")
    private java.util.Map<String, String> config() {
        return java.util.Map.of("yapeNumber", "977915791");
    }
}
