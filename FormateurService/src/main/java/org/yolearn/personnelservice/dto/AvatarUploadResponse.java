package org.yolearn.personnelservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuppressWarnings("unused")
public class AvatarUploadResponse {
    private String imageUrl;
    private String message;
    private boolean success;
}