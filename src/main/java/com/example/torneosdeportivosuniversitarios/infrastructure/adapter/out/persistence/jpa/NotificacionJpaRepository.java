package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa;

import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.NotificacionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificacionJpaRepository extends JpaRepository<NotificacionEntity, Long> {
    List<NotificacionEntity> findByDestinatarioOrderByFechaCreacionDesc(String destinatario);
    List<NotificacionEntity> findByTipoOrderByFechaCreacionDesc(String tipo);
    List<NotificacionEntity> findAllByOrderByFechaCreacionDesc();
}
