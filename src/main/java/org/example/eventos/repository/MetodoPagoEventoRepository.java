package org.example.eventos.repository;

import org.example.eventos.entity.MetodoPagoEventoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetodoPagoEventoRepository extends JpaRepository<MetodoPagoEventoEntity, Long> {
    java.util.List<MetodoPagoEventoEntity> findByEvento_Id(Long eventoId);
}
