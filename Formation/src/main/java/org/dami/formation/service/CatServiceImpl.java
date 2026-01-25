package org.dami.formation.service;

import lombok.AllArgsConstructor;
import org.dami.formation.entity.Categorie;
import org.dami.formation.repository.CategorieRepo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service

public class CatServiceImpl implements CatService {
    private final CategorieRepo categorieRepo;

    public CatServiceImpl(CategorieRepo categorieRepo) {
        this.categorieRepo = categorieRepo;
    }

    @Override
    public List<String> getCategorieNames() {
        return categorieRepo.findAll()
                .stream()
                .map(Categorie::getName)
                .toList();
    }

    @Override
    public void save(Categorie categorie) {
        categorieRepo.save(categorie);
    }

    @Override
    public void remove(String name) {
        categorieRepo.deleteById(name);
    }

    @Override
    public List<Categorie> getAll() {
        return categorieRepo.findAll();
    }
}
