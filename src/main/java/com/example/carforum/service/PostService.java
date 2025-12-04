package com.example.carforum.service;

import com.example.carforum.dto.CreatePostRequest;
import com.example.carforum.dto.PostDto;
import com.example.carforum.dto.UpdatePostRequest;
import com.example.carforum.dto.UserSummaryDto;
import com.example.carforum.exception.ResourceNotFoundException;
import com.example.carforum.model.Car;
import com.example.carforum.model.Post;
import com.example.carforum.model.PostImage;
import com.example.carforum.model.PostLike;
import com.example.carforum.model.Role;
import com.example.carforum.model.User;
import com.example.carforum.repository.PostLikeRepository;
import com.example.carforum.repository.CarRepository;
import com.example.carforum.repository.PostRepository;
import com.example.carforum.repository.UserRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final PostLikeRepository postLikeRepository;

    public PostService(PostRepository postRepository,
                       UserRepository userRepository,
                       CarRepository carRepository,
                       PostLikeRepository postLikeRepository) {
        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.postLikeRepository = postLikeRepository;
    }

    public List<PostDto> getAll(String usernameOrEmail) {
        User current = resolveUserSafe(usernameOrEmail);
        return postRepository.findAll()
                .stream()
                .map(p -> toDto(p, current))
                .collect(Collectors.toList());
    }

    public PostDto getById(Long id, String usernameOrEmail) {
        User current = resolveUserSafe(usernameOrEmail);
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id));
        return toDto(post, current);
    }

    public List<PostDto> getByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return postRepository.findByUser(user)
                .stream()
                .map(p -> toDto(p, null))
                .collect(Collectors.toList());
    }

    public PostDto create(CreatePostRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        Post post = new Post();
        post.setUser(user);
        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setOther(request.getOther());
        if (request.getCategories() != null) {
            post.setCategories(request.getCategories());
        }
        if (request.getImageUrls() != null) {
            addImages(post, request.getImageUrls());
        }
        if (request.getCarId() != null) {
            Car car = carRepository.findById(request.getCarId())
                    .orElseThrow(() -> new ResourceNotFoundException("Car", request.getCarId()));
            post.setCar(car);
        }

        Post saved = postRepository.save(post);
        return toDto(saved, null);
    }

    public PostDto update(Long id, UpdatePostRequest request) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id));

        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));
            post.setUser(user);
        }
        if (request.getCarId() != null) {
            Car car = carRepository.findById(request.getCarId())
                    .orElseThrow(() -> new ResourceNotFoundException("Car", request.getCarId()));
            post.setCar(car);
        }
        if (request.getContent() != null) {
            post.setContent(request.getContent());
        }
        if (request.getTitle() != null) {
            post.setTitle(request.getTitle());
        }
        if (request.getOther() != null) {
            post.setOther(request.getOther());
        }
        if (request.getCategories() != null) {
            post.setCategories(request.getCategories());
        }
        if (request.getImageUrls() != null) {
            post.getImages().clear();
            addImages(post, request.getImageUrls());
        }

        Post saved = postRepository.save(post);
        return toDto(saved, null);
    }

    public void delete(Long id, String usernameOrEmail) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post", id));
        User current = resolveUserRequired(usernameOrEmail);
        boolean isOwner = post.getUser() != null && post.getUser().getId().equals(current.getId());
        boolean isAdmin = current.getRole() == Role.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new AccessDeniedException("You cannot delete this post");
        }
        postRepository.delete(post);
    }

    private PostDto toDto(Post post, User currentUser) {
        PostDto dto = new PostDto();
        dto.setId(post.getId());
        User user = post.getUser();
        dto.setUser(new UserSummaryDto(user.getId(), user.getName(), user.getEmail()));
        dto.setCarId(post.getCar() != null ? post.getCar().getId() : null);
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());
        dto.setOther(post.getOther());
        dto.setCategories(post.getCategories());
        dto.setImageUrls(
                post.getImages()
                        .stream()
                        .map(PostImage::getImageUrl)
                        .collect(Collectors.toList())
        );
        dto.setLikeCount(postLikeRepository.countByPost(post));
        dto.setLikedByCurrentUser(
                currentUser != null && postLikeRepository.existsByUserAndPost(currentUser, post)
        );
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());
        return dto;
    }

    private void addImages(Post post, java.util.List<String> urls) {
        urls.stream()
                .filter(u -> u != null && !u.isBlank())
                .forEach(url -> {
                    PostImage img = new PostImage();
                    img.setPost(post);
                    img.setImageUrl(url.trim());
                    post.getImages().add(img);
                });
    }

    private User resolveUserSafe(String usernameOrEmail) {
        if (usernameOrEmail == null) return null;
        return userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .orElse(null);
    }

    private User resolveUserRequired(String usernameOrEmail) {
        return userRepository.findByUsername(usernameOrEmail)
                .or(() -> userRepository.findByEmail(usernameOrEmail))
                .orElseThrow(() -> new ResourceNotFoundException("User", usernameOrEmail));
    }
}
