package org.dami.formation.repository;

import org.dami.formation.entity.Avis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AvisRepo extends JpaRepository<Avis,Long> {
    Optional<Avis> findAvisByUserEmail(String email);
    @Query("select a from Avis a where a.formationId  = :formationId  ")
    Optional<Avis> findAvisByFormationId(@Param("formationId") String formationId);
}
