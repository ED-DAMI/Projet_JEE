package org.yolearn.personnelservice.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class JpaConfig {
    /* @EnableJpaAuditing fait 3 choses :

     Active le système d'auditing de Spring Data JPA
     Détecte les annotations @CreatedDate, @LastModifiedDate, @CreatedBy, @LastModifiedBy
     Remplit automatiquement ces champs lors des opérations CRUD
     (pas la peine de remplir ces champs,
     alors que dans le cas normale on obtiendra null si on ne les remplit pas manuellement)
    */
}