package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoUsuario;

import java.util.List;

public interface GestionarUsuarioUseCase {
    List<Usuario> listar();
    Usuario obtenerPorId(Long id);
    Usuario actualizar(Long id, String email, String password, Long idRol, Long idJugador);
    Usuario cambiarEstado(Long id, EstadoUsuario estado);
    Usuario cambiarRol(Long id, Long idRol);
    void eliminar(Long id);
}
