package org.example.eventos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor

public class RegistroMasivoResponse {
    private List<String> validos;
    private List<String> invalidos;
    private int cantidadValidos;
}
