package org.example.eventos.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {
    private String token;
    private long expiresIn;
    private Long userId;
    private String email;
    private String nombre;
    private String rol;
    private String codigoEstudiante;
    private String apellidos;
}

