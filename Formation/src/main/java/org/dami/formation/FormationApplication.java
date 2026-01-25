package org.dami.formation;

import org.dami.formation.enmus.TypeContenu;
import org.dami.formation.entity.*;
import org.dami.formation.repository.CategorieRepo;
import org.dami.formation.repository.FormationRepo;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class FormationApplication {

    public static void main(String[] args) {
        SpringApplication.run(FormationApplication.class, args);
    }

    // 🔹 Affichage des formations existantes
    @Bean
    CommandLineRunner start(FormationRepo formationRepo) {
        return args -> {
            formationRepo.findAll().forEach(System.out::println);
        };
    }

    // 🔹 Initialisation des données
    //@Bean
    CommandLineRunner initData(FormationRepo formationRepository,
                               CategorieRepo categorieRepository) {

        return args -> {

            // ================== Catégories ==================
            Categorie catInfo = new Categorie("Informatique", "Formations en informatique");
            Categorie catData = new Categorie("Data Science", "Formations en data science");

            categorieRepository.save(catInfo);
            categorieRepository.save(catData);

            // ================== FORMATION 1 ==================
            Formation f1 = new Formation();
            f1.setTitre("Formation Spring Boot");
            f1.setDescription("Maîtriser Spring Boot et JPA");
            f1.setCategorie(catInfo);

            Cours cours1 = new Cours();
            cours1.setTitre("Introduction à Spring Boot");
            cours1.setResume("Bases de Spring Boot");
            cours1.setFormation(f1);

            Chapitre ch1 = new Chapitre();
            ch1.setTitre("Présentation");
            ch1.setCours(cours1);

            Section s1 = new Section(null, "Définition", TypeContenu.TEXTE,
                    "Spring Boot facilite le développement Java", ch1);
            Section s2 = new Section(null, "Vidéo Intro", TypeContenu.VIDEO,
                    "https://youtube.com/intro", ch1);

            ch1.setSections(List.of(s1, s2));
            cours1.setChapitres(List.of(ch1));
            f1.setCours(List.of(cours1));

            formationRepository.save(f1);

            // ================== FORMATION 2 ==================
            Formation f2 = new Formation();
            f2.setTitre("Formation Data Science");
            f2.setDescription("Analyse de données et Machine Learning");
            f2.setCategorie(catData);

            Cours cours2 = new Cours();
            cours2.setTitre("Python pour Data Science");
            cours2.setResume("Bases de Python");
            cours2.setFormation(f2);

            Chapitre ch2 = new Chapitre();
            ch2.setTitre("Numpy & Pandas");
            ch2.setCours(cours2);

            Section s3 = new Section(null, "Numpy", TypeContenu.TEXTE,
                    "Manipulation des tableaux numériques", ch2);
            Section s4 = new Section(null, "Pandas", TypeContenu.TEXTE,
                    "Analyse des données tabulaires", ch2);

            ch2.setSections(List.of(s3, s4));
            cours2.setChapitres(List.of(ch2));
            f2.setCours(List.of(cours2));

            formationRepository.save(f2);

            System.out.println("✅ Données initialisées avec succès !");


            Formation fAnova = new Formation();
            fAnova.setTitre("Analyse de la Variance (ANOVA)");
            fAnova.setDescription("Cours complet sur l'ANOVA à un facteur, modèles fixes et aléatoires, et comparaisons multiples.");
            fAnova.setNiveau("Avancé");
            fAnova.setPrix(199.99);
            fAnova.setPublier(true);
            fAnova.setCategorie(catData); // On la met dans "Data Science"

            // ------------------------------------------------------------
            // 2. Cours 1 : Introduction et Concepts Fondamentaux
            // ------------------------------------------------------------
            Cours cIntro = new Cours();
            cIntro.setTitre("Introduction à l'ANOVA");
            cIntro.setResume("Définitions, types de variables et types d'effets.");
            cIntro.setFormation(fAnova);

            // Chapitre 1.1 : Définitions
            Chapitre chDef = new Chapitre();
            chDef.setTitre("Qu'est-ce que l'ANOVA ?");
            chDef.setCours(cIntro);

            Section secDef = new Section(null, "Définition", TypeContenu.TEXTE,
                    "L'Analyse de la Variance (ANOVA) étudie l'effet d'une variable qualitative (facteur) sur une variable quantitative.", chDef);
            Section secHyp = new Section(null, "Hypothèses H0 et H1", TypeContenu.TEXTE,
                    "H0: Égalité des moyennes. H1: Au moins une différence significative.", chDef);

            chDef.setSections(List.of(secDef, secHyp));

            // Chapitre 1.2 : Les Types d'effets
            Chapitre chTypes = new Chapitre();
            chTypes.setTitre("Les différents types d'ANOVA");
            chTypes.setCours(cIntro);

            Section secFixe = new Section(null, "Type I : Effets Fixes", TypeContenu.TEXTE,
                    "Les traitements sont déterminés par le chercheur (ex: types d'alimentation déterminés).", chTypes);
            Section secAlea = new Section(null, "Type II : Effets Aléatoires", TypeContenu.TEXTE,
                    "Les traitements sont choisis aléatoirement (ex: régions d'élevage choisies au hasard).", chTypes);

            chTypes.setSections(List.of(secFixe, secAlea));
            cIntro.setChapitres(List.of(chDef, chTypes));

            // ------------------------------------------------------------
            // 3. Cours 2 : ANOVA à un facteur fixe
            // ------------------------------------------------------------
            Cours cFixe = new Cours();
            cFixe.setTitre("Modèle à un facteur fixe");
            cFixe.setResume("Modélisation, équations fondamentales et décomposition de la variance.");
            cFixe.setFormation(fAnova);

            // Chapitre 2.1 : Conditions d'application
            Chapitre chCond = new Chapitre();
            chCond.setTitre("Conditions d'application");
            chCond.setCours(cFixe);

            Section secNorm = new Section(null, "Normalité & Homoscédasticité", TypeContenu.TEXTE,
                    "Les résidus doivent suivre une loi normale. Les variances doivent être égales (homoscédasticité).", chCond);
            chCond.setSections(List.of(secNorm));

            // Chapitre 2.2 : Équation fondamentale
            Chapitre chEq = new Chapitre();
            chEq.setTitre("Décomposition de la variance");
            chEq.setCours(cFixe);

            Section secSce = new Section(null, "SCE Totale", TypeContenu.TEXTE,
                    "SCE_totale = SCE_intra + SCE_inter. Variation totale = Variation résiduelle + Variation du facteur.", chEq);
            Section secFisher = new Section(null, "Test de Fisher", TypeContenu.TEXTE,
                    "F = (SCE_facteur / p-1) / (SCE_residu / n-p). On compare F observé à la loi de Fisher.", chEq);

            chEq.setSections(List.of(secSce, secFisher));
            cFixe.setChapitres(List.of(chCond, chEq));

            // ------------------------------------------------------------
            // 4. Cours 3 : Comparaisons Multiples (Post-hoc)
            // ------------------------------------------------------------
            Cours cPostHoc = new Cours();
            cPostHoc.setTitre("Comparaisons Multiples a posteriori");
            cPostHoc.setResume("Identifier où se situent les différences (Bonferroni, Tukey, Contrastes).");
            cPostHoc.setFormation(fAnova);

            // Chapitre 3.1 : Tests Post-hoc
            Chapitre chTests = new Chapitre();
            chTests.setTitre("Les Tests Classiques");
            chTests.setCours(cPostHoc);

            Section secBonf = new Section(null, "Bonferroni", TypeContenu.TEXTE,
                    "Modification du risque alpha pour maintenir le risque global <= 0.05.", chTests);
            Section secNewman = new Section(null, "Student-Newman-Keuls", TypeContenu.TEXTE,
                    "Classement des moyennes et calcul des différences significatives par étapes.", chTests);

            chTests.setSections(List.of(secBonf, secNewman));

            // Chapitre 3.2 : Contrastes
            Chapitre chContr = new Chapitre();
            chContr.setTitre("Méthode des Contrastes");
            chContr.setCours(cPostHoc);

            Section secOrtho = new Section(null, "Contrastes Orthogonaux", TypeContenu.TEXTE,
                    "Comparaisons planifiées a priori. Deux contrastes sont orthogonaux si la somme du produit de leurs coefficients est nulle.", chContr);

            chContr.setSections(List.of(secOrtho));
            cPostHoc.setChapitres(List.of(chTests, chContr));


            fAnova.setCours(List.of(cIntro, cFixe, cPostHoc));

            formationRepository.save(fAnova);

            System.out.println("✅ Formation 'Analyse de la Variance' ajoutée avec succès !");


            Cours cAlea = new Cours();
            cAlea.setTitre("Modèle à un facteur aléatoire");
            cAlea.setResume("Spécificités du modèle aléatoire, hypothèses sur les variances et règles de décision.");
            cAlea.setFormation(fAnova);

            // Chapitre 4.1 : Modèle Théorique
            Chapitre chModeleAlea = new Chapitre();
            chModeleAlea.setTitre("Le Modèle Aléatoire");
            chModeleAlea.setCours(cAlea);

            Section secDefAlea = new Section(null, "Définition", TypeContenu.TEXTE,
                    "Contrairement au modèle fixe, ici les modalités sont tirées au hasard d'une population. On s'intéresse aux composantes de la variance.", chModeleAlea);
            Section secEqAlea = new Section(null, "Équation", TypeContenu.TEXTE,
                    "y_ij = mu + alpha_i + epsilon_ij. Ici alpha_i est une variable aléatoire suivant une loi Normale(0, sigma_alpha).", chModeleAlea);

            chModeleAlea.setSections(List.of(secDefAlea, secEqAlea));

            // Chapitre 4.2 : Tests et Conclusion
            Chapitre chTestAlea = new Chapitre();
            chTestAlea.setTitre("Test d'hypothèses");
            chTestAlea.setCours(cAlea);

            Section secHypAlea = new Section(null, "Hypothèse H0", TypeContenu.TEXTE,
                    "On teste H0 : sigma_alpha² = 0 (la variance due au facteur est nulle) contre H1 : sigma_alpha² > 0.", chTestAlea);
            Section secConclusion = new Section(null, "Règle de décision", TypeContenu.TEXTE,
                    "Bien que le modèle diffère, la statistique F se calcule de la même façon : F = MS_inter / MS_intra. Cependant, les tests post-hoc n'ont pas de sens ici.", chTestAlea);

            chTestAlea.setSections(List.of(secHypAlea, secConclusion));
            cAlea.setChapitres(List.of(chModeleAlea, chTestAlea));

            // ------------------------------------------------------------
            // Sauvegarde globale (Mise à jour pour inclure tous les cours)
            // ------------------------------------------------------------

            // On inclut : Intro, Fixe, Post-Hoc ET Aléatoire
            fAnova.setCours(List.of(cIntro, cFixe, cPostHoc, cAlea));

            formationRepository.save(fAnova);

            System.out.println("✅ Formation 'Analyse de la Variance' (Complet) ajoutée avec succès !");

        };
    }
}
