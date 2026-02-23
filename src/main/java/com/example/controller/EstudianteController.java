package com.example.controller;

import com.example.service.EstudianteService;
import com.example.service.CursoService;
import com.example.domain.Estudiante;
import com.example.domain.Curso;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/estudiante")
@RequiredArgsConstructor
public class EstudianteController {

    private final EstudianteService estudianteService;
    private final CursoService cursoService;

    @ModelAttribute("estudiante")
    public Estudiante estudiante() {
        return new Estudiante();
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("estudiantes", estudianteService.listarTodos());
        model.addAttribute("cursos", cursoService.listarTodos());
        return "estudiante/listado";
    }

    @GetMapping("/nuevo")
    public String nuevoForm(Model model){
        model.addAttribute("estudiante", new Estudiante());
        model.addAttribute("cursos", cursoService.listarTodos());
        return "estudiante/form";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Integer id, Model model, RedirectAttributes rattr){
        Estudiante estudiante = estudianteService.buscarPorId(id);
        if(estudiante == null){
            rattr.addFlashAttribute("error", "El estudiante no existe");
            return "redirect:/estudiante/listado";
        }
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("cursos", cursoService.listarTodos());
        return "estudiante/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Estudiante estudiante, BindingResult rs, Model model,
                          @RequestParam(name = "cursoId", required = false) Integer cursoId, RedirectAttributes rattr){
        if(rs.hasErrors()){
            model.addAttribute("cursos", cursoService.listarTodos());
            return "estudiante/form";
        }
        
        if(estudiante.getCorreo() != null && !estudiante.getCorreo().isBlank()){
            java.util.Optional<Estudiante> existente = estudianteService.buscarPorCorreo(estudiante.getCorreo());
            if(existente.isPresent()){
                if(estudiante.getIdEstudiante() == null || !existente.get().getIdEstudiante().equals(estudiante.getIdEstudiante())){
                    rs.rejectValue("correo", "error.estudiante", "Este correo ya está registrado");
                    model.addAttribute("cursos", cursoService.listarTodos());
                    return "estudiante/form";
                }
            }
        }

        try {
            if(cursoId != null){
                Curso curso = cursoService.buscarPorId(cursoId);
                estudiante.setCurso(curso);
            } else {
                estudiante.setCurso(null);
            }

            estudianteService.guardar(estudiante);
            rattr.addFlashAttribute("todoOk", "Estudiante guardado correctamente");

        } catch (Exception e) {
            rattr.addFlashAttribute("error", "Error al guardar: " + e.getMessage());
        }

        return "redirect:/estudiante/listado";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes rattr){
        try {
            estudianteService.eliminar(id);
            rattr.addFlashAttribute("todoOk", "Estudiante eliminado correctamente");

        } catch (IllegalArgumentException e) {
            rattr.addFlashAttribute("error", "El estudiante no existe");

        } catch (IllegalStateException e) {
            rattr.addFlashAttribute("error", "El estudiante no puede ser eliminado");

        } catch (Exception e) {
            rattr.addFlashAttribute("error", "Error inesperado: " + e.getMessage());
        }

        return "redirect:/estudiante/listado";
    }
}
