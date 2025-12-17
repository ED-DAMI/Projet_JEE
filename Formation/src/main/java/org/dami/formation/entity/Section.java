package org.dami.formation.entity;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import org.dami.formation.enmus.TypeContenu;

@Entity
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;

    @Enumerated(EnumType.STRING)
    private TypeContenu typeContenu;
     @Lob
     @Column(columnDefinition = "TEXT")
    private String contenu; // texte, lien vidéo, ou URL image

    @ManyToOne
    @JoinColumn(name = "chapitre_id")
    @JsonBackReference
    private Chapitre chapitre;

    // Constructeurs
    public Section() {}

    public Section(Long id, String titre, TypeContenu typeContenu, String contenu, Chapitre chapitre) {
        this.id = id;
        this.titre = titre;
        this.typeContenu = typeContenu;
        this.contenu = contenu;
        this.chapitre = chapitre;
    }

    // Getters et Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public TypeContenu getTypeContenu() { return typeContenu; }
    public void setTypeContenu(TypeContenu typeContenu) { this.typeContenu = typeContenu; }

    public String getContenu() { return contenu; }
    public void setContenu(String contenu) { this.contenu = contenu; }

    public Chapitre getChapitre() { return chapitre; }
    public void setChapitre(Chapitre chapitre) { this.chapitre = chapitre; }

    // toString
    @Override
    public String toString() {
        return "Section{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", typeContenu=" + typeContenu +
                ", contenu='" + contenu + '\'' +
                '}';
    }
}
