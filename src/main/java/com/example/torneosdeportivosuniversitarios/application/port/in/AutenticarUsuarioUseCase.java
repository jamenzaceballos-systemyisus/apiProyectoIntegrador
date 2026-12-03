package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;

public interface AutenticarUsuarioUseCase {
    String autenticar(String username, String password);
    Usuario obtenerUsuarioPorUsername(String username);
}
