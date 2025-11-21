package org.example.eventos.service.impl;

import jakarta.persistence.EntityNotFoundException;
import org.example.eventos.dto.EventoDTO;
import org.example.eventos.entity.EventoEntity;
import org.example.eventos.mapper.EventoMapper;
import org.example.eventos.repository.EventoRepository;
import org.example.eventos.repository.FechaeventoRepository;
import org.example.eventos.service.EventoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventoServiceImpl implements EventoService {

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private EventoMapper eventoMapper;

    @Autowired
    private FechaeventoRepository fechaeventoRepository;

    @Override
    public List<EventoDTO> listarTodos() {
        return eventoMapper.eventosEntitiesAEventoDTOs(eventoRepository.findAll());
    }

    @Override
    public EventoDTO obtenerPorId(Long id) {
        EventoEntity eventoEntity = eventoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));
        return eventoMapper.eventoEntityAEventoDTO(eventoEntity);
    }

    @Override
    public EventoDTO crear(EventoDTO eventoDTO) {
        EventoEntity eventoEntity = eventoMapper.EventoDTOAEventoEntity(eventoDTO);
        if (eventoEntity.getNombre() == null || eventoEntity.getNombre().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre requerido");
        }
        if (eventoEntity.getUbicacion() == null || eventoEntity.getUbicacion().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ubicación requerida");
        }
        if (eventoEntity.getCapacidad() == null || eventoEntity.getCapacidad() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacidad inválida");
        }
        if (eventoEntity.getTipo() == null || !java.util.Set.of("ACADEMICO","CULTURAL","DEPORTIVO","ADMINISTRATIVO","SOCIAL").contains(eventoEntity.getTipo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo inválido");
        }
        boolean pago = Boolean.TRUE.equals(eventoEntity.getEsPago());
        double precio = eventoEntity.getPrecio() == null ? 0.0 : eventoEntity.getPrecio();
        if (pago && precio <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Precio inválido para evento de pago");
        }
        if (!pago && precio != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Precio debe ser 0 para evento gratuito");
        }
        if (eventoEntity.getImagenUrl() != null && !eventoEntity.getImagenUrl().isBlank()) {
            String url = eventoEntity.getImagenUrl().trim();
            if (!url.matches("^(https?://).+")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "imagenUrl inválida");
            }
        }
        if (eventoEntity.getCreadoPorId() == null) {
            org.springframework.security.core.Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
            if (auth != null && auth.getPrincipal() instanceof org.example.eventos.security.model.UsuarioPrincipal up) {
                eventoEntity.setCreadoPorId(up.getId());
            }
        }
        if (Boolean.TRUE.equals(eventoEntity.getEstado())) {
            if (eventoEntity.getUbicacion() == null || eventoEntity.getUbicacion().trim().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Ubicación requerida para publicar");
            }
            throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Debe configurar fechas antes de publicar");
        }
        EventoEntity guardado = eventoRepository.save(eventoEntity);
        return eventoMapper.eventoEntityAEventoDTO(guardado);
    }

    @Override
    public EventoDTO actualizar(Long id, EventoDTO eventoDTO) {
        EventoEntity eventoEntity = eventoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Evento no encontrado"));

        // 🔹 Actualiza solo los campos editables
        eventoEntity.setNombre(eventoDTO.getNombre());
        eventoEntity.setDescripcion(eventoDTO.getDescripcion());
        eventoEntity.setTipo(eventoDTO.getTipo());
        eventoEntity.setCategoria(eventoDTO.getCategoria());
        eventoEntity.setUbicacion(eventoDTO.getUbicacion());
        eventoEntity.setCapacidad(eventoDTO.getCapacidad());
        eventoEntity.setEsPago(eventoDTO.getEsPago());
        eventoEntity.setPrecio(eventoDTO.getPrecio());
        eventoEntity.setImagenUrl(eventoDTO.getImagenUrl());
        eventoEntity.setEstado(eventoDTO.getEstado());
        eventoEntity.setActualizadoPorId(eventoDTO.getActualizadoPorId());

        // Validaciones
        if (eventoEntity.getNombre() == null || eventoEntity.getNombre().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Nombre requerido");
        }
        if (eventoEntity.getUbicacion() == null || eventoEntity.getUbicacion().trim().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ubicación requerida");
        }
        if (eventoEntity.getCapacidad() == null || eventoEntity.getCapacidad() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Capacidad inválida");
        }
        if (eventoEntity.getTipo() == null || !java.util.Set.of("ACADEMICO","CULTURAL","DEPORTIVO","ADMINISTRATIVO","SOCIAL").contains(eventoEntity.getTipo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tipo inválido");
        }
        boolean pagoU = Boolean.TRUE.equals(eventoEntity.getEsPago());
        double precioU = eventoEntity.getPrecio() == null ? 0.0 : eventoEntity.getPrecio();
        if (pagoU && precioU <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Precio inválido para evento de pago");
        }
        if (!pagoU && precioU != 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Precio debe ser 0 para evento gratuito");
        }
        if (eventoEntity.getImagenUrl() != null && !eventoEntity.getImagenUrl().isBlank()) {
            String url = eventoEntity.getImagenUrl().trim();
            if (!url.matches("^(https?://).+")) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "imagenUrl inválida");
            }
        }

        // 🔸 Actualiza la fecha de modificación automáticamente
        eventoEntity.setUpdatedAt(LocalDateTime.now());

        // 🔸 No tocar la fecha de creación (la mantiene Hibernate)
        if (Boolean.TRUE.equals(eventoEntity.getEstado())) {
            if (eventoEntity.getUbicacion() == null || eventoEntity.getUbicacion().trim().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Ubicación requerida para publicar");
            }
            if (fechaeventoRepository.findByEvento_Id(eventoEntity.getId()).isEmpty()) {
                throw new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY, "Debe configurar fechas antes de publicar");
            }
        }
        EventoEntity actualizado = eventoRepository.save(eventoEntity);

        return eventoMapper.eventoEntityAEventoDTO(actualizado);
    }




    @Override
    public void eliminar(Long id) {
        EventoEntity evento = eventoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Evento no encontrado") );
        eventoRepository.delete(evento);
    }
}
