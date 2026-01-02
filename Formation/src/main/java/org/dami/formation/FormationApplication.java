package org.dami.formation;

import org.dami.formation.entity.Categorie;
import org.dami.formation.repository.CategorieRepo;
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
    //@Bean
    CommandLineRunner start(CategorieRepo categorieRepo){
        return args ->{
            Categorie c1=new Categorie("AI","l'intelligent artificial");
            Categorie c2 =new Categorie("Big Data ","donner massive");
            categorieRepo.saveAll(List.of(c1,c2));

        };
    }
}
