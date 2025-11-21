package org.example.eventos.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class InscripcionesBulkRequest {
    private Long eventoId;
    private List<String> codigos;
}