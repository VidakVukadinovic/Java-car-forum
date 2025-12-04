package com.example.carforum.controller;

import com.example.carforum.service.PostLikeService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/likes")
public class PostLikeController {

    private final PostLikeService postLikeService;

    public PostLikeController(PostLikeService postLikeService) {
        this.postLikeService = postLikeService;
    }

    @GetMapping
    public Map<String, Object> status(@PathVariable Long postId, Authentication auth) {
        var status = postLikeService.getStatus(postId, auth.getName());
        return Map.of("count", status.count(), "likedByCurrentUser", status.likedByCurrentUser());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> like(@PathVariable Long postId, Authentication auth) {
        long count = postLikeService.like(postId, auth.getName());
        return Map.of("count", count, "likedByCurrentUser", true);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlike(@PathVariable Long postId, Authentication auth) {
        postLikeService.unlike(postId, auth.getName());
    }
}
