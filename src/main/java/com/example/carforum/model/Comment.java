package com.example.carforum.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comments")
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Laravel: $fillable ['content','user_id','post_id']
    @Lob
    @Column(nullable = false)
    private String content;

    // belongsTo(User)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // belongsTo(Post)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private Post post;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Comment() {}

    // GETTERS & SETTERS

    public Long getId() {
        return id;
    }

    public void setId(Long id) { this.id = id; }

    public String getContent() {
        return content;
    }

    public void setContent(String content) { this.content = content; }

    public User getUser() {
        return user;
    }

    public void setUser(User user) { this.user = user; }

    public Post getPost() {
        return post;
    }

    public void setPost(Post post) { this.post = post; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
