package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;

public interface TokenProviderPort {
    String generarToken(Usuario usuario);
    String obtenerUsernameDeToken(String token);
    boolean validarToken(String token);
}
