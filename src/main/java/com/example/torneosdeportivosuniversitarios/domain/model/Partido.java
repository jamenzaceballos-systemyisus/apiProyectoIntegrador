package com.example.torneosdeportivosuniversitarios.domain.model;

import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoPartido;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Partido {
    private Long idPartido;
    private Long idTorneo;
    private Long idEquipoLocal;
    private Long idEquipoVisitante;
    private Long idArbitro;
    private LocalDateTime fechaPartido;
    private Integer marcadorLocal;
    private Integer marcadorVisitante;
    private EstadoPartido estado;
}
