package com.example.carforum.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "posts")
public class Post {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Laravel: user() belongsTo(User::class)
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    // Laravel: car() belongsTo(Car::class) - optional
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id")
    private Car car;

    @Column(nullable = false, length = 255)
    private String title;

    // Laravel $fillable: 'content'
    @Lob
    @Column(nullable = false)
    private String content;

    // Laravel: 'other' in $fillable (optional extra text)
    @Lob
    @Column(name = "other")
    private String other;

    // Laravel: 'categories' => 'array'
    // Here as ElementCollection of enum -> separate table post_categories
    @ElementCollection(targetClass = PostCategory.class, fetch = FetchType.EAGER)
    @CollectionTable(
            name = "post_categories",
            joinColumns = @JoinColumn(name = "post_id"),
            foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT) // avoid FK creation issues on some MySQL setups
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "category")
    private Set<PostCategory> categories = new HashSet<>();

    // Laravel: comments() hasMany(Comment::class)
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();

    // Laravel: likes() hasMany(PostLike::class)
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostLike> likes = new ArrayList<>();

    // Laravel: images (cast to array)
    // In our design this is a separate table post_images
    @OneToMany(mappedBy = "post", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PostImage> images = new ArrayList<>();

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public Post() {
    }

    // GETTERS & SETTERS

    public Long getId() {
        return id;
    }

    public void setId(Long id) { this.id = id; }

    public User getUser() {
        return user;
    }

    public void setUser(User user) { this.user = user; }

    public Car getCar() {
        return car;
    }

    public void setCar(Car car) { this.car = car; }

    public String getContent() {
        return content;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) { this.content = content; }

    public String getOther() {
        return other;
    }

    public void setOther(String other) { this.other = other; }

    public Set<PostCategory> getCategories() {
        return categories;
    }

    public void setCategories(Set<PostCategory> categories) { this.categories = categories; }

    public List<Comment> getComments() {
        return comments;
    }

    public void setComments(List<Comment> comments) { this.comments = comments; }

    public List<PostLike> getLikes() {
        return likes;
    }

    public void setLikes(List<PostLike> likes) { this.likes = likes; }

    public List<PostImage> getImages() {
        return images;
    }

    public void setImages(List<PostImage> images) { this.images = images; }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
