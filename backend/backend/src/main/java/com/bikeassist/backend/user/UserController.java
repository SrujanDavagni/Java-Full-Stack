package com.bikeassist.backend.user;

import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserRepository userRepository;
    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    @PostMapping("/register")
    public Map<String, Object> register(@RequestBody User user){
        if(user.getPhoneNumber() == null || user.getPhoneNumber().isEmpty() || user.getPassword() == null || user.getPassword().isEmpty()){
            throw new RuntimeException("Phone number and password is required");
        }
        if(userRepository.existsByPhoneNumber(user.getPhoneNumber())){
            throw new RuntimeException("User with this phone number already exists");
        }
        User savedUser = userRepository.save(user);
        return Map.of(
            "message", "User registered successfully",
            "userId", savedUser.getId(),
            "name", savedUser.getName(),
            "phoneNumber", savedUser.getPhoneNumber()
        );
    }
    
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody Map<String, String> body){
        String phoneNumber = body.get("phoneNumber");
        String password = body.get("password");
        User user = userRepository.findByPhoneNumber(phoneNumber)
                .filter(u -> u.getPassword().equals(password))
                .orElseThrow(() -> new UnauthorizedException("Invalid credentials"));

        return Map.of(
            "message", "Login successful",
            "userId", user.getId(),
            "name", user.getName(),
            "phoneNumber", user.getPhoneNumber()
        );
    }
}