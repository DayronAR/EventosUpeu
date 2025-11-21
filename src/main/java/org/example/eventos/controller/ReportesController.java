package org.example.eventos.controller;

import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.AsistenciaDTO;
import org.example.eventos.dto.InscripcionesDTO;
import org.example.eventos.service.AsistenciaService;
import org.example.eventos.service.InscripcionesService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/reportes/eventos")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class ReportesController {

    private final InscripcionesService inscripcionesService;
    private final AsistenciaService asistenciaService;

    @GetMapping("/{id}/inscripciones")
    public ResponseEntity<byte[]> inscripcionesCsv(@PathVariable("id") Long eventoId) {
        List<InscripcionesDTO> data = inscripcionesService.findByEventoId(eventoId);
        String header = "id,eventoId,usuarioId,codigoEstudiante,nombreEstudiante,apellidosEstudiante,emailEstudiante,estado,metodoPago,fechaInscripcion\n";
        String rows = data.stream().map(d -> String.join(",",
                safe(d.getId()), safe(d.getEventoId()), safe(d.getUsuarioId()),
                safe(d.getCodigoEstudiante()), safe(d.getNombreEstudiante()), safe(d.getApellidosEstudiante()),
                safe(d.getEmailEstudiante()), safe(d.getEstado()), safe(d.getMetodoPago()), safe(d.getFechaInscripcion()))).collect(Collectors.joining("\n"));
        byte[] csv = (header + rows).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=inscripciones_" + eventoId + ".csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv);
    }

    @GetMapping("/{id}/asistencias")
    public ResponseEntity<byte[]> asistenciasCsv(@PathVariable("id") Long eventoId) {
        List<AsistenciaDTO> data = asistenciaService.listarPorEventoId(eventoId);
        String header = "id,inscripcionId,registradoPorId,fechaHoraRegistro,metodoRegistro,notas\n";
        String rows = data.stream().map(d -> String.join(",",
                safe(d.getId()), safe(d.getInscripcionId()), safe(d.getRegistradoPorId()),
                safe(d.getFechaHoraRegistro()), safe(d.getMetodoRegistro()), safe(d.getNotas()))).collect(Collectors.joining("\n"));
        byte[] csv = (header + rows).getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=asistencias_" + eventoId + ".csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv);
    }

    private String safe(Object o) {
        if (o == null) return "";
        String s = String.valueOf(o).replace("\n", " ").replace("\r", " ");
        return s.contains(",") ? '"' + s.replace("\"", "'") + '"' : s;
    }
}