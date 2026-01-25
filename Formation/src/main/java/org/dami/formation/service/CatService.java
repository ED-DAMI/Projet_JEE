package org.dami.formation.service;


import org.dami.formation.entity.Categorie;
import java.util.List;

public interface CatService {
    List<String> getCategorieNames();
    void save(Categorie categorie);
    void remove(String name);

    List<Categorie> getAll();
}
