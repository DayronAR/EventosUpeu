package org.example.eventos.controller;

import org.example.eventos.dto.MetodoPagoEventoDTO;
import org.example.eventos.service.MetodoPagoEventoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/metodo-pagos-eventos")
public class MetodoPagoEventoController {

    @Autowired
    private MetodoPagoEventoService metodoPagoEventoService;

    @GetMapping
    public List<MetodoPagoEventoDTO> findAll(@RequestParam(value = "eventoId", required = false) Long eventoId) {
        if (eventoId != null) {
            return metodoPagoEventoService.findByEventoId(eventoId);
        }
        return metodoPagoEventoService.findAll();
    }

    @GetMapping("/{id}")
    public MetodoPagoEventoDTO findById(@PathVariable Long id) {
        return metodoPagoEventoService.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public MetodoPagoEventoDTO create(@RequestBody MetodoPagoEventoDTO metodoPagoEventoDTO) {
        return metodoPagoEventoService.create(metodoPagoEventoDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public MetodoPagoEventoDTO update(@PathVariable Long id, @RequestBody MetodoPagoEventoDTO metodoPagoEventoDTO) {
        return metodoPagoEventoService.update(id, metodoPagoEventoDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public void delete(@PathVariable Long id) {
        metodoPagoEventoService.delete(id);
    }
}
