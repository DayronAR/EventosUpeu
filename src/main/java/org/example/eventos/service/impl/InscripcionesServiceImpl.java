package org.example.eventos.service.impl;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.InscripcionesDTO;
import org.example.eventos.entity.*;
import org.example.eventos.mapper.InscripcionesMapper;
import org.example.eventos.repository.*;
import org.example.eventos.mapper.PagoMapper;
import org.example.eventos.service.InscripcionesService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.time.LocalDateTime;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
@RequiredArgsConstructor
@Transactional
public class InscripcionesServiceImpl implements InscripcionesService {

    private final InscripcionesRepository inscripcionesRepository;
    private final EventoRepository eventoRepository;
    private final UsuariosRepository usuariosRepository;
    private final InscripcionesMapper inscripcionesMapper;
    private final PagoRepository pagoRepository;
    private final PagoMapper pagoMapper;
    private final EstudianteUpeuRepository estudianteUpeuRepository;

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionesDTO> findAll() {
        return inscripcionesMapper.inscripcionEntityToInscripcionDTOs(inscripcionesRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionesDTO> findByUsuarioId(Long usuarioId) {
        return inscripcionesMapper.inscripcionEntityToInscripcionDTOs(inscripcionesRepository.findByUsuario_Id(usuarioId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionesDTO> findByEventoId(Long eventoId) {
        return inscripcionesMapper.inscripcionEntityToInscripcionDTOs(inscripcionesRepository.findByEvento_Id(eventoId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<InscripcionesDTO> findByCodigoEstudiante(String codigoEstudiante) {
        return inscripcionesMapper.inscripcionEntityToInscripcionDTOs(
                inscripcionesRepository.findByCodigoEstudiante(codigoEstudiante)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public InscripcionesDTO findById(Long id) {
        InscripcionesEntity inscripcionesEntity = inscripcionesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscripción no encontrada"));
        return inscripcionesMapper.inscripcionEntityToInscripcionDTO(inscripcionesEntity);
    }

    @Override
    public InscripcionesDTO create(InscripcionesDTO inscripcionesDTO) {
        InscripcionesEntity entity = inscripcionesMapper.inscripcionDTOToInscripcionEntity(inscripcionesDTO);
        bindRelaciones(inscripcionesDTO, entity);
        if (entity.getEvento() == null || entity.getUsuario() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Datos incompletos");
        }
        Long eventoId = entity.getEvento().getId();
        Long usuarioId = entity.getUsuario().getId();
        if (inscripcionesRepository.existsByEvento_IdAndUsuario_Id(eventoId, usuarioId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Inscripción duplicada");
        }
        long count = inscripcionesRepository.countByEvento_Id(eventoId);
        EventoEntity ev = getEvento(eventoId);
        if (ev.getCapacidad() != null && count >= ev.getCapacidad()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Capacidad completa");
        }
        if (Boolean.TRUE.equals(ev.getEsPago())) {
            if (inscripcionesDTO.getMetodoPago() == null || inscripcionesDTO.getNumeroOperacion() == null || inscripcionesDTO.getMetodoPago().isBlank() || inscripcionesDTO.getNumeroOperacion().isBlank()) {
                throw new ResponseStatusException(HttpStatus.PAYMENT_REQUIRED, "Pago requerido Yape 977915791");
            }
        }
        if (entity.getFechaInscripcion() == null) {
            entity.setFechaInscripcion(new Date());
        }
        if (Boolean.TRUE.equals(ev.getEsPago())) {
            entity.setEstado("CONFIRMADO");
            entity.setFechaConfirmacion(new Date());
        }
        InscripcionesEntity save = inscripcionesRepository.save(entity);
        if (Boolean.TRUE.equals(ev.getEsPago())) {
            PagoEntity pago = new PagoEntity();
            pago.setInscripcionId(save.getId());
            pago.setMonto(ev.getPrecio());
            pago.setMetodoPago(inscripcionesDTO.getMetodoPago());
            pago.setNumeroOperacion(inscripcionesDTO.getNumeroOperacion());
            pago.setFechaPago(LocalDateTime.now());
            pago.setEstado("verificado");
            pagoRepository.save(pago);
        }
        return inscripcionesMapper.inscripcionEntityToInscripcionDTO(save);
    }

    @Override
    public InscripcionesDTO update(Long id, InscripcionesDTO inscripcionesDTO) {
        InscripcionesEntity entity = inscripcionesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscripción no encontrada"));

        entity.setCodigoEstudiante(inscripcionesDTO.getCodigoEstudiante());
        entity.setNombreEstudiante(inscripcionesDTO.getNombreEstudiante());
        entity.setApellidosEstudiante(inscripcionesDTO.getApellidosEstudiante());
        entity.setEmailEstudiante(inscripcionesDTO.getEmailEstudiante());
        entity.setEstado(inscripcionesDTO.getEstado());
        entity.setMetodoPago(inscripcionesDTO.getMetodoPago());
        entity.setComprobantePagoURL(inscripcionesDTO.getComprobantePagoURL());
        //entity.setEsInscripcionMasiva(inscripcionesDTO.getEsInscripcionMasiva());
        entity.setFechaInscripcion(inscripcionesDTO.getFechaInscripcion());
        entity.setFechaConfirmacion(inscripcionesDTO.getFechaConfirmacion());
        entity.setUpdatedAt(new Date());

        bindRelaciones(inscripcionesDTO, entity);

        InscripcionesEntity save = inscripcionesRepository.save(entity);
        return inscripcionesMapper.inscripcionEntityToInscripcionDTO(save);
    }

    @Override
    public InscripcionesDTO updateEstado(Long id, String estado) {

        InscripcionesEntity entity = inscripcionesRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada"));

        if ("ASISTIO".equalsIgnoreCase(estado)) {
            entity.setFechaConfirmacion(new Date());
        } else if ("CONFIRMADO".equalsIgnoreCase(estado)) {
            entity.setFechaConfirmacion(null);
        }

        entity.setEstado(estado);

        InscripcionesEntity saved = inscripcionesRepository.save(entity);

        return inscripcionesMapper.inscripcionEntityToInscripcionDTO(saved);
    }





    @Override
    public java.util.List<InscripcionesDTO> updateEstadoBulk(java.util.List<Long> ids, String estado) {
        java.util.List<InscripcionesEntity> entities = inscripcionesRepository.findAllById(ids);
        java.util.List<InscripcionesDTO> result = new java.util.ArrayList<>();
        for (InscripcionesEntity e : entities) {
            e.setEstado(estado);
            e.setUpdatedAt(new java.util.Date());
            InscripcionesEntity saved = inscripcionesRepository.save(e);
            result.add(inscripcionesMapper.inscripcionEntityToInscripcionDTO(saved));
        }
        return result;
    }

    @Override
    public InscripcionesDTO markAsistioFromScan(Long id, Long scannedById) {
        InscripcionesEntity entity = inscripcionesRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Inscripción no encontrada"));
        if (Boolean.TRUE.equals(entity.getQrConsumed())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "QR ya consumido");
        }
        entity.setEstado("ASISTIO");
        entity.setUpdatedAt(new Date());
        entity.setScannedAt(LocalDateTime.now());
        if (scannedById != null) {
            entity.setScannedBy(getUsuario(scannedById));
        }
        entity.setQrConsumed(true);
        InscripcionesEntity saved = inscripcionesRepository.save(entity);
        return inscripcionesMapper.inscripcionEntityToInscripcionDTO(saved);
    }

    @Override
    public void delete(Long id) {
        if (!inscripcionesRepository.existsById(id)) {
            throw new EntityNotFoundException("Inscripción no encontrada");
        }
        inscripcionesRepository.deleteById(id);
    }

    @Override
    public Map<String, Object> createBulk(Long eventoId, List<String> codigos) {

        Map<String, Object> response = new HashMap<>();

        List<String> yaInscritos = new ArrayList<>();
        List<String> noExisten = new ArrayList<>();
        List<InscripcionesDTO> nuevos = new ArrayList<>();

        // cargar evento
        EventoEntity evento = eventoRepository.findById(eventoId)
                .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));

        for (String code : codigos) {

            if (code == null || code.isBlank()) {
                noExisten.add(code);
                continue;
            }

            // buscar usuario
            UsuariosEntity usuario = usuariosRepository.findByCodigoEstudiante(code).orElse(null);

            if (usuario == null) {
                noExisten.add(code);
                continue;
            }

            // validar duplicado
            boolean exists = inscripcionesRepository
                    .existsByEvento_IdAndCodigoEstudiante(eventoId, code);

            if (exists) {
                yaInscritos.add(code);
                continue;
            }

            // crear inscripción nueva
            InscripcionesEntity ins = new InscripcionesEntity();
            ins.setEvento(evento);
            ins.setUsuario(usuario);

            ins.setCodigoEstudiante(code);
            ins.setNombreEstudiante(usuario.getNombre());
            ins.setApellidosEstudiante(usuario.getApellidos());
            ins.setEmailEstudiante(usuario.getEmail());

            ins.setEstado("CONFIRMADO");
            ins.setEsInscripcionMasiva(true);
            ins.setFechaInscripcion(new Date());

            InscripcionesEntity saved = inscripcionesRepository.save(ins);
            nuevos.add(inscripcionesMapper.inscripcionEntityToInscripcionDTO(saved));
        }

        // empaquetar respuesta
        response.put("nuevos", nuevos);
        response.put("yaInscritos", yaInscritos);
        response.put("noExisten", noExisten);

        return response;
    }








    private void bindRelaciones(InscripcionesDTO dto, InscripcionesEntity entity) {
        if (dto.getEventoId() != null) {
            entity.setEvento(getEvento(dto.getEventoId()));
        }
        if (dto.getUsuarioId() != null) {
            entity.setUsuario(getUsuario(dto.getUsuarioId()));
        }
        if (dto.getConfirmadoPorId() != null) {
            entity.setConfirmadoPor(getUsuario(dto.getConfirmadoPorId()));
        }
    }

    private EventoEntity getEvento(Long eventoId) {
        return eventoRepository.findById(eventoId)
                .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));
    }

    private UsuariosEntity getUsuario(Long usuarioId) {
        return usuariosRepository.findById(usuarioId)
                .orElseThrow(() -> new EntityNotFoundException("Usuario no encontrado"));
    }
}
