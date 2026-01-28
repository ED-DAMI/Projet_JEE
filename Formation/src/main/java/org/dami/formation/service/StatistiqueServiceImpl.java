package org.dami.formation.service;

import org.dami.formation.entity.Formation;
import org.dami.formation.entity.Statistique;
import org.dami.formation.repository.FormationRepo;
import org.dami.formation.repository.StatistiqueRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional // Important pour garantir la cohérence des données
public class StatistiqueServiceImpl implements StatistiqueService {

    private final StatistiqueRepo statistiqueRepo;
    private final FormationRepo formationRepo;

    public StatistiqueServiceImpl(StatistiqueRepo statistiqueRepo, FormationRepo formationRepo) {
        this.statistiqueRepo = statistiqueRepo;
        this.formationRepo = formationRepo;
    }

    /**
     * Récupère ou crée les statistiques pour une formation donnée.
     * C'est une méthode helper utilisée par les autres méthodes.
     */
    private Statistique getOrCreateStatistique(Long formationId) {
        Optional<Statistique> statsOpt = statistiqueRepo.findByFormationId(formationId);

        if (statsOpt.isPresent()) {
            return statsOpt.get();
        } else {
            // Si pas de stats, on les crée
            Formation formation = formationRepo.findById(formationId)
                    .orElseThrow(() -> new RuntimeException("Formation introuvable avec ID: " + formationId));

            Statistique newStats = new Statistique(formation);
            return statistiqueRepo.save(newStats);
        }
    }

    @Override
    public Statistique getStatistiquesByFormationId(Long formationId) {
        return getOrCreateStatistique(formationId);
    }

    @Override
    public Statistique initStatistiques(Long formationId) {
        return getOrCreateStatistique(formationId);
    }

    @Override
    public void incrementerVues(Long formationId) {
        Statistique stats = getOrCreateStatistique(formationId);
        stats.setNbVues(stats.getNbVues() + 1);
        stats.setDerniereMiseAJour(LocalDateTime.now());
        statistiqueRepo.save(stats);
    }

    @Override
    public void nouvelleInscription(Long formationId, double montant) {
        Statistique stats = getOrCreateStatistique(formationId);

        stats.setNbInscrits(stats.getNbInscrits() + 1);
        stats.setChiffreAffaires(stats.getChiffreAffaires() + montant);
        stats.setDerniereMiseAJour(LocalDateTime.now());

        statistiqueRepo.save(stats);
    }

    @Override
    public void incrementerCompletion(Long formationId) {
        Statistique stats = getOrCreateStatistique(formationId);
        stats.setNbTermine(stats.getNbTermine() + 1);
        statistiqueRepo.save(stats);
    }

    @Override
    public void mettreAJourNote(Long formationId, double nouvelleNote) {
        Statistique stats = getOrCreateStatistique(formationId);

        // Algorithme de mise à jour de moyenne glissante
        double ancienneMoyenne = stats.getNoteMoyenne();
        int ancienNbAvis = stats.getNbAvis();

        // Calcul du nouveau score total
        double nouveauTotal = (ancienneMoyenne * ancienNbAvis) + nouvelleNote;
        int nouveauNbAvis = ancienNbAvis + 1;

        // Nouvelle moyenne
        double nouvelleMoyenne = nouveauTotal / nouveauNbAvis;

        // Arrondir à 1 chiffre après la virgule pour être propre (ex: 4.5)
        nouvelleMoyenne = Math.round(nouvelleMoyenne * 10.0) / 10.0;

        stats.setNoteMoyenne(nouvelleMoyenne);
        stats.setNbAvis(nouveauNbAvis);

        statistiqueRepo.save(stats);
    }

    @Override
    public Map<String, Object> getGlobalStatistiques() {
        List<Statistique> allStats = statistiqueRepo.findAll();

        long totalEtudiants = 0;
        double totalRevenus = 0;
        long totalVues = 0;

        // Calcul des moyennes globales
        double sommeNotes = 0;
        int countFormationsNotees = 0;

        for (Statistique s : allStats) {
            totalEtudiants += s.getNbInscrits();
            totalRevenus += s.getChiffreAffaires();
            totalVues += s.getNbVues();

            if (s.getNbAvis() > 0) {
                sommeNotes += s.getNoteMoyenne();
                countFormationsNotees++;
            }
        }

        double noteGlobale = (countFormationsNotees > 0) ? (sommeNotes / countFormationsNotees) : 0;
        noteGlobale = Math.round(noteGlobale * 10.0) / 10.0;

        Map<String, Object> globalStats = new HashMap<>();
        globalStats.put("totalEtudiants", totalEtudiants);
        globalStats.put("totalRevenus", totalRevenus);
        globalStats.put("totalVues", totalVues);
        globalStats.put("noteGlobale", noteGlobale);
        globalStats.put("formationsActives", allStats.size());

        return globalStats;
    }
}
