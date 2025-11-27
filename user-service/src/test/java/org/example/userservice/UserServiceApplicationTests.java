package org.example.userservice;

import org.example.userservice.controller.AuthController;
import org.example.userservice.controller.UserController;
import org.example.userservice.entity.Role;
import org.example.userservice.entity.User;
import org.example.userservice.repository.RoleRepository;
import org.example.userservice.repository.UserRepository;
import org.example.userservice.service.AuthService;
import org.example.userservice.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.ResponseEntity;

import javax.crypto.SecretKey;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class UserServiceApplicationTests {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private SecretKey secretKey;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthService authService;

    private AuthController authController;
    private UserController userController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        authService = new AuthService(secretKey);
        authService.userRepository = userRepository;
        authService.roleRepository = roleRepository;
        authController = new AuthController();
        authController.authService = authService;

        userController = new UserController();
        userController.userRepository = userRepository;
        userController.jwtUtil = jwtUtil;
    }

    @Test
    void testRegisterUser() {
        Role role = new Role(1L, "USER");
        when(roleRepository.findById(1L)).thenReturn(Optional.of(role));

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername("testuser");
        savedUser.setEmail("test@example.com");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        User registered = authService.register("testuser", "test@example.com", "password123");

        assertNotNull(registered);
        assertEquals("testuser", registered.getUsername());
        assertEquals("test@example.com", registered.getEmail());
    }

//    @Test
//    void testLoginSuccess() throws Exception {
//        User user = new User();
//        user.setId(1L);
//        user.setEmail("test@example.com");
//        user.setPassword(new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("password123"));
//        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
//        when(secretKey.getEncoded()).thenReturn("secretsecretsecretsecretsecretsecret".getBytes());
//
//        String token = authService.login("test@example.com", "password123");
//        assertNotNull(token);
//    }

    @Test
    void testGetEmailById() {
        User user = new User();
        user.setEmail("user@demo.com");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        String email = userController.getEmailById(1L);
        assertEquals("user@demo.com", email);
    }

    @Test
    void testGetUsernameById() {
        User user = new User();
        user.setUsername("username");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        String username = userController.getUsernameById(1L);
        assertEquals("username", username);
    }

    @Test
    void testGetIdFromToken() {
        when(jwtUtil.extractUserId("valid.token.value")).thenReturn(42L);

        Long id = userController.getIdFromToken("Bearer valid.token.value");
        assertEquals(42L, id);
    }
}
