package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.ResultadoAutomatizacion;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.AutomatizacionResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class AutomatizacionRestMapper {

    public AutomatizacionResponseDTO toResponse(ResultadoAutomatizacion resultado) {
        return AutomatizacionResponseDTO.builder()
                .tarea(resultado.getTarea())
                .registrosAfectados(resultado.getRegistrosAfectados())
                .estado(resultado.getEstado())
                .mensaje(resultado.getMensaje())
                .fechaEjecucion(resultado.getFechaEjecucion())
                .build();
    }
}
