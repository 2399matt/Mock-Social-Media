package com.example.social_media.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotNull(message = "Comment requires a body") @Size(min = 1, max = 255, message = "Comment must be between 1-255 characters.") String body) {
}
