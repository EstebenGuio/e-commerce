package com.blossom.interview.service;

import com.blossom.interview.model.user.Role;
import com.blossom.interview.model.user.User;
import com.blossom.interview.payload.LoginRequest;
import com.blossom.interview.payload.RegisterRequest;
import com.blossom.interview.payload.JwtResponse;
import com.blossom.interview.repository.UserRepository;
import com.blossom.interview.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;


    /**
     * Register user
     * 1. Check if username already taken
     * 2. Check if email already taken
     * 3. Register user
     * 4. Return response & generated token
     *
     * @param request
     * @return
     */
    public JwtResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(Role.CUSTOMER)
                .build();

        userRepository.save(user);

        String token = tokenProvider.generateToken(user.getUsername(), user.getRole().name());
        return new JwtResponse(token, "Bearer", user.getUsername(), user.getRole().name());
    }

    /**
     * Login
     * <p>
     * 1. Check tha authentication user
     * 2. Generates the token
     * 3. return response + token
     *
     * @param request
     * @return
     */
    public JwtResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = tokenProvider.generateToken(user.getUsername(), user.getRole().name());
        return new JwtResponse(token, "Bearer", user.getUsername(), user.getRole().name());
    }
}
