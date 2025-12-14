package org.yolearn.personnelservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.yolearn.personnelservice.entities.Role;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String name);
    List<Role> findByNameIn(List<String> names);
    boolean existsByName(String name);

}