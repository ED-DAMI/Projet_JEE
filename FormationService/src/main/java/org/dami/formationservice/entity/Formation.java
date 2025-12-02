package org.dami.formationservice.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.List;

@Entity
public class Formation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String titre;
    private String description;
    private String niveau;
    private String image;
    private LocalDate derniereMiseAJour;





    @OneToMany(mappedBy = "formation", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<Cours> cours;

    // Constructeurs
    public Formation() {}

    public Formation(Long id, String titre, String description, String niveau, String image, List<Cours> cours) {
        this.id = id;
        this.titre = titre;
        this.description = description;
        this.niveau = niveau;
        this.image = image;
        this.cours = cours;
    }
    public LocalDate getDerniereMiseAJour() {
        return derniereMiseAJour;
    }

    public Formation setDerniereMiseAJour(LocalDate derniereMiseAJour) {
        this.derniereMiseAJour = derniereMiseAJour;
        return this;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getNiveau() { return niveau; }
    public void setNiveau(String niveau) { this.niveau = niveau; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public List<Cours> getCours() { return cours; }
    public void setCours(List<Cours> cours) { this.cours = cours; }

    // toString
    @Override
    public String toString() {
        return "Formation{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", description='" + description + '\'' +
                ", niveau='" + niveau + '\'' +
                ", image='" + image + '\'' +
                ", cours=" + cours +
                '}';
    }
}
