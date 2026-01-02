package org.dami.formation.repository;

import org.dami.formation.entity.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


public interface CategorieRepo extends JpaRepository<Categorie,String> {
}
