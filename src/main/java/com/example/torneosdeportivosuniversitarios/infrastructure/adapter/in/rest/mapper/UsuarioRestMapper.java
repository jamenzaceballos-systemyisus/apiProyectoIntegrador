package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Usuario;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.JwtResponseDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.UsuarioResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class UsuarioRestMapper {

    public Usuario toDomain(UsuarioRequestDTO request) {
        return Usuario.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(request.getPassword())
                .build();
    }

    public UsuarioResponseDTO toResponse(Usuario usuario) {
        return UsuarioResponseDTO.builder()
                .idUsuario(usuario.getIdUsuario())
                .username(usuario.getUsername())
                .email(usuario.getEmail())
                .estado(usuario.getEstado() != null ? usuario.getEstado().name() : null)
                .rol(usuario.getRol() != null ? usuario.getRol().getNombre() : null)
                .idJugador(usuario.getIdJugador())
                .fechaCreacion(usuario.getFechaCreacion())
                .build();
    }

    public JwtResponseDTO toJwtResponse(String token, Usuario usuario) {
        return JwtResponseDTO.builder()
                .token(token)
                .tipo("Bearer")
                .username(usuario.getUsername())
                .email(usuario.getEmail())
                .rol(usuario.getRol() != null ? usuario.getRol().getNombre() : null)
                .build();
    }
}
