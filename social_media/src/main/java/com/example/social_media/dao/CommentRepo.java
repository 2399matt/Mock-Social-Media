package com.example.social_media.dao;

import com.example.social_media.dto.CommentDTO;
import com.example.social_media.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CommentRepo extends JpaRepository<Comment, Long> {

    @Query("SELECT NEW com.example.social_media.dto.CommentDTO(c.id, c.postId, c.userId, c.body, pr.username, pr.avatarUrl) " +
            "FROM Comment c JOIN Profile pr ON c.userId = pr.userId WHERE c.postId = :postId")
    List<CommentDTO> findCommentsByPostId(@Param("postId") Long postId);
}
