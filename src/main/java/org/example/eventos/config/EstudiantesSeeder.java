package org.example.eventos.config;

import lombok.RequiredArgsConstructor;
import org.example.eventos.entity.EstudianteUpeuEntity;
import org.example.eventos.repository.EstudianteUpeuRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class    EstudiantesSeeder implements CommandLineRunner {

    private final EstudianteUpeuRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() != 0) return;

        String[] nombres = {"Juan", "María", "Luis", "Ana", "Carlos", "Sofía", "Pedro", "Lucía", "Miguel", "Valeria", "José", "Camila", "Diego", "Daniela", "Jorge", "Paola", "Andrés", "Fernanda", "Raúl", "Natalia"};
        String[] apellidos = {"Pérez", "García", "Ramírez", "Torres", "Flores", "Rojas", "Castillo", "Vargas", "Mendoza", "Cruz", "Sánchez", "Gómez", "Fernández", "Silva", "Jiménez", "Ruiz", "Morales", "Herrera", "Aguilar", "Salazar"};
        String[] facultades = {"Ingeniería", "Administración", "Ciencias de la Salud", "Educación", "Arquitectura"};
        String[] escuelas = {"Sistemas", "Industrial", "Civil", "Contabilidad", "Marketing", "Enfermería", "Medicina", "Inicial", "Arquitectura"};
        String[] semestres = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

        List<EstudianteUpeuEntity> batch = new ArrayList<>();
        for (int i = 0; i < 20; i++) {
            EstudianteUpeuEntity e = new EstudianteUpeuEntity();
            String nom = nombres[i % nombres.length];
            String ape = apellidos[i % apellidos.length];
            e.setNombre(nom);
            e.setApellidos(ape);
            e.setEmail(slug(nom) + "." + slug(ape) + (i + 1) + "@upeu.edu.pe");
            e.setFacultad(facultades[i % facultades.length]);
            e.setEscuelaProfesional(escuelas[i % escuelas.length]);
            e.setSemestre(semestres[i % semestres.length]);
            e.setTelefono(String.format("%09d", 900000000L + i));
            e.setEstado(true);
            batch.add(e);
        }
        repository.saveAll(batch);
    }

    private String slug(String s) {
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
        n = n.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return n.toLowerCase().replaceAll("[^a-z0-9]", "");
    }
}