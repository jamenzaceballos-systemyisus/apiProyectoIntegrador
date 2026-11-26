package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.Partido;
import com.uniajc.torneos.domain.model.enums.EstadoPartido;

import java.util.List;

public interface RegistrarResultadoPartidoUseCase {
    Partido programar(Partido partido);
    List<Partido> listar(Long idTorneo, Long idEquipo, EstadoPartido estado);
    Partido registrarResultado(Long idPartido, Integer marcadorLocal, Integer marcadorVisitante);
    Partido aplazar(Long idPartido);
}
