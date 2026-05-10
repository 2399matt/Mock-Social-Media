package com.example.social_media.dto;

import java.time.LocalDateTime;

//TODO LIKES COUNT ADDED, WON'T WORK UNTIL IT'S DONE.
public record PostDTO(Long id,
                      String userId,
                      String content,
                      LocalDateTime createdAt,
                      String username,
                      String avatarUrl,
                      int likes) {
}
