package com.example.social_media.dto;

import com.example.social_media.entity.Post;
import com.example.social_media.entity.Profile;
import org.springframework.stereotype.Component;


@Component
public class DtoMapper {

    public ProfileDTO profileDTO(Profile profile) {
        return new ProfileDTO(profile.getUserId(), profile.getUsername(), profile.getDescription(), profile.getAvatarUrl(), profile.getCreatedAt());
    }

    public PostDTO postDTO(Post post, String username, String avatarUrl) {
        return new PostDTO(post.getId(), post.getUserId(), post.getContent(), post.getCreatedAt(), username, avatarUrl, post.getLikes());
    }

}
