package org.yolearn.personnelservice.dto;

import jakarta.validation.constraints.*;
import lombok.Data;
import java.util.List;


public class CreateUserInput {

    @NotBlank(message = "First name is required")
    private String firstName;

    @NotBlank(message = "Last name is required")
    private String lastName;

    @Email(message = "Invalid email format")
    @NotBlank(message = "Email is required")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;

    @NotEmpty(message = "At least one role is required")
    private List<String> roleNames;

    public CreateUserInput() {
    }

    public CreateUserInput(String firstName, String lastName, String email, String password, List<String> roleNames) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.roleNames = roleNames;
    }

    public String getFirstName() {
        return firstName;
    }

    public CreateUserInput setFirstName(String firstName) {
        this.firstName = firstName;
        return this;
    }

    public String getLastName() {
        return lastName;
    }

    public CreateUserInput setLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public CreateUserInput setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getPassword() {
        return password;
    }

    public CreateUserInput setPassword(String password) {
        this.password = password;
        return this;
    }

    public List<String> getRoleNames() {
        return roleNames;
    }

    public CreateUserInput setRoleNames(List<String> roleNames) {
        this.roleNames = roleNames;
        return this;
    }
}
