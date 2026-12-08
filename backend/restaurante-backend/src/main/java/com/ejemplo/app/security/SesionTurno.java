package com.ejemplo.app.security;

import com.ejemplo.app.dto.AuthResponseDTO;
import com.ejemplo.app.models.User;
import com.ejemplo.app.repositories.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class SesionTurno {
    private static final String ATRIBUTO = SesionTurno.class.getName();
    private record Turno(String id, Long usuarioId, Instant fin) implements java.io.Serializable {}

    private final Duration duracion;
    private final UserRepository usuarios;
    private final JwtUtils jwt;

    public SesionTurno(@Value("${costa-norte.sesion.duracion:12h}") Duration duracion,
                      UserRepository usuarios, JwtUtils jwt) {
        this.duracion = duracion;
        this.usuarios = usuarios;
        this.jwt = jwt;
    }

    public String iniciar(HttpServletRequest request, Long usuarioId) {
        HttpSession anterior = request.getSession(false);
        if (anterior != null) anterior.invalidate();
        var turno = new Turno(UUID.randomUUID().toString(), usuarioId, Instant.now().plus(duracion));
        var session = request.getSession(true);
        session.setMaxInactiveInterval(Math.toIntExact(duracion.toSeconds()));
        session.setAttribute(ATRIBUTO, turno);
        return turno.id();
    }

    public Optional<AuthResponseDTO> renovar(HttpSession session, String id) {
        return turnoActual(session, id).filter(t -> Instant.now().isBefore(t.fin()))
                .flatMap(t -> usuarios.findById(t.usuarioId()))
                .filter(user -> !user.getRoles().isEmpty())
                .map(user -> emitir(user, id));
    }

    public AuthResponseDTO emitir(User user, String id) {
        var roles = user.getRoles().stream().filter(role -> role != null && !role.isBlank()).sorted().toList();
        if (roles.isEmpty()) throw new org.springframework.security.access.AccessDeniedException("Sin perfil de acceso");
        return new AuthResponseDTO(user.getEmail(), jwt.getJWTToken(user.getEmail(), roles), roles, id);
    }

    public void cerrar(HttpSession session, String id) {
        if (turnoActual(session, id).isPresent()) session.invalidate();
    }

    private Optional<Turno> turnoActual(HttpSession session, String id) {
        if (session == null || id == null) return Optional.empty();
        return Optional.ofNullable((Turno) session.getAttribute(ATRIBUTO)).filter(t -> t.id().equals(id));
    }
}
