package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.NotificacionRequestDTO;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.in.rest.dto.NotificacionResponseDTO;
import org.springframework.stereotype.Component;

@Component
public class NotificacionRestMapper {

    public Notificacion toDomain(NotificacionRequestDTO request) {
        return Notificacion.builder()
                .tipo(request.getTipo())
                .titulo(request.getTitulo())
                .mensaje(request.getMensaje())
                .destinatario(request.getDestinatario())
                .referenciaId(request.getReferenciaId())
                .build();
    }

    public NotificacionResponseDTO toResponse(Notificacion notificacion) {
        return NotificacionResponseDTO.builder()
                .idNotificacion(notificacion.getIdNotificacion())
                .tipo(notificacion.getTipo() != null ? notificacion.getTipo().name() : null)
                .titulo(notificacion.getTitulo())
                .mensaje(notificacion.getMensaje())
                .destinatario(notificacion.getDestinatario())
                .leida(notificacion.isLeida())
                .referenciaId(notificacion.getReferenciaId())
                .fechaCreacion(notificacion.getFechaCreacion())
                .build();
    }
}
