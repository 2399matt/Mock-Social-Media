package com.example.social_media.dto;

import java.time.LocalDateTime;

public record ProfileDTO(String userId, String username, String description, String avatarUrl,
                         LocalDateTime createdAt) {
}
