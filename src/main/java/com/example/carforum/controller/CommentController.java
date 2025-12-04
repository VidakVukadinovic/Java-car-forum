package com.example.carforum.controller;

import com.example.carforum.dto.CommentDto;
import com.example.carforum.dto.CreateCommentRequest;
import com.example.carforum.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments")
@CrossOrigin(origins = "http://localhost:3000")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<CommentDto> getAll() {
        return commentService.getAll();
    }

    @GetMapping("/{id}")
    public CommentDto getById(@PathVariable Long id) {
        return commentService.getById(id);
    }

    @GetMapping("/post/{postId}")
    public List<CommentDto> getByPost(@PathVariable Long postId) {
        return commentService.getByPost(postId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto create(@Valid @RequestBody CreateCommentRequest request) {
        return commentService.create(request);
    }

    @PutMapping("/{id}")
    public CommentDto update(@PathVariable Long id, @Valid @RequestBody CreateCommentRequest request) {
        return commentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        commentService.delete(id);
    }
}
