package org.example.eventos.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "pagos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PagoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "inscripcion_id")
    private Long inscripcionId;

    @Column(nullable = false)
    private Double monto;

    @Column(name = "metodo_pago", nullable = false, length = 50)
    private String metodoPago;

    @Column(name = "numero_operacion", length = 100)
    private String numeroOperacion;

    @Column(name = "comprobante_url")
    private String comprobanteUrl;

    @Column(length = 50)
    private String estado;

    @Column(name = "fecha_pago")
    private LocalDateTime fechaPago;

    @Column(name = "verificado_por")
    private Long verificadoPorId;

    @Column(columnDefinition = "TEXT")
    private String notas;

    private Date createdAt;
    private Date updatedAt;

    /**
     * Relación One-to-One con Inscripciones (cada inscripción solo tiene un pago).
     * Se marca como solo lectura porque seguimos manipulando el id desde los DTOs.
     */
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inscripcion_id", insertable = false, updatable = false)
    @JsonBackReference("inscripcion-pago")
    private InscripcionesEntity inscripcion;

    /**
     * Usuario que validó el pago.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "verificado_por", insertable = false, updatable = false)
    private UsuariosEntity verificadoPor;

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