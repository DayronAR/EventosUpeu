package org.example.eventos.security.model;

import lombok.Builder;
import lombok.Getter;
import org.example.eventos.entity.UsuariosEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

@Getter
@Builder
public class UsuarioPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String password;
    private final boolean activo;
    private final String nombre;
    private final String apellidos;
    private final String rol;
    private final Collection<? extends GrantedAuthority> authorities;
    private final String codigoEstudiante;

    public static UsuarioPrincipal fromEntity(UsuariosEntity usuario) {
        String roleName = usuario.getRol() == null ? "USER" : usuario.getRol().toUpperCase();
        return UsuarioPrincipal.builder()
                .id(usuario.getId())
                .email(usuario.getEmail())
                .password(usuario.getPassword())
                .activo(usuario.isActivo())
                .nombre(usuario.getNombre())
                .apellidos(usuario.getApellidos())
                .rol(roleName)
                .codigoEstudiante(usuario.getCodigoEstudiante())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + roleName)))
                .build();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return activo;
    }
}

