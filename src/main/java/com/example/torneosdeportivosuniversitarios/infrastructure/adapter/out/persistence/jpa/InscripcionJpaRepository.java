package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa;

import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.InscripcionJugadorEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InscripcionJpaRepository extends JpaRepository<InscripcionJugadorEntity, Long> {

    List<InscripcionJugadorEntity> findByIdJugador(Long idJugador);

    List<InscripcionJugadorEntity> findByIdTorneo(Long idTorneo);

    boolean existsByIdJugadorAndIdTorneo(Long idJugador, Long idTorneo);

    @Query("SELECT COUNT(i) > 0 FROM InscripcionJugadorEntity i, JugadorEntity j " +
           "WHERE i.idJugador = j.idJugador " +
           "AND j.idEquipo = :idEquipo " +
           "AND i.idTorneo = :idTorneo " +
           "AND i.dorsal = :dorsal " +
           "AND i.estado <> 'RETIRADO'")
    boolean existsDorsalInEquipoAndTorneo(@Param("idEquipo") Long idEquipo,
                                         @Param("idTorneo") Long idTorneo,
                                         @Param("dorsal") Integer dorsal);

    @Query("SELECT COUNT(i) FROM InscripcionJugadorEntity i, JugadorEntity j " +
           "WHERE i.idJugador = j.idJugador " +
           "AND j.idEquipo = :idEquipo " +
           "AND i.idTorneo = :idTorneo " +
           "AND i.estado <> 'RETIRADO'")
    long countInscritosByEquipoAndTorneo(@Param("idEquipo") Long idEquipo,
                                        @Param("idTorneo") Long idTorneo);
}
