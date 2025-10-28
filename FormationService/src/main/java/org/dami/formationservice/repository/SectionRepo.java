package org.dami.formationservice.repository;

import org.dami.formationservice.entity.Section;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SectionRepo extends JpaRepository<Section,Long> {
}
