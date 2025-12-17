package org.yolearn.personnelservice.graphql;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.yolearn.personnelservice.entities.User;
import org.yolearn.personnelservice.service.UserService;

import java.util.List;

@Controller

public class UserQueryResolver {

    private final UserService userService;

    public UserQueryResolver(UserService userService) {
        this.userService = userService;
    }
    //    private UserService userService;
//
//    public UserQueryResolver(UserService userService) {
//        this.userService = userService;
//    }

    @QueryMapping
    public User userById(@Argument Long id) {
        return userService.findById(id);
    }

    @QueryMapping
    public User userByEmail(@Argument String email) {
        return userService.findByEmail(email);
    }

    @QueryMapping
    public List<User> allUsers() {
        return userService.findAll();
    }

    @QueryMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // ← Seuls les ADMIN
    public List<User> usersByRole(@Argument String roleName) {
        return userService.findByRole(roleName);
    }
}
