package com.example.social_media.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PostCreationRequest(
        @NotNull(message = "Post must have content!") @Size(min = 1, max = 255, message = "content must be between 1 and 255 characters.") String content) {
}
