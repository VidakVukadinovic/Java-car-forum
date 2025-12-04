package com.example.carforum.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class CarDto {

    private Long id;
    private UserSummaryDto user;
    private String brand;
    private String model;
    private Integer year;
    private BigDecimal price;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<CarImageDto> images;

    public CarDto() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UserSummaryDto getUser() { return user; }
    public void setUser(UserSummaryDto user) { this.user = user; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<CarImageDto> getImages() { return images; }
    public void setImages(List<CarImageDto> images) { this.images = images; }
}
