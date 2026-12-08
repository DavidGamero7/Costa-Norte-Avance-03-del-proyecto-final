package com.ejemplo.app.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final JWTAuthorizationFilter jwtAuthorizationFilter;

    public SecurityConfig(JWTAuthorizationFilter jwtAuthorizationFilter) {
        this.jwtAuthorizationFilter = jwtAuthorizationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterAfter(jwtAuthorizationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request, response, reason) -> {
                    response.setHeader("WWW-Authenticate", "Bearer");
                    response.setStatus(401);
                }).accessDeniedHandler((request, response, reason) -> {
                    response.setStatus(403);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write("{\"message\":\"Tu perfil no tiene permiso para esta acción.\"}");
                }))
                .authorizeHttpRequests(authorizeRequests -> authorizeRequests
                        // Archivos y rutas públicas de la SPA Angular Costa Norte.
                        // La interfaz decide qué mostrar; la API valida el permiso real.
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/login",
                                "/operacion/**",
                                "/administracion/**",
                                "/acceso-restringido",
                                "/assets/**",
                                "/images/**",
                                "/*.js",
                                "/*.css",
                                "/*.ico",
                                "/*.png",
                                "/*.jpg",
                                "/*.svg"
                        ).permitAll()

                        // Endpoints públicos de autenticación, registro y documentación
                        .requestMatchers(HttpMethod.POST, "/user", "/api/users", "/api/sesion/renovar", "/api/sesion/salir").permitAll()
                        .requestMatchers("/auth/**", "/api/users/login").permitAll()
                        .requestMatchers("/h2-console/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/mozos/activos", "/api/cierre-caja/estado")
                        .hasAnyRole("ADMIN", "MOZO", "CAJA", "USER")
                        // Administración y auditoría: solo administradores.
                        .requestMatchers("/admin/**", "/api/auditoria/**", "/api/users/**", "/api/mozos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/productos/**", "/api/categorias/**", "/api/mesas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/productos/**", "/api/categorias/**", "/api/mesas/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/productos/**", "/api/categorias/**", "/api/mesas/**", "/api/clientes/**", "/api/pedidos/**").hasRole("ADMIN")

                        // Operación diaria. ROLE_USER es la compatibilidad temporal para las cuentas V3 existentes.
                        .requestMatchers(HttpMethod.POST, "/api/pedidos/**", "/api/clientes/**").hasAnyRole("ADMIN", "MOZO", "CAJA", "USER")
                        .requestMatchers(HttpMethod.PUT, "/api/clientes/**").hasAnyRole("ADMIN", "MOZO", "CAJA", "USER")
                        .requestMatchers(HttpMethod.PATCH, "/api/pedidos/**", "/api/mesas/**").hasAnyRole("ADMIN", "MOZO", "CAJA", "USER")
                        .requestMatchers("/api/cierre-caja/**", "/api/movimientos-caja/**").hasAnyRole("ADMIN", "CAJA")

                        // Consultas de operación: cualquier sesión autenticada.
                        .requestMatchers("/empleados/**", "/hello", "/user/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/**").authenticated()

                        // Cualquier otra petición requiere autenticación
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
