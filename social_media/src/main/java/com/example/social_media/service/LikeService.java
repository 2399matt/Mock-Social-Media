package com.example.social_media.service;

import com.example.social_media.dao.PostLikesRepo;
import com.example.social_media.entity.PostLikes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class LikeService {

    private final PostLikesRepo postLikesRepo;

    public LikeService(PostLikesRepo postLikesRepo) {
        this.postLikesRepo = postLikesRepo;
    }

    public boolean existsByPostIdAndUserId(Long postId, String userId) {
        return postLikesRepo.existsByPostIdAndUserId(postId, userId);
    }

    public Set<Long> findPostsLikedBy(String userId) {
        return postLikesRepo.findPostsLikedBy(userId);
    }

    @Transactional
    public void save(PostLikes postLikes) {
        postLikesRepo.save(postLikes);
    }
}
