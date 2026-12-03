package com.example.torneosdeportivosuniversitarios.application.services;

import com.example.torneosdeportivosuniversitarios.application.port.in.GestionarNotificacionUseCase;
import com.example.torneosdeportivosuniversitarios.application.port.out.NotificacionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.exception.RecursoNoEncontradoException;
import com.example.torneosdeportivosuniversitarios.domain.exception.ReglaNegocioException;
import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class GestionarNotificacionService implements GestionarNotificacionUseCase {

    private final NotificacionRepositoryPort notificacionRepository;

    public GestionarNotificacionService(NotificacionRepositoryPort notificacionRepository) {
        this.notificacionRepository = notificacionRepository;
    }

    @Override
    public Notificacion registrar(Notificacion notificacion) {
        if (notificacion.getTitulo() == null || notificacion.getTitulo().isBlank()) {
            throw new ReglaNegocioException("El título de la notificación es obligatorio.");
        }
        if (notificacion.getMensaje() == null || notificacion.getMensaje().isBlank()) {
            throw new ReglaNegocioException("El mensaje de la notificación es obligatorio.");
        }
        if (notificacion.getTipo() == null) {
            notificacion.setTipo(TipoNotificacion.SISTEMA);
        }
        if (notificacion.getDestinatario() == null || notificacion.getDestinatario().isBlank()) {
            notificacion.setDestinatario("GENERAL");
        }
        notificacion.setLeida(false);
        notificacion.setFechaCreacion(LocalDateTime.now());
        return notificacionRepository.save(notificacion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notificacion> listar(TipoNotificacion tipo, Boolean leida) {
        return notificacionRepository.findAll(tipo, leida);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Notificacion> listarPorDestinatario(String destinatario) {
        return notificacionRepository.findByDestinatario(destinatario);
    }

    @Override
    @Transactional(readOnly = true)
    public Notificacion obtenerPorId(Long id) {
        return notificacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Notificación con id " + id + " no encontrada."));
    }

    @Override
    public Notificacion marcarComoLeida(Long id) {
        Notificacion notificacion = obtenerPorId(id);
        notificacion.setLeida(true);
        return notificacionRepository.save(notificacion);
    }

    @Override
    public int marcarTodasComoLeidas(String destinatario) {
        List<Notificacion> pendientes = notificacionRepository.findByDestinatario(destinatario).stream()
                .filter(n -> !n.isLeida())
                .toList();
        for (Notificacion notificacion : pendientes) {
            notificacion.setLeida(true);
            notificacionRepository.save(notificacion);
        }
        return pendientes.size();
    }

    @Override
    public void eliminar(Long id) {
        obtenerPorId(id);
        notificacionRepository.deleteById(id);
    }
}
