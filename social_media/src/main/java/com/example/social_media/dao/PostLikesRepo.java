package com.example.social_media.dao;

import com.example.social_media.entity.PostLikes;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface PostLikesRepo extends JpaRepository<PostLikes, Long> {

//    @Query("SELECT NEW com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes)" +
//            "FROM Post p JOIN Profile pr ON pr.userId = p.userId WHERE p.userId=:userId")
//    Page<PostDTO> getLikedPosts(@Param("userId") String userId, Pageable pageable);

    boolean existsByPostIdAndUserId(Long postId, String userId);

    @Query("SELECT l.postId FROM PostLikes l WHERE l.userId=:userId")
    Set<Long> findPostsLikedBy(@Param("userId") String userId);

}
