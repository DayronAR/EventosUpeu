package org.example.eventos.repository;

import org.example.eventos.entity.EstudianteUpeuEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EstudianteUpeuRepository extends JpaRepository<EstudianteUpeuEntity, Long> {
    java.util.Optional<EstudianteUpeuEntity> findByEmailIgnoreCase(String email);


    boolean existsByCodigoEstudiante(Long codigoEstudiante);

    Optional<EstudianteUpeuEntity> findByCodigoEstudiante(Long codigoEstudiante);
}
