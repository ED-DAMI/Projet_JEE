package org.dami.formation.service;



import org.dami.formation.entity.Statistique;
import java.util.Map;

public interface StatistiqueService {

    // Récupérer les stats d'une formation (crée l'objet s'il n'existe pas)
    Statistique getStatistiquesByFormationId(Long formationId);

    // Initialiser les stats pour une nouvelle formation
    Statistique initStatistiques(Long formationId);

    // Incrémenter le compteur de vues (à appeler quand on visite la page détails)
    void incrementerVues(Long formationId);

    // Enregistrer une nouvelle vente/inscription
    void nouvelleInscription(Long formationId, double montant);

    // Enregistrer qu'un étudiant a terminé la formation
    void incrementerCompletion(Long formationId);

    // Mettre à jour la note moyenne suite à un nouvel avis
    void mettreAJourNote(Long formationId, double nouvelleNote);

    // Récupérer les données globales pour le Dashboard Admin (Total revenus, Total étudiants...)
    Map<String, Object> getGlobalStatistiques();
}
