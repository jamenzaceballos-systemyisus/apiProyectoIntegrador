package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;

import java.util.List;

public interface GestionarEquipoUseCase {
    Equipo crear(Equipo equipo);
    List<Equipo> listar();
    Equipo obtenerPorId(Long id);
    Equipo actualizar(Long id, Equipo equipo);
    void eliminarOInactivar(Long id);
    List<Jugador> listarJugadoresPorEquipo(Long idEquipo);
}
