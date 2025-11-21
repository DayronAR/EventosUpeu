package org.example.eventos.repository;

import org.example.eventos.entity.PagoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PagoRepository extends JpaRepository <PagoEntity, Long> {
    java.util.List<PagoEntity> findByInscripcion_Id(Long inscripcionId);
    java.util.List<PagoEntity> findByInscripcion_Evento_Id(Long eventoId);
}
