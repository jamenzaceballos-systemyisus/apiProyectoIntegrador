package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InscripcionRequestDTO {

    @NotNull(message = "El id_jugador es obligatorio")
    private Long idJugador;

    @NotNull(message = "El id_torneo es obligatorio")
    private Long idTorneo;

    @NotNull(message = "El dorsal es obligatorio")
    @Min(value = 1, message = "El dorsal debe ser un número positivo")
    private Integer dorsal;
}
