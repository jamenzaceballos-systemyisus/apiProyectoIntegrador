package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.TablaPosicionesItem;

import java.util.List;

public interface ConsultarTablaPosicionesUseCase {
    List<TablaPosicionesItem> consultar(Long idTorneo);
}
