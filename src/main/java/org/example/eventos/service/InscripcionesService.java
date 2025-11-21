package org.example.eventos.service;

import org.example.eventos.dto.InscripcionesDTO;

import java.util.List;

public interface InscripcionesService {

    List<InscripcionesDTO> findAll();

    InscripcionesDTO findById(Long id);

    InscripcionesDTO create(InscripcionesDTO inscripcionesDTO);

    InscripcionesDTO update(Long id, InscripcionesDTO inscripcionesDTO);

    void delete(Long id);

    List<InscripcionesDTO> createBulk(Long eventoId, List<String> codigos);

    List<InscripcionesDTO> findByUsuarioId(Long usuarioId);
    List<InscripcionesDTO> findByEventoId(Long eventoId);
    List<InscripcionesDTO> findByCodigoEstudiante(String codigoEstudiante);

    InscripcionesDTO updateEstado(Long id, String estado);
    List<InscripcionesDTO> updateEstadoBulk(List<Long> ids, String estado);
    InscripcionesDTO markAsistioFromScan(Long id, Long scannedById);
}
