package org.example.eventos.controller;

import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.InscripcionesDTO;
import org.example.eventos.dto.InscripcionesBulkRequest;
import org.example.eventos.dto.RegistroMasivoRequest;
import org.example.eventos.dto.RegistroMasivoResponse;
import org.example.eventos.repository.UsuariosRepository;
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
    private final UsuariosRepository usuariosRepository;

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

    //@PutMapping("/{id}")
    @PatchMapping("/{id}")
    public InscripcionesDTO patchEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        String estado = body.get("estado");
        return inscripcionesService.updateEstado(id, estado);
    }





    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public void deleteInscripcion(@PathVariable Long id) {
        inscripcionesService.delete(id);
    }


    // ------------------------------------------------------
    // REGISTRO MASIVO (OK)
    // ------------------------------------------------------

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public Map<String, Object> createBulk(@RequestBody InscripcionesBulkRequest request) {
        return inscripcionesService.createBulk(request.getEventoId(), request.getCodigos());
    }



    // ------------------------------------------------------
    // QR
    // ------------------------------------------------------

    @PostMapping("/{id}/qr")
    @PreAuthorize("isAuthenticated()")
    public Map<String, Object> issueQr(@PathVariable Long id) {
        InscripcionesDTO dto = inscripcionesService.findById(id);
        long ttlMs = 10 * 60 * 1000L;

        Map<String, Object> claims = Map.of(
                "inscripcionId", dto.getId(),
                "eventoId", dto.getEventoId(),
                "codigoEstudiante", dto.getCodigoEstudiante()
        );

        String token = jwtUtils.generateTokenWithTtl(claims, "qr-inscripcion", ttlMs);

        return Map.of(
                "payload", token,
                "expiresAt", new java.util.Date(System.currentTimeMillis() + ttlMs)
        );
    }

    @PostMapping("/scan")
    @PreAuthorize("hasAnyRole('ADMIN','COORDINADOR')")
    public InscripcionesDTO scanQr(@RequestBody Map<String, Object> body) {
        String payload = String.valueOf(body.get("payload"));
        Claims claims = jwtUtils.parseClaims(payload);

        Long inscId = Long.valueOf(String.valueOf(claims.get("inscripcionId")));

        var auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();

        Long scannedById = null;
        if (auth != null && auth.getPrincipal() instanceof org.example.eventos.security.model.UsuarioPrincipal up) {
            scannedById = up.getId();
        }

        return inscripcionesService.markAsistioFromScan(inscId, scannedById);
    }


    // ------------------------------------------------------
    // VALIDACIÓN MASIVA (YA FUNCIONA)
    // ------------------------------------------------------

    @PostMapping("/validar-masivo")
    public ResponseEntity<RegistroMasivoResponse> validarCodigos(@RequestBody RegistroMasivoRequest request) {

        List<String> codigos = request.getCodigos();
        List<String> validos = new ArrayList<>();
        List<String> invalidos = new ArrayList<>();

        for (String codigo : codigos) {
            if (codigo == null || codigo.isBlank()) {
                invalidos.add(codigo);
                continue;
            }

            boolean existe = usuariosRepository.existsByCodigoEstudiante(codigo);

            if (existe) validos.add(codigo);
            else invalidos.add(codigo);
        }

        RegistroMasivoResponse response = new RegistroMasivoResponse(
                validos,
                invalidos,
                validos.size()
        );

        return ResponseEntity.ok(response);
    }

}
