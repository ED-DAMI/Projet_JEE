package org.dami.formation.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
public class Statistique {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Compteurs de base
    private long nbVues;          // Nombre de fois que la page formation a été vue
    private long nbInscrits;      // Nombre d'étudiants ayant acheté/rejoint
    private long nbTermine;       // Nombre d'étudiants ayant fini à 100%

    // Indicateurs financiers et qualité
    private double chiffreAffaires; // Total des gains générés par cette formation
    private double noteMoyenne;     // Moyenne des avis (ex: 4.5)
    private int nbAvis;             // Nombre total d'avis déposés

    private LocalDateTime derniereMiseAJour;

    // Relation vers la Formation (OneToOne)
    @OneToOne
    @JoinColumn(name = "formation_id", referencedColumnName = "id")
    @JsonIgnore // Pour éviter les boucles infinies lors de la sérialisation
    private Formation formation;

    // --- Constructeurs ---

    public Statistique() {
        this.nbVues = 0;
        this.nbInscrits = 0;
        this.nbTermine = 0;
        this.chiffreAffaires = 0.0;
        this.noteMoyenne = 0.0;
        this.nbAvis = 0;
        this.derniereMiseAJour = LocalDateTime.now();
    }

    public Statistique(Formation formation) {
        this();
        this.formation = formation;
    }

    // --- Méthodes Utiles ---

    // Calculer le taux de complétion pour le dashboard
    public double getTauxCompletion() {
        if (nbInscrits == 0) return 0.0;
        return (double) nbTermine / nbInscrits * 100;
    }

    // --- Getters et Setters ---

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public long getNbVues() { return nbVues; }
    public void setNbVues(long nbVues) { this.nbVues = nbVues; }

    public long getNbInscrits() { return nbInscrits; }
    public void setNbInscrits(long nbInscrits) { this.nbInscrits = nbInscrits; }

    public long getNbTermine() { return nbTermine; }
    public void setNbTermine(long nbTermine) { this.nbTermine = nbTermine; }

    public double getChiffreAffaires() { return chiffreAffaires; }
    public void setChiffreAffaires(double chiffreAffaires) { this.chiffreAffaires = chiffreAffaires; }

    public double getNoteMoyenne() { return noteMoyenne; }
    public void setNoteMoyenne(double noteMoyenne) { this.noteMoyenne = noteMoyenne; }

    public int getNbAvis() { return nbAvis; }
    public void setNbAvis(int nbAvis) { this.nbAvis = nbAvis; }

    public LocalDateTime getDerniereMiseAJour() { return derniereMiseAJour; }
    public void setDerniereMiseAJour(LocalDateTime derniereMiseAJour) { this.derniereMiseAJour = derniereMiseAJour; }

    public Formation getFormation() { return formation; }
    public void setFormation(Formation formation) { this.formation = formation; }
}
