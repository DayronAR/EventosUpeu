package org.example.eventos.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "inscripciones")
public class InscripcionesEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Relación Many-to-One con eventos: muchas inscripciones pertenecen a un mismo evento.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "evento_id")
    @JsonBackReference("evento-inscripciones")
    private EventoEntity evento;

    /**
     * Relación Many-to-One con usuarios: un usuario puede tener muchas inscripciones.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id")
    @JsonBackReference("usuario-inscripciones")
    private UsuariosEntity usuario;

    private String codigoEstudiante;
    private String nombreEstudiante;
    private String apellidosEstudiante;
    private String emailEstudiante;
    private String estado;
    private String metodoPago;
    private String comprobantePagoURL;

    private Boolean esInscripcionMasiva;


    private Date fechaInscripcion;
    private Date fechaConfirmacion;
    /**
     * Usuario que confirma manualmente la inscripción (si aplica).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "confirmado_por")
    private UsuariosEntity confirmadoPor;

    private Date createdAt;
    private Date updatedAt;

    private Boolean qrConsumed;

    private LocalDateTime scannedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "scanned_by_id")
    private UsuariosEntity scannedBy;

    /**
     * Asistencias registradas para esta inscripción.
     */
    @OneToMany(mappedBy = "inscripcion", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference("inscripcion-asistencias")
    private List<AsistenciaEntity> asistencias;

    /**
     * Pago asociado; se modela como One-to-One porque la tabla original restringe el id.
     */
    @OneToOne(mappedBy = "inscripcion", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference("inscripcion-pago")
    private PagoEntity pago;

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
