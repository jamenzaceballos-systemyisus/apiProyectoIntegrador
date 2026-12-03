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
public class ResultadoPartidoEvent implements Serializable {
    private Long idPartido;
    private Long idTorneo;
    private Long idEquipoLocal;
    private Long idEquipoVisitante;
    private Integer marcadorLocal;
    private Integer marcadorVisitante;
    private LocalDateTime fechaRegistro;
}
