package org.yolearn.personnelservice.graphql;

import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;
import org.yolearn.personnelservice.entities.Role;
import org.yolearn.personnelservice.repository.RoleRepository;

import java.util.List;

@Controller

public class RoleQueryResolver {

    private final RoleRepository roleRepository;

    public RoleQueryResolver(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }
    //    private RoleRepository roleRepository;
//
//    public RoleQueryResolver(RoleRepository roleRepository) {
//        this.roleRepository = roleRepository;
//    }

    @QueryMapping
    public List<Role> allRoles() {
        return roleRepository.findAll();
    }

}
