package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Rol;

import java.util.List;

public interface GestionarRolUseCase {
    Rol crear(Rol rol);
    List<Rol> listar();
    Rol obtenerPorId(Long id);
    Rol actualizar(Long id, Rol rol);
    void eliminar(Long id);
}
