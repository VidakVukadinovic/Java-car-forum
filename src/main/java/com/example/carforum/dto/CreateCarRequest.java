package com.example.carforum.dto;

import java.math.BigDecimal;
import java.util.List;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.DecimalMin;

public class CreateCarRequest {

    private Long userId;
    private String brand;
    private String model;

    @Min(value = 1886, message = "year must be a valid car production year")
    private Integer year;

    @DecimalMin(value = "0.0", inclusive = true, message = "price must be positive")
    private BigDecimal price;
    private List<String> imageUrls;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Integer getYear() { return year; }
    public void setYear(Integer year) { this.year = year; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public List<String> getImageUrls() { return imageUrls; }
    public void setImageUrls(List<String> imageUrls) { this.imageUrls = imageUrls; }
}
