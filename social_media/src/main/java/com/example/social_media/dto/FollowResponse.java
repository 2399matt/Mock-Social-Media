package com.example.social_media.dto;

import java.util.List;

public record FollowResponse(List<FollowerListItem> followers, List<FollowerListItem> following) {
}
