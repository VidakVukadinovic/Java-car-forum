package com.example.carforum.service;

import com.example.carforum.dto.*;
import com.example.carforum.exception.ResourceNotFoundException;
import com.example.carforum.model.Car;
import com.example.carforum.model.CarImage;
import com.example.carforum.model.User;
import com.example.carforum.repository.CarRepository;
import com.example.carforum.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CarService {

    private final CarRepository carRepository;
    private final UserRepository userRepository;

    public CarService(CarRepository carRepository,
                      UserRepository userRepository) {
        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    public List<CarDto> getAllCars() {
        return carRepository.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CarDto getCarById(Long id) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car", id));
        return toDto(car);
    }

    public List<CarDto> getCarsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        return carRepository.findByUser(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public CarDto createCar(CreateCarRequest request) {
        requireNotBlank(request.getBrand(), "brand");
        requireNotBlank(request.getModel(), "model");
        requireNotNull(request.getUserId(), "userId");

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));

        Car car = new Car();
        car.setUser(user);
        car.setBrand(request.getBrand());
        car.setModel(request.getModel());
        car.setYear(request.getYear());
        car.setPrice(request.getPrice());
        addImages(car, request.getImageUrls());

        Car saved = carRepository.save(car);
        return toDto(saved);
    }

    public CarDto updateCar(Long id, CreateCarRequest request) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car", id));

        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User", request.getUserId()));
            car.setUser(user);
        }
        if (request.getBrand() != null) {
            requireNotBlank(request.getBrand(), "brand");
            car.setBrand(request.getBrand());
        }
        if (request.getModel() != null) {
            requireNotBlank(request.getModel(), "model");
            car.setModel(request.getModel());
        }
        if (request.getYear() != null) car.setYear(request.getYear());
        if (request.getPrice() != null) car.setPrice(request.getPrice());
        if (request.getImageUrls() != null) {
            car.getImages().clear();
            addImages(car, request.getImageUrls());
        }

        Car saved = carRepository.save(car);
        return toDto(saved);
    }

    public void deleteCar(Long id, String username) {
        Car car = carRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Car", id));

        if (username == null) {
            throw new org.springframework.security.access.AccessDeniedException("Not authenticated");
        }

        var user = userRepository.findByUsername(username).orElseThrow(() -> new ResourceNotFoundException("User", username));

        boolean isOwner = car.getUser() != null && car.getUser().getId().equals(user.getId());
        boolean isAdmin = user.getRole() != null && user.getRole().name().equals("ADMIN");

        if (!isOwner && !isAdmin) {
            throw new org.springframework.security.access.AccessDeniedException("Not allowed to delete this car");
        }

        carRepository.deleteById(id);
    }

    // ===== Mapping entity -> DTO =====

    private CarDto toDto(Car car) {
        CarDto dto = new CarDto();
        dto.setId(car.getId());

        User user = car.getUser();
        dto.setUser(new UserSummaryDto(
                user.getId(),
                user.getName(),
                user.getEmail()
        ));

        dto.setBrand(car.getBrand());
        dto.setModel(car.getModel());
        dto.setYear(car.getYear());
        dto.setPrice(car.getPrice());
        dto.setCreatedAt(car.getCreatedAt());
        dto.setUpdatedAt(car.getUpdatedAt());

        List<CarImageDto> imageDtos = car.getImages()
                .stream()
                .map(this::toImageDto)
                .collect(Collectors.toList());
        dto.setImages(imageDtos);

        return dto;
    }

    private CarImageDto toImageDto(CarImage image) {
        return new CarImageDto(
                image.getId(),
                image.getImageUrl(),
                image.isMain()
        );
    }

    private void requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }

    private void requireNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
    }

    private void addImages(Car car, java.util.List<String> urls) {
        if (urls == null) return;
        urls.stream()
                .filter(u -> u != null && !u.isBlank())
                .forEach(url -> {
                    CarImage img = new CarImage();
                    img.setCar(car);
                    img.setImageUrl(url.trim());
                    img.setMain(false);
                    car.getImages().add(img);
                });
    }
}
