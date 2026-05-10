package com.example.social_media.controller;

import com.example.social_media.dto.*;
import com.example.social_media.entity.Profile;
import com.example.social_media.exception.FollowerNotFoundException;
import com.example.social_media.service.AvatarService;
import com.example.social_media.service.FollowerService;
import com.example.social_media.service.ProfileService;
import org.jspecify.annotations.NonNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@RestController
@RequestMapping("/api/profiles")
public class ProfileController {

    private final ExecutorService executor;
    private final Logger logger = LoggerFactory.getLogger(ProfileController.class);
    private final ProfileService profileService;
    private final AvatarService avatarService;
    private final FollowerService followerService;
    private final DtoMapper dtoMapper;

    public ProfileController(ExecutorService executor, ProfileService profileService, AvatarService avatarService, FollowerService followerService, DtoMapper dtoMapper) {
        this.executor = executor;
        this.profileService = profileService;
        this.avatarService = avatarService;
        this.followerService = followerService;
        this.dtoMapper = dtoMapper;
    }

    // For initial navbar load only. ResourceHandler will be used in all other cases once we have the user object.
    @GetMapping("/me/avatar")
    public ResponseEntity<AvatarResponse> fetchUserAvatar(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        Profile profile = profileService.findById(userId);
        return ResponseEntity.ok(new AvatarResponse(profile.getAvatarUrl()));
    }

    // pending requests, curr user
    @GetMapping("/me/pending")
    public ResponseEntity<List<FollowerListItem>> fetchPendingFollowRequests(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        List<String> pendingIds = followerService.findPendingRequests(userId);
        List<FollowerListItem> pendingFollowers = profileService.findFollowerListForUser(userId, pendingIds);
        return ResponseEntity.ok(pendingFollowers);
    }

    // update description / username (uniqueness for username checked in service).
    @PutMapping("/me")
    public ResponseEntity<ProfileDTO> updateCurrentUserProfile(@AuthenticationPrincipal Jwt jwt, @RequestBody ProfileUpdateDTO profileUpdateDTO) {
        String userId = jwt.getSubject();
        Profile profile = profileService.updateProfile(userId, profileUpdateDTO);
        return ResponseEntity.ok(dtoMapper.profileDTO(profile));
    }

    // upload new avatar.
    @PostMapping("/me/avatar")
    public ResponseEntity<AvatarResponse> updateUserAvatar(@RequestParam("avatar") MultipartFile image, @AuthenticationPrincipal Jwt jwt) {
        String newAvatarUrl = avatarService.updateAvatarImage(image);
        profileService.updateProfileAvatar(jwt.getSubject(), newAvatarUrl);
        return ResponseEntity.ok(new AvatarResponse(newAvatarUrl));
    }

    // enabled virtual threads, keeping futures for parallelism
    // fetches current users followers and followings. Replaced the two-endpoint approach.
    @GetMapping("/me/follows")
    public ResponseEntity<FollowResponse> fetchCurrentUsersFollows(@AuthenticationPrincipal Jwt jwt) {
        String userId = jwt.getSubject();
        logger.info("Fetching followers for user {}", userId);
        return getFollowResponseResponseEntity(userId);
    }

    @NonNull
    private ResponseEntity<FollowResponse> getFollowResponseResponseEntity(String userId) {
            Future<List<FollowerListItem>> followersFuture = executor.submit(() -> {
                List<String> ids = followerService.findFollowerIds(userId);
                return profileService.findFollowerListForUser(userId, ids);
            });

            Future<List<FollowerListItem>> followingFuture = executor.submit(() -> {
                List<String> ids = followerService.findFollowingIds(userId);
                return profileService.findFollowerListForUser(userId, ids);
            });
            try {
                return ResponseEntity.ok(new FollowResponse(followersFuture.get(), followingFuture.get()));
            } catch (Exception e) {
                throw new FollowerNotFoundException("Follower fetching issue for: " + userId);
            }
    }

    // get profile by id (routeLocator is using same pattern, should be good).
    @GetMapping("/{userId}")
    public ResponseEntity<ProfileDTO> fetchUserProfile(@PathVariable String userId) {
        Profile profile = profileService.findById(userId);
        return ResponseEntity.ok(dtoMapper.profileDTO(profile));
    }

    // fetches users followers and followings based on userId. Replaced two-endpoint approach.
    @GetMapping("/{userId}/follows")
    public ResponseEntity<FollowResponse> fetchFollowersAndFollowing(@PathVariable String userId) {
        return getFollowResponseResponseEntity(userId);
    }

    // accept a follow request.
    @PostMapping("/requests/{senderId}/accept")
    public ResponseEntity<Void> acceptFollowRequest(@PathVariable String senderId, @AuthenticationPrincipal Jwt jwt) {
        followerService.acceptRequest(senderId, jwt.getSubject());
        return ResponseEntity.ok().build();
    }

    // send a follow request.
    @PostMapping("/requests/{recipId}/send")
    public ResponseEntity<Void> sendFollowRequest(@PathVariable String recipId, @AuthenticationPrincipal Jwt jwt) {
        if (followerService.createRequest(jwt.getSubject(), recipId)) {
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.badRequest().build();
    }

    //  reject a follow request.
    @PostMapping("/requests/{senderId}/reject")
    public ResponseEntity<Void> rejectFollowRequest(@PathVariable String senderId, @AuthenticationPrincipal Jwt jwt) {
        followerService.rejectRequest(senderId, jwt.getSubject());
        return ResponseEntity.ok().build();
    }

    // send an unfollow request.
    @PostMapping("/requests/{recipId}/unfollow")
    public ResponseEntity<Void> unfollowRequest(@PathVariable String recipId, @AuthenticationPrincipal Jwt jwt) {
        followerService.unfollowRequest(jwt.getSubject(), recipId);
        return ResponseEntity.ok().build();
    }
}
