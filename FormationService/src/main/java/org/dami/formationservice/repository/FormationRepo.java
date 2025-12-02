package org.dami.formationservice.repository;

import org.dami.formationservice.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepo extends JpaRepository<Formation,Long> {
    
}
