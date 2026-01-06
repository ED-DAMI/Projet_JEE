package org.dami.formation;

import org.dami.formation.entity.Categorie;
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
    @Bean
    CommandLineRunner start(FormationRepo fomrmation){
        return args ->{
           fomrmation.findAll()
                   .stream().forEach(System.out::println);
        };
    }
}
