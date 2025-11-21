package org.example.eventos.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "eventos")
public class EventoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nombre;
    private String descripcion;
    private String tipo;
    private String categoria;
    private String ubicacion;
    private Integer capacidad;
    private Boolean esPago;
    private Double precio;
    private String imagenUrl;
    private Boolean estado;

    @Column(name = "creado_por")
    private Long creadoPorId;

    @Column(name = "actualizado_por")
    private Long actualizadoPorId;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * Usuario que registró originalmente el evento.
     * Se marca como solo lectura para seguir usando el id simple en los DTOs.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creado_por", insertable = false, updatable = false)
    private UsuariosEntity creadoPor;

    /**
     * Último usuario que editó el evento.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "actualizado_por", insertable = false, updatable = false)
    private UsuariosEntity actualizadoPor;

    /**
     * Un evento puede contar con varias fechas configuradas.
     */
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("evento-fechas")
    private List<FechaeventoEntity> fechas;

    /**
     * Métodos de pago habilitados para este evento.
     */
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("evento-metodos")
    private List<MetodoPagoEventoEntity> metodosPago;

    /**
     * Inscripciones asociadas al evento (relación inversa del many-to-one).
     */
    @OneToMany(mappedBy = "evento", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("evento-inscripciones")
    private List<InscripcionesEntity> inscripciones;

    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}