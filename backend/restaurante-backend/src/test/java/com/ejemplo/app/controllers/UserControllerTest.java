package com.ejemplo.app.controllers;

import com.ejemplo.app.dto.AuthResponseDTO;
import com.ejemplo.app.dto.LoginRequestDTO;
import com.ejemplo.app.dto.UserCreateRequestDTO;
import com.ejemplo.app.dto.UserDTO;
import com.ejemplo.app.models.User;
import com.ejemplo.app.security.SesionTurno;
import org.springframework.mock.web.MockHttpServletRequest;
import com.ejemplo.app.services.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

class UserControllerTest {

    @Mock private UserService userService;
    @Mock private SesionTurno sesiones;
    @Mock private PasswordEncoder passwordEncoder;
    @InjectMocks private UserController sut;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void whenCreateUser_shouldReturnPublicUserWithoutPassword() {
        User savedUser = user(1L, "Ramesh", "ramesh@gmail.com", "$2a$10$encoded");
        when(userService.createUser(any(User.class))).thenReturn(savedUser);

        ResponseEntity<UserDTO> response = sut.createUser(
                new UserCreateRequestDTO("Ramesh", "Fadatare", "ramesh@gmail.com", "password123", 32));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Ramesh", response.getBody().getFirstName());
    }

    @Test
    void whenGetAllUsers_shouldReturnPublicUsers() {
        when(userService.getAllUsers()).thenReturn(List.of(
                user(1L, "Ramesh", "ramesh@gmail.com", "$2a$10$encoded"),
                user(2L, "Sebas", "sebas@desweb.pe", "$2a$10$encoded")
        ));

        ResponseEntity<List<UserDTO>> response = sut.getAllUsers();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, response.getBody().size());
    }

    @Test
    void whenLogin_shouldReturnJwtToken() {
        User sebas = user(2L, "Sebas", "sebas@desweb.pe", "$2a$10$encoded");
        when(userService.buscarPorEmail("sebas")).thenReturn(sebas);
        when(passwordEncoder.matches("pwd", "$2a$10$encoded")).thenReturn(true);
        when(sesiones.emitir(sebas, null)).thenReturn(new AuthResponseDTO(sebas.getEmail(), "Bearer fake-token", List.of("ROLE_USER"), null));

        ResponseEntity<?> rawResponse = sut.login(new LoginRequestDTO("sebas", "pwd"), new MockHttpServletRequest());
        AuthResponseDTO response = (AuthResponseDTO) rawResponse.getBody();

        assertEquals(HttpStatus.OK, rawResponse.getStatusCode());
        assertNotNull(response);
        assertEquals("sebas@desweb.pe", response.getUser());
        assertEquals("Bearer fake-token", response.getToken());
        assertEquals(List.of("ROLE_USER"), response.getRoles());
        verify(sesiones).emitir(sebas, null);
    }

    private User user(Long id, String firstName, String email, String password) {
        return new User(id, firstName, "Fadatare", email, password, 32,
                Set.of("ROLE_USER"), new ArrayList<>());
    }
}
