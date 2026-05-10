package com.example.social_media.dto;

public record CommentDTO(Long id, Long postId, String userId, String body, String username, String avatarUrl) {
}
