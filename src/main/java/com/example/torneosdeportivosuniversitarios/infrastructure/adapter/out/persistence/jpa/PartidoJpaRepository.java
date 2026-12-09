package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa;

import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.PartidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartidoJpaRepository extends JpaRepository<PartidoEntity, Long> {

    List<PartidoEntity> findByIdTorneoAndEstado(Long idTorneo, String estado);

    @Query("SELECT COUNT(p) > 0 FROM PartidoEntity p WHERE " +
           "(p.idEquipoLocal = :idEquipo OR p.idEquipoVisitante = :idEquipo) AND " +
           "p.estado = 'JUGADO'")
    boolean existsPlayedMatchesByEquipoId(@Param("idEquipo") Long idEquipo);

    @Query("SELECT COUNT(p) > 0 FROM PartidoEntity p WHERE " +
           "p.idEquipoLocal = :idEquipo OR p.idEquipoVisitante = :idEquipo")
    boolean existsMatchesByEquipoId(@Param("idEquipo") Long idEquipo);
}
