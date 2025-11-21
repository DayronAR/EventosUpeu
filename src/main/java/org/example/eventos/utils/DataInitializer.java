package org.example.eventos.utils;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.example.eventos.entity.UsuariosEntity;
import org.example.eventos.repository.UsuariosRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void seedAdminUser() {
        String adminEmail = "admin@eventos.com";
        if (usuariosRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }

        UsuariosEntity admin = new UsuariosEntity();
        admin.setNombre("Admin");
        admin.setApellidos("Eventos");
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode("Admin123*"));
        admin.setRol("ADMIN");
        admin.setCodigoEstudiante("0000000");
        admin.setActivo(true);
        usuariosRepository.save(admin);
    }
}
