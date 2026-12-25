package com.example.goodreads.controller;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.goodreads.entity.AppUser;
import com.example.goodreads.repository.UserRepository;
import com.example.goodreads.security.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/register")
    public String register(@RequestBody AppUser user) {
        // Replace the typed password with its BCrypt hash, then save
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "User registered successfully";
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody AppUser loginRequest) {
        // 1. Check the username and password (wrong password → exception → no token)
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginRequest.getUsername(), loginRequest.getPassword()));

        // 2. Load the user again to get the role for the token
        AppUser user = userRepository.findByUsername(loginRequest.getUsername()).orElseThrow();

        // 3. Build the token with the username and role
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());

        // 4. Send it back as JSON: { "token": "..." }
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return response;
    }
}
