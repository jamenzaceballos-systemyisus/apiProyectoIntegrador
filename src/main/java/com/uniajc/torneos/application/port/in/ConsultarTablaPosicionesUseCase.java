package com.uniajc.torneos.application.port.in;

import com.uniajc.torneos.domain.model.TablaPosicionesItem;

import java.util.List;

public interface ConsultarTablaPosicionesUseCase {
    List<TablaPosicionesItem> consultar(Long idTorneo);
}
