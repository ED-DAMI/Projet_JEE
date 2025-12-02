package org.dami.formationservice.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.util.List;

@Entity
public class Cours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private String resume;

    @ManyToOne
    @JoinColumn(name = "formation_id")
    @JsonBackReference
    private Formation formation;

    @OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<Chapitre> chapitres;

    // Constructeurs
    public Cours() {}

    public Cours(Long id, String titre, String resume, Formation formation, List<Chapitre> chapitres) {
        this.id = id;
        this.titre = titre;
        this.resume = resume;
        this.formation = formation;
        this.chapitres = chapitres;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getResume() { return resume; }
    public void setResume(String resume) { this.resume = resume; }

    public Formation getFormation() { return formation; }
    public void setFormation(Formation formation) { this.formation = formation; }

    public List<Chapitre> getChapitres() { return chapitres; }
    public void setChapitres(List<Chapitre> chapitres) { this.chapitres = chapitres; }

    // toString
    @Override
    public String toString() {
        return "Cours{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", resume='" + resume + '\'' +
                ", chapitres=" + chapitres +
                '}';
    }
}
