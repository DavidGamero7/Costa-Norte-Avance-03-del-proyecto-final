package com.ejemplo.app.controllers;

import com.ejemplo.app.dto.AuthResponseDTO;
import com.ejemplo.app.models.User;
import com.ejemplo.app.security.JwtUtils;
import com.ejemplo.app.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtUtils jwtUtils;

    @InjectMocks
    private UserController sut;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void whenCreateUser_shouldReturnCreatedStatusAndUser() {
        User newUser = new User(null, "Ramesh", "Fadatare", "ramesh@gmail.com", "password123", 32, Set.of("ROLE_USER"), new ArrayList<>());
        User savedUser = new User(1L, "Ramesh", "Fadatare", "ramesh@gmail.com", "$2a$10$encoded", 32, Set.of("ROLE_USER"), new ArrayList<>());

        when(userService.createUser(any(User.class))).thenReturn(savedUser);

        ResponseEntity<User> response = sut.createUser(newUser);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Ramesh", response.getBody().getFirstName());
    }

    @Test
    void whenGetAllUsers_shouldReturnListOfUsers() {
        List<User> list = new ArrayList<>();
        list.add(new User(1L, "Ramesh", "Fadatare", "ramesh@gmail.com", "pass", 32, Set.of("ROLE_ADMIN"), new ArrayList<>()));
        list.add(new User(2L, "Sebas", "Gonzales", "sebas@desweb.pe", "pwd", 24, Set.of("ROLE_USER"), new ArrayList<>()));

        when(userService.getAllUsers()).thenReturn(list);

        ResponseEntity<List<User>> response = sut.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void whenLogin_shouldReturnJwtToken() {
        when(jwtUtils.getJWTToken(eq("sebas"), any())).thenReturn("Bearer eyJhbGciOiJIUzUxMiJ9.fakeToken");

        ResponseEntity<AuthResponseDTO> response = sut.login("sebas", "pwd", null);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("sebas", response.getBody().getUser());
        assertEquals("Bearer eyJhbGciOiJIUzUxMiJ9.fakeToken", response.getBody().getToken());
    }
}