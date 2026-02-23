package com.example.controller;

import com.example.service.CursoService;
import com.example.domain.Curso;
import jakarta.validation.Valid;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/curso")
@RequiredArgsConstructor
public class CursoController {

    private final CursoService cursoService;

    @ModelAttribute("curso")
    public Curso curso() {
        return new Curso();
    }

    @GetMapping("/listado")
    public String listado(Model model) {
        model.addAttribute("cursos", cursoService.listarTodos());
        return "curso/listado";
    }

    @GetMapping("/nuevo")
    public String nuevoForm(Model model){
        model.addAttribute("curso", new Curso());
        return "curso/form";
    }

    @GetMapping("/editar/{id}")
    public String editarForm(@PathVariable Integer id, Model model, RedirectAttributes rattr){
        Curso curso = cursoService.buscarPorId(id);
        if(curso == null){
            rattr.addFlashAttribute("error", "El curso no existe");
            return "redirect:/curso/listado";
        }
        model.addAttribute("curso", curso);
        return "curso/form";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid @ModelAttribute Curso curso, BindingResult rs, Model model, RedirectAttributes rattr){
        if(rs.hasErrors()){
            return "curso/form";
        }

        try {
            if(curso.getIdCurso() != null){
                Curso cursoExistente = cursoService.buscarPorId(curso.getIdCurso());
                if(curso.getImagenFile() == null || curso.getImagenFile().isEmpty()){
                    if(cursoExistente != null){
                        curso.setImagen(cursoExistente.getImagen());
                    }
                } else {
                    procesarImagen(curso);
                }
            } else if(curso.getImagenFile() != null && !curso.getImagenFile().isEmpty()){
                procesarImagen(curso);
            }

            cursoService.guardar(curso);
            rattr.addFlashAttribute("todoOk", "Curso guardado correctamente");

        } catch (Exception e) {
            rattr.addFlashAttribute("error", "Error al guardar: " + e.getMessage());
        }

        return "redirect:/curso/listado";
    }

    @GetMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Integer id, RedirectAttributes rattr){
        try {
            cursoService.eliminar(id);
            rattr.addFlashAttribute("todoOk", "Curso eliminado correctamente");

        } catch (IllegalArgumentException e) {
            rattr.addFlashAttribute("error", "El curso no existe");

        } catch (IllegalStateException e) {
            rattr.addFlashAttribute("error", "El curso tiene estudiantes asociados");

        } catch (Exception e) {
            rattr.addFlashAttribute("error", "Error inesperado: " + e.getMessage());
        }

        return "redirect:/curso/listado";
    }

    @GetMapping("/estudiantes/{id}")
    public String listarEstudiantes(@PathVariable Integer id, Model model){
        Curso curso = cursoService.buscarPorId(id);
        if(curso == null){
            return "redirect:/curso/listado";
        }
        model.addAttribute("curso", curso);
        model.addAttribute("estudiantes", curso.getEstudiantes() != null ? curso.getEstudiantes() : new java.util.ArrayList<>());
        model.addAttribute("cursos", cursoService.listarTodos());
        return "curso/estudiantes";
    }

    private void procesarImagen(Curso curso) throws IOException {
        MultipartFile file = curso.getImagenFile();

        if (file == null || file.isEmpty()) {
            return;
        }

        if (file.getSize() > 5 * 1024 * 1024) {
            throw new IllegalArgumentException("La imagen debe ser menor a 5MB");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("El archivo debe ser una imagen");
        }

        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        String uploadDir = System.getProperty("user.dir")
                + File.separator + "src" + File.separator + "main"
                + File.separator + "resources" + File.separator + "static"
                + File.separator + "uploads";

        Path uploadPath = Paths.get(uploadDir);
        Files.createDirectories(uploadPath);
        Files.write(uploadPath.resolve(fileName), file.getBytes());

        curso.setImagen("/uploads/" + fileName);
    }
}
