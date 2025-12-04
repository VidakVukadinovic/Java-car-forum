package com.example.carforum.repository;

import com.example.carforum.model.Car;
import com.example.carforum.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {

    List<Car> findByUser(User user);

    List<Car> findByUserId(Long userId);
}
