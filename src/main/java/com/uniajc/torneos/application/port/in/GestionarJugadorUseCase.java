package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.InscripcionJugador;
import com.uniajc.torneos.domain.model.Jugador;

import java.util.List;

public interface GestionarJugadorUseCase {
    Jugador crear(Jugador jugador);
    List<Jugador> listar();
    Jugador obtenerPorId(Long id);
    Jugador actualizar(Long id, Jugador jugador);
    void eliminar(Long id);
    List<InscripcionJugador> listarInscripciones(Long idJugador);
}
