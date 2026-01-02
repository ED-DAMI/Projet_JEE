package org.dami.formation.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;



@Entity
public class Categorie {
    @Id
    private String name;
    private String description;

    public Categorie() {
    }

    public String getName() {
        return name;
    }

    public Categorie setName(String name) {
        this.name = name;
        return this;
    }

    public String getDescription() {
        return description;
    }

    public Categorie setDescription(String description) {
        this.description = description;
        return this;
    }

    public Categorie(String name, String description) {
        this.name = name;
        this.description = description;
    }
}
