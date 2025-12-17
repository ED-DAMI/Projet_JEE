package org.dami.formation.repository;

import org.dami.formation.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepo extends JpaRepository<Section,Long> {
}
