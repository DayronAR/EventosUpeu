package org.example.eventos.repository;

import org.example.eventos.entity.AsistenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AsistenciaRepository extends JpaRepository<AsistenciaEntity,Long> {
    java.util.List<AsistenciaEntity> findByInscripcion_Evento_Id(Long eventoId);
    java.util.List<AsistenciaEntity> findByInscripcion_Id(Long inscripcionId);
}
