package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.InscripcionJugador;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.InscripcionResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class InscripcionRestMapper {

    public InscripcionResponseDTO toResponse(InscripcionJugador inscripcion) {
        return InscripcionResponseDTO.builder()
                .idInscripcion(inscripcion.getIdInscripcion())
                .idJugador(inscripcion.getIdJugador())
                .idTorneo(inscripcion.getIdTorneo())
                .dorsal(inscripcion.getDorsal())
                .fechaInscripcion(inscripcion.getFechaInscripcion())
                .estado(inscripcion.getEstado() != null ? inscripcion.getEstado().name() : null)
                .build();
    }
}
