package com.example.torneosdeportivosuniversitarios.application.port.out;

import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;

import java.util.List;
import java.util.Optional;

public interface NotificacionRepositoryPort {
    Notificacion save(Notificacion notificacion);
    Optional<Notificacion> findById(Long id);
    List<Notificacion> findAll(TipoNotificacion tipo, Boolean leida);
    List<Notificacion> findByDestinatario(String destinatario);
    void deleteById(Long id);
}
