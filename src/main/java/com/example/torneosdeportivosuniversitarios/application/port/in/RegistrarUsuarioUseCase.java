package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;

public interface RegistrarUsuarioUseCase {
    Usuario registrar(Usuario usuario, Long idRol, Long idJugador);
}
