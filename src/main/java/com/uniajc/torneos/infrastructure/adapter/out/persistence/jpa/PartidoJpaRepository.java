package com.uniajc.torneos.infrastructure.adapter.out.persistence.jpa;

import com.uniajc.torneos.infrastructure.adapter.out.persistence.entity.PartidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PartidoJpaRepository extends JpaRepository<PartidoEntity, Long> {

    @Query("SELECT p FROM PartidoEntity p WHERE " +
           "(:idTorneo IS NULL OR p.idTorneo = :idTorneo) AND " +
           "(:idEquipo IS NULL OR p.idEquipoLocal = :idEquipo OR p.idEquipoVisitante = :idEquipo) AND " +
           "(:estado IS NULL OR p.estado = :estado)")
    List<PartidoEntity> findByFiltros(@Param("idTorneo") Long idTorneo,
                                      @Param("idEquipo") Long idEquipo,
                                      @Param("estado") String estado);

    List<PartidoEntity> findByIdTorneoAndEstado(Long idTorneo, String estado);

    @Query("SELECT COUNT(p) > 0 FROM PartidoEntity p WHERE " +
           "(p.idEquipoLocal = :idEquipo OR p.idEquipoVisitante = :idEquipo) AND " +
           "p.estado = 'JUGADO'")
    boolean existsPlayedMatchesByEquipoId(@Param("idEquipo") Long idEquipo);
}
