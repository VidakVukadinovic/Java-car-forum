package com.example.carforum.dto;

public class CarImageDto {

    private Long id;
    private String imageUrl;
    private boolean main;

    public CarImageDto() { }

    public CarImageDto(Long id, String imageUrl, boolean main) {
        this.id = id;
        this.imageUrl = imageUrl;
        this.main = main;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public boolean isMain() { return main; }
    public void setMain(boolean main) { this.main = main; }
}
