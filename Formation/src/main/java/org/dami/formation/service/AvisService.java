package org.dami.formation.service;

import org.dami.formation.entity.Avis;
import org.dami.formation.repository.AvisRepo;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AvisService {
    private  final AvisRepo avisRepo;

    public AvisService(AvisRepo avisRepo) {
        this.avisRepo = avisRepo;
    }

    public void save(Avis avis){
      avisRepo.save(avis);
    }
    public Optional<Avis> getAvisByUserEmail(String Email){
        return avisRepo.findAvisByUserEmail(Email);
    }
    public Optional<Avis> getAvisByFormationId(String formationId){
        return avisRepo.findAvisByFormationId(formationId);
    }
}
