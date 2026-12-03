package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Jugador;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.EstadoJugador;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.JugadorRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.JugadorResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class JugadorRestMapper {

    public Jugador toDomain(JugadorRequestDTO request) {
        return Jugador.builder()
                .idEquipo(request.getIdEquipo())
                .cedula(request.getCedula())
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .posicion(request.getPosicion())
                .estado(request.getEstado() != null ? EstadoJugador.valueOf(request.getEstado()) : null)
                .build();
    }

    public JugadorResponseDTO toResponse(Jugador jugador) {
        return JugadorResponseDTO.builder()
                .idJugador(jugador.getIdJugador())
                .idEquipo(jugador.getIdEquipo())
                .cedula(jugador.getCedula())
                .nombres(jugador.getNombres())
                .apellidos(jugador.getApellidos())
                .posicion(jugador.getPosicion())
                .estado(jugador.getEstado() != null ? jugador.getEstado().name() : null)
                .build();
    }
}
