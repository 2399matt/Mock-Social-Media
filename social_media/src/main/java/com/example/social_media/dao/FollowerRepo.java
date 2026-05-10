package com.example.social_media.dao;

import com.example.social_media.entity.Follower;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FollowerRepo extends JpaRepository<Follower, Long> {

    // Get Id's for all users that the current user follows.
    @Query("SELECT f.recipientId FROM Follower f WHERE f.senderId=:userId AND f.status='ACCEPTED'")
    List<String> findFollowingIds(@Param("userId") String userId);

    // Find id's for all users who have a pending follow request for our curr user.
    @Query("SELECT f.senderId FROM Follower f WHERE f.recipientId=:userId AND f.status='PENDING'")
    List<String> findPendingRequests(@Param("userId") String userId);

    // Get Id's for all users that follow the current user.
    @Query("SELECT f.senderId FROM Follower f WHERE f.recipientId=:userId AND f.status='ACCEPTED'")
    List<String> findFollowerIds(@Param("userId") String userId);

    @Query("SELECT f FROM Follower f WHERE f.senderId=:senderId AND f.recipientId=:recipientId")
    Optional<Follower> findFollowerForAction(@Param("senderId") String senderId, @Param("recipientId") String recipientId);

    // For checks on follower requests, could use an optional instead.
    boolean existsBySenderIdAndRecipientId(String senderId, String recipientId);
}
