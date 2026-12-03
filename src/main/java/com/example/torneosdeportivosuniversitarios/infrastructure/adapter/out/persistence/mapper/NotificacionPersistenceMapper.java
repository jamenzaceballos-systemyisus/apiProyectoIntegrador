package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper;

import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.NotificacionEntity;

public class NotificacionPersistenceMapper {

    public static Notificacion toDomain(NotificacionEntity entity) {
        if (entity == null) {
            return null;
        }
        TipoNotificacion tipo = parseTipo(entity.getTipo());
        return Notificacion.builder()
                .idNotificacion(entity.getIdNotificacion())
                .tipo(tipo)
                .titulo(entity.getTitulo() != null && !entity.getTitulo().isBlank()
                        ? entity.getTitulo()
                        : tipo.name())
                .mensaje(entity.getMensaje())
                .destinatario(entity.getDestinatario() != null && !entity.getDestinatario().isBlank()
                        ? entity.getDestinatario()
                        : "GENERAL")
                .leida(Boolean.TRUE.equals(entity.getLeida()))
                .referenciaId(entity.getReferenciaId())
                .fechaCreacion(entity.getFechaCreacion())
                .build();
    }

    public static NotificacionEntity toEntity(Notificacion domain) {
        if (domain == null) {
            return null;
        }
        return NotificacionEntity.builder()
                .idNotificacion(domain.getIdNotificacion())
                .tipo(domain.getTipo() != null ? domain.getTipo().name() : TipoNotificacion.SISTEMA.name())
                .titulo(domain.getTitulo())
                .mensaje(domain.getMensaje())
                .destinatario(domain.getDestinatario() != null ? domain.getDestinatario() : "GENERAL")
                .leida(domain.isLeida())
                .referenciaId(domain.getReferenciaId())
                .fechaCreacion(domain.getFechaCreacion())
                .build();
    }

    private static TipoNotificacion parseTipo(String raw) {
        if (raw == null || raw.isBlank()) {
            return TipoNotificacion.SISTEMA;
        }
        try {
            return TipoNotificacion.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return TipoNotificacion.SISTEMA;
        }
    }
}
