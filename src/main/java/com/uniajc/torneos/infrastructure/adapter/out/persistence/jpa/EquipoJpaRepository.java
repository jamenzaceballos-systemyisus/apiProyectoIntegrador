package com.uniajc.torneos.infrastructure.adapter.out.persistence.jpa;

import com.uniajc.torneos.infrastructure.adapter.out.persistence.entity.EquipoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EquipoJpaRepository extends JpaRepository<EquipoEntity, Long> {
}
