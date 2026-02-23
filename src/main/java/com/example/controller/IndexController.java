package com.example.controller;

import com.example.service.CursoService;
import com.example.service.EstudianteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class IndexController {

    private final CursoService cursoService;
    private final EstudianteService estudianteService;

    public IndexController(CursoService cursoService, EstudianteService estudianteService) {
        this.cursoService = cursoService;
        this.estudianteService = estudianteService;
    }

    @GetMapping("/")
    public String cargarPaginaInicio(Model model) {
        var cursos = cursoService.listarTodos();
        model.addAttribute("cursos", cursos);
        var estudiantes = estudianteService.listarTodos();
        model.addAttribute("estudiantes", estudiantes);
        return "index";
    }

    @GetMapping("/consultas/{idCurso}")
    public String listado(@PathVariable("idCurso") Integer idCurso, Model model) {
        model.addAttribute("idCursoActual", idCurso);
        var curso = cursoService.buscarPorId(idCurso);
        if (curso == null) {
            model.addAttribute("estudiantes", java.util.Collections.emptyList());
        } else {
            var estudiantes = curso.getEstudiantes();
            model.addAttribute("estudiantes", estudiantes);
        }
        var cursos = cursoService.listarTodos();
        model.addAttribute("cursos", cursos);
        return "index";
    }
}
