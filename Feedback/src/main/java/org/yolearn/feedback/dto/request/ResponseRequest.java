package org.yolearn.feedback.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseRequest {

    @NotBlank(message = "Le contenu de la réponse est obligatoire")
    @Size(min = 10, message = "La réponse doit contenir au moins 10 caractères")
    private String content;
}