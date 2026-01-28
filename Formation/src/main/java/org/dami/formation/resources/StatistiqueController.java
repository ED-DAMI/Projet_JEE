package org.dami.formation.resources;
import org.dami.formation.entity.Statistique;
import org.dami.formation.service.StatistiqueService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/formations/stats") // Autorise Angular à appeler ces API
public class StatistiqueController {

    private final StatistiqueService statistiqueService;

    public StatistiqueController(StatistiqueService statistiqueService) {
        this.statistiqueService = statistiqueService;
    }


    /**
     * 1. API pour le Dashboard Admin (Cartes du haut)
     * URL: GET /api/stats/global
     * Retourne: { "totalEtudiants": 150, "totalRevenus": 2500.0, ... }
     */
    @GetMapping("/global")
    public ResponseEntity<Map<String, Object>> getGlobalStats() {
        Map<String, Object> stats = statistiqueService.getGlobalStatistiques();
        return ResponseEntity.ok(stats);
    }

    /**
     * 2. Obtenir les stats d'une formation précise
     * URL: GET /api/stats/formation/{id}
     */
    @GetMapping("/formation/{id}")
    public ResponseEntity<Statistique> getStatsByFormation(@PathVariable Long id) {
        Statistique stats = statistiqueService.getStatistiquesByFormationId(id);
        return ResponseEntity.ok(stats);
    }

    /**
     * 3. Incrémenter le compteur de vues (à appeler quand on ouvre une formation)
     * URL: POST /api/stats/formation/{id}/view
     */
    @PostMapping("/formation/{id}/view")
    public ResponseEntity<Void> incrementView(@PathVariable Long id) {
        statistiqueService.incrementerVues(id);
        return ResponseEntity.ok().build();
    }

    // Note : Les inscriptions et les notes ne sont pas exposées ici en POST/PUT public,
    // car elles doivent être déclenchées par le PaiementController ou l'AvisController
    // pour des raisons de sécurité.
}
