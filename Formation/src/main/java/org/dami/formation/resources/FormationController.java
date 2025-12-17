package org.dami.formation.resources;

import org.dami.formation.entity.Formation;
import org.dami.formation.repository.FormationRepo;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@RestController // Remplace @Component et gère implicitement le JSON
@RequestMapping("/api/formations") // Remplace @Path au niveau de la classe
public class FormationController {

    private final FormationRepo formationRepo;

    public FormationController(FormationRepo formationRepo) {
        this.formationRepo = formationRepo;
    }

    @PostMapping
    public ResponseEntity<?> createFormation(@RequestBody Formation formation) { // @RequestBody pour le JSON
        if (formation == null || formation.getTitre() == null || formation.getTitre().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body("Le titre de la formation est obligatoire.");
        }

        formation.setDerniereMiseAJour(LocalDate.now());
        Formation saved = formationRepo.save(formation);

        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFormation(@PathVariable("id") long id) { // @PathVariable remplace @PathParam
        Optional<Formation> optional = formationRepo.findById(id);
        return optional.map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body((Formation) null)); // Cast pour éviter l'ambiguïté, ou retourner un objet d'erreur
    }

    @GetMapping
    public ResponseEntity<List<Formation>> getAllFormation() {
        List<Formation> formations = formationRepo.findAll();
        return ResponseEntity.ok(formations);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFormation(@PathVariable("id") long id, @RequestBody Formation newData) {
        Optional<Formation> optional = formationRepo.findById(id);
        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Formation avec id " + id + " introuvable.");
        }

        Formation formation = optional.get();

        if (newData.getTitre() != null) formation.setTitre(newData.getTitre());

        formation.setDerniereMiseAJour(LocalDate.now());

        Formation updated = formationRepo.save(formation);

        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFormation(@PathVariable("id") long id) {
        Optional<Formation> optional = formationRepo.findById(id);

        if (optional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Impossible de supprimer : Formation introuvable.");
        }

        formationRepo.deleteById(id);
        System.out.println("formation supprimée avec succès " + id);

        return ResponseEntity.noContent().build(); // Renvoie 204 No Content
    }
}
