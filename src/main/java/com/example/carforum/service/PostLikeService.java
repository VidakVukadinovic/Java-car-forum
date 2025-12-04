package com.example.carforum.service;

import com.example.carforum.exception.ResourceNotFoundException;
import com.example.carforum.model.Post;
import com.example.carforum.model.PostLike;
import com.example.carforum.model.User;
import com.example.carforum.repository.PostLikeRepository;
import com.example.carforum.repository.PostRepository;
import com.example.carforum.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PostLikeService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public PostLikeService(PostLikeRepository postLikeRepository,
                           PostRepository postRepository,
                           UserRepository userRepository) {
        this.postLikeRepository = postLikeRepository;
        this.postRepository = postRepository;
        this.userRepository = userRepository;
    }

    public long like(Long postId, String usernameOrEmail) {
        User user = resolveUser(usernameOrEmail);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", postId));

        postLikeRepository.findByUserAndPost(user, post)
                .orElseGet(() -> postLikeRepository.save(newLike(user, post)));

        return postLikeRepository.countByPost(post);
    }

    public long unlike(Long postId, String usernameOrEmail) {
        User user = resolveUser(usernameOrEmail);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", postId));

        postLikeRepository.findByUserAndPost(user, post)
                .ifPresent(postLikeRepository::delete);

        return postLikeRepository.countByPost(post);
    }

    public LikeStatus getStatus(Long postId, String usernameOrEmail) {
        User user = resolveUser(usernameOrEmail);
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", postId));
        boolean liked = postLikeRepository.findByUserAndPost(user, post).isPresent();
        long count = postLikeRepository.countByPost(post);
        return new LikeStatus(count, liked);
    }

    private User resolveUser(String usernameOrEmail) {
        return userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .orElseThrow(() -> new ResourceNotFoundException("User", usernameOrEmail));
    }

    private PostLike newLike(User user, Post post) {
        PostLike like = new PostLike();
        like.setUser(user);
        like.setPost(post);
        return like;
    }

    public record LikeStatus(long count, boolean likedByCurrentUser) {}
}
