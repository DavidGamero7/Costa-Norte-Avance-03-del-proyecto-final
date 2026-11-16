package com.ejemplo.app.services.impl;

import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.User;
import com.ejemplo.app.exceptions.ResourceNotFoundException;
import com.ejemplo.app.repositories.UserRepository;
import com.ejemplo.app.services.UserService;
import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Implementación de UserService con Spring Data JPA y BCryptPasswordEncoder.
 * Ref: Diapositiva 79 del curso UTP.
 */
@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public User createUser(User user) {
        // Encriptar la contraseña con BCrypt antes de persistir
        if (user.getPassword() != null && !user.getPassword().startsWith("$2a$")) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            user.getRoles().add("ROLE_USER");
        }
        return userRepository.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long userId) {
        Optional<User> optionalUser = userRepository.findById(userId);
        return optionalUser.orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + userId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        User existingUser = userRepository.findById(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con ID: " + user.getId()));

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());
        if (user.getEdad() != null) {
            existingUser.setEdad(user.getEdad());
        }
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        if (user.getRoles() != null && !user.getRoles().isEmpty()) {
            existingUser.setRoles(user.getRoles());
        }

        return userRepository.save(existingUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("Usuario no encontrado con ID: " + userId);
        }
        userRepository.deleteById(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> buscarPorNombre(String nombre) {
        return userRepository.buscarPorNombre(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> buscarUsuariosMayores(int edad) {
        return userRepository.buscarUsuariosMayores(edad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> buscarPorNombreYEdad(String nombre, int edad) {
        return userRepository.buscarPorNombreYEdad(nombre, edad);
    }

    @Override
    @Transactional(readOnly = true)
    public User buscarPorEmail(String email) {
        return userRepository.buscarPorEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("No existe usuario con el correo: " + email));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Pedido> buscarPedidosPorNombreUsuario(String nombre) {
        return userRepository.buscarPedidosPorNombreUsuario(nombre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> buscarPorRangoEdad(int minEdad, int maxEdad) {
        return userRepository.buscarPorRangoEdad(minEdad, maxEdad);
    }
}
