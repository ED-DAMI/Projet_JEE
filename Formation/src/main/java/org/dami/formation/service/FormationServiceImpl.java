package org.dami.formation.service;
import org.dami.formation.dto.FormationDashboardDTO;
import org.dami.formation.entity.Formation;
import org.dami.formation.entity.Statistique;
import org.dami.formation.repository.FormationRepo;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FormationServiceImpl implements FormationService {
    private final FormationRepo formationRepo;
    private final StatistiqueService statistiqueService;

    public FormationServiceImpl(FormationRepo formationRepo, StatistiqueService statistiqueService) {
        this.formationRepo = formationRepo;
        this.statistiqueService = statistiqueService;
    }

    @Override
    public Formation createFormation(Formation formation) {
        formation.setDerniereMiseAJour(LocalDate.now());
        return formationRepo.save(formation);
    }

    @Override
    public List<Formation> getAllFormations() {
        return formationRepo.findAll();
    }

    @Override
    public Optional<Formation> getFormationById(Long id) {
        return formationRepo.findById(id);
    }

    @Override
    public Formation updateFormation(Long id, Formation newData) {
        return formationRepo.findById(id).map(existing -> {
            // 1. Mise à jour des champs simples
            if (newData.getTitre() != null) existing.setTitre(newData.getTitre());
            if (newData.getDescription() != null) existing.setDescription(newData.getDescription());
            if (newData.getNiveau() != null) existing.setNiveau(newData.getNiveau());
            if (newData.getImage() != null) existing.setImage(newData.getImage());
            existing.setPrix(newData.getPrix());
            existing.setPublier(newData.isPublier());
            existing.setCategorie(newData.getCategorie());

            existing.setDerniereMiseAJour(LocalDate.now());

            // 2. GESTION CRUCIALE DES COURS (La partie manquante)
            if (newData.getCours() != null) {
                // On vide la collection existante (grâce à orphanRemoval, les anciens seront supprimés de la BDD)
                existing.getCours().clear();

                // On ajoute les nouveaux cours en s'assurant de faire le lien parent-enfant
                for (org.dami.formation.entity.Cours c : newData.getCours()) {
                    c.setFormation(existing); // Important : on lie le cours à la formation parent

                    // Optionnel : Si vous voulez aussi assurer la descendance (Cours -> Chapitres)
                    // Hibernate le fait souvent automatiquement si CascadeType.ALL est mis,
                    // mais il faut parfois rétablir les liens parents pour les chapitres aussi :
                    if (c.getChapitres() != null) {
                        c.getChapitres().forEach(chap -> {
                            chap.setCours(c); // Lien Chapitre -> Cours
                            if (chap.getSections() != null) {
                                chap.getSections().forEach(sec -> sec.setChapitre(chap)); // Lien Section -> Chapitre
                            }
                        });
                    }

                    existing.getCours().add(c);
                }
            }

            return formationRepo.save(existing);
        }).orElseThrow(() -> new RuntimeException("Formation non trouvée avec l'id : " + id));
    }

    @Override
    public void deleteFormation(Long id) {
        if (formationRepo.existsById(id)) {
            formationRepo.deleteById(id);
        } else {
            throw new RuntimeException("Formation introuvable pour suppression");
        }
    }

    public List<FormationDashboardDTO> getFormationsForDashboard() {
        List<Formation> formations = formationRepo.findAll();

        return formations.stream().map(f -> {
            // 1. Récupérer les vraies statistiques pour cette formation

            Statistique stats = statistiqueService.getStatistiquesByFormationId(f.getId());

            // 2. Mapper vers le DTO
            return new FormationDashboardDTO(
                    f.getId(),
                    f.getTitre(),
                    f.getImage(),
                    (f.getCategorie() != null) ? f.getCategorie().getName() : "Non classé",
                    f.getPrix(),
                    f.isPublier(),
                    f.getDerniereMiseAJour(), // Assurez-vous que c'est bien LocalDate ou convertissez-le

                    // Données statistiques réelles
                    stats.getNbInscrits(),
                    stats.getNoteMoyenne(),
                    stats.getChiffreAffaires(),
                    stats.getTauxCompletion()
            );
        }).collect(Collectors.toList());
    }
}
