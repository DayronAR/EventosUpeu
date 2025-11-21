package org.example.eventos.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Table(name = "usuarios")
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UsuariosEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @JsonIgnore
    @Column(nullable = false)
    private String password;

    @Column(name = "codigo_estudiante")
    private String codigoEstudiante;
    private String nombre;
    private String apellidos;

    @Column(length = 8)
    private String dni;

    @Column(length = 9)
    private String telefono;

    @Column(nullable = false)
    private String rol = "USER";
    private boolean activo = true;

    private Date createdAt;
    private Date updatedAt;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("usuario-asistencias")
    private List<AsistenciaEntity> asistencias;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("usuario-inscripciones")
    private List<InscripcionesEntity> inscripciones;

    @OneToMany(mappedBy = "verificadoPor", cascade = CascadeType.ALL)
    private List<PagoEntity> pagosVerificados;

    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL)
    @JsonManagedReference("usuario-logs")
    private List<LogactividadEntity> logsActividad;

    @PrePersist
    public void prePersist() {
        createdAt = new Date();
        updatedAt = new Date();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = new Date();
    }
}
