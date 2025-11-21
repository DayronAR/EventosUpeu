package org.example.eventos.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import java.time.LocalDateTime;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PagoDTO {
    private long id;
    private Long inscripcionId;
    private Double monto;
    @JsonProperty("metodo")
    private String metodoPago;
    @JsonProperty("transaccionId")
    private String numeroOperacion;
    private String comprobanteUrl;
    private String estado;
    private LocalDateTime fechaPago;
    private Long verificadoPorId;
    private String notas;

    private Date createdAt;
    private Date updatedAt;
}