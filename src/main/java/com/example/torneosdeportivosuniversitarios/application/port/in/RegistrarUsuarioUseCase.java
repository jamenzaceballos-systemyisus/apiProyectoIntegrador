package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;

public interface RegistrarUsuarioUseCase {
    String ROL_POR_DEFECTO = "ROLE_ESTUDIANTE";

    Usuario registrar(Usuario usuario, Long idRol, Long idJugador, boolean solicitanteEsAdmin);
}
