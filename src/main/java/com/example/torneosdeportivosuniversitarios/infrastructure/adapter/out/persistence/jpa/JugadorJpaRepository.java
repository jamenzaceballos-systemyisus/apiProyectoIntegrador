package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa;

import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.JugadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface JugadorJpaRepository extends JpaRepository<JugadorEntity, Long> {
    List<JugadorEntity> findByIdEquipo(Long idEquipo);
    Optional<JugadorEntity> findByCedula(String cedula);
    boolean existsByCedula(String cedula);
    long countByIdEquipoAndEstado(Long idEquipo, String estado);
}
