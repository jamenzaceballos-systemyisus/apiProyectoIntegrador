package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;

import java.util.List;

public interface InscribirJugadorUseCase {
    InscripcionJugador inscribir(Long idJugador, Long idTorneo, Integer dorsal);

    /**
     * Inscripción solicitada por un estudiante: solo puede inscribir al jugador vinculado a su cuenta.
     */
    InscripcionJugador inscribirComoUsuario(Long idJugador, Long idTorneo, Integer dorsal, String username);
    List<InscripcionJugador> listar();
    InscripcionJugador retirar(Long idInscripcion);
}
