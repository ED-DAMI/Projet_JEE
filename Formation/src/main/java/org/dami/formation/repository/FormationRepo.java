package org.dami.formation.repository;

import org.dami.formation.entity.Formation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FormationRepo extends JpaRepository<Formation,Long> {
    
}
