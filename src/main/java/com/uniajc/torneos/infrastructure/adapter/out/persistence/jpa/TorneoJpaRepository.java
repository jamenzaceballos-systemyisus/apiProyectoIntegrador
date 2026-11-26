package com.uniajc.torneos.infrastructure.adapter.out.persistence.jpa;

import com.uniajc.torneos.infrastructure.adapter.out.persistence.entity.TorneoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TorneoJpaRepository extends JpaRepository<TorneoEntity, Long> {

    @Query("SELECT t FROM TorneoEntity t WHERE " +
           "(:disciplina IS NULL OR LOWER(t.disciplina) = LOWER(:disciplina)) AND " +
           "(:estado IS NULL OR t.estado = :estado)")
    List<TorneoEntity> findByFiltros(@Param("disciplina") String disciplina,
                                     @Param("estado") String estado);
}
