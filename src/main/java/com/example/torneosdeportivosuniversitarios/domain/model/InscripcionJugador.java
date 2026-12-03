package com.example.torneosdeportivosuniversitarios.domain.model;

import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoInscripcion;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionJugador {
    private Long idInscripcion;
    private Long idJugador;
    private Long idTorneo;
    private Integer dorsal;
    private LocalDateTime fechaInscripcion;
    private EstadoInscripcion estado;
}
