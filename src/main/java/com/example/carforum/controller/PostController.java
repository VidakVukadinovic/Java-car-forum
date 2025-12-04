package com.example.carforum.controller;

import com.example.carforum.dto.CreatePostRequest;
import com.example.carforum.dto.PostDto;
import com.example.carforum.dto.UpdatePostRequest;
import com.example.carforum.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
@CrossOrigin(origins = "http://localhost:3000")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public List<PostDto> getAll(Authentication auth) {
        String user = auth != null ? auth.getName() : null;
        return postService.getAll(user);
    }

    @GetMapping("/public")
    public List<PostDto> getPublic() {
        return postService.getAll(null);
    }

    @GetMapping("/{id}")
    public PostDto getById(@PathVariable Long id, Authentication auth) {
        String user = auth != null ? auth.getName() : null;
        return postService.getById(id, user);
    }

    @GetMapping("/user/{userId}")
    public List<PostDto> getByUser(@PathVariable Long userId) {
        return postService.getByUser(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostDto create(@Valid @RequestBody CreatePostRequest request) {
        return postService.create(request);
    }

    @PutMapping("/{id}")
    public PostDto update(@PathVariable Long id, @RequestBody UpdatePostRequest request) {
        return postService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication auth) {
        String user = auth != null ? auth.getName() : null;
        postService.delete(id, user);
    }
}
