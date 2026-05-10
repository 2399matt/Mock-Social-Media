package com.example.social_media.dao;

import com.example.social_media.dto.FollowerListItem;
import com.example.social_media.entity.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProfileRepo extends JpaRepository<Profile, String> {

    // Find profile by username of user.
    Optional<Profile> findByUsername(String username);

    // To list followers, we only need to fetch name / id, if user clicks, we can fetch full profile by id.
    @Query("SELECT NEW com.example.social_media.dto.FollowerListItem(p.userId, p.username, p.avatarUrl) FROM Profile p WHERE p.userId IN(:idList)")
    List<FollowerListItem> findFollowerListForUser(@Param("userId") String userId, List<String> idList);

    boolean existsByUserId(String userId);

    boolean existsByUsername(String username);
}
