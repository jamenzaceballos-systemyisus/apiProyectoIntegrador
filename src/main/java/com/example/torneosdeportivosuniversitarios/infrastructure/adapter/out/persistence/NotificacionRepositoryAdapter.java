package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence;

import com.example.torneosdeportivosuniversitarios.application.port.out.NotificacionRepositoryPort;
import com.example.torneosdeportivosuniversitarios.domain.model.Notificacion;
import com.example.torneosdeportivosuniversitarios.domain.model.enums.TipoNotificacion;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.NotificacionEntity;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa.NotificacionJpaRepository;
import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.mapper.NotificacionPersistenceMapper;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class NotificacionRepositoryAdapter implements NotificacionRepositoryPort {

    private final NotificacionJpaRepository notificacionJpaRepository;

    public NotificacionRepositoryAdapter(NotificacionJpaRepository notificacionJpaRepository) {
        this.notificacionJpaRepository = notificacionJpaRepository;
    }

    @Override
    public Notificacion save(Notificacion notificacion) {
        NotificacionEntity entity = NotificacionPersistenceMapper.toEntity(notificacion);
        NotificacionEntity saved = notificacionJpaRepository.save(entity);
        return NotificacionPersistenceMapper.toDomain(saved);
    }

    @Override
    public Optional<Notificacion> findById(Long id) {
        return notificacionJpaRepository.findById(id).map(NotificacionPersistenceMapper::toDomain);
    }

    @Override
    public List<Notificacion> findAll(TipoNotificacion tipo, Boolean leida) {
        List<NotificacionEntity> entities = (tipo != null)
                ? notificacionJpaRepository.findByTipoOrderByFechaCreacionDesc(tipo.name())
                : notificacionJpaRepository.findAllByOrderByFechaCreacionDesc();

        return entities.stream()
                .map(NotificacionPersistenceMapper::toDomain)
                .filter(n -> leida == null || n.isLeida() == leida)
                .toList();
    }

    @Override
    public List<Notificacion> findByDestinatario(String destinatario) {
        return notificacionJpaRepository.findByDestinatarioOrderByFechaCreacionDesc(destinatario).stream()
                .map(NotificacionPersistenceMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        notificacionJpaRepository.deleteById(id);
    }
}
