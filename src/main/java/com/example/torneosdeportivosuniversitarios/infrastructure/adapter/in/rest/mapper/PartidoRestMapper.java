package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Partido;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.PartidoRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.PartidoResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class PartidoRestMapper {

    public Partido toDomain(PartidoRequestDTO request) {
        return Partido.builder()
                .idTorneo(request.getIdTorneo())
                .idEquipoLocal(request.getIdEquipoLocal())
                .idEquipoVisitante(request.getIdEquipoVisitante())
                .idArbitro(request.getIdArbitro())
                .fechaPartido(request.getFechaPartido())
                .build();
    }

    public PartidoResponseDTO toResponse(Partido partido) {
        return PartidoResponseDTO.builder()
                .idPartido(partido.getIdPartido())
                .idTorneo(partido.getIdTorneo())
                .idEquipoLocal(partido.getIdEquipoLocal())
                .idEquipoVisitante(partido.getIdEquipoVisitante())
                .idArbitro(partido.getIdArbitro())
                .fechaPartido(partido.getFechaPartido())
                .marcadorLocal(partido.getMarcadorLocal())
                .marcadorVisitante(partido.getMarcadorVisitante())
                .estado(partido.getEstado() != null ? partido.getEstado().name() : null)
                .build();
    }
}
