package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionResponseDTO {
    private Long idInscripcion;
    private Long idJugador;
    private Long idTorneo;
    private Integer dorsal;
    private LocalDateTime fechaInscripcion;
    private String estado;
}
