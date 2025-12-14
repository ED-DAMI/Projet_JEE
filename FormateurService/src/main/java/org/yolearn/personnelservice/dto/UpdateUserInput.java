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
}