package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.Usuario;

public interface RegistrarUsuarioUseCase {
    Usuario registrar(Usuario usuario, Long idRol, Long idJugador);
}
