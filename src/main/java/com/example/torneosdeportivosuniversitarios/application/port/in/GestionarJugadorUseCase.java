package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;

import java.util.List;

public interface GestionarJugadorUseCase {
    Jugador crear(Jugador jugador);

    /**
     * Crea el jugador del estudiante autenticado y lo vincula a su cuenta.
     * Un estudiante solo puede tener un jugador vinculado.
     */
    Jugador crearParaUsuario(Jugador jugador, String username);
    List<Jugador> listar();
    Jugador obtenerPorId(Long id);
    Jugador actualizar(Long id, Jugador jugador);
    void eliminar(Long id);
    List<InscripcionJugador> listarInscripciones(Long idJugador);
}
