package com.example.social_media.service;

import com.example.social_media.dao.CommentRepo;
import com.example.social_media.dto.CommentDTO;
import com.example.social_media.dto.CommentRequest;
import com.example.social_media.entity.Comment;
import com.example.social_media.entity.Profile;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepo commentRepo;

    public CommentService(CommentRepo commentRepo) {
        this.commentRepo = commentRepo;
    }

    public List<CommentDTO> findCommentsByPostId(Long postId) {
        return commentRepo.findCommentsByPostId(postId);
    }

    @Transactional
    public CommentDTO save(CommentRequest commentRequest, Profile profile, Long postId) {
        Comment comment = new Comment();
        comment.setBody(commentRequest.body());
        comment.setUserId(profile.getUserId());
        comment.setPostId(postId);
        return toDTO(commentRepo.save(comment), profile);
    }

    @Transactional
    public void delete(Comment comment) {
        commentRepo.delete(comment);
    }

    private CommentDTO toDTO(Comment comment, Profile profile) {
        return new CommentDTO(comment.getId(), comment.getPostId(), comment.getUserId(), comment.getBody(), profile.getUsername(), profile.getAvatarUrl());
    }
}
