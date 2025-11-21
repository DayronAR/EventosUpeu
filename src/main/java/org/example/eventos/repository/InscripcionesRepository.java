package org.example.eventos.repository;

import org.example.eventos.entity.InscripcionesEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InscripcionesRepository extends JpaRepository<InscripcionesEntity, Long> {

    long countByEvento_Id(Long eventoId);
    boolean existsByEvento_IdAndUsuario_Id(Long eventoId, Long usuarioId);
    java.util.List<InscripcionesEntity> findByUsuario_Id(Long usuarioId);
    java.util.List<InscripcionesEntity> findByEvento_Id(Long eventoId);
    java.util.List<InscripcionesEntity> findByCodigoEstudiante(String codigoEstudiante);

    boolean existsByEvento_IdAndCodigoEstudiante(Long eventoId, String codigoEstudiante);


}
