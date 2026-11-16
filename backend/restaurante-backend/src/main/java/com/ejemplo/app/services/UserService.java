package com.ejemplo.app.services;

import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.User;

import java.util.List;

/**
 * Interfaz de la capa Service para la gestión de Usuarios y Autenticación.
 * Declara las operaciones CRUD y consultas JPQL requeridas.
 * Ref: Diapositiva 78 del curso UTP (Victor Hugo Tapia).
 */
public interface UserService {

    // CRUD Básico (Slide 78)
    User createUser(User user);

    User getUserById(Long userId);

    List<User> getAllUsers();

    User updateUser(User user);

    void deleteUser(Long userId);

    // Consultas JPQL personalizadas (Slide 58, 60)
    List<User> buscarPorNombre(String nombre);

    List<User> buscarUsuariosMayores(int edad);

    List<User> buscarPorNombreYEdad(String nombre, int edad);

    User buscarPorEmail(String email);

    List<Pedido> buscarPedidosPorNombreUsuario(String nombre);

    List<User> buscarPorRangoEdad(int minEdad, int maxEdad);
}