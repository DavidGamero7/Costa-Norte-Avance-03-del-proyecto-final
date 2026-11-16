package com.ejemplo.app.services;

import com.ejemplo.app.models.Mozo;
import com.ejemplo.app.repositories.MozoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MozoService {

    private final MozoRepository mozoRepository;

    @Transactional(readOnly = true)
    public List<Mozo> listarActivos() {
        return mozoRepository.findByActivoTrue();
    }

    @Transactional(readOnly = true)
    public List<Mozo> listarTodos() {
        return mozoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Mozo> buscarPorId(Long id) {
        return mozoRepository.findById(id);
    }

    @Transactional
    public Mozo guardar(Mozo mozo) {
        return mozoRepository.save(mozo);
    }

    @Transactional
    public boolean eliminar(Long id) {
        return mozoRepository.findById(id).map(m -> {
            mozoRepository.delete(m);
            return true;
        }).orElse(false);
    }
}