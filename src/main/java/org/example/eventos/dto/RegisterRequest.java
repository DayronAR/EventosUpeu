package org.example.eventos.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class RegisterRequest {

    @NotBlank
    private String nombre;

    @NotBlank
    private String apellidos;

    @NotBlank
    @jakarta.validation.constraints.Pattern(regexp = "^\\d{7,8}$", message = "Código inválido")
    private String codigoEstudiante;

    @NotBlank
    @jakarta.validation.constraints.Pattern(regexp = "^[A-Za-z0-9._%+-]+@upeu\\.edu\\.pe$", message = "Email inválido")
    private String email;

    @NotBlank
    @jakarta.validation.constraints.Size(min = 6, message = "Password inválido")
    private String password;

    private String rol = "USER";

    @jakarta.validation.constraints.Pattern(regexp = "^$|^\\d{8}$", message = "DNI inválido")
    private String dni;

    @jakarta.validation.constraints.Pattern(regexp = "^$|^\\d{9}$", message = "Teléfono inválido")
    private String telefono;
}

