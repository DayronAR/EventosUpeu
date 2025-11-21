package org.example.eventos.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.eventos.dto.AuthRequest;
import org.example.eventos.dto.AuthResponse;
import org.example.eventos.dto.RegisterRequest;
import org.example.eventos.entity.UsuariosEntity;
import org.example.eventos.repository.UsuariosRepository;
import org.example.eventos.security.jwt.JwtUtils;
import org.example.eventos.security.model.UsuarioPrincipal;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UsuariosRepository usuariosRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(authentication);

        UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();
        String token = jwtUtils.generateToken(principal);

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .expiresIn(jwtUtils.getExpirationMs() / 1000)
                .userId(principal.getId())
                .email(principal.getUsername())
                .nombre(principal.getNombre())
                .apellidos(principal.getApellidos())
                .rol(principal.getRol())
                .codigoEstudiante(principal.getCodigoEstudiante())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (request.getNombre() == null || request.getNombre().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", "Nombre inválido"));
        }
        if (request.getApellidos() == null || request.getApellidos().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(java.util.Map.of("message", "Apellidos inválidos"));
        }
        if (request.getCodigoEstudiante() == null || !request.getCodigoEstudiante().matches("^\\d{7,8}$")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", "Código inválido"));
        }
        if (request.getEmail() == null || !request.getEmail().matches("^[A-Za-z0-9._%+-]+@upeu\\.edu\\.pe$")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", "Email inválido"));
        }
        if (request.getPassword() == null || request.getPassword().length() < 6) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", "Password inválido"));
        }
        if (request.getDni() != null && !request.getDni().isBlank() && !request.getDni().matches("^\\d{8}$")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", "DNI inválido"));
        }
        if (request.getTelefono() != null && !request.getTelefono().isBlank()
                && !request.getTelefono().matches("^\\d{9}$")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(java.util.Map.of("message", "Teléfono inválido"));
        }

        if (usuariosRepository.existsByEmailIgnoreCase(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of("message", "Email ya registrado"));
        }
        if (usuariosRepository.existsByCodigoEstudiante(request.getCodigoEstudiante())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(java.util.Map.of("message", "Código ya registrado"));
        }

        UsuariosEntity usuario = new UsuariosEntity();
        usuario.setNombre(request.getNombre());
        usuario.setApellidos(request.getApellidos());
        usuario.setEmail(request.getEmail());
        usuario.setCodigoEstudiante(request.getCodigoEstudiante());
        usuario.setRol(request.getRol() == null ? "USER" : request.getRol());
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setActivo(true);
        usuario.setDni(request.getDni());
        usuario.setTelefono(request.getTelefono());

        UsuariosEntity saved = usuariosRepository.save(usuario);
        UsuarioPrincipal principal = UsuarioPrincipal.fromEntity(saved);
        String token = jwtUtils.generateToken(principal);

        AuthResponse response = AuthResponse.builder()
                .token(token)
                .expiresIn(jwtUtils.getExpirationMs() / 1000)
                .userId(principal.getId())
                .email(principal.getUsername())
                .nombre(principal.getNombre())
                .apellidos(principal.getApellidos())
                .rol(principal.getRol())
                .codigoEstudiante(principal.getCodigoEstudiante())
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/me")
    public ResponseEntity<AuthResponse> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof UsuarioPrincipal)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autenticado");
        }
        UsuarioPrincipal principal = (UsuarioPrincipal) authentication.getPrincipal();
        String token = jwtUtils.generateToken(principal);
        AuthResponse response = AuthResponse.builder()
                .token(token)
                .expiresIn(jwtUtils.getExpirationMs() / 1000)
                .userId(principal.getId())
                .email(principal.getUsername())
                .nombre(principal.getNombre())
                .apellidos(principal.getApellidos())
                .rol(principal.getRol())
                .codigoEstudiante(principal.getCodigoEstudiante())
                .build();
        return ResponseEntity.ok(response);
    }
}
