package org.example.eventos.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionesDTO {
    private Long id;
    private Long eventoId;
    private Long usuarioId;
    private Long confirmadoPorId;
    private Long pagoId;

    @JsonAlias("codigoAlumno")
    private String codigoEstudiante;
    private String nombreEstudiante;
    private String apellidosEstudiante;
    private String emailEstudiante;
    private String estado;
    private String metodoPago;
    private String numeroOperacion;
    private String comprobantePagoURL;
    private String esInscripcionMasiva;
    @JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private Date fechaInscripcion;
    @JsonFormat(shape = com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", timezone = "UTC")
    private Date fechaConfirmacion;

    private Date createdAt;
    private Date updatedAt;
}
