package org.yolearn.personnelservice.graphql;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.yolearn.personnelservice.dto.CreateUserInput;
import org.yolearn.personnelservice.dto.UpdateUserInput;
import org.yolearn.personnelservice.entities.User;
import org.yolearn.personnelservice.service.UserService;

@Controller

public class UserMutationResolver {

    private final UserService userService;

    public UserMutationResolver(UserService userService) {
        this.userService = userService;
    }
    //    private UserService userService;
//
//    public UserMutationResolver(UserService userService) {
//        this.userService = userService;
//    }

    @MutationMapping
    public User createUser(@Argument @Valid CreateUserInput input) {
        return userService.createUser(input);
    }

    @MutationMapping
    public User updateUser(@Argument Long id, @Argument @Valid UpdateUserInput input) {
        return userService.updateUser(id, input);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')") // ← Seuls les ADMIN
    public Boolean deleteUser(@Argument Long id) {
        userService.deleteUser(id);
        return true;
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public User assignRole(@Argument Long userId, @Argument String roleName) {
        return userService.assignRole(userId, roleName);
    }

    @MutationMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public User removeRole(@Argument Long userId, @Argument String roleName) {
        return userService.removeRole(userId, roleName);
    }
}
