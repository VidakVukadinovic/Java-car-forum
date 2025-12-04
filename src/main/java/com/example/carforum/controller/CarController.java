package com.example.carforum.controller;

import com.example.carforum.dto.CarDto;
import com.example.carforum.dto.CreateCarRequest;
import com.example.carforum.service.CarService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
@CrossOrigin(origins = "http://localhost:3000") // adjust if needed
public class CarController {

    private final CarService carService;

    public CarController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping
    public List<CarDto> getAllCars() {
        return carService.getAllCars();
    }

    @GetMapping("/{id}")
    public CarDto getCarById(@PathVariable Long id) {
        return carService.getCarById(id);
    }

    @GetMapping("/user/{userId}")
    public List<CarDto> getCarsByUser(@PathVariable Long userId) {
        return carService.getCarsByUser(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CarDto createCar(@Valid @RequestBody CreateCarRequest request) {
        return carService.createCar(request);
    }

    @PutMapping("/{id}")
    public CarDto updateCar(@PathVariable Long id, @Valid @RequestBody CreateCarRequest request) {
        return carService.updateCar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCar(@PathVariable Long id, org.springframework.security.core.Authentication auth) {
        String username = auth != null ? auth.getName() : null;
        carService.deleteCar(id, username);
    }
}
