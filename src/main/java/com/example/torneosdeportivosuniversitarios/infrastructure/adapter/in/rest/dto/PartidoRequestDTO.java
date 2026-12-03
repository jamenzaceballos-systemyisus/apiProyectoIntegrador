package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PartidoRequestDTO {

    @NotNull(message = "El id_torneo es obligatorio")
    private Long idTorneo;

    @NotNull(message = "El id_equipo_local es obligatorio")
    private Long idEquipoLocal;

    @NotNull(message = "El id_equipo_visitante es obligatorio")
    private Long idEquipoVisitante;

    private Long idArbitro;

    @NotNull(message = "La fecha del partido es obligatoria")
    private LocalDateTime fechaPartido;
}
