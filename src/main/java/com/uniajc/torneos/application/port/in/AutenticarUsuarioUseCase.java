package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.Usuario;

public interface AutenticarUsuarioUseCase {
    String autenticar(String username, String password);
    Usuario obtenerUsuarioPorUsername(String username);
}
