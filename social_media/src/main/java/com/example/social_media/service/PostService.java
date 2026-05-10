package com.example.social_media.service;

import com.example.social_media.dao.PostRepo;
import com.example.social_media.dto.PostDTO;
import com.example.social_media.entity.Post;
import com.example.social_media.entity.PostLikes;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class PostService {

    private final PostRepo postRepo;

    private final LikeService likeService;

    public PostService(PostRepo postRepo, LikeService likeService) {
        this.postRepo = postRepo;
        this.likeService = likeService;
    }

    public Page<PostDTO> FindPostsByUserId(String userId, Pageable pageable) {
        return postRepo.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    public Page<PostDTO> findAllPosts(Pageable pageable) {
        return postRepo.findAllPosts(pageable);
    }

    public Page<PostDTO> findUserFeed(String userId, Pageable pageable) {
        return postRepo.findUserFeed(userId, pageable);
    }

    public Page<PostDTO> findPostsByContent(String term, Pageable pageable) {
        return postRepo.findPostsByContent(term, pageable);
    }

    public Page<PostDTO> findAllPostsByTerm(String term, Pageable pageable) {
        return postRepo.findAllPostsByTerm(term, pageable);
    }

    public Page<PostDTO> findUserFeedByTerm(String userId, String term, Pageable pageable) {
        return postRepo.findUserFeedByTerm(userId, term, pageable);
    }

    public Page<PostDTO> findPostsLikedByUserId(Set<Long> postIds, Pageable pageable) {
        return postRepo.findPostsLikedByUserId(pageable, postIds);
    }

    @Transactional
    public void likePost(Long postId) {
        postRepo.likePost(postId);
    }

    @Transactional
    public Post save(String userId, String content) {
        Post post = new Post();
        post.setUserId(userId);
        post.setContent(content);
        return postRepo.save(post);
    }

    @Transactional
    public boolean likePost(Long postId, String userId) {
        if (!likeService.existsByPostIdAndUserId(postId, userId)) {
            likePost(postId);
            likeService.save(new PostLikes(postId, userId));
            return true;
        }
        return false;
    }

    @Transactional
    public void delete(Post post) {
        postRepo.delete(post);
    }

    @Transactional
    public void deleteById(Long id) {
        postRepo.deleteById(id);
    }
}
