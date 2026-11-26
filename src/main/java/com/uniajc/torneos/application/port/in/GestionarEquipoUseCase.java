package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.Equipo;
import com.uniajc.torneos.domain.model.Jugador;

import java.util.List;

public interface GestionarEquipoUseCase {
    Equipo crear(Equipo equipo);
    List<Equipo> listar();
    Equipo obtenerPorId(Long id);
    Equipo actualizar(Long id, Equipo equipo);
    void eliminarOInactivar(Long id);
    List<Jugador> listarJugadoresPorEquipo(Long idEquipo);
}
