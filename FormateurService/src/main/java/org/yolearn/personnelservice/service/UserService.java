package org.yolearn.personnelservice.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.yolearn.personnelservice.dto.CreateUserInput;
import org.yolearn.personnelservice.dto.UpdateUserInput;
//import org.yolearn.personnelservice.dto.UserDTO;
import org.yolearn.personnelservice.entities.*;
import org.yolearn.personnelservice.exception.DuplicateResourceException;
import org.yolearn.personnelservice.repository.RoleRepository;
import org.yolearn.personnelservice.repository.UserRepository;

import java.util.List;

@Service
@Transactional

public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public List<User> findByRole(String roleName) {
        return userRepository.findByRoleName(roleName);
    }

    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }

    public User updateUser(Long id, UpdateUserInput input) {
        User user = findById(id);

        if (input.getFirstName() != null) {
            user.setFirstName(input.getFirstName());
        }
        if (input.getLastName() != null) {
            user.setLastName(input.getLastName());
        }
        if (input.getEmail() != null && !user.getEmail().equals(input.getEmail())) {
            if (userRepository.existsByEmail(input.getEmail())) {
                throw new DuplicateResourceException("Email already exists: " + input.getEmail());
            }
            user.setEmail(input.getEmail());
        }
        if (input.getImageUrl() != null) {
            user.setImageUrl(input.getImageUrl());
        }

        return userRepository.save(user);
    }

    public User assignRole(Long userId, String roleName) {
        User user = findById(userId);
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        user.addRole(role);
        return userRepository.save(user);
    }

    public User removeRole(Long userId, String roleName) {
        User user = findById(userId);
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));

        user.removeRole(role);
        return userRepository.save(user);
    }

    public User createUser(CreateUserInput input) {
        if (userRepository.existsByEmail(input.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + input.getEmail());
        }

        User user = new User();
        user.setFirstName(input.getFirstName());
        user.setLastName(input.getLastName());
        user.setEmail(input.getEmail());
        user.setPassword(passwordEncoder.encode(input.getPassword()));

        for (String roleName : input.getRoleNames()) {
            Role role = roleRepository.findByName(roleName)
                    .orElseThrow(() -> new ResourceNotFoundException("Role not found: " + roleName));
            user.addRole(role);
        }

        return userRepository.save(user);
    }
}
