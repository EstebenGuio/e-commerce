package com.blossom.interview.service;

import com.blossom.interview.model.user.Role;
import com.blossom.interview.model.user.User;
import com.blossom.interview.payload.JwtResponse;
import com.blossom.interview.payload.LoginRequest;
import com.blossom.interview.payload.RegisterRequest;
import com.blossom.interview.repository.UserRepository;
import com.blossom.interview.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.Authentication;


import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User user;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        jwtTokenProvider = new JwtTokenProvider() {
            {
                this.secretKey = "mysupersecretkeymysupersecretkey123456"; // >= 32 chars
                this.validityInMilliseconds = 3600000; // 1 hora
            }
        };

        authService = new AuthService(userRepository, passwordEncoder, authenticationManager, jwtTokenProvider);

        user = User.builder()
                .id(1L)
                .username("testuser")
                .email("test@example.com")
                .password("encodedPassword")
                .role(Role.CUSTOMER)
                .build();
    }

    @Test
    void login_shouldReturnValidJwtResponse() {
        LoginRequest request = new LoginRequest("testuser", "password");

        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mock(Authentication.class));


        JwtResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotEmpty();
        assertThat(jwtTokenProvider.validateToken(response.getToken())).isTrue();
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getRole()).isEqualTo("CUSTOMER");
    }

    @Test
    void login_shouldThrowIfUserNotFound() {
        LoginRequest request = new LoginRequest("nouser", "password");
        when(userRepository.findByUsername("nouser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("User not found");
    }

    @Test
    void register_shouldSaveUserAndReturnJwtResponse() {
        RegisterRequest request = new RegisterRequest("newuser", "new@example.com", "password");

        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User saved = invocation.getArgument(0);
            saved.setId(100L);
            return saved;
        });

        JwtResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getToken()).isNotEmpty();
        assertThat(jwtTokenProvider.validateToken(response.getToken())).isTrue();
        assertThat(response.getUsername()).isEqualTo("newuser");
        assertThat(response.getRole()).isEqualTo("CUSTOMER");
    }

    @Test
    void register_shouldThrowIfUsernameExists() {
        RegisterRequest request = new RegisterRequest("testuser", "new@example.com", "password");
        when(userRepository.existsByUsername("testuser")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Username already taken");
    }

    @Test
    void register_shouldThrowIfEmailExists() {
        RegisterRequest request = new RegisterRequest("newuser", "test@example.com", "password");
        when(userRepository.existsByUsername("newuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("Email already in use");
    }
}
