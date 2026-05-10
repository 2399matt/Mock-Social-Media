package com.example.social_media;

import com.example.social_media.dao.CommentRepo;
import com.example.social_media.dao.FollowerRepo;
import com.example.social_media.dao.PostRepo;
import com.example.social_media.dao.ProfileRepo;
import com.example.social_media.dto.FollowStatus;
import com.example.social_media.entity.Comment;
import com.example.social_media.entity.Follower;
import com.example.social_media.entity.Post;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@SpringBootApplication
public class SocialMediaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SocialMediaApplication.class, args);
    }

    @Bean
    @Profile("loadtest")
    public CommandLineRunner clr(ProfileRepo profileRepo, PostRepo postRepo, FollowerRepo followerRepo, CommentRepo commentRepo) {
        Random random = new Random();
        var profiles = new ArrayList<com.example.social_media.entity.Profile>();
        var posts = new ArrayList<Post>();
        var followers = new ArrayList<Follower>();
        var comments = new ArrayList<Comment>();
        return args -> {
            for (int i = 1; i < 2000; i++) {
                var profile = new com.example.social_media.entity.Profile();
                profile.setUserId("user-" + i);
                profile.setDescription("Test Profile");
                profile.setAvatarUrl("/avatar/default.png");
                profile.setUsername("Dummy-" + i);
                profiles.add(profile);
            }
            profileRepo.saveAll(profiles);

            for(int i = 1; i < 2000; i++) {
                int postCount = random.nextInt(20);
                for(int j = 0; j < postCount; j++) {
                    var post = new Post();
                    post.setContent("user-" + i + "- post: " + j);
                    post.setUserId("user-" + i);
                    posts.add(post);
                }
            }
            postRepo.saveAll(posts);
            for (int i = 1; i < 2000; i++) {
                String followerId = "user-" + i;
                int followsCount = (int) (Math.pow(random.nextDouble(), 2) * 200);
                Set<String> followedSet = new HashSet<>();
                while (followedSet.size() < followsCount) {
                    int followedIndex = random.nextInt(1999) + 1;
                    String followedId = "user-" + followedIndex;
                    if (!followedId.equals(followerId)) followedSet.add(followedId);
                }
                for (String followedId : followedSet) {
                    Follower f = new Follower();
                    f.setSenderId(followerId);
                    f.setRecipientId(followedId);
                    f.setStatus(FollowStatus.ACCEPTED);
                    followers.add(f);
                }
                followerRepo.saveAll(followers);
            }

            for (Post post : posts) {
                // skewed distribution: most posts have few comments
                int commentCount = (int) (Math.pow(random.nextDouble(), 2) * 20); // 0–20 comments, skewed
                Set<String> usedUserIds = new HashSet<>();

                for (int j = 0; j < commentCount; j++) {
                    String userId;
                    do {
                        userId = "user-" + (random.nextInt(1999) + 1); // pick random user
                    } while (userId.equals(post.getUserId()) || usedUserIds.contains(userId));

                    usedUserIds.add(userId);

                    Comment c = new Comment();
                    c.setPostId(post.getId());
                    c.setUserId(userId);
                    c.setBody("Comment " + j + " on post " + post.getId() + " by " + userId);
                    comments.add(c);
                }
                commentRepo.saveAll(comments);
            }
        };
    }
}
