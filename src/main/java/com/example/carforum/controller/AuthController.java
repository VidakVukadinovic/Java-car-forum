package com.example.carforum.controller;

import com.example.carforum.dto.CreateUserRequest;
import com.example.carforum.model.Role;
import com.example.carforum.model.User;
import com.example.carforum.security.JwtUtil;
import com.example.carforum.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import com.example.carforum.repository.UserRepository;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserService userService;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authenticationManager,
                          UserService userService,
                          UserRepository userRepository,
                          JwtUtil jwtUtil,
                          PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@RequestBody CreateUserRequest request) {
        var userDto = userService.create(request, Role.USER);
        String token = jwtUtil.generateToken(userDto.getName(), Role.USER);
        return Map.of(
                "token", token,
                "user", Map.of("id", userDto.getId(), "username", userDto.getName(), "role", Role.USER.name())
        );
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );
        SecurityContextHolder.getContext().setAuthentication(authentication);
        User principal = (User) authentication.getPrincipal();
        System.out.println("DEBUG: User " + principal.getUsername() + " has role: " + principal.getRole());
        String token = jwtUtil.generateToken(principal.getUsername(), principal.getRole());
        return ResponseEntity.ok(Map.of(
                "token", token,
                "user", Map.of("id", principal.getId(), "username", principal.getUsername(), "role", principal.getRole().name())
        ));
    }

    @PostMapping("/setup/make-admin")
    public ResponseEntity<?> makeAdmin(@RequestBody Map<String, String> payload) {
        String username = payload.get("username");
        var user = userRepository.findByUsername(username)
                .orElse(null);
        if (user == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "User not found"));
        }
        user.setRole(Role.ADMIN);
        userRepository.save(user);
        return ResponseEntity.ok(Map.of("message", "User " + username + " is now ADMIN"));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        }
        Object principal = auth.getPrincipal();
        if (principal instanceof User) {
            User user = (User) principal;
            return ResponseEntity.ok(Map.of("id", user.getId(), "username", user.getUsername(), "role", user.getRole().name()));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid principal"));
    }
}
