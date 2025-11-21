package org.example.eventos.service;

import org.example.eventos.dto.InscripcionesDTO;

import java.util.List;
import java.util.Map;

public interface InscripcionesService {

    List<InscripcionesDTO> findAll();

    InscripcionesDTO findById(Long id);

    InscripcionesDTO create(InscripcionesDTO inscripcionesDTO);

    InscripcionesDTO update(Long id, InscripcionesDTO inscripcionesDTO);

    void delete(Long id);

    Map<String, Object> createBulk(Long eventoId, List<String> codigos);


    List<InscripcionesDTO> findByUsuarioId(Long usuarioId);
    List<InscripcionesDTO> findByEventoId(Long eventoId);
    List<InscripcionesDTO> findByCodigoEstudiante(String codigoEstudiante);

    InscripcionesDTO updateEstado(Long id, String estado);

    List<InscripcionesDTO> updateEstadoBulk(List<Long> ids, String estado);

    InscripcionesDTO markAsistioFromScan(Long id, Long scannedById);
}
