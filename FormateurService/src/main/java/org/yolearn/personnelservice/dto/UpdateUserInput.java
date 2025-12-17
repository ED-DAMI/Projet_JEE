package org.yolearn.personnelservice.dto;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UpdateUserInput {
    private String firstName;
    private String lastName;

    @Email(message = "Invalid email format")
    private String email;

    private String imageUrl;

    public UpdateUserInput(String firstName, String lastName, String email, String imageUrl) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.imageUrl = imageUrl;
    }

    public UpdateUserInput() {
    }

    public String getFirstName() {
        return firstName;
    }

    public UpdateUserInput setFirstName(String firstName) {
        this.firstName = firstName;
        return this;
    }

    public String getLastName() {
        return lastName;
    }

    public UpdateUserInput setLastName(String lastName) {
        this.lastName = lastName;
        return this;
    }

    public String getEmail() {
        return email;
    }

    public UpdateUserInput setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public UpdateUserInput setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
        return this;
    }
}
