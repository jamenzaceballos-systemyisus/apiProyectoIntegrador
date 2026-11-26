package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.InscripcionJugador;

import java.util.List;

public interface InscribirJugadorUseCase {
    InscripcionJugador inscribir(Long idJugador, Long idTorneo, Integer dorsal);
    List<InscripcionJugador> listar();
    InscripcionJugador retirar(Long idInscripcion);
}
