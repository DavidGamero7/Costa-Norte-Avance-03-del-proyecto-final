package com.ejemplo.app.config;

import com.ejemplo.app.models.*;
import com.ejemplo.app.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final ClienteRepository clienteRepository;
    private final MesaRepository mesaRepository;
    private final MozoRepository mozoRepository;
    private final UserRepository userRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Inicialización en memoria de Usuarios (Avance 2 - Spring Security 6 & JPA)
        if (userRepository.count() == 0) {
            ArrayList<User> users = new ArrayList<>();

            // 1. Usuario Ramesh Fadatare (Admin + User de los ejemplos de clase - Slide 83)
            User user1 = new User();
            user1.setFirstName("Ramesh");
            user1.setLastName("Fadatare");
            user1.setEmail("ramesh@gmail.com");
            user1.setPassword(passwordEncoder.encode("password"));
            user1.setEdad(32);
            user1.setRoles(new java.util.HashSet<>(List.of("ROLE_ADMIN", "ROLE_USER")));
            users.add(user1);

            // 2. Usuario Sebas (User autenticado en el flujo JWT - Slide 12 y 21)
            User user2 = new User();
            user2.setFirstName("Sebas");
            user2.setLastName("Gonzales");
            user2.setEmail("sebas@desweb.pe");
            user2.setPassword(passwordEncoder.encode("pwd"));
            user2.setEdad(24);
            user2.setRoles(new java.util.HashSet<>(List.of("ROLE_USER")));
            users.add(user2);

            // 3. Usuario Docente UTP Ing. Victor Hugo Tapia Jacinto (Admin)
            User user3 = new User();
            user3.setFirstName("Victor Hugo");
            user3.setLastName("Tapia");
            user3.setEmail("vtapia@utp.edu.pe");
            user3.setPassword(passwordEncoder.encode("utp2026"));
            user3.setEdad(45);
            user3.setRoles(new java.util.HashSet<>(List.of("ROLE_ADMIN")));
            users.add(user3);

            // 4. Usuario Ana Torres (Para pruebas JPQL con edad < 25)
            User user4 = new User();
            user4.setFirstName("Ana");
            user4.setLastName("Torres");
            user4.setEmail("ana.torres@gmail.com");
            user4.setPassword(passwordEncoder.encode("123456"));
            user4.setEdad(20);
            user4.setRoles(new java.util.HashSet<>(List.of("ROLE_USER")));
            users.add(user4);

            userRepository.saveAll(users);
            System.out.println("✅ [DataInitializer] 4 Usuarios precargados en memoria con contraseñas BCrypt y Roles (Ramesh, Sebas, vtapia, Ana).");
        }

        // Inicialización en memoria de Categorías (estilo Java ArrayList de clase)
        if (categoriaRepository.count() == 0) {
            ArrayList<Categoria> categories = new ArrayList<>();

            Categoria category = new Categoria(null, "Category 1", "Description 1");
            categories.add(category);

            category = new Categoria(null, "Category 2", "Description 2");
            categories.add(category);

            category = new Categoria(null, "Category 3", "Description 3");
            categories.add(category);

            categoriaRepository.saveAll(categories);
            System.out.println("✅ [DataInitializer] 3 Categorías precargadas en memoria Java (Category 1, Category 2, Category 3).");
        }

        // Inicialización en memoria de Clientes (3 clientes por defecto para /api/clientes)
        if (clienteRepository.count() == 0) {
            ArrayList<Cliente> clientes = new ArrayList<>();
            clientes.add(new Cliente(null, "Juan Pérez Rodríguez", "DNI", "72345678", "987654321", "juan.perez@gmail.com", "Av. Larco 456, Miraflores"));
            clientes.add(new Cliente(null, "Corporación Gastronómica SAC", "RUC", "20601234567", "014234567", "administracion@gastronomica.pe", "Av. Javier Prado Este 2100, San Isidro"));
            clientes.add(new Cliente(null, "María Fernanda Morales", "DNI", "45891234", "955443322", "maria.morales@outlook.com", "Jr. Las Palmeras 120, Surco"));
            clienteRepository.saveAll(clientes);
            System.out.println("✅ [DataInitializer] 3 Clientes precargados en memoria Java para /api/clientes.");
        }

        // Inicialización en memoria de Mesas
        if (mesaRepository.count() == 0) {
            ArrayList<Mesa> mesas = new ArrayList<>();
            mesas.add(new Mesa(null, "MESA-01", 4, "SALON_PRINCIPAL", Mesa.EstadoMesa.LIBRE));
            mesas.add(new Mesa(null, "MESA-02", 2, "SALON_PRINCIPAL", Mesa.EstadoMesa.OCUPADA));
            mesas.add(new Mesa(null, "MESA-03", 6, "SALON_PRINCIPAL", Mesa.EstadoMesa.LIBRE));
            mesaRepository.saveAll(mesas);
        }

        // Inicialización en memoria de Mozos
        if (mozoRepository.count() == 0) {
            ArrayList<Mozo> mozos = new ArrayList<>();
            mozos.add(new Mozo(null, "Carlos", "Gómez", "MZ-101", "987654321", true));
            mozos.add(new Mozo(null, "Lucía", "Mendoza", "MZ-102", "912345678", true));
            mozos.add(new Mozo(null, "Jorge", "Quispe", "MZ-103", "998877665", true));
            mozoRepository.saveAll(mozos);
        }

        // Inicialización de Productos vinculados a las categorías
        if (productoRepository.count() == 0 && categoriaRepository.count() > 0) {
            List<Categoria> cats = categoriaRepository.findAll();
            Categoria cat1 = cats.get(0);
            Categoria cat2 = cats.size() > 1 ? cats.get(1) : cat1;
            Categoria cat3 = cats.size() > 2 ? cats.get(2) : cat1;

            ArrayList<Producto> productos = new ArrayList<>();
            productos.add(new Producto(null, "Lomo Saltado Clásico", "Lomo fino salteado al wok con papas fritas", new BigDecimal("38.50"), cat1, 45, true, "https://images.unsplash.com/photo-1544025162-d76694265947?w=500"));
            productos.add(new Producto(null, "Ceviche Mixto Tradicional", "Pescado fresco del día y mariscos", new BigDecimal("42.00"), cat1, 30, true, "https://images.unsplash.com/photo-1535400255456-984241443b29?w=500"));
            productos.add(new Producto(null, "Pisco Sour Clásico", "Pisco Quebranta con jugo de limón", new BigDecimal("22.00"), cat2, 80, true, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=500"));
            productos.add(new Producto(null, "Suspiro a la Limeña", "Dulce de leche tradicional con merengue al oporto", new BigDecimal("18.00"), cat3, 25, true, "https://images.unsplash.com/photo-1551024709-8f23befc6f87?w=500"));
            productoRepository.saveAll(productos);
        }

        // Especialidades de cevichería: se agregan una sola vez también sobre
        // bases ya existentes, para que la carta de Costa Norte esté completa.
        if (categoriaRepository.count() > 0) {
            Categoria categoriaMarina = categoriaRepository.findAll().get(0);
            registrarProductoSiNoExiste(new Producto(null, "Jalea Mixta del Puerto",
                    "Mariscos y pescado crocantes, yuca frita y salsa criolla.",
                    new BigDecimal("46.50"), categoriaMarina, 24, true, "/images/menu/jalea-mixta.png"));
            registrarProductoSiNoExiste(new Producto(null, "Arroz con Mariscos",
                    "Arroz cremoso al ají amarillo con langostinos, calamar y choros.",
                    new BigDecimal("44.00"), categoriaMarina, 28, true, "/images/menu/arroz-mariscos.png"));
            registrarProductoSiNoExiste(new Producto(null, "Causa de Langostinos",
                    "Papa amarilla, palta y langostinos frescos con toque de limón.",
                    new BigDecimal("32.50"), categoriaMarina, 20, true, "/images/menu/causa-langostinos.png"));
        }
    }

    private void registrarProductoSiNoExiste(Producto producto) {
        if (!productoRepository.existsByNombreIgnoreCase(producto.getNombre())) {
            productoRepository.save(producto);
        }
    }
}
