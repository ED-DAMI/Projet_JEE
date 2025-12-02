package org.dami.formationservice.repository;

import org.dami.formationservice.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursRepo extends JpaRepository<Cours,Long> {
}
