package com.example.torneosdeportivosuniversitarios.application.port.in;

import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;

import java.util.List;

public interface GestionarNotificacionUseCase {
    Notificacion registrar(Notificacion notificacion);
    List<Notificacion> listar(TipoNotificacion tipo, Boolean leida);
    List<Notificacion> listarPorDestinatario(String destinatario);
    Notificacion obtenerPorId(Long id);
    Notificacion marcarComoLeida(Long id);
    int marcarTodasComoLeidas(String destinatario);
    void eliminar(Long id);
}
