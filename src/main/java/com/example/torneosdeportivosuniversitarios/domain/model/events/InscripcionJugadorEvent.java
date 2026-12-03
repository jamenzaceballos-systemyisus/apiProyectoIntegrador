package com.example.torneosdeportivosuniversitarios.domain.model.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionJugadorEvent implements Serializable {
    private Long idInscripcion;
    private Long idJugador;
    private Long idTorneo;
    private Integer dorsal;
    private LocalDateTime fechaInscripcion;
}
