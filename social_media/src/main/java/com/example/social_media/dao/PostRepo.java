package com.example.social_media.dao;

import com.example.social_media.dto.PostDTO;
import com.example.social_media.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface PostRepo extends JpaRepository<Post, Long> {

    // Find all posts made by the user with the given id, sort by date.
    // Can be used to get current users posts AND posts if they are visiting another profile.
    @Query("SELECT new com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes) " +
            "FROM Post p " +
            "JOIN Profile pr ON p.userId = pr.userId " +
            "WHERE p.userId = :userId " +
            "ORDER BY p.createdAt DESC")
    Page<PostDTO> findByUserIdOrderByCreatedAtDesc(@Param("userId") String userId, Pageable pageable);

    @Query("SELECT new com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes)" +
            "FROM Post p " +
            "JOIN Profile pr ON p.userId = pr.userId")
    Page<PostDTO> findAllPosts(Pageable pageable);

    //TODO CHANGE THIS IN TO A JOIN FOR EFFICIENCY?

    // Find all posts by users who our current user is following.
    // Can be used for the main feed.
    @Query("SELECT new com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes) " +
            "FROM Post p " +
            "JOIN Profile pr ON p.userId = pr.userId " +
            "WHERE p.userId IN (SELECT f.recipientId FROM Follower f WHERE f.senderId = :userId AND f.status = 'ACCEPTED') " +
            "ORDER BY p.createdAt DESC")
    Page<PostDTO> findUserFeed(@Param("userId") String userId, Pageable pageable);

    // Find posts by pattern matching on the content of the post, load avatar + username for postDTO.
    @Query("SELECT new com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes) " +
            "FROM Post p " +
            "JOIN Profile pr ON p.userId = pr.userId " +
            "WHERE p.content LIKE CONCAT('%', :term, '%') " +
            "ORDER BY p.createdAt DESC")
    Page<PostDTO> findPostsByContent(@Param("term") String term, Pageable pageable);

    @Query("SELECT new com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes)" +
            "FROM Post p " +
            "JOIN Profile pr ON p.userId = pr.userId " +
            "WHERE p.content LIKE CONCAT('%', :term, '%') ")
    Page<PostDTO> findAllPostsByTerm(@Param("term") String term, Pageable pageable);

    @Query("SELECT new com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes) " +
            "FROM Post p " +
            "JOIN Profile pr ON p.userId = pr.userId " +
            "WHERE p.userId IN (SELECT f.recipientId FROM Follower f WHERE f.senderId = :userId AND f.status = 'ACCEPTED') " +
            "AND p.content LIKE CONCAT('%', :term, '%')" +
            "ORDER BY p.createdAt DESC")
    Page<PostDTO> findUserFeedByTerm(@Param("userId") String userId, @Param("term") String term, Pageable pageable);

    @Query("SELECT new com.example.social_media.dto.PostDTO(p.id, p.userId, p.content, p.createdAt, pr.username, pr.avatarUrl, p.likes)" +
            " FROM Post p " +
            "JOIN Profile pr ON p.userId=pr.userId " +
            "WHERE p.id IN :idList")
    Page<PostDTO> findPostsLikedByUserId(Pageable pageable, @Param("idList") Set<Long> idList);

    @Modifying
    @Query("UPDATE Post p SET p.likes = p.likes + 1 WHERE p.id=:postId")
    void likePost(@Param("postId") Long postId);


}
