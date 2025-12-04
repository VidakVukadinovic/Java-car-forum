package com.example.carforum.dto;

import com.example.carforum.model.PostCategory;
import java.util.Set;
import java.util.List;

/**
 * Patch-style DTO for updating posts; all fields optional.
 */
public class UpdatePostRequest {
    private Long userId;
    private Long carId;
    private String title;
    private String content;
    private String other;
    private Set<PostCategory> categories;
    private List<String> imageUrls;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getCarId() {
        return carId;
    }

    public void setCarId(Long carId) {
        this.carId = carId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getOther() {
        return other;
    }

    public void setOther(String other) {
        this.other = other;
    }

    public Set<PostCategory> getCategories() {
        return categories;
    }

    public void setCategories(Set<PostCategory> categories) {
        this.categories = categories;
    }

    public List<String> getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(List<String> imageUrls) {
        this.imageUrls = imageUrls;
    }
}
