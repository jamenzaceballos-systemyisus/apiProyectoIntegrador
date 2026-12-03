package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Equipo;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoEquipo;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.EquipoRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.EquipoResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class EquipoRestMapper {

    public Equipo toDomain(EquipoRequestDTO request) {
        return Equipo.builder()
                .nombre(request.getNombre())
                .facultadPrograma(request.getFacultadPrograma())
                .cupoMaximoJugadores(request.getCupoMaximoJugadores())
                .estado(request.getEstado() != null ? EstadoEquipo.valueOf(request.getEstado()) : null)
                .build();
    }

    public EquipoResponseDTO toResponse(Equipo equipo) {
        return EquipoResponseDTO.builder()
                .idEquipo(equipo.getIdEquipo())
                .nombre(equipo.getNombre())
                .facultadPrograma(equipo.getFacultadPrograma())
                .cantidadIntegrantes(equipo.getCantidadIntegrantes())
                .cupoMaximoJugadores(equipo.getCupoMaximoJugadores())
                .estado(equipo.getEstado() != null ? equipo.getEstado().name() : null)
                .fechaCreacion(equipo.getFechaCreacion())
                .build();
    }
}
