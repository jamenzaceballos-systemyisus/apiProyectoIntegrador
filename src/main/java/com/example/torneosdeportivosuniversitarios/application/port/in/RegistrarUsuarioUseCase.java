package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;

public interface RegistrarUsuarioUseCase {
    String ROL_POR_DEFECTO = "ROLE_ESTUDIANTE";

    /**
     * Registra un usuario.
     * Si el solicitante no es administrador, el usuario siempre queda con ROLE_ESTUDIANTE
     * y no puede vincularse a un jugador existente.
     */
    Usuario registrar(Usuario usuario, Long idRol, Long idJugador, boolean solicitanteEsAdmin);
}
