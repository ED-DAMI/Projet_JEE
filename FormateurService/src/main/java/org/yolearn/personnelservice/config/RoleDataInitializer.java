package org.yolearn.personnelservice.config;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.yolearn.personnelservice.entities.Role;
import org.yolearn.personnelservice.repository.RoleRepository;

@Component

public class RoleDataInitializer {

    private final RoleRepository roleRepository;

    public RoleDataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @PostConstruct
    @Transactional
    public void initRoles() {
        if (roleRepository.count() == 0) {
            Role participant = new Role();
            participant.setName("ROLE_PARTICIPANT");
            participant.setDescription("Student/Learner role");
            roleRepository.save(participant);

            Role instructor = new Role();
            instructor.setName("ROLE_INSTRUCTOR");
            instructor.setDescription("Teacher/Trainer role");
            roleRepository.save(instructor);

            Role admin = new Role();
            admin.setName("ROLE_ADMIN");
            admin.setDescription("Administrator role");
            roleRepository.save(admin);

            System.out.println("✅ Roles initialized: PARTICIPANT, INSTRUCTOR, ADMIN");
        }
    }
}
