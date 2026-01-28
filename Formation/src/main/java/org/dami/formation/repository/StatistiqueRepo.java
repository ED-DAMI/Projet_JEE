package org.dami.formation.repository;
import org.dami.formation.entity.Statistique;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StatistiqueRepo extends JpaRepository<Statistique, Long> {
    Optional<Statistique> findByFormationId(Long formationId);
}
