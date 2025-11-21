package org.example.eventos.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "logs_actividad")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LogactividadEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @JsonBackReference("usuario-logs")
    private UsuariosEntity usuario;

    private String accion;
    private String entidad;
    private Long entidadId;
    private String detalles;
    private String direccion;
    private String userAgent;

    private LocalDateTime createdAt = LocalDateTime.now();
}
