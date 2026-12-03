package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Torneo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoTorneo;

import java.util.List;

public interface CrearTorneoUseCase {
    Torneo crear(Torneo torneo);
    List<Torneo> listar(String disciplina, EstadoTorneo estado);
    Torneo obtenerPorId(Long id);
    Torneo actualizar(Long id, Torneo torneo);
    Torneo iniciar(Long id);
    Torneo cerrar(Long id);
}
