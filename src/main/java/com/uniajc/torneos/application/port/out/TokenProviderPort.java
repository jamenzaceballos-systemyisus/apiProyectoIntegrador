package com.uniajc.torneos.application.port.out;

import com.uniajc.torneos.domain.model.Usuario;

public interface TokenProviderPort {
    String generarToken(Usuario usuario);
    String obtenerUsernameDeToken(String token);
    boolean validarToken(String token);
}
