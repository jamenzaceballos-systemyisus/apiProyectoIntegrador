package com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.jpa;

import com.example.torneosdeportivosuniversitarios.infrastructure.adapter.out.persistence.entity.TorneoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TorneoJpaRepository extends JpaRepository<TorneoEntity, Long> {
    List<TorneoEntity> findByDisciplinaIgnoreCase(String disciplina);
    List<TorneoEntity> findByEstado(String estado);
    List<TorneoEntity> findByDisciplinaIgnoreCaseAndEstado(String disciplina, String estado);
}
