package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.Torneo;
import com.uniajc.torneos.domain.model.enums.EstadoTorneo;

import java.util.List;

public interface CrearTorneoUseCase {
    Torneo crear(Torneo torneo);
    List<Torneo> listar(String disciplina, EstadoTorneo estado);
    Torneo obtenerPorId(Long id);
    Torneo actualizar(Long id, Torneo torneo);
    Torneo iniciar(Long id);
    Torneo cerrar(Long id);
}
