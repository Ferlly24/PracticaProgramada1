package com.example.repository;

import com.example.domain.Estudiante;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EstudianteRepository extends JpaRepository<Estudiante, Integer> {
    List<Estudiante> findByCursoIdCurso(Integer idCurso);
    java.util.Optional<Estudiante> findByCorreo(String correo);

}
