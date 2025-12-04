package com.example.carforum.service;

import com.example.carforum.dto.CommentDto;
import com.example.carforum.dto.CreateCommentRequest;
import com.example.carforum.dto.UserSummaryDto;
import com.example.carforum.exception.ResourceNotFoundException;
import com.example.carforum.model.Comment;
import com.example.carforum.model.Post;
import com.example.carforum.model.User;
import com.example.carforum.repository.CommentRepository;
import com.example.carforum.repository.PostRepository;
import com.example.carforum.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;
    private final PostRepository postRepository;

    public CommentService(CommentRepository commentRepository,
                          UserRepository userRepository,
                          PostRepository postRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
        this.postRepository = postRepository;
    }

    public List<CommentDto> getAll() {
        return commentRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CommentDto getById(Long id) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));
        return toDto(comment);
    }

    public List<CommentDto> getByPost(Long postId) {
        postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post", postId));
        return commentRepository.findByPostId(postId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CommentDto create(CreateCommentRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));
        Post post = postRepository.findById(request.getPostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post", request.getPostId()));

        Comment comment = new Comment();
        comment.setUser(user);
        comment.setPost(post);
        comment.setContent(request.getContent());

        Comment saved = commentRepository.save(comment);
        return toDto(saved);
    }

    public CommentDto update(Long id, CreateCommentRequest request) {
        Comment comment = commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));

        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));
            comment.setUser(user);
        }
        if (request.getPostId() != null) {
            Post post = postRepository.findById(request.getPostId())
                    .orElseThrow(() -> new ResourceNotFoundException("Post", request.getPostId()));
            comment.setPost(post);
        }
        if (request.getContent() != null) {
            comment.setContent(request.getContent());
        }

        Comment saved = commentRepository.save(comment);
        return toDto(saved);
    }

    public void delete(Long id) {
        if (!commentRepository.existsById(id)) {
            throw new ResourceNotFoundException("Comment", id);
        }
        commentRepository.deleteById(id);
    }

    private CommentDto toDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        User user = comment.getUser();
        dto.setUser(new UserSummaryDto(user.getId(), user.getName(), user.getEmail()));
        dto.setPostId(comment.getPost().getId());
        dto.setContent(comment.getContent());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        return dto;
    }
}
