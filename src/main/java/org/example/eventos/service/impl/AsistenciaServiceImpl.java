package org.example.eventos.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.AsistenciaDTO;
import org.example.eventos.entity.AsistenciaEntity;
import org.example.eventos.entity.InscripcionesEntity;
import org.example.eventos.entity.UsuariosEntity;
import org.example.eventos.mapper.AsistenciaMapper;
import org.example.eventos.repository.AsistenciaRepository;
import org.example.eventos.repository.InscripcionesRepository;
import org.example.eventos.repository.UsuariosRepository;
import org.example.eventos.service.AsistenciaService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AsistenciaServiceImpl implements AsistenciaService {

    private final AsistenciaRepository asistenciaRepository;
    private final InscripcionesRepository inscripcionesRepository;
    private final UsuariosRepository usuariosRepository;
    private final AsistenciaMapper asistenciaMapper;

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaDTO> listarTodos() {
        return asistenciaMapper.asistenciaEntitiesAAsistenciaDTOs(asistenciaRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaDTO> listarPorEventoId(Long eventoId) {
        return asistenciaMapper.asistenciaEntitiesAAsistenciaDTOs(asistenciaRepository.findByInscripcion_Evento_Id(eventoId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AsistenciaDTO> listarPorInscripcionId(Long inscripcionId) {
        return asistenciaMapper.asistenciaEntitiesAAsistenciaDTOs(asistenciaRepository.findByInscripcion_Id(inscripcionId));
    }

    @Override
    @Transactional(readOnly = true)
    public AsistenciaDTO obtenerPorId(Long id) {
        AsistenciaEntity asistenciaEntity = asistenciaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Asistencia no encontrada"));
        return asistenciaMapper.asistenciaEntityAAsistenciaDTO(asistenciaEntity);
    }

    @Override
    public AsistenciaDTO crear(AsistenciaDTO asistenciaDTO) {
        AsistenciaEntity asistenciaEntity = asistenciaMapper.AsistenciaDTOAAsistenciaEntity(asistenciaDTO);
        asistenciaEntity.setInscripcion(getInscripcion(asistenciaDTO.getInscripcionId()));
        asistenciaEntity.setUsuario(getUsuario(asistenciaDTO.getRegistradoPorId()));
        AsistenciaEntity guardado = asistenciaRepository.save(asistenciaEntity);
        return asistenciaMapper.asistenciaEntityAAsistenciaDTO(guardado);
    }

    @Override
    public AsistenciaDTO actualizar(Long id, AsistenciaDTO asistenciaDTO) {
        AsistenciaEntity asistenciaEntity = asistenciaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Asistencia no encontrada"));

        asistenciaEntity.setFechaHoraRegistro(asistenciaDTO.getFechaHoraRegistro());
        asistenciaEntity.setMetodoRegistro(asistenciaDTO.getMetodoRegistro());
        asistenciaEntity.setNotas(asistenciaDTO.getNotas());

        if (asistenciaDTO.getInscripcionId() != null) {
            asistenciaEntity.setInscripcion(getInscripcion(asistenciaDTO.getInscripcionId()));
        }
        if (asistenciaDTO.getRegistradoPorId() != null) {
            asistenciaEntity.setUsuario(getUsuario(asistenciaDTO.getRegistradoPorId()));
        }

        AsistenciaEntity actualizado = asistenciaRepository.save(asistenciaEntity);
        return asistenciaMapper.asistenciaEntityAAsistenciaDTO(actualizado);
    }

    @Override
    public void eliminar(Long id) {
        if (!asistenciaRepository.existsById(id)) {
            throw new EntityNotFoundException("Asistencia no encontrada");
        }
        asistenciaRepository.deleteById(id);
    }

    private InscripcionesEntity getInscripcion(Long id) {
        return inscripcionesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscripción no encontrada"));
    }

    private UsuariosEntity getUsuario(Long id) {
        return usuariosRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
    }
}