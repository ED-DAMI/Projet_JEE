package org.dami.formation.repository;

import org.dami.formation.entity.Cours;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoursRepo extends JpaRepository<Cours,Long> {
}
