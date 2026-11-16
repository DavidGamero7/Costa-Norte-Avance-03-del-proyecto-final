package com.ejemplo.app.services;

import com.ejemplo.app.models.Auditoria;
import com.ejemplo.app.repositories.AuditoriaRepository;
import com.ejemplo.app.security.UsuarioActual;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaRepository auditoriaRepository;
    private final UsuarioActual usuarioActual;

    @Transactional
    public Auditoria registrar(String usuarioIgnorado, String accion, String modulo, String detalles) {
        Auditoria auditoria = Auditoria.builder()
                .usuario(usuarioActual.email())
                .accion(accion)
                .modulo(modulo)
                .detalles(detalles)
                .fechaHora(LocalDateTime.now())
                .ipAddress("127.0.0.1")
                .build();
        return auditoriaRepository.save(auditoria);
    }

    @Transactional(readOnly = true)
    public List<Auditoria> listarUltimosEventos() {
        return auditoriaRepository.findTop100ByOrderByFechaHoraDesc();
    }

    @Transactional(readOnly = true)
    public List<Auditoria> listarPorModulo(String modulo) {
        return auditoriaRepository.findByModuloOrderByFechaHoraDesc(modulo);
    }
}
