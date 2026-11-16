package com.ejemplo.app.repositories;

import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Repositorio Spring Data JPA para la entidad User.
 * Incluye consultas JPQL personalizadas con @Query utilizando parámetros
 * posicionales (?1, ?2), parámetros con nombre (:email, :edad) y JOIN de entidades.
 * Ref: Diapositivas 58 y 60 del curso UTP (Victor Hugo Tapia).
 */
public interface UserRepository extends JpaRepository<User, Long> {

    // 1. Buscar usuario por email (Parámetro con nombre :email - Slide 60)
    @Query("SELECT u FROM User u WHERE u.email = :email")
    Optional<User> buscarPorEmail(@Param("email") String email);

    // 2. Buscar usuarios por nombre (Parámetro posicional ?1 - Slide 58)
    @Query("SELECT u FROM User u WHERE u.firstName = ?1")
    List<User> buscarPorNombre(String firstName);

    // 3. Buscar usuarios mayores de cierta edad (Parámetro con nombre :edad - Slide 58)
    @Query("SELECT u FROM User u WHERE u.edad > :edad")
    List<User> buscarUsuariosMayores(@Param("edad") int edad);

    // 4. Buscar por nombre y edad combinados (Parámetros posicionales ?1 y ?2 - Slide 60)
    @Query("SELECT u FROM User u WHERE u.firstName = ?1 AND u.edad = ?2")
    List<User> buscarPorNombreYEdad(String firstName, int edad);

    // 5. Buscar pedidos de un usuario mediante JPQL JOIN (Slide 60)
    @Query("SELECT p FROM Pedido p JOIN p.usuario u WHERE u.firstName = :nombre")
    List<Pedido> buscarPedidosPorNombreUsuario(@Param("nombre") String nombre);

    // 6. Buscar usuarios en rango de edad (Parámetros nombrados :minEdad y :maxEdad)
    @Query("SELECT u FROM User u WHERE u.edad BETWEEN :minEdad AND :maxEdad ORDER BY u.edad ASC")
    List<User> buscarPorRangoEdad(@Param("minEdad") int minEdad, @Param("maxEdad") int maxEdad);
}