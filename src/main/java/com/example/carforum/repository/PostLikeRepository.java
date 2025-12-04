package com.example.carforum.repository;

import com.example.carforum.model.PostLike;
import com.example.carforum.model.User;
import com.example.carforum.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

    Optional<PostLike> findByUserAndPost(User user, Post post);

    long countByPost(Post post);

    List<PostLike> findByPost(Post post);

    boolean existsByUserAndPost(User user, Post post);
}

