package com.example.social_media.service;

import com.example.social_media.dao.ProfileRepo;
import com.example.social_media.dto.FollowerListItem;
import com.example.social_media.dto.ProfileUpdateDTO;
import com.example.social_media.entity.Profile;
import com.example.social_media.exception.ProfileNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ProfileService {

    private final ProfileRepo profileRepo;

    public ProfileService(ProfileRepo profileRepo) {
        this.profileRepo = profileRepo;
    }

    @Transactional
    public Profile findById(String id) {
        return profileRepo.findById(id).orElseGet(() -> {
            Profile profile = new Profile();
            profile.setUserId(id);
            profile.setUsername("user_" + UUID.randomUUID().toString().substring(0, 6));
            profile.setDescription("No description.");
            profile.setAvatarUrl("/avatars/default.png");
            return profileRepo.save(profile);
        });
    }

    public Profile findByUsername(String username) {
        return profileRepo.findByUsername(username)
                .orElseThrow(() -> new ProfileNotFoundException("Profile with username: " + username + " not found!"));
    }

    public List<FollowerListItem> findFollowerListForUser(String id, List<String> followerIds) {
        return profileRepo.findFollowerListForUser(id, followerIds);
    }

    public boolean existsByUserId(String userId) {
        return profileRepo.existsByUserId(userId);
    }

    public boolean existsByUsername(String username) {
        return profileRepo.existsByUsername(username);
    }

    // Will work with the ProfileUpdateDTO, avatar will be updated separately.
    @Transactional
    public Profile updateProfile(String userId, ProfileUpdateDTO updateRequest) {
        Profile profile = findById(userId);
        if (!profileRepo.existsByUsername(updateRequest.username())) {
            profile.setUsername(updateRequest.username());
        }
        profile.setDescription(updateRequest.description());
        return profileRepo.save(profile);
    }

    // Will simply update the path, file I/O will be handled elsewhere.
    @Transactional
    public void updateProfileAvatar(String userId, String avatarUrl) {
        Profile profile = findById(userId);
        profile.setAvatarUrl(avatarUrl);
        profileRepo.save(profile);
    }

    @Transactional
    public Profile save(Profile profile) {
        return profileRepo.save(profile);
    }

    @Transactional
    public void delete(Profile profile) {
        profileRepo.delete(profile);
    }

    @Transactional
    public void deleteById(String id) {
        profileRepo.deleteById(id);
    }
}
