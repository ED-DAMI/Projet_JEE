package org.dami.formation.service;

import org.dami.formation.dto.FormationDashboardDTO;
import org.dami.formation.entity.Formation;
import java.util.List;
import java.util.Optional;

public interface FormationService {
    Formation createFormation(Formation formation);
    List<Formation> getAllFormations();
    Optional<Formation> getFormationById(Long id);
    Formation updateFormation(Long id, Formation formation);
    void deleteFormation(Long id);
    List<FormationDashboardDTO> getFormationsForDashboard();
}
