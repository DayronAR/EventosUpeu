package org.example.eventos.controller;

import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.InscripcionesDTO;
import org.example.eventos.dto.InscripcionesBulkRequest;
import org.example.eventos.dto.RegistroMasivoRequest;
import org.example.eventos.dto.RegistroMasivoResponse;
import org.example.eventos.repository.EstudianteUpeuRepository;
import org.example.eventos.service.InscripcionesService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.example.eventos.security.jwt.JwtUtils;
import io.jsonwebtoken.Claims;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/inscripciones")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class InscripcionesController {

    private final InscripcionesService inscripcionesService;
    private final JwtUtils jwtUtils;

    // IMPORTANTE → agregar este repo para validar los códigos
    private final EstudianteUpeuRepository estudianteRepository;

    // ------------------------------------------------------
    // CRUD BASE
    // ------------------------------------------------------

    @GetMapping
    public List<InscripcionesDTO> getAllInscripciones(
            @RequestParam(value = "usuarioId", required = false) Long usuarioId,
            @RequestParam(value = "eventoId", required = false) Long eventoId,
            @RequestParam(value = "codigoEstudiante", required = false) String codigoEstudiante) {

        if (usuarioId != null && eventoId != null) {
            return inscripcionesService.findByEventoId(eventoId).stream()
                    .filter(i -> usuarioId.equals(i.getUsuarioId()))
                    .toList();
        }
        if (usuarioId != null) {
            return inscripcionesService.findByUsuarioId(usuarioId);
        }
        if (codigoEstudiante != null && !codigoEstudiante.isBlank()) {
            return inscripcionesService.findByCodigoEstudiante(codigoEstudiante);
        }
        if (eventoId != null) {
            return inscripcionesService.findByEventoId(eventoId);
        }
        return inscripcionesService.findAll();
    }

    @GetMapping("/{id}")
    public InscripcionesDTO getInscripcionById(@PathVariable Long id) {
        return inscripcionesService.findById(id);
    }

    @PostMapping
    public InscripcionesDTO createInscripcion(@RequestBody InscripcionesDTO inscripcionesDTO) {
        return inscripcionesService.create(inscripcionesDTO);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public InscripcionesDTO updateInscripcion(@PathVariable Long id, @RequestBody InscripcionesDTO inscripcionesDTO) {
        return inscripcionesService.update(id, inscripcionesDTO);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public void deleteInscripcion(@PathVariable Long id) {
        inscripcionesService.delete(id);
    }

    // ------------------------------------------------------
    // BULK
    // ------------------------------------------------------

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public List<InscripcionesDTO> createBulk(@RequestBody InscripcionesBulkRequest request) {
        return inscripcionesService.createBulk(request.getEventoId(), request.getCodigos());
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public InscripcionesDTO patchEstado(@PathVariable Long id, @RequestBody Map<String, String> body) {
        String estado = body.get("estado");
        return inscripcionesService.updateEstado(id, estado);
    }

    @PatchMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public List<InscripcionesDTO> patchEstadoBulk(@RequestBody Map<String, Object> body) {
        Object idsObj = body.get("ids");
        String estado = String.valueOf(body.get("estado"));

        List<Long> ids = new ArrayList<>();
        if (idsObj instanceof List<?> list) {
            for (Object o : list) {
                ids.add(Long.valueOf(String.valueOf(o)));
            }
        }
        return inscripcionesService.updateEstadoBulk(ids, estado);
    }

    // ------------------------------------------------------
    // QR
    // ------------------------------------------------------

    @PostMapping("/{id}/qr")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> issueQr(@PathVariable Long id) {
        InscripcionesDTO dto = inscripcionesService.findById(id);
        long ttlMs = 10 * 60 * 1000L;

        Map<String, Object> claims = new java.util.HashMap<>();
        claims.put("inscripcionId", dto.getId());
        claims.put("eventoId", dto.getEventoId());
        claims.put("codigoEstudiante", dto.getCodigoEstudiante());

        String token = jwtUtils.generateTokenWithTtl(claims, "qr-inscripcion", ttlMs);

        Map<String, Object> res = new java.util.HashMap<>();
        res.put("payload", token);
        res.put("expiresAt", new java.util.Date(System.currentTimeMillis() + ttlMs));

        return res;
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public InscripcionesDTO scanQr(@RequestBody Map<String, Object> body) {
        String payload = String.valueOf(body.get("payload"));
        Claims claims = jwtUtils.parseClaims(payload);

        Long inscId = Long.valueOf(String.valueOf(claims.get("inscripcionId")));

        org.springframework.security.core.Authentication auth =
                org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();

        Long scannedById = null;
        if (auth != null && auth.getPrincipal() instanceof org.example.eventos.security.model.UsuarioPrincipal up) {
            scannedById = up.getId();
        }

        return inscripcionesService.markAsistioFromScan(inscId, scannedById);
    }

    // ------------------------------------------------------
    // VALIDAR CÓDIGOS MASIVOS (REGISTRO MASIVO)
    // ------------------------------------------------------

    @PostMapping("/validar-masivo")
    public ResponseEntity<RegistroMasivoResponse> validarCodigos(@RequestBody RegistroMasivoRequest request) {

        List<String> codigos = request.getCodigos();
        List<String> validos = new ArrayList<>();
        List<String> invalidos = new ArrayList<>();

        for (String codigo : codigos) {

            Long codigoLong;

            // Validar que sea número
            try {
                codigoLong = Long.valueOf(codigo);
            } catch (Exception e) {
                invalidos.add(codigo);
                continue;
            }

            // Validar existencia en BD
            if (estudianteRepository.existsByCodigoEstudiante(codigoLong)) {
                validos.add(codigo);
            } else {
                invalidos.add(codigo);
            }
        }

        RegistroMasivoResponse response = new RegistroMasivoResponse(
                validos,
                invalidos,
                validos.size()
        );

        return ResponseEntity.ok(response);
    }

}
