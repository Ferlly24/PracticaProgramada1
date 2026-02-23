package com.example.service;

import com.example.repository.EstudianteRepository;
import com.example.domain.Estudiante;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EstudianteService {

    @Autowired
    private EstudianteRepository estudianteRepository;

    @Transactional(readOnly = true)
    public List<Estudiante> listarTodos() {
        return estudianteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Estudiante> listarPorCurso(Integer idCurso) {
        return estudianteRepository.findByCursoIdCurso(idCurso);
    }

    @Transactional(readOnly = true)
    public Optional<Estudiante> buscarPorCorreo(String correo) {
        return estudianteRepository.findByCorreo(correo);
    }

    @Transactional(readOnly = true)
    public Estudiante buscarPorId(Integer id) {
        return estudianteRepository.findById(id).orElse(null);
    }

    @Transactional
    public Estudiante guardar(Estudiante estudiante) {
        return estudianteRepository.save(estudiante);
    }

    @Transactional
    public void eliminar(Integer id) {
        if (!estudianteRepository.existsById(id)) {
            throw new IllegalArgumentException("El estudiante con ID " + id + " no existe");
        }
        try {
            estudianteRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el estudiante, tiene datos asociados", e);
        }
    }
}
