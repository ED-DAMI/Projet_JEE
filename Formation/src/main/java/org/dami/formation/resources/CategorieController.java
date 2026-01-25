package org.dami.formation.resources;

import lombok.AllArgsConstructor;
import org.dami.formation.entity.Categorie;
import org.dami.formation.service.CatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/formations/categories")
//@CrossOrigin("*")
public class CategorieController {

    private final CatService catService;

    public CategorieController(CatService catService) {
        this.catService = catService;
    }

    // 🔹 GET : récupérer les noms des catégories
    @GetMapping()
    public ResponseEntity<List<Categorie>> getCategorieNames() {
        return ResponseEntity.ok(catService.getAll());
    }


    @PostMapping
    public ResponseEntity<Categorie> save(@RequestBody Categorie categorie) {
        catService.save(categorie);
        return new ResponseEntity<>(categorie, HttpStatus.CREATED);
    }
    // 🔹 DELETE : supprimer une catégorie par nom
    @DeleteMapping("/{name}")
    public ResponseEntity<Void> delete(@PathVariable String name) {
        catService.remove(name);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/test")
    public String test() {
        return "Formation OK";
    }

}
