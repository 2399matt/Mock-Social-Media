package com.example.social_media.service;

import com.example.social_media.dao.FollowerRepo;
import com.example.social_media.dto.FollowStatus;
import com.example.social_media.entity.Follower;
import com.example.social_media.exception.FollowerNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FollowerService {

    private final FollowerRepo followerRepo;

    public FollowerService(FollowerRepo followerRepo) {
        this.followerRepo = followerRepo;
    }

    public List<String> findFollowingIds(String userId) {
        return followerRepo.findFollowingIds(userId);
    }

    public List<String> findFollowerIds(String userId) {
        return followerRepo.findFollowerIds(userId);
    }

    public List<String> findPendingRequests(String userId) {
        return followerRepo.findPendingRequests(userId);
    }

    public Follower findFollowerForAction(String senderId, String recipientId) {
        return followerRepo.findFollowerForAction(senderId, recipientId)
                .orElseThrow(() -> new FollowerNotFoundException("Follower not found for senderId: " + senderId + " and recipientId: " + recipientId));
    }

    public boolean existsBySenderIdAndRecipientId(String senderId, String recipientId) {
        return followerRepo.existsBySenderIdAndRecipientId(senderId, recipientId);
    }

    @Transactional
    public void acceptRequest(String senderId, String recipientId) {
        Follower follower = findFollowerForAction(senderId, recipientId);
        if (follower.getStatus() != FollowStatus.PENDING) {
            throw new IllegalStateException("Can only accept requests for pending requests");
        }
        follower.setStatus(FollowStatus.ACCEPTED);
        followerRepo.save(follower);
    }

    @Transactional
    public void rejectRequest(String senderId, String recipientId) {
        Follower follower = findFollowerForAction(senderId, recipientId);
        if (follower.getStatus() != FollowStatus.PENDING) {
            throw new IllegalStateException("Can only reject requests for pending requests");
        }
        follower.setStatus(FollowStatus.DECLINED);
        followerRepo.save(follower);
    }

    @Transactional
    public boolean createRequest(String senderId, String recipientId) {
        if (existsBySenderIdAndRecipientId(senderId, recipientId)) {
            return false;
        }
        Follower follower = new Follower();
        follower.setSenderId(senderId);
        follower.setRecipientId(recipientId);
        follower.setStatus(FollowStatus.PENDING);
        followerRepo.save(follower);
        return true;
    }

    @Transactional
    public void unfollowRequest(String senderId, String recipientId) {
        Follower follower = findFollowerForAction(senderId, recipientId);
        if (follower.getStatus() == FollowStatus.DECLINED) {
            throw new IllegalStateException("Cannot unfollow a declined request.");
        } else {
            followerRepo.delete(follower);
        }
    }
}
