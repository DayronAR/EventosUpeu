package org.example.eventos.dto;

import lombok.Data;

import java.util.List;

@Data

public class RegistroMasivoRequest {
    private List<String> codigos;
}
