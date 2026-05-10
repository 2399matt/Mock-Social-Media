package com.example.social_media.controller;

import com.example.social_media.dto.*;
import com.example.social_media.entity.Post;
import com.example.social_media.entity.Profile;
import com.example.social_media.service.CommentService;
import com.example.social_media.service.LikeService;
import com.example.social_media.service.PostService;
import com.example.social_media.service.ProfileService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;
    private final LikeService likeService;
    private final CommentService commentService;
    private final ProfileService profileService;
    private final DtoMapper dtoMapper;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public PostController(PostService postService, LikeService likeService, CommentService commentService, ProfileService profileService, DtoMapper dtoMapper) {
        this.postService = postService;
        this.likeService = likeService;
        this.commentService = commentService;
        this.profileService = profileService;
        this.dtoMapper = dtoMapper;
    }

    // for profile component, only posts made by owner will be returned
    @GetMapping("/{userId}")
    public ResponseEntity<Page<PostDTO>> fetchPostsForProfile(@PathVariable String userId, Pageable pageable) {
        Page<PostDTO> posts = postService.FindPostsByUserId(userId, pageable);
        logger.info("Fetching posts for userId: " + userId);
        logger.info("Posts: {}", posts.getContent());
        return ResponseEntity.ok(posts);
    }

    // get all posts, term optional
    @GetMapping
    public ResponseEntity<Page<PostDTO>> findAllPosts(Pageable pageable, @RequestParam(required = false, name = "term") String term) {
        logger.info("Fetching all posts");
        Page<PostDTO> posts;
        if (term != null && !term.isEmpty()) {
            posts = postService.findAllPostsByTerm(term, pageable);
        } else {
            posts = postService.findAllPosts(pageable);
        }
        logger.info("All posts: {}", posts.getContent());
        return ResponseEntity.ok(posts);
    }

    // get feed, term optional
    @GetMapping("/feed")
    public ResponseEntity<Page<PostDTO>> fetchUserFeed(@AuthenticationPrincipal Jwt jwt, Pageable pageable, @RequestParam(required = false, name = "term") String term) {
        logger.info("Fetch user feed: {}", jwt.getSubject());
        Page<PostDTO> posts;
        if (term != null && !term.isEmpty()) {
            posts = postService.findUserFeedByTerm(jwt.getSubject(), term, pageable);
        } else {
            posts = postService.findUserFeed(jwt.getSubject(), pageable);
        }
        logger.info("Fetched User feed");
        return ResponseEntity.ok(posts);
    }

    // create post
    @PostMapping
    public ResponseEntity<PostDTO> createPost(@RequestBody @Valid PostCreationRequest request, @AuthenticationPrincipal Jwt jwt) {
        Profile profile = profileService.findById(jwt.getSubject());
        Post post = postService.save(profile.getUserId(), request.content());
        PostDTO postDTO = dtoMapper.postDTO(post, profile.getUsername(), profile.getAvatarUrl());
        //TODO not using the return val?
        return ResponseEntity.status(HttpStatus.CREATED).body(postDTO);
    }

    // fetch comments
    @GetMapping("/{postId}/comments")
    public ResponseEntity<List<CommentDTO>> fetchPostComments(@PathVariable Long postId) {
        List<CommentDTO> comments = commentService.findCommentsByPostId(postId);
        return ResponseEntity.ok(comments);
    }

    // create comment
    @PostMapping("/{postId}/comments")
    public ResponseEntity<CommentDTO> createComment(@PathVariable Long postId, @Valid @RequestBody CommentRequest request, @AuthenticationPrincipal Jwt jwt) {
        //TODO CommentDTO needs to be returned here if we make the array change. SEND IT.
        Profile profile = profileService.findById(jwt.getSubject());
        CommentDTO comment = commentService.save(request, profile, postId);
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }

    // like post
    @PostMapping("/{postId}/like")
    public ResponseEntity<Void> likePost(@PathVariable Long postId, @AuthenticationPrincipal Jwt jwt) {
        if (postService.likePost(postId, jwt.getSubject())) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // For current user
    @GetMapping("/liked")
    public ResponseEntity<Set<Long>> findLikedPosts(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        Set<Long> likedPosts = likeService.findPostsLikedBy(userId);
        return ResponseEntity.ok(likedPosts);
    }

    // For other users
    @GetMapping("/liked/{userId}")
    public ResponseEntity<Page<PostDTO>> findLikedPostsByUserId(@PathVariable String userId, Pageable pageable) {
        Set<Long> postIds = likeService.findPostsLikedBy(userId);
        return ResponseEntity.ok(postService.findPostsLikedByUserId(postIds, pageable));
    }
}
